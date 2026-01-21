package com.barvip.util;
/**
 * Gestor de sesion de usuario - PRODUCCION
 */
public class SessionManager {
    public static class Usuario {
        private Long id;
        private String nombre;
        private String username;
        private String rol;
        public Usuario(Long id, String nombre, String username, String rol) {
            this.id = id;
            this.nombre = nombre;
            this.username = username;
            this.rol = rol;
        }
        public Long getId() { return id; }
        public String getNombre() { return nombre; }
        public String getUsername() { return username; }
        public String getRol() { return rol; }
        @Override
        public String toString() {
            return "UsuarioSesion{id=" + id + ", nombre='" + nombre + "', username='" + username + "', rol='" + rol + "'}";
        }
    }
    private static Usuario usuarioActual = null;
    public static void iniciarSesion(Long id, String nombre, String username, String rol) {
        usuarioActual = new Usuario(id, nombre, username, rol);
    }
    public static void setUsuarioActual(Usuario usuario) {
        usuarioActual = usuario;
    }
    public static Usuario getUsuarioActual() {
        return usuarioActual;
    }
    public static void cerrarSesion() {
        usuarioActual = null;
    }
    public static boolean tienePermiso(String permiso) {
        if (usuarioActual == null) return false;
        // Logica de permisos para produccion
        switch (usuarioActual.getRol()) {
            case "ADMIN":
                return true;
            case "GERENTE":
                return permiso.equals("VENTAS") || permiso.equals("INVENTARIO") ||
                       permiso.equals("REPORTES") || permiso.equals("USUARIOS") ||
                       permiso.equals("PAGOS") || permiso.equals("MESAS") ||
                       permiso.equals("PRODUCTOS") || permiso.equals("MEMBRESIAS");
            case "CAJERO":
                return permiso.equals("VENTAS") || permiso.equals("PAGOS");
            case "MESERO":
                return permiso.equals("VENTAS") || permiso.equals("MESAS");
            case "COCINERO":
                return permiso.equals("COCINA");
            case "BARTENDER":
                return permiso.equals("BAR");
            default:
                return false;
        }
    }
    public static boolean haySesionActiva() {
        return usuarioActual != null;
    }
    public static boolean tieneRol(String rol) {
        return usuarioActual != null && usuarioActual.getRol().equals(rol);
    }
    public static Long getUsuarioId() {
        return usuarioActual != null ? usuarioActual.getId() : null;
    }
    public static String getUsuarioNombre() {
        return usuarioActual != null ? usuarioActual.getNombre() : "Invitado";
    }
    public static String getUsuarioRol() {
        return usuarioActual != null ? usuarioActual.getRol() : "INVITADO";
    }
    public static boolean esAdministrador() {
        return tieneRol("ADMIN");
    }
}