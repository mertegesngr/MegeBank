module com.example.bankacilik1 {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;
    requires java.sql;
    requires YahooFinanceAPI;

    opens com.example.bankacilik1 to javafx.fxml;
    exports com.example.bankacilik1;
}