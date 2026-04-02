package com.ecommerce;

import lombok.*;

import java.util.List;

// ── Auth Response ──────────────────────────────────────────
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AuthResponse {
    private String accessToken;
    private String tokenType = "Bearer";
    private Long userId;
    private String username;
    private String email;
    private List<String> roles;
}