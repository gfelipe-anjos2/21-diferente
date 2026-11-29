
const elemento = (id) => document.getElementById(id);

async function lerResposta(resposta) {
    const resultado = await resposta.json().catch(() => ({}));

    if (!resposta.ok) {
        throw new Error(
            resultado.mensagem || "Não foi possível realizar a operação."
        );
    }

    return resultado;
}

async function verificarSessao() {
    try {
        const resposta = await fetch("/api/contas/sessao");

        if (!resposta.ok) {
            window.location.replace("/login.html");
            return false;
        }

        const conta = await resposta.json();

        elemento("usuarioLogado").textContent = conta.nickname;

        return true;

    } catch (erro) {
        window.location.replace("/login.html");
        return false;
    }
}

async function criarSala() {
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

        window.location.href =
            `/partida.html?codigo=${encodeURIComponent(resultado.codigo)}`;

    } catch (erro) {
        elemento("mensagem").textContent = erro.message;
        botao.disabled = false;
    }
}

async function procurarSalas() {
    const container = elemento("listaSalas");
    const botao = elemento("procurarSalas");

    try {
        botao.disabled = true;
        elemento("mensagem").textContent = "Procurando partidas...";

        const resposta = await fetch("/api/partidas/disponiveis");
        const salas = await lerResposta(resposta);

        container.replaceChildren();

        if (salas.length === 0) {
            container.textContent =
                "Nenhuma partida disponível no momento.";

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

        window.location.href =
            `/partida.html?codigo=${encodeURIComponent(codigo)}`;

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

        window.location.replace("/login.html");

    } catch (erro) {
        elemento("mensagem").textContent = erro.message;
    }
}

async function iniciarMenu() {
    const sessaoValida = await verificarSessao();

    if (!sessaoValida) {
        return;
    }

    elemento("criarSala").addEventListener("click", criarSala);
    elemento("procurarSalas").addEventListener("click", procurarSalas);
    elemento("atualizarSalas").addEventListener("click", procurarSalas);
    elemento("entrarSala").addEventListener("click", entrarPorCodigo);
    elemento("logout").addEventListener("click", fazerLogout);

    await procurarSalas();
}

iniciarMenu();
