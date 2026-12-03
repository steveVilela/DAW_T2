package com.cibertec.DAW1_T2_lezama_vilela.controllers;

import com.cibertec.DAW1_T2_lezama_vilela.models.LibroRequest;
import com.cibertec.DAW1_T2_lezama_vilela.models.LibroResponse;
import com.cibertec.DAW1_T2_lezama_vilela.models.ReservaRequest;
import com.cibertec.DAW1_T2_lezama_vilela.services.ILibroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {

    private final ILibroService iLibroService;

    @PostMapping
    public ResponseEntity<LibroResponse> crearLibro(@Valid @RequestBody LibroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(iLibroService.crearLibro(request));
    }

    @GetMapping
    public ResponseEntity<List<LibroResponse>> listarLibros() {
        return ResponseEntity.ok(iLibroService.listarLibros());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LibroResponse> buscarLibro(@PathVariable Long id) {
        return ResponseEntity.ok(iLibroService.buscarLibro(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LibroResponse> actualizarLibro(@PathVariable Long id, @Valid @RequestBody LibroRequest request) {
        return ResponseEntity.ok(iLibroService.actualizarLibro(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarLibro(@PathVariable Long id) {
        iLibroService.eliminarLibro(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reservas")
    public ResponseEntity<LibroResponse> reservarLibro(@PathVariable Long id, @Valid @RequestBody ReservaRequest request) {
        return ResponseEntity.ok(iLibroService.reservarLibro(id, request));
    }
}