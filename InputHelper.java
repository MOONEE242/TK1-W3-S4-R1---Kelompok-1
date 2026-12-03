import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Semua input keyboard lewat kelas ini, biar program gak crash kalau user salah ketik
 * (misalnya ngetik huruf waktu diminta angka). Kalau salah, user diminta ngetik ulang.
 */
public class InputHelper {
    private Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Baca angka bulat. Loop terus sampai yang diketik beneran angka. */
    public int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                scanner.nextLine(); // nextInt() gak ngambil enter-nya, jadi dibuang manual
                return value;
            } catch (InputMismatchException e) {
                System.out.println("  [!] Input harus berupa angka bulat. Coba lagi.");
                scanner.nextLine(); // buang input yang salah
            }
        }
    }

    /** Sama kayak readInt, tapi angkanya harus di antara min dan max (buat pilihan menu). */
    public int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("  [!] Masukkan angka antara " + min + " sampai " + max + ".");
        }
    }

    /** Buat harga atau nominal uang. Gak boleh negatif. */
    public double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = scanner.nextDouble();
                scanner.nextLine();
                if (value < 0) {
                    System.out.println("  [!] Nilai tidak boleh negatif.");
                    continue;
                }
                return value;
            } catch (InputMismatchException e) {
                System.out.println("  [!] Input harus berupa angka (tanpa titik ribuan). Coba lagi.");
                scanner.nextLine();
            }
        }
    }

    /** Baca teks. Kalau cuma enter doang, diminta ulang. */
    public String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("  [!] Input tidak boleh kosong.");
        }
    }

    /** Baca jawaban y/n. */
    public boolean readYesNo(String prompt) {
        while (true) {
            String answer = readNonEmpty(prompt + " (y/n): ").toLowerCase();
            if (answer.equals("y")) return true;
            if (answer.equals("n")) return false;
            System.out.println("  [!] Jawab dengan y atau n.");
        }
    }

    /** Jeda dulu biar hasilnya sempat dibaca sebelum menu muncul lagi. */
    public void pause() {
        System.out.print("\nTekan Enter untuk kembali ke menu...");
        scanner.nextLine();
    }
}
