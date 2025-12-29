package com.example.bankacilik1;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class DovizServisi {

    // Bu metot internetten anlık kuru çeker
    public static double kurGetir(String paraBirimi) {
        try {
            // Frankfurter API kullanılıyor
            String adres = "https://api.frankfurter.app/latest?from=" + paraBirimi + "&to=TRY";

            URL url = new URL(adres);
            HttpURLConnection baglanti = (HttpURLConnection) url.openConnection();
            baglanti.setRequestMethod("GET");

            // Eğer bağlantı başarılıysa Kod 200
            if (baglanti.getResponseCode() == 200) {
                BufferedReader okuyucu = new BufferedReader(new InputStreamReader(baglanti.getInputStream()));
                StringBuilder sonuc = new StringBuilder();
                String satir;

                while ((satir = okuyucu.readLine()) != null) {
                    sonuc.append(satir);
                }
                okuyucu.close();

             
              
                String json = sonuc.toString();

             
                int baslangic = json.indexOf("TRY") + 5; // TRY kısmından sonrasını al
                int bitis = json.indexOf("}"); // parantez kapanana kadar

                String oranString = json.substring(baslangic, bitis);
                return Double.parseDouble(oranString);
            }

        } catch (Exception e) {
            System.out.println("Döviz çekilirken hata oluştu: " + e.getMessage());
        }

        return 0.0; 
    }
}