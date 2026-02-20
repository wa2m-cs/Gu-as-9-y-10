module sv.arrupe.arrupestore {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;


    opens sv.arrupe.arrupestore to javafx.fxml;
    exports sv.arrupe.arrupestore;
}