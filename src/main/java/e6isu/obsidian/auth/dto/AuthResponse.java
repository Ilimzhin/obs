package e6isu.obsidian.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ответ с JWT токеном после успешной аутентификации")
public record AuthResponse(

        @Schema(description = "JWT токен доступа", example = "eyJhbGciOiJIUzI1NiJ9...")
        String token,

        @Schema(description = "Тип токена", example = "Bearer")
        String tokenType,

        @Schema(description = "Логин пользователя", example = "john_doe")
        String username
) {
    public static AuthResponse of(String token, String username) {
        return new AuthResponse(token, "Bearer", username);
    }
}