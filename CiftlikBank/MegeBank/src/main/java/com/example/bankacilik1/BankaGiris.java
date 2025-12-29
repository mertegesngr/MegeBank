package com.example.bankacilik1;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class BankaGiris extends Application implements ScreenNavigator {

    private Stage primaryStage;
    private Scene scene;

    public static void main(String[] args) {
        launch(args);
    }


    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Çiftlik Bankası");

        LoginView loginView = new LoginView(this);


        scene = new Scene(loginView.getView(), 500, 600);

        // CSS dosyasını yükle
        try {
            String cssYolu = getClass().getResource("style.css").toExternalForm();
            scene.getStylesheets().add(cssYolu);
        } catch (Exception e) {
            System.out.println("CSS dosyası yüklenemedi (Dosya yoksa sorun değil)");
        }


        primaryStage.setResizable(false);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // --- ScreenNavigator Arayüz Metotları ---

    @Override
    public void showLoginScreen() {
        LoginView loginView = new LoginView(this);
        scene.setRoot(loginView.getView());
    }

    @Override
    public void showDashboard() {
        DashboardView dashboardView = new DashboardView(this);
        scene.setRoot(dashboardView.getView());
    }

    @Override
    public void showRegisterScreen() {
        RegisterView registerView = new RegisterView(this);
        scene.setRoot(registerView.getView());
    }

    @Override
    public void showPasswordResetScreen() {
        PasswordResetView passwordResetView = new PasswordResetView(this);
        scene.setRoot(passwordResetView.getView());
    }

    @Override
    public void showNewPasswordScreen() {
        NewPasswordView newPasswordView = new NewPasswordView(this);
        scene.setRoot(newPasswordView.getView());
    }

    @Override
    public void showTransferScreen() {
        TransferView transferView = new TransferView(this);
        scene.setRoot(transferView.getView());
    }

    @Override
    public void showCreditCardApplicationScreen() {
        // DÜZELTME: mainLayout yerine scene.setRoot kullanıldı.
        CreditCardApplicationView view = new CreditCardApplicationView(this);
        scene.setRoot(view.getView());
    }
    @Override
    public void showPaymentsScreen() {
        PaymentsView paymentsView = new PaymentsView(this);
        scene.setRoot(paymentsView.getView());
    }
    @Override
    public void showBistScreen() {
        BistGorunum bistView = new BistGorunum(this);
        scene.setRoot(bistView.getView());
    }
    @Override
    public void showCurrencyRatesScreen() {
        CurrencyRatesView view = new CurrencyRatesView(this);
        scene.setRoot(view.getView());
    }

}