package com.barvip.service;

import net.sourceforge.barbecue.Barcode;
import net.sourceforge.barbecue.BarcodeException;
import net.sourceforge.barbecue.BarcodeFactory;
import net.sourceforge.barbecue.BarcodeImageHandler;
import net.sourceforge.barbecue.output.OutputException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

public class BarcodeService {
    private static final Logger logger = LoggerFactory.getLogger(BarcodeService.class);
    
    public byte[] generarCodigoBarras(String codigo) throws BarcodeException, OutputException, IOException {
        Barcode barcode = BarcodeFactory.createCode128(codigo);
        barcode.setBarHeight(50);
        barcode.setBarWidth(2);
        barcode.setFont(new Font("Arial", Font.PLAIN, 12));
        
        BufferedImage image = BarcodeImageHandler.getImage(barcode);
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        
        logger.info("CÃ³digo de barras generado: {}", codigo);
        return baos.toByteArray();
    }
    
    public void guardarCodigoBarras(String codigo, String rutaArchivo) 
            throws BarcodeException, OutputException, IOException {
        
        Barcode barcode = BarcodeFactory.createCode128(codigo);
        barcode.setBarHeight(50);
        barcode.setBarWidth(2);
        barcode.setFont(new Font("Arial", Font.PLAIN, 12));
        
        BufferedImage image = BarcodeImageHandler.getImage(barcode);
        ImageIO.write(image, "PNG", new File(rutaArchivo));
        
        logger.info("CÃ³digo de barras guardado en: {}", rutaArchivo);
    }
    
    public byte[] generarEtiquetaProducto(String codigoBarras, String nombreProducto, 
                                          String precio) throws BarcodeException, OutputException, IOException {
        
        Barcode barcode = BarcodeFactory.createCode128(codigoBarras);
        barcode.setBarHeight(40);
        barcode.setBarWidth(2);
        
        BufferedImage barcodeImage = BarcodeImageHandler.getImage(barcode);
        
        int width = Math.max(barcodeImage.getWidth(), 350);
        int height = barcodeImage.getHeight() + 100;
        
        BufferedImage etiqueta = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = etiqueta.createGraphics();
        
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        FontMetrics fm = g2d.getFontMetrics();
        
        String nombreCorto = nombreProducto.length() > 30 ? 
            nombreProducto.substring(0, 27) + "..." : nombreProducto;
        int nombreWidth = fm.stringWidth(nombreCorto);
        g2d.drawString(nombreCorto, (width - nombreWidth) / 2, 20);
        
        int barcodeX = (width - barcodeImage.getWidth()) / 2;
        g2d.drawImage(barcodeImage, barcodeX, 35, null);
        
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        fm = g2d.getFontMetrics();
        String precioTexto = "$" + precio;
        int precioWidth = fm.stringWidth(precioTexto);
        g2d.drawString(precioTexto, (width - precioWidth) / 2, height - 15);
        
        g2d.dispose();
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(etiqueta, "PNG", baos);
        
        logger.info("Etiqueta de producto generada: {}", nombreProducto);
        return baos.toByteArray();
    }
}