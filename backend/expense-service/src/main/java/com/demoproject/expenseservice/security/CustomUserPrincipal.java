package com.demoproject.expenseservice.security;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.util.Set;

@Getter
@AllArgsConstructor
@ToString
public class CustomUserPrincipal {
    private Long userId;
    private String username;
    private Set<String> roles;
}

