package com.biblioteca.service;

import com.biblioteca.dao.CategoriaDao;
import com.biblioteca.dto.CategoriaDTO;
import com.biblioteca.exception.DuplicateException;
import com.biblioteca.exception.NotFoundException;
import com.biblioteca.exception.ValidationException;
import com.biblioteca.model.Categoria;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaDao categoriaDao;
    @InjectMocks
    private CategoriaService service;

    @Test
    @DisplayName("crear guarda la categoría con el nombre recortado")
    void crear() {
        when(categoriaDao.findByNombre("Novela")).thenReturn(Optional.empty());
        when(categoriaDao.insert(any(Categoria.class))).thenAnswer(inv -> {
            Categoria c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        CategoriaDTO dto = service.crear(new CategoriaDTO(null, "  Novela "));

        assertEquals(1L, dto.getId());
        assertEquals("Novela", dto.getNombre());
    }

    @Test
    @DisplayName("crear con un nombre ya existente lanza DuplicateException")
    void crearDuplicada() {
        when(categoriaDao.findByNombre("Novela")).thenReturn(Optional.of(new Categoria(1L, "Novela")));

        assertThrows(DuplicateException.class, () -> service.crear(new CategoriaDTO(null, "Novela")));
        verify(categoriaDao, never()).insert(any());
    }

    @Test
    @DisplayName("crear con nombre vacío o nulo lanza ValidationException")
    void crearSinNombre() {
        assertThrows(ValidationException.class, () -> service.crear(new CategoriaDTO(null, " ")));
        assertThrows(ValidationException.class, () -> service.crear(new CategoriaDTO(null, null)));
        assertThrows(ValidationException.class, () -> service.crear(null));
    }

    @Test
    @DisplayName("actualizar permite conservar el propio nombre")
    void actualizarMismoNombre() {
        when(categoriaDao.findByNombre("Novela")).thenReturn(Optional.of(new Categoria(5L, "Novela")));
        when(categoriaDao.update(any(Categoria.class))).thenReturn(true);

        CategoriaDTO dto = service.actualizar(5, new CategoriaDTO(null, "Novela"));

        assertEquals(5L, dto.getId());
    }

    @Test
    @DisplayName("actualizar con el nombre de OTRA categoría lanza DuplicateException")
    void actualizarNombreDeOtra() {
        when(categoriaDao.findByNombre("Clásico")).thenReturn(Optional.of(new Categoria(2L, "Clásico")));

        assertThrows(DuplicateException.class, () -> service.actualizar(5, new CategoriaDTO(null, "Clásico")));
        verify(categoriaDao, never()).update(any());
    }

    @Test
    @DisplayName("actualizar o eliminar una categoría inexistente lanza NotFoundException")
    void inexistente() {
        when(categoriaDao.findByNombre("X")).thenReturn(Optional.empty());
        when(categoriaDao.update(any(Categoria.class))).thenReturn(false);
        when(categoriaDao.delete(99)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.actualizar(99, new CategoriaDTO(null, "X")));
        assertThrows(NotFoundException.class, () -> service.eliminar(99));
    }

    @Test
    @DisplayName("obtener una categoría inexistente lanza NotFoundException")
    void obtenerInexistente() {
        when(categoriaDao.findById(99)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.obtener(99));
    }
}
