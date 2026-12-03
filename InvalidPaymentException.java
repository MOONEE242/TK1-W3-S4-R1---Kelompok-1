/**
 * Dilempar kalau pembayaran gak valid, contohnya uang tunai kurang
 * atau nomor referensi transfer terlalu pendek.
 */
public class InvalidPaymentException extends Exception {
    public InvalidPaymentException(String message) {
        super(message);
    }
}
