package com.barvip.service.email;

import com.barvip.model.venta.Orden;
import com.barvip.model.venta.Pago;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Servicio de email SIMPLIFICADO - Solo para compilaciÃ³n
 */
public class EmailService {
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    
    public EmailService() {
        logger.info("EmailService inicializado (modo simulado)");
    }
    
    public void enviarRecibo(Orden orden, List<Pago> pagos) {
        logger.info("ðŸ“§ SIMULACIÃ“N: Enviando recibo a {}", 
            orden.getEmailCliente() != null ? orden.getEmailCliente() : "sin email");
        // ImplementaciÃ³n real requerirÃ­a configuraciÃ³n SMTP
    }
}