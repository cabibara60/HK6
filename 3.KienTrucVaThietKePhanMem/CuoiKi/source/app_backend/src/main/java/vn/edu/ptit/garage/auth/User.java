package vn.edu.ptit.garage.auth;

import java.io.Serializable;

public record User(long id, String fullName, String email, String phone, String role, boolean active) implements Serializable {
    public boolean staff() { return role.equals("RECEPTIONIST") || role.equals("ADMIN"); }
}
