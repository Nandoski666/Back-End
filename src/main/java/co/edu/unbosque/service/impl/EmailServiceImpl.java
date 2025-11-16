package co.edu.unbosque.service.impl;

import co.edu.unbosque.entity.Transaccion;
import co.edu.unbosque.service.api.EmailServiceAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class EmailServiceImpl implements EmailServiceAPI {

    @Autowired
    private JavaMailSender mailSender;

    @Override
    public void sendPurchaseConfirmation(Transaccion transaccion, String userEmail) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(userEmail);
            helper.setSubject("Confirmación de Compra - SHOPYSHOP");

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            String formattedDate = dateFormat.format(transaccion.getFechaHora());

            String content = String.format("""
                <html>
                <body style='font-family: Arial, sans-serif;'>
                    <div style='max-width: 600px; margin: 0 auto; padding: 20px;'>
                        <h1 style='color: #2c3e50; text-align: center;'>¡Gracias por tu compra!</h1>
                        <div style='background-color: #f8f9fa; padding: 20px; border-radius: 5px;'>
                            <h2 style='color: #34495e;'>Detalles de la Transacción</h2>
                            <p><strong>Número de Transacción:</strong> %d</p>
                            <p><strong>Fecha:</strong> %s</p>
                            <p><strong>Valor Total:</strong> $%,d</p>
                            <p><strong>Estado:</strong> %s</p>
                            <p><strong>Método de Pago:</strong> %s</p>
                        </div>
                        <div style='text-align: center; margin-top: 20px;'>
                            <p style='color: #7f8c8d;'>Si tienes alguna pregunta, no dudes en contactarnos.</p>
                        </div>
                    </div>
                </body>
                </html>
                """,
                transaccion.getId(),
                formattedDate,
                transaccion.getValorTx(),
                getEstadoTransaccion(transaccion.getEstado()),
                getMetodoPago(transaccion.getIdMetodoPago())
            );

            helper.setText(content, true);
            mailSender.send(message);

        } catch (MessagingException e) {
            e.printStackTrace();
            // Log the error but don't throw it to avoid affecting the transaction
            System.err.println("Error sending confirmation email: " + e.getMessage());
        }
    }

    private String getEstadoTransaccion(byte estado) {
        return switch (estado) {
            case 1 -> "Aprobada";
            case 2 -> "Rechazada";
            case 3 -> "Pendiente";
            case 4 -> "Anulada";
            default -> "Desconocido";
        };
    }

    private String getMetodoPago(short idMetodoPago) {
        return switch (idMetodoPago) {
            case 1 -> "Tarjeta de Crédito";
            case 2 -> "Tarjeta Débito";
            case 3 -> "PSE";
            case 4 -> "Efectivo";
            default -> "Otro";
        };
    }
} 