package com.jpcenz.mongoredislogin.repository.impl;

import com.jpcenz.mongoredislogin.client.exchangerate.TipoCambioProxy;
import com.jpcenz.mongoredislogin.model.LoginManagement;
import com.jpcenz.mongoredislogin.repository.RedisLoginRepository;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import static com.jpcenz.mongoredislogin.util.Constants.EXCHANGE_KEY;
import static com.jpcenz.mongoredislogin.util.Constants.LOGIN_KEY_PREFIX;

@Repository
public class RedisLoginRepositoryImpl implements RedisLoginRepository {

    private final ReactiveRedisOperations<String, Object> redisOperations;

    public RedisLoginRepositoryImpl(ReactiveRedisOperations<String, Object> redisOperations) {
        this.redisOperations = redisOperations;
    }

    @Override
    public Mono<Boolean> saveLogin(String key, LoginManagement loginObject) {

        return redisOperations.opsForValue().set(LOGIN_KEY_PREFIX+key, loginObject);
    }

    @Override
    public Mono<Boolean> saveExchange(String key, TipoCambioProxy exchange) {
        return redisOperations.opsForValue().set(EXCHANGE_KEY+key, exchange);
    }
}
