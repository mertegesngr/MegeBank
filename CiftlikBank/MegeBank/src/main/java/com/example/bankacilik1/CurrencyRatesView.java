package com.example.bankacilik1;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Separator; // <-- BU EKSİKTİ, EKLENDİ
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.text.DecimalFormat;

public class CurrencyRatesView {

    private ScreenNavigator navigator;
    private VBox ratesContainer;
    private ProgressIndicator loadingSpinner;
    private Label statusLabel;

    // Para birimi formatı (Örn: 28.95)
    private final DecimalFormat df = new DecimalFormat("#0.00");

    public CurrencyRatesView(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    public Pane getView() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.getStyleClass().add("ana-ekran-layout");

        // 1. ÜST HEADER
        mainLayout.setTop(createHeader());

        // 2. ORTA BÖLGE (Kurlar)
        VBox centerContent = new VBox(20);
        centerContent.setPadding(new Insets(30));
        centerContent.setAlignment(Pos.TOP_CENTER);

        // Başlıklar (Alış - Satış)
        HBox titles = new HBox();
        titles.setPadding(new Insets(0, 20, 0, 20));
        Label lblDoviz = new Label("Döviz Cinsi");
        lblDoviz.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");
        lblDoviz.setPrefWidth(150);

        Label lblAlis = new Label("Bankamız Alış");
        lblAlis.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");
        lblAlis.setPrefWidth(100);
        lblAlis.setAlignment(Pos.CENTER_RIGHT);

        Label lblSatis = new Label("Bankamız Satış");
        lblSatis.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");
        lblSatis.setPrefWidth(100);
        lblSatis.setAlignment(Pos.CENTER_RIGHT);

        titles.getChildren().addAll(lblDoviz, createSpacer(), lblAlis, createSpacer(), lblSatis);

        // Kurların Listeleneceği Alan
        ratesContainer = new VBox(10);
        ratesContainer.setAlignment(Pos.TOP_CENTER);

        // Yükleniyor Simgesi
        loadingSpinner = new ProgressIndicator();
        statusLabel = new Label("Kurlar güncelleniyor...");
        statusLabel.setStyle("-fx-text-fill: #7f8c8d;");

        // Yenile Butonu
        Button refreshBtn = new Button("Kurları Yenile");
        refreshBtn.getStyleClass().add("login-button");
        refreshBtn.setOnAction(e -> loadRates());

        // ARTIK BURASI HATA VERMEYECEK (Import eklendi)
        centerContent.getChildren().addAll(titles, new Separator(), ratesContainer, loadingSpinner, statusLabel, refreshBtn);

        mainLayout.setCenter(centerContent);

        // Sayfa açılınca verileri çek
        loadRates();

        return mainLayout;
    }

    /**
     * Arka planda kurları çeken metot
     */
    private void loadRates() {
        loadingSpinner.setVisible(true);
        statusLabel.setText("Piyasa verileri alınıyor...");
        ratesContainer.getChildren().clear();

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                // Thread içinde servisten verileri çekiyoruz DovizServisi.java kullanılıyor

                // 1. DOLAR
                double usdRate = DovizServisi.kurGetir("USD");
                Thread.sleep(300); // API'yi boğmamak için minik bekleme

                // 2. EURO
                double eurRate = DovizServisi.kurGetir("EUR");
                Thread.sleep(300);

                // 3. STERLIN (GBP)
                double gbpRate = DovizServisi.kurGetir("GBP");

                // UI Güncelleme
                javafx.application.Platform.runLater(() -> {
                    addCurrencyRow("ABD Doları (USD)", "$", usdRate, Color.GREEN);
                    addCurrencyRow("Euro (EUR)", "€", eurRate, Color.BLUE);
                    addCurrencyRow("İngiliz Sterlini (GBP)", "£", gbpRate, Color.PURPLE);

                    loadingSpinner.setVisible(false);
                    statusLabel.setText("Veriler güncel: " + java.time.LocalTime.now().toString().substring(0,5));
                });

                return null;
            }
        };

        // Hata olursa
        task.setOnFailed(e -> {
            loadingSpinner.setVisible(false);
            statusLabel.setText("Bağlantı hatası oluştu.");
        });

        new Thread(task).start();
    }

    /**
     * Ekrana tek bir döviz satırı ekler
     */
    private void addCurrencyRow(String name, String symbol, double rate, Color iconColor) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(15));
        row.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 1);");

        // Sol İkon
        StackPane iconPane = new StackPane();
        iconPane.setPrefSize(40, 40);
        iconPane.setStyle("-fx-background-color: " + toHexString(iconColor) + "20; -fx-background-radius: 50;"); // %20 opaklık
        Label symbolLbl = new Label(symbol);
        symbolLbl.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + toHexString(iconColor) + ";");
        iconPane.getChildren().add(symbolLbl);

        // İsim
        Label nameLbl = new Label(name);
        nameLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2c3e50;");
        nameLbl.setPrefWidth(150);
        nameLbl.setPadding(new Insets(0, 0, 0, 10));


        String alisStr = (rate > 0) ? df.format(rate) : "-";
        String satisStr = (rate > 0) ? df.format(rate * 1.03) : "-"; // %3 makas farkı

        Label alisLbl = new Label(alisStr + " ₺");
        alisLbl.setStyle("-fx-font-size: 14px;");
        alisLbl.setPrefWidth(100);
        alisLbl.setAlignment(Pos.CENTER_RIGHT);

        Label satisLbl = new Label(satisStr + " ₺");
        satisLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        satisLbl.setPrefWidth(100);
        satisLbl.setAlignment(Pos.CENTER_RIGHT);

        row.getChildren().addAll(iconPane, nameLbl, createSpacer(), alisLbl, createSpacer(), satisLbl);
        ratesContainer.getChildren().add(row);
    }

    private HBox createHeader() {
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(20));
        headerBox.getStyleClass().add("header-box");

        Button backButton = new Button("← Dashboard");
        backButton.getStyleClass().add("back-button");
        backButton.setOnAction(e -> navigator.showDashboard());

        Label title = new Label("Döviz Kurları");
        title.getStyleClass().add("sub-logo");
        title.setStyle("-fx-padding-bottom: 0;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        headerBox.getChildren().addAll(backButton, spacer, title);
        return headerBox;
    }

    private Region createSpacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    private String toHexString(Color color) {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }
}