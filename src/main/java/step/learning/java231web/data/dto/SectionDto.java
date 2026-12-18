package step.learning.java231web.data.dto;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Розділ товарів (section).
 * Поля узгоджені з фронтендом (IProductSection)
 * @author vira
 */
public class SectionDto {

    private UUID id;
    private String title;
    private String description;
    private String slug;
    private String imageUrl;
    private Date deletedAt;
    private List<ProductDto> products = new ArrayList<>();

    /**
     * Формування з поточного рядка ResultSet (без rs.next()).
     * Колонки очікуються з префіксом "s_" (див. SectionDao)
     */
    public static SectionDto fromResultSet(ResultSet rs) throws SQLException {
        return new SectionDto()
                .setId(UUID.fromString(rs.getString("s_id")))
                .setTitle(rs.getString("s_title"))
                .setDescription(rs.getString("s_description"))
                .setSlug(rs.getString("s_slug"))
                .setImageUrl(rs.getString("s_image_url"))
                .setDeletedAt(rs.getTimestamp("s_deleted_at"));
    }

    public UUID getId() {
        return id;
    }

    public SectionDto setId(UUID id) {
        this.id = id;
        return this;
    }

    public String getTitle() {
        return title;
    }

    public SectionDto setTitle(String title) {
        this.title = title;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public SectionDto setDescription(String description) {
        this.description = description;
        return this;
    }

    public String getSlug() {
        return slug;
    }

    public SectionDto setSlug(String slug) {
        this.slug = slug;
        return this;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public SectionDto setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
        return this;
    }

    public Date getDeletedAt() {
        return deletedAt;
    }

    public SectionDto setDeletedAt(Date deletedAt) {
        this.deletedAt = deletedAt;
        return this;
    }

    public List<ProductDto> getProducts() {
        return products;
    }

    public SectionDto setProducts(List<ProductDto> products) {
        this.products = products;
        return this;
    }
}
