import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/** Antarmuka console Restaurant Rush: Kitchen Crisis. */
public class Main {
    private static final Scanner SC = new Scanner(System.in);
    private static final String LINE = "==============================================================";
    private static boolean closingNoticeShown = false;
private static final int LAST_ORDER_TIME = 57;

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printTitle();
            System.out.println("1. Mulai permainan");
            System.out.println("2. Aturan permainan");
            System.out.println("3. Keluar");
            String choice = ask("Pilih menu: ");

            switch (choice) {
                case "1":
                    playShift();
                    break;
                case "2":
                    printRules();
                    pause();
                    break;
                case "3":
                    System.out.println("Terima kasih sudah bermain!");
                    running = false;
                    break;
                default:
                    System.out.println("Pilihan tidak tersedia.");
                    pause();
            }
        }
    }

    /** Alur permainan tetap mengikuti logic RestaurantRush_v3. */
    private static void playShift() {
        GameManager gm = new GameManager();
        closingNoticeShown = false;
        System.out.println("\nShift dimulai. Anda bertugas sebagai Head Chef selama "
                + GameManager.SHIFT_DURATION + " menit.");
        boolean quit = false;

        // Shift hanya berakhir otomatis saat Game Time mencapai 60 menit.
        while (!quit) {
            gm.processArrivals();
            announceArrivals(gm);
            announceClosingIfNeeded(gm);

            if (gm.isTimeUp()) {
                break;
            }

            // Jika belum ada pesanan aktif, waktu maju otomatis ke kedatangan berikutnya.
            if (!gm.hasActiveOrders()) {
                int[] time = gm.autoAdvance();
                if (time[0] < time[1]) {
                    System.out.printf("\nBelum ada pesanan aktif. Waktu bergerak dari menit %d ke %d.%n",
                            time[0], time[1]);
                }
                continue;
            }

            printOrderBoard(gm);
            System.out.println("AKSI");
            System.out.println("1. Masak pesanan");
            System.out.println("2. Batalkan pesanan");
            System.out.println("0. Quit Game");
            String choice = ask("Pilih aksi: ");

            switch (choice) {
                case "1":
                    cookOrder(gm);
                    break;
                case "2":
                    cancelOrder(gm);
                    pause();
                    break;
                case "0":
                    if (ask("Keluar sekarang tanpa hasil menang/kalah? (y/n): ").equalsIgnoreCase("y")) {
                        quit = true;
                    }
                    break;
                default:
                    System.out.println("Pilihan tidak tersedia.");
                    pause();
            }
        }

        if (quit) {
            System.out.println("\nPermainan dihentikan. Skor tidak dievaluasi.");
        } else {
            gm.finalizeShift();
            showFinalResult(gm);
            pause();
        }
    }

    private static void cancelOrder(GameManager gm) {
        String id = normalizeId(ask("Masukkan Order ID yang akan dibatalkan: "));
        Order order = gm.findOrder(id);
        if (order == null) {
            System.out.println("Pesanan " + id + " tidak ditemukan.");
            return;
        }
        if (!order.isActive()) {
            System.out.println("Pesanan berstatus " + order.getStatus() + " dan tidak dapat dibatalkan.");
            return;
        }
        if (!ask("Batalkan pesanan " + id + "? Penalti -100 poin (y/n): ").equalsIgnoreCase("y")) {
            System.out.println("Pembatalan dibatalkan.");
            return;
        }
        gm.cancelOrder(order);
        System.out.println("Pesanan dibatalkan. Skor sekarang: " + gm.getScore());
    }

    private static void cookOrder(GameManager gm) {
        String id = normalizeId(ask("Masukkan Order ID yang akan dimasak: "));
        Order order = gm.findOrder(id);
        if (order == null) {
            System.out.println("Pesanan " + id + " tidak ditemukan.");
            pause();
            return;
        }
        if (!order.isActive()) {
            System.out.println("Pesanan berstatus " + order.getStatus() + " dan tidak dapat dimasak.");
            pause();
            return;
        }

        OrderProgress progress = gm.startCooking(order);
        String notice = "Pilih salah satu tahapan berstatus READY.";
        while (true) {
            clearConsole();
            printCookingScreen(gm, order, progress, notice);
            String input = ask("Pilih Step ID (0 untuk kembali): ").toUpperCase();
            if (input.equals("0")) {
                return;
            }

            int before = gm.getGameTime();
            GameManager.StepResult result = gm.executeStep(order, input);
            int after = gm.getGameTime();

            switch (result) {
                case INVALID_STEP:
                    notice = "ID tahapan tidak ditemukan pada resep ini.";
                    break;
                case STEP_NOT_AVAILABLE:
                    notice = "Tahapan belum tersedia atau sudah selesai. Periksa status READY.";
                    break;
                case STEP_DONE:
                    notice = "Tahapan " + input + " selesai. Waktu " + before + " -> " + after
                            + " menit. Pilih tahapan READY berikutnya.";
                    break;
                case ORDER_ON_TIME:
                    notice = "PESANAN SELESAI TEPAT WAKTU! +" + GameManager.POINTS_ON_TIME + " poin.";
                    break;
                case ORDER_LATE:
                    notice = "PESANAN SELESAI TERLAMBAT. +" + GameManager.POINTS_LATE + " poin.";
                    break;
                case ORDER_AFTER_SHIFT:
                    notice = "Batas shift terlewati saat memasak. Pesanan akan dievaluasi saat shift ditutup.";
                    break;
                default:
                    notice = "";
                    break;
            }

            announceArrivals(gm);
            announceClosingIfNeeded(gm);

            if (gm.isTimeUp()) {
                System.out.println("\nBatas shift " + GameManager.SHIFT_DURATION
                        + " menit telah tercapai. Cooking Station ditutup.");
                pause();
                return;
            }

            if (result == GameManager.StepResult.ORDER_ON_TIME
                    || result == GameManager.StepResult.ORDER_LATE
                    || result == GameManager.StepResult.ORDER_AFTER_SHIFT) {
                pause();
                return;
            }
        }
    }

    /**
     * Cooking Station diperbarui sebagai satu layar, bukan mencetak ulang tabel
     * di bawah tampilan sebelumnya. Semua status graph tetap ditampilkan agar
     * dependensi tahapan dapat dipahami pemain.
     */
    private static void printCookingScreen(GameManager gm, Order order,
                                           OrderProgress progress, String notice) {
        printTitle();
        printDashboard(gm);
        System.out.println("COOKING STATION");
        System.out.println(LINE);
        System.out.printf("Order %s | %s | Deadline: %d | Status: %s%n",
                order.getOrderId(), order.getMenuName(), order.getDeadline(),
                gm.getDisplayStatus(order));
        System.out.printf("Progress: %d/%d tahap selesai%n",
                progress.getCompletedCount(), progress.getGraph().getStepCount());
        printProgressBar(progress.getCompletedCount(), progress.getGraph().getStepCount());
        System.out.println();

        System.out.printf("%-5s %-43s %-8s %s%n", "ID", "RECIPE STEP", "DURATION", "STATUS");
        System.out.println("-".repeat(70));
        Set<String> ready = new HashSet<>(progress.getAvailableSteps());
        for (RecipeStep step : progress.getGraph().getSteps()) {
            String status = progress.isCompleted(step.getStepId()) ? "DONE"
                    : ready.contains(step.getStepId()) ? "READY" : "LOCKED";
            System.out.printf("%-5s %-43s %-8s %s%n", step.getStepId(), step.getStepName(),
                    step.getDuration() + "m", status);
        }
        System.out.println();
        System.out.println("Keterangan: DONE = selesai | READY = dapat dikerjakan | LOCKED = menunggu prasyarat");
        System.out.println("INFO: " + notice);
        System.out.println();
    }

    private static void printProgressBar(int completed, int total) {
        int width = 20;
        int filled = total == 0 ? 0 : completed * width / total;
        System.out.print("[");
        for (int i = 0; i < width; i++) {
            System.out.print(i < filled ? "#" : "-");
        }
        System.out.println("]");
    }

    /** Membersihkan layar terminal sebelum menggambar ulang Cooking Station. */
    private static void clearConsole() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    /** Order Board mempertahankan tabel ringkas kode lama, termasuk durasi total memasak. */
    private static void printOrderBoard(GameManager gm) {
        printTitle();
        printDashboard(gm);
        System.out.println("ORDER BOARD  |  Deadline terdekat");
        System.out.println(LINE);

        List<Order> activeOrders = gm.getActiveBoard();
        System.out.printf("%-7s %-18s %-10s %-9s %s%n",
                "ID", "MENU", "DEADLINE", "DURASI", "STATUS");
        System.out.println("-".repeat(62));
        for (Order order : activeOrders) {
            System.out.printf("%-7s %-18s %-10d %-9s %s%n",
                    order.getOrderId(), order.getMenuName(), order.getDeadline(),
                    order.getCookingDuration() + " mnt", gm.getDisplayStatus(order));
        }
        if (activeOrders.isEmpty()) {
            System.out.println("Tidak ada pesanan aktif.");
        }
        System.out.println();
    }

    private static void printDashboard(GameManager gm) {
        int time = Math.min(gm.getGameTime(), GameManager.SHIFT_DURATION);
        System.out.printf("TIME %02d/%02d     SCORE %d/%d%n",
                time, GameManager.SHIFT_DURATION, gm.getScore(), GameManager.WIN_SCORE);
        System.out.println(LINE);
    }

    private static void announceArrivals(GameManager gm) {
        for (Order order : gm.drainNewArrivals()) {
            System.out.printf("\n[PESANAN BARU] %s - %s | Tiba menit %d | Deadline menit %d | Durasi %d menit%n",
                    order.getOrderId(), order.getMenuName(), order.getArrivalTime(),
                    order.getDeadline(), order.getCookingDuration());
        }
    }

    private static void announceClosingIfNeeded(GameManager gm) {
    if (gm.getGameTime() >= LAST_ORDER_TIME
            && !closingNoticeShown) {

        System.out.println();
        System.out.println("==============================================================");
        System.out.println("                 RESTAURANT CLOSING NOTICE");
        System.out.println("==============================================================");
        System.out.println("Waktu operasional restoran hampir berakhir!");
        System.out.println("Restoran tidak lagi menerima pesanan baru.");
        System.out.println("Segera selesaikan pesanan yang masih tersisa.");
        System.out.println("Restoran akan tutup pada menit ke-60.");
        System.out.println("==============================================================");

        closingNoticeShown = true;
    }
}

    private static void showFinalResult(GameManager gm) {
        printTitle();
        System.out.println("SHIFT SELESAI");
        System.out.println(LINE);
        printDashboard(gm);
        printOrderTable(gm);
        System.out.println();
        System.out.println("RINGKASAN SHIFT");
        System.out.println("Tepat waktu : " + gm.getOnTimeCount());
        System.out.println("Terlambat   : " + gm.getLateCount());
        System.out.println("Dibatalkan  : " + gm.getCancelledCount());
        System.out.println("Belum selesai dan OVERDUE: " + gm.getOverdueUnfinishedCount() + " (-100 poin per pesanan).");
        System.out.println("Belum selesai tetapi belum OVERDUE: 0 poin.");
        System.out.println();
        System.out.println(gm.isWin() ? "HASIL: YOU WIN!" : "HASIL: GAME OVER");
        System.out.println("Skor akhir: " + gm.getScore() + " poin");
        if (gm.getScore() >= GameManager.THREE_STAR_SCORE) {
            System.out.println("REWARD: 3 STARS - PERFECT SCORE");
            System.out.println("Title: Perfect Chef | Achievement: Perfect Score");
            System.out.println("Perfect performance! You reached the 800-point milestone.");
        } else if (gm.getScore() >= GameManager.WIN_SCORE) {
            System.out.println("REWARD: 2 STARS - SKILLED CHEF");
            System.out.println("Title: Skilled Chef");
            System.out.println("Great job! You reached the winning score. Keep improving for Perfect Score!");
        } else {
            System.out.println("REWARD: 0 STARS - SHIFT FAILED");
            System.out.println("You did not reach the target score. Learn from this shift and try again!");
        }
        System.out.println(LINE);
    }

    private static void printOrderTable(GameManager gm) {
        List<Order> orders = gm.getBst().inorderTraversal();
        System.out.printf("%-7s %-18s %-10s %-9s %s%n",
                "ID", "MENU", "DEADLINE", "DURASI", "STATUS");
        System.out.println("-".repeat(62));
        for (Order order : orders) {
            System.out.printf("%-7s %-18s %-10d %-9s %s%n",
                    order.getOrderId(), order.getMenuName(), order.getDeadline(),
                    order.getCookingDuration() + " mnt", gm.getDisplayStatus(order));
        }
    }

    private static void printRules() {
        printTitle();
        System.out.println("ATURAN PERMAINAN");
        System.out.println("1. Anda mengelola restoran selama 60 menit waktu permainan.");
        System.out.println("2. Pesanan datang bertahap sesuai jadwal permainan.");
        System.out.println("3. Deadline = waktu kedatangan + preparation time.");
        System.out.println("4. Tahapan READY dapat dipilih; tahapan LOCKED menunggu prasyarat.");
        System.out.println("5. Selesai tepat waktu: +100 poin; terlambat: +50 poin.");
        System.out.println("6. Pesanan dibatalkan: -100 poin.");
        System.out.println("7. Belum selesai dan OVERDUE saat shift berakhir: -100 poin.");
        System.out.println("8. Belum selesai tetapi belum OVERDUE saat shift berakhir: 0 poin.");
        System.out.println("9. Jika tidak ada pesanan aktif, waktu maju otomatis ke kedatangan berikutnya.");
        System.out.println("10. Skor 700-799: menang 2 bintang; skor 800 atau lebih: Perfect Win (3 bintang); di bawah 700: kalah.");
        System.out.println("11. Shift berakhir otomatis pada menit ke-60; Quit Game keluar tanpa evaluasi skor.");
        System.out.println("12. Order ID dapat diketik tanpa nol di depan (contoh: 50 untuk 0050).");
    }

    private static void printTitle() {
        System.out.println();
        System.out.println(LINE);
        System.out.println("             RESTAURANT RUSH: KITCHEN CRISIS");
        System.out.println(LINE);
    }

    private static String normalizeId(String raw) {
        String value = raw.trim();
        if (value.matches("\\d{1,4}")) {
            return String.format("%04d", Integer.parseInt(value));
        }
        return value;
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        if (!SC.hasNextLine()) {
            System.out.println();
            System.exit(0);
        }
        return SC.nextLine().trim();
    }

    private static void pause() {
        ask("\nTekan ENTER untuk melanjutkan...");
    }
}
