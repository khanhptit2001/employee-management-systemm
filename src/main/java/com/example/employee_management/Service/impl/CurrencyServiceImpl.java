package com.example.employee_management.Service.impl;

import com.example.employee_management.DTO.Response.ExchangeRateResponse;
import com.example.employee_management.Service.CurrencyService;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class CurrencyServiceImpl implements CurrencyService {
    private final WebClient webClient = WebClient.builder()
            .baseUrl("https://open.er-api.com/v6")
            .build();
    @Override
    public Mono<Double> calculateSalaryInVnd(double usdAmount) {
        return getUsdToVndRate()
                .map(rate -> usdAmount * rate);
    }

    private Mono<Double> getUsdToVndRate() {
        return this.webClient.get()
                .uri("/latest/USD")
                .retrieve()
                .bodyToMono(ExchangeRateResponse.class)
                .map(response -> response.getRates().getOrDefault("VND", 0.0));
    }
}
