package lk.ijse.therapy.bo.custom.impl;

import lk.ijse.therapy.bo.custom.TherapistBO;
import lk.ijse.therapy.config.FactoryConfiguration;
import lk.ijse.therapy.dao.DAOFactory;
import lk.ijse.therapy.dao.DAOType;
import lk.ijse.therapy.dao.custom.TherapistDAO;
import lk.ijse.therapy.dto.DoctorDTO;
import lk.ijse.therapy.entity.Therapist;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TherapistBOImpl implements TherapistBO {

    TherapistDAO therapistDAO = DAOFactory.getInstance().getDAO(DAOType.THERAPIST);

    private Session getSession() {
        return FactoryConfiguration.getInstance().getSession();
    }

    @Override
    public List<DoctorDTO> getALLDoctors() throws Exception {
        Transaction transaction = getSession().beginTransaction();
        try {
            List<Therapist> therapists = therapistDAO.getAll();
            List<DoctorDTO> doctorDTOS = new ArrayList<>();

            for (Therapist therapist : therapists) {
                DoctorDTO dto = new DoctorDTO(
                        therapist.getDoctorID(),
                        therapist.getDoctorName(),
                        therapist.getDoctorQualifications(),
                        therapist.getDoctorAvailability(),
                        therapist.getDoctorPhone(),
                        therapist.getDoctorEmail()
                );
                doctorDTOS.add(dto);
            }
            transaction.commit();
            return doctorDTOS;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public boolean saveTherapist(DoctorDTO doctorDTO) {
        Transaction transaction = getSession().beginTransaction();
        try {
            Therapist therapist = new Therapist();
            therapist.setDoctorID(doctorDTO.getDoctorID());
            therapist.setDoctorName(doctorDTO.getDoctorName());
            therapist.setDoctorQualifications(doctorDTO.getDoctorQualifications());
            therapist.setDoctorAvailability(doctorDTO.getDoctorAvailability());
            therapist.setDoctorPhone(doctorDTO.getDoctorPhone());
            therapist.setDoctorEmail(doctorDTO.getDoctorEmail());

            boolean isSaved = therapistDAO.save(therapist);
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
            throw new RuntimeException("Error while saving therapist: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateTherapist(DoctorDTO doctorDTO) {
        Transaction transaction = getSession().beginTransaction();
        try {
            Therapist therapist = new Therapist();
            therapist.setDoctorID(doctorDTO.getDoctorID());
            therapist.setDoctorName(doctorDTO.getDoctorName());
            therapist.setDoctorQualifications(doctorDTO.getDoctorQualifications());
            therapist.setDoctorAvailability(doctorDTO.getDoctorAvailability());
            therapist.setDoctorPhone(doctorDTO.getDoctorPhone());
            therapist.setDoctorEmail(doctorDTO.getDoctorEmail());

            boolean isUpdated = therapistDAO.update(therapist);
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
            throw new RuntimeException("Error while updating therapist: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteTherapist(String DoctorID) {
        Transaction transaction = getSession().beginTransaction();
        try {
            boolean isDeleted = therapistDAO.deleteByPk(DoctorID);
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
            throw new RuntimeException("Error while deleting therapist: " + e.getMessage(), e);
        }
    }

    @Override
    public String getNextTherapyID() {
        Transaction transaction = getSession().beginTransaction();
        try {
            Optional<String> lastPkOptional = therapistDAO.getLastPK();
            transaction.commit();

            if (lastPkOptional.isPresent()) {
                String lastPk = lastPkOptional.get();
                int nextId = Integer.parseInt(lastPk.replace("T", "")) + 1;
                return String.format("T%03d", nextId);
            } else {
                return "T001";
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw new RuntimeException("Failed to generate next Therapist ID", e);
        }
    }

    @Override
    public List<DoctorDTO> getDocNames() throws Exception {
        Transaction transaction = getSession().beginTransaction();
        try {
            List<Therapist> therapists = therapistDAO.getAll();
            List<DoctorDTO> docNames = new ArrayList<>();
            for (Therapist therapist : therapists) {
                DoctorDTO doctorDTO = new DoctorDTO(
                        therapist.getDoctorID(),
                        therapist.getDoctorName(),
                        therapist.getDoctorQualifications(),
                        therapist.getDoctorAvailability(),
                        therapist.getDoctorPhone(),
                        therapist.getDoctorEmail()
                );
                docNames.add(doctorDTO);
            }
            transaction.commit();
            return docNames;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw e;
        }
    }
}