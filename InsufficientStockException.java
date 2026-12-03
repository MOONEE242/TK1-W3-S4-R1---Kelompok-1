/**
 * Dilempar kalau jumlah yang mau dibeli lebih banyak dari stok yang ada.
 */
public class InsufficientStockException extends Exception {
    public InsufficientStockException(String message) {
        super(message);
    }
}
