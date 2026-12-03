import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Satu transaksi penjualan, isinya bisa banyak item.
 *
 * Soal cuma bilang diskon berlaku "apabila syarat terpenuhi", jadi aturannya kami tentuin sendiri:
 *  - Belanja >= Rp500.000 : diskon 10%
 *  - Belanja >= Rp200.000 : diskon 5%
 *  - Di bawah itu         : tanpa diskon
 */
public class Transaction {
    public static final double DISKON_BESAR_MIN = 500_000;
    public static final double DISKON_KECIL_MIN = 200_000;

    // Nomor TRX berikutnya. Baru naik waktu transaksi selesai, jadi kalau
    // transaksinya dibatalin, nomornya gak kebuang dan gak lompat.
    private static int nextNumber = 1;

    private String id;
    private LocalDateTime dateTime;
    private ArrayList<TransactionItem> items;
    private Payment payment;

    public Transaction() {
        this.id = String.format("TRX%04d", nextNumber);
        this.dateTime = LocalDateTime.now();
        this.items = new ArrayList<>();
    }

    public String getId() { return id; }
    public LocalDateTime getDateTime() { return dateTime; }
    public ArrayList<TransactionItem> getItems() { return items; }
    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment = payment; }

    /** Dipanggil TransactionManager setelah transaksi berhasil disimpan. */
    public void markCompleted() {
        nextNumber++;
    }

    /**
     * Kalau produknya udah ada di keranjang, jumlahnya digabung ke baris yang sama.
     * Stok dicek pakai total di keranjang. Misal stok 8 dan di keranjang udah ada 5,
     * nambah 4 lagi bakal ditolak. Stok aslinya baru dipotong waktu bayar.
     */
    public void addItem(Product product, int quantity) throws InsufficientStockException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        TransactionItem existing = findItem(product.getId());
        int alreadyInCart = (existing == null) ? 0 : existing.getQuantity();

        if (alreadyInCart + quantity > product.getStock()) {
            throw new InsufficientStockException("Stok " + product.getName() + " tidak cukup. Sisa stok: "
                    + product.getStock() + ", sudah di keranjang: " + alreadyInCart);
        }

        if (existing == null) {
            items.add(new TransactionItem(product, quantity));
        } else {
            existing.addQuantity(quantity);
        }
    }

    /** Buat perintah H di menu transaksi. Return false kalau item-nya gak ada. */
    public boolean removeItem(String productId) {
        TransactionItem item = findItem(productId);
        if (item != null) {
            items.remove(item);
            return true;
        }
        return false;
    }

    private TransactionItem findItem(String productId) {
        for (TransactionItem item : items) {
            if (item.getProduct().getId().equalsIgnoreCase(productId)) {
                return item;
            }
        }
        return null;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** Total sebelum diskon. */
    public double getSubtotal() {
        double total = 0;
        for (TransactionItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /** Hasilnya 0.10, 0.05, atau 0 (aturannya ada di komentar kelas). */
    public double getDiscountRate() {
        double subtotal = getSubtotal();
        if (subtotal >= DISKON_BESAR_MIN) {
            return 0.10;
        } else if (subtotal >= DISKON_KECIL_MIN) {
            return 0.05;
        }
        return 0.0;
    }

    public double getDiscountAmount() {
        return getSubtotal() * getDiscountRate();
    }

    /** Yang harus dibayar pelanggan. */
    public double getTotal() {
        return getSubtotal() - getDiscountAmount();
    }

    public int getTotalUnits() {
        int units = 0;
        for (TransactionItem item : items) {
            units += item.getQuantity();
        }
        return units;
    }

    /** Nyusun teks struk. Dipakai waktu transaksi selesai dan waktu cetak ulang dari riwayat. */
    public String toReceipt() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String garis = "=".repeat(70);
        String garisTipis = "-".repeat(70);

        StringBuilder sb = new StringBuilder();
        sb.append(garis).append("\n");
        sb.append(center("TOKO RETAIL (TR) - BANDUNG", 70)).append("\n");
        sb.append(center("Struk Pembayaran", 70)).append("\n");
        sb.append(garis).append("\n");
        sb.append("No. Transaksi : ").append(id).append("\n");
        sb.append("Tanggal       : ").append(dateTime.format(fmt)).append("\n");
        sb.append(garisTipis).append("\n");
        for (TransactionItem item : items) {
            sb.append(item).append("\n");
        }
        sb.append(garisTipis).append("\n");
        sb.append(String.format("%-20s %25s%n", "Subtotal", Formatter.rupiah(getSubtotal())));
        sb.append(String.format("%-20s %25s%n", "Diskon (" + (int) (getDiscountRate() * 100) + "%)",
                "-" + Formatter.rupiah(getDiscountAmount())));
        sb.append(String.format("%-20s %25s%n", "TOTAL", Formatter.rupiah(getTotal())));
        if (payment != null) {
            sb.append(String.format("%-20s %25s%n", "Metode Bayar", payment.getMethodName()));
            sb.append(payment.getDetail()).append("\n");
        }
        sb.append(garis).append("\n");
        sb.append(center("Terima kasih sudah berbelanja!", 70)).append("\n");
        sb.append(garis);
        return sb.toString();
    }

    private static String center(String text, int width) {
        int pad = Math.max(0, (width - text.length()) / 2);
        return " ".repeat(pad) + text;
    }
}
