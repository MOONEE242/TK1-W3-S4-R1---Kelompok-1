/**
 * Satu baris di keranjang (produk + jumlah).
 * Harganya kami simpan sendiri waktu item dibuat, jadi kalau nanti harga produk
 * diganti, struk transaksi lama tetap pakai harga yang lama.
 */
public class TransactionItem {
    private Product product;
    private int quantity;
    private double unitPrice;

    public TransactionItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = product.getPrice();
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }

    /** Dipakai kalau produk yang sama dimasukin lagi ke keranjang. */
    public void addQuantity(int extra) {
        this.quantity += extra;
    }

    /** Subtotal = harga satuan x jumlah. */
    public double getSubtotal() {
        return unitPrice * quantity;
    }

    @Override
    public String toString() {
        return String.format("%-26s %3d x %13s = %15s",
                product.getName(), quantity, Formatter.rupiah(unitPrice), Formatter.rupiah(getSubtotal()));
    }
}
