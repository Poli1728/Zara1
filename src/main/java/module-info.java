module org.zara.zara {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires jbcrypt;

    opens org.zara to javafx.fxml;
    opens org.zara.Controller to javafx.fxml;
    exports org.zara;
}