package pe.edu.upsjb.comercialandina.config;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
@Configuration
public class SecurityConfig {
 @Bean org.springframework.security.crypto.password.PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
 @Bean @Profile("prod")
 UserDetailsService usuarios(Environment env) {
 String user=env.getRequiredProperty("APP_ADMIN_USER"), password=env.getRequiredProperty("APP_ADMIN_PASSWORD");
 if(user.isBlank() || password.isBlank()) throw new IllegalStateException("Credenciales de administrador obligatorias");
 return new InMemoryUserDetailsManager(User.withUsername(user).password(new BCryptPasswordEncoder().encode(password)).roles("ADMIN").build());
 }
 @Bean @Profile("!prod")
 UserDetailsService sinUsuarios() { return new InMemoryUserDetailsManager(); }
 @Bean SecurityFilterChain seguridad(HttpSecurity http,Environment env) throws Exception {
 boolean prod=env.matchesProfiles("prod");
 http.addFilterBefore(new BrowserWriteFilter(), org.springframework.security.web.authentication.www.BasicAuthenticationFilter.class);
 http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
 if(prod) http.authorizeHttpRequests(a->a.requestMatchers("/api/acceso").hasRole("ADMIN").requestMatchers(HttpMethod.GET,"/**").permitAll().anyRequest().hasRole("ADMIN")).httpBasic(b->{});
 else http.authorizeHttpRequests(a->a.anyRequest().permitAll());
 return http.build();
 }
}
