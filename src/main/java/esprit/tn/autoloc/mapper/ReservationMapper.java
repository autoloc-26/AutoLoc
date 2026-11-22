package esprit.tn.autoloc.mapper;

import esprit.tn.autoloc.Entities.Client;
import esprit.tn.autoloc.Entities.Reservation;
import esprit.tn.autoloc.Entities.Vehicule;
import esprit.tn.autoloc.dto.ReservationResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReservationMapper {

    private final ContratMapper contratMapper;

    public ReservationResponseDTO toResponseDTO(Reservation r) {
        Client c = r.getClient();
        Vehicule v = r.getVehicule();
        return new ReservationResponseDTO(
                r.getIdReservation(), r.getDateDebut(), r.getDateFin(), r.getStatut(),
                c != null ? c.getIdClient() : null,
                c != null ? c.getNom() : null,
                c != null ? c.getPrenom() : null,
                v != null ? v.getIdVehicule() : null,
                v != null ? v.getImmatriculation() : null,
                r.getContrat() != null ? contratMapper.toDTO(r.getContrat()) : null);
    }
}
