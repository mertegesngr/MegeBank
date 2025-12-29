package com.example.bankacilik1;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import java.time.LocalDate;

/**
 * EKRAN 4: "Hesap Oluştur"
 */
public class RegisterView {

    private ScreenNavigator navigator;

    public RegisterView(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    public Pane getView() {
        VBox accountLayout = new VBox(20);
        accountLayout.setAlignment(Pos.CENTER);
        accountLayout.setPadding(new Insets(30, 30, 30, 30));

        Text accountLogo = new Text("Yeni Hesap Oluştur");
        accountLogo.getStyleClass().add("sub-logo");

        GridPane formGrid = new GridPane();
        formGrid.setAlignment(Pos.CENTER);
        formGrid.setVgap(10); // Satır aralığını biraz kıstım ki ekrana sığsın
        formGrid.setHgap(10);

        // 1. TCKN
        TextField tcknInput = new TextField();
        tcknInput.setPromptText("TC Kimlik Numarası");
        formGrid.add(tcknInput, 0, 0);

        // 2. İsim
        TextField isimInput = new TextField();
        isimInput.setPromptText("İsim");
        formGrid.add(isimInput, 0, 1);

        // 3. Soyisim
        TextField soyisimInput = new TextField();
        soyisimInput.setPromptText("Soyisim");
        formGrid.add(soyisimInput, 0, 2);

        // 4. Doğum Tarihi
        DatePicker dogumTarihiPicker = new DatePicker();
        dogumTarihiPicker.setPromptText("Doğum Tarihi");
        dogumTarihiPicker.setMaxWidth(Double.MAX_VALUE);
        formGrid.add(dogumTarihiPicker, 0, 3);

        // 5. Seri No
        TextField seriNoInput = new TextField();
        seriNoInput.setPromptText("Kimlik Seri No (Örn: A1234567)");
        formGrid.add(seriNoInput, 0, 4);

        // --- YENİ EKLENEN KISIMLAR ---

        // 6. Şifre (PasswordField karakterleri gizler)
        PasswordField sifreInput = new PasswordField();
        sifreInput.setPromptText("Şifre Belirle");
        formGrid.add(sifreInput, 0, 5);

        // 7. Şifre Tekrar
        PasswordField sifreDogrulaInput = new PasswordField();
        sifreDogrulaInput.setPromptText("Şifreyi Tekrar Gir");
        formGrid.add(sifreDogrulaInput, 0, 6);

        // -----------------------------

        Button olusturButton = new Button("KAYDI TAMAMLA");
        olusturButton.setMaxWidth(Double.MAX_VALUE);
        olusturButton.getStyleClass().add("login-button");
        formGrid.add(olusturButton, 0, 7); // Sırası kaydı

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        formGrid.add(errorLabel, 0, 8); // Sırası kaydı

        Hyperlink geriLink = new Hyperlink("Vazgeç ve Giriş Ekranına Dön");

        // BUTON AKSİYONU
        olusturButton.setOnAction(e -> {
            String tckn = tcknInput.getText().trim();
            String isim = isimInput.getText().trim();
            String soyisim = soyisimInput.getText().trim();
            LocalDate dogumTarihi = dogumTarihiPicker.getValue();
            String seriNo = seriNoInput.getText().trim();
            String sifre = sifreInput.getText();
            String sifreDogrula = sifreDogrulaInput.getText();

            // 1. Boş Alan Kontrolü
            if (tckn.isEmpty() || isim.isEmpty() || soyisim.isEmpty() || dogumTarihi == null || seriNo.isEmpty() || sifre.isEmpty()) {
                errorLabel.setText("Lütfen tüm alanları doldurun.");
                return; // Fonksiyondan çık
            }

            // 2. Şifre Uyuşmazlık Kontrolü
            if (!sifre.equals(sifreDogrula)) {
                errorLabel.setText("Şifreler birbiriyle uyuşmuyor!");
                return; // Fonksiyondan çık
            }

            // 3. Veritabanı İşlemi
            // Query sınıfındaki metodun boolean döndürdüğünü varsayarak if içine alıyoruz.
            boolean isSuccess = Query.uyeOlustur(tckn, isim, soyisim, dogumTarihi, seriNo, sifre);

            if (isSuccess) {
                errorLabel.setText(""); // Hata mesajını temizle

                // BAŞARILI UYARISI PENCERESİ (ALERT)
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Kayıt Başarılı");
                alert.setHeaderText(null);
                alert.setContentText("Hesabınız başarıyla oluşturuldu!\nGiriş ekranına yönlendiriliyorsunuz.");

                // Kullanıcı "Tamam"a basınca giriş ekranına git
                alert.showAndWait();
                navigator.showLoginScreen();

            } else {
                // Veritabanı veya kimlik doğrulama hatası (Query sınıfındaki konsol çıktılarına göre)
                errorLabel.setText("Kayıt başarısız! Bilgilerinizi kontrol edin.");
            }
        });

        // "Vazgeç" linkine basınca direkt giriş ekranına dön
        geriLink.setOnAction(e -> navigator.showLoginScreen());

        accountLayout.getChildren().addAll(accountLogo, formGrid, geriLink);
        return accountLayout;
    }
}