package com.example.bankacilik1;

/**
 * Ekranlar arası geçişi yönetmek için kullanılan arayüz (Interface).
 * BankaGiris sınıfı bu arayüzü uygular (implements).
 * Diğer tüm View (Ekran) sınıfları, ana uygulamaya ne yapacağını
 * söylemek için bu arayüzü kullanır.
 */
public interface ScreenNavigator {
    void showLoginScreen();
    void showDashboard();
    void showRegisterScreen();
    void showPasswordResetScreen();
    void showNewPasswordScreen();
    void showTransferScreen();

    // YENİ EKLENEN METOT:
    void showCreditCardApplicationScreen();
    void showPaymentsScreen();
}