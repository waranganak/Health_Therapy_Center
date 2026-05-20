package lk.ijse.therapy.dao.custom;


import lk.ijse.therapy.dao.CrudDAO;
import lk.ijse.therapy.entity.ProgramDetails;
import org.hibernate.Session;

import java.util.List;

public interface ProgramDetailsDAO extends CrudDAO<ProgramDetails,String> {
    List<ProgramDetails> getByPatientAndSession(String patientID, String id , Session session);
}
