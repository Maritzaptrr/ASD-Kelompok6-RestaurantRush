/**
 * Menyimpan data satu pesanan (Tabel 3.2 laporan).
 * Deadline = Arrival Time + Preparation Time.
 */
public class Order {
    private final String orderId;        // key BST, format 4 digit, mis. "0050"
    private final String menuName;
    private final int arrivalTime;
    private final int preparationTime;
    private final int deadline;
    private final int cookingDuration;   // total durasi seluruh tahapan resep
    private final String recipeId;       // penghubung ke RecipeGraph
    private int completedAt;             // -1 selama belum selesai
    private OrderStatus status;

    public Order(String orderId, String menuName, int arrivalTime, int preparationTime,
                 String recipeId, int cookingDuration) {
        this.orderId = orderId;
        this.menuName = menuName;
        this.arrivalTime = arrivalTime;
        this.preparationTime = preparationTime;
        this.deadline = arrivalTime + preparationTime;
        this.recipeId = recipeId;
        this.cookingDuration = cookingDuration;
        this.completedAt = -1;
        this.status = OrderStatus.PENDING;
    }

    public String getOrderId() { return orderId; }
    public String getMenuName() { return menuName; }
    public int getArrivalTime() { return arrivalTime; }
    public int getPreparationTime() { return preparationTime; }
    public int getDeadline() { return deadline; }
    public int getCookingDuration() { return cookingDuration; }
    public String getRecipeId() { return recipeId; }
    public int getCompletedAt() { return completedAt; }
    public OrderStatus getStatus() { return status; }

    public void setCompletedAt(int completedAt) { this.completedAt = completedAt; }
    public void setStatus(OrderStatus status) { this.status = status; }

    /** Pesanan aktif = masih bisa dimasak atau dibatalkan. */
    public boolean isActive() {
        return status == OrderStatus.PENDING || status == OrderStatus.IN_PROGRESS;
    }
}
