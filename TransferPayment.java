/**
 * Pembayaran transfer bank: dicatat nama bank dan nomor referensi transfer.
 */
public class TransferPayment extends Payment {
    private String bankName;
    private String referenceNumber;

    public TransferPayment(double amount, String bankName, String referenceNumber)
            throws InvalidPaymentException {
        super(amount);
        if (referenceNumber == null || referenceNumber.length() < 6) {
            throw new InvalidPaymentException("Nomor referensi transfer minimal 6 karakter.");
        }
        this.bankName = bankName;
        this.referenceNumber = referenceNumber;
    }

    public String getBankName() { return bankName; }
    public String getReferenceNumber() { return referenceNumber; }

    @Override
    public String getMethodName() {
        return "Transfer";
    }

    @Override
    public String getDetail() {
        return String.format("%-20s %25s%n%-20s %25s",
                "Bank", bankName,
                "No. Referensi", referenceNumber);
    }
}
