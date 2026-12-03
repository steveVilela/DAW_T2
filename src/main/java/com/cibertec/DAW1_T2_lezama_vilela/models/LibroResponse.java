package com.cibertec.DAW1_T2_lezama_vilela.models;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LibroResponse {
    private Long id;
    private String titulo;
    private String autor;
    private String isbn;
    private Integer stock;
}