package ru.morzevichka.devoo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.encrypt.AesGcmBytesEncryptor;

@Configuration
public class CryptoConfig {

    @Bean
    AesGcmBytesEncryptor sshEncryptor(
            @Value("${application.security.crypto.password}") String password,
            @Value("${application.security.crypto.salt}") String salt
    ) {
        return AesGcmBytesEncryptor.withPassword(password, salt).build();
    }
}
