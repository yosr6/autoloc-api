package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.dto.AgenceChiffreAffairesDTO;

import java.util.List;

@Repository
public interface AgenceRepository extends JpaRepository<Agence, Long> {

    /**
     * Récupère la liste distincte des agences ayant au moins un contrat
     * dont le montant total est strictement supérieur au montant fourni.
     */
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(Double montant);

    /**
     * Calcule le chiffre d'affaires (somme des montants de contrats) par agence.
     */
    @Query("""
        SELECT new tn.esprit.autoloc.dto.AgenceChiffreAffairesDTO(
            a.id,
            a.nom,
            COALESCE(SUM(c.montantTotal), 0.0)
        )
        FROM Agence a
        LEFT JOIN a.vehicules v
        LEFT JOIN v.reservations r
        LEFT JOIN r.contrat c
        GROUP BY a.id, a.nom
        ORDER BY COALESCE(SUM(c.montantTotal), 0.0) DESC
        """)
    List<AgenceChiffreAffairesDTO> findChiffreAffairesParAgence();
}
