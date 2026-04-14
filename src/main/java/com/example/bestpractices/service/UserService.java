package com.example.bestpractices.service;

import lombok.extern.slf4j.Slf4j;
import com.example.bestpractices.model.User;
import com.example.bestpractices.repository.InMemoryShopRepository;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserService {

    private final InMemoryShopRepository repository;

    public UserService(InMemoryShopRepository repository) {
        this.repository = repository;
    }

    public User getOrCreateUser(String email) {
        return repository.findUserByEmail(email)
                .orElseGet(() -> {
                    log.info("Creating new user: {}", email);
                    return repository.saveUser(User.builder()
                            .email(email)
                            .name(email.split("@")[0])
                            .isVip(false)
                            .registeredAt(java.time.Instant.now())
                            .build());
                });
    }

    public boolean isVipUser(String email) {
        return repository.findUserByEmail(email)
                .map(User::isVip)
                .orElse(false);
    }
}
