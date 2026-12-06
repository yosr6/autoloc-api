package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     * Retourne les réservations dont la date de fin est <= aujourd'hui
     * et dont le statut est encore CONFIRMEE (location en cours à clôturer).
     */
    @Query("SELECT r FROM Reservation r WHERE r.dateFin <= :today AND r.statut = :statut")
    List<Reservation> findReservationsTerminees(
            @Param("today") LocalDate today,
            @Param("statut") StatutReservation statut
    );

    /**
     * Récupère la liste des réservations d'un client donné pour un véhicule donné
     * dont la date de fin est comprise entre deux dates, ordonnée par date de fin décroissante.
     */
    List<Reservation> findByClientIdAndVehiculeIdAndDateFinBetweenOrderByDateFinDesc(
            Long clientId,
            Long vehiculeId,
            LocalDate dateDebut,
            LocalDate dateFin
    );
}
