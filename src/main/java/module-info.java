module org.example.vintagerecords {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;


    opens org.example.vintagerecords to javafx.fxml;
    exports org.example.vintagerecords;
    opens org.example.vintagerecords.controller to javafx.fxml;
    exports org.example.vintagerecords.controller;
    opens org.example.vintagerecords.model to javafx.base;
    exports org.example.vintagerecords.model;
    exports org.example.vintagerecords.dao;
    exports org.example.vintagerecords.database;
    exports org.example.vintagerecords.repository;
}
