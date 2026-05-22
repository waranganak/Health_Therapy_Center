package lk.ijse.therapy.dao.custom.impl;

import lk.ijse.therapy.dao.SuperDAOImpl;
import lk.ijse.therapy.dao.custom.TProgramDAO;
import lk.ijse.therapy.entity.TPrograms;
import org.hibernate.query.Query;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TProgramDAOImpl extends SuperDAOImpl implements TProgramDAO {

    @Override
    public boolean save(TPrograms tPrograms) throws SQLException {
        try {
            getSession().persist(tPrograms);
            return true;
        } catch (org.hibernate.exception.ConstraintViolationException e) {
            throw new SQLException("Therapy already exists in therapistDAOImpl: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new SQLException("Therapy save failed in programDAOImpl: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(TPrograms tPrograms) {
        try {
            getSession().merge(tPrograms);
            return true;
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<TPrograms> getAll() throws Exception {
        try {
            Query<TPrograms> query = getSession().createQuery("from TPrograms", TPrograms.class);
            return query.list();
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean deleteByPk(String pk) throws SQLException {
        try {

            TPrograms tPrograms = getSession().get(TPrograms.class, pk);

            if (tPrograms == null) {
                return false;
            }

            getSession().remove(tPrograms);
            return true;
        } catch (Exception e) {
            throw new SQLException("Delete failed in TProgramDAOImpl: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<TPrograms> findByPK(String pk) {
        TPrograms tPrograms = getSession().get(TPrograms.class, pk);
        return Optional.ofNullable(tPrograms);
    }

    @Override
    public Optional<String> getLastPK() {
        try {
            String lastPk = getSession()
                    .createQuery("SELECT t.id FROM TPrograms t ORDER BY t.id DESC", String.class)
                    .setMaxResults(1)
                    .uniqueResult();
            return Optional.ofNullable(lastPk);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}