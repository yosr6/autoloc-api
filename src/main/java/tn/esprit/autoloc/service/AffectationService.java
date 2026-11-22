package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.dto.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.*;

import java.time.LocalDate;

/**
 * Service d'affectation — regroupe les 5 opérations métier demandées.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AffectationService {

    private final ReservationRepository reservationRepository;
    private final ClientRepository      clientRepository;
    private final VehiculeRepository    vehiculeRepository;
    private final EquipementRepository  equipementRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final ContratRepository     contratRepository;

    private final ReservationMapper reservationMapper;
    private final VehiculeMapper    vehiculeMapper;
    private final ContratMapper     contratMapper;

    // ═══════════════════════════════════════════════════════════════
    // 1. Affecter une réservation à un client (par nom + prénom)
    // ═══════════════════════════════════════════════════════════════

    /**
     * Associe la réservation identifiée par {@code idReservation} au client
     * dont le nom et le prénom sont fournis.
     *
     * @param idReservation identifiant de la réservation
     * @param nom           nom du client
     * @param prenom        prénom du client
     * @return DTO complet de la réservation mise à jour
     */
    public ReservationResponseDTO affecterReservationAClient(Long idReservation,
                                                              String nom,
                                                              String prenom) {
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", idReservation));

        Client client = clientRepository.findByNomAndPrenom(nom, prenom)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client", "nom/prénom", nom + " " + prenom));

        reservation.setClient(client);
        Reservation saved = reservationRepository.save(reservation);
        return reservationMapper.toDto(saved);
    }

    // ═══════════════════════════════════════════════════════════════
    // 2. Affecter un équipement à un véhicule
    // ═══════════════════════════════════════════════════════════════

    /**
     * Ajoute l'équipement identifié par {@code idEquipement} à la liste des
     * équipements du véhicule identifié par {@code idVehicule}.
     *
     * @param idVehicule   identifiant du véhicule
     * @param idEquipement identifiant de l'équipement
     * @return DTO du véhicule mis à jour
     */
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", idVehicule));

        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Équipement", idEquipement));

        vehicule.getEquipements().add(equipement);
        Vehicule saved = vehiculeRepository.save(vehicule);
        return vehiculeMapper.toDto(saved);
    }

    // ═══════════════════════════════════════════════════════════════
    // 3. Affecter une maintenance à un véhicule (par immatriculation)
    // ═══════════════════════════════════════════════════════════════

    /**
     * Crée une entrée de maintenance et l'associe au véhicule identifié
     * par son immatriculation. Le statut du véhicule passe en EN_MAINTENANCE.
     *
     * @param description    description de la maintenance
     * @param immatriculation immatriculation du véhicule concerné
     * @return DTO du véhicule mis à jour
     */
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Véhicule", "immatriculation", immatriculation));

        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description);
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setVehicule(vehicule);

        maintenanceRepository.save(maintenance);

        vehicule.setStatut(StatutVehicule.EN_MAINTENANCE);
        Vehicule saved = vehiculeRepository.save(vehicule);
        return vehiculeMapper.toDto(saved);
    }

    // ═══════════════════════════════════════════════════════════════
    // 4. Affecter un contrat à la dernière réservation confirmée
    //    (ou créer un contrat standalone lié à la dernière réservation)
    // ═══════════════════════════════════════════════════════════════

    /**
     * Crée un contrat avec les dates fournies et l'associe à la réservation
     * dont l'identifiant correspond à la dernière insérée (use-case simplifié :
     * la réservation cible est la plus récemment créée sans contrat).
     * <p>
     * Le montant total est calculé automatiquement à partir du prix journalier
     * du véhicule et de la durée du contrat.
     *
     * @param dateSignature date de signature du contrat
     * @param dateDebut     date de début de location
     * @param dateFin       date de fin de location
     * @return DTO du contrat créé
     */
    public ContratDTO affecterContratAReservation(LocalDate dateSignature,
                                                   LocalDate dateDebut,
                                                   LocalDate dateFin) {
        // Récupère la dernière réservation sans contrat
        Reservation reservation = reservationRepository.findAll()
                .stream()
                .filter(r -> r.getContrat() == null)
                .reduce((first, second) -> second)   // la plus récente (order by id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune réservation sans contrat disponible"));

        double montant = 0.0;
        if (reservation.getVehicule() != null
                && reservation.getVehicule().getPrixJournalier() != null
                && dateDebut != null && dateFin != null) {
            long jours = dateDebut.until(dateFin, java.time.temporal.ChronoUnit.DAYS);
            montant = jours * reservation.getVehicule().getPrixJournalier();
        }

        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setDateDebut(dateDebut);
        contrat.setDateFin(dateFin);
        contrat.setMontantTotal(montant);
        contrat.setReservation(reservation);

        Contrat saved = contratRepository.save(contrat);
        return contratMapper.toDto(saved);
    }

    // ═══════════════════════════════════════════════════════════════
    // 5. Créer une réservation ET son contrat associé en une transaction
    // ═══════════════════════════════════════════════════════════════

    /**
     * Crée une réservation et son contrat associé en une seule opération atomique.
     * Le montant total du contrat est calculé automatiquement si le véhicule a
     * un prix journalier et que les dates sont renseignées.
     *
     * @param requestDTO données consolidées (réservation + contrat)
     * @return DTO complet de la réservation avec son contrat
     */
    public ReservationResponseDTO creerReservationEtContratAssocie(
            ReservationWithContratRequestDTO requestDTO) {

        // ── Validation des entités liées ──
        Vehicule vehicule = vehiculeRepository.findById(requestDTO.getVehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Véhicule", requestDTO.getVehiculeId()));

        Client client = clientRepository.findById(requestDTO.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client", requestDTO.getClientId()));

        // ── Création de la réservation ──
        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.getDateDebut());
        reservation.setDateFin(requestDTO.getDateFin());
        reservation.setStatut(requestDTO.getStatut() != null
                ? requestDTO.getStatut() : StatutReservation.EN_ATTENTE);
        reservation.setVehicule(vehicule);
        reservation.setClient(client);

        Reservation savedReservation = reservationRepository.save(reservation);

        // ── Calcul automatique du montant ──
        double montant = 0.0;
        if (vehicule.getPrixJournalier() != null
                && requestDTO.getDateDebut() != null
                && requestDTO.getDateFin() != null) {
            long jours = requestDTO.getDateDebut()
                    .until(requestDTO.getDateFin(), java.time.temporal.ChronoUnit.DAYS);
            montant = jours * vehicule.getPrixJournalier();
        }
        if (requestDTO.getMontantTotal() != null) {
            montant = requestDTO.getMontantTotal(); // override manuel si fourni
        }

        // ── Création du contrat lié ──
        Contrat contrat = new Contrat();
        contrat.setDateSignature(requestDTO.getDateSignature() != null
                ? requestDTO.getDateSignature() : LocalDate.now());
        contrat.setDateDebut(requestDTO.getDateDebut());
        contrat.setDateFin(requestDTO.getDateFin());
        contrat.setMontantTotal(montant);
        contrat.setReservation(savedReservation);

        contratRepository.save(contrat);

        // Recharge la réservation pour avoir le contrat dans le graphe
        Reservation withContrat = reservationRepository.findById(savedReservation.getId())
                .orElseThrow();

        return reservationMapper.toDto(withContrat);
    }
}
