/**
 * Data satu produk di toko. Field-nya private, jadi aksesnya lewat getter/setter
 * (setter harga dan stok juga ngecek nilainya gak negatif).
 */
public class Product {
    private String id;          // contoh: "P001"
    private String name;
    private String category;    // Makanan, Minuman, Kebersihan, atau Elektronik
    private double price;       // harga per unit (Rupiah)
    private int stock;
    private int soldQuantity;   // buat laporan top 3 terlaris

    public Product(String id, String name, String category, double price, int stock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.soldQuantity = 0;
    }

    // getter
    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public int getSoldQuantity() { return soldQuantity; }

    // setter
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif.");
        }
        this.price = price;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stock = stock;
    }

    /**
     * Dipanggil waktu transaksi selesai: stok berkurang, soldQuantity nambah.
     */
    public void reduceStock(int quantity) throws InsufficientStockException {
        if (quantity > stock) {
            throw new InsufficientStockException(
                    "Stok " + name + " tidak cukup. Sisa stok: " + stock + ", diminta: " + quantity);
        }
        stock -= quantity;
        soldQuantity += quantity;
    }

    /** Buat restock dari supplier. */
    public void addStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Jumlah restock harus lebih dari 0.");
        }
        stock += quantity;
    }

    /** Batas stok menipis sesuai soal, di bawah 10 unit. */
    public boolean isLowStock() {
        return stock < 10;
    }

    @Override
    public String toString() {
        return String.format("%-6s %-26s %-12s %15s %7d",
                id, name, category, Formatter.rupiah(price), stock);
    }
}
