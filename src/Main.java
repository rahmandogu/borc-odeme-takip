import io.DosyaIslemleri;
import model.Vatandas;
import service.OdemeIslemleri;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Path GIRDI_DOSYASI = Path.of("input.txt");
    private static final Path CIKTI_DOSYASI = Path.of("output.txt");
    private static final Path LOG_DOSYASI = Path.of("odeme_gecmisi.txt");

    public static void main(String[] args) {
        List<Vatandas> liste = DosyaIslemleri.kayitlariOku(GIRDI_DOSYASI);
        if (liste.isEmpty()) {
            System.out.println("Islem yapilacak kayit bulunamadi.");
            return;
        }

        System.out.println("=== Borc ve Odeme Takip Sistemi ===");
        System.out.println("Yuklenen kayitlar:");
        for (Vatandas v : liste) {
            System.out.println(" - " + v);
        }

        Scanner scanner = new Scanner(System.in);

        for (Vatandas v : liste) {
            if (!v.isOdendi()) {
                OdemeIslemleri.odemeAl(v, scanner, LOG_DOSYASI);

                if (!OdemeIslemleri.evetHayirSor(scanner, "\nBir sonraki kayda gecmek ister misiniz? (evet/hayir): ")) {
                    System.out.println("Islem kullanici tarafindan sonlandirildi.");
                    break;
                }
            }
        }

        DosyaIslemleri.kayitlariYaz(CIKTI_DOSYASI, liste);
        scanner.close();
    }
}
