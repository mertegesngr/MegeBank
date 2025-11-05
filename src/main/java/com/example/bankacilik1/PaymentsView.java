package com.example.bankacilik1;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class PaymentsView {

    private ScreenNavigator navigator;
    private BorderPane mainLayout;

    public PaymentsView(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    public Pane getView() {
        mainLayout = new BorderPane();
        mainLayout.getStyleClass().add("ana-ekran-layout");

        // Üst Başlık
        mainLayout.setTop(createHeader("Fatura Ödeme"));

        // Varsayılan olarak Firma Listesini Göster
        showCompanySelection();

        return mainLayout;
    }

    /**
     * EKRAN 1: Firma Seçim Listesi (Grid Yapısı)
     */
    private void showCompanySelection() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        FlowPane grid = new FlowPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(30));
        grid.setAlignment(Pos.CENTER);

        // --- FİRMALARIN TANIMLANDIĞI YER ---
        // Artık Color.ORANGE yerine resim dosya isimlerini ("aksa.png") gönderiyoruz.
        // Bu resimlerin resources/com/example/bankacilik1/images/ klasöründe olduğundan emin ol.

        grid.getChildren().addAll(
                createCompanyCard("AKSA Elektrik", "aksa.png", new Aksa()),
                createCompanyCard("TEDAŞ", "tedas.jpeg", new Cedas()),
                createCompanyCard("MASKİ Su", "maski.jpeg", new Maski()),
                createCompanyCard("TURKCELL", "turkcell.png", new Turkcell()),
                createCompanyCard("TÜRK TELEKOM", "tt.png", new TurkTelekom())
        );

        scrollPane.setContent(grid);
        mainLayout.setCenter(scrollPane);
    }

    /**
     * EKRAN 2: Ödeme Yapma Formu (Gelişmiş)
     * NOT: Renk parametresi kaldırıldı, standart stil kullanılıyor.
     */
    private void showPaymentForm(String firmaAdi, Odemeler kurumServisi) {
        VBox formBox = new VBox(20);
        formBox.setAlignment(Pos.TOP_CENTER);
        formBox.setPadding(new Insets(40));
        formBox.setMaxWidth(400);

        // Başlık
        Label title = new Label(firmaAdi + " Ödeme Ekranı");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Abone No Input
        TextField aboneNoInput = new TextField();
        aboneNoInput.setPromptText("Abone / Tesisat No");
        aboneNoInput.getStyleClass().add("text-field");

        // --- ÖDEME ARACI SEÇİMİ (BAŞLANGIÇTA GİZLİ) ---
        Label kaynakLabel = new Label("Ödeme Yapılacak Hesap:");
        kaynakLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");
        kaynakLabel.setVisible(false);

        ComboBox<String> odemeAraciCombo = new ComboBox<>();
        odemeAraciCombo.setMaxWidth(Double.MAX_VALUE);
        odemeAraciCombo.setVisible(false);

        // Kullanıcı Bilgilerini Çek ve Combo'yu Doldur
        Kullanici user = Query.girisYapanKullanici;

        // 1. Vadesiz Hesap
        String vadesizText = "Vadesiz Hesap (Bakiye: " + user.getBakiye() + " TL)";
        odemeAraciCombo.getItems().add(vadesizText);
        odemeAraciCombo.setValue(vadesizText);

        // 2. Kredi Kartı (Varsa)
        if (user.isKrediDurumu()) {
            double limit = user.getKrediLimit() - user.getKrediBakiye();
            String krediText = "Kredi Kartı (Limit: " + limit + " TL)";
            odemeAraciCombo.getItems().add(krediText);
        }

        // --- BUTONLAR ---
        Button sorgulaBtn = new Button("BORÇ SORGULA");
        sorgulaBtn.setMaxWidth(Double.MAX_VALUE);
        sorgulaBtn.getStyleClass().add("login-button");
        // Standart bir renk (Lacivert)
        sorgulaBtn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white;");

        Label sonucLabel = new Label();
        sonucLabel.setWrapText(true);
        sonucLabel.setStyle("-fx-font-size: 14px;");

        Button odeBtn = new Button("FATURAYI ÖDE");
        odeBtn.setMaxWidth(Double.MAX_VALUE);
        odeBtn.getStyleClass().add("login-button");
        odeBtn.setStyle("-fx-background-color: #27ae60;"); // Yeşil
        odeBtn.setVisible(false);

        // --- SORGULA BUTONU AKSİYONU ---
        sorgulaBtn.setOnAction(e -> {
            String aboneNo = aboneNoInput.getText().trim();
            if (aboneNo.isEmpty()) {
                sonucLabel.setText("Lütfen abone numarası girin.");
                sonucLabel.setTextFill(Color.RED);
                return;
            }

            String cevap = kurumServisi.borcSorgula(aboneNo);

            try {
                double tutar = Double.parseDouble(cevap);
                sonucLabel.setText("Güncel Borç: " + tutar + " TL");
                sonucLabel.setTextFill(Color.BLACK);

                // Borç varsa ödeme araçlarını ve butonu göster
                odeBtn.setVisible(true);
                odeBtn.setUserData(tutar); // Tutarı butona sakla
                kaynakLabel.setVisible(true);
                odemeAraciCombo.setVisible(true);

            } catch (NumberFormatException ex) {
                sonucLabel.setText(cevap);
                sonucLabel.setTextFill(Color.RED);
                odeBtn.setVisible(false);
                kaynakLabel.setVisible(false);
                odemeAraciCombo.setVisible(false);
            }
        });

        // --- ÖDE BUTONU AKSİYONU ---
        odeBtn.setOnAction(e -> {
            double tutar = (double) odeBtn.getUserData();
            String aboneNo = aboneNoInput.getText().trim();

            // Seçilen ödeme aracını kontrol et
            String secilenArac = odemeAraciCombo.getValue();
            boolean isCreditCard = secilenArac != null && secilenArac.contains("Kredi Kartı");

            // Query metodunu çağır
            String sonuc = Query.faturaOde(user, aboneNo, tutar, kurumServisi, isCreditCard);

            if (sonuc.equals("SUCCESS")) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Başarılı");
                alert.setHeaderText("Ödeme Tamamlandı");
                alert.setContentText(tutar + " TL tutarındaki faturanız ödendi.\nKaynak: " + (isCreditCard ? "Kredi Kartı" : "Vadesiz Hesap"));
                alert.showAndWait();
                showCompanySelection(); // Listeye dön
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Hata");
                alert.setHeaderText("Ödeme Yapılamadı");
                alert.setContentText(sonuc);
                alert.showAndWait();
            }
        });

        Button iptalBtn = new Button("Firma Seçimine Dön");
        iptalBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #7f8c8d; -fx-underline: true;");
        iptalBtn.setOnAction(e -> showCompanySelection());

        formBox.getChildren().addAll(title, aboneNoInput, sorgulaBtn, sonucLabel, kaynakLabel, odemeAraciCombo, odeBtn, iptalBtn);
        mainLayout.setCenter(formBox);
    }

    /**
     * Firma Kartı Oluşturucu (Logo ve İsim)
     */
    private VBox createCompanyCard(String name, String logoDosyaAdi, Odemeler strategy) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);
        card.setPrefSize(140, 140);

        // CSS Stil
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 1);");
        card.setCursor(Cursor.HAND);

        // --- RESİM EKLEME KISMI ---
        ImageView logoView = new ImageView();

        try {
            // Resim yolunu bul
            // Bu kısım resimlerin "src/main/resources/com/example/bankacilik1/images/" klasöründe olmasını bekler.
            String imagePath = getClass().getResource("images/" + logoDosyaAdi).toExternalForm();
            Image image = new Image(imagePath);

            logoView.setImage(image);
            logoView.setFitWidth(60);  // Genişlik
            logoView.setFitHeight(60); // Yükseklik
            logoView.setPreserveRatio(true);

            // Yuvarlak kırpma
            Circle clip = new Circle(30, 30, 30);
            logoView.setClip(clip);

        } catch (Exception e) {
            System.out.println("Logo yüklenemedi: " + logoDosyaAdi + " (Klasör yolunu kontrol et)");
            // Hata olursa boş bir daire veya ikon gösterebilirsin
        }

        Label nameLbl = new Label(name);
        nameLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        nameLbl.setWrapText(true);
        nameLbl.setAlignment(Pos.CENTER);

        card.getChildren().addAll(logoView, nameLbl);

        // Tıklama Olayı (Artık renk parametresi göndermiyoruz)
        card.setOnMouseClicked(e -> showPaymentForm(name, strategy));

        // Hover Efekti
        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 8, 0, 0, 2);"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 1);"));

        return card;
    }

    private HBox createHeader(String titleText) {
        HBox headerBox = new HBox(5);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(20, 20, 10, 20));
        headerBox.getStyleClass().add("header-box");

        Button backButton = new Button("← Dashboard");
        backButton.getStyleClass().add("back-button");
        backButton.setOnAction(e -> navigator.showDashboard());

        Label title = new Label(titleText);
        title.getStyleClass().add("sub-logo");
        title.setStyle("-fx-padding-bottom: 0;");

        Region spacerLeft = new Region();
        HBox.setHgrow(spacerLeft, Priority.ALWAYS);
        Region spacerRight = new Region();
        HBox.setHgrow(spacerRight, Priority.ALWAYS);

        headerBox.getChildren().addAll(backButton, spacerLeft, title, spacerRight);
        spacerRight.prefWidthProperty().bind(backButton.widthProperty());

        return headerBox;
    }
}