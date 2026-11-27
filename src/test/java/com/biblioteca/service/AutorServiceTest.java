package com.biblioteca.service;

import com.biblioteca.dao.AutorDao;
import com.biblioteca.dao.LibroDao;
import com.biblioteca.dto.AutorDTO;
import com.biblioteca.exception.ConflictException;
import com.biblioteca.exception.NotFoundException;
import com.biblioteca.exception.ValidationException;
import com.biblioteca.model.Autor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutorServiceTest {

    @Mock
    private AutorDao autorDao;
    @Mock
    private LibroDao libroDao;
    @InjectMocks
    private AutorService service;

    @Test
    @DisplayName("listar convierte las entidades a DTO")
    void listar() {
        when(autorDao.findAll()).thenReturn(List.of(new Autor(1L, "Borges", "Argentina")));

        List<AutorDTO> resultado = service.listar();

        assertEquals(1, resultado.size());
        assertEquals("Borges", resultado.get(0).getNombre());
    }

    @Test
    @DisplayName("crear recorta espacios y guarda el autor")
    void crear() {
        when(autorDao.insert(any(Autor.class))).thenAnswer(inv -> {
            Autor a = inv.getArgument(0);
            a.setId(7L);
            return a;
        });

        AutorDTO creado = service.crear(new AutorDTO(null, "  Borges  ", "  Argentina "));

        assertEquals(7L, creado.getId());
        ArgumentCaptor<Autor> captor = ArgumentCaptor.forClass(Autor.class);
        verify(autorDao).insert(captor.capture());
        assertEquals("Borges", captor.getValue().getNombre());
        assertEquals("Argentina", captor.getValue().getNacionalidad());
    }

    @Test
    @DisplayName("crear con nombre vacío lanza ValidationException y no toca la BD")
    void crearSinNombre() {
        assertThrows(ValidationException.class, () -> service.crear(new AutorDTO(null, "   ", null)));
        assertThrows(ValidationException.class, () -> service.crear(new AutorDTO(null, null, null)));
        assertThrows(ValidationException.class, () -> service.crear(null));
        verify(autorDao, never()).insert(any());
    }

    @Test
    @DisplayName("crear con nombre demasiado largo lanza ValidationException")
    void crearNombreLargo() {
        String largo = "x".repeat(101);
        assertThrows(ValidationException.class, () -> service.crear(new AutorDTO(null, largo, null)));
    }

    @Test
    @DisplayName("obtener un autor inexistente lanza NotFoundException")
    void obtenerInexistente() {
        when(autorDao.findById(99)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.obtener(99));
    }

    @Test
    @DisplayName("actualizar un autor inexistente lanza NotFoundException")
    void actualizarInexistente() {
        when(autorDao.update(any(Autor.class))).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.actualizar(99, new AutorDTO(null, "Nadie", null)));
    }

    @Test
    @DisplayName("actualizar correctamente devuelve el DTO con el id de la URL")
    void actualizar() {
        when(autorDao.update(any(Autor.class))).thenReturn(true);

        AutorDTO dto = service.actualizar(3, new AutorDTO(null, "Cervantes", "Española"));

        assertEquals(3L, dto.getId());
        assertEquals("Cervantes", dto.getNombre());
    }

    @Test
    @DisplayName("eliminar un autor sin libros lo borra")
    void eliminar() {
        when(autorDao.findById(1)).thenReturn(Optional.of(new Autor(1L, "Borges", null)));
        when(libroDao.countByAutor(1)).thenReturn(0L);

        service.eliminar(1);

        verify(autorDao).delete(1);
    }

    @Test
    @DisplayName("eliminar un autor con libros lanza ConflictException y no borra")
    void eliminarConLibros() {
        when(autorDao.findById(1)).thenReturn(Optional.of(new Autor(1L, "Borges", null)));
        when(libroDao.countByAutor(1)).thenReturn(3L);

        assertThrows(ConflictException.class, () -> service.eliminar(1));
        verify(autorDao, never()).delete(anyLong());
    }

    @Test
    @DisplayName("eliminar un autor inexistente lanza NotFoundException")
    void eliminarInexistente() {
        when(autorDao.findById(99)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.eliminar(99));
    }
}
