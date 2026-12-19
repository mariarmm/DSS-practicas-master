package es.ugr.dss.dssshop.model;

import java.util.List;

// Respuesta de GET /api/auth/me:
public class AuthInfo {
    private String username;
    private List<String> roles;

    public String getUsername() { return username; }
    public List<String> getRoles() { return roles; }

    // Comprueba si tiene el rol de admin
    public boolean isAdmin() {
        return roles != null && roles.contains("ROLE_ADMIN");
    }
}