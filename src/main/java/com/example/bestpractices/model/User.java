package com.example.bestpractices.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String email;
    private String name;
    private boolean isVip;
    private Instant registeredAt;
    @Builder.Default
    private List<String> orderIds = new ArrayList<>();
}