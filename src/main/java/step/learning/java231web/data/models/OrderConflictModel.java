package step.learning.java231web.data.models;

import java.util.UUID;

/**
 * Позиція, через яку замовлення не може бути оформлене.
 * reason: "missing" - товару немає, "stock" - недостатньо на складі, "price" - змінилась ціна
 * @author vira
 */
public class OrderConflictModel {
    private final UUID productVersionId;
    private final String title;
    private final String reason;
    private final int stock;
    private final double price;

    public OrderConflictModel(UUID productVersionId, String title, String reason,
            int stock, double price) {
        this.productVersionId = productVersionId;
        this.title = title;
        this.reason = reason;
        this.stock = stock;
        this.price = price;
    }

    public UUID getProductVersionId() {
        return productVersionId;
    }

    public String getTitle() {
        return title;
    }

    public String getReason() {
        return reason;
    }

    public int getStock() {
        return stock;
    }

    public double getPrice() {
        return price;
    }
}
