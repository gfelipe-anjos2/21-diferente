
const elemento = (id) => document.getElementById(id);

let usuarioLogado = false;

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

// Verifica a sessão sem expulsar visitantes do menu.
async function verificarSessao() {
    try {
        const resposta = await fetch("/api/contas/sessao");

        if (!resposta.ok) {
            usuarioLogado = false;
            atualizarBotoesConta();
            return false;
        }

        const conta = await resposta.json();

        usuarioLogado = true;
        atualizarBotoesConta();

        return true;

    } catch (erro) {
        usuarioLogado = false;
        atualizarBotoesConta();
        return false;
    }
}

function atualizarBotoesConta() {
    elemento("botaoLogin").hidden = usuarioLogado;
    elemento("botaoCadastro").hidden = usuarioLogado;
    elemento("logout").hidden = !usuarioLogado;
}

function mostrarMenuInicial() {
    elemento("menuInicial").hidden = false;
    elemento("painelBusca").hidden = true;
    elemento("mensagem").textContent = "";
}

async function mostrarPainelBusca() {
    elemento("menuInicial").hidden = true;
    elemento("painelBusca").hidden = false;

    elemento("mensagem").textContent = "";

    await procurarSalas();
}

// Exige login antes de realizar ações de partida.
async function exigirLogin() {
    const autenticado = await verificarSessao();

    if (!autenticado) {
        window.location.href = "/login.html";
        return false;
    }

    return true;
}

async function criarSala() {
    if (!await exigirLogin()) {
        return;
    }

    const botao = elemento("criarSala");

    try {
        botao.disabled = true;
        elemento("mensagem").textContent = "Criando partida...";

        const resposta = await fetch("/api/partidas", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({})
        });

        const resultado = await lerResposta(resposta);

        window.location.href =`/lobby.html?codigo=${encodeURIComponent(resultado.codigo)}`;

    } catch (erro) {
        elemento("mensagem").textContent = erro.message;
        botao.disabled = false;
    }
}

async function procurarSalas() {
    const container = elemento("listaSalas");
    const botao = elemento("atualizarSalas");

    try {
        botao.disabled = true;

        container.replaceChildren();

        const carregando = document.createElement("p");
        carregando.className = "mensagem-vazia";
        carregando.textContent = "Procurando partidas...";
        container.appendChild(carregando);

        const resposta = await fetch("/api/partidas/disponiveis");
        const salas = await lerResposta(resposta);

        container.replaceChildren();

        if (salas.length === 0) {
            const vazio = document.createElement("p");
            vazio.className = "mensagem-vazia";
            vazio.textContent =
                "Nenhuma partida disponível no momento.";

            container.appendChild(vazio);
            elemento("mensagem").textContent = "";
            return;
        }

        salas.forEach((sala) => {
            const card = document.createElement("div");
            card.className = "sala-card";

            const informacoes = document.createElement("div");

            const criador = document.createElement("h3");
            criador.textContent = sala.criador;

            const codigo = document.createElement("p");
            codigo.textContent = `Código: ${sala.codigo}`;

            const botaoEntrar = document.createElement("button");
            botaoEntrar.className = "botao botao-dourado";
            botaoEntrar.textContent = "Entrar";

            botaoEntrar.addEventListener("click", () => {
                entrarNaSala(sala.codigo, botaoEntrar);
            });

            informacoes.append(criador, codigo);
            card.append(informacoes, botaoEntrar);
            container.appendChild(card);
        });

        elemento("mensagem").textContent =
            `${salas.length} partida(s) encontrada(s).`;

    } catch (erro) {
        elemento("mensagem").textContent = erro.message;

    } finally {
        botao.disabled = false;
    }
}

async function entrarNaSala(codigo, botao) {
    if (!await exigirLogin()) {
        return;
    }

    try {
        botao.disabled = true;
        elemento("mensagem").textContent = "Entrando na partida...";

        const resposta = await fetch(
            `/api/partidas/${encodeURIComponent(codigo)}/entrar`,
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({})
            }
        );

        await lerResposta(resposta);

        window.location.href =`/lobby.html?codigo=${encodeURIComponent(codigo)}`;
    } catch (erro) {
        elemento("mensagem").textContent = erro.message;
        botao.disabled = false;
    }
}

async function entrarPorCodigo() {
    const codigo = elemento("codigo").value.trim().toUpperCase();

    if (!codigo) {
        elemento("mensagem").textContent =
            "Informe o código da partida.";
        return;
    }

    await entrarNaSala(codigo, elemento("entrarSala"));
}

async function fazerLogout() {
    if (!confirm("Deseja realmente sair da sua conta?")) {
        return;
    }

    try {
        const resposta = await fetch("/api/contas/logout", {
            method: "POST"
        });

        if (!resposta.ok) {
            throw new Error("Não foi possível encerrar a sessão.");
        }

        usuarioLogado = false;
        atualizarBotoesConta();
        mostrarMenuInicial();

    } catch (erro) {
        elemento("mensagem").textContent = erro.message;
    }
}

function iniciarMenu() {
    elemento("criarSala").addEventListener("click", criarSala);

    elemento("procurarSalas").addEventListener(
        "click",
        mostrarPainelBusca
    );

    elemento("atualizarSalas").addEventListener(
        "click",
        procurarSalas
    );

    elemento("voltarMenu").addEventListener(
        "click",
        mostrarMenuInicial
    );

    elemento("entrarSala").addEventListener(
        "click",
        entrarPorCodigo
    );

    elemento("logout").addEventListener(
        "click",
        fazerLogout
    );

    elemento("codigo").addEventListener("keydown", (evento) => {
        if (evento.key === "Enter") {
            entrarPorCodigo();
        }
    });

    verificarSessao();
}

iniciarMenu();
