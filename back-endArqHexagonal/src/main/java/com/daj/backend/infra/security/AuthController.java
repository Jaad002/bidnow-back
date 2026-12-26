package com.daj.backend.infra.security;

import io.swagger.v3.oas.annotations.Operation;
import com.daj.backend.infra.dto.userdto.PasswordResetConfirmRequest;
import com.daj.backend.infra.dto.userdto.PasswordForgotRequest;
import com.daj.backend.domain.ports.passwordports.in.PasswordResetRequest;
import com.daj.backend.domain.ports.passwordports.in.PasswordReset;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordResetRequest passwordResetRequest;
    private final PasswordReset passwordReset;
    private final LoginAttempts loginAttempts;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        String address = http.getRemoteAddr();
        loginAttempts.check(request.getEmail(), address);
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (BadCredentialsException e) {
            loginAttempts.failed(request.getEmail(), address);
            throw e;
        }
        loginAttempts.succeeded(request.getEmail(), address);
        UserDetails user = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(new AuthResponse(token));
    }

    @PostMapping("/google")
    public ResponseEntity<AuthResponse> googleLogin(@RequestBody Map<String, String> body) {

        String tokenGoogle = body.get("token");

        GoogleAuthenticationToken authInput = new GoogleAuthenticationToken(tokenGoogle);
        SecurityUser userAuthenticated = (SecurityUser) authenticationManager.authenticate(authInput).getPrincipal();
        String myToken = jwtService.generateToken(userAuthenticated);
        return ResponseEntity.ok(new AuthResponse(myToken));

    }

    @Operation(summary = "Pedir una contraseña nueva", description = "Envía un enlace por correo. Responde igual exista o no la cuenta, para no revelar quién está registrado.")
    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody PasswordForgotRequest request) {
        passwordResetRequest.apply(request.email());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Guardar la contraseña nueva", description = "Usa el código del enlace, que dura 30 minutos y solo sirve una vez.")
    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody PasswordResetConfirmRequest request) {
        passwordReset.apply(request.token(), request.newPassword());
        return ResponseEntity.noContent().build();
    }
}