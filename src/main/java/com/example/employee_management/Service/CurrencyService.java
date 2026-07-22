package com.example.employee_management.Service;

import reactor.core.publisher.Mono;

public interface CurrencyService {
    public Mono<Double> calculateSalaryInVnd(double usdAmount);
}
