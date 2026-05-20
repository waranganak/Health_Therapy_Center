package lk.ijse.therapy.bo.custom;



import lk.ijse.therapy.bo.SuperBO;
import lk.ijse.therapy.dto.PaymentDTO;

import java.util.List;

public interface PaymentBO extends SuperBO {
    List<PaymentDTO> getALL() throws Exception;
}
