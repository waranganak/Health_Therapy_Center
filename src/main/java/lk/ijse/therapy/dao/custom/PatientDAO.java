package lk.ijse.therapy.dao.custom;



import lk.ijse.therapy.dao.CrudDAO;
import lk.ijse.therapy.entity.Patient;

import java.util.List;

public interface PatientDAO extends CrudDAO<Patient,String> {
    List<Patient> searchPatientName(String searchByName);
    String search(String patientName);

}
