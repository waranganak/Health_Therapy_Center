package lk.ijse.therapy.dao.custom.impl;

import lk.ijse.therapy.dao.SuperDAOImpl;
import lk.ijse.therapy.dao.custom.AppointmentDAO;
import lk.ijse.therapy.entity.Appointments;
import org.hibernate.Session;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class AppointmentDAOImpl extends SuperDAOImpl implements AppointmentDAO {


    public boolean save(Appointments appointments) throws SQLException {
        try {
            getSession().persist(appointments);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("save failed in AppointmentDAOImpl: " + e.getMessage());
        }
    }




    @Override
    public boolean update(Appointments appointments) throws SQLException, ClassNotFoundException {
        try {
            getSession().merge(appointments);
            return true;
        } catch (Exception e) {
            throw new SQLException(e.getMessage());
        }
    }

    @Override
    public List<Appointments> getAll() throws Exception {
        return List.of();
    }

    @Override
    public boolean deleteByPk(String pk) throws SQLException, ClassNotFoundException {
        return false;
    }

    @Override
    public Optional<Appointments> findByPK(String pk) {
        Appointments appointments = getSession().get(Appointments.class, pk);
        return Optional.ofNullable(appointments);
    }

    @Override
    public Optional<String> getLastPK() {
        String lastPk = getSession()
                .createQuery("SELECT t.id FROM Appointments t ORDER BY t.id DESC", String.class)
                .setMaxResults(1)
                .uniqueResult();

        return Optional.ofNullable(lastPk);
    }
}