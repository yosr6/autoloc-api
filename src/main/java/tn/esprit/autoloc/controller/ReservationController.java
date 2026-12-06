package tn.esprit.autoloc.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.service.ReservationService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Réservation", description = "API de consultation des réservations")
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping("/recherche")
    @Operation(
        summary = "Lister les réservations d'un client pour un véhicule entre deux dates de fin",
        description = "Retourne les réservations d'un client donné pour un véhicule donné dont la date de fin " +
                      "est comprise entre dateDebut et dateFin (inclus), triées par date de fin décroissante."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste des réservations récupérée avec succès",
            content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = ReservationResponseDTO.class))))
    })
    public ResponseEntity<List<ReservationResponseDTO>> getByClientAndVehiculeAndDateFinBetween(
            @Parameter(description = "ID du client", required = true, example = "1")
            @RequestParam Long clientId,

            @Parameter(description = "ID du véhicule", required = true, example = "1")
            @RequestParam Long vehiculeId,

            @Parameter(description = "Date de début de l'intervalle (YYYY-MM-DD)", required = true, example = "2026-01-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,

            @Parameter(description = "Date de fin de l'intervalle (YYYY-MM-DD)", required = true, example = "2026-12-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin
    ) {
        return ResponseEntity.ok(
                reservationService.findByClientAndVehiculeAndDateFinBetween(
                        clientId, vehiculeId, dateDebut, dateFin
                )
        );
    }
}
