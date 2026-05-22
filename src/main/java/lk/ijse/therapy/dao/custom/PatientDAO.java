package lk.ijse.therapy.dao.custom;
import lk.ijse.therapy.dao.CrudDAO;
import lk.ijse.therapy.entity.Patient;

import java.sql.SQLException;
import java.util.List;

public interface PatientDAO extends CrudDAO<Patient,String> {
    boolean save(Patient patient) throws SQLException;

    List<Patient> searchPatientName(String searchByName);
    String search(String patientName);

}
