/**
 * Node pada Binary Search Tree. Menyimpan satu Order serta referensi left dan right.
 * Key node adalah orderId.
 */
public class OrderNode {
    private final Order order;
    private OrderNode left;
    private OrderNode right;

    public OrderNode(Order order) {
        this.order = order;
    }

    public Order getOrder() { return order; }
    public String getKey() { return order.getOrderId(); }

    public OrderNode getLeft() { return left; }
    public OrderNode getRight() { return right; }
    public void setLeft(OrderNode left) { this.left = left; }
    public void setRight(OrderNode right) { this.right = right; }
}
