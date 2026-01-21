package com.barvip.service.impresion;

import com.barvip.model.venta.Orden;
import com.barvip.model.venta.OrdenDetalle;
import com.barvip.model.venta.Pago;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.print.*;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Copies;
import javax.print.attribute.standard.MediaSizeName;
import javax.print.attribute.standard.OrientationRequested;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Servicio REAL de impresiÃ³n de tickets fÃ­sicos
 * Compatible con impresoras tÃ©rmicas EPSON, STAR, etc.
 */
public class TicketService {
    private static final Logger logger = LoggerFactory.getLogger(TicketService.class);
    
    private PrintService impresoraCaja;
    private PrintService impresoraCocina;
    private PrintService impresoraBar;
    private PrintService impresoraCafeteria;
    
    // ConfiguraciÃ³n
    private static final String NOMBRE_IMPRESORA_CAJA = "CAJA_Termica";
    private static final int ANCHO_TICKET = 48;
    
    public TicketService() {
        inicializarImpresoras();
    }
    
    /**
     * Inicializar impresoras REALES
     */
    private void inicializarImpresoras() {
        PrintService[] servicios = PrintServiceLookup.lookupPrintServices(null, null);
        
        for (PrintService servicio : servicios) {
            String nombre = servicio.getName();
            
            if (nombre.contains("CAJA") || nombre.contains("Caja")) {
                impresoraCaja = servicio;
                logger.info("âœ… Impresora CAJA encontrada: {}", nombre);
            }
            if (nombre.contains("COCINA") || nombre.contains("Cocina")) {
                impresoraCocina = servicio;
                logger.info("âœ… Impresora COCINA encontrada: {}", nombre);
            }
            if (nombre.contains("BAR")) {
                impresoraBar = servicio;
                logger.info("âœ… Impresora BAR encontrada: {}", nombre);
            }
            if (nombre.contains("CAFETERIA") || nombre.contains("Cafeteria")) {
                impresoraCafeteria = servicio;
                logger.info("âœ… Impresora CAFETERIA encontrada: {}", nombre);
            }
        }
        
        if (impresoraCaja == null && servicios.length > 0) {
            impresoraCaja = servicios[0];
            logger.warn("Usando impresora por defecto para CAJA: {}", impresoraCaja.getName());
        }
    }
    
    /**
     * Imprimir ticket de CAJA (comprobante para cliente)
     */
    public boolean imprimirTicketCaja(Orden orden, List<OrdenDetalle> detalles) {
        if (impresoraCaja == null) {
            logger.error("âŒ No hay impresora de CAJA configurada");
            return false;
        }
        
        try {
            String contenido = generarTicketCaja(orden, detalles);
            return imprimir(impresoraCaja, contenido, "CAJA");
            
        } catch (Exception e) {
            logger.error("âŒ Error al imprimir ticket de caja", e);
            return false;
        }
    }
    
    /**
     * Generar contenido del ticket de CAJA
     */
    private String generarTicketCaja(Orden orden, List<OrdenDetalle> detalles) {
        StringBuilder ticket = new StringBuilder();
        
        // Comandos ESC/POS para impresoras tÃ©rmicas
        ticket.append((char) 27).append("@"); // Inicializar
        ticket.append((char) 27).append("a").append((char) 1); // Centrar
        
        // CABECERA
        ticket.append(centrarTexto("BAR VIP EL SALVADOR", ANCHO_TICKET)).append("\n");
        ticket.append(centrarTexto("RESTAURANT & LOUNGE", ANCHO_TICKET)).append("\n");
        ticket.append(centrarTexto("NIT: 0614-281286-101-5", ANCHO_TICKET)).append("\n");
        ticket.append(centrarTexto("TEL: 2273-4500", ANCHO_TICKET)).append("\n");
        ticket.append(centrarTexto("================================", ANCHO_TICKET)).append("\n");
        
        ticket.append((char) 27).append("a").append((char) 0); // Alinear izquierda
        
        // INFORMACIÃ“N DE ORDEN
        ticket.append("ORDEN: ").append(orden.getNumeroOrden()).append("\n");
        ticket.append("FECHA: ").append(LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n");
        
        if (orden.getMesaId() != null) {
            ticket.append("MESA: ").append(orden.getMesaId()).append("\n");
        }
        
        if (orden.getNombreCliente() != null) {
            ticket.append("CLIENTE: ").append(truncar(orden.getNombreCliente(), 30)).append("\n");
        }
        
        ticket.append("ATENDIDO POR: ").append("MESERO").append("\n");
        ticket.append("--------------------------------").append("\n");
        
        // DETALLES DE PRODUCTOS
        ticket.append((char) 27).append("E").append((char) 1); // Negrita
        ticket.append("PRODUCTOS\n");
        ticket.append((char) 27).append("E").append((char) 0);
        ticket.append("--------------------------------\n");
        
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrdenDetalle detalle : detalles) {
            String nombre = truncar(detalle.getNombreProducto(), 24);
            ticket.append(String.format("%-24s %2d\n", nombre, detalle.getCantidad().intValue()));
            ticket.append(String.format("%27s $%6.2f\n", "", 
                detalle.getPrecioUnitario()));
            
            if (detalle.getNotas() != null && !detalle.getNotas().trim().isEmpty()) {
                ticket.append("  Nota: ").append(truncar(detalle.getNotas(), 30)).append("\n");
            }
            
            subtotal = subtotal.add(detalle.getSubtotal());
        }
        
        ticket.append("--------------------------------\n");
        
        // TOTALES
        ticket.append(String.format("%-20s $%8.2f\n", "SUBTOTAL:", subtotal));
        
        BigDecimal iva = subtotal.multiply(new BigDecimal("0.13"));
        ticket.append(String.format("%-20s $%8.2f\n", "IVA 13%:", iva));
        
        if (orden.getDescuentoMembresia() != null && 
            orden.getDescuentoMembresia().compareTo(BigDecimal.ZERO) > 0) {
            ticket.append(String.format("%-20s -$%7.2f\n", "DESCUENTO:", 
                orden.getDescuentoMembresia()));
        }
        
        ticket.append((char) 27).append("E").append((char) 1); // Negrita
        ticket.append(String.format("%-20s $%8.2f\n", "TOTAL:", orden.getTotal()));
        ticket.append((char) 27).append("E").append((char) 0);
        
        ticket.append("--------------------------------\n");
        
        // INFORMACIÃ“N ADICIONAL
        ticket.append("ESTADO: ").append(orden.getEstado()).append("\n");
        ticket.append("FORMA DE PAGO: PENDIENTE\n");
        ticket.append("\n");
        
        // PIE DE PÃGINA
        ticket.append((char) 27).append("a").append((char) 1); // Centrar
        ticket.append("Â¡GRACIAS POR SU VISITA!\n");
        ticket.append("Conserve este ticket\n");
        ticket.append("================================");
        
        // CORTE DE PAPEL (para impresoras tÃ©rmicas)
        ticket.append("\n\n\n");
        ticket.append((char) 29).append((char) 86).append((char) 66).append((char) 0);
        
        return ticket.toString();
    }
    
    /**
     * Imprimir comprobante de PAGO
     */
    public boolean imprimirComprobantePago(Orden orden, List<Pago> pagos) {
        if (impresoraCaja == null) return false;
        
        try {
            String contenido = generarComprobantePago(orden, pagos);
            return imprimir(impresoraCaja, contenido, "COMPROBANTE PAGO");
            
        } catch (Exception e) {
            logger.error("Error al imprimir comprobante", e);
            return false;
        }
    }
    
    /**
     * Generar comprobante de pago
     */
    private String generarComprobantePago(Orden orden, List<Pago> pagos) {
        StringBuilder comprobante = new StringBuilder();
        
        comprobante.append((char) 27).append("@");
        comprobante.append((char) 27).append("a").append((char) 1);
        
        comprobante.append(centrarTexto("COMPROBANTE DE PAGO", ANCHO_TICKET)).append("\n");
        comprobante.append(centrarTexto("BAR VIP EL SALVADOR", ANCHO_TICKET)).append("\n");
        comprobante.append("================================").append("\n");
        
        comprobante.append((char) 27).append("a").append((char) 0);
        
        comprobante.append("ORDEN: ").append(orden.getNumeroOrden()).append("\n");
        comprobante.append("FECHA PAGO: ").append(LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n");
        comprobante.append("CLIENTE: ").append(
            orden.getNombreCliente() != null ? orden.getNombreCliente() : "CONSUMIDOR FINAL").append("\n");
        
        if (orden.getDuiCliente() != null) {
            comprobante.append("DUI: ").append(orden.getDuiCliente()).append("\n");
        }
        
        comprobante.append("--------------------------------\n");
        
        // DETALLE DE PAGOS
        comprobante.append((char) 27).append("E").append((char) 1);
        comprobante.append("DETALLE DE PAGOS\n");
        comprobante.append((char) 27).append("E").append((char) 0);
        comprobante.append("--------------------------------\n");
        
        BigDecimal totalPagado = BigDecimal.ZERO;
        for (Pago pago : pagos) {
            comprobante.append(String.format("%-15s $%8.2f\n", 
                pago.getMetodoPago(), pago.getMonto()));
            
            if (pago.getReferencia() != null) {
                comprobante.append("  Ref: ").append(pago.getReferencia()).append("\n");
            }
            
            totalPagado = totalPagado.add(pago.getMonto());
        }
        
        comprobante.append("--------------------------------\n");
        comprobante.append(String.format("%-15s $%8.2f\n", "TOTAL ORDEN:", orden.getTotal()));
        comprobante.append(String.format("%-15s $%8.2f\n", "TOTAL PAGADO:", totalPagado));
        
        BigDecimal saldo = orden.getTotal().subtract(totalPagado);
        if (saldo.compareTo(BigDecimal.ZERO) > 0) {
            comprobante.append(String.format("%-15s $%8.2f\n", "SALDO PENDIENTE:", saldo));
        } else {
            comprobante.append((char) 27).append("E").append((char) 1);
            comprobante.append("âœ… PAGO COMPLETO\n");
            comprobante.append((char) 27).append("E").append((char) 0);
        }
        
        comprobante.append("--------------------------------\n");
        comprobante.append("FIRMA DEL CLIENTE:\n");
        comprobante.append("\n\n_________________________\n");
        
        comprobante.append("\n\n\n");
        comprobante.append((char) 29).append((char) 86).append((char) 66).append((char) 0);
        
        return comprobante.toString();
    }
    
    /**
     * Imprimir FACTURA (para contribuyentes)
     */
    public boolean imprimirFactura(Orden orden) {
        if (impresoraCaja == null) return false;
        
        try {
            String contenido = generarFactura(orden);
            return imprimir(impresoraCaja, contenido, "FACTURA");
            
        } catch (Exception e) {
            logger.error("Error al imprimir factura", e);
            return false;
        }
    }
    
    /**
     * Generar factura formato MH
     */
    private String generarFactura(Orden orden) {
        StringBuilder factura = new StringBuilder();
        
        factura.append((char) 27).append("@");
        factura.append((char) 27).append("a").append((char) 1);
        
        factura.append(centrarTexto("FACTURA ELECTRÃ“NICA", ANCHO_TICKET)).append("\n");
        factura.append(centrarTexto("BAR VIP EL SALVADOR, S.A. DE C.V.", ANCHO_TICKET)).append("\n");
        factura.append(centrarTexto("NIT: 0614-281286-101-5", ANCHO_TICKET)).append("\n");
        factura.append(centrarTexto("DGI: 123-456-789", ANCHO_TICKET)).append("\n");
        factura.append("================================").append("\n");
        
        factura.append((char) 27).append("a").append((char) 0);
        
        factura.append("No. CONTROL: ").append(orden.getCodigoFacturaMH() != null ? 
            orden.getCodigoFacturaMH() : "PENDIENTE").append("\n");
        factura.append("FECHA EMISIÃ“N: ").append(LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n");
        factura.append("RESOLUCIÃ“N: 123456789012345\n");
        factura.append("CAI: 1234-5678-9012-3456-7890\n");
        factura.append("--------------------------------\n");
        
        // DATOS DEL CLIENTE
        factura.append((char) 27).append("E").append((char) 1);
        factura.append("DATOS DEL CLIENTE\n");
        factura.append((char) 27).append("E").append((char) 0);
        
        factura.append("NOMBRE: ").append(orden.getNombreCliente()).append("\n");
        factura.append("NIT/DUI: ").append(
            orden.getNitCliente() != null ? orden.getNitCliente() : 
            orden.getDuiCliente() != null ? orden.getDuiCliente() : "CF").append("\n");
        
        if (orden.getDireccionCliente() != null) {
            factura.append("DIRECCIÃ“N: ").append(truncar(orden.getDireccionCliente(), 35)).append("\n");
        }
        
        factura.append("--------------------------------\n");
        
        // DETALLE (similar al ticket pero con formato factura)
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrdenDetalle detalle : orden.getDetalles()) {
            String nombre = truncar(detalle.getNombreProducto(), 20);
            BigDecimal precio = detalle.getPrecioUnitario();
            int cantidad = detalle.getCantidad().intValue();
            BigDecimal totalLinea = precio.multiply(detalle.getCantidad());
            
            factura.append(String.format("%-20s %2d $%6.2f $%7.2f\n", 
                nombre, cantidad, precio, totalLinea));
            
            subtotal = subtotal.add(totalLinea);
        }
        
        factura.append("--------------------------------\n");
        
        // TOTALES FACTURA
        BigDecimal iva = subtotal.multiply(new BigDecimal("0.13"));
        BigDecimal total = subtotal.add(iva);
        
        factura.append(String.format("%-25s $%9.2f\n", "SUBTOTAL GRAVADO:", subtotal));
        factura.append(String.format("%-25s $%9.2f\n", "IVA (13%):", iva));
        factura.append((char) 27).append("E").append((char) 1);
        factura.append(String.format("%-25s $%9.2f\n", "TOTAL A PAGAR:", total));
        factura.append((char) 27).append("E").append((char) 0);
        
        factura.append("--------------------------------\n");
        factura.append("ORIGINAL: CLIENTE\n");
        factura.append("COPIA: ESTABLECIMIENTO\n");
        factura.append("--------------------------------\n");
        
        factura.append((char) 27).append("a").append((char) 1);
        factura.append("Â¡GRACIAS POR SU COMPRA!\n");
        factura.append("Conserve esta factura\n");
        factura.append("================================");
        
        factura.append("\n\n\n");
        factura.append((char) 29).append((char) 86).append((char) 66).append((char) 0);
        
        return factura.toString();
    }
    
    /**
     * Imprimir en impresora REAL
     */
    private boolean imprimir(PrintService impresora, String contenido, String tipo) {
        try {
            PrintRequestAttributeSet attributos = new HashPrintRequestAttributeSet();
            attributos.add(new Copies(1));
            attributos.add(MediaSizeName.ISO_A4);
            attributos.add(OrientationRequested.PORTRAIT);
            
            DocPrintJob trabajo = impresora.createPrintJob();
            Doc doc = new SimpleDoc(
                new ByteArrayInputStream(contenido.getBytes(StandardCharsets.UTF_8)),
                DocFlavor.INPUT_STREAM.AUTOSENSE,
                null
            );
            
            trabajo.print(doc, attributos);
            
            logger.info("âœ… {} impreso en: {}", tipo, impresora.getName());
            return true;
            
        } catch (PrintException e) {
            logger.error("âŒ Error de impresiÃ³n en {}: {}", impresora.getName(), e.getMessage());
            return false;
        }
    }
    
    /**
     * Utilitarios
     */
    private String centrarTexto(String texto, int ancho) {
        if (texto.length() >= ancho) return texto.substring(0, ancho);
        int espacios = (ancho - texto.length()) / 2;
        return " ".repeat(espacios) + texto;
    }
    
    private String truncar(String texto, int max) {
        if (texto == null) return "";
        if (texto.length() <= max) return texto;
        return texto.substring(0, max - 3) + "...";
    }
    
    /**
     * Test de impresiÃ³n
     */
    public boolean testImpresion() {
        if (impresoraCaja == null) return false;
        
        try {
            String test = (char) 27 + "@" +
                (char) 27 + "a" + (char) 1 +
                "TEST DE IMPRESIÃ“N\n" +
                "BAR VIP SYSTEM\n" +
                "Fecha: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) + "\n" +
                "âœ… CONEXIÃ“N EXITOSA\n\n\n" +
                (char) 29 + (char) 86 + (char) 66 + (char) 0;
            
            return imprimir(impresoraCaja, test, "TEST");
            
        } catch (Exception e) {
            return false;
        }
    }
}