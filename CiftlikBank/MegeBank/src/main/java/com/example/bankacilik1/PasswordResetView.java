package com.example.bankacilik1;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/**
 * EKRAN 2: "Şifre Yenileme - Adım 1"
 */
public class PasswordResetView {

    private ScreenNavigator navigator;

    public PasswordResetView(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    public Pane getView() {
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
                // Yeni şifre ekranına git
                navigator.showNewPasswordScreen();
            }
        });

        // Giriş ekranına dön
        geriLink.setOnAction(e -> navigator.showLoginScreen());

        resetLayout.getChildren().addAll(resetLogo, formGrid, geriLink);
        return resetLayout;
    }
}