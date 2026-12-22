module com.iwish {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;

    requires java.sql;
    requires org.apache.derby.server;
    
    requires com.google.gson;
  
    opens com.iwish to javafx.fxml;
    opens com.iwish.controllers to javafx.fxml;
    exports com.iwish;
}
