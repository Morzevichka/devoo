package ru.morzevichka.devoo.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import ru.morzevichka.devoo.model.User;

import java.util.List;

@Setter
@Getter
public class CustomUserDetails extends org.springframework.security.core.userdetails.User {

    private final User user;

    public CustomUserDetails(User user) {
        super(user.getEmail(), user.getPasswordHash(), List.of(new SimpleGrantedAuthority(user.getRole().name())));
        this.user = user;
    }
}
