module org.example.quanlichitieu {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires static lombok;
    requires java.sql;
    requires java.desktop;
    requires mfx.core;

    exports org.example.quanlichitieu.session;
    opens org.example.quanlichitieu to javafx.fxml;
    opens org.example.quanlichitieu.model.entity to javafx.base, javafx.fxml;
    exports org.example.quanlichitieu;
    opens org.example.quanlichitieu.view to javafx.fxml;
}