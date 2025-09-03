package com.jpcenz.mongoredislogin.business.impl;

import com.jpcenz.mongoredislogin.business.LoginService;
import com.jpcenz.mongoredislogin.client.exchangerate.ExchangeRateApiClient;
import com.jpcenz.mongoredislogin.model.LoginManagement;
import com.jpcenz.mongoredislogin.repository.LoginRepository;
import com.jpcenz.mongoredislogin.repository.RedisLoginRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class LoginServiceImpl implements LoginService {
    private final ExchangeRateApiClient exchangeRateApiClient;
    private final RedisLoginRepository redisLoginRepository;
    private final LoginRepository loginRepository;

    @Override
    public Mono<LoginManagement> saveLogin(LoginManagement loginObject) {
        return loginRepository.save(loginObject)
                .doOnError(
                        error -> log.error("Failed to save login to MongoDB", error)
                )
                .flatMap(savedLogin -> {
                    //Primero guardar el login en redis y en paralelo consultar el tipo de cambio para guardarlo en redis
                    return Mono.zip(saveLoginInRedis(savedLogin), getExchangeRateMono())
                            .doOnError(error -> log.error("Error during Redis operations", error))
                            .doFinally(signalType -> log.info("Completed Redis operations with signal: {}", signalType))
                            .thenReturn(savedLogin);

                });

    }

    private Mono<Boolean> getExchangeRateMono() {
        // Return an empty Mono on error
        return exchangeRateApiClient.obtenerTipoCambio()
                .onErrorResume(error -> {
                    log.error("Error fetching exchange rate: {}", error.getMessage());
                    return Mono.empty(); // Return an empty Mono on error
                })
                .flatMap(exchangeRate -> redisLoginRepository.saveExchange(
                        UUID.randomUUID().toString(),
                        exchangeRate
                ).doOnError(error -> log.error("Failed to save exchange rate to Redis", error)));
    }

    private Mono<Boolean> saveLoginInRedis(LoginManagement savedLogin) {
        return redisLoginRepository.saveLogin(
                savedLogin.id,
                savedLogin
        ).doOnError(error -> log.error("Failed to save login to Redis", error));
    }
}
