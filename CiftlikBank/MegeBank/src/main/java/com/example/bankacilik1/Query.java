package com.example.bankacilik1;

import java.sql.*;
import java.time.LocalDate;
import java.sql.*;
import java.time.LocalDate;
import java.time.Period;
import java.util.Random;
import java.time.LocalTime;

public class Query {

    public static Kullanici girisYapanKullanici = null;

    private static String kullaniciAdi = "java_app_kullanicisi";
    private static String sifre = "mertege";
    private static String veritabaniAdi = "BankaDB";
    private static String connectionUrl = "jdbc:sqlserver://localhost;databaseName=" + veritabaniAdi +
            ";user=" + kullaniciAdi +
            ";password=" + sifre + ";trustServerCertificate=true;";

    public static Kullanici girisYap(String tc, String sifre) {
        try {
            Connection cnn = DriverManager.getConnection(connectionUrl);
            String sorgu = "select * from CiftlikBankMusteriler where TCK='" + tc + "'";
            Statement stmt = cnn.createStatement();
            ResultSet rs = stmt.executeQuery(sorgu);

            if (rs.next()) {
                if (sifre.equals(rs.getString("sifre"))) {

                    girisYapanKullanici = new Kullanici();
                    girisYapanKullanici.setTCK(rs.getString("TCK"));
                    girisYapanKullanici.setIsim(rs.getString("Name"));
                    girisYapanKullanici.setSoyisim(rs.getString("SurName"));
                    girisYapanKullanici.setBakiye(rs.getDouble("HesapBakiye")); // double kullan
                    girisYapanKullanici.setKrediDurumu(rs.getBoolean("krediDurumu"));
                    girisYapanKullanici.setIBAN(rs.getString("IBAN"));
                    girisYapanKullanici.setYasaBagilSinif(rs.getInt("yasaBagliSinif"));
                    girisYapanKullanici.setKrediBakiye(rs.getDouble("KrediBakiye")); // double kullan
                    girisYapanKullanici.setKrediLimit(rs.getDouble("KrediLimit")); // double kullan
                    girisYapanKullanici.setSifre(rs.getString("sifre"));

                    System.out.println("Giriş başarılı (Query): " + girisYapanKullanici.getAdSoyad());

                    rs.close();
                    stmt.close();
                    cnn.close();
                    return girisYapanKullanici; // Başarılı girişte Kullanici nesnesini döndür
                }
            }

            // Kullanıcı bulunamadı veya şifre yanlış
            rs.close();
            stmt.close();
            cnn.close();
        } catch (SQLException e) {
            System.out.println(e + "sql bağlantı hatası");
            girisYapanKullanici = null; // Hata durumunda null yap
            return null;
        }

        girisYapanKullanici = null; // Başarısız girişte null yap
        return null; // Şifre yanlışsa veya TCK bulunamazsa null döndür
    }

    public static boolean uyeOlustur(String tc, String isim, String soyisim, LocalDate dogumTarihi, String seriNo,
            String yeniSifre) {
        System.out.println(">>>> [BAŞLANGIÇ] uyeOlustur Fonksiyonu Tetiklendi. TC: " + tc); // KONTROL 1

        try {
            Connection cnn = DriverManager.getConnection(connectionUrl);
            // Transaction bütünlüğü için oto-onaylamayı kapatıyoruz.
            // Böylece cnn.commit() diyene kadar veritabanına kalıcı yazmaz.
            cnn.setAutoCommit(false);

            // 1. ADIM: KİMLİK BİLGİLERİ KONTROLÜ
            String sorgu = "SELECT * FROM KimlikBilgileri WHERE TCK=?";
            PreparedStatement stmt = cnn.prepareStatement(sorgu);
            stmt.setString(1, tc);

            System.out.println(">>>> [SORGULANIYOR] Kimlik tablosuna bakılıyor..."); // KONTROL 2
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println(">>>> [BULUNDU] TC Kimlik veritabanında mevcut."); // KONTROL 3

                boolean check = true;
                String name = rs.getString("Name");
                String surname = rs.getString("SurName");
                java.sql.Date dbDate = rs.getDate("DT");
                LocalDate dt = (dbDate != null) ? dbDate.toLocalDate() : null;
                String seNo = rs.getString("SeriNo");

                // Detaylı Kontrol Logları
                System.out.println(String.format("   DB VS GİRİŞ -> İsim: %s vs %s", name, isim));
                System.out.println(String.format("   DB VS GİRİŞ -> Soyisim: %s vs %s", surname, soyisim));
                System.out.println(String.format("   DB VS GİRİŞ -> SeriNo: %s vs %s", seNo, seriNo));
                System.out.println(String.format("   DB VS GİRİŞ -> DT: %s vs %s", dt, dogumTarihi));

                // Bilgiler uyuşuyor mu kontrolü (Büyük/Küçük harf duyarsız yapıldı)
                if (name == null || !name.trim().equalsIgnoreCase(isim.trim())) {
                    System.out.println(">>>> [HATA] İsim uyuşmuyor!");
                    check = false;
                }
                if (surname == null || !surname.trim().equalsIgnoreCase(soyisim.trim())) {
                    System.out.println(">>>> [HATA] Soyisim uyuşmuyor!");
                    check = false;
                }
                if (seNo == null || !seNo.trim().equals(seriNo.trim())) {
                    System.out.println(">>>> [HATA] Seri No uyuşmuyor!");
                    check = false;
                }
                if (dt == null || !dt.equals(dogumTarihi)) {
                    System.out.println(">>>> [HATA] Doğum Tarihi uyuşmuyor!");
                    check = false;
                }

                if (check) {
                    System.out.println(">>>> [ONAY] Kimlik bilgileri doğrulandı. Kayıt işlemi başlıyor..."); // KONTROL
                                                                                                             // 4

                    // 2. ADIM: BANKA HESABI OLUŞTURMA (INSERT)

                    // Rastgele IBAN Oluşturma
                    Random rand = new Random();
                    StringBuilder sb = new StringBuilder();
                    sb.append("TR");
                    for (int i = 0; i < 24; i++) {
                        sb.append(rand.nextInt(10));
                    }
                    String randomIban = sb.toString();

                    // Yaş Hesaplama
                    int yas = Period.between(dogumTarihi, LocalDate.now()).getYears();
                    int yasSinifi = (yas < 26) ? 1 : 2; // Senin int değişikliğin burada

                    String insertSorgu = "INSERT INTO CiftlikBankMusteriler " +
                            "(TCK, Name, SurName, HesapBakiye, krediDurumu, IBAN, yasaBagliSinif, sifre, KrediBakiye, KrediLimit) "
                            +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

                    PreparedStatement insertStmt = cnn.prepareStatement(insertSorgu);

                    insertStmt.setString(1, tc);
                    insertStmt.setString(2, name);
                    insertStmt.setString(3, surname);
                    insertStmt.setDouble(4, 0.0);
                    insertStmt.setInt(5, 0);
                    insertStmt.setString(6, randomIban);
                    insertStmt.setInt(7, yasSinifi);
                    insertStmt.setString(8, yeniSifre);
                    insertStmt.setDouble(9, 0.0);
                    insertStmt.setDouble(10, 0.0);

                    // DÜZELTME: executeUpdate SADECE BİR KERE ÇAĞRILMALI!
                    int etkilenenSatir = insertStmt.executeUpdate();

                    if (etkilenenSatir > 0) {
                        System.out.println(">>>> [BAŞARILI] Veritabanına " + etkilenenSatir + " satır eklendi."); // KONTROL
                                                                                                                  // 5
                        cnn.commit(); // Değişiklikleri kalıcı yap
                        System.out.println(">>>> [COMMIT] İşlem onaylandı.");
                    } else {
                        System.out.println(">>>> [UYARI] Sorgu çalıştı ama kayıt eklenmedi (0 döndü).");
                    }

                    // Kaynakları temizle
                    insertStmt.close();
                    rs.close();
                    stmt.close();
                    cnn.close();

                    System.out.println(">>>> [BİTİŞ] Fonksiyon true dönüyor. IBAN: " + randomIban);
                    return true;

                } else {
                    System.out.println(">>>> [RED] Girilen bilgiler Kimlik Sistemi ile uyuşmuyor!");
                    rs.close();
                    stmt.close();
                    cnn.close();
                    return false;
                }
            } else {
                System.out.println(">>>> [BULUNAMADI] Bu TCK (" + tc + ") sistemde kayıtlı değil!");
            }

            rs.close();
            stmt.close();
            cnn.close();

        } catch (SQLException e) {
            System.out.println(">>>> [SQL HATASI] Bir şeyler ters gitti: " + e.getMessage());
            e.printStackTrace(); // Hatanın tam detayını konsola basar
            return false;
        }

        System.out.println(">>>> [BİTİŞ] Fonksiyon false dönüyor (Genel akış dışı).");
        return false;
    }

    public static boolean krediBasvurusuYap(String tck, double istenenLimit) {
        String sql = "UPDATE CiftlikBankMusteriler SET krediDurumu = ?, KrediLimit = ?, KrediBakiye = 0 WHERE TCK = ?";

        try (Connection cnn = DriverManager.getConnection(connectionUrl);
                PreparedStatement stmt = cnn.prepareStatement(sql)) {

            // 1 = True (Kredi kartı var artık)
            stmt.setInt(1, 1);
            stmt.setDouble(2, istenenLimit);
            stmt.setString(3, tck);

            int rowCount = stmt.executeUpdate();

            if (rowCount > 0) {
                // Veritabanı güncellendi, şimdi RAM'deki anlık kullanıcıyı da güncelle
                // Böylece Dashboard'a dönünce anında değişim görünür
                if (girisYapanKullanici != null) {
                    girisYapanKullanici.setKrediDurumu(true);
                    girisYapanKullanici.setKrediLimit(istenenLimit);
                    girisYapanKullanici.setKrediBakiye(0);
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static String paraTransferi(Kullanici gonderen, String aliciIban, double tutar, boolean krediKartiKullan) {
        Connection cnn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        // --- 1. KOMİSYON VE İŞLEM TİPİ HESAPLAMA ---
        double komisyon = 0.0;
        String islemTipi = "";

        LocalTime simdi = LocalTime.now();
        boolean mesaiSaatleri = simdi.isAfter(LocalTime.of(9, 0)) && simdi.isBefore(LocalTime.of(17, 0));

        if (krediKartiKullan) {
            // Kredi Kartından Nakit Avans/Transfer
            // Örnek: %2.5 komisyon + 15 TL işlem ücreti
            komisyon = (tutar * 0.025) + 15.0;
            islemTipi = "Kredi Kartı ile Transfer";
        } else {
            // Vadesiz Hesaptan Transfer
            if (mesaiSaatleri) {
                // Havale/EFT (Mesai saatleri içi ücretsiz veya düşük)
                komisyon = 0.0;
                islemTipi = "Havale/EFT (Mesai İçi)";
            } else {
                // FAST (7/24 ama ücretli olabilir)
                komisyon = 3.50; // Örnek FAST ücreti
                islemTipi = "FAST (7/24 Transfer)";
            }
        }

        double toplamKesinti = tutar + komisyon;

        try {
            cnn = DriverManager.getConnection(connectionUrl);
            cnn.setAutoCommit(false); // Transaction başlat (Hata olursa geri alabilmek için)

            // --- 2. GÖNDEREN BAKİYE KONTROLÜ VE DÜŞÜMÜ ---
            if (krediKartiKullan) {
                // Kredi Kartı Limiti Kontrolü
                double kullanilabilirLimit = gonderen.getKrediLimit() - gonderen.getKrediBakiye();
                if (kullanilabilirLimit < toplamKesinti) {
                    return "Yetersiz Kredi Kartı Limiti! (Komisyon Dahil: " + toplamKesinti + " TL)";
                }
                // Kredi Kartı Borcunu Artır
                String sqlSender = "UPDATE CiftlikBankMusteriler SET KrediBakiye = KrediBakiye + ? WHERE TCK = ?";
                stmt = cnn.prepareStatement(sqlSender);
                stmt.setDouble(1, toplamKesinti);
                stmt.setString(2, gonderen.getTCK());
                stmt.executeUpdate();
                stmt.close();

                // RAM'deki kullanıcıyı güncelle
                gonderen.setKrediBakiye(gonderen.getKrediBakiye() + toplamKesinti);

            } else {
                // Vadesiz Hesap Bakiyesi Kontrolü
                if (gonderen.getBakiye() < toplamKesinti) {
                    return "Yetersiz Bakiye! (Komisyon Dahil: " + toplamKesinti + " TL)";
                }
                // Hesaptan Parayı Düş
                String sqlSender = "UPDATE CiftlikBankMusteriler SET HesapBakiye = HesapBakiye - ? WHERE TCK = ?";
                stmt = cnn.prepareStatement(sqlSender);
                stmt.setDouble(1, toplamKesinti);
                stmt.setString(2, gonderen.getTCK());
                stmt.executeUpdate();
                stmt.close();

                // RAM'deki kullanıcıyı güncelle
                gonderen.setBakiye(gonderen.getBakiye() - toplamKesinti);
            }

            // Alıcı bizim bankada mı?
            String sqlCheckReceiver = "SELECT TCK FROM CiftlikBankMusteriler WHERE IBAN = ?";
            stmt = cnn.prepareStatement(sqlCheckReceiver);
            stmt.setString(1, aliciIban);
            rs = stmt.executeQuery();

            if (rs.next()) {

                String aliciTCK = rs.getString("TCK");
                String sqlAdd = "UPDATE CiftlikBankMusteriler SET HesapBakiye = HesapBakiye + ? WHERE TCK = ?";
                PreparedStatement stmtAdd = cnn.prepareStatement(sqlAdd);
                stmtAdd.setDouble(1, tutar); // Alıcıya komisyon yansımaz, net tutar gider
                stmtAdd.setString(2, aliciTCK);
                stmtAdd.executeUpdate();
                stmtAdd.close();
            }

            cnn.commit(); // Her şey yolundaysa onayla
            return "SUCCESS:" + islemTipi + " ile " + tutar + " TL gönderildi.\nKomisyon: " + komisyon + " TL";

        } catch (SQLException e) {
            try {
                if (cnn != null)
                    cnn.rollback(); // Hata varsa işlemi geri al
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return "Veritabanı hatası oluştu.";
        } finally {
            try {
                if (rs != null)
                    rs.close();
                if (stmt != null)
                    stmt.close();
                if (cnn != null)
                    cnn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static String faturaOde(Kullanici kullanici, String aboneNo, double tutar, Odemeler kurumServisi) {
        Connection cnn = null;
        PreparedStatement stmt = null;

        try {
            cnn = DriverManager.getConnection(connectionUrl);
            cnn.setAutoCommit(false); // Transaction Başlat

            // 1. ADIM: Kullanıcının Bakiyesini Kontrol Et ve Düş
            if (kullanici.getBakiye() < tutar) {
                cnn.close();
                return "Yetersiz Bakiye!";
            }

            String sqlBakiyeDus = "UPDATE CiftlikBankMusteriler SET HesapBakiye = HesapBakiye - ? WHERE TCK = ?";
            stmt = cnn.prepareStatement(sqlBakiyeDus);
            stmt.setDouble(1, tutar);
            stmt.setString(2, kullanici.getTCK());
            int bakiyeSonuc = stmt.executeUpdate();
            stmt.close();

            if (bakiyeSonuc > 0) {
                // 2. ADIM: Kurumun Borcunu Sil (Interface üzerinden)
                // Not: Kurumun kendi borcOde metodu transaction dışı çalışıyor olabilir,
                // ama burada mantıksal bütünlük sağlıyoruz.
                String kurumCevabi = kurumServisi.borcOde(aboneNo);

                if (kurumCevabi.contains("Başarılı")) {
                    cnn.commit(); // Her şey yolunda, işlemi onayla

                    // RAM'deki kullanıcıyı güncelle
                    kullanici.setBakiye(kullanici.getBakiye() - tutar);

                    return "SUCCESS";
                } else {
                    cnn.rollback(); // Kurum tarafında hata oldu, parayı iade et
                    return "Kurum tarafında hata: " + kurumCevabi;
                }
            } else {
                cnn.rollback();
                return "Bakiye düşülemedi.";
            }

        } catch (SQLException e) {
            try {
                if (cnn != null)
                    cnn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return "Veritabanı hatası: " + e.getMessage();
        } finally {
            try {
                if (cnn != null)
                    cnn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static String faturaOde(Kullanici kullanici, String aboneNo, double tutar, Odemeler kurumServisi,
            boolean krediKartiKullan) {
        Connection cnn = null;
        PreparedStatement stmt = null;

        try {
            cnn = DriverManager.getConnection(connectionUrl);
            cnn.setAutoCommit(false); // Transaction Başlat

            // --- 1. ADIM: KAYNAK KONTROLÜ VE BAKİYE DÜŞÜMÜ ---

            if (krediKartiKullan) {
                // A) KREDİ KARTI İLE ÖDEME
                if (!kullanici.isKrediDurumu()) {
                    cnn.close();
                    return "Kredi kartınız bulunmamaktadır.";
                }

                double kullanilabilirLimit = kullanici.getKrediLimit() - kullanici.getKrediBakiye();
                if (kullanilabilirLimit < tutar) {
                    cnn.close();
                    return "Kredi Kartı Limiti Yetersiz! (Mevcut: " + kullanilabilirLimit + " TL)";
                }

                // Kredi kartı borcunu arttır (Limitten düşmüş olur)
                String sqlCC = "UPDATE CiftlikBankMusteriler SET KrediBakiye = KrediBakiye + ? WHERE TCK = ?";
                stmt = cnn.prepareStatement(sqlCC);
                stmt.setDouble(1, tutar);
                stmt.setString(2, kullanici.getTCK());
                stmt.executeUpdate();
                stmt.close();

            } else {
                // B) VADESİZ HESAP İLE ÖDEME
                if (kullanici.getBakiye() < tutar) {
                    cnn.close();
                    return "Vadesiz Hesap Bakiyesi Yetersiz! (Mevcut: " + kullanici.getBakiye() + " TL)";
                }

                // Hesaptan parayı düş
                String sqlVadesiz = "UPDATE CiftlikBankMusteriler SET HesapBakiye = HesapBakiye - ? WHERE TCK = ?";
                stmt = cnn.prepareStatement(sqlVadesiz);
                stmt.setDouble(1, tutar);
                stmt.setString(2, kullanici.getTCK());
                stmt.executeUpdate();
                stmt.close();
            }

            // --- 2. ADIM: KURUM BORCUNU SİL ---
            String kurumCevabi = kurumServisi.borcOde(aboneNo);

            if (kurumCevabi.contains("Başarılı")) {
                cnn.commit(); // Her şey yolunda, işlemi onayla

                // RAM'deki kullanıcıyı güncelle (Anlık değişim için)
                if (krediKartiKullan) {
                    kullanici.setKrediBakiye(kullanici.getKrediBakiye() + tutar);
                } else {
                    kullanici.setBakiye(kullanici.getBakiye() - tutar);
                }

                return "SUCCESS";
            } else {
                cnn.rollback(); // Kurum tarafında hata oldu, parayı iade et
                return "Kurum tarafında hata: " + kurumCevabi;
            }

        } catch (SQLException e) {
            try {
                if (cnn != null)
                    cnn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return "Veritabanı hatası: " + e.getMessage();
        } finally {
            try {
                if (cnn != null)
                    cnn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}