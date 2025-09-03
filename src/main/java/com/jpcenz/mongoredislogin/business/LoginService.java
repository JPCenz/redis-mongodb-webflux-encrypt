package com.jpcenz.mongoredislogin.business;

import com.jpcenz.mongoredislogin.model.LoginManagement;
import reactor.core.publisher.Mono;

public interface LoginService {
    Mono<LoginManagement> saveLogin(LoginManagement loginObject);
}
