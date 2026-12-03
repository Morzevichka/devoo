package ru.morzevichka.devoo.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

public class Crypto {

    // BASE64 KEY
    @Value("${application.security.crypto.secret-key}")
    private static String cryptoKey;

    private static final Cipher encryptCipher;
    private static final Cipher decryptCipher;
    private static final PrivateKey privateKey;

    static {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(cryptoKey);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);

            privateKey = keyFactory.generatePrivate(keySpec);

            encryptCipher = Cipher.getInstance("RSA");
            encryptCipher.init(Cipher.ENCRYPT_MODE, privateKey);

            decryptCipher = Cipher.getInstance("RSA");
            decryptCipher.init(Cipher.DECRYPT_MODE, privateKey);
        } catch (NoSuchPaddingException | NoSuchAlgorithmException | InvalidKeySpecException | InvalidKeyException e) {
            throw new RuntimeException(e);
        }
    }

    public static byte[] encrypt(String message) {
        try {
            return encryptCipher.doFinal(message.getBytes());
        } catch (IllegalBlockSizeException | BadPaddingException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public static String decrypt(byte[] message) {
        try {
            return new String(decryptCipher.doFinal(message));
        } catch (IllegalBlockSizeException | BadPaddingException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
