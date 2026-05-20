module lk.ijse.gdse.ormcaursework.ormcaursework {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.hibernate.orm.core;
    requires jakarta.persistence;
    requires java.naming;
    requires spring.security.crypto;
    requires net.sf.jasperreports.core;
    requires java.sql;
    requires static lombok;
    requires java.mail;
    requires mysql.connector.j;
    requires spring.security.core;
    requires java.desktop;

    opens lk.ijse.therapy to javafx.fxml;
    exports lk.ijse.therapy;

    exports lk.ijse.therapy.controller to javafx.fxml;
    opens lk.ijse.therapy.controller to javafx.fxml;

    opens lk.ijse.therapy.config to jakarta.persistence;
    opens lk.ijse.therapy.entity to org.hibernate.orm.core;
    exports lk.ijse.therapy.entity;


    exports lk.ijse.therapy.dto to org.hibernate.orm.core;

    exports lk.ijse.therapy.controller.Util;
    opens lk.ijse.therapy.controller.Util to javafx.fxml;

    opens lk.ijse.therapy.dto.TM to javafx.base;
}