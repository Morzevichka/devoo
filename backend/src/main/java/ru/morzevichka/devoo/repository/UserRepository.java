package ru.morzevichka.devoo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.morzevichka.devoo.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    Optional<User> findByEmailOrLogin(String email, String login);

    boolean existsByEmailOrLogin(String email, String login);

    boolean existsByEmail(String email);

    boolean existsByLogin(String login);
}
