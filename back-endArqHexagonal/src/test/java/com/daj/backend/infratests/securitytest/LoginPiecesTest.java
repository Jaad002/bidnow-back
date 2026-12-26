package com.daj.backend.infratests.securitytest;

import com.daj.backend.domain.models.User;
import com.daj.backend.infra.security.*;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LoginPiecesTest {

    private final JwtService jwtService = new JwtService("");
    private final SecurityUser ana = user("ana@test.com");

    @AfterEach
    void logout() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void googleLoginReturnsOurOwnToken() {
        AuthenticationManager manager = mock(AuthenticationManager.class);
        when(manager.authenticate(new GoogleAuthenticationToken("token-de-google")))
                .thenReturn(new GoogleAuthenticationToken(ana, ana.getAuthorities()));

        AuthResponse response = new AuthController(manager, jwtService, null, null, null)
                .googleLogin(Map.of("token", "token-de-google")).getBody();

        assertThat(response).isNotNull();
        assertThat(jwtService.extractUsername(response.getToken())).isEqualTo("ana@test.com");
    }

    @Test
    void googleTokenIsOnlyAuthenticatedAfterVerification() {
        GoogleAuthenticationToken before = new GoogleAuthenticationToken("t");
        GoogleAuthenticationToken after = new GoogleAuthenticationToken(ana, ana.getAuthorities());

        assertThat(before.isAuthenticated()).isFalse();
        assertThat(after.isAuthenticated()).isTrue();
        assertThat(before).isEqualTo(new GoogleAuthenticationToken("t"))
                .hasSameHashCodeAs(new GoogleAuthenticationToken("t"))
                .isNotEqualTo(new GoogleAuthenticationToken("otro"))
                .isNotEqualTo(after).isNotEqualTo(null);
        assertThat(before.getCredentials()).isNull();
    }

    @Test
    void googleProviderOnlyHandlesGoogleTokens() {
        GoogleAuthenticationProvider provider = new GoogleAuthenticationProvider(mock(UserDetailsService.class));
        assertThat(provider.supports(GoogleAuthenticationToken.class)).isTrue();
        assertThat(provider.supports(String.class)).isFalse();
    }

    @Test
    void aTokenFromAnotherUserDoesNotLogIn() throws Exception {
        filterWithTokenOf(user("otro@test.com"));
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void aValidTokenLogsIn() throws Exception {
        filterWithTokenOf(ana);
        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal()).isSameAs(ana);
    }

    /** El usuario que devuelve la base de datos es siempre ana. */
    private void filterWithTokenOf(SecurityUser owner) throws Exception {
        UserDetailsService users = mock(UserDetailsService.class);
        when(users.loadUserByUsername(any())).thenReturn(ana);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + jwtService.generateToken(owner));
        FilterChain chain = mock(FilterChain.class);

        new JwtAuthenticationFilter(jwtService, users).doFilter(request, new MockHttpServletResponse(), chain);

        verify(chain).doFilter(any(), any());
    }

    private static SecurityUser user(String email) {
        return new SecurityUser(User.builder().id(1L).username("ana").email(email).password("hash").build());
    }
}
