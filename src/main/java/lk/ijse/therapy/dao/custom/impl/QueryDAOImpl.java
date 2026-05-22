package lk.ijse.therapy.dao.custom.impl;

import lk.ijse.therapy.dao.SuperDAOImpl;
import lk.ijse.therapy.dto.MedicalHistoryDTO;
import lk.ijse.therapy.dto.PatientsInEveryProgramDTO;
import lk.ijse.therapy.dto.ViewSessionDTO;
import lk.ijse.therapy.dao.custom.QueryDAO;
import org.hibernate.query.Query;

import java.util.*;

public class QueryDAOImpl extends SuperDAOImpl implements QueryDAO {

    @Override
    public List<ViewSessionDTO> getAllAppointments() {
        try {
            Query<Object[]> query = getSession().createNativeQuery("SELECT \n" +
                    "    s.sessionID,\n" +
                    "    s.date,\n" +
                    "    s.notes,\n" +
                    "    s.time,\n" +
                    "    s.doctor_id,\n" +
                    "    p.patientName,\n" +
                    "    py.paymentID,\n" +
                    "    py.paymentAmount,\n" +
                    "    py.paymentMethod,\n" +
                    "    s.status,\n" +
                    "    GROUP_CONCAT(pr.programID ORDER BY pr.programID) AS programIDs\n" +
                    "FROM appointments s\n" +
                    "JOIN patient p ON s.patient_Id = p.patientID\n" +
                    "LEFT JOIN payment py ON s.payment_ID = py.paymentID\n" +
                    "LEFT JOIN program_details pp ON pp.patientID = p.patientID AND pp.sessionId = s.sessionID\n" +
                    "LEFT JOIN therapy_programs pr ON pr.programID = pp.therapyProgramID\n" +
                    "GROUP BY s.sessionID\n" +
                    "ORDER BY s.sessionID;\n", Object[].class);

            List<Object[]> resultList = query.list();

            List<ViewSessionDTO> sessions = new ArrayList<>();
            Map<String, ViewSessionDTO> sessionMap = new HashMap<>();

            for (Object[] result : resultList) {
                String sessionID = (String) result[0];
                String sessionDate = (String) result[1];
                String sessionNotes = (String) result[2];
                String sessionTime = (String) result[3];
                String doctorID = (String) result[4];
                String patientName = (String) result[5];
                String paymentID = (String) result[6];
                Double paymentAmount = (Double) result[7];
                String paymentMethod = (String) result[8];
                String appointmentStatus = (String) result[9];
                String programID = (String) result[10];

                ViewSessionDTO sessionDTO = sessionMap.get(sessionID);
                if (sessionDTO == null) {
                    sessionDTO = new ViewSessionDTO(sessionID, sessionDate, sessionNotes, sessionTime, doctorID,
                            new ArrayList<>(), patientName, paymentID, paymentAmount,
                            paymentMethod, appointmentStatus);
                    sessionMap.put(sessionID, sessionDTO);
                }

                if (programID != null && !programID.isEmpty()) {
                    sessionDTO.getPrograms().add(programID);
                }
            }
            return new ArrayList<>(sessionMap.values());
        } catch (RuntimeException e) {
            throw new RuntimeException("Error in getAllAppointments: " + e.getMessage(), e);
        }
    }

    @Override
    public List<MedicalHistoryDTO> getALLMedicalHistory() {
        try {
            String sql = "SELECT DISTINCT \n" +
                    "    p.patientID,\n" +
                    "    p.patientName,\n" +
                    "    t.doctorName,\n" +
                    "    s.sessionId,\n" +
                    "    s.date,\n" +
                    "    s.time,\n" +
                    "    GROUP_CONCAT(DISTINCT tp.programName) AS programs\n" +
                    "FROM patient p\n" +
                    "JOIN appointments s ON p.patientID = s.patient_Id\n" +
                    "JOIN therapist t ON s.doctor_id = t.doctorID\n" +
                    "LEFT JOIN program_details pd ON pd.patientID = p.patientID AND pd.sessionID = s.sessionId\n" +
                    "LEFT JOIN therapy_programs tp ON tp.programID = pd.therapyProgramID\n" +
                    "GROUP BY s.sessionId\n" +
                    "ORDER BY s.sessionId;\n";

            Query<Object[]> query = getSession().createNativeQuery(sql);
            List<Object[]> resultList = query.list();

            Map<String, MedicalHistoryDTO> historyMap = new LinkedHashMap<>();

            for (Object[] result : resultList) {
                String patientId = (String) result[0];
                String patientName = (String) result[1];
                String doctorName = (String) result[2];
                String sessionId = (String) result[3];
                String sessionDate = (String) result[4];
                String sessionTime = (String) result[5];
                String programs = (String) result[6];

                MedicalHistoryDTO dto = historyMap.get(sessionId);
                if (dto == null) {
                    dto = new MedicalHistoryDTO(patientId, patientName, programs, doctorName, sessionId, sessionDate, sessionTime);
                    historyMap.put(sessionId, dto);
                }
            }

            return new ArrayList<>(historyMap.values());
        } catch (RuntimeException e) {
            throw new RuntimeException("Error in getALLMedicalHistory: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PatientsInEveryProgramDTO> getPatientsInEveryProgram() {
        try {
            String sql = "SELECT pd.patientID,\n" +
                    "       p.patientName,\n" +
                    "       p.patientPhone,\n" +
                    "       p.patientAddress\n" +
                    "FROM program_details pd\n" +
                    "     JOIN patient p ON p.patientID = pd.patientID\n" + // 💡 DB name එක hardcode කරපු එක අයින් කළා (mental_hospital.patient -> patient)
                    "GROUP BY pd.patientID, p.patientName, p.patientPhone, p.patientAddress\n" +
                    "HAVING COUNT(DISTINCT pd.therapyProgramID) = (\n" +
                    "    SELECT COUNT(tp.programID) FROM therapy_programs tp\n" +
                    ");";

            Query<Object[]> query = getSession().createNativeQuery(sql);
            List<Object[]> resultList = query.list();
            List<PatientsInEveryProgramDTO> patientsInEveryProgramDTOList = new ArrayList<>();
            for (Object[] result : resultList) {
                String patientId = (String) result[0];
                String patientName = (String) result[1];
                String contact = (String) result[2];
                String address = (String) result[3];
                PatientsInEveryProgramDTO dto = new PatientsInEveryProgramDTO(patientId, patientName, contact, address);
                patientsInEveryProgramDTOList.add(dto);
            }
            return patientsInEveryProgramDTOList;
        } catch (RuntimeException e) {
            throw new RuntimeException("Error in getPatientsInEveryProgram: " + e.getMessage(), e);
        }
    }
}