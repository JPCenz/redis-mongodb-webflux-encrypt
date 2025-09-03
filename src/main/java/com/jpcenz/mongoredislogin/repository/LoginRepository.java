package com.jpcenz.mongoredislogin.repository;

import com.jpcenz.mongoredislogin.model.LoginManagement;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

import java.util.List;

public interface LoginRepository extends ReactiveMongoRepository<LoginManagement, String> {

    Flux<LoginManagement> findByUserid(String userid);
}
