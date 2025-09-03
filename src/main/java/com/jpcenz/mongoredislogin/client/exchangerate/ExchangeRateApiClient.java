package com.jpcenz.mongoredislogin.client.exchangerate;

import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import reactor.core.publisher.Mono;

@HttpExchange
public interface ExchangeRateApiClient {

    @GetExchange("/tipo-cambio/today.json")
    Mono<TipoCambioProxy> obtenerTipoCambio();
}
