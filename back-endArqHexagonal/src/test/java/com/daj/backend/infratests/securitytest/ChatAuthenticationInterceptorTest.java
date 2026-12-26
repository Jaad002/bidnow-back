package com.daj.backend.infratests.securitytest;

import com.daj.backend.domain.models.User;
import com.daj.backend.infra.security.ChatAuthenticationInterceptor;
import com.daj.backend.infra.security.JwtService;
import com.daj.backend.infra.security.SecurityUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChatAuthenticationInterceptorTest {

    private final JwtService jwtService = new JwtService("");
    private final UserDetailsService users = mock(UserDetailsService.class);
    private final ChatAuthenticationInterceptor interceptor = new ChatAuthenticationInterceptor(jwtService, users);
    private final User ana = User.builder().id(1L).username("ana").email("ana@test.com").build();

    @BeforeEach
    void setUp() {
        when(users.loadUserByUsername("ana@test.com")).thenReturn(new SecurityUser(ana));
    }

    @Test
    void visitorsCanOnlyWatchThePrice() {
        assertThatCode(() -> send(StompCommand.CONNECT, null, false)).doesNotThrowAnyException();
        assertThatCode(() -> send(StompCommand.SUBSCRIBE, "/topic/article/7/price", false)).doesNotThrowAnyException();
        assertThatCode(() -> send(StompCommand.DISCONNECT, null, false)).doesNotThrowAnyException();

        for (String destination : new String[]{"/topic/article/7", "/topic/article/*/price", "/topic/**", "/user/queue/errors", null}) {
            assertThatThrownBy(() -> send(StompCommand.SUBSCRIBE, destination, false))
                    .as("%s", destination).isInstanceOf(AccessDeniedException.class);
        }
        assertThatThrownBy(() -> send(StompCommand.SEND, "/app/chat/7/sendMessage", false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void aTokenIdentifiesTheUserAndABadOneIsRejected() {
        StompHeaderAccessor connected = connect("Bearer " + jwtService.generateToken(new SecurityUser(ana)));
        assertThat(connected.getUser()).isNotNull();
        assertThat(connected.getUser().getName()).isEqualTo("ana@test.com");

        for (String token : new String[]{"Bearer inventado", "sin prefijo"}) {
            assertThatThrownBy(() -> connect(token)).isInstanceOf(BadCredentialsException.class);
        }
    }

    @Test
    void usersWriteOnlyThroughTheApplication() {
        assertThatCode(() -> send(StompCommand.SEND, "/app/chat/7/sendMessage", true)).doesNotThrowAnyException();
        assertThatThrownBy(() -> send(StompCommand.SEND, "/topic/article/7/price", true))
                .as("nadie puede inventarse un precio").isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void aBlockedUserCannotConnectNorKeepWriting() {
        String token = "Bearer " + jwtService.generateToken(new SecurityUser(ana));
        ana.setBlocked(true);
        assertThatThrownBy(() -> connect(token)).isInstanceOf(BadCredentialsException.class);
        assertThatThrownBy(() -> send(StompCommand.SEND, "/app/chat/7/sendMessage", true))
                .isInstanceOf(AccessDeniedException.class);
    }

    private StompHeaderAccessor connect(String token) {
        StompHeaderAccessor headers = StompHeaderAccessor.create(StompCommand.CONNECT);
        headers.setNativeHeader("Authorization", token);
        headers.setLeaveMutable(true);
        interceptor.preSend(MessageBuilder.createMessage(new byte[0], headers.getMessageHeaders()), null);
        return headers;
    }

    private Message<?> send(StompCommand command, String destination, boolean loggedIn) {
        StompHeaderAccessor headers = StompHeaderAccessor.create(command);
        headers.setDestination(destination);
        headers.setLeaveMutable(true);
        if (loggedIn) {
            SecurityUser user = new SecurityUser(ana);
            headers.setUser(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
        }
        return interceptor.preSend(MessageBuilder.createMessage(new byte[0], headers.getMessageHeaders()), null);
    }
}
