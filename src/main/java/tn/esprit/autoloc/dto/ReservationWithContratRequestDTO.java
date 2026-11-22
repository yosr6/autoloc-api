package tn.esprit.autoloc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;

/**
 * DTO de requête pour créer une réservation avec son contrat associé en une seule opération.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationWithContratRequestDTO {
    // ── Données Réservation ──
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutReservation statut;
    private Long vehiculeId;
    private Long clientId;

    // ── Données Contrat ──
    private LocalDate dateSignature;
    private Double montantTotal;
}
