module org.example.vintagerecords {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens org.example.vintagerecords to javafx.fxml;
    exports org.example.vintagerecords;

    opens org.example.vintagerecords.controller to javafx.fxml;
    exports org.example.vintagerecords.controller;
}