package lk.ijse.therapy.bo.custom;



import lk.ijse.therapy.bo.SuperBO;
import lk.ijse.therapy.dto.ProgramDto;
import lk.ijse.therapy.dto.TherapyProgramDTO;

import java.util.List;

public interface TProgramBO extends SuperBO {
    boolean saveTPrograms(TherapyProgramDTO therapyProgramDTO);
    boolean updateTPrograms(TherapyProgramDTO therapyProgramDTO);
    boolean deleteTProgram(String therapyProgramID);
    List<ProgramDto> getALLTPrograms() throws Exception;
    String getNextProgramID();
    List<ProgramDto> getALL () throws Exception;
}
