/**
 * Order Board: Selection Sort manual untuk mengurutkan pesanan berdasarkan deadline
 * (terdekat lebih dulu). Kompleksitas O(n^2). Bila deadline sama, urut menurut Order ID.
 */
public final class OrderSorter {

    private OrderSorter() {
    }

    public static void selectionSortByDeadline(Order[] orders) {
        int n = orders.length;
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                if (isBefore(orders[j], orders[minIndex])) {
                    minIndex = j;
                }
            }
            if (minIndex != i) {
                Order temp = orders[i];
                orders[i] = orders[minIndex];
                orders[minIndex] = temp;
            }
        }
    }

    private static boolean isBefore(Order a, Order b) {
        if (a.getDeadline() != b.getDeadline()) {
            return a.getDeadline() < b.getDeadline();
        }
        return a.getOrderId().compareTo(b.getOrderId()) < 0;
    }
}
