package step.learning.java231web.data.dto;

/**
 * Кошик (замовлення). Поля узгоджені з фронтендом (CartType)
 * @author vira
 */
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class CartDto {

    private UUID id;
    private UUID userId;
    private Date createDt;
    private Date deleteDt;
    private Date orderDt;
    private double price;
    private List<CartItemDto> cartItems = new ArrayList<>();

    /**
     * Формування з поточного рядка ResultSet (без rs.next()).
     * Колонки очікуються з префіксом "c_" (див. CartDao)
     */
    public static CartDto fromResultSet(ResultSet rs) throws SQLException {
        CartDto cart = new CartDto();
        cart.setId(UUID.fromString(rs.getString("c_id")));
        cart.setUserId(UUID.fromString(rs.getString("c_user_id")));
        cart.setCreateDt(rs.getTimestamp("c_create_dt"));
        cart.setDeleteDt(rs.getTimestamp("c_delete_dt"));
        cart.setOrderDt(rs.getTimestamp("c_order_dt"));
        cart.setPrice(rs.getDouble("c_price"));
        return cart;
    }

    public UUID getId() {
        return id;
    }

    public CartDto setId(UUID id) {
        this.id = id;
        return this;
    }

    public UUID getUserId() {
        return userId;
    }

    public CartDto setUserId(UUID userId) {
        this.userId = userId;
        return this;
    }

    public Date getCreateDt() {
        return createDt;
    }

    public CartDto setCreateDt(Date createDt) {
        this.createDt = createDt;
        return this;
    }

    public Date getDeleteDt() {
        return deleteDt;
    }

    public CartDto setDeleteDt(Date deleteDt) {
        this.deleteDt = deleteDt;
        return this;
    }

    public Date getOrderDt() {
        return orderDt;
    }

    public CartDto setOrderDt(Date orderDt) {
        this.orderDt = orderDt;
        return this;
    }

    public double getPrice() {
        return price;
    }

    public CartDto setPrice(double price) {
        this.price = price;
        return this;
    }

    public List<CartItemDto> getCartItems() {
        return cartItems;
    }

    public CartDto setCartItems(List<CartItemDto> cartItems) {
        this.cartItems = cartItems;
        return this;
    }
}
