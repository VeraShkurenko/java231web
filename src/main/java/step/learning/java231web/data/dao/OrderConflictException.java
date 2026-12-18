package step.learning.java231web.data.dao;

import java.util.List;
import step.learning.java231web.data.models.OrderConflictModel;

/**
 * Замовлення суперечить поточним цінам чи залишкам
 * @author vira
 */
public class OrderConflictException extends Exception {
    private final transient List<OrderConflictModel> conflicts;

    public OrderConflictException(List<OrderConflictModel> conflicts) {
        super("Order conflicts with current prices or stock");
        this.conflicts = conflicts;
    }

    public List<OrderConflictModel> getConflicts() {
        return conflicts;
    }
}
