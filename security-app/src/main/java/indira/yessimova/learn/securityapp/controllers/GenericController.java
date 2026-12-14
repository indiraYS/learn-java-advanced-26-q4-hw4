package indira.yessimova.learn.securityapp.controllers;

import indira.yessimova.learn.securityapp.db.enums.Permissions;
import indira.yessimova.learn.securityapp.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.Instant;
import java.util.Map;

@Controller
public class GenericController {

    private final UserService userService;

    public GenericController(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute("hasViewAdmin")
    public boolean hasViewAdmin(Authentication authentication) {
        return authentication != null
                && authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_" + Permissions.VIEW_ADMIN.name()));
    }

    @ModelAttribute("hasViewInfo")
    public boolean hasViewInfo(Authentication authentication) {
        return authentication != null
                && authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_" + Permissions.VIEW_INFO.name()));
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/locklist")
    public String locklist(Model model) {
        model.addAttribute("lockedUsers", userService.findLockedUsers());
        return "locklist";
    }

    @GetMapping("/admin")
    @ResponseBody
    public Map<String, Object> admin() {
        return Map.of(
                "message", "This is a dummy admin endpoint."
        );
    }

    @GetMapping("/info")
    @ResponseBody
    public Map<String, Object> info() {
        return Map.of(
                "appName", "learn-homeTask-4",
                "status", "UP",
                "timestamp", Instant.now().toString()
        );
    }

    @GetMapping("/about")
    @ResponseBody
    public Map<String, Object> about() {
        return Map.of(
                "application", "learn",
                "description", "Spring Boot homework: CommandLineRunner, CRUD REST, security",
                "version", "0.0.1-SNAPSHOT"
        );
    }
}
