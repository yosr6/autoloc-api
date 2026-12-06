package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.ReservationRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;

    public List<ReservationResponseDTO> findByClientAndVehiculeAndDateFinBetween(
            Long clientId,
            Long vehiculeId,
            LocalDate dateDebut,
            LocalDate dateFin
    ) {
        return reservationRepository
                .findByClientIdAndVehiculeIdAndDateFinBetweenOrderByDateFinDesc(
                        clientId, vehiculeId, dateDebut, dateFin
                )
                .stream()
                .map(reservationMapper::toDto)
                .toList();
    }
}
