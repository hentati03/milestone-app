package tn.iit.milestone.dto;

import jakarta.validation.constraints.Size;

public record ValidationRequete(@Size(max = 1000) String commentaire) {
}
