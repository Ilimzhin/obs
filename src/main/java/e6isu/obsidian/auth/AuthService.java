package e6isu.obsidian.auth;

import e6isu.obsidian.auth.dto.AuthResponse;
import e6isu.obsidian.auth.dto.LoginRequest;
import e6isu.obsidian.auth.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}