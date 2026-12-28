package tn.iit.milestone.dto;

import jakarta.validation.constraints.Size;

public record SoumissionRequete(@Size(max = 1000) String message) {
}
