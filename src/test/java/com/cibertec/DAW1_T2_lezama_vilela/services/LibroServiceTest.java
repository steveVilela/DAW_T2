package com.cibertec.DAW1_T2_lezama_vilela.services;

import com.cibertec.DAW1_T2_lezama_vilela.models.*;
import com.cibertec.DAW1_T2_lezama_vilela.repositories.ILibroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibroServiceTest {

    @Mock
    private ILibroRepository iLibroRepository;

    @InjectMocks
    private LibroService libroService;

    private LibroEntity libroEntity;
    private LibroRequest libroRequest;

    @BeforeEach
    void setUp() {
        libroEntity = LibroEntity.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();

        libroRequest = LibroRequest.builder()
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();
    }

    @Test
    void crearLibro_Exito() {
        when(iLibroRepository.existsByIsbn("9780132350884")).thenReturn(false);
        when(iLibroRepository.save(any(LibroEntity.class))).thenReturn(libroEntity);

        LibroResponse res = libroService.crearLibro(libroRequest);
        assertEquals(1L, res.getId());
        assertEquals("Clean Code", res.getTitulo());
    }

    @Test
    void crearLibro_IsbnDuplicado_Lanza409() {
        when(iLibroRepository.existsByIsbn("9780132350884")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.crearLibro(libroRequest));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void listarLibros_RetornaLista() {
        when(iLibroRepository.findAll()).thenReturn(List.of(libroEntity));

        List<LibroResponse> lista = libroService.listarLibros();
        assertEquals(1, lista.size());
    }

    @Test
    void buscarLibro_CuandoExiste() {
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(libroEntity));

        LibroResponse res = libroService.buscarLibro(1L);
        assertEquals("9780132350884", res.getIsbn());
    }

    @Test
    void buscarLibro_CuandoNoExiste_Lanza404() {
        when(iLibroRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.buscarLibro(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void actualizarLibro_Exito() {
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(libroEntity));
        when(iLibroRepository.existsByIsbnAndIdNot("9780132350884", 1L)).thenReturn(false);
        when(iLibroRepository.save(any(LibroEntity.class))).thenReturn(libroEntity);

        LibroResponse res = libroService.actualizarLibro(1L, libroRequest);
        assertEquals("Clean Code", res.getTitulo());
    }

    @Test
    void actualizarLibro_IsbnEnOtroLibro_Lanza409() {
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(libroEntity));
        when(iLibroRepository.existsByIsbnAndIdNot("9780132350884", 1L)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.actualizarLibro(1L, libroRequest));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void eliminarLibro_Exito() {
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(libroEntity));

        libroService.eliminarLibro(1L);
        verify(iLibroRepository, times(1)).delete(libroEntity);
    }

    @Test
    void reservarLibro_Exito() {
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(libroEntity));
        when(iLibroRepository.save(any(LibroEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        LibroResponse res = libroService.reservarLibro(1L, new ReservaRequest(3));
        assertEquals(7, res.getStock());
    }

    @Test
    void reservarLibro_CantidadNegativa_Lanza400() {
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(libroEntity));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.reservarLibro(1L, new ReservaRequest(-5)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void reservarLibro_SinStock_Lanza409() {
        libroEntity.setStock(0);
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(libroEntity));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.reservarLibro(1L, new ReservaRequest(1)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void reservarLibro_StockInsuficiente_Lanza422() {
        when(iLibroRepository.findById(1L)).thenReturn(Optional.of(libroEntity));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> libroService.reservarLibro(1L, new ReservaRequest(100)));
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, ex.getStatusCode());
    }
}