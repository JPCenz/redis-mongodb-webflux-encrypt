package com.jpcenz.mongoredislogin.controller;

import com.jpcenz.mongoredislogin.business.EncryptionService;
import com.jpcenz.mongoredislogin.business.LoginService;
import com.jpcenz.mongoredislogin.client.exchangerate.ExchangeRateApiClient;
import com.jpcenz.mongoredislogin.client.exchangerate.TipoCambioProxy;
import com.jpcenz.mongoredislogin.dto.LoginDto;
import com.jpcenz.mongoredislogin.model.LoginManagement;
import com.jpcenz.mongoredislogin.repository.LoginRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/login")
@Slf4j
@AllArgsConstructor
public class LoginManagementController {

    private final ExchangeRateApiClient exampleApiClient;

    private final LoginRepository loginRepository;
    private final LoginService loginService;
    private final EncryptionService encryptionService;

    @GetMapping
    public Flux<LoginManagement> test(@RequestParam(required = false) String text) {
        log.info("test");
        Flux<LoginManagement> allLogins = loginRepository.findAll()
                .doOnSubscribe(sub -> log.info("Fetching all logins from MongoDB"))
                .doOnComplete(() -> log.info("Completed fetching all logins"));

        Mono<String> encryptedText = encryptionService.encryptAsync(text)
                .doOnSubscribe(sub -> log.info("Encryption subscribed"))
                .doOnSuccess(enc -> log.info("Encrypted text: {}", enc))
                .flatMap(enc -> encryptionService.decryptAsync(enc)
                        .doOnSubscribe(sub -> log.info("Decryption subscribed"))
                        .doOnSuccess(dec -> log.info("Decrypted text: {}", dec))
                );


        return Mono.zip( allLogins.collectList(),encryptedText)
                .doOnNext(tuple -> log.info("Decrypted text (from zip): {}", tuple.getT2()))
                .flatMapMany(tuple -> Flux.fromIterable(tuple.getT1()));

    }


    @GetMapping("/exchange")
    public Mono<TipoCambioProxy> testExchange() {
        return Mono.defer(() -> exampleApiClient.obtenerTipoCambio())
                .doOnError(error -> log.error("Error fetching exchange rate: {}", error.getMessage()));
    }

    @PostMapping
    public Mono<ResponseEntity<LoginManagement>> register(@RequestBody LoginDto loginDto) {
        LoginManagement loginManagement = new LoginManagement();
        loginManagement.userid = loginDto.getUserid();
        loginManagement.username = loginDto.getUsername();


        return loginService.saveLogin(loginManagement)
                .map(savedLogin -> ResponseEntity.ok().body(savedLogin))
                .defaultIfEmpty(ResponseEntity.badRequest().build());
    }
}
