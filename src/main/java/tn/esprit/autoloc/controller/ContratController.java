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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.service.ContratService;

import java.util.List;

@RestController
@RequestMapping("/api/contrats")
@RequiredArgsConstructor
@Tag(name = "Contrat", description = "API de consultation des contrats")
public class ContratController {

    private final ContratService contratService;

    @GetMapping("/client")
    @Operation(
        summary = "Lister les contrats d'un client par nom et prénom",
        description = "Retourne la liste des contrats associés aux réservations d'un client identifié par son nom et son prénom."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste des contrats récupérée avec succès",
            content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = ContratDTO.class))))
    })
    public ResponseEntity<List<ContratDTO>> getByClientNomAndPrenom(
            @Parameter(description = "Nom du client", required = true, example = "Ben Ali")
            @RequestParam String nom,

            @Parameter(description = "Prénom du client", required = true, example = "Ahmed")
            @RequestParam String prenom
    ) {
        return ResponseEntity.ok(contratService.findByClientNomAndPrenom(nom, prenom));
    }

    @GetMapping("/echeance")
    @Operation(
        summary = "Lister les contrats arrivant à échéance sous N heures",
        description = "Retourne les contrats dont la date de fin est comprise entre aujourd'hui et la date limite calculée dans N heures."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste des contrats à échéance récupérée avec succès",
            content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = ContratDTO.class))))
    })
    public ResponseEntity<List<ContratDTO>> getContratsArrivantAEcheance(
            @Parameter(description = "Nombre d'heures avant échéance", required = true, example = "48")
            @RequestParam long heures
    ) {
        return ResponseEntity.ok(contratService.findContratsArrivantAEcheanceSousNHours(heures));
    }
}
