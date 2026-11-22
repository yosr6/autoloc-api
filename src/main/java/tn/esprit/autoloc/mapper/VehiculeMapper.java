package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.EquipementDTO;
import tn.esprit.autoloc.dto.VehiculeDTO;

import java.util.stream.Collectors;

@Component
public class VehiculeMapper {

    public VehiculeDTO toDto(Vehicule vehicule) {
        if (vehicule == null) return null;
        return VehiculeDTO.builder()
                .id(vehicule.getId())
                .immatriculation(vehicule.getImmatriculation())
                .marque(vehicule.getMarque())
                .modele(vehicule.getModele())
                .annee(vehicule.getAnnee())
                .prixJournalier(vehicule.getPrixJournalier())
                .statut(vehicule.getStatut())
                .categorie(vehicule.getCategorie())
                .equipements(
                        vehicule.getEquipements() == null ? null :
                        vehicule.getEquipements().stream()
                                .map(this::equipementToDto)
                                .collect(Collectors.toSet())
                )
                .build();
    }

    private EquipementDTO equipementToDto(Equipement e) {
        if (e == null) return null;
        return EquipementDTO.builder()
                .id(e.getId())
                .nom(e.getNom())
                .description(e.getDescription())
                .prixLocation(e.getPrixLocation())
                .build();
    }
}
