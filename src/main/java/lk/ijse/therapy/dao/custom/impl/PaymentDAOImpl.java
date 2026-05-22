package lk.ijse.therapy.dao.custom.impl;

import lk.ijse.therapy.dao.SuperDAOImpl;
import lk.ijse.therapy.dao.custom.PaymentDAO;
import lk.ijse.therapy.entity.Payment;
import org.hibernate.HibernateException;
import org.hibernate.query.Query;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class PaymentDAOImpl extends SuperDAOImpl implements PaymentDAO {

    @Override
    public boolean save(Payment payment) throws SQLException {
        try {
            getSession().persist(payment);
            return true;
        } catch (Exception e) {
            throw new HibernateException("save failed in PaymentDAOImpl: " + e.getMessage());
        }
    }

    @Override
    public boolean update(Payment payment) throws SQLException, ClassNotFoundException {
        try {
            getSession().merge(payment);
            return true;
        } catch (Exception e) {
            throw new HibernateException("update failed in PaymentDAOImpl: " + e.getMessage());
        }
    }

    @Override
    public List<Payment> getAll() throws Exception {
        Query<Payment> query = getSession().createQuery("from Payment", Payment.class);
        return query.list();
    }

    @Override
    public boolean deleteByPk(String pk) throws SQLException, ClassNotFoundException {
        return false;
    }

    @Override
    public Optional<Payment> findByPK(String pk) {

        return Optional.empty();
    }

    @Override
    public Optional<String> getLastPK() {
        String lastPk = getSession()
                .createQuery("SELECT p.id FROM Payment p ORDER BY p.id DESC", String.class)
                .setMaxResults(1)
                .uniqueResult();

        return Optional.ofNullable(lastPk);
    }
}