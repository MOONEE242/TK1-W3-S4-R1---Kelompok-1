import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Kelas utama (yang ada main-nya). Isinya cuma menu dan tampilan,
 * logika produk dan transaksinya ada di ProductManager dan TransactionManager.
 */
public class RetailStoreApp {
    private ProductManager productManager;
    private TransactionManager transactionManager;
    private InputHelper input;

    public RetailStoreApp(Scanner scanner) {
        this.productManager = new ProductManager();
        this.transactionManager = new TransactionManager();
        this.input = new InputHelper(scanner);
        productManager.loadSampleData();   // isi 16 produk contoh
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            RetailStoreApp app = new RetailStoreApp(scanner);
            app.run();
        } catch (NoSuchElementException e) {
            // muncul kalau input habis, misalnya user pencet Ctrl+D (Linux/Mac) atau Ctrl+Z (Windows)
            System.out.println("\nInput berakhir. Program ditutup.");
        } finally {
            scanner.close();   // di finally biar Scanner tetap ditutup walaupun ada error
        }
    }

    /** Menu utama, muter terus sampai user pilih 0. */
    public void run() {
        boolean running = true;
        while (running) {
            printHeader("SISTEM MANAJEMEN TOKO RETAIL (TR) - BANDUNG");
            System.out.println("1. Manajemen Produk");
            System.out.println("2. Transaksi Penjualan Baru");
            System.out.println("3. Laporan & Analitik");
            System.out.println("0. Keluar");
            int choice = input.readIntInRange("Pilih menu: ", 0, 3);

            switch (choice) {
                case 1:
                    productMenu();
                    break;
                case 2:
                    newTransaction();
                    break;
                case 3:
                    reportMenu();
                    break;
                case 0:
                    running = false;
                    System.out.println("Terima kasih. Sampai jumpa!");
                    break;
                default:
                    System.out.println("Pilihan tidak dikenal.");
            }
        }
    }

    // ---------- 1. Manajemen produk ----------

    private void productMenu() {
        boolean back = false;
        while (!back) {
            printHeader("MANAJEMEN PRODUK");
            System.out.println("1. Tampilkan semua produk");
            System.out.println("2. Cari produk berdasarkan nama");
            System.out.println("3. Cari produk berdasarkan kategori");
            System.out.println("4. Tambah produk baru");
            System.out.println("5. Tambah stok (restock)");
            System.out.println("0. Kembali ke menu utama");
            int choice = input.readIntInRange("Pilih menu: ", 0, 5);

            switch (choice) {
                case 1:
                    printProductTable("DAFTAR SEMUA PRODUK", productManager.getProducts());
                    input.pause();
                    break;
                case 2:
                    searchByName();
                    break;
                case 3:
                    searchByCategory();
                    break;
                case 4:
                    addNewProduct();
                    break;
                case 5:
                    restockProduct();
                    break;
                case 0:
                    back = true;
                    break;
            }
        }
    }

    private void searchByName() {
        String keyword = input.readNonEmpty("Masukkan nama produk yang dicari: ");
        ArrayList<Product> result = productManager.searchByName(keyword);
        if (result.isEmpty()) {
            System.out.println("Tidak ada produk dengan nama mengandung \"" + keyword + "\".");
        } else {
            printProductTable("HASIL PENCARIAN: \"" + keyword + "\"", result);
        }
        input.pause();
    }

    private void searchByCategory() {
        ArrayList<String> categories = productManager.getCategories();
        System.out.println("Kategori tersedia:");
        for (int i = 0; i < categories.size(); i++) {
            System.out.println((i + 1) + ". " + categories.get(i));
        }
        int choice = input.readIntInRange("Pilih nomor kategori: ", 1, categories.size());
        String category = categories.get(choice - 1);

        printProductTable("PRODUK KATEGORI " + category.toUpperCase(),
                productManager.searchByCategory(category));
        input.pause();
    }

    private void addNewProduct() {
        System.out.println("\n-- Tambah Produk Baru (ID otomatis: " + productManager.generateNextId() + ") --");
        String name = input.readNonEmpty("Masukkan nama produk   : ");
        String category = input.readNonEmpty("Masukkan kategori      : ");
        double price = input.readPositiveDouble("Masukkan harga (Rp)    : ");
        int stock = input.readIntInRange("Masukkan stok awal     : ", 0, 1_000_000);

        // "makanan" atau "MAKANAN" disamain jadi "Makanan", biar kategorinya gak kepecah
        category = category.substring(0, 1).toUpperCase() + category.substring(1).toLowerCase();

        Product p = productManager.addProduct(name, category, price, stock);
        System.out.println("Produk berhasil ditambahkan:");
        System.out.println(p);
        input.pause();
    }

    private void restockProduct() {
        String id = input.readNonEmpty("Masukkan ID produk: ");
        try {
            Product p = productManager.findById(id);
            System.out.println("Produk: " + p.getName() + " | Stok sekarang: " + p.getStock());
            int qty = input.readIntInRange("Jumlah tambahan stok: ", 1, 1_000_000);
            p.addStock(qty);
            System.out.println("Stok " + p.getName() + " sekarang: " + p.getStock());
        } catch (ProductNotFoundException e) {
            System.out.println("  [!] " + e.getMessage());
        }
        input.pause();
    }

    // ---------- 2. Transaksi penjualan ----------

    private void newTransaction() {
        Transaction trx = new Transaction();
        printHeader("TRANSAKSI BARU - " + trx.getId());
        System.out.println("Ketik ID produk untuk menambah item.");
        System.out.println("Ketik  L  untuk lihat daftar produk, H untuk hapus item,");
        System.out.println("       S  untuk selesai & bayar, B untuk batalkan transaksi.");

        // terus minta input sampai kasir ketik S (bayar) atau B (batal)
        while (true) {
            String cmd = input.readNonEmpty("\nMasukkan kode produk / perintah: ").toUpperCase();

            if (cmd.equals("L")) {
                printProductTable("DAFTAR PRODUK", productManager.getProducts());
            } else if (cmd.equals("H")) {
                String id = input.readNonEmpty("ID produk yang dihapus dari keranjang: ");
                System.out.println(trx.removeItem(id) ? "Item dihapus." : "Item tidak ada di keranjang.");
                printCart(trx);
            } else if (cmd.equals("B")) {
                System.out.println("Transaksi dibatalkan. Stok tidak berubah.");
                input.pause();
                return;
            } else if (cmd.equals("S")) {
                if (trx.isEmpty()) {
                    System.out.println("  [!] Keranjang masih kosong. Tambahkan produk dulu atau ketik B untuk batal.");
                } else {
                    break;   // lanjut ke pembayaran
                }
            } else {
                addItemToCart(trx, cmd);
            }
        }

        // keranjang udah final, tampilkan total terus lanjut bayar
        printCart(trx);
        if (trx.getDiscountRate() > 0) {
            System.out.println("Selamat! Belanja memenuhi syarat diskon "
                    + (int) (trx.getDiscountRate() * 100) + "%.");
        } else {
            System.out.println("Info: belanja min. " + Formatter.rupiah(Transaction.DISKON_KECIL_MIN)
                    + " dapat diskon 5%, min. " + Formatter.rupiah(Transaction.DISKON_BESAR_MIN) + " diskon 10%.");
        }

        Payment payment = processPayment(trx.getTotal());
        if (payment == null) {
            System.out.println("Transaksi dibatalkan. Stok tidak berubah.");
            input.pause();
            return;
        }
        trx.setPayment(payment);

        try {
            transactionManager.completeTransaction(trx);
            System.out.println("\nTransaksi berhasil! Berikut struknya:\n");
            System.out.println(trx.toReceipt());
        } catch (InsufficientStockException e) {
            System.out.println("  [!] Transaksi gagal: " + e.getMessage());
        }
        input.pause();
    }

    /** Kalau ID salah atau stok kurang, cukup tampilkan pesan. Transaksinya tetap jalan. */
    private void addItemToCart(Transaction trx, String productId) {
        try {
            Product p = productManager.findById(productId);
            System.out.println("  " + p.getName() + " | " + Formatter.rupiah(p.getPrice())
                    + " | stok: " + p.getStock());
            int qty = input.readIntInRange("  Jumlah beli: ", 1, 1_000_000);
            trx.addItem(p, qty);
            System.out.println("  + " + qty + " x " + p.getName() + " masuk keranjang.");
            printCart(trx);
        } catch (ProductNotFoundException | InsufficientStockException e) {
            System.out.println("  [!] " + e.getMessage());
        }
    }

    /**
     * Return null kalau kasir pilih 0 (batal).
     * Kalau pembayaran ditolak (misal uang kurang), kasir bisa pilih metode lagi.
     */
    private Payment processPayment(double total) {
        System.out.println("\nTotal yang harus dibayar: " + Formatter.rupiah(total));
        System.out.println("Metode pembayaran:");
        System.out.println("1. Tunai");
        System.out.println("2. Transfer");
        System.out.println("0. Batalkan transaksi");

        while (true) {
            int method = input.readIntInRange("Pilih metode: ", 0, 2);
            try {
                if (method == 1) {
                    double cash = input.readPositiveDouble("Masukkan uang diterima (Rp): ");
                    return new CashPayment(total, cash);
                } else if (method == 2) {
                    String bank = input.readNonEmpty("Nama bank pengirim      : ");
                    String ref = input.readNonEmpty("Nomor referensi transfer: ");
                    return new TransferPayment(total, bank, ref);
                } else {
                    return null;
                }
            } catch (InvalidPaymentException e) {
                System.out.println("  [!] " + e.getMessage());
                System.out.println("  Silakan pilih metode pembayaran lagi.");
            }
        }
    }

    private void printCart(Transaction trx) {
        System.out.println("\n--- Keranjang " + trx.getId() + " ---");
        if (trx.isEmpty()) {
            System.out.println("(kosong)");
            return;
        }
        for (TransactionItem item : trx.getItems()) {
            System.out.println(item);
        }
        System.out.printf("%-20s %25s%n", "Subtotal", Formatter.rupiah(trx.getSubtotal()));
        System.out.printf("%-20s %25s%n", "Diskon (" + (int) (trx.getDiscountRate() * 100) + "%)",
                "-" + Formatter.rupiah(trx.getDiscountAmount()));
        System.out.printf("%-20s %25s%n", "Total", Formatter.rupiah(trx.getTotal()));
    }

    // ---------- 3. Laporan & analitik ----------

    private void reportMenu() {
        boolean back = false;
        while (!back) {
            printHeader("LAPORAN & ANALITIK");
            System.out.println("1. Ringkasan penjualan harian");
            System.out.println("2. Produk dengan stok menipis (< 10 unit)");
            System.out.println("3. Top 3 produk terlaris");
            System.out.println("4. Riwayat transaksi & cetak ulang struk");
            System.out.println("0. Kembali ke menu utama");
            int choice = input.readIntInRange("Pilih menu: ", 0, 4);

            switch (choice) {
                case 1:
                    showDailySummary();
                    break;
                case 2:
                    showLowStock();
                    break;
                case 3:
                    showTopSelling();
                    break;
                case 4:
                    showTransactionHistory();
                    break;
                case 0:
                    back = true;
                    break;
            }
        }
    }

    private void showDailySummary() {
        LocalDate today = LocalDate.now();
        String tanggal = today.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        ArrayList<Transaction> todays = transactionManager.getTransactionsOn(today);

        printHeader("RINGKASAN PENJUALAN HARIAN - " + tanggal);
        System.out.printf("%-28s : %d%n", "Jumlah transaksi", todays.size());
        System.out.printf("%-28s : %d unit%n", "Total barang terjual", transactionManager.getUnitsSoldOn(today));
        System.out.printf("%-28s : %s%n", "Total diskon diberikan",
                Formatter.rupiah(transactionManager.getDiscountOn(today)));
        System.out.printf("%-28s : %s%n", "  - via Tunai",
                Formatter.rupiah(transactionManager.getRevenueByMethodOn(today, "Tunai")));
        System.out.printf("%-28s : %s%n", "  - via Transfer",
                Formatter.rupiah(transactionManager.getRevenueByMethodOn(today, "Transfer")));
        System.out.printf("%-28s : %s%n", "TOTAL PENDAPATAN",
                Formatter.rupiah(transactionManager.getRevenueOn(today)));

        if (!todays.isEmpty()) {
            System.out.println("\nDetail transaksi hari ini:");
            DateTimeFormatter jam = DateTimeFormatter.ofPattern("HH:mm:ss");
            for (Transaction t : todays) {
                System.out.printf("  %s  %s  %-9s %15s%n", t.getId(), t.getDateTime().format(jam),
                        t.getPayment().getMethodName(), Formatter.rupiah(t.getTotal()));
            }
        }
        input.pause();
    }

    private void showLowStock() {
        ArrayList<Product> low = productManager.getLowStockProducts();
        if (low.isEmpty()) {
            System.out.println("Semua produk stoknya aman (>= 10 unit).");
        } else {
            printProductTable("PRODUK STOK MENIPIS (< 10 UNIT) - SEGERA RESTOCK", low);
        }
        input.pause();
    }

    private void showTopSelling() {
        ArrayList<Product> top = productManager.getTopSelling(3);
        printHeader("TOP 3 PRODUK TERLARIS");
        if (top.isEmpty()) {
            System.out.println("Belum ada produk yang terjual.");
        } else {
            System.out.printf("%-4s %-6s %-26s %-12s %8s%n", "No", "ID", "Nama", "Kategori", "Terjual");
            for (int i = 0; i < top.size(); i++) {
                Product p = top.get(i);
                System.out.printf("%-4d %-6s %-26s %-12s %8d%n",
                        i + 1, p.getId(), p.getName(), p.getCategory(), p.getSoldQuantity());
            }
        }
        input.pause();
    }

    private void showTransactionHistory() {
        ArrayList<Transaction> all = transactionManager.getTransactions();
        printHeader("RIWAYAT TRANSAKSI");
        if (all.isEmpty()) {
            System.out.println("Belum ada transaksi.");
            input.pause();
            return;
        }
        for (int i = 0; i < all.size(); i++) {
            Transaction t = all.get(i);
            System.out.printf("%d. %s  %s  %s%n", i + 1, t.getId(),
                    t.getPayment().getMethodName(), Formatter.rupiah(t.getTotal()));
        }
        int choice = input.readIntInRange("Nomor transaksi untuk cetak ulang struk (0 = kembali): ", 0, all.size());
        if (choice > 0) {
            System.out.println(all.get(choice - 1).toReceipt());
            input.pause();
        }
    }

    // ---------- helper tampilan ----------

    private void printHeader(String title) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println(" " + title);
        System.out.println("=".repeat(70));
    }

    private void printProductTable(String title, ArrayList<Product> list) {
        printHeader(title);
        System.out.printf("%-6s %-26s %-12s %15s %7s%n", "ID", "Nama", "Kategori", "Harga", "Stok");
        System.out.println("-".repeat(70));
        for (Product p : list) {
            System.out.println(p);
        }
        System.out.println("-".repeat(70));
        System.out.println("Jumlah: " + list.size() + " produk");
    }
}
