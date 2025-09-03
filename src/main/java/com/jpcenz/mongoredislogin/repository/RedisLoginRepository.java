package com.jpcenz.mongoredislogin.repository;

import com.jpcenz.mongoredislogin.client.exchangerate.TipoCambioProxy;
import com.jpcenz.mongoredislogin.model.LoginManagement;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;


public interface RedisLoginRepository {

    Mono<Boolean> saveLogin(String key, LoginManagement loginObject);

    Mono<Boolean> saveExchange(String key, TipoCambioProxy exchange);
}
