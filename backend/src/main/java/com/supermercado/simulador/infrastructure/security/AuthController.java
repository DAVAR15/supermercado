package com.supermercado.simulador.infrastructure.security;

import com.supermercado.simulador.application.port.out.UsuarioRepository;
import com.supermercado.simulador.domain.model.Usuario;
import com.supermercado.simulador.infrastructure.security.dto.LoginRequest;
import com.supermercado.simulador.infrastructure.security.dto.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UsuarioRepository usuarioRepository
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.username(),
                request.password()
        ));
        Usuario usuario = usuarioRepository.findByUsername(request.username())
                .orElseThrow();
        return new LoginResponse(
                "Bearer",
                jwtService.generateToken(usuario),
                usuario.getUsername(),
                usuario.getRol().name()
        );
    }
}
