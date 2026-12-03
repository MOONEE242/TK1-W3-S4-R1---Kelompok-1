/**
 * Dilempar kalau ID produk yang diketik kasir gak ada di daftar.
 */
public class ProductNotFoundException extends Exception {
    public ProductNotFoundException(String message) {
        super(message);
    }
}
