package com.example.bankacilik1;

import java.sql.*;
import java.time.LocalDate;


public class Query {
    private static String kullaniciAdi = "java_app_kullanicisi";
    private static String sifre = "mertege";
    private static  String veritabaniAdi = "BankaDB";
   private static   String connectionUrl = "jdbc:sqlserver://localhost;databaseName=" + veritabaniAdi +
            ";user=" + kullaniciAdi +
            ";password=" + sifre+";trustServerCertificate=true;"; ;




    public static boolean girisYap(String tc,String sifre)
    {
        try{
            Connection cnn=DriverManager.getConnection(connectionUrl);

            String sorgu="select * from Musteriler where TCK='"+tc+"'";
            Statement stmt;
            stmt = cnn.createStatement();
            ResultSet rs = stmt.executeQuery(sorgu);
            while (rs.next()) {
                if(rs.getString("TCK").equals(tc))
                {
                   if(sifre.equals( rs.getString("sifre")))
                   {
                       return true;
                   }


                }

            }

            rs.close();
            stmt.close();
            cnn.close();
        }
        catch(SQLException e)
        {
            System.out.println(e+"sql bağlantı hatası");

            return false;
        }

        return false;
    }

    public static boolean uyeOlustur(String tc,String isim,String soyisim, LocalDate dogumTarihi ,String seriNo)
    {
        try{
            Connection cnn=DriverManager.getConnection(connectionUrl);

            String sorgu="select * from KimlikBilgileri where TCK='"+tc+"'";
            Statement stmt;
            stmt = cnn.createStatement();
            ResultSet rs = stmt.executeQuery(sorgu);
            while (rs.next()) {
                if(rs.getString("TCK").equals(tc))
                {
                  boolean check= true;
                    String name=  rs.getString("Name");
                    String surname=  rs.getString("SurName");
                    LocalDate dt= rs.getDate("DT").toLocalDate();
                    String seNo=  rs.getString("SeriNo");
                    if(!(name.equals(isim)))
                    {
                        check=false;
                    }
                    if(!(soyisim.equals(surname)))
                    {
                        check=false;
                    }
                    if(!(seNo.equals(seriNo)))
                    {
                        check=false;
                    }
                    if(!(dt.equals(dogumTarihi)))
                    {
                        check=false;
                    }
                    if(check!=false)
                    {
                        String insertSorgu = "INSERT INTO Musteriler (Ad, Soyad, DogumTarihi, SeriNumarasi) VALUES (?, ?, ?, ?)";
                        PreparedStatement insertStmt = cnn.prepareStatement(insertSorgu);
                        insertStmt.setString(1, isim);
                        insertStmt.setString(2, soyisim);
                        insertStmt.setDate(3, java.sql.Date.valueOf(dogumTarihi));
                        insertStmt.setString(4, seriNo);
                        rs.close();
                        stmt.close();
                        cnn.close();
                        return true;
                    }
                    else
                    {
                        rs.close();
                        stmt.close();
                        cnn.close();
                        return false;
                    }


                }

            }


        }
        catch(SQLException e)
        {
            System.out.println(e+"sql bağlantı hatası");

            return false;
        }
        return  false;
    }

}
