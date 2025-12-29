package com.example.bankacilik1;

import java.sql.*;

public class TurkTelekom implements Odemeler {


    @Override
    public String borcSorgula(String aboneNo) {
        String borcMiktari = "0";

        String sql = "SELECT Borc FROM TurkTelekom WHERE HesapNo = ?";

        try (Connection cnn = DriverManager.getConnection(connectionUrl);
             PreparedStatement stmt = cnn.prepareStatement(sql)) {

            stmt.setString(1, aboneNo);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int borc = rs.getInt("Borc");
                if (borc > 0) {
                    borcMiktari = String.valueOf(borc);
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
    public String borcOde(String aboneNo) {

        String mevcutBorc = borcSorgula(aboneNo);


        if (mevcutBorc.equals("Borcunuz bulunmamaktadır.") || mevcutBorc.equals("Abone numarası bulunamadı.")) {
            return "Ödenecek borç bulunamadı.";
        }


        String sql = "UPDATE TurkTelekom SET Borc = 0 WHERE HesapNo = ?";

        try (Connection cnn = DriverManager.getConnection(connectionUrl);
             PreparedStatement stmt = cnn.prepareStatement(sql)) {

            stmt.setString(1, aboneNo);
            int etkilenen = stmt.executeUpdate();

            if (etkilenen > 0) {
                return "İşlem Başarılı! Turk Telekom faturanız ödendi.";
            } else {
                return "Ödeme işlemi sırasında bir hata oluştu.";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "Veritabanı hatası.";
        }
    }
}
