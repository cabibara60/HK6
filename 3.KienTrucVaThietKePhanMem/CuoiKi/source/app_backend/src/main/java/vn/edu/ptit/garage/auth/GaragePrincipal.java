package vn.edu.ptit.garage.auth;

import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public record GaragePrincipal(User user, String password) implements UserDetails {
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return List.of(new SimpleGrantedAuthority("ROLE_"+user.role())); }
    @Override public String getUsername() { return user.email(); }
    @Override public String getPassword() { return password; }
    @Override public boolean isEnabled() { return user.active(); }
}
