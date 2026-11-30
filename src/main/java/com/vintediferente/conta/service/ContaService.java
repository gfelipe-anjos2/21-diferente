
package com.vintediferente.conta.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vintediferente.conta.model.Conta;
import com.vintediferente.conta.repository.ContaRepository;

@Service
public class ContaService {

    private final ContaRepository contaRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public ContaService(ContaRepository contaRepository) {
        this.contaRepository = contaRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Transactional
    public Conta cadastrar(
        String nome,
        String email,
        String nickname,
        String senha
    ) {
        validarCadastro(nome, email, nickname, senha);

        email = email.trim().toLowerCase();
        nickname = nickname.trim();

        if (contaRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                "Este e-mail já está cadastrado."
            );
        }

        if (contaRepository.existsByNickname(nickname)) {
            throw new IllegalArgumentException(
                "Este nickname já está em uso."
            );
        }

        String senhaHash = passwordEncoder.encode(senha);

        Conta conta = new Conta(
            nome.trim(),
            email,
            nickname,
            senhaHash
        );

        return contaRepository.save(conta);
    }

    public Conta autenticar(String email, String senha) {
        if (email == null || email.isBlank()
            || senha == null || senha.isBlank()) {
            throw new IllegalArgumentException(
                "Informe o e-mail e a senha."
            );
        }

        Conta conta = contaRepository
            .findByEmail(email.trim().toLowerCase())
            .orElseThrow(() -> new IllegalArgumentException(
                "E-mail ou senha incorretos."
            ));

        if (!passwordEncoder.matches(senha, conta.getSenhaHash())) {
            throw new IllegalArgumentException(
                "E-mail ou senha incorretos."
            );
        }

        return conta;
    }

    private void validarCadastro(
        String nome,
        String email,
        String nickname,
        String senha
    ) {
        if (nome == null || nome.isBlank()
            || email == null || email.isBlank()
            || nickname == null || nickname.isBlank()
            || senha == null || senha.isBlank()) {
            throw new IllegalArgumentException(
                "Preencha todos os campos."
            );
        }

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                "Informe um e-mail válido."
            );
        }

        if (senha.length() < 8) {
            throw new IllegalArgumentException(
                "A senha deve possuir pelo menos 8 caracteres."
            );
        }
    }
}
