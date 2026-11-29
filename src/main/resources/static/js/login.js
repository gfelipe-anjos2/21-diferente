
const formulario = document.getElementById("formLogin");
const mensagem = document.getElementById("mensagem");
const botao = document.getElementById("botaoLogin");

// Mostra uma confirmação quando o usuário acabou de se cadastrar.
const parametros = new URLSearchParams(window.location.search);

if (parametros.get("cadastro") === "sucesso") {
    mensagem.textContent =
        "Cadastro realizado! Agora entre com sua conta.";

    mensagem.style.color = "#79d49b";
}

formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();

    mensagem.textContent = "";
    botao.disabled = true;
    botao.textContent = "Entrando...";

    const dados = {
        email: document.getElementById("email").value.trim(),
        senha: document.getElementById("senha").value
    };

    try {
        const resposta = await fetch("/api/contas/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(dados)
        });

        const resultado = await resposta.json();

        if (!resposta.ok) {
            throw new Error(
                resultado.mensagem || "Não foi possível entrar."
            );
        }

        mensagem.textContent = "Login realizado! Abrindo o menu...";
        mensagem.style.color = "#79d49b";

        window.location.href = "/menu.html";

    } catch (erro) {
        mensagem.textContent = erro.message;
        mensagem.style.color = "#ff8888";

    } finally {
        botao.disabled = false;
        botao.textContent = "Entrar";
    }
});
