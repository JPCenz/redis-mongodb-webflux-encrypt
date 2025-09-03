package com.jpcenz.mongoredislogin.client.exchangerate;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

@Configuration
public class ExchangeRateConfig {
    @Value("${exchangerate.api.base-url}")
    private String API_BASE_URL = "https://api.example.com"; // Replace with actual base URL
    @Value("${exchangerate.api.connect-timeout}")
    private int connectTimeout;

    @Value("${exchangerate.api.read-timeout}")
    private int readTimeout;

    @Value("${exchangerate.api.write-timeout}")
    private int writeTimeout;

    @Bean
    public ExchangeRateApiClient exampleApiClient(WebClient.Builder builder) {
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeout)
                .responseTimeout(Duration.ofMillis(readTimeout))
                .doOnConnected(conn -> conn.addHandlerLast(new WriteTimeoutHandler(writeTimeout / 1000)));

        WebClient webClient = builder
                .baseUrl(API_BASE_URL)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
        return HttpServiceProxyFactory
                .builderFor(WebClientAdapter.create(webClient)).build()
                .createClient(ExchangeRateApiClient.class);
    }


}
