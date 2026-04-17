module com.example.sinavsorulari {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;


    opens com.example.sinavsorulari to javafx.fxml;
    exports com.example.sinavsorulari;
}