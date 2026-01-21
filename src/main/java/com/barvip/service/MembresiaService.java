package com.barvip.service;

import com.barvip.dao.ConfiguracionDAO;
import com.barvip.dao.MembresiaDAO;
import com.barvip.model.Membresia;
import com.barvip.model.Membresia.TipoMembresia;
import com.barvip.model.Membresia.EstadoMembresia;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

public class MembresiaService {
    private static final Logger logger = LoggerFactory.getLogger(MembresiaService.class);
    private final MembresiaDAO membresiaDAO;
    private final ConfiguracionDAO configuracionDAO;
    private final QRCodeService qrCodeService;
    
    private static final Pattern TELEFONO_PATTERN = Pattern.compile("^[267]\\d{3}-?\\d{4}$");
    private static final Pattern DUI_PATTERN = Pattern.compile("^\\d{8}-?\\d$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    
    public MembresiaService() {
        this.membresiaDAO = new MembresiaDAO();
        this.configuracionDAO = new ConfiguracionDAO();
        this.qrCodeService = new QRCodeService();
    }
    
    public Membresia crearMembresia(String nombreCompleto, LocalDate fechaNacimiento, 
                                   String direccion, String telefono, String duiPasaporte,
                                   String email, TipoMembresia tipo) throws SQLException {
        
        validarDatos(nombreCompleto, fechaNacimiento, telefono, duiPasaporte, email, null);
        
        String numeroMembresia = generarNumeroMembresia();
        String codigoQR = generarCodigoQR();
        
        int diasDuracion = configuracionDAO.obtenerEntero("membresia.dias_duracion", 90);
        
        Membresia membresia = new Membresia();
        membresia.setNumeroMembresia(numeroMembresia);
        membresia.setCodigoQR(codigoQR);
        membresia.setNombreCompleto(nombreCompleto);
        membresia.setFechaNacimiento(fechaNacimiento);
        membresia.setDireccion(direccion);
        membresia.setTelefono(limpiarTelefono(telefono));
        membresia.setDuiPasaporte(limpiarDUI(duiPasaporte));
        membresia.setEmail(email);
        membresia.setTipoMembresia(tipo);
        membresia.setEstado(EstadoMembresia.ACTIVA);
        membresia.setFechaInicio(LocalDate.now());
        membresia.setFechaVencimiento(LocalDate.now().plusDays(diasDuracion));
        
        membresia = membresiaDAO.crear(membresia);
        logger.info("MembresÃ­a creada: {} - {}", numeroMembresia, nombreCompleto);
        
        return membresia;
    }
    
    public Membresia actualizarMembresia(Membresia membresia) throws SQLException {
        validarDatos(membresia.getNombreCompleto(), membresia.getFechaNacimiento(), 
                    membresia.getTelefono(), membresia.getDuiPasaporte(), 
                    membresia.getEmail(), membresia.getId());
        
        return membresiaDAO.actualizar(membresia);
    }
    
    private void validarDatos(String nombreCompleto, LocalDate fechaNacimiento, 
                             String telefono, String duiPasaporte, String email, 
                             Integer excluirId) throws SQLException {
        
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio");
        }
        
        if (fechaNacimiento == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria");
        }
        
        int edad = LocalDate.now().getYear() - fechaNacimiento.getYear();
        if (edad < 18) {
            throw new IllegalArgumentException("El miembro debe ser mayor de 18 aÃ±os");
        }
        
        if (telefono == null || !validarTelefono(telefono)) {
            throw new IllegalArgumentException("NÃºmero de telÃ©fono invÃ¡lido. Formato: 7XXX-XXXX o 2XXX-XXXX");
        }
        
        if (duiPasaporte == null || !validarDUI(duiPasaporte)) {
            throw new IllegalArgumentException("DUI invÃ¡lido. Formato: XXXXXXXX-X");
        }
        
        if (email != null && !email.trim().isEmpty() && !validarEmail(email)) {
            throw new IllegalArgumentException("Email invÃ¡lido");
        }
        
        if (membresiaDAO.existeDUI(limpiarDUI(duiPasaporte), excluirId)) {
            throw new IllegalArgumentException("Ya existe una membresÃ­a con este DUI/Pasaporte");
        }
        
        if (membresiaDAO.existeTelefono(limpiarTelefono(telefono), excluirId)) {
            throw new IllegalArgumentException("Ya existe una membresÃ­a con este nÃºmero de telÃ©fono");
        }
    }
    
    public boolean validarTelefono(String telefono) {
        if (telefono == null) return false;
        String limpio = telefono.replaceAll("[^0-9]", "");
        return limpio.length() == 8 && (limpio.startsWith("2") || limpio.startsWith("6") || limpio.startsWith("7"));
    }
    
    public boolean validarDUI(String dui) {
        if (dui == null) return false;
        String limpio = dui.replaceAll("[^0-9]", "");
        return limpio.length() == 9;
    }
    
    public boolean validarEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }
    
    private String limpiarTelefono(String telefono) {
        String limpio = telefono.replaceAll("[^0-9]", "");
        if (limpio.length() == 8) {
            return limpio.substring(0, 4) + "-" + limpio.substring(4);
        }
        return telefono;
    }
    
    private String limpiarDUI(String dui) {
        String limpio = dui.replaceAll("[^0-9]", "");
        if (limpio.length() == 9) {
            return limpio.substring(0, 8) + "-" + limpio.substring(8);
        }
        return dui;
    }
    
    private String generarNumeroMembresia() throws SQLException {
        String ultimo = membresiaDAO.obtenerUltimoNumeroMembresia();
        int numero = Integer.parseInt(ultimo) + 1;
        return String.format("%03d", numero);
    }
    
    private String generarCodigoQR() {
        return "VIP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    public Optional<Membresia> buscarPorId(Integer id) throws SQLException {
        return membresiaDAO.buscarPorId(id);
    }
    
    public Optional<Membresia> buscarPorNumero(String numeroMembresia) throws SQLException {
        return membresiaDAO.buscarPorNumero(numeroMembresia);
    }
    
    public Optional<Membresia> buscarPorQR(String codigoQR) throws SQLException {
        return membresiaDAO.buscarPorQR(codigoQR);
    }
    
    public List<Membresia> listarTodas() throws SQLException {
        return membresiaDAO.listarTodas();
    }
    
    public List<Membresia> listarActivas() throws SQLException {
        return membresiaDAO.listarActivas();
    }
    
    public List<Membresia> buscar(String criterio) throws SQLException {
        return membresiaDAO.buscar(criterio);
    }
    
    public void renovarMembresia(Integer membresiaId, int diasAdicionales) throws SQLException {
        Optional<Membresia> membresiaOpt = membresiaDAO.buscarPorId(membresiaId);
        
        if (membresiaOpt.isEmpty()) {
            throw new SQLException("MembresÃ­a no encontrada");
        }
        
        Membresia membresia = membresiaOpt.get();
        LocalDate nuevaFecha = membresia.getFechaVencimiento().plusDays(diasAdicionales);
        membresia.setFechaVencimiento(nuevaFecha);
        membresia.setEstado(EstadoMembresia.ACTIVA);
        
        membresiaDAO.actualizar(membresia);
        logger.info("MembresÃ­a renovada: {} hasta {}", membresiaId, nuevaFecha);
    }
    
    public void suspenderMembresia(Integer membresiaId) throws SQLException {
        Optional<Membresia> membresiaOpt = membresiaDAO.buscarPorId(membresiaId);
        
        if (membresiaOpt.isEmpty()) {
            throw new SQLException("MembresÃ­a no encontrada");
        }
        
        Membresia membresia = membresiaOpt.get();
        membresia.setEstado(EstadoMembresia.SUSPENDIDA);
        membresiaDAO.actualizar(membresia);
        logger.info("MembresÃ­a suspendida: {}", membresiaId);
    }
    
    public void registrarConsumo(Integer membresiaId, BigDecimal monto) throws SQLException {
        Optional<Membresia> membresiaOpt = membresiaDAO.buscarPorId(membresiaId);
        
        if (membresiaOpt.isEmpty()) {
            throw new SQLException("MembresÃ­a no encontrada");
        }
        
        Membresia membresia = membresiaOpt.get();
        membresia.actualizarGasto(monto);
        verificarUpgrade(membresia);
        membresiaDAO.actualizar(membresia);
        
        logger.info("Consumo registrado para membresÃ­a: {} - Monto: {}", membresiaId, monto);
    }
    
    private void verificarUpgrade(Membresia membresia) {
        BigDecimal gastoTotal = membresia.getGastoTotal();
        TipoMembresia tipoActual = membresia.getTipoMembresia();
        
        if (tipoActual == TipoMembresia.SILVER && 
            gastoTotal.compareTo(new BigDecimal(TipoMembresia.GOLD.getGastoMinimo())) >= 0) {
            membresia.setTipoMembresia(TipoMembresia.GOLD);
            logger.info("MembresÃ­a {} upgradeada a GOLD", membresia.getNumeroMembresia());
        } else if (tipoActual == TipoMembresia.GOLD && 
                   gastoTotal.compareTo(new BigDecimal(TipoMembresia.PLATINUM.getGastoMinimo())) >= 0) {
            membresia.setTipoMembresia(TipoMembresia.PLATINUM);
            logger.info("MembresÃ­a {} upgradeada a PLATINUM", membresia.getNumeroMembresia());
        } else if (tipoActual == TipoMembresia.PLATINUM && 
                   gastoTotal.compareTo(new BigDecimal(TipoMembresia.BLACK.getGastoMinimo())) >= 0) {
            membresia.setTipoMembresia(TipoMembresia.BLACK);
            logger.info("MembresÃ­a {} upgradeada a BLACK", membresia.getNumeroMembresia());
        }
    }
    
    public byte[] generarTarjetaQR(Integer membresiaId) throws Exception {
        Optional<Membresia> membresiaOpt = membresiaDAO.buscarPorId(membresiaId);
        
        if (membresiaOpt.isEmpty()) {
            throw new Exception("MembresÃ­a no encontrada");
        }
        
        Membresia membresia = membresiaOpt.get();
        return qrCodeService.generarQRCode(membresia.getCodigoQR(), 300, 300);
    }
    
    public void actualizarEstadosVencidos() throws SQLException {
        membresiaDAO.actualizarEstadosVencidos();
    }
/**
     * Busca una membresÃ­a por cÃ³digo QR
     */
    public Optional<Membresia> buscarPorCodigoQR(String codigoQR) throws SQLException {
        return membresiaDAO.buscarPorCodigoQR(codigoQR);
    }
}