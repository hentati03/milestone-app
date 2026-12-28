package tn.iit.milestone.dto;

import java.time.LocalDateTime;

public record LivrableDto(Long id, String titre, String url, String description, LocalDateTime deposeLe) {
}
