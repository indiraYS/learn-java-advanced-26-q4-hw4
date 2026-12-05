package indira.yessimova.learn.securityapp.security;

import indira.yessimova.learn.securityapp.db.enums.Permissions;
import indira.yessimova.learn.securityapp.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.WebAttributes;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Configuration
@EnableMethodSecurity
@EnableWebSecurity
@Slf4j
public class SecurityConfig {

    private final UserService userService;

    public SecurityConfig(UserService userService) {
        this.userService = userService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)

                .authorizeHttpRequests((authorize) -> authorize
                        .requestMatchers("/about", "/login", "/error", "/css/**", "/js/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/info").hasRole(Permissions.VIEW_INFO.name())
                        .requestMatchers(HttpMethod.GET, "/locklist").hasRole(Permissions.VIEW_ADMIN.name())
                        .requestMatchers(HttpMethod.GET, "/admin").hasRole(Permissions.VIEW_ADMIN.name())
                        .anyRequest()
                        .authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(authenticationSuccessHandler())
                        .failureHandler(authenticationFailureHandler())
                        .permitAll()
                );
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return new UserDetailsService() {
            @Override
            @Transactional
            public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
                var user = userService.find(username)
                        .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

                var isNonLocked = user.getBlockUntil() == null || user.getBlockUntil().isBefore(LocalDateTime.now());

                var authorities = user.getPermissions().stream()
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                        .toList();

                return new org.springframework.security.core.userdetails.User(
                        user.getEmail(),
                        user.getPassword(), // Must already be BCrypt-encoded in the DB
                        true,
                        true,
                        true,
                        isNonLocked,
                        authorities
                );
            }
        };
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {
            String username = request.getParameter("username");
            userService.loggedIn(username); // clear failed attempts and blocked until if it's present
            var authorities = authentication.getAuthorities();

            var page = "/info";
            if (authorities.contains(new SimpleGrantedAuthority("ROLE_" + Permissions.VIEW_ADMIN.name()))) {
                page =  "/admin";
            }
            response.sendRedirect(request.getContextPath() + page);
        };
    }

    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return (request, response, exception) -> {
            String username = request.getParameter("username");
            String customMessage = "Invalid username or password.";

            if (exception instanceof LockedException) {
                customMessage = "User is temporary blocked";
            } else if (exception instanceof BadCredentialsException) {
                customMessage = "The login/password you entered is incorrect.";
                if (username != null && !username.isBlank()) {
                    try {
                        boolean isBlocked = userService.loginFailed(username);
                        if (isBlocked) {
                            customMessage = "User is temporary blocked";
                        }
                    } catch (UsernameNotFoundException e) {
                        log.warn("Username not found: " + username);
                    }
                }
            }

            request.getSession().setAttribute(
                    WebAttributes.AUTHENTICATION_EXCEPTION,
                    new BadCredentialsException(customMessage)
            );

            response.sendRedirect("/login?error");
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

}