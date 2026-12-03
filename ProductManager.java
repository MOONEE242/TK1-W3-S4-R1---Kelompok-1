import java.util.ArrayList;

/**
 * Semua urusan daftar produk ada di sini: nambah produk, nyari,
 * dan ngambil data buat laporan stok menipis sama produk terlaris.
 */
public class ProductManager {
    private ArrayList<Product> products;
    private int nextIdNumber;   // nomor buat ID produk berikutnya

    public ProductManager() {
        products = new ArrayList<>();
        nextIdNumber = 1;
    }

    public ArrayList<Product> getProducts() {
        return products;
    }

    /** Format ID-nya P001, P002, dan seterusnya. */
    public String generateNextId() {
        return String.format("P%03d", nextIdNumber);
    }

    public Product addProduct(String name, String category, double price, int stock) {
        Product p = new Product(generateNextId(), name, category, price, stock);
        products.add(p);
        nextIdNumber++;
        return p;
    }

    /** Kalau ID-nya gak ketemu, lempar ProductNotFoundException biar pemanggilnya yang nanganin. */
    public Product findById(String id) throws ProductNotFoundException {
        for (Product p : products) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        throw new ProductNotFoundException("Produk dengan ID '" + id + "' tidak ditemukan.");
    }

    /** Pencarian sebagian, jadi "indo" tetap nemu "Indomie Goreng". Huruf besar/kecil gak ngaruh. */
    public ArrayList<Product> searchByName(String keyword) {
        ArrayList<Product> result = new ArrayList<>();
        String key = keyword.toLowerCase();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(key)) {
                result.add(p);
            }
        }
        return result;
    }

    /** Nama kategori harus sama persis, tapi huruf besar/kecil gak ngaruh. */
    public ArrayList<Product> searchByCategory(String category) {
        ArrayList<Product> result = new ArrayList<>();
        for (Product p : products) {
            if (p.getCategory().equalsIgnoreCase(category)) {
                result.add(p);
            }
        }
        return result;
    }

    /** Buat pilihan kategori di menu pencarian. Pakai contains() biar gak ada yang dobel. */
    public ArrayList<String> getCategories() {
        ArrayList<String> categories = new ArrayList<>();
        for (Product p : products) {
            if (!categories.contains(p.getCategory())) {
                categories.add(p.getCategory());
            }
        }
        return categories;
    }

    public void removeProduct(String id) throws ProductNotFoundException {
        Product p = findById(id);
        products.remove(p);
    }

    public ArrayList<Product> getLowStockProducts() {
        ArrayList<Product> result = new ArrayList<>();
        for (Product p : products) {
            if (p.isLowStock()) {
                result.add(p);
            }
        }
        return result;
    }

    /**
     * Ambil n produk dengan unit terjual paling banyak.
     * Kami pakai selection sort di list salinan, soalnya kalau list aslinya yang diurutin,
     * urutan di menu "Tampilkan semua produk" ikut berubah.
     */
    public ArrayList<Product> getTopSelling(int n) {
        ArrayList<Product> sorted = new ArrayList<>();
        for (Product p : products) {
            if (p.getSoldQuantity() > 0) {   // yang belum pernah laku gak usah ikut
                sorted.add(p);
            }
        }

        for (int i = 0; i < sorted.size() - 1; i++) {
            int maxIndex = i;
            for (int j = i + 1; j < sorted.size(); j++) {
                if (sorted.get(j).getSoldQuantity() > sorted.get(maxIndex).getSoldQuantity()) {
                    maxIndex = j;
                }
            }
            // tukar posisi
            Product temp = sorted.get(i);
            sorted.set(i, sorted.get(maxIndex));
            sorted.set(maxIndex, temp);
        }

        ArrayList<Product> top = new ArrayList<>();
        for (int i = 0; i < sorted.size() && i < n; i++) {
            top.add(sorted.get(i));
        }
        return top;
    }

    /**
     * Data contoh biar program bisa langsung dites. Beberapa stoknya sengaja
     * di bawah 10 supaya laporan stok menipis ada isinya.
     */
    public void loadSampleData() {
        addProduct("Indomie Goreng", "Makanan", 3_500, 120);
        addProduct("Beras Pandan Wangi 5kg", "Makanan", 78_000, 25);
        addProduct("Roti Tawar Sari Roti", "Makanan", 17_000, 8);
        addProduct("Gula Pasir 1kg", "Makanan", 16_500, 40);
        addProduct("Aqua 600ml", "Minuman", 4_000, 200);
        addProduct("Teh Botol Sosro 450ml", "Minuman", 6_000, 60);
        addProduct("Kopi Kapal Api 165g", "Minuman", 14_500, 6);
        addProduct("Susu UHT Ultra 1L", "Minuman", 19_500, 30);
        addProduct("Sabun Lifebuoy 110g", "Kebersihan", 4_500, 75);
        addProduct("Rinso Deterjen 800g", "Kebersihan", 24_000, 9);
        addProduct("Sunlight 755ml", "Kebersihan", 18_500, 35);
        addProduct("Pasta Gigi Pepsodent", "Kebersihan", 12_000, 50);
        addProduct("Baterai ABC AA (2pcs)", "Elektronik", 9_000, 45);
        addProduct("Lampu LED Philips 10W", "Elektronik", 32_000, 15);
        addProduct("Kabel Data USB-C", "Elektronik", 35_000, 4);
        addProduct("Setrika Philips", "Elektronik", 215_000, 12);
    }
}
