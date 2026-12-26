package com.daj.backend.infra.security;

import org.springframework.security.authentication.LockedException;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@RequiredArgsConstructor
public class GoogleAuthenticationProvider implements AuthenticationProvider {

    private final UserDetailsService userDetailsService;

    @Value("${google.client.id}")
    private String googleClientId;

    @Override
    @SneakyThrows
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String idTokenString = (String) authentication.getPrincipal();

        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                .setAudience(Collections.singletonList(googleClientId))
                .build();

        GoogleIdToken idToken = verifier.verify(idTokenString);

        if (idToken != null) {
            String email = idToken.getPayload().getEmail();
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);
            if (!userDetails.isAccountNonLocked()) {
                throw new LockedException("Cuenta bloqueada");
            }
            return new GoogleAuthenticationToken(userDetails, userDetails.getAuthorities());

        } else {
            throw new BadCredentialsException("Token de Google inválido");
        }
    }
    @Override
    public boolean supports(Class<?> authentication) {
        return GoogleAuthenticationToken.class.isAssignableFrom(authentication);
    }
}