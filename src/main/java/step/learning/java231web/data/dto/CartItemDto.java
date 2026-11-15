package step.learning.java231web.data.dto;

/**
 * Позиція кошика. Поля узгоджені з фронтендом (CartItem)
 * @author vira
 */
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class CartItemDto {

    private UUID id;
    private UUID cartId;
    private UUID productVersionId;
    private ProductVersionDto productVersion;
    private int quantity;
    private double price;

    /**
     * Формування з поточного рядка ResultSet (без rs.next()).
     * Колонки очікуються з префіксом "ci_" (див. CartDao)
     */
    public static CartItemDto fromResultSet(ResultSet rs) throws SQLException {
        String id = rs.getString("ci_id");
        if (id == null) {   // LEFT JOIN: кошик без позицій
            return null;
        }
        CartItemDto item = new CartItemDto();
        item.setId(UUID.fromString(id));
        item.setCartId(UUID.fromString(rs.getString("ci_cart_id")));
        item.setProductVersionId(UUID.fromString(rs.getString("ci_product_version_id")));
        item.setQuantity(rs.getInt("ci_quantity"));
        item.setPrice(rs.getDouble("ci_price"));
        item.setProductVersion(ProductVersionDto.fromResultSet(rs));
        return item;
    }

    public UUID getId() {
        return id;
    }

    public CartItemDto setId(UUID id) {
        this.id = id;
        return this;
    }

    public UUID getCartId() {
        return cartId;
    }

    public CartItemDto setCartId(UUID cartId) {
        this.cartId = cartId;
        return this;
    }

    public UUID getProductVersionId() {
        return productVersionId;
    }

    public CartItemDto setProductVersionId(UUID productVersionId) {
        this.productVersionId = productVersionId;
        return this;
    }

    public ProductVersionDto getProductVersion() {
        return productVersion;
    }

    public CartItemDto setProductVersion(ProductVersionDto productVersion) {
        this.productVersion = productVersion;
        return this;
    }

    public int getQuantity() {
        return quantity;
    }

    public CartItemDto setQuantity(int quantity) {
        this.quantity = quantity;
        return this;
    }

    public double getPrice() {
        return price;
    }

    public CartItemDto setPrice(double price) {
        this.price = price;
        return this;
    }
}
