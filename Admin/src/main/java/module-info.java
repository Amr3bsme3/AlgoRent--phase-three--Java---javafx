module com.example.javafxproj {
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

    // Added dependencies
    requires java.sql;
    requires com.microsoft.sqlserver.jdbc;
    requires java.desktop;

    // Note: Some dependencies like JFreeChart, PDFBox, iText, and FontAwesomeFX
    // might not be properly modularized yet, so we're not including their
    // module declarations here. They will be accessible via classpath.

    opens com.example.javafxproj to javafx.fxml;
    exports com.example.javafxproj;
    
    // Open subpackages for JavaFX
    opens com.example.javafxproj.controller to javafx.fxml;
    opens com.example.javafxproj.model to javafx.fxml;
    
    // Export subpackages
    exports com.example.javafxproj.controller;
    exports com.example.javafxproj.model;
}