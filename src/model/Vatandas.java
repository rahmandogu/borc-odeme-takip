package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Vatandas extends Kisi {
    // Aylik faiz oranlari (%4.9 gecikme, %5.3 taksitlendirme)
    public static final BigDecimal GECIKME_FAIZ_ORANI = new BigDecimal("0.049");
    public static final BigDecimal TAKSIT_FAIZ_ORANI = new BigDecimal("0.053");

    private BigDecimal borc;
    private boolean odendi;
    private int gecenAy;

    public Vatandas(String ad, String soyad, String tc, BigDecimal borc, boolean odendi, int gecenAy) {
        super(ad, soyad, tc);
        this.borc = borc.setScale(2, RoundingMode.HALF_UP);
        this.odendi = odendi;
        this.gecenAy = Math.max(0, gecenAy);
    }

    public BigDecimal getBorc() {
        return borc;
    }

    public void setBorc(BigDecimal borc) {
        this.borc = borc.setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isOdendi() {
        return odendi;
    }

    public void setOdendi(boolean odendi) {
        this.odendi = odendi;
    }

    public int getGecenAy() {
        return gecenAy;
    }

    public void setGecenAy(int gecenAy) {
        this.gecenAy = Math.max(0, gecenAy);
    }

    // Basit aylik gecikme faizi: borc * (1 + oran * gecenAy)
    public BigDecimal gecikmeliBorcHesapla() {
        BigDecimal carpan = BigDecimal.ONE.add(
                GECIKME_FAIZ_ORANI.multiply(BigDecimal.valueOf(gecenAy))
        );
        return borc.multiply(carpan).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal taksitliBorcHesapla(int ay) {
        BigDecimal carpan = BigDecimal.ONE.add(
                TAKSIT_FAIZ_ORANI.multiply(BigDecimal.valueOf(ay))
        );
        return borc.multiply(carpan).setScale(2, RoundingMode.HALF_UP);
    }

    public String toCsvSatiri() {
        return getAd() + "," + getSoyad() + "," + getTc() + ","
                + borc.toPlainString() + "," + odendi + "," + gecenAy;
    }

    @Override
    public String toString() {
        String durum = odendi ? "Odendi" : "Odenmedi";
        return String.format("%s (TC: %s) | Borc: %s TL | Gecikme: %d ay | Durum: %s",
                getTamAd(), getTc(), borc.toPlainString(), gecenAy, durum);
    }
}
