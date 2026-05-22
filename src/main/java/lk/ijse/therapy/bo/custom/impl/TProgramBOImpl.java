package lk.ijse.therapy.bo.custom.impl;

import lk.ijse.therapy.bo.custom.TProgramBO;
import lk.ijse.therapy.config.FactoryConfiguration;
import lk.ijse.therapy.dao.DAOFactory;
import lk.ijse.therapy.dao.DAOType;
import lk.ijse.therapy.dao.custom.TProgramDAO;
import lk.ijse.therapy.dto.ProgramDto;
import lk.ijse.therapy.dto.TherapyProgramDTO;
import lk.ijse.therapy.entity.TPrograms;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TProgramBOImpl implements TProgramBO {

    TProgramDAO tProgramDAO = DAOFactory.getInstance().getDAO(DAOType.THERAPY_PROGRAMS);

    private Session getSession() {
        return FactoryConfiguration.getInstance().getSession();
    }

    @Override
    public boolean saveTPrograms(TherapyProgramDTO therapyProgramDTO) {
        Transaction transaction = getSession().beginTransaction();
        try {
            TPrograms tPrograms = new TPrograms();
            tPrograms.setProgramID(therapyProgramDTO.getTherapyID());
            tPrograms.setProgramName(therapyProgramDTO.getTherapyName());
            tPrograms.setProgramDescription(therapyProgramDTO.getTherapyDescription());
            tPrograms.setProgramFee(therapyProgramDTO.getTherapyFee());

            boolean isSaved = tProgramDAO.save(tPrograms);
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
            throw new RuntimeException("Error saving therapy programs", e);
        }
    }

    @Override
    public boolean updateTPrograms(TherapyProgramDTO therapyProgramDTO) {
        Transaction transaction = getSession().beginTransaction();
        try {
            TPrograms tPrograms = new TPrograms();
            tPrograms.setProgramID(therapyProgramDTO.getTherapyID());
            tPrograms.setProgramName(therapyProgramDTO.getTherapyName());
            tPrograms.setProgramDescription(therapyProgramDTO.getTherapyDescription());
            tPrograms.setProgramFee(therapyProgramDTO.getTherapyFee());

            boolean isUpdated = tProgramDAO.update(tPrograms);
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
            throw new RuntimeException("Error updating therapy programs", e);
        }
    }

    @Override
    public boolean deleteTProgram(String therapyProgramID) {
        Transaction transaction = getSession().beginTransaction();
        try {
            boolean isDeleted = tProgramDAO.deleteByPk(therapyProgramID);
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
            throw new RuntimeException("Error deleting therapy program", e);
        }
    }

    @Override
    public List<ProgramDto> getALLTPrograms() throws Exception {
        Transaction transaction = getSession().beginTransaction();
        try {
            List<TPrograms> programList = tProgramDAO.getAll();
            List<ProgramDto> programDtos = new ArrayList<>();
            for (TPrograms tPrograms : programList) {
                programDtos.add(new ProgramDto(
                        tPrograms.getProgramID(),
                        tPrograms.getProgramName(),
                        tPrograms.getProgramDescription(),
                        tPrograms.getProgramFee()
                ));
            }
            transaction.commit();
            return programDtos;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public String getNextProgramID() {
        Transaction transaction = getSession().beginTransaction();
        try {
            Optional<String> lastPkOptional = tProgramDAO.getLastPK();
            transaction.commit();

            if (lastPkOptional.isPresent()) {
                String lastPk = lastPkOptional.get();
                int nextId = Integer.parseInt(lastPk.replace("PR", "")) + 1;
                return String.format("PR%03d", nextId);
            } else {
                return "PR001";
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw new RuntimeException("Failed to generate next Program ID", e);
        }
    }

    @Override
    public List<ProgramDto> getALL() throws Exception {
        Transaction transaction = getSession().beginTransaction();
        try {
            List<TPrograms> tPrograms = tProgramDAO.getAll();
            List<ProgramDto> dtos = new ArrayList<>();

            for (TPrograms programs : tPrograms) {
                ProgramDto dto = new ProgramDto(
                        programs.getProgramID(),
                        programs.getProgramName(),
                        programs.getProgramDescription(),
                        programs.getProgramFee()
                );
                dtos.add(dto);
            }
            transaction.commit();
            return dtos;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw e;
        }
    }
}