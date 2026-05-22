package lk.ijse.therapy.bo.custom.impl;

import lk.ijse.therapy.config.FactoryConfiguration;
import lk.ijse.therapy.dao.DAOFactory;
import lk.ijse.therapy.dao.DAOType;
import lk.ijse.therapy.bo.custom.AppointmentBO;
import lk.ijse.therapy.dao.custom.*;
import lk.ijse.therapy.dto.*;
import lk.ijse.therapy.entity.*;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.*;

public class AppointmentBOImpl implements AppointmentBO {
    PatientDAO patientDAO = DAOFactory.getInstance().getDAO(DAOType.PATIENT);
    AppointmentDAO appointmentDAO = DAOFactory.getInstance().getDAO(DAOType.APPOINTMENTS);
    PaymentDAO paymentDAO = DAOFactory.getInstance().getDAO(DAOType.PAYMENT);
    TherapistDAO therapistDAO = DAOFactory.getInstance().getDAO(DAOType.THERAPIST);
    ProgramDetailsDAO programDetailsDAO = DAOFactory.getInstance().getDAO(DAOType.PROGRAM_DETAILS);
    QueryDAO queryDAO = DAOFactory.getInstance().getDAO(DAOType.QUERY);

    private Session getSession() {
        return FactoryConfiguration.getInstance().getSession();
    }

    @Override
    public boolean addAppointment(ProgramDetailsDTO programDetailsDTO, SessionDTO sessionDTO, PaymentDTO paymentDTO) {
        Transaction transaction = getSession().beginTransaction();
        try {
            Payment payment = new Payment();
            payment.setPaymentID(paymentDTO.getPaymentID());
            payment.setPatientName(paymentDTO.getPatientName());
            payment.setPaymentAmount(paymentDTO.getPaymentAmount());
            payment.setPaymentMethod(paymentDTO.getPaymentMethod());
            payment.setPaymentDate(paymentDTO.getPaymentDate());
            payment.setPaymentTime(paymentDTO.getPaymentTime());

            boolean isPaymentSaved = paymentDAO.save(payment);
            if (!isPaymentSaved) {
                transaction.rollback();
                return false;
            }

            Set<String> uniqueProgramIDs = new HashSet<>(programDetailsDTO.getProgramId());
            if (uniqueProgramIDs == null || uniqueProgramIDs.isEmpty()){
                transaction.rollback();
                return false;
            }

            List<TPrograms> validPrograms = new ArrayList<>();
            for (String pid : uniqueProgramIDs) {
                TPrograms tPrograms = getSession().get(TPrograms.class, pid);
                if (tPrograms == null) {
                    transaction.rollback();
                    throw new RuntimeException("Error: Program ID " + pid + " not found in database.");
                }
                validPrograms.add(tPrograms);
            }

            String patientID = programDetailsDTO.getPatientId();
            Patient patient = getSession().get(Patient.class, patientID);

            if (patient == null) {
                transaction.rollback();
                throw new RuntimeException("Error: Patient ID " + patientID + " not found in database.");
            }

            for (TPrograms selectedProgram : validPrograms) {
                ProgramDetails programDetails = new ProgramDetails();
                programDetails.setPatient(patient);
                programDetails.setTPrograms(selectedProgram);
                programDetails.setSessionID(sessionDTO.getSessionId());

                boolean isSaved = programDetailsDAO.save(programDetails);
                if (!isSaved) {
                    transaction.rollback();
                    return false;
                }
            }

            String tid = sessionDTO.getTherapist_ID();

            // 💡 මෙතන තිබ්බ getSession() පැරාමීටරය අයින් කළා!
            Optional<Therapist> optional = therapistDAO.findByPK(tid);

            Appointments appointments = new Appointments();
            appointments.setSessionId(sessionDTO.getSessionId());
            appointments.setTime(sessionDTO.getTime());
            appointments.setNotes(sessionDTO.getNotes());
            appointments.setDate(sessionDTO.getDate());
            appointments.setPatient(patient);
            appointments.setTherapist(optional.get());
            appointments.setPayment(payment);

            boolean isAppointmentSaved = appointmentDAO.save(appointments);
            if (!isAppointmentSaved) {
                transaction.rollback();
                return false;
            }

            transaction.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            if (transaction != null) transaction.rollback();
            return false;
        }
    }

    @Override
    public boolean updateAppointments(ProgramDetailsDTO programDetailsDTO, SessionDTO sessionDTO, PaymentDTO paymentDTO) {
        Transaction transaction = getSession().beginTransaction();
        try {
            Payment payment = getSession().get(Payment.class, paymentDTO.getPaymentID());
            if (payment == null) {
                transaction.rollback();
                throw new RuntimeException("Payment not found for ID: " + paymentDTO.getPaymentID());
            }
            payment.setPatientName(paymentDTO.getPatientName());
            payment.setPaymentAmount(paymentDTO.getPaymentAmount());
            payment.setPaymentMethod(paymentDTO.getPaymentMethod());

            // 💡 මෙතන තිබ්බ getSession() පැරාමීටරය අයින් කළා!
            boolean isPaymentSaved = paymentDAO.update(payment);
            if (!isPaymentSaved) {
                transaction.rollback();
                throw new RuntimeException("Error: Payment ID " + paymentDTO.getPaymentID() + " not found.");
            }

            String patientID = programDetailsDTO.getPatientId();
            Patient patient = getSession().get(Patient.class, patientID);
            if (patient == null) {
                transaction.rollback();
                throw new RuntimeException("Error: Patient ID " + patientID + " not found.");
            }

            String tid = sessionDTO.getTherapist_ID();

            // 💡 මෙතන තිබ්බ getSession() පැරාමීටරය අයින් කළා!
            Optional<Therapist> optional = therapistDAO.findByPK(tid);
            if (optional.isEmpty()) {
                transaction.rollback();
                throw new RuntimeException("Error: Therapist ID " + tid + " not found.");
            }

            Appointments appointments = getSession().get(Appointments.class, sessionDTO.getSessionId());
            if (appointments == null) {
                transaction.rollback();
                throw new RuntimeException("Appointments not found for ID: " + sessionDTO.getSessionId());
            }

            appointments.setTime(sessionDTO.getTime());
            appointments.setNotes(sessionDTO.getNotes());
            appointments.setDate(sessionDTO.getDate());
            appointments.setTherapist(optional.get());
            appointments.setPayment(payment);
            appointments.setPatient(patient);

            // 💡 මෙතන තිබ්බ getSession() පැරාමීටරය අයින් කළා!
            boolean isAppointmentSaved = appointmentDAO.update(appointments);
            if (!isAppointmentSaved) {
                transaction.rollback();
                throw new RuntimeException("Not saved apt");
            }

            transaction.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            if (transaction != null) transaction.rollback();
            return false;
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
            throw e;
        }
    }

    @Override
    public String getNextSessionID() {
        Transaction transaction = getSession().beginTransaction();
        try {
            Optional<String> lastPkOptional = appointmentDAO.getLastPK();
            transaction.commit();
            if (lastPkOptional.isPresent()) {
                String lastPk = lastPkOptional.get();
                int nextId = Integer.parseInt(lastPk.replace("APT", "")) + 1;
                return String.format("APT%03d", nextId);
            } else {
                return "APT001";
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    @Override
    public String getNextPaymentID() {
        Transaction transaction = getSession().beginTransaction();
        try {
            Optional<String> lastPkOptional = paymentDAO.getLastPK();
            transaction.commit();
            if (lastPkOptional.isPresent()) {
                String lastPk = lastPkOptional.get();
                int nextId = Integer.parseInt(lastPk.replace("PAY", "")) + 1;
                return String.format("PAY%03d", nextId);
            } else {
                return "PAY001";
            }
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    @Override
    public List<PatientDTO> searchPatientBYName(String searchBYName) {
        Transaction transaction = getSession().beginTransaction();
        try {
            List<Patient> patients = patientDAO.searchPatientName(searchBYName);
            List<PatientDTO> patientDTOList = new ArrayList<>();

            for (Patient patient : patients) {
                PatientDTO patientDTO = new PatientDTO(
                        patient.getPatientID(),
                        patient.getPatientName(),
                        patient.getPatientBirthDate(),
                        patient.getPatientNIC(),
                        patient.getPatientGender(),
                        patient.getPatientAddress(),
                        patient.getPatientPhone(),
                        patient.getPatientEmail()
                );
                patientDTOList.add(patientDTO);
            }
            transaction.commit();
            return patientDTOList;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    @Override
    public List<ViewSessionDTO> getAllAppointments() {
        Transaction transaction = getSession().beginTransaction();
        try {
            List<ViewSessionDTO> appointments = queryDAO.getAllAppointments();
            transaction.commit();
            return appointments;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    @Override
    public List<String> loadDoctorIds() throws Exception {
        Transaction transaction = getSession().beginTransaction();
        try {
            List<Therapist> therapists = therapistDAO.getAll();
            List<String> therapistIDS = new ArrayList<>();

            for (Therapist dto : therapists) {
                therapistIDS.add(dto.getDoctorID());
            }
            transaction.commit();
            return therapistIDS;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    @Override
    public String searchPatientID(String patientName) {
        Transaction transaction = getSession().beginTransaction();
        try {
            String result = patientDAO.search(patientName);
            transaction.commit();
            return result;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }

    @Override
    public boolean cancelAppointment(String id) {
        Transaction transaction = getSession().beginTransaction();
        try {
            Appointments appointment = getSession().get(Appointments.class, id);

            if (appointment == null) {
                transaction.rollback();
                System.out.println("Appointment not found for ID: " + id);
                return false;
            }
            appointment.setStatus("Appointment Cancelled");
            getSession().merge(appointment);
            transaction.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            if (transaction != null) transaction.rollback();
            return false;
        }
    }

    @Override
    public Optional<String> getLastAptID() {
        Transaction transaction = getSession().beginTransaction();
        try {
            Optional<String> lastPk = appointmentDAO.getLastPK();
            transaction.commit();
            return lastPk;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw e;
        }
    }
}