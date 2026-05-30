module com.ejemplo.confin {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires kotlin.stdlib;
    requires java.net.http;
    requires org.json;
    requires com.github.librepdf.openpdf;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;

    opens com.ejemplo.confin to javafx.fxml;
    exports com.ejemplo.confin;
    exports com.ejemplo.confin.models;
}
