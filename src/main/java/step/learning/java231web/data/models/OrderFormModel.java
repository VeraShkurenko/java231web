package step.learning.java231web.data.models;

import java.util.List;
import java.util.UUID;

/**
 * Тіло запиту POST /cart (оформлення замовлення).
 * price - ціна за одиницю, яку бачив користувач: замовлення оформлюється
 * за цінами з БД, а розбіжність повертається як конфлікт
 * @author vira
 */
public class OrderFormModel {
    private static final int maxItems = 100;
    private static final int maxQuantity = 1000;

    private List<Item> cartItems;

    public List<Item> getCartItems() {
        return cartItems;
    }

    /**
     * Перевірка моделі: текст помилки або null, якщо все правильно
     */
    public String validate() {
        if (cartItems == null || cartItems.isEmpty()) {
            return "'cartItems' must be a non-empty array";
        }
        if (cartItems.size() > maxItems) {
            return "'cartItems' must contain at most " + maxItems + " items";
        }
        for (Item item : cartItems) {
            if (item == null || item.productVersionId == null) {
                return "'productVersionId' is required";
            }
            if (item.quantity == null || item.quantity < 1 || item.quantity > maxQuantity) {
                return "'quantity' must be an integer from 1 to " + maxQuantity;
            }
            if (item.price == null) {
                return "'price' is required";
            }
        }
        return cartItems.stream().map(Item::getProductVersionId).distinct().count()
                == cartItems.size() ? null : "'productVersionId' must be unique";
    }

    public static class Item {
        private UUID productVersionId;
        private Integer quantity;
        private Double price;

        public UUID getProductVersionId() {
            return productVersionId;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getPrice() {
            return price;
        }
    }
}
