package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.ContratRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Service planifié chargé de surveiller les contrats arrivant à échéance.
 *
 * <p>Exécution : tous les jours de la semaine (lundi–dimanche) à <strong>7h00</strong>.
 * Expression cron : {@code 0 0 7 * * *}
 * <ul>
 *   <li>Champ 1 — secondes  : 0</li>
 *   <li>Champ 2 — minutes   : 0</li>
 *   <li>Champ 3 — heures    : 7</li>
 *   <li>Champ 4 — jour mois : * (tous)</li>
 *   <li>Champ 5 — mois      : * (tous)</li>
 *   <li>Champ 6 — jour sem. : * (tous)</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private final ContratRepository contratRepository;

    /**
     * Identifie chaque matin à 7h les contrats dont la date de fin
     * tombe dans les prochaines 48 heures (aujourd'hui ou demain).
     *
     * <p>En production, ce point d'extension peut déclencher :
     * <ul>
     *   <li>l'envoi d'une notification e-mail / SMS au client</li>
     *   <li>une alerte interne pour l'agence</li>
     *   <li>un marquage dans la base (ex. {@code alerteEnvoyee = true})</li>
     * </ul>
     */
    @Scheduled(cron = "0 0 7 * * *")
    @Transactional(readOnly = true)
    public void verifierContratsProchesEcheance() {
        LocalDate aujourd_hui = LocalDate.now();
        LocalDate limite48h   = aujourd_hui.plusDays(2); // J+2 → fenêtre 48 h

        List<Contrat> contratsAEcheance =
                contratRepository.findContratsArrivantAEcheance(aujourd_hui, limite48h);

        if (contratsAEcheance.isEmpty()) {
            log.info("[ContratScheduler] Aucun contrat arrivant à échéance dans les 48h.");
            return;
        }

        log.warn("[ContratScheduler] {} contrat(s) arrivent à échéance dans les 48h :",
                contratsAEcheance.size());

        for (Contrat contrat : contratsAEcheance) {
            log.warn(
                "  → Contrat #{} | Réservation #{} | Échéance : {} | Montant : {} TND",
                contrat.getId(),
                contrat.getReservation() != null ? contrat.getReservation().getId() : "N/A",
                contrat.getDateFin(),
                contrat.getMontantTotal()
            );
            // TODO : injecter un service de notification pour alerter le client
        }
    }
}
