package tn.iit.milestone.dto;

import java.time.LocalDateTime;

public record AvancementDto(Long id, int pourcentage, String travaux, String difficultes, LocalDateTime declareLe) {
}
