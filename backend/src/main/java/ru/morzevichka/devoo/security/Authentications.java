package ru.morzevichka.devoo.security;

import org.springframework.security.core.Authentication;
import ru.morzevichka.devoo.model.User;
import ru.morzevichka.devoo.model.UserRole;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Authentications {

    public static UUID getUserId(Authentication authentication) {
        return (UUID) authentication.getPrincipal();
    }

    public static List<UserRole> getUserRoles(Authentication authentication) {
        List<UserRole> roles = new ArrayList<>();
        authentication.getAuthorities().forEach(granted ->
                roles.add(UserRole.valueOf(granted.getAuthority()))
        );

        return roles;
    }

    public static UserRole getFirstUserRole(Authentication authentication) {
        List<UserRole> roles = getUserRoles(authentication);

        if (!roles.isEmpty()) return roles.getFirst();

        return null;
    }

    public static User getMinimalUser(Authentication authentication) {
        return User.builder()
                .id(getUserId(authentication))
                .role(getFirstUserRole(authentication))
                .build();
    }
}
