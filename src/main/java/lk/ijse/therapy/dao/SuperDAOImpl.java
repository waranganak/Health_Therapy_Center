package lk.ijse.therapy.dao;

import lk.ijse.therapy.config.FactoryConfiguration;
import org.hibernate.Session;

public abstract class SuperDAOImpl {

    protected Session getSession(){
        return FactoryConfiguration.getInstance().getSession();
    }

}