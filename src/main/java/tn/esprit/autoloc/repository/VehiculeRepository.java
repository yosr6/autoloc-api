package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {
    Optional<Vehicule> findByImmatriculation(String immatriculation);

    /**
     * Retourne les véhicules disponibles pour une ville (adresse de l'agence),
     * une catégorie et une période données, en excluant ceux ayant une réservation chevauchante.
     */
    @Query("""
        SELECT v FROM Vehicule v
        WHERE LOWER(v.agence.adresse) LIKE LOWER(CONCAT('%', :ville, '%'))
          AND v.categorie = :categorie
          AND v.statut = tn.esprit.autoloc.domain.StatutVehicule.DISPONIBLE
          AND NOT EXISTS (
              SELECT r FROM Reservation r
              WHERE r.vehicule = v
                AND r.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE
                AND r.dateDebut <= :dateFin
                AND r.dateFin >= :dateDebut
          )
        """)
    List<Vehicule> findVehiculesDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin
    );
}
