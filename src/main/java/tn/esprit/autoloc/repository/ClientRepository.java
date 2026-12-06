package tn.esprit.autoloc.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.ClientTopReservationsDTO;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByNomAndPrenom(String nom, String prenom);

    /**
     * Retourne le top des clients classés par nombre de réservations décroissant.
     */
    @Query("""
        SELECT new tn.esprit.autoloc.dto.ClientTopReservationsDTO(
            c.id,
            c.nom,
            c.prenom,
            c.email,
            COUNT(r)
        )
        FROM Client c
        LEFT JOIN c.reservations r
        GROUP BY c.id, c.nom, c.prenom, c.email
        ORDER BY COUNT(r) DESC
        """)
    List<ClientTopReservationsDTO> findTopClientsByReservations(Pageable pageable);
}
