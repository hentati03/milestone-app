package tn.iit.milestone.dto;

import java.time.LocalDateTime;
import tn.iit.milestone.domain.TypeObservation;

public record ObservationDto(Long id, TypeObservation type, String contenu, String auteur, LocalDateTime creeeLe) {
}
