package ru.morzevichka.devoo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.morzevichka.devoo.exception.entity.EntityAlreadyExistsException;
import ru.morzevichka.devoo.exception.entity.EntityNotFoundException;
import ru.morzevichka.devoo.model.User;
import ru.morzevichka.devoo.model.UserRole;
import ru.morzevichka.devoo.repository.UserRepository;
import ru.morzevichka.devoo.service.UserService;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User getById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    @Override
    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    @Override
    public User getByEmailOrLogin(String email, String login) {
        return userRepository.findByEmailOrLogin(email, login)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    @Override
    public User create(String email, String login, String firstName, String lastName, String password, UserRole role) {
        if (userRepository.existsByEmailOrLogin(email, login)) {
            throw new EntityAlreadyExistsException("User exists");
        }

        User user = User.builder()
                .email(email)
                .login(login)
                .firstName(firstName)
                .lastName(lastName)
                .passwordHash(passwordEncoder.encode(password))
                .role(role)
                .build();

        return userRepository.save(user);
    }

    @Override
    public User update(UUID id, String email, String login,
                       String firstName, String lastName,
                       String password, UserRole role
    ) {
        User user = getById(id);

        if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            throw new EntityAlreadyExistsException("User exists");
        }

        if (!user.getLogin().equals(login) && userRepository.existsByLogin(login)) {
            throw new EntityAlreadyExistsException("User exists");
        }

        user.setEmail(email);
        user.setLogin(login);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);

        return userRepository.save(user);
    }

    @Override
    public void delete(UUID creatorId, UUID id) {
        if (creatorId.equals(id)) {
            throw new IllegalArgumentException("Can't delete yourself");
        }

        userRepository.deleteById(id);
    }
}
