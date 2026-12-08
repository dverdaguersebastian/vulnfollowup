package es.nebrija.vulnfollowup.web.controller;

import es.nebrija.vulnfollowup.model.entity.User;
import es.nebrija.vulnfollowup.repository.UserRepository;
import es.nebrija.vulnfollowup.security.JwtService;
import es.nebrija.vulnfollowup.service.AuditLogService;
import es.nebrija.vulnfollowup.web.dto.LoginRequestDto;
import es.nebrija.vulnfollowup.web.dto.LoginResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.NoSuchElementException;

/**
 * Controlador REST de autenticación JWT (/api/auth).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuditLogService auditLogService;

    public AuthController(AuthenticationManager authenticationManager,
                          UserRepository userRepository,
                          JwtService jwtService,
                          AuditLogService auditLogService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.auditLogService = auditLogService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request,
                                                HttpServletRequest httpRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim(), request.password())
        );

        User user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> new NoSuchElementException("Usuario no encontrado"));

        String token = jwtService.generateToken(user);
        auditLogService.record(
                user,
                "LOGIN",
                "USER",
                String.valueOf(user.getId()),
                "Inicio de sesión JWT correcto (" + user.getRole() + ")",
                httpRequest.getRemoteAddr()
        );

        return ResponseEntity.ok(new LoginResponseDto(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                user.getUsername(),
                user.getRole().name()
        ));
    }
}
