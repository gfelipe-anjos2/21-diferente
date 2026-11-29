
const formulario = document.getElementById("formCadastro");
const mensagem = document.getElementById("mensagem");
const botao = document.getElementById("botaoCadastro");

formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();

    mensagem.textContent = "";
    botao.disabled = true;
    botao.textContent = "Criando conta...";

    const dados = {
        nome: document.getElementById("nome").value.trim(),
        email: document.getElementById("email").value.trim(),
        nickname: document.getElementById("nickname").value.trim(),
        senha: document.getElementById("senha").value
    };

    try {
        const resposta = await fetch("/api/contas/cadastro", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(dados)
        });

        const resultado = await resposta.json();

        if (!resposta.ok) {
            throw new Error(
                resultado.mensagem || "Não foi possível criar a conta."
            );
        }

        mensagem.textContent =
            "Conta criada com sucesso! Redirecionando para o login...";

        mensagem.style.color = "#79d49b";

        formulario.reset();

        setTimeout(() => {
            window.location.href = "/login.html?cadastro=sucesso";
        }, 1500);

    } catch (erro) {
        mensagem.textContent = erro.message;
        mensagem.style.color = "#ff8888";

    } finally {
        botao.disabled = false;
        botao.textContent = "Criar conta";
    }
});
