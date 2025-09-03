package com.jpcenz.mongoredislogin.business;

import reactor.core.publisher.Mono;

public interface EncryptionService {


    String encrypt(String data);

    String decrypt(String encryptedData);

    Mono<String> encryptAsync(String data);

    Mono<String> decryptAsync(String encryptedData);
}
