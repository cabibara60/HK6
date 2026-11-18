package vn.edu.ptit.garage.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.edu.ptit.garage.auth.AuthRepository;
import vn.edu.ptit.garage.auth.GaragePrincipal;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean UserDetailsService userDetailsService(AuthRepository users) {
        return email -> users.credential(email).orElseThrow(()->new UsernameNotFoundException("Invalid credentials"));
    }
    @Bean AuthenticationManager authenticationManager(UserDetailsService users,PasswordEncoder encoder) {
        var provider=new DaoAuthenticationProvider(users); provider.setPasswordEncoder(encoder); return new ProviderManager(provider);
    }
    @Bean HttpSessionSecurityContextRepository contextRepository() {
        var repository=new HttpSessionSecurityContextRepository(); repository.setDisableUrlRewriting(true); return repository;
    }
    @Bean HttpSessionCsrfTokenRepository csrfRepository() { return new HttpSessionCsrfTokenRepository(); }
    @Bean SecurityFilterChain security(HttpSecurity http,ObjectMapper json,AuthRepository users,
            HttpSessionSecurityContextRepository contexts,HttpSessionCsrfTokenRepository csrf) throws Exception {
        http.csrf(c->c.csrfTokenRepository(csrf).csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
            .securityContext(c->c.securityContextRepository(contexts))
            .authorizeHttpRequests(a->a
                .requestMatchers("/api/v1/auth/csrf","/api/v1/auth/login","/api/v1/auth/register","/api/v1/services","/actuator/health","/error").permitAll()
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/staff/appointments/*/transitions").hasAnyRole("RECEPTIONIST","TECHNICIAN","ADMIN")
                .requestMatchers("/api/v1/staff/**").hasAnyRole("RECEPTIONIST","ADMIN")
                .requestMatchers("/api/v1/technician/**").hasRole("TECHNICIAN")
                .requestMatchers("/api/v1/vehicles/**","/api/v1/appointments/**").hasRole("CUSTOMER")
                .anyRequest().authenticated())
            .exceptionHandling(e->e
                .authenticationEntryPoint((req,res,ex)->writeError(json,req,res,401,"UNAUTHENTICATED","Vui lòng đăng nhập."))
                .accessDeniedHandler((req,res,ex)->writeError(json,req,res,403,"FORBIDDEN","Bạn không có quyền hoặc phiên biểu mẫu đã hết hạn.")))
            .logout(l->l.logoutUrl("/api/v1/auth/logout").logoutSuccessHandler((req,res,a)->res.setStatus(204)).deleteCookies("JSESSIONID"))
            .addFilterBefore(new OncePerRequestFilter() {
                @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain) throws ServletException,IOException {
                    var authentication=SecurityContextHolder.getContext().getAuthentication();
                    if(authentication!=null && authentication.getPrincipal() instanceof GaragePrincipal principal) {
                        var current=users.find(principal.user().id());
                        if(current.isEmpty() || !current.get().active()) {
                            SecurityContextHolder.clearContext();
                            if(req.getSession(false)!=null) req.getSession(false).invalidate();
                        } else {
                            var updated=new GaragePrincipal(current.get(),"");
                            SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(updated,null,updated.getAuthorities()));
                        }
                    }
                    chain.doFilter(req,res);
                }
            },AuthorizationFilter.class);
        return http.build();
    }
    private static void writeError(ObjectMapper json,HttpServletRequest req,HttpServletResponse res,int status,String code,String message) throws IOException {
        res.setStatus(status);res.setContentType("application/json;charset=UTF-8");
        json.writeValue(res.getWriter(),Map.of("code",code,"message",message,"fieldErrors",Map.of(),"traceId",String.valueOf(req.getAttribute("traceId"))));
    }
}
