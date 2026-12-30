# borc-odeme-takip

`input.txt` dosyasından vatandaş borç kayıtlarını okuyup gecikme faizi, ödeme ve taksit işlemlerini yapan Java konsol uygulaması.

## Ne Yapar?
- `input.txt` içindeki CSV kayıtlarını (`ad,soyad,tc,borc,odendi,gecenAy`) okur ve güncel durumu `output.txt` dosyasına yazar.
- Gecikmiş borçlara aylık %4.9 faiz uygular; kuruş kaybı olmaması için tutarlarda `BigDecimal` kullanır.
- Ödeme sırasında 6 haneli kart numarasını kontrol eder.
- Tam ödeme, kısmi ödeme, peşin kapatma veya 3 / 6 / 9 / 12 ay taksit (aylık %5.3 faiz) seçenekleri sunar ve ilk vade tarihini hesaplar.
- Yapılan işlemleri tarih-saat bilgisiyle `odeme_gecmisi.txt` dosyasına ekler.

## Çalıştırma
```bash
javac -d out src/model/*.java src/io/*.java src/service/*.java src/Main.java
java -cp out Main
```

## English Summary
Simple file-based Java console app for tracking debts and installment payments. Reads CSV records from `input.txt`, calculates monthly late interest (4.9%) and 3/6/9/12-month installment plans (5.3%) using `BigDecimal`, validates card input with regex, logs transactions to `odeme_gecmisi.txt`, and writes updated records to `output.txt`.
