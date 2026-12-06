package tn.esprit.autoloc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientTopReservationsDTO {
    private Long clientId;
    private String nom;
    private String prenom;
    private String email;
    private Long nombreReservations;
}
