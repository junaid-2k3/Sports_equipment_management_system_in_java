module com.sems {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.sems.model to javafx.base;
    opens com.sems.controller to javafx.fxml;

    exports com.sems;
    exports com.sems.model;
    exports com.sems.controller;
    exports com.sems.dao;
    exports com.sems.util;
}
