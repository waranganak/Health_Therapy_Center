package lk.ijse.therapy.bo.custom;



import lk.ijse.therapy.bo.SuperBO;
import lk.ijse.therapy.dto.MedicalHistoryDTO;
import lk.ijse.therapy.dto.PatientDTO;
import lk.ijse.therapy.dto.PatientsInEveryProgramDTO;

import java.sql.SQLException;
import java.util.List;

public interface PatientBO extends SuperBO {
    boolean updatePatient(PatientDTO patientDTO) throws SQLException, ClassNotFoundException;
    boolean savePatient(PatientDTO patientDTO) throws SQLException, ClassNotFoundException;
    List<PatientDTO> getALL() throws Exception;
    boolean deletePatient(String patientID) throws SQLException, ClassNotFoundException;
    String getNextPatientID();
    List<MedicalHistoryDTO> getPatientHistory() throws SQLException, ClassNotFoundException;
    List<PatientsInEveryProgramDTO> getPatientsInEveryProgram();
}
