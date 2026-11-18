package vn.edu.ptit.garage.auth;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AuthRepository {
    private final JdbcTemplate jdbc;
    public AuthRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    public static User map(ResultSet rs, int row) throws SQLException {
        return new User(rs.getLong("id"),rs.getString("full_name"),rs.getString("email"),rs.getString("phone"),rs.getString("role"),rs.getBoolean("active"));
    }
    public Optional<GaragePrincipal> credential(String email) {
        return jdbc.query("SELECT * FROM app_user WHERE email=?",(rs,n)->new GaragePrincipal(map(rs,n),rs.getString("password_hash")),email.trim().toLowerCase(Locale.ROOT)).stream().findFirst();
    }
    public Optional<User> find(long id) { return jdbc.query("SELECT * FROM app_user WHERE id=?",AuthRepository::map,id).stream().findFirst(); }
    public User create(String name,String email,String phone,String passwordHash,String role) {
        String normalized=email.trim().toLowerCase(Locale.ROOT);
        jdbc.update("INSERT INTO app_user(full_name,email,phone,password_hash,role) VALUES (?,?,?,?,?)",name.trim(),normalized,phone,passwordHash,role);
        return credential(normalized).orElseThrow().user();
    }
    public List<User> byRole(String role) { return jdbc.query("SELECT * FROM app_user WHERE role=? AND active=TRUE ORDER BY full_name LIMIT 100",AuthRepository::map,role); }
    public List<User> all() { return jdbc.query("SELECT * FROM app_user ORDER BY id DESC LIMIT 200",AuthRepository::map); }
    public void update(long id,String role,boolean active) { jdbc.update("UPDATE app_user SET role=?,active=? WHERE id=?",role,active,id); }
}
