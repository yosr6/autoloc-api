package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeService {

    private final VehiculeRepository vehiculeRepository;
    private final VehiculeMapper vehiculeMapper;

    public List<Vehicule> findAll() {
        return vehiculeRepository.findAll();
    }

    public Optional<Vehicule> findById(Long id) {
        return vehiculeRepository.findById(id);
    }

    public Vehicule save(Vehicule vehicule) {
        return vehiculeRepository.save(vehicule);
    }

    public Optional<Vehicule> update(Long id, Vehicule vehiculeDetails) {
        return vehiculeRepository.findById(id).map(existing -> {
            existing.setImmatriculation(vehiculeDetails.getImmatriculation());
            existing.setMarque(vehiculeDetails.getMarque());
            existing.setModele(vehiculeDetails.getModele());
            existing.setAnnee(vehiculeDetails.getAnnee());
            existing.setPrixJournalier(vehiculeDetails.getPrixJournalier());
            existing.setStatut(vehiculeDetails.getStatut());
            existing.setCategorie(vehiculeDetails.getCategorie());
            return vehiculeRepository.save(existing);
        });
    }

    public boolean deleteById(Long id) {
        if (vehiculeRepository.existsById(id)) {
            vehiculeRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Transactional(readOnly = true)
    public List<VehiculeDTO> findVehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin
    ) {
        return vehiculeRepository.findVehiculesDisponibles(ville, categorie, dateDebut, dateFin)
                .stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }
}
