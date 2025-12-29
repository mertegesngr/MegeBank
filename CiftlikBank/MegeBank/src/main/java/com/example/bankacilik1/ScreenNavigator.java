package com.example.bankacilik1;

/**
 * Ekranlar arası geçişi yönetmek için kullanılan arayüz.
 * BankaGiris sınıfı bu arayüzü uygular.
 * Diğer tüm View sınıfları ana uygulamaya ne yapacağını
 * söylemek için bu arayüzü kullanır.
 */
public interface ScreenNavigator {
    void showLoginScreen();

    void showDashboard();

    void showRegisterScreen();

    void showPasswordResetScreen();

    void showNewPasswordScreen();

    void showTransferScreen();

    void showCreditCardApplicationScreen();

    void showPaymentsScreen();

    void showBistScreen();

    void showCurrencyRatesScreen();
}