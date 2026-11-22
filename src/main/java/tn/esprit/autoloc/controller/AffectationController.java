package tn.esprit.autoloc.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.*;
import tn.esprit.autoloc.service.AffectationService;

import java.time.LocalDate;

/**
 * Contrôleur REST dédié aux 5 services d'affectation.
 * <p>
 * Principe : le contrôleur ne contient aucune logique métier ;
 * il délègue entièrement à {@link AffectationService}.
 */
@RestController
@RequestMapping("/api/affectations")
@RequiredArgsConstructor
@Tag(name = "Affectations", description = "Services d'affectation — 5 opérations métier")
public class AffectationController {

    private final AffectationService affectationService;

    // ─────────────────────────────────────────────────────────────────────────
    // 1. Affecter une réservation à un client
    // ─────────────────────────────────────────────────────────────────────────

    @PutMapping("/reservations/{idReservation}/client")
    @Operation(
        summary = "Affecter une réservation à un client",
        description = "Associe la réservation identifiée par son ID au client trouvé par nom et prénom."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Réservation affectée avec succès",
            content = @Content(schema = @Schema(implementation = ReservationResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Réservation ou client introuvable", content = @Content)
    })
    public ResponseEntity<ReservationResponseDTO> affecterReservationAClient(
            @Parameter(description = "ID de la réservation", required = true)
            @PathVariable Long idReservation,

            @Parameter(description = "Nom du client", required = true)
            @RequestParam String nom,

            @Parameter(description = "Prénom du client", required = true)
            @RequestParam String prenom
    ) {
        return ResponseEntity.ok(
                affectationService.affecterReservationAClient(idReservation, nom, prenom)
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2. Affecter un équipement à un véhicule
    // ─────────────────────────────────────────────────────────────────────────

    @PutMapping("/vehicules/{idVehicule}/equipements/{idEquipement}")
    @Operation(
        summary = "Affecter un équipement à un véhicule",
        description = "Ajoute l'équipement spécifié à la liste d'équipements du véhicule."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Équipement affecté avec succès",
            content = @Content(schema = @Schema(implementation = VehiculeDTO.class))),
        @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable", content = @Content)
    })
    public ResponseEntity<VehiculeDTO> affecterVehiculeAEquipement(
            @Parameter(description = "ID du véhicule", required = true)
            @PathVariable Long idVehicule,

            @Parameter(description = "ID de l'équipement", required = true)
            @PathVariable Long idEquipement
    ) {
        return ResponseEntity.ok(
                affectationService.affecterVehiculeAEquipement(idVehicule, idEquipement)
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3. Affecter une maintenance à un véhicule
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/vehicules/{immatriculation}/maintenances")
    @Operation(
        summary = "Affecter une maintenance à un véhicule",
        description = "Crée une maintenance et l'associe au véhicule identifié par son immatriculation. " +
                      "Le statut du véhicule passe automatiquement à EN_MAINTENANCE."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Maintenance créée et affectée avec succès",
            content = @Content(schema = @Schema(implementation = VehiculeDTO.class))),
        @ApiResponse(responseCode = "404", description = "Véhicule introuvable", content = @Content)
    })
    public ResponseEntity<VehiculeDTO> affecterMaintenanceAvehicule(
            @Parameter(description = "Immatriculation du véhicule", required = true)
            @PathVariable String immatriculation,

            @Parameter(description = "Description de la maintenance", required = true)
            @RequestParam String description
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                affectationService.affecterMaintenanceAvehicule(description, immatriculation)
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4. Affecter un contrat à une réservation
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/contrats")
    @Operation(
        summary = "Affecter un contrat à la prochaine réservation sans contrat",
        description = "Crée un contrat avec les dates fournies et l'associe à la première réservation " +
                      "confirmée ne possédant pas encore de contrat."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Contrat créé et affecté avec succès",
            content = @Content(schema = @Schema(implementation = ContratDTO.class))),
        @ApiResponse(responseCode = "404", description = "Aucune réservation sans contrat disponible", content = @Content)
    })
    public ResponseEntity<ContratDTO> affecterContratAReservation(
            @Parameter(description = "Date de signature (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,

            @Parameter(description = "Date de début (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,

            @Parameter(description = "Date de fin (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                affectationService.affecterContratAReservation(dateSignature, dateDebut, dateFin)
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 5. Créer une réservation et son contrat associé
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/reservations/avec-contrat")
    @Operation(
        summary = "Créer une réservation avec son contrat associé",
        description = "Crée simultanément une réservation et son contrat en une seule opération atomique. " +
                      "Le montant total est calculé automatiquement si non fourni."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Réservation et contrat créés avec succès",
            content = @Content(schema = @Schema(implementation = ReservationResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Véhicule ou client introuvable", content = @Content),
        @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    })
    public ResponseEntity<ReservationResponseDTO> creerReservationEtContratAssocie(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Données consolidées réservation + contrat", required = true,
                content = @Content(schema = @Schema(implementation = ReservationWithContratRequestDTO.class))
            )
            @RequestBody ReservationWithContratRequestDTO requestDTO
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                affectationService.creerReservationEtContratAssocie(requestDTO)
        );
    }
}
