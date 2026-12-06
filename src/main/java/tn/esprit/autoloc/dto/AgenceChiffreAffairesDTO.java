package tn.esprit.autoloc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgenceChiffreAffairesDTO {
    private Long agenceId;
    private String agenceNom;
    private Double chiffreAffaires;
}
