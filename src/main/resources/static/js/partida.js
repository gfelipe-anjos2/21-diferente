
import { Client } from "https://cdn.jsdelivr.net/npm/@stomp/stompjs/+esm";

let cliente = null;
let codigoPartida = "";
let contaId = null;
let inscricao = null;

const elemento = (id) => document.getElementById(id);

elemento("conectar").addEventListener("click", conectar);

elemento("comprar").addEventListener("click", () => {
    enviarAcao("/app/partidas/comprar");
});

elemento("passar").addEventListener("click", () => {
    enviarAcao("/app/partidas/passar");
});

function conectar() {
    codigoPartida = elemento("codigo").value.trim().toUpperCase();
    contaId = Number(elemento("contaId").value);

    if (!codigoPartida || !Number.isInteger(contaId) || contaId <= 0) {
        elemento("mensagem").textContent =
            "Informe um código e um ID de conta válido.";
        return;
    }

    if (cliente) {
        cliente.deactivate();
    }

    cliente = new Client({
        brokerURL: `ws://${window.location.host}/ws`,

        onConnect: () => {
            elemento("conexao").textContent = "Conectado!";

            inscricao = cliente.subscribe(
                `/topic/partidas/${codigoPartida}`,
                (mensagem) => {
                    const estado = JSON.parse(mensagem.body);
                    atualizarTela(estado);
                }
            );

            elemento("comprar").disabled = false;
            elemento("passar").disabled = false;

            consultarPartida();
        },

        onStompError: (erro) => {
            elemento("conexao").textContent =
                "Erro na comunicação com o servidor.";

            elemento("mensagem").textContent =
                erro.headers?.message || "Erro WebSocket.";
        },

        onWebSocketError: () => {
            elemento("conexao").textContent =
                "Não foi possível conectar ao servidor.";
        },

        onDisconnect: () => {
            elemento("conexao").textContent = "Desconectado.";
            elemento("comprar").disabled = true;
            elemento("passar").disabled = true;
        }
    });

    cliente.activate();
}

async function consultarPartida() {
    try {
        const resposta = await fetch(
            `/api/partidas/${codigoPartida}`
        );

        if (!resposta.ok) {
            throw new Error("Não foi possível consultar a partida.");
        }

        const estado = await resposta.json();
        atualizarTela(estado);

    } catch (erro) {
        elemento("mensagem").textContent = erro.message;
    }
}

function enviarAcao(destino) {
    if (!cliente || !cliente.connected) {
        elemento("mensagem").textContent =
            "Você não está conectado.";
        return;
    }

    cliente.publish({
        destination: destino,
        body: JSON.stringify({
            codigo: codigoPartida,
            contaId: contaId
        })
    });
}

function atualizarTela(estado) {
    elemento("jogador1").textContent =
        `Jogador 1: ${estado.jogador1}`;

    elemento("jogador2").textContent =
        `Jogador 2: ${estado.jogador2 ?? "Aguardando jogador"}`;

    elemento("vidas1").textContent =
        `Vidas do jogador 1: ${estado.vidasJogador1}`;

    elemento("vidas2").textContent =
        `Vidas do jogador 2: ${estado.vidasJogador2 ?? "-"}`;

    elemento("numeroRodada").textContent =
        `Rodada: ${estado.numeroRodada}`;

    elemento("aposta").textContent =
        `Vidas em disputa: ${estado.vidasEmDisputa}`;

    elemento("limite").textContent =
        `Limite: ${estado.limite}`;

    elemento("pontos1").textContent =
        `Pontos do jogador 1: ${estado.pontosJogador1}`;

    elemento("pontos2").textContent =
        `Pontos do jogador 2: ${estado.pontosJogador2}`;

    elemento("vez").textContent =
        estado.status === "EM_ANDAMENTO"
            ? `Vez de: ${estado.vezJogador1 ? estado.jogador1 : estado.jogador2}`
            : `Status: ${estado.status}`;

    elemento("comprar").disabled =
        estado.status !== "EM_ANDAMENTO";

    elemento("passar").disabled =
        estado.status !== "EM_ANDAMENTO";

    elemento("mensagem").textContent = "";
}
