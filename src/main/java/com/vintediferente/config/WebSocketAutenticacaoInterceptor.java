
package com.vintediferente.config;

import java.util.Map;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import jakarta.servlet.http.HttpSession;

@Component
public class WebSocketAutenticacaoInterceptor
        implements HandshakeInterceptor, ChannelInterceptor {

    private static final String CHAVE_SESSAO = "httpSession";

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) {

        if (!(request instanceof ServletServerHttpRequest servletRequest)) {
            return false;
        }

        HttpSession sessao =
                servletRequest.getServletRequest().getSession(false);

        if (sessao == null) {
            return false;
        }

        try {
            Object contaId = sessao.getAttribute("contaId");

            if (!(contaId instanceof Long)) {
                return false;
            }

            // Guarda a sessão original e o ID da conta.
            attributes.put(CHAVE_SESSAO, sessao);
            attributes.put("contaId", contaId);

            return true;

        } catch (IllegalStateException erro) {
            // A sessão já foi invalidada.
            return false;
        }
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {
        // Nenhuma ação adicional necessária.
    }

    @Override
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel) {

        StompHeaderAccessor headers =
        StompHeaderAccessor.wrap(message);

        // Permite que a conexão antiga seja encerrada normalmente.
        if (headers.getCommand() == StompCommand.DISCONNECT) {
            return message;
        }

        Map<String, Object> atributos = headers.getSessionAttributes();

        if (atributos == null) {
            throw new MessageDeliveryException(
                    message,
                    "Sessão não encontrada. Faça login novamente."
            );
        }

        Object objetoSessao = atributos.get(CHAVE_SESSAO);

        if (!(objetoSessao instanceof HttpSession sessao)) {
            throw new MessageDeliveryException(
                    message,
                    "Sessão inválida. Faça login novamente."
            );
        }

        try {
            Object contaId = sessao.getAttribute("contaId");

            if (!(contaId instanceof Long)) {
                throw new MessageDeliveryException(
                        message,
                        "Sessão encerrada. Faça login novamente."
                );
            }

        } catch (IllegalStateException erro) {
            throw new MessageDeliveryException(
                    message,
                    "Sua sessão foi encerrada. Faça login novamente."
            );
        }

        return message;
    }
}
