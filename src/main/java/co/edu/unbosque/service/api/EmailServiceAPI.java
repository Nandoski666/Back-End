package co.edu.unbosque.service.api;

import co.edu.unbosque.entity.Transaccion;

public interface EmailServiceAPI {
    void sendPurchaseConfirmation(Transaccion transaccion, String userEmail);
} 