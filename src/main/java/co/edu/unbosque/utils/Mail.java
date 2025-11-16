package co.edu.unbosque.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;

import co.edu.unbosque.entity.Transaccion;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;


public class Mail {

    // ✅ Método para enviar una contraseña temporal
    public void enviarContrasenaTemporal(String destinatario, String nombreUsuario, String contrasenaTemporal) {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(
                    "panaderiasophy@gmail.com",
                    "gyhvndmwuihhqedn"
                );
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress("panaderiasophy@gmail.com"));
            message.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(destinatario)
            );
            message.setSubject("Contraseña Temporal de Acceso");

            String contenido = String.format(
                "Hola %s,%n%n" +
                "Hemos generado una contraseña temporal para tu acceso al sistema.%n%n" +
                "Tu contraseña temporal es: %s%n%n" +
                "Por favor, ingresa al sistema utilizando esta contraseña y cámbiala lo antes posible por motivos de seguridad.%n%n" +
                "Gracias por confiar en nosotros.%n%n" +
                "Atentamente,%n" +
                "Panadería Sophy",
                nombreUsuario, contrasenaTemporal
            );

            message.setText(contenido);
            Transport.send(message);
            System.out.println("Correo con contraseña temporal enviado exitosamente");

        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    // ✅ Nuevo método para recuperación de contraseña
    public void enviarCorreoRecuperacion(String destinatario, String nombreUsuario, String nuevaContrasena) {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(
                    "panaderiasophy@gmail.com",
                    "gyhvndmwuihhqedn"
                );
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress("panaderiasophy@gmail.com"));
            message.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(destinatario)
            );
            message.setSubject("Recuperación de Contraseña - Panadería Sophy");

            String contenido = String.format(
                "Hola %s,%n%n" +
                "Has solicitado recuperar tu contraseña.%n%n" +
                "Tu nueva contraseña temporal es: %s%n%n" +
                "Te recomendamos cambiarla lo antes posible desde tu perfil por motivos de seguridad.%n%n" +
                "Si no solicitaste este cambio, ignora este mensaje.%n%n" +
                "Gracias,%n" +
                "Panadería Sophy",
                nombreUsuario, nuevaContrasena
            );

            message.setText(contenido);
            Transport.send(message);
            System.out.println("Correo de recuperación enviado correctamente.");

        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    // ✅ Nuevo método para enviar verificación de compra
    public void enviarVerificacionCompra(
            String destinatario,
            String nombreUsuario,
            Long idTransaccion,
            Date fechaHora,
            Double valorTx,
            String idBanco,
            Byte idMetodoPago
    ) {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(
                    "panaderiasophy@gmail.com",
                    "gyhvndmwuihhqedn"
                );
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress("panaderiasophy@gmail.com"));
            message.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(destinatario)
            );
            message.setSubject("Verificación de Compra - Panadería Sophy");

            // Formatear la fecha en un formato legible
            SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String fechaFormateada = formato.format(fechaHora);

            String contenido = String.format(
                "Hola %s,%n%n" +
                "¡Gracias por tu compra en Panadería Sophy!%n%n" +
                "Aquí tienes los detalles de tu transacción:%n" +
                "  • ID de Transacción: %d%n" +
                "  • Fecha y Hora: %s%n" +
                "  • Monto Total: %.2f%n" +
                "  • Banco: %s%n" +
                "  • Método de Pago (ID): %d%n%n" +
                "Si tienes alguna duda o necesitas soporte, responde a este correo.%n%n" +
                "Saludos,%n" +
                "El equipo de Panadería Sophy",
                nombreUsuario,
                idTransaccion,
                fechaFormateada,
                valorTx,
                idBanco,
                idMetodoPago
            );

            message.setText(contenido);
            Transport.send(message);
            System.out.println("Correo de verificación de compra enviado exitosamente.");

        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
    public void sendPurchaseConfirmation(Transaccion transaccion, String userEmail) {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(
                    "panaderiasophy@gmail.com",
                    "gyhvndmwuihhqedn"
                );
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress("panaderiasophy@gmail.com"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(userEmail));
            message.setSubject("Confirmación de Compra - Panadería Sophy");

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
                            <p><strong>Valor Total:</strong> $%d</p>

                        </div>
                        <div style='text-align: center; margin-top: 20px;'>
                            <p style='color: #7f8c8d;'>Si tienes alguna pregunta, no dudes en contactarnos.</p>
                        </div>
                    </div>
                </body>
                </html>
                """,
                transaccion.getId(),
                formattedDate.toString(),
                transaccion.getValorTx()
              //  getEstadoTransaccion(transaccion.getEstado()),
               // getMetodoPago(transaccion.getIdMetodoPago())
            );

            // Configurar el mensaje como HTML
            message.setContent(content, "text/html; charset=UTF-8");

            Transport.send(message);
            System.out.println("Correo de confirmación de compra enviado correctamente.");

        } catch (MessagingException e) {
            e.printStackTrace();
            System.err.println("Error al enviar correo de confirmación: " + e.getMessage());
        }
    }

}
