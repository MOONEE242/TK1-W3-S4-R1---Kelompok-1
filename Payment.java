/**
 * Kelas induk pembayaran. Dibuat abstract karena yang dipakai
 * selalu turunannya, yaitu CashPayment atau TransferPayment.
 */
public abstract class Payment {
    private double amount;   // nominal yang harus dibayar

    public Payment(double amount) {
        this.amount = amount;
    }

    public double getAmount() { return amount; }

    /** Hasilnya "Tunai" atau "Transfer". Dipakai di struk dan laporan. */
    public abstract String getMethodName();

    /** Baris tambahan di struk, isinya beda tergantung metode bayarnya. */
    public abstract String getDetail();
}
