package com.example.bankacilik1;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/**
 * EKRAN 1: Giriş
 * Sadece giriş ekranının bileşenlerini oluşturur ve yönetir.
 */
public class LoginView {

    private ScreenNavigator navigator;

    public LoginView(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    public Pane getView() {
        VBox mainLayout = new VBox(25);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(30, 30, 30, 30));

        Text logo = new Text("Çiftlik Bankası");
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

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        formGrid.add(errorLabel, 0, 3);

        Hyperlink sifremiUnuttumLink = new Hyperlink("Şifremi Unuttum / Anında Şifre");
        Hyperlink hesapAcLink = new Hyperlink("Hemen Başvur / Hesap Aç");

        VBox linklerBox = new VBox(10, sifremiUnuttumLink, hesapAcLink);
        linklerBox.setAlignment(Pos.CENTER);

        // --- EYLEMLER ---
        girisButton.setOnAction(e -> {
            String musteriNo = musteriNoInput.getText().trim();
            String sifre = sifreInput.getText();

            if (musteriNo.isEmpty() || sifre.isEmpty()) {
                errorLabel.setText("Lütfen tüm alanları doldurun.");
            } else {
                errorLabel.setText("");
                if (Query.girisYap(musteriNo, sifre) != null) {
                    System.out.println("Giriş denemesi: " + musteriNo);
                    // Ana uygulamaya ana ekranı göstermesini söyle
                    navigator.showDashboard();
                } else {
                    errorLabel.setText("TC Kimlik Numarası veya şifre yanlış");
                }
            }
        });

        // Ana uygulamaya kayıt ekranını göstermesini söyle
        hesapAcLink.setOnAction(e -> navigator.showRegisterScreen());

        // Ana uygulamaya şifre yenileme ekranını göstermesini söyle
        sifremiUnuttumLink.setOnAction(e -> navigator.showPasswordResetScreen());

        mainLayout.getChildren().addAll(logo, formGrid, linklerBox);
        return mainLayout;
    }
}