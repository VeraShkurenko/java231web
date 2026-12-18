package step.learning.java231web.data.dao;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import step.learning.java231web.data.dto.ProductDto;
import step.learning.java231web.data.dto.ProductVersionDto;
import step.learning.java231web.services.db.IDbService;

/**
 * Товари (products) та товарні версії (product_versions).
 * У полі image_url зберігається відносний шлях (ім'я файлу у сховищі),
 * повний URL формується IStorageService при видачі даних
 * @author vira
 */
@Singleton
public class ProductDao {
    private final IDbService dbService;
    private final Logger logger;

    // Колонки товару та версії з префіксами для DTO.fromResultSet (p_, pv_)
    static final String productColumns = ""
            + "p.id AS p_id, p.section_id AS p_section_id, p.title AS p_title, "
            + "p.description AS p_description, p.slug AS p_slug, p.price AS p_price, "
            + "p.stock AS p_stock, p.image_url AS p_image_url, p.deleted_at AS p_deleted_at, "
            + "pv.id AS pv_id, pv.product_id AS pv_product_id, "
            + "pv.title_addon AS pv_title_addon, pv.description_addon AS pv_description_addon, "
            + "pv.slug_addon AS pv_slug_addon, pv.price AS pv_price, pv.stock AS pv_stock, "
            + "pv.image_url AS pv_image_url, pv.deleted_at AS pv_deleted_at ";

    @Inject
    public ProductDao(IDbService dbService, Logger logger) {
        this.dbService = dbService;
        this.logger = logger;
    }

    /**
     * Товар за slug або id разом з версіями (null - не знайдено)
     */
    public ProductDto getBySlugOrId(String slugOrId) throws SQLException {
        String sql = "SELECT "
                + productColumns
                + "FROM products p "
                + "LEFT JOIN product_versions pv ON pv.product_id = p.id AND pv.deleted_at IS NULL "
                + "WHERE (p.slug = ? OR p.id = ?) AND p.deleted_at IS NULL "
                + "ORDER BY pv.title_addon";
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, slugOrId);
            prep.setString(2, slugOrId);
            try (ResultSet rs = prep.executeQuery()) {
                // JOIN дає по рядку на кожну версію
                ProductDto product = null;
                while (rs.next()) {
                    if (product == null) {
                        product = ProductDto.fromResultSet(rs).setVersions(new ArrayList<>());
                    }
                    ProductVersionDto version = ProductVersionDto.fromResultSet(rs);
                    if (version != null) {
                        // версія вже вкладена у товар - зворотне посилання не потрібне
                        product.getVersions().add(version.setProduct(null));
                    }
                }
                return product;
            }
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    public void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS products ("
                + "id          CHAR(36)      NOT NULL PRIMARY KEY,"
                + "section_id  CHAR(36),"
                + "title       VARCHAR(128)  NOT NULL,"
                + "description TEXT,"
                + "slug        VARCHAR(128)  UNIQUE,"
                + "price       DECIMAL(12,2) NOT NULL,"
                + "stock       INT           NOT NULL DEFAULT 0,"
                + "image_url   VARCHAR(256),"
                + "deleted_at  DATETIME"
                + ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci";
        executeUpdate(sql);

        sql = "CREATE TABLE IF NOT EXISTS product_versions ("
                + "id                CHAR(36)      NOT NULL PRIMARY KEY,"
                + "product_id        CHAR(36)      NOT NULL,"
                + "title_addon       VARCHAR(128),"
                + "description_addon TEXT,"
                + "slug_addon        VARCHAR(128),"
                + "price             DECIMAL(12,2) NOT NULL,"
                + "stock             INT           NOT NULL DEFAULT 0,"
                + "image_url         VARCHAR(256),"
                + "deleted_at        DATETIME"
                + ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci";
        executeUpdate(sql);
    }

    public void seedData() throws SQLException {
        // id, title, description, slug, price, stock, image_url, section_id
        seedProduct("a1b2c3d4-0001-4000-8000-000000000001",
                "iPhone 17 Pro", "Смартфон Apple iPhone 17 Pro",
                "iphone-17-pro", 73499, 10, "iphone-17-pro-orange.webp", null);
        seedProduct("a1b2c3d4-0002-4000-8000-000000000002",
                "iPad", "Планшет Apple iPad",
                "ipad", 22999, 5, "ipad-silver.webp", null);

        // id, product_id, title_addon, slug_addon, price, stock, image_url
        seedVersion("a1b2c3d4-0011-4000-8000-000000000011",
                "a1b2c3d4-0001-4000-8000-000000000001",
                "Cosmic Orange 256GB", "cosmic-orange-256", 73499, 4,
                "iphone-17-pro-orange.webp");
        seedVersion("a1b2c3d4-0012-4000-8000-000000000012",
                "a1b2c3d4-0001-4000-8000-000000000001",
                "Deep Blue 256GB", "deep-blue-256", 73499, 6,
                "iphone-17-pro-blue.webp");
        // версія без власного зображення - фронтенд бере product.imageUrl
        seedVersion("a1b2c3d4-0021-4000-8000-000000000021",
                "a1b2c3d4-0002-4000-8000-000000000002",
                "Silver Wi-Fi 128GB", "silver-wifi-128", 22999, 5,
                null);

        // розділ /section/gaming-joystick: товари з різною кількістю версій
        String joysticks = SectionDao.joystickSectionId;
        seedProduct("a1b2c3d4-0003-4000-8000-000000000003",
                "Sony DualSense", "Бездротовий джойстик для PlayStation 5",
                "sony-dualsense", 2999, 12, "dualsense-white.png", joysticks);
        seedVersion("a1b2c3d4-0031-4000-8000-000000000031",
                "a1b2c3d4-0003-4000-8000-000000000003",
                "White", "white", 2999, 6, "dualsense-white.png");
        seedVersion("a1b2c3d4-0032-4000-8000-000000000032",
                "a1b2c3d4-0003-4000-8000-000000000003",
                "Black", "black", 3099, 4, "dualsense-black.jpg");
        seedVersion("a1b2c3d4-0033-4000-8000-000000000033",
                "a1b2c3d4-0003-4000-8000-000000000003",
                "Cobalt Blue", "cobalt-blue", 3299, 2, "dualsense-cobalt-blue.jpg");

        seedProduct("a1b2c3d4-0004-4000-8000-000000000004",
                "Xbox Wireless Controller", "Бездротовий джойстик для Xbox та ПК",
                "xbox-wireless-controller", 2499, 8, "xbox-controller-black.jpg", joysticks);
        seedVersion("a1b2c3d4-0041-4000-8000-000000000041",
                "a1b2c3d4-0004-4000-8000-000000000004",
                "Black", "black", 2499, 5, "xbox-controller-black.jpg");
        seedVersion("a1b2c3d4-0042-4000-8000-000000000042",
                "a1b2c3d4-0004-4000-8000-000000000004",
                "Blue", "blue", 2499, 3, "xbox-controller-blue.jpg");

        seedProduct("a1b2c3d4-0005-4000-8000-000000000005",
                "8BitDo Ultimate 2C", "Бездротовий джойстик для ПК та Android",
                "8bitdo-ultimate-2c", 2199, 7, "8bitdo-ultimate-2c-pink.jpg", joysticks);
        seedVersion("a1b2c3d4-0051-4000-8000-000000000051",
                "a1b2c3d4-0005-4000-8000-000000000005",
                "Pink", "pink", 2199, 7, "8bitdo-ultimate-2c-pink.jpg");

        seedProduct("a1b2c3d4-0006-4000-8000-000000000006",
                "Nintendo Switch Pro Controller", "Джойстик для Nintendo Switch",
                "nintendo-switch-pro-controller", 2799, 0, "switch-pro-controller-black.jpg", joysticks);
        seedVersion("a1b2c3d4-0061-4000-8000-000000000061",
                "a1b2c3d4-0006-4000-8000-000000000006",
                "Black", "black", 2799, 0, "switch-pro-controller-black.jpg");
    }

    private void seedProduct(String id, String title, String description,
            String slug, double price, int stock, String imageUrl,
            String sectionId) throws SQLException {
        String sql = "INSERT INTO products(id, title, description, slug, price, stock, image_url, section_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "title = VALUES(title), description = VALUES(description), "
                + "slug = VALUES(slug), price = VALUES(price), "
                + "stock = VALUES(stock), image_url = VALUES(image_url), "
                + "section_id = COALESCE(VALUES(section_id), section_id)";
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, id);
            prep.setString(2, title);
            prep.setString(3, description);
            prep.setString(4, slug);
            prep.setDouble(5, price);
            prep.setInt(6, stock);
            prep.setString(7, imageUrl);
            prep.setString(8, sectionId);
            prep.executeUpdate();
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    private void seedVersion(String id, String productId, String titleAddon,
            String slugAddon, double price, int stock, String imageUrl) throws SQLException {
        String sql = "INSERT INTO product_versions(id, product_id, title_addon, slug_addon, price, stock, image_url) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "product_id = VALUES(product_id), title_addon = VALUES(title_addon), "
                + "slug_addon = VALUES(slug_addon), price = VALUES(price), "
                + "stock = VALUES(stock), image_url = VALUES(image_url)";
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, id);
            prep.setString(2, productId);
            prep.setString(3, titleAddon);
            prep.setString(4, slugAddon);
            prep.setDouble(5, price);
            prep.setInt(6, stock);
            prep.setString(7, imageUrl);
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
