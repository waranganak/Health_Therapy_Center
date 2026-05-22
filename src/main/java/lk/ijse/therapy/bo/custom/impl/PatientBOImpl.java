package lk.ijse.therapy.bo.custom.impl;

import lk.ijse.therapy.bo.custom.PatientBO;
import lk.ijse.therapy.config.FactoryConfiguration;
import lk.ijse.therapy.dao.DAOFactory;
import lk.ijse.therapy.dao.DAOType;
import lk.ijse.therapy.dao.custom.PatientDAO;
import lk.ijse.therapy.dao.custom.QueryDAO;
import lk.ijse.therapy.dto.MedicalHistoryDTO;
import lk.ijse.therapy.dto.PatientDTO;
import lk.ijse.therapy.dto.PatientsInEveryProgramDTO;
import lk.ijse.therapy.entity.Patient;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PatientBOImpl implements PatientBO {

    PatientDAO patientDAO = DAOFactory.getInstance().getDAO(DAOType.PATIENT);
    QueryDAO queryDAO = DAOFactory.getInstance().getDAO(DAOType.QUERY);

    private Session getSession() {
        return FactoryConfiguration.getInstance().getSession();
    }

    @Override
    public boolean savePatient(PatientDTO patientDTO) throws SQLException, ClassNotFoundException {
        Transaction transaction = getSession().beginTransaction();
        try {
            Patient patient = new Patient();
            patient.setPatientID(patientDTO.getPatientID());
            patient.setPatientName(patientDTO.getPatientName());
            patient.setPatientBirthDate(patientDTO.getPatientBirthDate());
            patient.setPatientNIC(patientDTO.getPatientNIC());
            patient.setPatientGender(patientDTO.getPatientGender());
            patient.setPatientAddress(patientDTO.getPatientAddress());
            patient.setPatientPhone(patientDTO.getPatientPhone());
            patient.setPatientEmail(patientDTO.getPatientEmail());

            boolean isSaved = patientDAO.save(patient);
            if (isSaved) {
                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw new RuntimeException("Save failed: " + e.getMessage());
        }
    }

    @Override
    public boolean updatePatient(PatientDTO patientDTO) throws SQLException, ClassNotFoundException {
        Transaction transaction = getSession().beginTransaction();
        try {
            Patient patient = new Patient();
            patient.setPatientID(patientDTO.getPatientID());
            patient.setPatientName(patientDTO.getPatientName());
            patient.setPatientBirthDate(patientDTO.getPatientBirthDate());
            patient.setPatientNIC(patientDTO.getPatientNIC());
            patient.setPatientGender(patientDTO.getPatientGender());
            patient.setPatientAddress(patientDTO.getPatientAddress());
            patient.setPatientPhone(patientDTO.getPatientPhone());
            patient.setPatientEmail(patientDTO.getPatientEmail());

            boolean isUpdated = patientDAO.update(patient);
            if (isUpdated) {
                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw new RuntimeException("Update failed: " + e.getMessage());
        }
    }

    @Override
    public List<PatientDTO> getALL() throws Exception {
        // 💡 මෙන්න මෙතනට Transaction එකක් නැති වුණ එකයි වැරැද්ද! දැන් ඒක හැදුවා.
        Transaction transaction = getSession().beginTransaction();
        try {
            List<Patient> patients = patientDAO.getAll();
            List<PatientDTO> patientDTOS = new ArrayList<>();
            for (Patient patient : patients) {
                patientDTOS.add(new PatientDTO(
                        patient.getPatientID(),
                        patient.getPatientName(),
                        patient.getPatientBirthDate(),
                        patient.getPatientNIC(),
                        patient.getPatientGender(),
                        patient.getPatientAddress(),
                        patient.getPatientPhone(),
                        patient.getPatientEmail()
                ));
            }
            transaction.commit();
            return patientDTOS;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public boolean deletePatient(String patientID) throws SQLException, ClassNotFoundException {
        Transaction transaction = getSession().beginTransaction();
        try {
            boolean isDeleted = patientDAO.deleteByPk(patientID);
            if (isDeleted) {
                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw new SQLException("Delete failed: " + e.getMessage());
        }
    }

    @Override
    public String getNextPatientID() {
        Transaction transaction = getSession().beginTransaction();
        try {
            Optional<String> lastPkOptional = patientDAO.getLastPK();
            transaction.commit();

            if (lastPkOptional.isPresent()) {
                String lastPk = lastPkOptional.get();
                int nextId = Integer.parseInt(lastPk.replace("P", "")) + 1;
                return String.format("P%03d", nextId);
            } else {
                return "P001";
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw new RuntimeException("Failed to generate next ID");
        }
    }

    @Override
    public List<MedicalHistoryDTO> getPatientHistory() {
        Transaction transaction = getSession().beginTransaction();
        try {
            List<MedicalHistoryDTO> list = queryDAO.getALLMedicalHistory();
            transaction.commit();
            return list;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<PatientsInEveryProgramDTO> getPatientsInEveryProgram() {
        Transaction transaction = getSession().beginTransaction();
        try {
            List<PatientsInEveryProgramDTO> list = queryDAO.getPatientsInEveryProgram();
            transaction.commit();
            return list;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException(e);
        }
    }
}