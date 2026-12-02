package ru.morzevichka.devoo.service;

import ru.morzevichka.devoo.model.User;
import ru.morzevichka.devoo.model.UserRole;

import java.util.UUID;

public interface UserService {

    User getById(UUID id);

    User getByEmail(String email);

    User getByEmailOrLogin(String email, String login);

    User create(String email, String login, String firstName, String lastName, String password, UserRole role);

    User update(UUID id, String email, String login, String firstName, String lastName, String password, UserRole role);

    void delete(UUID creatorId, UUID id);
}
