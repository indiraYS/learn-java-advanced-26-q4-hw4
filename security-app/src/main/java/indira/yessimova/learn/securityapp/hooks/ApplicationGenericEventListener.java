package indira.yessimova.learn.securityapp.hooks;

import indira.yessimova.learn.securityapp.db.enums.Permissions;
import indira.yessimova.learn.securityapp.model.CreateUserDto;
import indira.yessimova.learn.securityapp.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.EnumSet;

@Component
@Slf4j
public class ApplicationGenericEventListener {

    private final UserService userService;

    public ApplicationGenericEventListener(UserService userService) {
        this.userService = userService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        // Runs after CommandLineRunner/ApplicationRunner and readiness state = ACCEPTING_TRAFFIC
        System.out.println("Application is completely ready for traffic!");

        userService.register(new CreateUserDto("first@example.com", "first", EnumSet.of(Permissions.VIEW_INFO)));
        userService.register(new CreateUserDto("second@example.com", "second", EnumSet.allOf(Permissions.class)));
        userService.register(new CreateUserDto("third@example.com", "third", EnumSet.of(Permissions.VIEW_ADMIN)));
    }
}
