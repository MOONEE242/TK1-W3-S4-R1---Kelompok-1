import java.text.NumberFormat;
import java.util.Locale;

/**
 * Helper buat ubah angka jadi format Rupiah, misal 15000 jadi Rp15.000.
 * Dipisah ke kelas sendiri karena dipakai di banyak tempat (struk, tabel, laporan).
 */
public class Formatter {
    private static final NumberFormat RUPIAH_FORMAT =
            NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));

    static {
        RUPIAH_FORMAT.setMaximumFractionDigits(0);
    }

    // private biar kelas ini gak bisa di-new, cukup panggil Formatter.rupiah(...)
    private Formatter() { }

    public static String rupiah(double amount) {
        return "Rp" + RUPIAH_FORMAT.format(amount);
    }
}
