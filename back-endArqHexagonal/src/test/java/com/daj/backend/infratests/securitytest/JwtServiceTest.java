package com.daj.backend.infratests.securitytest;

import com.daj.backend.domain.models.User;
import com.daj.backend.infra.security.JwtService;
import com.daj.backend.infra.security.SecurityUser;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.SignatureException;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private final UserDetails user = new SecurityUser(
            User.builder().id(1L).username("ana").email("ana@test.com").password("x").build());

    private static String key(char c) {
        return Encoders.BASE64.encode(String.valueOf(c).repeat(32).getBytes());
    }

    @Test
    void acceptsItsOwnToken() {
        JwtService service = new JwtService(key('a'));
        String token = service.generateToken(user);
        assertThat(service.extractUsername(token)).isEqualTo(user.getUsername());
        assertThat(service.isTokenValid(token, user)).isTrue();
    }

    @Test
    void rejectsTokenSignedWithAnotherKey() {
        String token = new JwtService(key('a')).generateToken(user);
        JwtService other = new JwtService(key('b'));
        assertThatThrownBy(() -> other.extractUsername(token)).isInstanceOf(SignatureException.class);
    }

    @Test
    void generatesRandomKeyWhenMissing() {
        String token = new JwtService("").generateToken(user);
        JwtService other = new JwtService("");
        assertThatThrownBy(() -> other.extractUsername(token)).isInstanceOf(SignatureException.class);
    }

    @Test
    void rejectsShortKey() {
        String shortKey = Encoders.BASE64.encode("corta".getBytes());
        assertThatThrownBy(() -> new JwtService(shortKey)).isInstanceOf(WeakKeyException.class);
    }
}
