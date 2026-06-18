package e6isu.obsidian.auth;

import e6isu.obsidian.auth.dto.AuthResponse;
import e6isu.obsidian.auth.dto.LoginRequest;
import e6isu.obsidian.auth.dto.RegisterRequest;
import e6isu.obsidian.security.jwt.JwtService;
import e6isu.obsidian.user.Role;
import e6isu.obsidian.user.User;
import e6isu.obsidian.user.UserPrincipal;
import e6isu.obsidian.user.UserService;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(
            UserService userService,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userService.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username is already taken");
        }
        if (userService.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already in use");
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .enabled(true)
                .accountNonLocked(true)
                .createdAt(Instant.now())
                .build();

        User saved = userService.saveOrUpdate(user);
        String token = jwtService.generateToken(new UserPrincipal(saved));
        return AuthResponse.of(token, saved.getUsername());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        User user = userService.getByUsername(request.username());
        String token = jwtService.generateToken(new UserPrincipal(user));
        return AuthResponse.of(token, user.getUsername());
    }
}