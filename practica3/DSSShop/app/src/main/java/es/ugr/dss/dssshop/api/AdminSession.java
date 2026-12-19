package es.ugr.dss.dssshop.api;

/**
 * Sesión del administrador: guarda la cabecera Authorization ("Basic ...")
 * en memoria. Se borra al salir de la pantalla de gestión (logout).
 */
public class AdminSession {

    private static String authHeader;

    public static void login(String header) { authHeader = header; }
    public static void logout() { authHeader = null; }
    public static String getAuthHeader() { return authHeader; }
    public static boolean isLoggedIn() { return authHeader != null; }
}