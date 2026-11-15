package step.learning.java231web.data.dto;

/**
 * Товарна версія (колір, конфігурація тощо).
 * Поля узгоджені з фронтендом (IProductVersion)
 * @author vira
 */
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.UUID;

public class ProductVersionDto {

    private UUID id;
    private UUID productId;
    private String titleAddon;
    private String descriptionAddon;
    private String slugAddon;
    private double price;
    private int stock;
    private String imageUrl;
    private Date deletedAt;
    private ProductDto product;

    /**
     * Формування з поточного рядка ResultSet (без rs.next()).
     * Колонки очікуються з префіксом "pv_" (див. CartDao)
     */
    public static ProductVersionDto fromResultSet(ResultSet rs) throws SQLException {
        String id = rs.getString("pv_id");
        if (id == null) {
            return null;
        }
        ProductVersionDto version = new ProductVersionDto();
        version.setId(UUID.fromString(id));
        version.setProductId(UUID.fromString(rs.getString("pv_product_id")));
        version.setTitleAddon(rs.getString("pv_title_addon"));
        version.setDescriptionAddon(rs.getString("pv_description_addon"));
        version.setSlugAddon(rs.getString("pv_slug_addon"));
        version.setPrice(rs.getDouble("pv_price"));
        version.setStock(rs.getInt("pv_stock"));
        version.setImageUrl(rs.getString("pv_image_url"));
        version.setDeletedAt(rs.getTimestamp("pv_deleted_at"));
        version.setProduct(ProductDto.fromResultSet(rs));
        return version;
    }

    public UUID getId() {
        return id;
    }

    public ProductVersionDto setId(UUID id) {
        this.id = id;
        return this;
    }

    public UUID getProductId() {
        return productId;
    }

    public ProductVersionDto setProductId(UUID productId) {
        this.productId = productId;
        return this;
    }

    public String getTitleAddon() {
        return titleAddon;
    }

    public ProductVersionDto setTitleAddon(String titleAddon) {
        this.titleAddon = titleAddon;
        return this;
    }

    public String getDescriptionAddon() {
        return descriptionAddon;
    }

    public ProductVersionDto setDescriptionAddon(String descriptionAddon) {
        this.descriptionAddon = descriptionAddon;
        return this;
    }

    public String getSlugAddon() {
        return slugAddon;
    }

    public ProductVersionDto setSlugAddon(String slugAddon) {
        this.slugAddon = slugAddon;
        return this;
    }

    public double getPrice() {
        return price;
    }

    public ProductVersionDto setPrice(double price) {
        this.price = price;
        return this;
    }

    public int getStock() {
        return stock;
    }

    public ProductVersionDto setStock(int stock) {
        this.stock = stock;
        return this;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public ProductVersionDto setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
        return this;
    }

    public Date getDeletedAt() {
        return deletedAt;
    }

    public ProductVersionDto setDeletedAt(Date deletedAt) {
        this.deletedAt = deletedAt;
        return this;
    }

    public ProductDto getProduct() {
        return product;
    }

    public ProductVersionDto setProduct(ProductDto product) {
        this.product = product;
        return this;
    }
}
