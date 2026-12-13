module com.mycompany.jogo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires javafx.media;
    requires org.postgresql.jdbc;

    opens com.mycompany.jogo to javafx.fxml;
    opens com.mycompany.jogo.controller to javafx.fxml;
    opens com.mycompany.jogo.model to javafx.base, javafx.fxml;

    exports com.mycompany.jogo;
    exports com.mycompany.jogo.controller;
    exports com.mycompany.jogo.model;
    exports com.mycompany.jogo.util;
}