package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Agence;

import java.util.List;

@Repository
public interface AgenceRepository extends JpaRepository<Agence, Long> {

    /**
     * Récupère la liste distincte des agences ayant au moins un contrat
     * dont le montant total est strictement supérieur au montant fourni.
     */
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(Double montant);
}
