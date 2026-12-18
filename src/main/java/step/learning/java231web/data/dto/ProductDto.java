package step.learning.java231web.data.dto;

/**
 * Товар (product)
 * @author vira
 */
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class ProductDto {

    private UUID id;
    private UUID sectionId;
    private String title;
    private String description;
    private String slug;
    private double price;
    private int stock;
    private String imageUrl;
    private Date deletedAt;
    private List<ProductVersionDto> versions;   // заповнюють ProductDao та SectionDao, у кошику - null

    /**
     * Формування з поточного рядка ResultSet (без rs.next()).
     * Колонки очікуються з префіксом "p_" (див. CartDao)
     */
    public static ProductDto fromResultSet(ResultSet rs) throws SQLException {
        String id = rs.getString("p_id");
        if (id == null) {
            return null;
        }
        ProductDto product = new ProductDto();
        product.setId(UUID.fromString(id));
        String sectionId = rs.getString("p_section_id");
        product.setSectionId(sectionId == null ? null : UUID.fromString(sectionId));
        product.setTitle(rs.getString("p_title"));
        product.setDescription(rs.getString("p_description"));
        product.setSlug(rs.getString("p_slug"));
        product.setPrice(rs.getDouble("p_price"));
        product.setStock(rs.getInt("p_stock"));
        product.setImageUrl(rs.getString("p_image_url"));
        product.setDeletedAt(rs.getTimestamp("p_deleted_at"));
        return product;
    }

    public List<ProductVersionDto> getVersions() {
        return versions;
    }

    public ProductDto setVersions(List<ProductVersionDto> versions) {
        this.versions = versions;
        return this;
    }

    public UUID getId() {
        return id;
    }

    public ProductDto setId(UUID id) {
        this.id = id;
        return this;
    }

    public UUID getSectionId() {
        return sectionId;
    }

    public ProductDto setSectionId(UUID sectionId) {
        this.sectionId = sectionId;
        return this;
    }

    public String getTitle() {
        return title;
    }

    public ProductDto setTitle(String title) {
        this.title = title;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public ProductDto setDescription(String description) {
        this.description = description;
        return this;
    }

    public String getSlug() {
        return slug;
    }

    public ProductDto setSlug(String slug) {
        this.slug = slug;
        return this;
    }

    public double getPrice() {
        return price;
    }

    public ProductDto setPrice(double price) {
        this.price = price;
        return this;
    }

    public int getStock() {
        return stock;
    }

    public ProductDto setStock(int stock) {
        this.stock = stock;
        return this;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public ProductDto setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
        return this;
    }

    public Date getDeletedAt() {
        return deletedAt;
    }

    public ProductDto setDeletedAt(Date deletedAt) {
        this.deletedAt = deletedAt;
        return this;
    }
}
