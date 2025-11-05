package com.example.bankacilik1;

import java.time.LocalDate;

/**
 * Veritabanından gelen tüm kullanıcı bilgilerini tutar.
 * (Sizin 'Hesap' sınıfınızın yerini alır ve tüm alanları içerir)
 */
public class Kullanici {

    private String TCK;
    private String isim;
    private String soyisim;
    private String sifre;
    private String IBAN;
    private double bakiye;
    private double krediBakiye;
    private double krediLimit;
    private boolean krediDurumu;
    private int yasaBagilSinif;

    // Getter ve Setter metotları
    // (Bakiye ve KrediBakiye 'long' yerine 'double' olarak
    // ele alındı, para birimi için daha esnektir)

    public String getTCK() {
        return TCK;
    }

    public void setTCK(String TCK) {
        this.TCK = TCK;
    }

    public String getIsim() {
        return isim;
    }

    public void setIsim(String isim) {
        this.isim = isim;
    }

    public String getSoyisim() {
        return soyisim;
    }

    public void setSoyisim(String soyisim) {
        this.soyisim = soyisim;
    }

    // Bütünleşik AdSoyad metodu (Dashboard'da kullanmak için)
    public String getAdSoyad() {
        return (isim != null ? isim : "") + " " + (soyisim != null ? soyisim : "");
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        this.sifre = sifre;
    }

    public String getIBAN() {
        return IBAN;
    }

    public void setIBAN(String IBAN) {
        this.IBAN = IBAN;
    }

    public double getBakiye() {
        return bakiye;
    }

    public void setBakiye(double bakiye) {
        this.bakiye = bakiye;
    }

    public double getKrediBakiye() {
        return krediBakiye;
    }

    public void setKrediBakiye(double krediBakiye) {
        this.krediBakiye = krediBakiye;
    }

    public double getKrediLimit() {
        return krediLimit;
    }

    public void setKrediLimit(double krediLimit) {
        this.krediLimit = krediLimit;
    }

    public boolean isKrediDurumu() {
        return krediDurumu;
    }

    public void setKrediDurumu(boolean krediDurumu) {
        this.krediDurumu = krediDurumu;
    }

    public int getYasaBagilSinif() {
        return yasaBagilSinif;
    }

    public void setYasaBagilSinif(int yasaBagilSinif) {
        this.yasaBagilSinif = yasaBagilSinif;
    }
}