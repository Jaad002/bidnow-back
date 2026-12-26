package com.daj.backend.infra.security;

import java.util.regex.Pattern;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

/**
 * El navegador no puede enviar cabeceras al abrir un WebSocket, asi que el token llega en el
 * primer mensaje (CONNECT). Desde ahi, Spring recuerda quien es el usuario de esa conexion.
 * Sin token se puede entrar, pero solo para mirar el precio de una subasta, que es publico.
 */
@Component
@RequiredArgsConstructor
public class ChatAuthenticationInterceptor implements ChannelInterceptor {

    private static final Pattern PRICE_TOPIC = Pattern.compile("/topic/article/\\d+/price");

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor headers = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (headers == null || headers.getCommand() == null) {
            return message; // latidos y avisos internos
        }
        StompCommand command = headers.getCommand();
        if (command == StompCommand.CONNECT || command == StompCommand.STOMP) {
            String token = headers.getFirstNativeHeader("Authorization");
            if (token != null) {
                headers.setUser(authenticate(token));
            }
        } else if (headers.getUser() == null && !isAllowedForVisitors(command, headers.getDestination())) {
            throw new AccessDeniedException("Hay que iniciar sesion para usar el chat");
        }
        // Publicar directamente en /topic se saltaria todas las comprobaciones del chat.
        if (command == StompCommand.SEND
                && (headers.getDestination() == null || !headers.getDestination().startsWith("/app/"))) {
            throw new AccessDeniedException("Destino no permitido");
        }
        // Una conexion puede durar horas: a quien se bloquea mientras tanto no se le deja seguir escribiendo.
        if (command == StompCommand.SEND
                && !userDetailsService.loadUserByUsername(headers.getUser().getName()).isAccountNonLocked()) {
            throw new AccessDeniedException("Cuenta bloqueada");
        }
        return message;
    }

    private static boolean isAllowedForVisitors(StompCommand command, String destination) {
        return switch (command) {
            case DISCONNECT, UNSUBSCRIBE -> true;
            case SUBSCRIBE -> destination != null && PRICE_TOPIC.matcher(destination).matches();
            default -> false;
        };
    }

    private Authentication authenticate(String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BadCredentialsException("Falta el token");
        }
        String token = header.substring(7);
        try {
            UserDetails user = userDetailsService.loadUserByUsername(jwtService.extractUsername(token));
            if (jwtService.isTokenValid(token, user)) {
                return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
            }
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException ex) {
            throw new BadCredentialsException("Token no valido", ex);
        }
        throw new BadCredentialsException("Token no valido");
    }
}
