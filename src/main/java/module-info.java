module com.iuc.manager {
    requires transitive javafx.graphics;
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.zaxxer.hikari;
    requires mysql.connector.j;
    requires org.xerial.sqlitejdbc;

    opens com.iuc.manager to javafx.fxml;
    opens com.iuc.manager.ui to javafx.fxml;
    opens com.iuc.manager.model to javafx.base, javafx.fxml;

    exports com.iuc.manager;
    exports com.iuc.manager.util;
    exports com.iuc.manager.ui;
}
