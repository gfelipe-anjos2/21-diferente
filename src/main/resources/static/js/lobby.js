
import { Client } from "https://cdn.jsdelivr.net/npm/@stomp/stompjs@7.0.0/+esm";

const elemento = (id) => document.getElementById(id);

const parametros = new URLSearchParams(window.location.search);
const codigo = parametros.get("codigo")?.trim().toUpperCase();

let contaId = null;
let souJogador1 = false;
let jogador2Entrou = false;
let clienteStomp = null;

function redirecionarParaPartida() {
    window.location.href =
        `/partida.html?codigo=${encodeURIComponent(codigo)}`;
}

async function lerResposta(resposta) {
    const resultado = await resposta.json().catch(() => ({}));

    if (!resposta.ok) {
        throw new Error(
            resultado.mensagem ||
            resultado.detail ||
            "Não foi possível realizar a operação."
        );
    }

    return resultado;
}

async function verificarSessao() {
    const resposta = await fetch("/api/contas/sessao");

    if (!resposta.ok) {
        window.location.href = "/login.html";
        return null;
    }

    const conta = await resposta.json();

    if (!conta.id) {
        throw new Error("Não foi possível identificar sua conta.");
    }

    return conta;
}

function atualizarLobby(estado) {
    elemento("codigoSala").textContent = estado.codigo;
    elemento("jogador1").textContent = estado.jogador1;

    souJogador1 = estado.souJogador1;
    jogador2Entrou = estado.jogador2 !== null;

    if (jogador2Entrou) {
        elemento("jogador2").textContent = estado.jogador2;
        elemento("statusJogador2").textContent = "Jogador conectado";
        elemento("statusJogador2").classList.add("conectado");
    } else {
        elemento("jogador2").textContent = "Aguardando jogador...";
        elemento("statusJogador2").textContent = "Aguardando entrada";
        elemento("statusJogador2").classList.remove("conectado");
    }

    const botaoIniciar = elemento("iniciarPartida");
    const avisoJogador2 = elemento("avisoJogador2");

    if (estado.status === "EM_ANDAMENTO") {
        redirecionarParaPartida();
        return;
    }

    if (estado.status !== "AGUARDANDO_JOGADOR") {

        if (estado.motivoFinalizacao === "LIDER_SAIU_LOBBY") {
            elemento("mensagemLobby").textContent =
                `${estado.jogadorDesconectado} saiu do lobby. A sala foi encerrada.`;
        } else {
            elemento("mensagemLobby").textContent =
                "Esta sala não está mais disponível.";
        }

        botaoIniciar.hidden = true;
        avisoJogador2.hidden = true;
        return;
    }

    if (souJogador1) {
        botaoIniciar.hidden = false;
        botaoIniciar.disabled = !jogador2Entrou;
        avisoJogador2.hidden = true;

        elemento("mensagemLobby").textContent = jogador2Entrou
            ? "Os dois jogadores estão na sala. Você já pode iniciar!"
            : "Aguardando o segundo jogador...";
    } else {
        botaoIniciar.hidden = true;
        avisoJogador2.hidden = false;

        elemento("mensagemLobby").textContent =
            "Você entrou na sala. Aguardando o início da partida...";
    }
}

async function carregarEstado() {
    const resposta = await fetch(
        `/api/partidas/${encodeURIComponent(codigo)}`
    );

    const estado = await lerResposta(resposta);

    atualizarLobby(estado);
}

function conectarWebSocket() {
    clienteStomp = new Client({
        brokerURL:
            `${window.location.protocol === "https:" ? "wss" : "ws"}://${window.location.host}/ws`,

        reconnectDelay: 5000,

        onConnect: () => {
            clienteStomp.subscribe(
                `/topic/partidas/${codigo}/jogador/${contaId}`,
                (mensagem) => {
                    try {
                        const estado = JSON.parse(mensagem.body);
                        atualizarLobby(estado);
                    } catch (erro) {
                        console.error(
                            "Erro ao processar atualização do lobby:",
                            erro
                        );
                    }
                }
            );

            // Busca novamente para não perder uma atualização
            // que tenha ocorrido durante a conexão.
            carregarEstado().catch(mostrarErro);
        },

        onStompError: (quadro) => {
            console.error("Erro STOMP:", quadro.headers.message);
            elemento("mensagemLobby").textContent =
                "Erro na comunicação com a sala.";
        },

        onWebSocketError: (erro) => {
            console.error("Erro WebSocket:", erro);
        }
    });

    clienteStomp.activate();
}

async function iniciarPartida() {
    const botao = elemento("iniciarPartida");

    if (!souJogador1 || !jogador2Entrou) {
        return;
    }

    try {
        botao.disabled = true;
        elemento("mensagemLobby").textContent =
            "Iniciando partida...";

        const resposta = await fetch(
            `/api/partidas/${encodeURIComponent(codigo)}/iniciar`,
            {
                method: "POST"
            }
        );

        await lerResposta(resposta);

        redirecionarParaPartida();

    } catch (erro) {
        elemento("mensagemLobby").textContent = erro.message;
        botao.disabled = false;
    }
}

async function copiarCodigo() {
    try {
        await navigator.clipboard.writeText(codigo);

        elemento("mensagemLobby").textContent =
            "Código copiado!";
    } catch (erro) {
        elemento("mensagemLobby").textContent =
            "Não foi possível copiar o código.";
    }
}

function mostrarErro(erro) {
    console.error(erro);
    elemento("mensagemLobby").textContent = erro.message;
}

async function iniciarLobby() {
    if (!codigo) {
        window.location.href = "/menu.html";
        return;
    }

    try {
        const conta = await verificarSessao();

        if (!conta) {
            return;
        }

        contaId = conta.id;

        await carregarEstado();
        conectarWebSocket();

    } catch (erro) {
        mostrarErro(erro);
    }
}

elemento("iniciarPartida").addEventListener(
    "click",
    iniciarPartida
);

elemento("copiarCodigo").addEventListener(
    "click",
    copiarCodigo
);

elemento("voltarMenu").addEventListener("click", () => {
    if (clienteStomp) {
        clienteStomp.deactivate();
    }

    window.location.href = "/menu.html";
});

iniciarLobby();
