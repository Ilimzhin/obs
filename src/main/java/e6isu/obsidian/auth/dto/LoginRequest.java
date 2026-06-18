package e6isu.obsidian.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Данные для входа в систему")
public record LoginRequest(

        @Schema(description = "Логин пользователя", example = "john_doe")
        @NotBlank(message = "Username is required")
        String username,

        @Schema(description = "Пароль пользователя", example = "StrongP@ssw0rd")
        @NotBlank(message = "Password is required")
        String password
) {
}