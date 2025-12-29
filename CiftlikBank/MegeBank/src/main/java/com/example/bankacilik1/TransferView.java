package com.example.bankacilik1;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

// TODO: olmayan ibana para transferi yapiyor
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TransferView {
    private ScreenNavigator navigator;

    public TransferView(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    public Pane getView() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.getStyleClass().add("ana-ekran-layout");

        mainLayout.setTop(createHeader());

        VBox formBox = new VBox(15); // Elemanlar arası boşluk
        formBox.setPadding(new Insets(30));
        formBox.setAlignment(Pos.TOP_CENTER);
        formBox.setMaxWidth(400); // Form çok yayılmasın

        // --- Kaynak Hesabı Seçimi ---
        Label sourceLabel = new Label("Ödeme Aracı Seçiniz:");
        sourceLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");

        ComboBox<String> sourceCombo = new ComboBox<>();
        sourceCombo.getItems().addAll("Vadesiz TL Hesabı", "Kredi Kartı");
        sourceCombo.setValue("Vadesiz TL Hesabı"); // Varsayılan
        sourceCombo.setMaxWidth(Double.MAX_VALUE);
        sourceCombo.setStyle("-fx-font-size: 14px; -fx-padding: 5;");

        // Bilgilendirme Metni (Dinamik değişecek)
        Label infoLabel = new Label();
        infoLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;");
        updateInfoLabel(infoLabel, false); // İlk açılış durumu

        // Seçim değişince bilgilendirmeyi güncelle
        sourceCombo.setOnAction(e -> {
            boolean isCreditCard = sourceCombo.getValue().equals("Kredi Kartı");
            updateInfoLabel(infoLabel, isCreditCard);
        });

        // --- Diğer Alanlar ---
        TextField ibanInput = new TextField();
        ibanInput.setPromptText("Alıcı IBAN (TR...)");
        ibanInput.getStyleClass().add("text-field");

        TextField amountInput = new TextField();
        amountInput.setPromptText("Tutar (TL)");
        amountInput.getStyleClass().add("text-field");

        TextField descriptionInput = new TextField();
        descriptionInput.setPromptText("Açıklama (Opsiyonel)");
        descriptionInput.getStyleClass().add("text-field");

        Button sendButton = new Button("GÖNDER");
        sendButton.setMaxWidth(Double.MAX_VALUE);
        sendButton.getStyleClass().add("login-button");

        Label resultLabel = new Label();
        resultLabel.setWrapText(true); // Uzun mesajları alt satıra al
        resultLabel.setStyle("-fx-font-weight: bold;");

        formBox.getChildren().addAll(
                sourceLabel, sourceCombo, infoLabel,
                ibanInput, amountInput, descriptionInput,
                sendButton, resultLabel
        );

        mainLayout.setCenter(formBox);

        // --- GÖNDER BUTONU AKSİYONU ---
        sendButton.setOnAction(e -> {
            String iban = ibanInput.getText().trim();
            String amountStr = amountInput.getText().trim();
            boolean isCreditCard = sourceCombo.getValue().equals("Kredi Kartı");

            if (iban.isEmpty() || amountStr.isEmpty()) {
                resultLabel.setText("Lütfen zorunlu alanları doldurun.");
                resultLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            try {
                double tutar = Double.parseDouble(amountStr);
                if (tutar <= 0) {
                    resultLabel.setText("Tutar 0'dan büyük olmalıdır.");
                    return;
                }

                // Kullanıcı Onayı (Alert)
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Transfer Onayı");
                confirm.setHeaderText("İşlem Özeti");
                confirm.setContentText(amountStr + " TL tutarındaki transferi onaylıyor musunuz?\n" +
                        (isCreditCard ? "(Kredi kartı işlem ücreti uygulanacaktır)" : ""));

                // Eğer kullanıcı OK derse işlemi yap
                confirm.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        Kullanici user = Query.girisYapanKullanici;
                        if (user != null) {
                            // Query metodunu çağır
                            String sonuc = Query.paraTransferi(user, iban, tutar, isCreditCard);

                            if (sonuc.startsWith("SUCCESS:")) {
                                // Başarılı
                                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                                successAlert.setTitle("İşlem Başarılı");
                                successAlert.setHeaderText(null);
                                successAlert.setContentText(sonuc.substring(8)); // "SUCCESS:" kısmını at
                                successAlert.showAndWait();
                                navigator.showDashboard();
                            } else {
                                // Hata (Yetersiz bakiye vb.)
                                resultLabel.setText(sonuc);
                                resultLabel.setStyle("-fx-text-fill: red;");
                            }
                        }
                    }
                });

            } catch (NumberFormatException ex) {
                resultLabel.setText("Geçersiz tutar girişi.");
                resultLabel.setStyle("-fx-text-fill: red;");
            }
        });

        return mainLayout;
    }

    // Bilgilendirme metnini saate ve seçime göre güncelleyen yardımcı metot
    private void updateInfoLabel(Label label, boolean isCreditCard) {
        if (isCreditCard) {
            label.setText("⚠️ Kredi kartı transferlerinde %2.5 komisyon + 15 TL işlem ücreti alınır.");
            label.setStyle("-fx-font-size: 11px; -fx-text-fill: #e67e22;"); // Turuncu uyarı
        } else {
            LocalTime now = LocalTime.now();
            boolean isMesai = now.isAfter(LocalTime.of(9, 0)) && now.isBefore(LocalTime.of(17, 0));
            if (isMesai) {
                label.setText("✅ Şu an mesai saatleri içindeyiz. Havale/EFT ücretsizdir.");
                label.setStyle("-fx-font-size: 11px; -fx-text-fill: #27ae60;"); // Yeşil
            } else {
                label.setText("info: Mesai dışı işlem (FAST). 3.50 TL işlem ücreti uygulanır.");
                label.setStyle("-fx-font-size: 11px; -fx-text-fill: #7f8c8d;"); // Gri
            }
        }
    }

    private HBox createHeader() {
        HBox headerBox = new HBox(5);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(20, 20, 10, 20));
        headerBox.getStyleClass().add("header-box");

        Button backButton = new Button("← Geri");
        backButton.getStyleClass().add("back-button");
        backButton.setCursor(Cursor.HAND);
        backButton.setOnAction(e -> navigator.showDashboard());

        Label title = new Label("Para Transferi");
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