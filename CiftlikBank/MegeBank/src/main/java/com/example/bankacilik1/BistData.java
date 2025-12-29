package com.example.bankacilik1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class BistData {

    // --- ÖNEMLİ: HAFIZA KISMI ---
    // Verileri burada tutuyoruz ki metot her çalıştığında sıfırlanmasın.
    // Static olduğu için program kapanana kadar verileri hatırlar.
    private static Map<String, Hisse> piyasaHafizasi = new HashMap<>();
    private static boolean ilkAcilis = true;

    // Model Sınıfı
    public static class Hisse {
        private String sembol;
        private BigDecimal fiyat;
        private BigDecimal degisimYuzdesi;
        private long hacim;

        // Simülasyon için açılış fiyatını tutalım ki yüzdeyi doğru hesaplayalım
        private BigDecimal acilisFiyati;

        public Hisse(String sembol, BigDecimal fiyat, BigDecimal degisimYuzdesi, long hacim, BigDecimal acilisFiyati) {
            this.sembol = sembol;
            this.fiyat = fiyat;
            this.degisimYuzdesi = degisimYuzdesi;
            this.hacim = hacim;
            this.acilisFiyati = acilisFiyati;
        }

        // Getter Metotları
        public String getSembol() { return sembol; }
        public BigDecimal getFiyat() { return fiyat; }
        public BigDecimal getDegisimYuzdesi() { return degisimYuzdesi; }
        public long getHacim() { return hacim; }
        public BigDecimal getAcilisFiyati() { return acilisFiyati; }

        // Setter Metotları (Güncelleme için)
        public void setFiyat(BigDecimal fiyat) { this.fiyat = fiyat; }
        public void setDegisimYuzdesi(BigDecimal degisimYuzdesi) { this.degisimYuzdesi = degisimYuzdesi; }
        public void setHacim(long hacim) { this.hacim = hacim; }
    }
  
    //? yapay zekaya yaptırılmış borsa simülasyonu metodu
    /**
     * GELİŞMİŞ SİMÜLASYON MODU:
     * Önceki fiyatı hatırlar ve üzerine ufak değişimler ekler.
     * Böylece +3'ten -5'e ani sıçramalar olmaz.
     */
    public List<Hisse> anlikVerileriGetir() {
        String[] semboller = hisseAdlari.tumHisseler;
        List<Hisse> guncelListe = new ArrayList<>();

        if (semboller == null || semboller.length == 0) return guncelListe;

        Random rand = new Random();

        // 1. İLK AÇILIŞ İSE: Rastgele başlangıç değerleri oluştur ve hafızaya at
        if (ilkAcilis) {
            for (String sembol : semboller) {
                // 10 TL ile 300 TL arası mantıklı bir başlangıç fiyatı
                double baslangicFiyat = 10 + (Math.abs(sembol.hashCode()) % 290);

                // Başlangıçta değişim %0 olsun
                Hisse yeniHisse = new Hisse(
                        sembol,
                        BigDecimal.valueOf(baslangicFiyat),
                        BigDecimal.ZERO, // %0 ile açılış
                        1_000_000 + rand.nextInt(100_000), // Başlangıç hacmi
                        BigDecimal.valueOf(baslangicFiyat) // Açılış fiyatını kaydet
                );
                piyasaHafizasi.put(sembol, yeniHisse);
            }
            ilkAcilis = false;
        }

        // 2. GÜNCELLEME DÖNGÜSÜ: Var olan veriyi al, azıcık değiştir
        for (String sembol : semboller) {
            Hisse hisse = piyasaHafizasi.get(sembol);

            if (hisse != null) {
                // --- FİYAT DEĞİŞİM MANTIĞI (VOLATİLİTE) ---
                // Fiyatı en fazla %0.5 oranında aşağı veya yukarı oynatıyoruz.
                // Örnek: 100 TL ise, yeni fiyat 99.50 ile 100.50 arasında olur.
                // Bu sayede grafik yumuşak ilerler.

                double eskiFiyat = hisse.getFiyat().doubleValue();

                // -0.003 ile +0.003 arası rastgele bir çarpan (Binde 3 değişim)
                double anlikDegisimOrani = (rand.nextDouble() * 0.006) - 0.003;

                double yeniFiyatDouble = eskiFiyat + (eskiFiyat * anlikDegisimOrani);

                // Fiyat 1 TL'nin altına düşmesin
                if(yeniFiyatDouble < 1.0) yeniFiyatDouble = 1.0;

                BigDecimal yeniFiyat = BigDecimal.valueOf(yeniFiyatDouble).setScale(2, RoundingMode.HALF_UP);
                hisse.setFiyat(yeniFiyat);

                // --- YÜZDE HESAPLAMA ---
                // Yüzdeyi rastgele atamak yerine, (Yeni Fiyat - Açılış Fiyatı) formülüyle hesaplıyoruz.
                // Matematiksel olarak doğru sonuç verir.
                double acilis = hisse.getAcilisFiyati().doubleValue();
                double yuzdeDegisim = ((yeniFiyatDouble - acilis) / acilis) * 100;

                hisse.setDegisimYuzdesi(BigDecimal.valueOf(yuzdeDegisim).setScale(2, RoundingMode.HALF_UP));

                // --- HACİM ARTIRMA ---
                // Hacim sürekli artar, hiç azalmaz
                long hacimArtisi = rand.nextInt(5000);
                hisse.setHacim(hisse.getHacim() + hacimArtisi);

                // Listeye ekle (Arayüzde göstermek için)
                guncelListe.add(hisse);
            }
        }

        return guncelListe;
    }
}