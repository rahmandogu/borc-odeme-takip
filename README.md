# borc-odeme-takip

Okul projesi olarak yazdığım Java borç takip uygulaması. `input.txt` dosyasındaki kayıtları okuyor, gecikmiş borçlara aylık %4.9 faiz ekliyor ve yapılan ödemeleri `output.txt` dosyasına yazıyor.

Kullanıcı ödeme yaparken 6 haneli kart numarası giriyor. Borcun tamamı ödenmezse kalan tutar peşin kapatılabiliyor veya 3, 6, 9, 12 ay taksit (aylık %5.3 faiz) yapılabiliyor. Her işlem tarih bilgisiyle `odeme_gecmisi.txt` dosyasına ekleniyor. Kuruş hesaplarında kayma olmaması için `BigDecimal` kullandım.

Örnek `input.txt` satırı:
```text
Ahmet,Yilmaz,12345678901,5000.00,false,4
```

Çalıştırmak için:
```bash
javac -d out src/model/*.java src/io/*.java src/service/*.java src/Main.java
java -cp out Main
```

---

**EN:** Java console app that reads citizen debt records from `input.txt` and saves updated balances to `output.txt`. It calculates monthly late interest (4.9%), supports partial payments or 3/6/9/12-month installments (5.3%) with `BigDecimal`, checks 6-digit card numbers, and writes payment logs to `odeme_gecmisi.txt`.
