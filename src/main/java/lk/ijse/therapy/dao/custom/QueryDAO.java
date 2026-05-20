package lk.ijse.therapy.dao.custom;

import lk.ijse.therapy.dao.SuperDAO;
import lk.ijse.therapy.dto.MedicalHistoryDTO;
import lk.ijse.therapy.dto.PatientsInEveryProgramDTO;
import lk.ijse.therapy.dto.ViewSessionDTO;

import java.util.List;

public interface QueryDAO  extends SuperDAO {
    List<ViewSessionDTO>getAllAppointments();
    List<MedicalHistoryDTO> getALLMedicalHistory();
    List<PatientsInEveryProgramDTO> getPatientsInEveryProgram();
}
