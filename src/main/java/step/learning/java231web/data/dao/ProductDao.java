package step.learning.java231web.data.dao;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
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

    @Inject
    public ProductDao(IDbService dbService, Logger logger) {
        this.dbService = dbService;
        this.logger = logger;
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
        // id, title, description, slug, price, stock, image_url
        seedProduct("a1b2c3d4-0001-4000-8000-000000000001",
                "iPhone 17 Pro", "Смартфон Apple iPhone 17 Pro",
                "iphone-17-pro", 73499, 10, "iphone-17-pro-orange.webp");
        seedProduct("a1b2c3d4-0002-4000-8000-000000000002",
                "iPad", "Планшет Apple iPad",
                "ipad", 22999, 5, "ipad-silver.webp");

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
    }

    private void seedProduct(String id, String title, String description,
            String slug, double price, int stock, String imageUrl) throws SQLException {
        String sql = "INSERT INTO products(id, title, description, slug, price, stock, image_url) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "title = VALUES(title), description = VALUES(description), "
                + "slug = VALUES(slug), price = VALUES(price), "
                + "stock = VALUES(stock), image_url = VALUES(image_url)";
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, id);
            prep.setString(2, title);
            prep.setString(3, description);
            prep.setString(4, slug);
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
