package com.example.bankacilik1;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;

import java.text.NumberFormat;
import java.util.Locale;

/*
 * EKRAN 5: "Ana Ekran / Dashboard"
 * - Dinamik Header 
 * - Dinamik Bakiye ve IBAN
 * - Koşullu Kredi Kartı Görünümü
 * - Borsa ve Döviz Butonları 
 * - Kampanyalar
 */
public class DashboardView {

    private ScreenNavigator navigator;
    private Button currentSelectedNavButton = null;

    public DashboardView(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    public Pane getView() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.getStyleClass().add("ana-ekran-layout");

        // --- DİNAMİK VERİ ÇEKME ---
        Kullanici kullanici = Query.girisYapanKullanici;

        // Güvenlik: Kullanıcı yoksa giriş ekranına at
        if (kullanici == null) {
            mainLayout.setCenter(new Label("Oturum bilgisi alınamadı."));
            javafx.application.Platform.runLater(() -> navigator.showLoginScreen());
            return mainLayout;
        }

        // --- 1. ÜST BÖLGE: Header ---
        mainLayout.setTop(createHeader(kullanici));

        // --- 2. ORTA BÖLGE: Kaydırılabilir İçerik ---
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("scroll-pane");

        VBox contentBox = new VBox(20);
        contentBox.setAlignment(Pos.TOP_CENTER);
        contentBox.setPadding(new Insets(20, 20, 80, 20)); // Alttan boşluk (Nav bar için)

        // A. VADESİZ HESAP KARTI
        String formatliBakiye = formatCurrency(kullanici.getBakiye());
        String kullaniciIBAN = (kullanici.getIBAN() != null) ? kullanici.getIBAN() : "IBAN Oluşturuluyor...";

        VBox bakiyeCard = createInfoCard(
                "Vadesiz Hesap",
                formatliBakiye,
                kullaniciIBAN);
        bakiyeCard.setOnMouseClicked(e -> System.out.println("Hesap detayları tıklandı."));

        // B. KREDİ KARTI MANTIĞI (Dinamik)
        javafx.scene.Node krediKartiNode;
        if (kullanici.isKrediDurumu()) {
            // DURUM 1: Kredi kartı var -> GLASS CARD GÖSTER
            krediKartiNode = createGlassCreditCard(kullanici);
        } else {
            // DURUM 2: Kredi kartı yok -> BAŞVURU KARTI GÖSTER
            krediKartiNode = createCreditCardApplicationCard();
        }

        // C. HIZLI İŞLEMLER (Borsa & Döviz Eklendi)
        HBox quickActionsBox = createQuickActions();

        // D. KAMPANYALAR (Yaşa Göre Dinamik)
        VBox kampanyalarBox = createCampaignsCard(kullanici);

        contentBox.getChildren().addAll(bakiyeCard, krediKartiNode, quickActionsBox, kampanyalarBox);
        scrollPane.setContent(contentBox);
        mainLayout.setCenter(scrollPane);

        // --- 3. ALT BÖLGE: Navigasyon ---
        HBox navBar = createBottomNavBar();
        mainLayout.setBottom(navBar);

        return mainLayout;
    }

    // =============================================================================
    // YARDIMCI METOTLAR
    // =============================================================================

    /**
     * Parayı "1.250,75 ₺" formatına çevirir.
     */
    private StackPane createGlassCreditCard(Kullanici kullanici) {
        // 1. ANA KUTU (Container)
        StackPane cardContainer = new StackPane();
        cardContainer.getStyleClass().add("glass-card-container");
        // CSS'teki boyutlar: width: 11.875em (~190px), height: 15.875em (~250px)
        cardContainer.setPrefSize(200, 260);
        cardContainer.setMaxSize(200, 260);
        cardContainer.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #4facfe 0%, #00f2fe 100%); -fx-background-radius: 15;");

        // Turuncu Daire ::before
        javafx.scene.shape.Circle decorationCircle = new javafx.scene.shape.Circle(30);
        decorationCircle.setFill(javafx.scene.paint.Color.web("#fab5704c")); // #fab5704c
        decorationCircle.setTranslateX(60); // Right: 7%
        decorationCircle.setTranslateY(-40); // Top: 30%

        // Dikey Çizgi ::after
        javafx.scene.shape.Line decorationLine = new javafx.scene.shape.Line(0, 0, 0, 40);
        decorationLine.setStroke(javafx.scene.paint.Color.WHITE);
        decorationLine.setStrokeWidth(1);
        decorationLine.setTranslateX(70); // Sağ tarafa yasla
        decorationLine.setTranslateY(-90); // Yukarı yasla

        // 3. İÇERİK KUTUSU VBox
        VBox contentBox = new VBox();
        contentBox.setPadding(new Insets(20));
        contentBox.setSpacing(25); // Elemanlar arası boşluk
        contentBox.setAlignment(Pos.CENTER_LEFT);

        // --- Kart İçeriği ---

        // Başlık
        Label title = new Label("ÇİFTLİK\nKART");
        title.getStyleClass().add("glass-card-title");

        // İsim Bölümü
        VBox nameBox = new VBox(2);
        Label lblName = new Label("KART SAHİBİ");
        lblName.getStyleClass().add("glass-card-label");
        Label valName = new Label(kullanici.getIsim().toUpperCase() + " " + kullanici.getSoyisim().toUpperCase());
        valName.getStyleClass().add("glass-card-value");
        nameBox.getChildren().addAll(lblName, valName);

        // Numara Bölümü
        VBox numBox = new VBox(2);
        Label lblNum = new Label("KART NUMARASI");
        lblNum.getStyleClass().add("glass-card-label");
        // Güvenlik için maskelenmiş numara
        Label valNum = new Label("**** **** **** " + (kullanici.getTCK().substring(7)));
        valNum.getStyleClass().add("glass-card-value");
        numBox.getChildren().addAll(lblNum, valNum);

        // Limit ve Tarih (Yan Yana)
        HBox bottomRow = new HBox(20);

        VBox limitBox = new VBox(2);
        Label lblLimit = new Label("LİMİT");
        lblLimit.getStyleClass().add("glass-card-label");
        Label valLimit = new Label(formatCurrency(kullanici.getKrediLimit()));
        valLimit.getStyleClass().add("glass-card-value");
        valLimit.setStyle("-fx-font-size: 12px;"); // Limit biraz küçük sığsın
        limitBox.getChildren().addAll(lblLimit, valLimit);

        VBox dateBox = new VBox(2);
        Label lblDate = new Label("S.K.T");
        lblDate.getStyleClass().add("glass-card-label");
        Label valDate = new Label("01/28");
        valDate.getStyleClass().add("glass-card-value");
        valDate.setStyle("-fx-font-size: 12px;");
        dateBox.getChildren().addAll(lblDate, valDate);

        bottomRow.getChildren().addAll(limitBox, dateBox);

        // Hepsini birleştir
        contentBox.getChildren().addAll(title, nameBox, numBox, bottomRow);

        // Katmanları birleştir
        cardContainer.getChildren().addAll(decorationCircle, decorationLine, contentBox);

        // Tıklama Olayı
        // TODO: Boş bırakıldı, detay ekranı eklenebilir
        cardContainer.setOnMouseClicked(e -> System.out.println("Kredi Kartı detayları"));

        return cardContainer;
    }

    private String formatCurrency(double amount) {
        Locale trLocale = new Locale("tr", "TR");
        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(trLocale);
        return currencyFormatter.format(amount);
    }

    /**
     * Kullanıcının yaş grubuna göre özel kampanyalar
     */
    private VBox createCampaignsCard(Kullanici kullanici) {
        VBox kampanyalarBox = new VBox(15);
        kampanyalarBox.getStyleClass().add("campaigns-card");
        kampanyalarBox.setPadding(new Insets(15));

        Label kampanyaTitle = new Label("Sana Özel Fırsatlar");
        kampanyaTitle.getStyleClass().add("campaign-title");
        kampanyalarBox.getChildren().add(kampanyaTitle);

        int yasGrubu = kullanici.getYasaBagilSinif();

        if (yasGrubu == 1) {
            // --- GRUP 1: GENÇ / ÖĞRENCİ ---
            kampanyalarBox.getChildren().addAll(
                    createCampaignItem("🎵 Spotify & Netflix", "%50 İade Fırsatı!", "#1db954"),
                    createCampaignItem("🎮 Steam & Oyun", "Harcamanın %20'si bizden", "#171a21"),
                    createCampaignItem("🍔 Burger King", "Menülerde 1 Alana 1 Bedava", "#f39c12"),
                    createCampaignItem("☕ Kahve Dünyası", "İkinci kahven %50 indirimli", "#6f4e37"));
        } else {
            // --- GRUP 2: YETİŞKİN / GENEL ---
            kampanyalarBox.getChildren().addAll(
                    createCampaignItem("🛒 Market Alışverişi", "500 TL üzeri harcamaya 50 TL puan", "#e67e22"),
                    createCampaignItem("⛽ Akaryakıt", "4. deponda %5 indirim", "#c0392b"),
                    createCampaignItem("⚡ Otomatik Fatura", "Talimat ver, faturanın %10'u iade", "#f1c40f"),
                    createCampaignItem("✈️ Seyahat & Tatil", "Uçak biletlerinde 3 taksit imkanı", "#3498db"));
        }

        Hyperlink tumunuGor = new Hyperlink("Tüm Kampanyaları İncele ->");
        tumunuGor.getStyleClass().add("campaign-link");
        tumunuGor.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");
        kampanyalarBox.getChildren().add(tumunuGor);

        return kampanyalarBox;
    }

    private HBox createCampaignItem(String title, String desc, String colorHex) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle(
                "-fx-background-color: #f8f9fa; -fx-background-radius: 10; -fx-border-color: #ecf0f1; -fx-border-radius: 10;");
        row.setCursor(Cursor.HAND);

        Region colorStrip = new Region();
        colorStrip.setMinWidth(5);
        colorStrip.setMinHeight(35);
        colorStrip.setStyle("-fx-background-color: " + colorHex + "; -fx-background-radius: 5;");

        VBox textContainer = new VBox(2);
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #2c3e50;");
        Label descLbl = new Label(desc);
        descLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");
        textContainer.getChildren().addAll(titleLbl, descLbl);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label arrow = new Label("❯");
        arrow.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 14px;");

        row.getChildren().addAll(colorStrip, textContainer, spacer, arrow);

        row.setOnMouseEntered(e -> row.setStyle(
                "-fx-background-color: #ffffff; -fx-background-radius: 10; -fx-border-color: #bdc3c7; -fx-border-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);"));
        row.setOnMouseExited(e -> row.setStyle(
                "-fx-background-color: #f8f9fa; -fx-background-radius: 10; -fx-border-color: #ecf0f1; -fx-border-radius: 10;"));
        row.setOnMouseClicked(e -> System.out.println(title + " tıklandı."));

        return row;
    }

    private VBox createCreditCardApplicationCard() {
        VBox card = new VBox(10);
        card.getStyleClass().add("info-card-modern");
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinHeight(120);
        card.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Kredi Kartı");
        titleLabel.getStyleClass().add("card-title-modern");

        Label messageLabel = new Label("Aktif bir kredi kartınız bulunmamaktadır.");
        messageLabel.getStyleClass().add("card-subtitle-modern");
        messageLabel.setStyle("-fx-text-fill: #95a5a6;");

        // ! --- BUTON GÜNCELLEMESİ BURADA ---
        Button applyButton = new Button("Kart Başvurusu Yap");
        // Eski stili silip yenisini ekle
        applyButton.getStyleClass().clear();
        applyButton.getStyleClass().add("modern-black-button");

        // Boyutlandırma
        applyButton.setMaxWidth(Double.MAX_VALUE);
        // ! ---------------------------------

        applyButton.setOnAction(e -> navigator.showCreditCardApplicationScreen());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        card.getChildren().addAll(titleLabel, messageLabel, spacer, applyButton);

        card.setOnMouseEntered(event -> card.getScene().setCursor(Cursor.HAND));
        card.setOnMouseExited(event -> card.getScene().setCursor(Cursor.DEFAULT));

        return card;
    }

    private HBox createHeader(Kullanici kullanici) {
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(20, 20, 10, 20));
        headerBox.getStyleClass().add("header-box");

        // --- Avatar ve İsim Kısmı (Aynı Kalıyor) ---
        String tamAd = kullanici.getAdSoyad();
        String initials = "M";
        if (tamAd != null && !tamAd.isEmpty()) {
            try {
                String[] parcalar = tamAd.split(" ");
                if (parcalar.length >= 2) {
                    initials = (parcalar[0].charAt(0) + "" + parcalar[parcalar.length - 1].charAt(0)).toUpperCase();
                } else {
                    initials = (tamAd.charAt(0) + "").toUpperCase();
                }
            } catch (Exception ignored) {
            }
        }
        StackPane avatar = createAvatar(initials);

        VBox greetingBox = new VBox(-3);
        Label welcomeLabel = new Label("Hoş geldin,");
        welcomeLabel.getStyleClass().add("header-greeting");
        Label nameLabel = new Label(tamAd);
        nameLabel.getStyleClass().add("header-username");
        greetingBox.getChildren().addAll(welcomeLabel, nameLabel);

        // Araya Boşluk Koyucu
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        SVGPath logoutIcon = new SVGPath();
        logoutIcon.setContent(
                "M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z");
        logoutIcon.setFill(javafx.scene.paint.Color.web("#eee"));
        logoutIcon.setScaleX(0.9);
        logoutIcon.setScaleY(0.9);

        
        HBox iconBox = new HBox(logoutIcon);
        iconBox.getStyleClass().add("logout-icon-container");
        iconBox.setPadding(new Insets(5, 0, 5, 10)); // Hizalama ayarı

       
        Button cikisBtn = new Button("Çıkış Yap");
        cikisBtn.getStyleClass().add("logout-button");

        // İkonu sağa koyma işlemi
        cikisBtn.setGraphic(iconBox);
        cikisBtn.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT); // İkon sağda
        cikisBtn.setGraphicTextGap(20); // Yazı ile ikon arası boşluk

        // Buton Aksiyonu
        cikisBtn.setOnAction(e -> {
            Query.girisYapanKullanici = null;
            navigator.showLoginScreen();
        });

        // Header'a ekle
        headerBox.getChildren().addAll(avatar, greetingBox, spacer, cikisBtn);
        return headerBox;
    }

    private StackPane createAvatar(String initials) {
        StackPane avatarPane = new StackPane();
        avatarPane.getStyleClass().add("avatar-circle");
        Text initialsText = new Text(initials);
        initialsText.getStyleClass().add("avatar-initials");
        avatarPane.getChildren().add(initialsText);
        return avatarPane;
    }

    private VBox createInfoCard(String title, String value, String subtitle) {
        VBox card = new VBox(5);
        card.getStyleClass().add("info-card-modern");
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinHeight(120);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title-modern");
        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("card-value-modern");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("card-subtitle-modern");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        card.getChildren().addAll(titleLabel, valueLabel, spacer, subtitleLabel);

        card.setOnMouseEntered(e -> card.getScene().setCursor(Cursor.HAND));
        card.setOnMouseExited(e -> card.getScene().setCursor(Cursor.DEFAULT));
        return card;
    }

    // --- GÜNCELLENDİ: 4 BUTONLU HIZLI İŞLEMLER ---
    private HBox createQuickActions() {
        // Boşluğu (spacing) 20'den 15'e düşürdük ki 4 buton sığsın
        HBox quickActionsBox = new HBox(15);
        quickActionsBox.setAlignment(Pos.CENTER);
        quickActionsBox.getStyleClass().add("quick-actions-box");

        VBox sendMoney = createActionButton("Para Gönder", UIConstants.SVG_ACTION_SEND);
        VBox payBill = createActionButton("Fatura Öde", UIConstants.SVG_ACTION_BILL);
        // İsimleri kısalttık ki kutuya sığsın
        VBox borsaBtn = createActionButton("Borsa", UIConstants.SVG_ACTION_STOCK);
        VBox dovizBtn = createActionButton("Döviz", UIConstants.SVG_EXCHANGE);

        // Tıklama Olayları
        sendMoney.setOnMouseClicked(e -> navigator.showTransferScreen());
        payBill.setOnMouseClicked(e -> navigator.showPaymentsScreen());
        borsaBtn.setOnMouseClicked(e -> navigator.showBistScreen());
        dovizBtn.setOnMouseClicked(e -> navigator.showCurrencyRatesScreen());

        // HBox içinde eşit alan kaplamaları için
        HBox.setHgrow(sendMoney, Priority.ALWAYS);
        HBox.setHgrow(payBill, Priority.ALWAYS);
        HBox.setHgrow(borsaBtn, Priority.ALWAYS);
        HBox.setHgrow(dovizBtn, Priority.ALWAYS);

        quickActionsBox.getChildren().addAll(sendMoney, payBill, borsaBtn, dovizBtn);
        return quickActionsBox;
    }

    private VBox createActionButton(String text, String svgData) {
        VBox actionButtonVBox = new VBox(8);
        actionButtonVBox.setAlignment(Pos.CENTER);
        actionButtonVBox.getStyleClass().add("action-button-vbox");
        actionButtonVBox.setCursor(Cursor.HAND);

        StackPane iconCircle = new StackPane();
        iconCircle.getStyleClass().add("action-button-circle");
        SVGPath icon = new SVGPath();
        icon.setContent(svgData);
        icon.getStyleClass().add("action-button-icon");
        iconCircle.getChildren().add(icon);

        Label label = new Label(text);
        label.getStyleClass().add("action-button-label");

        actionButtonVBox.getChildren().addAll(iconCircle, label);
        return actionButtonVBox;
    }

    private HBox createBottomNavBar() {
        HBox navBar = new HBox();
        navBar.getStyleClass().add("nav-bar-modern");

        Button anaEkranButton = createNavButton("Ana Ekran", UIConstants.SVG_HOME);
        Button transferButton = createNavButton("Transferler", UIConstants.SVG_TRANSFER);
        Button odemelerButton = createNavButton("Ödemeler", UIConstants.SVG_PAYMENTS);

        anaEkranButton.getStyleClass().add("selected");
        currentSelectedNavButton = anaEkranButton;

        anaEkranButton.setOnAction(e -> handleNavSelection(anaEkranButton));
        transferButton.setOnAction(e -> {
            handleNavSelection(transferButton);
            navigator.showTransferScreen();
        });
        odemelerButton.setOnAction(e -> {
            handleNavSelection(odemelerButton);
            navigator.showPaymentsScreen();
        });

        navBar.getChildren().addAll(anaEkranButton, transferButton, odemelerButton);
        return navBar;
    }

    private Button createNavButton(String text, String svgData) {
        SVGPath icon = new SVGPath();
        icon.setContent(svgData);
        icon.getStyleClass().add("nav-button-icon");
        Label label = new Label(text);
        label.getStyleClass().add("nav-button-label");

        VBox graphic = new VBox(4);
        graphic.getChildren().addAll(icon, label);
        graphic.setAlignment(Pos.CENTER);
        graphic.setMouseTransparent(true);

        Button button = new Button();
        button.setGraphic(graphic);
        button.getStyleClass().add("nav-button-modern");
        button.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(button, Priority.ALWAYS);
        return button;
    }

    private void handleNavSelection(Button selectedButton) {
        if (currentSelectedNavButton != null) {
            currentSelectedNavButton.getStyleClass().remove("selected");
        }
        selectedButton.getStyleClass().add("selected");
        currentSelectedNavButton = selectedButton;
    }
}