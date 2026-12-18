package step.learning.java231web.data.dao;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import step.learning.java231web.data.dto.CartDto;
import step.learning.java231web.data.dto.CartItemDto;
import step.learning.java231web.data.models.OrderConflictModel;
import step.learning.java231web.data.models.OrderFormModel;
import step.learning.java231web.services.db.IDbService;

/**
 * Кошики (carts) та їх позиції (cart_items), історія кошиків користувача
 * @author vira
 */
@Singleton
public class CartDao {
    private final IDbService dbService;
    private final Logger logger;

    // Колонки з префіксами для DTO.fromResultSet (c_, ci_, pv_, p_)
    private static final String selectSql = "SELECT "
            + "c.id AS c_id, c.user_id AS c_user_id, c.create_dt AS c_create_dt, "
            + "c.delete_dt AS c_delete_dt, c.order_dt AS c_order_dt, c.price AS c_price, "
            + "ci.id AS ci_id, ci.cart_id AS ci_cart_id, "
            + "ci.product_version_id AS ci_product_version_id, "
            + "ci.quantity AS ci_quantity, ci.price AS ci_price, "
            + "pv.id AS pv_id, pv.product_id AS pv_product_id, "
            + "pv.title_addon AS pv_title_addon, pv.description_addon AS pv_description_addon, "
            + "pv.slug_addon AS pv_slug_addon, pv.price AS pv_price, pv.stock AS pv_stock, "
            + "pv.image_url AS pv_image_url, pv.deleted_at AS pv_deleted_at, "
            + "p.id AS p_id, p.section_id AS p_section_id, p.title AS p_title, "
            + "p.description AS p_description, p.slug AS p_slug, p.price AS p_price, "
            + "p.stock AS p_stock, p.image_url AS p_image_url, p.deleted_at AS p_deleted_at "
            + "FROM carts c "
            + "LEFT JOIN cart_items ci ON ci.cart_id = c.id "
            + "LEFT JOIN product_versions pv ON pv.id = ci.product_version_id "
            + "LEFT JOIN products p ON p.id = pv.product_id ";

    @Inject
    public CartDao(IDbService dbService, Logger logger) {
        this.dbService = dbService;
        this.logger = logger;
    }

    /**
     * Історія кошиків користувача (нові - першими) разом з позиціями,
     * товарними версіями та товарами
     */
    public List<CartDto> getHistory(String userId) throws SQLException {
        String sql = selectSql
                + "WHERE c.user_id = ? "
                + "ORDER BY c.create_dt DESC, ci.id";
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, userId);
            try (ResultSet rs = prep.executeQuery()) {
                return collectCarts(rs);
            }
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    /**
     * Кошик за id разом з позиціями (null - не знайдено).
     * Належність користувачу перевіряється у CartServlet за cart.userId
     */
    public CartDto getById(String cartId) throws SQLException {
        String sql = selectSql
                + "WHERE c.id = ? "
                + "ORDER BY ci.id";
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, cartId);
            try (ResultSet rs = prep.executeQuery()) {
                List<CartDto> carts = collectCarts(rs);
                return carts.isEmpty() ? null : carts.get(0);
            }
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    /**
     * Оформлення замовлення: створює замовлений кошик та зменшує залишки.
     * Усе виконується однією транзакцією: або повністю, або ніяк
     * @return id створеного замовлення
     */
    public String createOrder(UUID userId, List<OrderFormModel.Item> formItems)
            throws SQLException, OrderConflictException {
        // однаковий порядок блокування версій у всіх замовленнях
        List<OrderFormModel.Item> items = new ArrayList<>(formItems);
        items.sort(Comparator.comparing(item -> item.getProductVersionId().toString()));

        try (Connection connection = dbService.openConnection()) {
            connection.setAutoCommit(false);
            try {
                String orderId = createOrder(connection, userId, items);
                connection.commit();
                return orderId;
            }
            catch (SQLException | OrderConflictException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            }
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, "createOrder", ex);
            throw ex;
        }
    }

    private String createOrder(Connection connection, UUID userId,
            List<OrderFormModel.Item> items) throws SQLException, OrderConflictException {
        List<OrderConflictModel> conflicts = new ArrayList<>();
        Map<String, Integer> productQuantities = new TreeMap<>();
        double total = 0;
        String sql = "SELECT pv.price, pv.stock, pv.product_id, pv.title_addon, p.title "
                + "FROM product_versions pv JOIN products p ON p.id = pv.product_id "
                + "WHERE pv.id = ? AND pv.deleted_at IS NULL AND p.deleted_at IS NULL "
                + "FOR UPDATE OF pv";
        try (PreparedStatement prep = connection.prepareStatement(sql)) {
            for (OrderFormModel.Item item : items) {
                UUID versionId = item.getProductVersionId();
                prep.setString(1, versionId.toString());
                try (ResultSet rs = prep.executeQuery()) {
                    if (!rs.next()) {
                        conflicts.add(new OrderConflictModel(versionId, null, "missing", 0, 0));
                        continue;
                    }
                    double price = rs.getDouble("price");
                    int stock = rs.getInt("stock");
                    String addon = rs.getString("title_addon");
                    String title = rs.getString("title") + (addon == null ? "" : " " + addon);
                    if (stock < item.getQuantity()) {
                        conflicts.add(new OrderConflictModel(versionId, title, "stock", stock, price));
                    }
                    else if (Math.round(price * 100) != Math.round(item.getPrice() * 100)) {
                        conflicts.add(new OrderConflictModel(versionId, title, "price", stock, price));
                    }
                    total += price * item.getQuantity();
                    productQuantities.merge(rs.getString("product_id"), item.getQuantity(), Integer::sum);
                }
            }
        }
        if (!conflicts.isEmpty()) {
            throw new OrderConflictException(conflicts);
        }

        String cartId = UUID.randomUUID().toString();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        sql = "INSERT INTO carts(id, user_id, create_dt, order_dt, price) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement prep = connection.prepareStatement(sql)) {
            prep.setString(1, cartId);
            prep.setString(2, userId.toString());
            prep.setTimestamp(3, now);
            prep.setTimestamp(4, now);
            prep.setDouble(5, total);
            prep.executeUpdate();
        }
        // після перевірки вище ціна у формі збігається з ціною в БД
        sql = "INSERT INTO cart_items(id, cart_id, product_version_id, quantity, price) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement prep = connection.prepareStatement(sql)) {
            for (OrderFormModel.Item item : items) {
                prep.setString(1, UUID.randomUUID().toString());
                prep.setString(2, cartId);
                prep.setString(3, item.getProductVersionId().toString());
                prep.setInt(4, item.getQuantity());
                prep.setDouble(5, item.getPrice() * item.getQuantity());
                prep.executeUpdate();
            }
        }
        sql = "UPDATE product_versions SET stock = stock - ? WHERE id = ?";
        try (PreparedStatement prep = connection.prepareStatement(sql)) {
            for (OrderFormModel.Item item : items) {
                prep.setInt(1, item.getQuantity());
                prep.setString(2, item.getProductVersionId().toString());
                prep.executeUpdate();
            }
        }
        // загальний залишок товару - сума за його версіями
        sql = "UPDATE products SET stock = GREATEST(stock - ?, 0) WHERE id = ?";
        try (PreparedStatement prep = connection.prepareStatement(sql)) {
            for (Map.Entry<String, Integer> entry : productQuantities.entrySet()) {
                prep.setInt(1, entry.getValue());
                prep.setString(2, entry.getKey());
                prep.executeUpdate();
            }
        }
        return cartId;
    }

    /**
     * JOIN дає по рядку на кожну позицію - групуємо їх за кошиком
     */
    private List<CartDto> collectCarts(ResultSet rs) throws SQLException {
        Map<String, CartDto> carts = new LinkedHashMap<>();
        while (rs.next()) {
            String cartId = rs.getString("c_id");
            CartDto cart = carts.get(cartId);
            if (cart == null) {
                cart = CartDto.fromResultSet(rs);
                carts.put(cartId, cart);
            }
            CartItemDto item = CartItemDto.fromResultSet(rs);
            if (item != null) {
                cart.getCartItems().add(item);
            }
        }
        return new ArrayList<>(carts.values());
    }

    public void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS carts ("
                + "id        CHAR(36)      NOT NULL PRIMARY KEY,"
                + "user_id   CHAR(36)      NOT NULL,"
                + "create_dt DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "delete_dt DATETIME,"
                + "order_dt  DATETIME,"
                + "price     DECIMAL(12,2) NOT NULL DEFAULT 0"
                + ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci";
        executeUpdate(sql);

        sql = "CREATE TABLE IF NOT EXISTS cart_items ("
                + "id                 CHAR(36)      NOT NULL PRIMARY KEY,"
                + "cart_id            CHAR(36)      NOT NULL,"
                + "product_version_id CHAR(36)      NOT NULL,"
                + "quantity           INT           NOT NULL DEFAULT 1,"
                + "price              DECIMAL(12,2) NOT NULL"
                + ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci";
        executeUpdate(sql);
    }

    /**
     * Демо-історія для адміністратора (див. UserDao.seedData).
     * Потребує попереднього ProductDao.seedData()
     */
    public void seedData() throws SQLException {
        String adminId = "d5729c2b-b653-11f1-8a8b-985f41617221";
        // оформлене замовлення
        seedCart("a1b2c3d4-0101-4000-8000-000000000101", adminId,
                "2026-11-01 10:40:37", "2026-11-01 11:18:43", 119497);
        seedCartItem("a1b2c3d4-1011-4000-8000-000000001011",
                "a1b2c3d4-0101-4000-8000-000000000101",
                "a1b2c3d4-0011-4000-8000-000000000011", 1, 73499);
        seedCartItem("a1b2c3d4-1012-4000-8000-000000001012",
                "a1b2c3d4-0101-4000-8000-000000000101",
                "a1b2c3d4-0021-4000-8000-000000000021", 2, 45998);
        // відкритий кошик
        seedCart("a1b2c3d4-0102-4000-8000-000000000102", adminId,
                "2026-11-10 09:15:00", null, 73499);
        seedCartItem("a1b2c3d4-1021-4000-8000-000000001021",
                "a1b2c3d4-0102-4000-8000-000000000102",
                "a1b2c3d4-0012-4000-8000-000000000012", 1, 73499);
    }

    private void seedCart(String id, String userId, String createDt,
            String orderDt, double price) throws SQLException {
        String sql = "INSERT INTO carts(id, user_id, create_dt, order_dt, price) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "user_id = VALUES(user_id), create_dt = VALUES(create_dt), "
                + "order_dt = VALUES(order_dt), price = VALUES(price)";
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, id);
            prep.setString(2, userId);
            prep.setString(3, createDt);
            prep.setString(4, orderDt);
            prep.setDouble(5, price);
            prep.executeUpdate();
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    private void seedCartItem(String id, String cartId, String productVersionId,
            int quantity, double price) throws SQLException {
        String sql = "INSERT INTO cart_items(id, cart_id, product_version_id, quantity, price) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "cart_id = VALUES(cart_id), product_version_id = VALUES(product_version_id), "
                + "quantity = VALUES(quantity), price = VALUES(price)";
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, id);
            prep.setString(2, cartId);
            prep.setString(3, productVersionId);
            prep.setInt(4, quantity);
            prep.setDouble(5, price);
            prep.executeUpdate();
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    private void executeUpdate(String sql) throws SQLException {
        try (Statement statement = dbService.getConnection().createStatement()) {
            statement.executeUpdate(sql);
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }
}
