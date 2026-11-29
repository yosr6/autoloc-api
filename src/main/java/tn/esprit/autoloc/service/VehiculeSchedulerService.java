package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.repository.ReservationRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Service planifié chargé de remettre automatiquement les véhicules
 * à l'état {@link StatutVehicule#DISPONIBLE} et de clôturer les
 * réservations terminées.
 *
 * <p>Exécution : tous les jours à <strong>1h00 du matin</strong>.
 * Expression cron : {@code 0 0 1 * * *}
 * <ul>
 *   <li>Champ 1 — secondes  : 0</li>
 *   <li>Champ 2 — minutes   : 0</li>
 *   <li>Champ 3 — heures    : 1</li>
 *   <li>Champ 4 — jour mois : * (tous)</li>
 *   <li>Champ 5 — mois      : * (tous)</li>
 *   <li>Champ 6 — jour sem. : * (tous)</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final ReservationRepository reservationRepository;
    private final VehiculeRepository    vehiculeRepository;

    /**
     * Chaque nuit à 1h, parcourt les réservations CONFIRMEE dont la date
     * de fin est passée (≤ aujourd'hui) et pour chacune :
     * <ol>
     *   <li>Passe le statut de la réservation à {@link StatutReservation#TERMINEE}.</li>
     *   <li>Remet le véhicule associé à {@link StatutVehicule#DISPONIBLE}.</li>
     * </ol>
     */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void cloturerLocationsTerminees() {
        LocalDate aujourd_hui = LocalDate.now();

        List<Reservation> reservationsTerminees =
                reservationRepository.findReservationsTerminees(
                        aujourd_hui,
                        StatutReservation.CONFIRMEE
                );

        if (reservationsTerminees.isEmpty()) {
            log.info("[VehiculeScheduler] Aucune location à clôturer ce soir.");
            return;
        }

        log.info("[VehiculeScheduler] Clôture de {} location(s) terminée(s).",
                reservationsTerminees.size());

        for (Reservation reservation : reservationsTerminees) {

            // ── 1. Fermer la réservation ──────────────────────────────────
            reservation.setStatut(StatutReservation.TERMINEE);
            reservationRepository.save(reservation);

            log.info("  → Réservation #{} clôturée (dateFin : {}).",
                    reservation.getId(), reservation.getDateFin());

            // ── 2. Remettre le véhicule à DISPONIBLE ──────────────────────
            if (reservation.getVehicule() != null) {
                reservation.getVehicule().setStatut(StatutVehicule.DISPONIBLE);
                vehiculeRepository.save(reservation.getVehicule());

                log.info("  → Véhicule #{} ({}) remis à DISPONIBLE.",
                        reservation.getVehicule().getId(),
                        reservation.getVehicule().getImmatriculation());
            }
        }

        log.info("[VehiculeScheduler] Traitement terminé : {} réservation(s) clôturée(s).",
                reservationsTerminees.size());
    }
}
