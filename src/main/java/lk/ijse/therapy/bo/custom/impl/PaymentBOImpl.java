package lk.ijse.therapy.bo.custom.impl;


import lk.ijse.therapy.dto.PaymentDTO;
import lk.ijse.therapy.entity.Payment;
import lk.ijse.therapy.bo.custom.PaymentBO;
import lk.ijse.therapy.dao.custom.PaymentDAO;
import lk.ijse.therapy.dao.DAOFactory;
import lk.ijse.therapy.dao.DAOType;

import java.util.ArrayList;
import java.util.List;

public class PaymentBOImpl implements PaymentBO {
    PaymentDAO paymentDAO = DAOFactory.getInstance().getDAO(DAOType.PAYMENT);
    @Override
    public List<PaymentDTO> getALL() throws Exception {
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
        return paymentDTOS;

    }
}
