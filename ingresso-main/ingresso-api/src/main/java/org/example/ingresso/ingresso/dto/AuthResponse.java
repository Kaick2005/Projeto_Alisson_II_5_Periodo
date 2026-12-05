package org.example.ingresso.ingresso.dto;

import java.util.Set;

public record AuthResponse(String token, Set<String> perfis) {
}
