package esprit.tn.autoloc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TopClientDTO {
    private String nom;
    private String prenom;
    private String email;
    private Long nombreReservations;
}
