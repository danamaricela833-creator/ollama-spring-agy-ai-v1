package com.codistack.ollama.sb.ollama_web_v2.app.repositories;

import com.codistack.ollama.sb.ollama_web_v2.app.models.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
