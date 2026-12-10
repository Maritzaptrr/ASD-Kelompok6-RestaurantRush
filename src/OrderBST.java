import java.util.ArrayList;
import java.util.List;

/**
 * Order Database: Binary Search Tree dengan Order ID (String 4 digit) sebagai key.
 * Perbandingan memakai String.compareTo (leksikografis), konsisten dengan urutan numerik
 * karena format selalu 4 digit.
 *
 * Operasi: insert, search, inorderTraversal, collectOrders.
 * Tidak ada operasi delete: pesanan batal hanya diubah statusnya menjadi CANCELLED.
 */
public class OrderBST {
    private OrderNode root;
    private int size;

    /** Insert O(h). Mengembalikan false bila Order ID sudah terdaftar. */
    public boolean insert(Order order) {
        OrderNode newNode = new OrderNode(order);
        if (root == null) {
            root = newNode;
            size++;
            return true;
        }
        OrderNode current = root;
        while (true) {
            int cmp = order.getOrderId().compareTo(current.getKey());
            if (cmp == 0) {
                return false; // duplikat
            } else if (cmp < 0) {
                if (current.getLeft() == null) {
                    current.setLeft(newNode);
                    size++;
                    return true;
                }
                current = current.getLeft();
            } else {
                if (current.getRight() == null) {
                    current.setRight(newNode);
                    size++;
                    return true;
                }
                current = current.getRight();
            }
        }
    }

    /** Search O(h). Mengembalikan null bila tidak ditemukan. */
    public Order search(String orderId) {
        OrderNode current = root;
        while (current != null) {
            int cmp = orderId.compareTo(current.getKey());
            if (cmp == 0) {
                return current.getOrder();
            }
            current = (cmp < 0) ? current.getLeft() : current.getRight();
        }
        return null;
    }

    /** Inorder traversal O(n): seluruh pesanan terurut menaik berdasarkan Order ID. */
    public List<Order> inorderTraversal() {
        List<Order> result = new ArrayList<>();
        inorder(root, result);
        return result;
    }

    private void inorder(OrderNode node, List<Order> result) {
        if (node == null) {
            return;
        }
        inorder(node.getLeft(), result);
        result.add(node.getOrder());
        inorder(node.getRight(), result);
    }

    /**
     * Mengambil seluruh pesanan ke dalam array (urutan Order ID) sebagai bahan Selection Sort.
     * Struktur BST asli tidak berubah.
     */
    public Order[] collectOrders() {
        Order[] array = new Order[size];
        int[] index = {0};
        fillArray(root, array, index);
        return array;
    }

    private void fillArray(OrderNode node, Order[] array, int[] index) {
        if (node == null) {
            return;
        }
        fillArray(node.getLeft(), array, index);
        array[index[0]++] = node.getOrder();
        fillArray(node.getRight(), array, index);
    }

    public int size() { return size; }
    public boolean isEmpty() { return root == null; }
}
