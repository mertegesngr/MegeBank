package com.example.bankacilik1;// Gerekli tüm JavaFX sınıflarını içe aktarıyoruz
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane; // Izgara düzeni için
import javafx.stage.Stage;
import javafx.geometry.Insets; // Kenar boşlukları için

// Her JavaFX uygulaması 'Application' sınıfından miras almalıdır
public class Aps extends Application {

    // 'main' metodu sadece JavaFX'i başlatmak için 'launch' komutunu çağırır
    public static void main(String[] args) {
        launch(args);
    }

    // Bu metot, JavaFX çalıştığında otomatik olarak çağrılan ana metottur
    @Override
    public void start(Stage primaryStage) {

        // 1. Pencerenin başlığını ayarla (Stage)
        primaryStage.setTitle("Banka Uygulaması Giriş");

        // 2. Bir düzen (Layout) oluştur. GridPane formlar için mükemmeldir.
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20, 20, 20, 20)); // Pencere kenarlarından boşluk
        grid.setVgap(10); // Dikey boşluk
        grid.setHgap(10); // Yatay boşluk

        // 3. Bileşenleri (Nodes) oluştur
        Label kullaniciAdiLabel = new Label("Kullanıcı Adı:");
        TextField kullaniciAdiInput = new TextField();

        Label sifreLabel = new Label("Şifre:");
        PasswordField sifreInput = new PasswordField(); // Şifreyi gizler

        Button girisButton = new Button("Giriş Yap");
        Label mesajLabel = new Label(); // Başarılı/başarısız giriş mesajı için

        // 4. Bileşenleri ızgaraya (GridPane) ekle
        // (Bileşen, kolon, satır)
        grid.add(kullaniciAdiLabel, 0, 0);
        grid.add(kullaniciAdiInput, 1, 0);

        grid.add(sifreLabel, 0, 1);
        grid.add(sifreInput, 1, 1);

        grid.add(girisButton, 1, 2);
        grid.add(mesajLabel, 1, 3);

        // 5. Butona tıklama olayı (Event Handling) ekle
        girisButton.setOnAction(e -> {
            String username = kullaniciAdiInput.getText();
            String password = sifreInput.getText();

            // Burada kendi banka mantığını kontrol et
            if (username.equals("kullanici") && password.equals("1234")) {
                mesajLabel.setText("Giriş başarılı!");
                mesajLabel.setStyle("-fx-text-fill: green;"); // Yazı rengini yeşil yap

                // Buradan ana uygulama ekranını açan bir metot çağırabilirsin
                // ornegin: anaEkraniGoster(primaryStage);

            } else {
                mesajLabel.setText("Kullanıcı adı veya şifre hatalı!");
                mesajLabel.setStyle("-fx-text-fill: red;"); // Yazı rengini kırmızı yap
            }
        });

        // 6. Düzeni (GridPane) bir Perdeye (Scene) ata
        Scene scene = new Scene(grid, 400, 250); // (içerik, genişlik, yükseklik)

        // 7. Perdeyi Sahneye (Stage) koy
        primaryStage.setScene(scene);

        // 8. Sahneyi (Pencereyi) göster
        primaryStage.show();
    }
}