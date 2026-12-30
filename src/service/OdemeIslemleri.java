package service;

import io.DosyaIslemleri;
import model.Vatandas;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Scanner;
import java.util.Set;

public class OdemeIslemleri {
    private static final Set<Integer> GECERLI_TAKSITLER = Set.of(3, 6, 9, 12);
    private static final BigDecimal KUSURAT_ESIGI = new BigDecimal("0.01");

    public static void odemeAl(Vatandas vatandas, Scanner scanner, Path logDosyasi) {
        System.out.println("\n----------------------------------------");
        System.out.println("Vatandas: " + vatandas.getTamAd() + " (TC: " + vatandas.getTc() + ")");

        if (!evetHayirSor(scanner, "Odenmemis borc bulunuyor. Odeme yapmak ister misiniz? (evet/hayir): ")) {
            return;
        }

        BigDecimal faizliBorc = vatandas.gecikmeliBorcHesapla();
        BigDecimal gecikmeYuzde = Vatandas.GECIKME_FAIZ_ORANI.multiply(BigDecimal.valueOf(100));

        System.out.printf("Ana borc: %s TL%n", vatandas.getBorc().toPlainString());
        System.out.printf("%d ay gecikme (aylik %%%s faiz) ile guncel borc: %s TL%n",
                vatandas.getGecenAy(),
                gecikmeYuzde.stripTrailingZeros().toPlainString(),
                faizliBorc.toPlainString());

        String kartNo = kartNumarasiAl(scanner);
        BigDecimal odenen = odemeTutariAl(scanner, faizliBorc);
        BigDecimal kalanBorc = faizliBorc.subtract(odenen).setScale(2, RoundingMode.HALF_UP);

        System.out.printf("%s TL odeme alindi (Kart: **%s). Kalan borc: %s TL%n",
                odenen.toPlainString(),
                kartNo.substring(kartNo.length() - 2),
                kalanBorc.toPlainString());

        // 1 kurusun altindaki yuvarlama farki kalirsa borcu kapat
        if (kalanBorc.compareTo(KUSURAT_ESIGI) < 0) {
            vatandas.setBorc(BigDecimal.ZERO);
            vatandas.setOdendi(true);
            vatandas.setGecenAy(0);
            System.out.println("Borc tamamen kapatildi.");
            DosyaIslemleri.odemeKaydiEkle(logDosyasi,
                    vatandas.getTc() + " | " + vatandas.getTamAd() + " | Tam odeme: " + odenen + " TL");
            return;
        }

        vatandas.setBorc(kalanBorc);
        vatandas.setGecenAy(0);
        DosyaIslemleri.odemeKaydiEkle(logDosyasi,
                vatandas.getTc() + " | " + vatandas.getTamAd() + " | Kismi odeme: " + odenen
                        + " TL | Kalan: " + kalanBorc + " TL");

        if (evetHayirSor(scanner, "Kalan borcu pesin kapatmak ister misiniz? (evet/hayir): ")) {
            System.out.printf("Kalan %s TL pesin olarak tahsil edildi. Borc kapatildi.%n", kalanBorc.toPlainString());
            vatandas.setBorc(BigDecimal.ZERO);
            vatandas.setOdendi(true);
            DosyaIslemleri.odemeKaydiEkle(logDosyasi,
                    vatandas.getTc() + " | " + vatandas.getTamAd() + " | Kalan pesin kapatma: " + kalanBorc + " TL");
            return;
        }

        if (evetHayirSor(scanner, "Kalan borcu taksitlendirmek ister misiniz? (evet/hayir): ")) {
            int taksitSayisi = taksitSayisiAl(scanner);
            BigDecimal taksitliToplam = vatandas.taksitliBorcHesapla(taksitSayisi);
            BigDecimal aylikOdeme = taksitliToplam.divide(BigDecimal.valueOf(taksitSayisi), 2, RoundingMode.HALF_UP);
            BigDecimal taksitYuzde = Vatandas.TAKSIT_FAIZ_ORANI.multiply(BigDecimal.valueOf(100));
            LocalDate ilkVade = LocalDate.now().plusMonths(1);

            vatandas.setBorc(taksitliToplam);

            System.out.printf("%d ay taksit plani olusturuldu (aylik %%%s faiz).%n",
                    taksitSayisi, taksitYuzde.stripTrailingZeros().toPlainString());
            System.out.printf("Toplam taksitli borc: %s TL | Aylik taksit: %s TL%n",
                    taksitliToplam.toPlainString(), aylikOdeme.toPlainString());
            System.out.println("Ilk taksit vade tarihi: " + ilkVade);

            DosyaIslemleri.odemeKaydiEkle(logDosyasi,
                    vatandas.getTc() + " | " + vatandas.getTamAd() + " | " + taksitSayisi
                            + " ay taksit | Toplam: " + taksitliToplam + " TL | Aylik: " + aylikOdeme
                            + " TL | Ilk vade: " + ilkVade);
        }
    }

    // 0 ile baslamayan 6 haneli kart/referans numarasi
    private static String kartNumarasiAl(Scanner scanner) {
        while (true) {
            System.out.print("Kart numaranizi giriniz (0 ile baslamayan 6 haneli rakam): ");
            String kartNo = scanner.nextLine().trim();
            if (kartNo.matches("[1-9][0-9]{5}")) {
                return kartNo;
            }
            System.out.println("Gecersiz kart numarasi. Tekrar deneyin.");
        }
    }

    private static BigDecimal odemeTutariAl(Scanner scanner, BigDecimal maxTutar) {
        while (true) {
            System.out.printf("Odenecek tutari giriniz (En fazla %s TL): ", maxTutar.toPlainString());
            String girdi = scanner.nextLine().trim().replace(",", ".");
            try {
                BigDecimal tutar = new BigDecimal(girdi).setScale(2, RoundingMode.HALF_UP);
                if (tutar.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Odeme tutari sifirdan buyuk olmalidir.");
                } else if (tutar.compareTo(maxTutar) > 0) {
                    System.out.println("Guncel borctan fazla odeme yapilamaz.");
                } else {
                    return tutar;
                }
            } catch (NumberFormatException e) {
                System.out.println("Lutfen gecerli bir tutar giriniz.");
            }
        }
    }

    private static int taksitSayisiAl(Scanner scanner) {
        while (true) {
            System.out.print("Taksit sayisi seciniz (3, 6, 9 veya 12): ");
            try {
                int ay = Integer.parseInt(scanner.nextLine().trim());
                if (GECERLI_TAKSITLER.contains(ay)) {
                    return ay;
                }
                System.out.println("Sadece 3, 6, 9 veya 12 ay secilebilir.");
            } catch (NumberFormatException e) {
                System.out.println("Lutfen sayisal bir deger giriniz.");
            }
        }
    }

    public static boolean evetHayirSor(Scanner scanner, String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String cevap = scanner.nextLine().trim().toLowerCase();
            if (cevap.equals("evet") || cevap.equals("e")) {
                return true;
            }
            if (cevap.equals("hayir") || cevap.equals("hayır") || cevap.equals("h")) {
                return false;
            }
            System.out.println("Lutfen 'evet' veya 'hayir' yaziniz.");
        }
    }
}
