/**
 * Pembayaran tunai. Kalau uang dari pelanggan kurang dari total,
 * objeknya langsung gagal dibuat (lempar InvalidPaymentException).
 */
public class CashPayment extends Payment {
    private double cashReceived;  // uang yang diterima kasir

    public CashPayment(double amount, double cashReceived) throws InvalidPaymentException {
        super(amount);
        if (cashReceived < amount) {
            throw new InvalidPaymentException("Uang kurang " + Formatter.rupiah(amount - cashReceived)
                    + ". Total yang harus dibayar: " + Formatter.rupiah(amount));
        }
        this.cashReceived = cashReceived;
    }

    public double getCashReceived() { return cashReceived; }

    public double getChange() {
        return cashReceived - getAmount();
    }

    @Override
    public String getMethodName() {
        return "Tunai";
    }

    @Override
    public String getDetail() {
        return String.format("%-20s %25s%n%-20s %25s",
                "Uang Diterima", Formatter.rupiah(cashReceived),
                "Kembalian", Formatter.rupiah(getChange()));
    }
}
