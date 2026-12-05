module org.example.vintagerecords {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.vintagerecords to javafx.fxml;
    exports org.example.vintagerecords;
}