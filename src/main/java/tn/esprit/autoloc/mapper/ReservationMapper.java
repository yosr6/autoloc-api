package tn.esprit.autoloc.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ReservationResponseDTO;

@Component
@RequiredArgsConstructor
public class ReservationMapper {

    private final ClientDTOMapper clientDTOMapper;
    private final VehiculeMapper vehiculeMapper;
    private final ContratMapper contratMapper;

    public ReservationResponseDTO toDto(Reservation reservation) {
        if (reservation == null) return null;
        return ReservationResponseDTO.builder()
                .id(reservation.getId())
                .dateDebut(reservation.getDateDebut())
                .dateFin(reservation.getDateFin())
                .statut(reservation.getStatut())
                .client(clientDTOMapper.toDto(reservation.getClient()))
                .vehicule(vehiculeMapper.toDto(reservation.getVehicule()))
                .contrat(contratMapper.toDto(reservation.getContrat()))
                .build();
    }
}
