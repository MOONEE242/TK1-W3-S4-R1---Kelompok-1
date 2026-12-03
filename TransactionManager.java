import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Nyimpen transaksi yang udah selesai, plus hitungan buat laporan harian.
 */
public class TransactionManager {
    private ArrayList<Transaction> transactions;

    public TransactionManager() {
        transactions = new ArrayList<>();
    }

    public ArrayList<Transaction> getTransactions() {
        return transactions;
    }

    /**
     * Potong stok semua item, terus simpan transaksinya.
     * Stok sebenarnya udah dicek waktu item masuk keranjang, tapi kami cek sekali lagi buat jaga-jaga.
     */
    public void completeTransaction(Transaction trx) throws InsufficientStockException {
        // Cek semua dulu, baru potong. Kalau ngecek sambil motong, bisa-bisa item pertama
        // udah kepotong padahal item ketiga ternyata gagal.
        for (TransactionItem item : trx.getItems()) {
            if (item.getQuantity() > item.getProduct().getStock()) {
                throw new InsufficientStockException("Stok " + item.getProduct().getName()
                        + " berubah dan tidak lagi cukup.");
            }
        }
        for (TransactionItem item : trx.getItems()) {
            item.getProduct().reduceStock(item.getQuantity());
        }
        trx.markCompleted();
        transactions.add(trx);
    }

    /** Laporan harian manggil ini pakai LocalDate.now(). */
    public ArrayList<Transaction> getTransactionsOn(LocalDate date) {
        ArrayList<Transaction> result = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t.getDateTime().toLocalDate().equals(date)) {
                result.add(t);
            }
        }
        return result;
    }

    /** Pendapatan dihitung dari total setelah diskon. */
    public double getRevenueOn(LocalDate date) {
        double total = 0;
        for (Transaction t : getTransactionsOn(date)) {
            total += t.getTotal();
        }
        return total;
    }

    public double getDiscountOn(LocalDate date) {
        double total = 0;
        for (Transaction t : getTransactionsOn(date)) {
            total += t.getDiscountAmount();
        }
        return total;
    }

    public int getUnitsSoldOn(LocalDate date) {
        int units = 0;
        for (Transaction t : getTransactionsOn(date)) {
            units += t.getTotalUnits();
        }
        return units;
    }

    /** methodName diisi "Tunai" atau "Transfer". */
    public double getRevenueByMethodOn(LocalDate date, String methodName) {
        double total = 0;
        for (Transaction t : getTransactionsOn(date)) {
            if (t.getPayment() != null && t.getPayment().getMethodName().equals(methodName)) {
                total += t.getTotal();
            }
        }
        return total;
    }
}
