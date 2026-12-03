package com.cibertec.DAW1_T2_lezama_vilela.services;

import com.cibertec.DAW1_T2_lezama_vilela.models.*;
import com.cibertec.DAW1_T2_lezama_vilela.repositories.ILibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroService implements ILibroService {

    private final ILibroRepository iLibroRepository;

    @Override
    public LibroResponse crearLibro(LibroRequest request) {
        if (iLibroRepository.existsByIsbn(request.getIsbn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El ISBN ya existe");
        }
        LibroEntity entity = LibroEntity.builder()
                .titulo(request.getTitulo())
                .autor(request.getAutor())
                .isbn(request.getIsbn())
                .stock(request.getStock())
                .build();

        return toResponse(iLibroRepository.save(entity));
    }

    @Override
    public List<LibroResponse> listarLibros() {
        return iLibroRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public LibroResponse buscarLibro(Long id) {
        LibroEntity entity = iLibroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"));
        return toResponse(entity);
    }

    @Override
    public LibroResponse actualizarLibro(Long id, LibroRequest request) {
        LibroEntity entity = iLibroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"));

        if (iLibroRepository.existsByIsbnAndIdNot(request.getIsbn(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ISBN perteneciente a otro libro");
        }

        entity.setTitulo(request.getTitulo());
        entity.setAutor(request.getAutor());
        entity.setIsbn(request.getIsbn());
        entity.setStock(request.getStock());

        return toResponse(iLibroRepository.save(entity));
    }

    @Override
    public void eliminarLibro(Long id) {
        LibroEntity entity = iLibroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"));
        iLibroRepository.delete(entity);
    }

    @Override
    public LibroResponse reservarLibro(Long id, ReservaRequest request) {
        LibroEntity entity = iLibroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"));

        if (request.getCantidad() == null || request.getCantidad() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad solicitada debe ser mayor que cero");
        }
        if (entity.getStock() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No existe stock disponible");
        }
        if (request.getCantidad() > entity.getStock()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Stock insuficiente para la reserva");
        }

        entity.setStock(entity.getStock() - request.getCantidad());
        return toResponse(iLibroRepository.save(entity));
    }

    private LibroResponse toResponse(LibroEntity entity) {
        return LibroResponse.builder()
                .id(entity.getId())
                .titulo(entity.getTitulo())
                .autor(entity.getAutor())
                .isbn(entity.getIsbn())
                .stock(entity.getStock())
                .build();
    }
}