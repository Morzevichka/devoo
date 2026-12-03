package ru.morzevichka.devoo.security;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import ru.morzevichka.devoo.exception.entity.EntityNotFoundException;
import ru.morzevichka.devoo.model.User;
import ru.morzevichka.devoo.service.UserService;

@Component
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        try {
            User user = userService.getByEmailOrLogin(username, username);
            return new CustomUserDetails(user);
        } catch (EntityNotFoundException ex) {
            throw new UsernameNotFoundException(ex.getMessage());
        }
    }
}
