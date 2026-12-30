package io;

import model.Vatandas;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DosyaIslemleri {
    private static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // CSV satiri: ad,soyad,tc,borc,odendi,gecenAy
    public static List<Vatandas> kayitlariOku(Path dosyaYolu) {
        List<Vatandas> vatandasListesi = new ArrayList<>();

        if (!Files.exists(dosyaYolu)) {
            System.err.println("Veri dosyasi bulunamadi: " + dosyaYolu.toAbsolutePath());
            return vatandasListesi;
        }

        try (BufferedReader br = Files.newBufferedReader(dosyaYolu, StandardCharsets.UTF_8)) {
            String satir;
            int satirNo = 0;

            while ((satir = br.readLine()) != null) {
                satirNo++;
                satir = satir.trim();
                if (satir.isEmpty() || satir.startsWith("#")) {
                    continue;
                }

                String[] parcalar = satir.split(",");
                if (parcalar.length < 6) {
                    System.err.println("Satir " + satirNo + " eksik alan nedeniyle atlandi: " + satir);
                    continue;
                }

                try {
                    String ad = parcalar[0].trim();
                    String soyad = parcalar[1].trim();
                    String tc = parcalar[2].trim();
                    BigDecimal borc = new BigDecimal(parcalar[3].trim());
                    boolean odendi = Boolean.parseBoolean(parcalar[4].trim());
                    int gecenAy = Integer.parseInt(parcalar[5].trim());

                    vatandasListesi.add(new Vatandas(ad, soyad, tc, borc, odendi, gecenAy));
                } catch (NumberFormatException e) {
                    System.err.println("Satir " + satirNo + " sayi formati hatali, atlandi: " + satir);
                }
            }
        } catch (IOException e) {
            System.err.println("Dosya okunurken hata olustu: " + e.getMessage());
        }

        return vatandasListesi;
    }

    public static void kayitlariYaz(Path dosyaYolu, List<Vatandas> liste) {
        try (BufferedWriter bw = Files.newBufferedWriter(dosyaYolu, StandardCharsets.UTF_8)) {
            for (Vatandas v : liste) {
                bw.write(v.toCsvSatiri());
                bw.newLine();
            }
            System.out.println("Guncel kayitlar dosyaya yazildi: " + dosyaYolu.getFileName());
        } catch (IOException e) {
            System.err.println("Cikti dosyasi yazilamadi: " + e.getMessage());
        }
    }

    public static void odemeKaydiEkle(Path logDosyasi, String aciklama) {
        String zaman = LocalDateTime.now().format(TARIH_FORMATI);
        String satir = "[" + zaman + "] " + aciklama + System.lineSeparator();
        try {
            Files.writeString(
                    logDosyasi,
                    satir,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.err.println("Odeme gecmisi kaydedilemedi: " + e.getMessage());
        }
    }
}
