module com.lefty {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.lefty to javafx.fxml;
    exports com.lefty;
}
