
package com.vintediferente.config;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import com.vintediferente.partida.model.Partida;
import com.vintediferente.partida.service.PartidaNotificacaoService;
import com.vintediferente.partida.service.PartidaService;

import jakarta.annotation.PreDestroy;

@Component
public class PartidaDesconexaoListener {

    private static final int TEMPO_TOLERANCIA_SEGUNDOS = 10;

    private final PartidaService partidaService;
    private final PartidaNotificacaoService notificacaoService;

    private final ScheduledExecutorService agendador =
        Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(
                runnable,
                "partida-desconexao"
            );
            thread.setDaemon(true);
            return thread;
        });

    private final Map<Long, Set<String>> conexoesPorConta =
        new ConcurrentHashMap<>();

    private final Map<String, Long> contasPorSessao =
        new ConcurrentHashMap<>();

    private final Map<Long, ScheduledFuture<?>> tarefas =
        new ConcurrentHashMap<>();

    private final Map<Long, Long> geracoes =
        new ConcurrentHashMap<>();

    public PartidaDesconexaoListener(
        PartidaService partidaService,
        PartidaNotificacaoService notificacaoService
    ) {
        this.partidaService = partidaService;
        this.notificacaoService = notificacaoService;
    }

    @EventListener
    public void aoConectar(SessionConnectEvent event) {

        SimpMessageHeaderAccessor accessor =
            SimpMessageHeaderAccessor.wrap(event.getMessage());

        String sessionId = accessor.getSessionId();

        Map<String, Object> atributos =
            accessor.getSessionAttributes();

        if (sessionId == null || atributos == null) {
            return;
        }

        Object atributoConta = atributos.get("contaId");

        if (!(atributoConta instanceof Long contaId)) {
            return;
        }

        synchronized (this) {

            contasPorSessao.put(sessionId, contaId);

            conexoesPorConta
                .computeIfAbsent(
                    contaId,
                    id -> ConcurrentHashMap.newKeySet()
                )
                .add(sessionId);

            geracoes.merge(contaId, 1L, Long::sum);

            ScheduledFuture<?> tarefa = tarefas.remove(contaId);

            if (tarefa != null) {
                tarefa.cancel(false);
            }
        }
    }

    @EventListener
    public void aoDesconectar(SessionDisconnectEvent event) {

        String sessionId = event.getSessionId();

        if (sessionId == null) {
            return;
        }

        synchronized (this) {

            Long contaId = contasPorSessao.remove(sessionId);

            if (contaId == null) {
                return;
            }

            Set<String> conexoes =
                conexoesPorConta.get(contaId);

            if (conexoes == null) {
                return;
            }

            conexoes.remove(sessionId);

            if (!conexoes.isEmpty()) {
                return;
            }

            conexoesPorConta.remove(contaId);

            // Primeiro verifica se o líder saiu do lobby.
            String codigoLobby =
                partidaService.finalizarLobbyPorAbandono(contaId);

            if (codigoLobby != null) {

                Partida partida =
                    partidaService.buscarPartida(codigoLobby);

                // Avisa o outro jogador imediatamente.
                notificacaoService.enviarEstado(
                    codigoLobby,
                    partida
                );

                return;
            }

            // Se não era um líder saindo do lobby,
            // mantém a tolerância normal de 10 segundos.
            agendarAbandono(contaId);
        }
    }

    private void agendarAbandono(Long contaId) {

        long geracao = geracoes.merge(
            contaId,
            1L,
            Long::sum
        );

        ScheduledFuture<?> tarefaAnterior =
            tarefas.remove(contaId);

        if (tarefaAnterior != null) {
            tarefaAnterior.cancel(false);
        }

        ScheduledFuture<?> novaTarefa = agendador.schedule(
            () -> confirmarAbandono(contaId, geracao),
            TEMPO_TOLERANCIA_SEGUNDOS,
            TimeUnit.SECONDS
        );

        tarefas.put(contaId, novaTarefa);
    }

    private void confirmarAbandono(Long contaId, long geracao) {

        synchronized (this) {

            Long geracaoAtual = geracoes.get(contaId);

            if (geracaoAtual == null
                    || geracaoAtual != geracao) {
                return;
            }

            Set<String> conexoes =
                conexoesPorConta.get(contaId);

            if (conexoes != null && !conexoes.isEmpty()) {
                return;
            }

            tarefas.remove(contaId);
        }

        String codigo =
            partidaService.finalizarPorAbandono(contaId);

        if (codigo != null) {

            Partida partida =
                partidaService.buscarPartida(codigo);

            notificacaoService.enviarEstado(codigo, partida);
        }
    }

    @PreDestroy
    public void encerrarAgendador() {
        agendador.shutdownNow();
    }
}
