package com.cibertec.DAW1_T2_lezama_vilela.services;

import com.cibertec.DAW1_T2_lezama_vilela.models.LibroRequest;
import com.cibertec.DAW1_T2_lezama_vilela.models.LibroResponse;
import com.cibertec.DAW1_T2_lezama_vilela.models.ReservaRequest;

import java.util.List;

public interface ILibroService {
    LibroResponse crearLibro(LibroRequest request);
    List<LibroResponse> listarLibros();
    LibroResponse buscarLibro(Long id);
    LibroResponse actualizarLibro(Long id, LibroRequest request);
    void eliminarLibro(Long id);
    LibroResponse reservarLibro(Long id, ReservaRequest request);
}