package lk.ijse.therapy.dao.custom.impl;

import lk.ijse.therapy.dao.SuperDAOImpl;
import lk.ijse.therapy.dao.custom.PatientDAO;
import lk.ijse.therapy.entity.Patient;
import org.hibernate.query.Query;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class PatientDAOImpl extends SuperDAOImpl implements PatientDAO {

    @Override
    public boolean save(Patient patient) throws SQLException {
        try {
            getSession().persist(patient);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("save failed in PatientDAOImpl: " + e.getMessage());
        }
    }

    @Override
    public boolean update(Patient patient) throws SQLException, ClassNotFoundException {
        try {
            getSession().merge(patient);
            return true;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<Patient> getAll() throws Exception {
        Query<Patient> query = getSession().createQuery("from Patient", Patient.class);
        return query.list();
    }

    @Override
    public boolean deleteByPk(String pk) throws SQLException, ClassNotFoundException {
        try {
            Patient patient = getSession().get(Patient.class, pk);
            if (patient == null) {
                return false;
            }
            getSession().remove(patient);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Delete failed in DAO: " + e.getMessage());
        }
    }
    @Override
    public Optional<Patient> findByPK(String pk) {
        Patient patient = getSession().get(Patient.class, pk);
        return Optional.ofNullable(patient);
    }

    @Override
    public Optional<String> getLastPK() {
        String lastPk = getSession()
                .createQuery("SELECT t.id FROM Patient t ORDER BY t.id DESC", String.class)
                .setMaxResults(1)
                .uniqueResult();

        return Optional.ofNullable(lastPk);
    }

    @Override
    public List<Patient> searchPatientName(String searchByName) {
        Query<Patient> query = getSession().createQuery("from Patient p where p.patientName like :name", Patient.class);
        query.setParameter("name", "%" + searchByName + "%");
        return query.list();
    }

    @Override
    public String search(String patientName) {

        Query<String> query = getSession().createQuery(
                "SELECT p.patientID FROM Patient p WHERE p.patientName = :name", String.class);
        query.setParameter("name", patientName);

        return query.uniqueResult();
    }
}