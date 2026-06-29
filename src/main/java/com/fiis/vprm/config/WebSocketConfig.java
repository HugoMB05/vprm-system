package com.fiis.vprm.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Habilita un broker simple para enviar actualizaciones de los puestos al cliente web
        config.enableSimpleBroker("/topic");
        // Prefijo para los mensajes dirigidos desde el cliente hacia los controladores (si se requiere)
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Define el punto de conexión que usará el frontend para conectarse al WebSocket
        registry.addEndpoint("/vprm-websocket")
                .setAllowedOriginPatterns("*") // Permite conexiones locales en desarrollo
                .withSockJS(); // Soporte de fallback para navegadores antiguos
    }
}