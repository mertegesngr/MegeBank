package com.example.bankacilik1;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.math.BigDecimal;
import java.util.List;

public class BistGorunum {

    private ScreenNavigator navigator;
    private TableView<BistData.Hisse> table;
    // Verileri tutan ana liste
    private ObservableList<BistData.Hisse> masterData = FXCollections.observableArrayList();

    // Canlı akışı kontrol etmek için bayrak
    private volatile boolean isRunning = true;

    public BistGorunum(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    public Pane getView() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.getStyleClass().add("ana-ekran-layout");

        // Header
        mainLayout.setTop(createHeader());

        // Orta Bölge
        VBox centerContent = new VBox(15);
        centerContent.setPadding(new Insets(20));
        centerContent.setAlignment(Pos.TOP_CENTER);

        // Arama
        TextField searchField = new TextField();
        searchField.setPromptText("Hisse Ara...");
        searchField.getStyleClass().add("text-field");
        searchField.setMaxWidth(400);

        // Tablo Kurulumu
        createTable();

        // Filtreleme (Arama) Mantığı
        FilteredList<BistData.Hisse> filteredData = new FilteredList<>(masterData, p -> true);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredData.setPredicate(hisse -> {
                if (newVal == null || newVal.isEmpty()) return true;
                return hisse.getSembol().toLowerCase().contains(newVal.toLowerCase());
            });
        });

        SortedList<BistData.Hisse> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sortedData);

        // Canlı Veri Akışını Başlat
        startLiveFeed();

        // Sayfadan çıkınca döngüyü durdurmak için 'Back' butonuna mantık ekleyeceğiz

        centerContent.getChildren().addAll(searchField, table);
        mainLayout.setCenter(centerContent);

        return mainLayout;
    }

    private void createTable() {
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // 1. Sembol
        TableColumn<BistData.Hisse, String> colSembol = new TableColumn<>("Hisse");
        colSembol.setCellValueFactory(new PropertyValueFactory<>("sembol"));
        colSembol.setStyle("-fx-font-weight: bold;");

        // 2. Fiyat (Renkli)
        TableColumn<BistData.Hisse, BigDecimal> colFiyat = new TableColumn<>("Fiyat (TL)");
        colFiyat.setCellValueFactory(new PropertyValueFactory<>("fiyat"));

        // 3. Değişim (Renkli + Ok İşareti)
        TableColumn<BistData.Hisse, BigDecimal> colDegisim = new TableColumn<>("Değişim %");
        colDegisim.setCellValueFactory(new PropertyValueFactory<>("degisimYuzdesi"));

        // RENKLENDİRME MANTIĞI (Cell Factory)
        colDegisim.setCellFactory(column -> new TableCell<BistData.Hisse, BigDecimal>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    double val = item.doubleValue();

                    // Pozitifse YEŞİL, Negatifse KIRMIZI
                    if (val > 0) {
                        setText("▲ " + item + "%");
                        setTextFill(Color.web("#27ae60")); // Yeşil
                        setStyle("-fx-font-weight: bold;");
                    } else if (val < 0) {
                        setText("▼ " + item + "%");
                        setTextFill(Color.web("#c0392b")); // Kırmızı
                        setStyle("-fx-font-weight: bold;");
                    } else {
                        setText("➖ " + item + "%");
                        setTextFill(Color.GRAY);
                    }
                }
            }
        });

        // 4. Hacim
        TableColumn<BistData.Hisse, Long> colHacim = new TableColumn<>("Hacim");
        colHacim.setCellValueFactory(new PropertyValueFactory<>("hacim"));

        table.getColumns().addAll(colSembol, colFiyat, colDegisim, colHacim);
    }

    /**
     * ARKA PLANDA SÜREKLİ ÇALIŞAN CANLI VERİ DÖNGÜSÜ
     */
    private void startLiveFeed() {
        Thread liveThread = new Thread(() -> {
            BistData veriServisi = new BistData();

            while (isRunning) {
                try {
                    // Verileri Çek
                    List<BistData.Hisse> yeniVeriler = veriServisi.anlikVerileriGetir();

                    // UI'ı güncelle (JavaFX Thread içinde olmalı)
                    Platform.runLater(() -> {
                        // Mevcut listeyi güncelle (ekran titremesin diye clear yerine setAll)
                        masterData.setAll(yeniVeriler);
                    });

                    // 2.5 Saniye Bekle (Hızını buradan ayarlayabilirsin)
                    Thread.sleep(2500);

                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        // Program kapanırsa bu thread de kapansın
        liveThread.setDaemon(true);
        liveThread.start();
    }

    private HBox createHeader() {
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(20));
        headerBox.getStyleClass().add("header-box");

        Button backButton = new Button("← Dashboard");
        backButton.getStyleClass().add("back-button");

        // Geriye basınca döngüyü durdurmalıyız ki arkada boşuna çalışmasın
        backButton.setOnAction(e -> {
            isRunning = false; // Döngüyü durdur
            navigator.showDashboard();
        });

        Label title = new Label("Borsa İstanbul (Canlı Akış)");
        title.getStyleClass().add("sub-logo");
        title.setStyle("-fx-padding-bottom: 0;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Canlı olduğunu belirten küçük bir ikon/yazı
        Label liveBadge = new Label("● CANLI");
        liveBadge.setStyle("-fx-text-fill: red; -fx-font-weight: bold; -fx-font-size: 10px; -fx-border-color: red; -fx-padding: 3; -fx-border-radius: 3;");

        headerBox.getChildren().addAll(backButton, spacer, title, liveBadge);
        return headerBox;
    }
}