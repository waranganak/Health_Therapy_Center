package lk.ijse.therapy.dao.custom.impl;

import lk.ijse.therapy.dao.SuperDAOImpl;
import lk.ijse.therapy.dao.custom.TherapistDAO;
import lk.ijse.therapy.entity.Therapist;
import org.hibernate.Session;
import org.hibernate.query.NativeQuery;
import org.hibernate.query.Query;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TherapistDAOImpl extends SuperDAOImpl implements TherapistDAO {

    @Override
    public boolean save(Therapist therapist) {
        try {
            getSession().persist(therapist);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Therapist saving failed in therapistDAOImpl: " + e.getMessage());
        }
    }

    @Override
    public boolean update(Therapist therapist) throws SQLException, ClassNotFoundException {
        try {
            getSession().merge(therapist);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Therapist update failed: " + e.getMessage());
        }
    }

    @Override
    public List<Therapist> getAll() throws Exception {
        try {
            Query<Therapist> query = getSession().createQuery("from Therapist", Therapist.class);
            return query.list();
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean deleteByPk(String pk) {
        try {

            Therapist therapist = getSession().get(Therapist.class, pk);
            if (therapist == null) {
                throw new RuntimeException("Therapist not found");
            }
            getSession().remove(therapist);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    @Override
    public Optional<Therapist> findByPK(String pk) {
        Therapist therapist = null;
        try {
            String sql = "SELECT * FROM therapist WHERE doctorID = :id";
            NativeQuery<Therapist> query = getSession().createNativeQuery(sql, Therapist.class);
            query.setParameter("id", pk);

            therapist = query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Optional.ofNullable(therapist);
    }

    @Override
    public Optional<String> getLastPK() {
        try {
            String lastPk = getSession()
                    .createQuery("SELECT t.id FROM Therapist t ORDER BY t.id DESC", String.class)
                    .setMaxResults(1)
                    .uniqueResult();
            return Optional.ofNullable(lastPk);
        } catch (Exception e) {
            throw new RuntimeException("Therapist lastPK not found: " + e.getMessage());
        }
    }
}