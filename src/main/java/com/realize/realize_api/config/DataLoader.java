package com.realize.realize_api.config;

import com.realize.realize_api.domain.Conta;
import com.realize.realize_api.repository.ContaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadAccounts(ContaRepository accountRepository) {
        return args -> {
            if (accountRepository.count() > 0) return;
            accountRepository.save(new Conta("Stephen Curry", new BigDecimal("1000.00")));
            accountRepository.save(new Conta("Tom Brady", new BigDecimal("500.50")));
            accountRepository.save(new Conta("Michael Jordan", new BigDecimal("2500.00")));
        };
    }
}
