package com.example.bankacilik1;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import java.time.LocalDate;

public class BankaGiris extends Application {

    private Stage primaryStage;
    private Scene scene;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Mege Bank");

        VBox loginLayout = createLoginLayout();
        scene = new Scene(loginLayout, 400, 600);

        String cssYolu = getClass().getResource("style.css").toExternalForm();
        scene.getStylesheets().add(cssYolu);

        primaryStage.setScene(scene);
        primaryStage.show();
    }
    /**
     * EKRAN 5: "Ana Ekran / Dashboard" (YENİ EKLENDİ)
     * Kullanıcı giriş yaptıktan sonra göreceği ana ekran.
     * Bakiye, Kredi Kartı ve Kampanyaları gösterir.
     */
    private VBox createAnaEkranLayout() {
        VBox mainLayout = new VBox(20);
        mainLayout.setAlignment(Pos.TOP_CENTER);
        mainLayout.setPadding(new Insets(30, 30, 30, 30));

        Text logo = new Text("Hoş Geldiniz");
        logo.getStyleClass().add("logo");

        // Kaydırılabilir bir alan oluşturalım
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true); // Genişliği doldur
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); // Yatay scroll bar'ı gizle
        scrollPane.setStyle("-fx-background-color: transparent;"); // Arka planı şeffaf yap

        VBox contentBox = new VBox(15);
        contentBox.setAlignment(Pos.TOP_CENTER);
        contentBox.setPadding(new Insets(10)); // İçerik için küçük bir dolgu

        // --- 1. Bakiye Kartı ---
        // createInfoCard bir yardımcı metottur (aşağıda)
        VBox bakiyeCard = createInfoCard("Vadesiz Hesap Bakiyesi", "1.250,00 TL");
        bakiyeCard.setOnMouseClicked(e -> {
            System.out.println("Hesap detayları tıklandı.");
            // İleride buraya yeni bir ekran bağlayabilirsiniz:
            // scene.setRoot(createHesapDetayLayout());
        });

        // --- 2. Kredi Kartı Kartı ---
        VBox krediKartiCard = createInfoCard("Kredi Kartı Güncel Borç", "450,00 TL");
        krediKartiCard.setOnMouseClicked(e -> {
            System.out.println("Kredi kartı detayları tıklandı.");
            // scene.setRoot(createKrediKartiLayout());
        });

        // --- 3. Kampanyalar Bölümü ---
        VBox kampanyalarBox = new VBox(10);
        kampanyalarBox.setAlignment(Pos.CENTER_LEFT);
        kampanyalarBox.setPadding(new Insets(10));

        Label kampanyaTitle = new Label("Size Özel Kampanyalar");
        kampanyaTitle.getStyleClass().add("sub-logo"); // "Şifre Yenileme" gibi bir başlık stili

        Hyperlink kampanya1 = new Hyperlink("Market Alışverişinize 50 TL İade!");
        Hyperlink kampanya2 = new Hyperlink("E-ticarette %10 İndirim Fırsatı!");
        Hyperlink kampanya3 = new Hyperlink("Tüm Kampanyaları Gör...");

        kampanya1.setOnAction(e -> System.out.println("Kampanya 1 tıklandı."));
        kampanya2.setOnAction(e -> System.out.println("Kampanya 2 tıklandı."));

        kampanyalarBox.getChildren().addAll(kampanyaTitle, kampanya1, kampanya2, kampanya3);

        // Kartları ve kampanyaları contentBox'a ekle
        contentBox.getChildren().addAll(bakiyeCard, krediKartiCard, kampanyalarBox);
        scrollPane.setContent(contentBox); // ContentBox'u ScrollPane'in içine koy

        // --- 4. Çıkış Butonu ---
        Button cikisButton = new Button("Güvenli Çıkış");
        cikisButton.setMaxWidth(Double.MAX_VALUE);
        cikisButton.getStyleClass().add("login-button"); // Giriş butonuyla aynı stilde

        // Çıkış butonuna basınca giriş ekranına dön
        cikisButton.setOnAction(e -> scene.setRoot(createLoginLayout()));

        // Her şeyi ana düzene ekle
        mainLayout.getChildren().addAll(logo, scrollPane, cikisButton);

        // VBox'ın scrollPane'e büyümesi için öncelik ver
        VBox.setVgrow(scrollPane, javafx.scene.layout.Priority.ALWAYS);

        return mainLayout;
    }


    /**
     * YARDIMCI METOT: "Ana Ekran" için tıklanabilir bilgi kartları oluşturur.
     */
    private VBox createInfoCard(String title, String value) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));
        card.getStyleClass().add("info-card"); // CSS'te stil vermek için
        card.setMaxWidth(Double.MAX_VALUE); // Genişliği doldur

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title"); // CSS

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("card-value"); // CSS

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }
    /**
     * EKRAN 1: "Giriş" (GÜNCELLENDİ)
     */
    private VBox createLoginLayout() {
        VBox mainLayout = new VBox(25);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(30, 30, 30, 30));

        Text logo = new Text("Mege Bank");
        logo.getStyleClass().add("logo");

        GridPane formGrid = new GridPane();
        formGrid.setAlignment(Pos.CENTER);
        formGrid.setVgap(15);

        TextField musteriNoInput = new TextField();
        musteriNoInput.setPromptText("Müşteri No / TCKN");
        formGrid.add(musteriNoInput, 0, 0);

        PasswordField sifreInput = new PasswordField();
        sifreInput.setPromptText("Şifre");
        formGrid.add(sifreInput, 0, 1);

        Button girisButton = new Button("GİRİŞ YAP");
        girisButton.setMaxWidth(Double.MAX_VALUE);
        girisButton.getStyleClass().add("login-button");
        formGrid.add(girisButton, 0, 2);

        // --- YENİ EKLENDİ: Hata Etiketi ---
        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        formGrid.add(errorLabel, 0, 3); // Butonun altına ekle
        // ------------------------------------

        Hyperlink sifremiUnuttumLink = new Hyperlink("Şifremi Unuttum / Anında Şifre");
        Hyperlink hesapAcLink = new Hyperlink("Hemen Başvur / Hesap Aç");

        VBox linklerBox = new VBox(10, sifremiUnuttumLink, hesapAcLink);
        linklerBox.setAlignment(Pos.CENTER);

        // --- GÜNCELLENDİ: Buton Olayı ---
        girisButton.setOnAction(e -> {
            String musteriNo = musteriNoInput.getText().trim();
            String sifre = sifreInput.getText(); // Şifrede trim() kullanmayız

            if (musteriNo.isEmpty() || sifre.isEmpty()) {
                errorLabel.setText("Lütfen tüm alanları doldurun.");
            } else {
                errorLabel.setText(""); // Hata mesajını temizle
                if((Query.girisYap(musteriNo, sifre)))
                {
                    System.out.println("giris basarılı!!");
                    scene.setRoot(createAnaEkranLayout());
                }
                else
                {
                    errorLabel.setText("TC Kimlik Numarası veya şifre yanlış");
                }
                // BURASI ÖNEMLİ:
                // Gerçek uygulamada burada şifre kontrolü yapılır ve
                // başarılıysa ana uygulama ekranına geçilir.
                // Örnek: scene.setRoot(createAnaEkranLayout());


            }
        });

        // --------------------------------

        hesapAcLink.setOnAction(e -> scene.setRoot(createAccountLayout()));
        sifremiUnuttumLink.setOnAction(e -> scene.setRoot(createPasswordResetLayout()));

        mainLayout.getChildren().addAll(logo, formGrid, linklerBox);
        return mainLayout;
    }

    /**
     * EKRAN 2: "Şifre Yenileme - Adım 1" (Kontrol Zaten Ekli)
     */
    private VBox createPasswordResetLayout() {
        VBox resetLayout = new VBox(25);
        resetLayout.setAlignment(Pos.CENTER);
        resetLayout.setPadding(new Insets(30, 30, 30, 30));

        Text resetLogo = new Text("Şifre Yenileme");
        resetLogo.getStyleClass().add("sub-logo");

        GridPane formGrid = new GridPane();
        formGrid.setAlignment(Pos.CENTER);
        formGrid.setVgap(15);

        TextField tcknInput = new TextField();
        tcknInput.setPromptText("TC Kimlik Numarası");
        formGrid.add(tcknInput, 0, 0);

        TextField telefonInput = new TextField();
        telefonInput.setPromptText("Kayıtlı Telefon Numarası");
        formGrid.add(telefonInput, 0, 1);

        Button devamButton = new Button("DEVAM ET");
        devamButton.setMaxWidth(Double.MAX_VALUE);
        devamButton.getStyleClass().add("login-button");
        formGrid.add(devamButton, 0, 2);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        formGrid.add(errorLabel, 0, 3);

        Hyperlink geriLink = new Hyperlink("Giriş Ekranına Geri Dön");

        devamButton.setOnAction(e -> {
            String tckn = tcknInput.getText().trim();
            String telefon = telefonInput.getText().trim();
            if (tckn.isEmpty() || telefon.isEmpty()) {
                errorLabel.setText("Lütfen tüm alanları doldurun.");
            } else {
                errorLabel.setText("");
                System.out.println("SMS gönderiliyor...");
                scene.setRoot(createNewPasswordLayout());
            }
        });

        geriLink.setOnAction(e -> scene.setRoot(createLoginLayout()));

        resetLayout.getChildren().addAll(resetLogo, formGrid, geriLink);
        return resetLayout;
    }

    /**
     * EKRAN 3: "Şifre Yenileme - Adım 2" (Kontrol Zaten Ekli)
     */
    private VBox createNewPasswordLayout() {
        VBox newPassLayout = new VBox(20);
        newPassLayout.setAlignment(Pos.CENTER);
        newPassLayout.setPadding(new Insets(30, 30, 30, 30));

        Text newPassLogo = new Text("Şifre Onayı");
        newPassLogo.getStyleClass().add("sub-logo");

        GridPane formGrid = new GridPane();
        formGrid.setAlignment(Pos.CENTER);
        formGrid.setVgap(15);

        TextField onayKoduInput = new TextField();
        onayKoduInput.setPromptText("Telefonunuza Gelen Onay Kodu");
        formGrid.add(onayKoduInput, 0, 0);

        PasswordField yeniSifreInput = new PasswordField();
        yeniSifreInput.setPromptText("Yeni Şifre");
        formGrid.add(yeniSifreInput, 0, 1);

        PasswordField yeniSifreTekrarInput = new PasswordField();
        yeniSifreTekrarInput.setPromptText("Yeni Şifre (Tekrar)");
        formGrid.add(yeniSifreTekrarInput, 0, 2);

        Button degistirButton = new Button("ŞİFREYİ DEĞİŞTİR");
        degistirButton.setMaxWidth(Double.MAX_VALUE);
        degistirButton.getStyleClass().add("login-button");
        formGrid.add(degistirButton, 0, 3);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        formGrid.add(errorLabel, 0, 4);

        Hyperlink geriLink = new Hyperlink("Giriş Ekranına Geri Dön");

        degistirButton.setOnAction(e -> {
            String kod = onayKoduInput.getText().trim();
            String yeniSifre = yeniSifreInput.getText();
            String yeniSifreTekrar = yeniSifreTekrarInput.getText();
            if (kod.isEmpty() || yeniSifre.isEmpty() || yeniSifreTekrar.isEmpty()) {
                errorLabel.setText("Lütfen tüm alanları doldurun.");
            } else if (!yeniSifre.equals(yeniSifreTekrar)) {
                errorLabel.setText("Girilen şifreler uyuşmuyor.");
            } else {
                errorLabel.setText("");
                System.out.println("Şifre başarıyla değiştirildi!");
                scene.setRoot(createLoginLayout());
            }
        });

        geriLink.setOnAction(e -> scene.setRoot(createLoginLayout()));

        newPassLayout.getChildren().addAll(newPassLogo, formGrid, geriLink);
        return newPassLayout;
    }

    /**
     * EKRAN 4: "Hesap Oluştur" (GÜNCELLENDİ)
     */
    private VBox createAccountLayout() {
        VBox accountLayout = new VBox(20);
        accountLayout.setAlignment(Pos.CENTER);
        accountLayout.setPadding(new Insets(30, 30, 30, 30));

        Text accountLogo = new Text("Yeni Hesap Oluştur");
        accountLogo.getStyleClass().add("sub-logo");

        GridPane formGrid = new GridPane();
        formGrid.setAlignment(Pos.CENTER);
        formGrid.setVgap(15);

        TextField tcknInput = new TextField();
        tcknInput.setPromptText("TC Kimlik Numarası");
        formGrid.add(tcknInput, 0, 0);

        TextField isimInput = new TextField();
        isimInput.setPromptText("İsim");
        formGrid.add(isimInput, 0, 1);

        TextField soyisimInput = new TextField();
        soyisimInput.setPromptText("Soyisim");
        formGrid.add(soyisimInput, 0, 2);

        DatePicker dogumTarihiPicker = new DatePicker();
        dogumTarihiPicker.setPromptText("Doğum Tarihi");
        dogumTarihiPicker.setMaxWidth(Double.MAX_VALUE);
        formGrid.add(dogumTarihiPicker, 0, 3);

        TextField seriNoInput = new TextField();
        seriNoInput.setPromptText("Kimlik Seri No (Örn: A1234567)");
        formGrid.add(seriNoInput, 0, 4);

        Button olusturButton = new Button("HESAP OLUŞTUR");
        olusturButton.setMaxWidth(Double.MAX_VALUE);
        olusturButton.getStyleClass().add("login-button");
        formGrid.add(olusturButton, 0, 5);

        // --- YENİ EKLENDİ: Hata Etiketi ---
        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        formGrid.add(errorLabel, 0, 6); // Butonun altına ekle
        // ------------------------------------

        Hyperlink geriLink = new Hyperlink("Giriş Ekranına Geri Dön");

        // --- GÜNCELLENDİ: Buton Olayı ---
        olusturButton.setOnAction(e -> {
            String tckn = tcknInput.getText().trim();
            String isim = isimInput.getText().trim();
            String soyisim = soyisimInput.getText().trim();
            LocalDate dogumTarihi = dogumTarihiPicker.getValue(); // Bu bir tarih nesnesi, string değil
            String seriNo = seriNoInput.getText().trim();

            // dogumTarihi == null kontrolü, kullanıcının bir tarih seçip seçmediğini kontrol eder
            if (tckn.isEmpty() || isim.isEmpty() || soyisim.isEmpty() || dogumTarihi == null || seriNo.isEmpty()) {
                errorLabel.setText("Lütfen tüm alanları doldurun.");
            } else {
                errorLabel.setText(""); // Hata mesajını temizle
                System.out.println("Yeni Hesap Başvurusu Alındı:");
                System.out.println("TCKN: " + tckn);
                System.out.println("İsim: " + isim);
                System.out.println("Soyisim: " + soyisim);
                System.out.println("Doğum Tarihi: " + dogumTarihi.toString());
                System.out.println("Seri No: " + seriNo);
                if((Query.uyeOlustur(tckn, isim, soyisim, dogumTarihi, seriNo)))
                {
                    System.out.println("basarili");
                }
                else
                {
                    System.out.println("basarisiz");
                }


                // Başarılı kayıt sonrası kullanıcıyı giriş ekranına yönlendirebiliriz
                scene.setRoot(createLoginLayout());
            }
        });
        // --------------------------------

        geriLink.setOnAction(e -> scene.setRoot(createLoginLayout()));

        accountLayout.getChildren().addAll(accountLogo, formGrid, geriLink);
        return accountLayout;
    }


    public static void main(String[] args) {

        launch(args);
    }
}