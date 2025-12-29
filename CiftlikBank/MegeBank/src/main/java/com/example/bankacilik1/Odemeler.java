package com.example.bankacilik1;

public interface Odemeler
{
     static String kullaniciAdi = "java_app_kullanicisi";
     static String sifre = "mertege";
   static String veritabaniAdi = "BankaDB";
    static String connectionUrl = "jdbc:sqlserver://localhost;databaseName=" + veritabaniAdi +
            ";user=" + kullaniciAdi +
            ";password=" + sifre + ";trustServerCertificate=true;";
    String borcSorgula(String MusteriNo);
    String borcOde(String MusteriNo);

}
