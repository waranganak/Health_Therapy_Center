package lk.ijse.therapy.bo.custom.impl;

import lk.ijse.therapy.bo.custom.PaymentBO;
import lk.ijse.therapy.config.FactoryConfiguration;
import lk.ijse.therapy.dao.DAOFactory;
import lk.ijse.therapy.dao.DAOType;
import lk.ijse.therapy.dao.custom.PaymentDAO;
import lk.ijse.therapy.dto.PaymentDTO;
import lk.ijse.therapy.entity.Payment;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

public class PaymentBOImpl implements PaymentBO {

    PaymentDAO paymentDAO = DAOFactory.getInstance().getDAO(DAOType.PAYMENT);

    private Session getSession() {
        return FactoryConfiguration.getInstance().getSession();
    }

    @Override
    public List<PaymentDTO> getALL() throws Exception {
        Transaction transaction = getSession().beginTransaction();
        try {
            List<Payment> payments = paymentDAO.getAll();
            List<PaymentDTO> paymentDTOS = new ArrayList<>();
            for (Payment payment : payments) {
                paymentDTOS.add(new PaymentDTO(
                        payment.getPaymentID(),
                        payment.getPatientName(),
                        payment.getPaymentAmount(),
                        payment.getPaymentMethod(),
                        payment.getPaymentDate(),
                        payment.getPaymentTime()
                ));
            }
            transaction.commit();
            return paymentDTOS;
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw e;
        }
    }
}