
package com.vintediferente.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig
        implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(
        MessageBrokerRegistry config
    ) {
        // Endereços usados para enviar atualizações aos jogadores.
        config.enableSimpleBroker("/topic");

        // Prefixo das mensagens enviadas pelo front-end ao servidor.
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(
        StompEndpointRegistry registry
    ) {
        // Endereço de conexão WebSocket.
        registry.addEndpoint("/ws")
            .setAllowedOriginPatterns("*");
    }
}
