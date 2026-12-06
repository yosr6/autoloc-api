package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Contrat;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ContratRepository extends JpaRepository<Contrat, Long> {

    /**
     * Retourne les contrats dont la date de fin est comprise entre
     * aujourd'hui (inclus) et la date limite (inclus).
     * Utilisé par le scheduler pour détecter les échéances à venir.
     */
    @Query("SELECT c FROM Contrat c WHERE c.dateFin BETWEEN :today AND :limit")
    List<Contrat> findContratsArrivantAEcheance(
            @Param("today") LocalDate today,
            @Param("limit") LocalDate limit
    );

    /**
     * Récupère la liste des contrats d'un client par son nom et son prénom.
     */
    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);
}
