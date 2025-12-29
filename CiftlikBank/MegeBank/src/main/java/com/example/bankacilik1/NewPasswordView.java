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
 * EKRAN 3: "Şifre Yenileme - Adım 2" (Onay)
 */
public class NewPasswordView {

    private ScreenNavigator navigator;

    public NewPasswordView(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    public Pane getView() {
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
                // Başarılı giriş ekranına dön
                navigator.showLoginScreen();
            }
        });

        // Giriş ekranına dön
        geriLink.setOnAction(e -> navigator.showLoginScreen());

        newPassLayout.getChildren().addAll(newPassLogo, formGrid, geriLink);
        return newPassLayout;
    }
}