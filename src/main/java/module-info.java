module hu.arcadefx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires de.jensd.fx.glyphs.fontawesome;
    requires de.jensd.fx.glyphs.commons;

    opens hu.arcadefx to javafx.fxml;
    opens hu.arcadefx.controllers to javafx.fxml;
    opens hu.arcadefx.controllers.user to javafx.fxml;
    opens hu.arcadefx.controllers.admin to javafx.fxml;

    exports hu.arcadefx;
    exports hu.arcadefx.views;
    exports hu.arcadefx.controllers;
    exports hu.arcadefx.models;
    exports hu.arcadefx.models.games;
    exports hu.arcadefx.controllers.user;
    exports hu.arcadefx.controllers.admin;
    exports hu.arcadefx.controllers.games;

    opens hu.arcadefx.controllers.games to javafx.fxml;
    opens hu.arcadefx.models to javafx.fxml;

    exports hu.arcadefx.controllers.games.flappybird;
    opens hu.arcadefx.controllers.games.flappybird to javafx.fxml;
    exports hu.arcadefx.models.games.flappybird;
    opens hu.arcadefx.models.games to javafx.fxml;
}
