package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.ClientDto;

@Component
public class ClientDTOMapper {

    public ClientDto toDto(Client client) {
        if (client == null) return null;
        return ClientDto.builder()
                .id(client.getId())
                .nom(client.getNom())
                .prenom(client.getPrenom())
                .email(client.getEmail())
                .telephone(client.getTelephone())
                .numeroPermis(client.getNumeroPermis())
                .build();
    }
}
