package esprit.tn.autoloc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChiffreAffairesAgenceDTO {
    private String nomAgence;
    private String ville;
    private BigDecimal chiffreAffaires;
}
