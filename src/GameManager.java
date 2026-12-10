import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Game Management: mengelola Game Time, kedatangan pesanan, skor, dan status shift.
 * Class ini hanya berisi logika permainan; seluruh input dan output console ada di Main.
 */
public class GameManager {
    public static final int SHIFT_DURATION = 60;
    public static final int WIN_SCORE = 700;
    public static final int THREE_STAR_SCORE = 800;
    public static final int POINTS_OVERDUE_UNFINISHED = -100;
    public static final int POINTS_ON_TIME = 100;
    public static final int POINTS_LATE = 50;
    public static final int POINTS_CANCEL = -100;

    /** Hasil upaya mengerjakan satu tahapan memasak. */
    public enum StepResult {
        INVALID_STEP,            // Step ID tidak ada pada resep
        STEP_NOT_AVAILABLE,      // prasyarat belum terpenuhi atau tahapan sudah selesai
        STEP_DONE,               // tahapan selesai, pesanan belum selesai
        ORDER_ON_TIME,           // pesanan selesai, +100
        ORDER_LATE,              // pesanan selesai setelah deadline, +50
        ORDER_AFTER_SHIFT        // seluruh tahapan selesai tetapi melewati batas shift, tidak dihitung
    }

    // Jadwal final hasil balancing: arrival time dan deadline bersifat absolut.
    // Preparation time dihitung sebagai deadline - arrival time karena Order
    // menyimpan deadline melalui rumus Arrival Time + Preparation Time.
    // Jadwal Shift 03 hasil simulasi dan kesepakatan terakhir.
    // Deadline = Arrival Time + Preparation Time.
    // Urutan array dijaga berdasarkan Arrival Time agar processArrivals() bekerja benar.
    private static final String[] SCHEDULE_IDS =
            {"0050", "0020", "0080", "0035", "0065", "0090", "0005", "0010"};
   private static final String[] SCHEDULE_MENUS =
        {"Steak", "Fried Rice", "Pasta", "Chicken Soup",
         "Fried Rice", "Fried Rice", "Pasta", "Fried Rice"};
    private static final int[] SCHEDULE_ARRIVALS = {0, 0, 2, 12, 18, 26, 26, 50};
    // Preparation Time: deadline dikurangi arrival time.
    private static final int[] SCHEDULE_PREP = {30, 31, 13, 42, 37, 10, 17, 10};

    private int gameTime;
    private int score;
    private int onTimeCount;
    private int lateCount;
    private int cancelledCount;
    private int overdueUnfinishedCount;
    private boolean shiftFinalized;

    private final OrderBST bst = new OrderBST();
    private final List<Order> incoming = new ArrayList<>();        // belum masuk BST, urut menurut arrival
    private final List<Order> newArrivals = new ArrayList<>();     // penampung notifikasi untuk Main
    private final Map<String, OrderProgress> progressMap = new HashMap<>();

    public GameManager() {
        for (int i = 0; i < SCHEDULE_IDS.length; i++) {
            RecipeGraph graph = RecipeBook.getByMenu(SCHEDULE_MENUS[i]);
            incoming.add(new Order(SCHEDULE_IDS[i], SCHEDULE_MENUS[i], SCHEDULE_ARRIVALS[i],
                    SCHEDULE_PREP[i], graph.getRecipeId(), graph.getTotalDuration()));
        }
    }

    // ---------------------------------------------------------------- waktu dan kedatangan

    /** Memasukkan ke BST semua pesanan yang Arrival Time-nya <= Game Time (status PENDING). */
    public void processArrivals() {
        while (!incoming.isEmpty() && incoming.get(0).getArrivalTime() <= gameTime) {
            Order order = incoming.remove(0);
            if (bst.insert(order)) {
                newArrivals.add(order);
            }
        }
    }

    public List<Order> drainNewArrivals() {
        List<Order> copy = new ArrayList<>(newArrivals);
        newArrivals.clear();
        return copy;
    }

    public boolean isTimeUp() {
        return gameTime >= SHIFT_DURATION;
    }

    public boolean hasActiveOrders() {
        for (Order order : bst.inorderTraversal()) {
            if (order.isActive()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Dipanggil saat tidak ada pesanan yang dapat dipilih. Memajukan Game Time sampai kedatangan
     * berikutnya atau batas shift. Mengembalikan {waktuLama, waktuBaru}.
     */
    public int[] autoAdvance() {
        int from = gameTime;
        int target = SHIFT_DURATION;
        if (!incoming.isEmpty()) {
            target = Math.min(target, incoming.get(0).getArrivalTime());
        }
        gameTime = Math.max(gameTime, target);
        return new int[]{from, gameTime};
    }

    // ---------------------------------------------------------------- pesanan

    /**
     * Order Board aktif: hanya pesanan PENDING / IN_PROGRESS, diurutkan dengan Selection Sort
     * berdasarkan deadline terdekat. Tie-breaker bila deadline sama: Order ID lebih kecil
     * (lihat OrderSorter). Pesanan COMPLETED / CANCELLED otomatis tidak ikut tampil.
     */
    public List<Order> getActiveBoard() {
        Order[] all = bst.collectOrders();          // salinan array, BST tidak berubah
        OrderSorter.selectionSortByDeadline(all);
        List<Order> active = new ArrayList<>();
        for (Order order : all) {
            if (order.isActive()) {
                active.add(order);
            }
        }
        return active;
    }

    public Order findOrder(String orderId) {
        return bst.search(orderId);
    }

    /** Set IN_PROGRESS, muat graph resep, dan hitung in-degree (hanya sekali per pesanan). */
    public OrderProgress startCooking(Order order) {
        if (order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.IN_PROGRESS);
        }
        OrderProgress progress = progressMap.get(order.getOrderId());
        if (progress == null) {
            progress = new OrderProgress(RecipeBook.get(order.getRecipeId()));
            progressMap.put(order.getOrderId(), progress);
        }
        return progress;
    }

    public OrderProgress getProgress(String orderId) {
        return progressMap.get(orderId);
    }

    /**
     * Mengerjakan satu tahapan. Bila valid: Game Time bertambah, tahapan
     * ditandai selesai, in-degree diperbarui, lalu pesanan yang telah tiba dimasukkan ke BST.
     * Bila seluruh tahapan selesai, skor dihitung dari perbandingan waktu selesai dan deadline,
     * selama penyelesaian tidak melewati batas shift.
     */
    public StepResult executeStep(Order order, String stepId) {
        OrderProgress progress = progressMap.get(order.getOrderId());
        RecipeStep step = progress.getGraph().getStep(stepId);
        if (step == null) {
            return StepResult.INVALID_STEP;
        }
        if (!progress.isAvailable(stepId)) {
            return StepResult.STEP_NOT_AVAILABLE;
        }

        gameTime += step.getDuration();
        progress.complete(stepId);
        processArrivals();

        if (!progress.isAllCompleted()) {
            return StepResult.STEP_DONE;
        }
        if (gameTime > SHIFT_DURATION) {
            return StepResult.ORDER_AFTER_SHIFT; // tetap aktif; hasil akhir ditentukan saat shift ditutup
        }
        order.setCompletedAt(gameTime);
        order.setStatus(OrderStatus.COMPLETED);
        if (gameTime <= order.getDeadline()) {
            score += POINTS_ON_TIME;
            onTimeCount++;
            return StepResult.ORDER_ON_TIME;
        }
        score += POINTS_LATE;
        lateCount++;
        return StepResult.ORDER_LATE;
    }

    /** Membatalkan pesanan aktif: status CANCELLED dan -100 poin. Tidak memakan waktu. */
    public boolean cancelOrder(Order order) {
        if (!order.isActive()) {
            return false;
        }
        order.setStatus(OrderStatus.CANCELLED);
        score += POINTS_CANCEL;
        cancelledCount++;
        progressMap.remove(order.getOrderId());
        return true;
    }

    /**
     * Menetapkan penalti akhir untuk pesanan yang masih aktif dan sudah melewati deadline.
     * Dipanggil satu kali saat shift berakhir. Pesanan aktif yang deadline-nya belum lewat
     * tidak mendapat poin maupun penalti. Pesanan yang dibatalkan tidak dihitung lagi.
     */
    public void finalizeShift() {
        if (shiftFinalized) {
            return;
        }
        for (Order order : bst.inorderTraversal()) {
            if (order.isActive() && gameTime > order.getDeadline()) {
                score += POINTS_OVERDUE_UNFINISHED;
                overdueUnfinishedCount++;
            }
        }
        shiftFinalized = true;
    }

    /** Status tampilan sesuai kesepakatan: hanya PENDING atau OVERDUE untuk pesanan aktif. */
    public String getDisplayStatus(Order order) {
        if (!order.isActive()) {
            return order.getStatus().name();
        }
        return gameTime > order.getDeadline() ? "OVERDUE" : "PENDING";
    }

    // ---------------------------------------------------------------- getter

    public int getGameTime() { return gameTime; }
    public int getScore() { return score; }
    public int getOnTimeCount() { return onTimeCount; }
    public int getLateCount() { return lateCount; }
    public int getCancelledCount() { return cancelledCount; }
    public int getOverdueUnfinishedCount() { return overdueUnfinishedCount; }
    public boolean isWin() { return score >= WIN_SCORE; }

    /**
     * Reward berdasarkan skor akhir:
     * - Di bawah 700: kalah (0 bintang).
     * - 700–799: menang (2 bintang).
     * - 800 atau lebih: menang dengan performa terbaik (3 bintang).
     */
    public int getRewardStars() {
        if (score < WIN_SCORE) {
            return 0;
        }
        return score >= THREE_STAR_SCORE ? 3 : (score >= WIN_SCORE ? 2 : 0);
    }

    public String getRewardTitle() {
        switch (getRewardStars()) {
            case 3:  return "MASTER CHEF";
            case 2:  return "SKILLED CHEF";
            default: return null;
        }
    }
    public OrderBST getBst() { return bst; }
}
