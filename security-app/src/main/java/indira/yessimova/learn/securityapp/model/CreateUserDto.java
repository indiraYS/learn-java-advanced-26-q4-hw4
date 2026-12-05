package indira.yessimova.learn.securityapp.model;

import indira.yessimova.learn.securityapp.db.enums.Permissions;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.EnumSet;

public record CreateUserDto(@NotNull String email, @NotNull String password, @NotNull @NotEmpty EnumSet<Permissions> permissions) {
}
