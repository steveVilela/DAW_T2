package com.cibertec.DAW1_T2_lezama_vilela.models;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReservaRequest {

    @NotNull(message = "La cantidad es obligatoria")
    private Integer cantidad;
}
