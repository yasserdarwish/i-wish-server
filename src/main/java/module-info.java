module com.iwish {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.iwish to javafx.fxml;
    opens com.iwish.controllers to javafx.fxml;
    exports com.iwish;
}
