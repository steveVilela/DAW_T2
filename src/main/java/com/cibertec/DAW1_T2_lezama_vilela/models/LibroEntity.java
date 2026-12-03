package com.cibertec.DAW1_T2_lezama_vilela.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "libros")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LibroEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 100)
    private String autor;

    @Column(nullable = false, unique = true, length = 13)
    private String isbn;

    @Column(nullable = false)
    private Integer stock;
}