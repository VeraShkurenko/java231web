package step.learning.java231web.data.dao;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import step.learning.java231web.data.dto.ProductDto;
import step.learning.java231web.data.dto.ProductVersionDto;
import step.learning.java231web.data.dto.SectionDto;
import step.learning.java231web.services.db.IDbService;

/**
 * Розділи товарів (sections)
 * @author vira
 */
@Singleton
public class SectionDao {
    public static final String joystickSectionId = "a1b2c3d4-0201-4000-8000-000000000201";

    private final IDbService dbService;
    private final Logger logger;

    @Inject
    public SectionDao(IDbService dbService, Logger logger) {
        this.dbService = dbService;
        this.logger = logger;
    }

    /**
     * Сторінка переліку розділів (без товарів), page - від 1
     */
    public List<SectionDto> getPage(long page, long pageSize) throws SQLException {
        String sql = "SELECT "
                + "s.id AS s_id, s.title AS s_title, s.description AS s_description, "
                + "s.slug AS s_slug, s.image_url AS s_image_url, s.deleted_at AS s_deleted_at "
                + "FROM sections s WHERE s.deleted_at IS NULL "
                + "ORDER BY s.title, s.id LIMIT ? OFFSET ?";
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setLong(1, pageSize);
            prep.setLong(2, (page - 1) * pageSize);
            try (ResultSet rs = prep.executeQuery()) {
                List<SectionDto> sections = new ArrayList<>();
                while (rs.next()) {
                    sections.add(SectionDto.fromResultSet(rs));
                }
                return sections;
            }
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    public long getCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM sections s WHERE s.deleted_at IS NULL";
        try (Statement statement = dbService.getConnection().createStatement();
                ResultSet rs = statement.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    /**
     * Розділ за slug разом з товарами та їх версіями (null - не знайдено)
     */
    public SectionDto getBySlug(String slug) throws SQLException {
        // Колонки з префіксами для DTO.fromResultSet (s_, p_, pv_)
        String sql = "SELECT "
                + "s.id AS s_id, s.title AS s_title, s.description AS s_description, "
                + "s.slug AS s_slug, s.image_url AS s_image_url, s.deleted_at AS s_deleted_at, "
                + ProductDao.productColumns
                + "FROM sections s "
                + "LEFT JOIN products p ON p.section_id = s.id AND p.deleted_at IS NULL "
                + "LEFT JOIN product_versions pv ON pv.product_id = p.id AND pv.deleted_at IS NULL "
                + "WHERE s.slug = ? AND s.deleted_at IS NULL "
                + "ORDER BY p.title, p.id, pv.title_addon";
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, slug);
            try (ResultSet rs = prep.executeQuery()) {
                return collectSection(rs);
            }
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    /**
     * JOIN дає по рядку на кожну версію - групуємо їх за товаром
     */
    private SectionDto collectSection(ResultSet rs) throws SQLException {
        SectionDto section = null;
        Map<String, ProductDto> products = new LinkedHashMap<>();
        while (rs.next()) {
            if (section == null) {
                section = SectionDto.fromResultSet(rs);
            }
            String productId = rs.getString("p_id");
            if (productId == null) {
                continue;   // розділ без товарів
            }
            ProductDto product = products.get(productId);
            if (product == null) {
                product = ProductDto.fromResultSet(rs).setVersions(new ArrayList<>());
                products.put(productId, product);
            }
            ProductVersionDto version = ProductVersionDto.fromResultSet(rs);
            if (version != null) {
                // версія вже вкладена у товар - зворотне посилання не потрібне
                product.getVersions().add(version.setProduct(null));
            }
        }
        return section == null ? null
                : section.setProducts(new ArrayList<>(products.values()));
    }

    public void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS sections ("
                + "id          CHAR(36)      NOT NULL PRIMARY KEY,"
                + "title       VARCHAR(128)  NOT NULL,"
                + "description TEXT,"
                + "slug        VARCHAR(128)  UNIQUE,"
                + "image_url   VARCHAR(256),"
                + "deleted_at  DATETIME"
                + ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci";
        try (Statement statement = dbService.getConnection().createStatement()) {
            statement.executeUpdate(sql);
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    public void seedData() throws SQLException {
        seedSection(joystickSectionId, "Ігрові джойстики",
                "Джойстики та геймпади для консолей і ПК",
                "gaming-joystick", "dualsense-white.png");
    }

    private void seedSection(String id, String title, String description,
            String slug, String imageUrl) throws SQLException {
        String sql = "INSERT INTO sections(id, title, description, slug, image_url) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "title = VALUES(title), description = VALUES(description), "
                + "slug = VALUES(slug), image_url = VALUES(image_url)";
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, id);
            prep.setString(2, title);
            prep.setString(3, description);
            prep.setString(4, slug);
            prep.setString(5, imageUrl);
            prep.executeUpdate();
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }
}
