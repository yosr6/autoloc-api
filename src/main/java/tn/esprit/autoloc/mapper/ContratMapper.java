package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.dto.ContratDTO;

@Component
public class ContratMapper {

    public ContratDTO toDto(Contrat contrat) {
        if (contrat == null) return null;
        return ContratDTO.builder()
                .id(contrat.getId())
                .dateSignature(contrat.getDateSignature())
                .dateDebut(contrat.getDateDebut())
                .dateFin(contrat.getDateFin())
                .montantTotal(contrat.getMontantTotal())
                .reservationId(contrat.getReservation() != null ? contrat.getReservation().getId() : null)
                .build();
    }
}
