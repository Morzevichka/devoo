package ru.morzevichka.devoo.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.morzevichka.devoo.security.jwt.JwtProperties;

@Component
@RequiredArgsConstructor
public class CookieManager {

    private final JwtProperties jwtProperties;

    public static final String ACCESS_TOKEN_KEY = "access_token";
    public static final String REFRESH_TOKEN_KEY = "refresh_token";

    @Value("${application.security.cookie.secure:false}")
    private boolean secure;

    @Value("${application.security.cookie.same-site:Lax}")
    private String sameSite;

    public String extractAccessTokenValue(Cookie[] cookies) {
        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (cookie.getName().equals(ACCESS_TOKEN_KEY)) {
                return cookie.getValue();
            }
        }

        return null;
    }

    public void addAuthCookie(HttpServletResponse response, String accessToken, String refreshToken) {
        response.addCookie(createCookie(
                ACCESS_TOKEN_KEY,
                accessToken,
                Math.toIntExact(jwtProperties.getAccessExpiration() / 1000)
        ));
        response.addCookie(createCookie(
                REFRESH_TOKEN_KEY,
                refreshToken,
                Math.toIntExact(jwtProperties.getRefreshExpiration() / 1000)
        ));
    }

    public void clearAccessCookie(HttpServletResponse response) {
        response.addCookie(createClearCookie(ACCESS_TOKEN_KEY));
    }

    public void clearAuthCookie(HttpServletResponse response) {
        response.addCookie(createClearCookie(ACCESS_TOKEN_KEY));
        response.addCookie(createClearCookie(REFRESH_TOKEN_KEY));
    }

    private Cookie createCookie(String name, String value, Integer maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(secure);
        cookie.setAttribute("SameSite", sameSite);
        cookie.setPath("/");
        cookie.setMaxAge(maxAge);
        return cookie;
    }

    private Cookie createClearCookie(String name) {
        return createCookie(name, "", 0);
    }
}
