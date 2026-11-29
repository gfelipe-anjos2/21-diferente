
package com.vintediferente.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vintediferente.model.Conta;

public interface ContaRepository extends JpaRepository<Conta, Long> {

    boolean existsByEmail(String email);

    boolean existsByNickname(String nickname);

    java.util.Optional<Conta> findByEmail(String email);
}
