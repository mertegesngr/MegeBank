package com.example.bankacilik1;

import java.sql.*;

public class Aksa implements Odemeler {

    // Veritabanı bağlantı adresi (Query sınıfındakiyle aynı olmalı)


    @Override
    public String borcSorgula(String musteriNo) {
        String borcMiktari = "0";
        // Tablo adı Aksa olduğu varsayıldı
        String sql = "SELECT Borc FROM Aksa WHERE HesapNo = ?";

        try (Connection cnn = DriverManager.getConnection(connectionUrl);
             PreparedStatement stmt = cnn.prepareStatement(sql)) {

            stmt.setString(1, musteriNo);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int borc = rs.getInt("Borc");
                if (borc > 0) {
                    borcMiktari = String.valueOf(borc); // Borcu String olarak döndür
                } else {
                    return "Borcunuz bulunmamaktadır.";
                }
            } else {
                return "Abone numarası bulunamadı.";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "Sistem hatası: " + e.getMessage();
        }

        return borcMiktari;
    }

    @Override
    public String borcOde(String musteriNo) {
        // Önce borç var mı diye kontrol edelim (Güvenlik)
        String mevcutBorc = borcSorgula(musteriNo);

        // Eğer borç yoksa veya abone yoksa işlem yapma
        if (mevcutBorc.equals("Borcunuz bulunmamaktadır.") || mevcutBorc.equals("Abone numarası bulunamadı.")) {
            return "Ödenecek borç bulunamadı.";
        }

        // Borcu sıfırlama işlemi (Ödeme yapıldı kabul edilir)
        String sql = "UPDATE Aksa SET Borc = 0 WHERE HesapNo = ?";

        try (Connection cnn = DriverManager.getConnection(connectionUrl);
             PreparedStatement stmt = cnn.prepareStatement(sql)) {

            stmt.setString(1, musteriNo);
            int etkilenen = stmt.executeUpdate();

            if (etkilenen > 0) {
                return "İşlem Başarılı! Aksa faturanız ödendi.";
            } else {
                return "Ödeme işlemi sırasında bir hata oluştu.";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "Veritabanı hatası.";
        }
    }
}