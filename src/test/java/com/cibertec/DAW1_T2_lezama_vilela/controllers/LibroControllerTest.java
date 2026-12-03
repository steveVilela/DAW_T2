package com.cibertec.DAW1_T2_lezama_vilela.controllers;

import com.cibertec.DAW1_T2_lezama_vilela.models.*;
import com.cibertec.DAW1_T2_lezama_vilela.services.ILibroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LibroController.class)
class LibroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ILibroService iLibroService;

    @Autowired
    private ObjectMapper objectMapper;

    private LibroResponse libroResponse;
    private LibroRequest libroRequest;

    @BeforeEach
    void setUp() {
        libroResponse = LibroResponse.builder()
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
    void crearLibro_201() throws Exception {
        when(iLibroService.crearLibro(any(LibroRequest.class))).thenReturn(libroResponse);

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(libroRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void crearLibro_DatosInvalidos_400() throws Exception {
        LibroRequest invalido = new LibroRequest("", "", "123", -1);

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void listarLibros_200() throws Exception {
        when(iLibroService.listarLibros()).thenReturn(List.of(libroResponse));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Clean Code"));
    }

    @Test
    void buscarLibro_200() throws Exception {
        when(iLibroService.buscarLibro(1L)).thenReturn(libroResponse);

        mockMvc.perform(get("/api/libros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("9780132350884"));
    }

    @Test
    void buscarLibro_404() throws Exception {
        when(iLibroService.buscarLibro(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"));

        mockMvc.perform(get("/api/libros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void actualizarLibro_200() throws Exception {
        when(iLibroService.actualizarLibro(eq(1L), any(LibroRequest.class))).thenReturn(libroResponse);

        mockMvc.perform(put("/api/libros/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(libroRequest)))
                .andExpect(status().isOk());
    }

    @Test
    void eliminarLibro_204() throws Exception {
        doNothing().when(iLibroService).eliminarLibro(1L);

        mockMvc.perform(delete("/api/libros/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void reservarLibro_200() throws Exception {
        libroResponse.setStock(7);
        when(iLibroService.reservarLibro(eq(1L), any(ReservaRequest.class))).thenReturn(libroResponse);

        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ReservaRequest(3))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(7));
    }
}