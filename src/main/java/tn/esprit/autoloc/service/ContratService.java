package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.ContratRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContratService {

    private final ContratRepository contratRepository;
    private final ContratMapper contratMapper;

    public List<ContratDTO> findByClientNomAndPrenom(String nom, String prenom) {
        return contratRepository.findByReservationClientNomAndReservationClientPrenom(nom, prenom)
                .stream()
                .map(contratMapper::toDto)
                .toList();
    }

    public List<ContratDTO> findContratsArrivantAEcheanceSousNHours(long heures) {
        LocalDate today = LocalDate.now();
        LocalDate limit = LocalDateTime.now().plusHours(heures).toLocalDate();
        return contratRepository.findContratsArrivantAEcheance(today, limit)
                .stream()
                .map(contratMapper::toDto)
                .toList();
    }
}
