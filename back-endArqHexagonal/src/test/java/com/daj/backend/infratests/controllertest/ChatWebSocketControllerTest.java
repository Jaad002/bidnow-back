package com.daj.backend.infratests.controllertest;


import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageCreate;
import com.daj.backend.infra.security.JwtService;
import com.daj.backend.infra.security.SecurityUser;
import tools.jackson.databind.json.JsonMapper; // Importante
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired; // Importante
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.messaging.converter.JacksonJsonMessageConverter;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChatWebSocketControllerTest {

    @LocalServerPort
    private int port;

    @MockitoBean
    private ChatMessageCreate chatMessageCreate;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private JsonMapper objectMapper;

    private WebSocketStompClient stompClient;
    private String token;

    @BeforeEach
    void setup() {
        StandardWebSocketClient simpleWebSocketClient = new StandardWebSocketClient();
        SockJsClient sockJsClient = new SockJsClient(List.of(new WebSocketTransport(simpleWebSocketClient)));

        this.stompClient = new WebSocketStompClient(sockJsClient);

        // 2. Usamos el objectMapper inyectado para crear el convertidor
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter(objectMapper);
        this.stompClient.setMessageConverter(converter);

        SecurityUser ana = new SecurityUser(User.builder().id(50L).username("ana").email("ana@test.com").build());
        given(userDetailsService.loadUserByUsername("ana@test.com")).willReturn(ana);
        token = "Bearer " + jwtService.generateToken(ana);
    }

    private StompSession connect(String authorization) throws Exception {
        StompHeaders headers = new StompHeaders();
        if (authorization != null) {
            headers.set("Authorization", authorization);
        }
        return stompClient.connectAsync("ws://localhost:" + port + "/ws", new WebSocketHttpHeaders(), headers,
                new StompSessionHandlerAdapter() {}).get(5, TimeUnit.SECONDS);
    }

    private BlockingQueue<ChatMessage> listenToArticle1(StompSession session) throws Exception {
        return listen(session, "/topic/article/1");
    }

    private BlockingQueue<ChatMessage> listen(StompSession session, String topic) throws Exception {
        BlockingQueue<ChatMessage> received = new LinkedBlockingQueue<>();
        session.subscribe(topic, new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return ChatMessage.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                received.offer((ChatMessage) payload);
            }
        });
        Thread.sleep(500); // da tiempo a que el servidor registre la suscripcion
        return received;
    }

    @ParameterizedTest
    @ValueSource(strings = {"Bearer basura", "sin-bearer"})
    @DisplayName("Con un token que no vale no se puede entrar")
    void connectionWithoutValidTokenIsRejected(String authorization) {
        assertThatThrownBy(() -> connect(authorization)).isInstanceOf(ExecutionException.class);
    }

    @Test
    @DisplayName("Sin sesion se ve el precio en directo, pero no el chat")
    void visitorsSeeThePriceButNotTheChat() throws Exception {
        ChatMessage payload = ChatMessage.builder().content("80 euros").build();
        BlockingQueue<ChatMessage> prices = listen(connect(null), "/topic/article/1/price");
        messagingTemplate.convertAndSend("/topic/article/1/price", payload);
        assertThat(prices.poll(5, TimeUnit.SECONDS)).isNotNull();

        StompSession visitor = connect(null);
        BlockingQueue<ChatMessage> chat = listenToArticle1(visitor);
        messagingTemplate.convertAndSend("/topic/article/1", payload);
        assertThat(chat.poll(2, TimeUnit.SECONDS)).isNull();
        assertThat(visitor.isConnected()).as("intentar leer el chat corta la conexion").isFalse();
    }

    @Test
    @DisplayName("El autor es el de la sesion, diga lo que diga el mensaje")
    void nobodyCanWriteAsSomeoneElse() throws Exception {
        given(chatMessageCreate.apply(any(), any())).willAnswer(call -> call.getArgument(1));
        StompSession session = connect(token);
        BlockingQueue<ChatMessage> received = listenToArticle1(session);

        session.send("/app/chat/1/sendMessage", ChatMessage.builder().id("mensaje-de-otro").articleId(2L)
                .userId(999L).username("suplantado").content("hola").build());

        ChatMessage message = received.poll(5, TimeUnit.SECONDS);
        assertThat(message).isNotNull();
        assertThat(message.getUserId()).isEqualTo(50L);
        assertThat(message.getUsername()).isEqualTo("ana");
        assertThat(message.getArticleId()).isEqualTo(1L);
        assertThat(message.getId()).isNull();
        assertThat(message.getContent()).isEqualTo("hola");
    }

    @Test
    @DisplayName("No se puede publicar en el canal saltandose el chat")
    void sendingStraightToTheTopicIsRejected() throws Exception {
        BlockingQueue<ChatMessage> received = listenToArticle1(connect(token));

        connect(token).send("/topic/article/1", ChatMessage.builder().username("suplantado").content("falso").build());

        assertThat(received.poll(2, TimeUnit.SECONDS)).isNull();
    }

    @Test
    @DisplayName("Integración: Cliente envía mensaje y lo recibe en el topic suscrito")
    void verifyWebSocketFlow() throws Exception {
        // 1. GIVEN
        Long articleId = 1L;

        ChatMessage sentMessage = ChatMessage.builder()
                .articleId(articleId)
                .userId(50L)
                .content("Hola Test Integracion")
                // Enviamos fecha para verificar que la serialización funciona
                .timestamp(LocalDateTime.now())
                .build();

        ChatMessage returnMessage = ChatMessage.builder()
                .id("msg-id-123")
                .articleId(articleId)
                .userId(50L)
                .content("Hola Test Integracion")
                .timestamp(LocalDateTime.now())
                .build();

        given(chatMessageCreate.apply(eq(articleId), any(ChatMessage.class)))
                .willReturn(returnMessage);

        BlockingQueue<ChatMessage> blockingQueue = new LinkedBlockingQueue<>();

        // 2. WHEN
        StompSession session = connect(token);

        session.subscribe("/topic/article/" + articleId, new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return ChatMessage.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                blockingQueue.offer((ChatMessage) payload);
            }
        });

        // 3. TRUCO IMPORTANTE: Espera pequeña para asegurar que la suscripción
        // se registró en el broker antes de enviar el mensaje.
        Thread.sleep(500);

        session.send("/app/chat/" + articleId + "/sendMessage", sentMessage);

        // 3. THEN
        ChatMessage received = blockingQueue.poll(5, TimeUnit.SECONDS);

        // Si falla aquí, imprimimos para saber qué pasó (si received es null)
        if (received == null) {
            System.out.println("ERROR: No se recibió mensaje. Verifica los logs del servidor para errores de Jackson.");
        }

        assertThat(received).isNotNull();
        assertThat(received.getContent()).isEqualTo("Hola Test Integracion");
        assertThat(received.getId()).isEqualTo("msg-id-123");
    }
}