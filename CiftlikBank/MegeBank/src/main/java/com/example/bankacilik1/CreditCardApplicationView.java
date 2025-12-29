package com.example.bankacilik1;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class CreditCardApplicationView {

    private ScreenNavigator navigator;

    public CreditCardApplicationView(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    public Pane getView() {
        VBox mainLayout = new VBox(20);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(40));
        // Arka plan rengini veya stilini CSS'den alabilirsin
        mainLayout.setStyle("-fx-background-color: #ffffff;");

        // Başlık
        Text title = new Text("Kredi Kartı Başvurusu");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-fill: #2c3e50;");

        // Açıklama
        Label desc = new Label("Lütfen kartınız için talep ettiğiniz limiti giriniz.");
        desc.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

        // Limit Giriş Alanı
        TextField limitInput = new TextField();
        limitInput.setPromptText("Örn: 10000");
        limitInput.setMaxWidth(300);
        limitInput.setStyle("-fx-padding: 10; -fx-border-color: #bdc3c7; -fx-background-radius: 5; -fx-border-radius: 5;");

        // Sadece sayı girilmesini sağlayan kontrol (Listener)
        limitInput.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                limitInput.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        // Hata Mesajı Alanı
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");

        // Butonlar Grubu
        Button onaylaBtn = new Button("BAŞVURUYU TAMAMLA");
        onaylaBtn.getStyleClass().add("login-button"); // Var olan stilini kullanıyoruz
        onaylaBtn.setMaxWidth(300);

        Hyperlink iptalLink = new Hyperlink("Vazgeç ve Geri Dön");
        iptalLink.setOnAction(e -> navigator.showDashboard());

        // Buton Aksiyonu
        onaylaBtn.setOnAction(e -> {
            String input = limitInput.getText().trim();

            if (input.isEmpty()) {
                errorLabel.setText("Lütfen bir limit belirleyin.");
                return;
            }

            double limit = Double.parseDouble(input);

            // Maksimum limit kontrolü (Örnek: 100.000 TL)
            if (limit < 1000 || limit > 100000) {
                errorLabel.setText("Limit 1.000 TL ile 100.000 TL arasında olmalıdır.");
                return;
            }

            // Veritabanı İşlemi
            Kullanici user = Query.girisYapanKullanici;
            if (user != null) {
                boolean sonuc = Query.krediBasvurusuYap(user.getTCK(), limit);

                if (sonuc) {
                    // Başarılı Alert
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Başarılı");
                    alert.setHeaderText("Tebrikler!");
                    alert.setContentText("Kredi kartınız başarıyla oluşturuldu.\nLimitiniz: " + limit + " TL");
                    alert.showAndWait();

                    // Ana ekrana geri dön 
                    navigator.showDashboard();
                } else {
                    errorLabel.setText("Bir hata oluştu. Lütfen tekrar deneyin.");
                }
            }
        });

        mainLayout.getChildren().addAll(title, desc, limitInput, errorLabel, onaylaBtn, iptalLink);
        return mainLayout;
    }
}