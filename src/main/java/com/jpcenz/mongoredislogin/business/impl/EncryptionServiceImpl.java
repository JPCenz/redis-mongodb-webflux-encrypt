package com.jpcenz.mongoredislogin.business.impl;

import com.jpcenz.mongoredislogin.business.EncryptionService;
import com.jpcenz.mongoredislogin.configuration.ApplicationProperties;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

@Service
@AllArgsConstructor
@Slf4j
public class EncryptionServiceImpl implements EncryptionService {

    private final ApplicationProperties applicationProperties;


    // Encryption and decryption methods can be added here in the future

    private String getEncryptionKey() {
        return applicationProperties.getEncryption().getKey();
    }
    @Override
    public String encrypt(String data) {
        try {
            byte[] decodedKey = Base64.getDecoder().decode(getEncryptionKey());
            if (decodedKey.length != 32) {
                throw new IllegalArgumentException("Key must be 32 bytes for AES-256.");
            }
            SecretKeySpec secretKey = new SecretKeySpec(decodedKey, "AES");

            // Generate random IV
            byte[] iv = new byte[16];
            new SecureRandom().nextBytes(iv);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
            byte[] encrypted = cipher.doFinal(data.getBytes());

            // Concatenate IV + encrypted data, then encode to Base64
            byte[] ivAndEncrypted = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, ivAndEncrypted, 0, iv.length);
            System.arraycopy(encrypted, 0, ivAndEncrypted, iv.length, encrypted.length);

            return Base64.getEncoder().encodeToString(ivAndEncrypted);
        } catch (Exception e) {
            log.error("Encryption failed", e);
            throw new RuntimeException("Encryption failed", e);
        }
    }

    @Override
    public String decrypt(String encryptedData) {
        try {
            byte[] decodedKey = Base64.getDecoder().decode(getEncryptionKey());
            if (decodedKey.length != 32) {
                throw new IllegalArgumentException("Key must be 32 bytes for AES-256.");
            }
            SecretKeySpec secretKey = new SecretKeySpec(decodedKey, "AES");

            byte[] ivAndEncrypted = Base64.getDecoder().decode(encryptedData);
            byte[] iv = new byte[16];
            byte[] encrypted = new byte[ivAndEncrypted.length - 16];
            System.arraycopy(ivAndEncrypted, 0, iv, 0, 16);
            System.arraycopy(ivAndEncrypted, 16, encrypted, 0, encrypted.length);

            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
            byte[] decrypted = cipher.doFinal(encrypted);

            return new String(decrypted);
        } catch (Exception e) {
            log.error("Decryption failed", e);
            throw new RuntimeException("Decryption failed", e);
        }
    }

    @Override
    public Mono<String> encryptAsync(String data) {
        return Mono.fromCallable(() -> encrypt(data))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<String> decryptAsync(String encryptedData) {
        return Mono.fromCallable(() -> decrypt(encryptedData))
                .subscribeOn(Schedulers.boundedElastic());
    }

}
