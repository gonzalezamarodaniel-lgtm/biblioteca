package com.biblioteca.service;

import com.biblioteca.dao.AutorDao;
import com.biblioteca.dao.CategoriaDao;
import com.biblioteca.dao.LibroDao;
import com.biblioteca.dto.LibroDTO;
import com.biblioteca.exception.DuplicateException;
import com.biblioteca.exception.NotFoundException;
import com.biblioteca.exception.ValidationException;
import com.biblioteca.model.Autor;
import com.biblioteca.model.Categoria;
import com.biblioteca.model.Libro;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LibroServiceTest {

    @Mock
    private LibroDao libroDao;
    @Mock
    private AutorDao autorDao;
    @Mock
    private CategoriaDao categoriaDao;
    @InjectMocks
    private LibroService service;

    private LibroDTO dtoValido() {
        LibroDTO dto = new LibroDTO();
        dto.setTitulo("  Don Quijote  ");
        dto.setIsbn("978-84-376-0494-7");
        dto.setAnio(1605);
        dto.setAutorId(1L);
        dto.setCategoriaIds(List.of(10L));
        return dto;
    }

    // ---------------------------------------------------------------- caso feliz

    @Test
    @DisplayName("crear valida, guarda y devuelve el libro con autor y categorías")
    void crear() {
        when(autorDao.findById(1)).thenReturn(Optional.of(new Autor(1L, "Cervantes", null)));
        when(categoriaDao.findById(10)).thenReturn(Optional.of(new Categoria(10L, "Novela")));
        when(libroDao.findByIsbn("978-84-376-0494-7")).thenReturn(Optional.empty());
        when(libroDao.insert(any(Libro.class), eq(List.of(10L)))).thenAnswer(inv -> {
            Libro l = inv.getArgument(0);
            l.setId(5L);
            return l;
        });
        when(libroDao.findById(5)).thenReturn(Optional.of(new Libro(5L, "Don Quijote", "978-84-376-0494-7", 1605, 1L)));
        when(libroDao.findCategorias(5)).thenReturn(List.of(new Categoria(10L, "Novela")));

        LibroDTO creado = service.crear(dtoValido());

        assertEquals(5L, creado.getId());
        assertEquals("Don Quijote", creado.getTitulo());
        assertEquals("Cervantes", creado.getAutorNombre());
        assertEquals(1, creado.getCategorias().size());
    }

    @Test
    @DisplayName("listar combina libros, autores y categorías sin consultas por fila")
    void listar() {
        when(autorDao.findAll()).thenReturn(List.of(new Autor(1L, "Cervantes", null)));
        when(libroDao.findAllCategoriasByLibro()).thenReturn(Map.of(5L, List.of(new Categoria(10L, "Novela"))));
        when(libroDao.findAll()).thenReturn(List.of(
                new Libro(5L, "Don Quijote", "978-84-376-0494-7", 1605, 1L),
                new Libro(6L, "Sin categorías", "978-84-376-0495-4", 1613, 1L)));

        List<LibroDTO> libros = service.listar();

        assertEquals(2, libros.size());
        assertEquals("Cervantes", libros.get(0).getAutorNombre());
        assertEquals(1, libros.get(0).getCategorias().size());
        assertTrue(libros.get(1).getCategorias().isEmpty());
    }

    @Test
    @DisplayName("actualizar permite conservar el ISBN del propio libro")
    void actualizarMismoIsbn() {
        when(autorDao.findById(1)).thenReturn(Optional.of(new Autor(1L, "Cervantes", null)));
        when(categoriaDao.findById(10)).thenReturn(Optional.of(new Categoria(10L, "Novela")));
        when(libroDao.findByIsbn("978-84-376-0494-7"))
                .thenReturn(Optional.of(new Libro(5L, "Don Quijote", "978-84-376-0494-7", 1605, 1L)));
        when(libroDao.update(any(Libro.class), eq(List.of(10L)))).thenReturn(true);
        when(libroDao.findById(5)).thenReturn(Optional.of(new Libro(5L, "Don Quijote", "978-84-376-0494-7", 1605, 1L)));
        when(libroDao.findCategorias(5)).thenReturn(List.of());

        LibroDTO dto = service.actualizar(5, dtoValido());

        assertEquals(5L, dto.getId());
    }

    @Test
    @DisplayName("eliminar llama al DAO")
    void eliminar() {
        when(libroDao.delete(5)).thenReturn(true);

        service.eliminar(5);

        verify(libroDao).delete(5);
    }

    // ---------------------------------------------------------------- errores esperados

    @Test
    @DisplayName("ISBN duplicado lanza DuplicateException y no inserta")
    void isbnDuplicado() {
        when(autorDao.findById(1)).thenReturn(Optional.of(new Autor(1L, "Cervantes", null)));
        when(categoriaDao.findById(10)).thenReturn(Optional.of(new Categoria(10L, "Novela")));
        when(libroDao.findByIsbn("978-84-376-0494-7"))
                .thenReturn(Optional.of(new Libro(9L, "Otro", "978-84-376-0494-7", 2000, 1L)));

        assertThrows(DuplicateException.class, () -> service.crear(dtoValido()));
        verify(libroDao, never()).insert(any(), any());
    }

    @Test
    @DisplayName("actualizar con el ISBN de OTRO libro lanza DuplicateException")
    void actualizarIsbnDeOtro() {
        when(autorDao.findById(1)).thenReturn(Optional.of(new Autor(1L, "Cervantes", null)));
        when(categoriaDao.findById(10)).thenReturn(Optional.of(new Categoria(10L, "Novela")));
        when(libroDao.findByIsbn("978-84-376-0494-7"))
                .thenReturn(Optional.of(new Libro(9L, "Otro", "978-84-376-0494-7", 2000, 1L)));

        assertThrows(DuplicateException.class, () -> service.actualizar(5, dtoValido()));
        verify(libroDao, never()).update(any(), any());
    }

    @Test
    @DisplayName("obtener un libro inexistente lanza NotFoundException")
    void obtenerInexistente() {
        when(libroDao.findById(99)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.obtener(99));
    }

    @Test
    @DisplayName("actualizar o eliminar un libro inexistente lanza NotFoundException")
    void modificarInexistente() {
        when(autorDao.findById(1)).thenReturn(Optional.of(new Autor(1L, "Cervantes", null)));
        when(categoriaDao.findById(10)).thenReturn(Optional.of(new Categoria(10L, "Novela")));
        when(libroDao.findByIsbn(any())).thenReturn(Optional.empty());
        when(libroDao.update(any(Libro.class), any())).thenReturn(false);
        when(libroDao.delete(99)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.actualizar(99, dtoValido()));
        assertThrows(NotFoundException.class, () -> service.eliminar(99));
    }

    @Test
    @DisplayName("autor inexistente lanza ValidationException")
    void autorInexistente() {
        when(autorDao.findById(1)).thenReturn(Optional.empty());

        assertThrows(ValidationException.class, () -> service.crear(dtoValido()));
        verify(libroDao, never()).insert(any(), any());
    }

    @Test
    @DisplayName("categoría inexistente lanza ValidationException")
    void categoriaInexistente() {
        when(autorDao.findById(1)).thenReturn(Optional.of(new Autor(1L, "Cervantes", null)));
        when(categoriaDao.findById(10)).thenReturn(Optional.empty());

        assertThrows(ValidationException.class, () -> service.crear(dtoValido()));
    }

    @Test
    @DisplayName("título vacío, ISBN vacío/mal formado, año inválido y autor nulo lanzan ValidationException")
    void validaciones() {
        LibroDTO sinTitulo = dtoValido();
        sinTitulo.setTitulo("  ");
        assertThrows(ValidationException.class, () -> service.crear(sinTitulo));

        LibroDTO sinIsbn = dtoValido();
        sinIsbn.setIsbn(null);
        assertThrows(ValidationException.class, () -> service.crear(sinIsbn));

        LibroDTO isbnMalo = dtoValido();
        isbnMalo.setIsbn("abc");
        assertThrows(ValidationException.class, () -> service.crear(isbnMalo));

        LibroDTO anioFuturo = dtoValido();
        anioFuturo.setAnio(Year.now().getValue() + 1);
        assertThrows(ValidationException.class, () -> service.crear(anioFuturo));

        LibroDTO anioAntiguo = dtoValido();
        anioAntiguo.setAnio(999);
        assertThrows(ValidationException.class, () -> service.crear(anioAntiguo));

        LibroDTO sinAnio = dtoValido();
        sinAnio.setAnio(null);
        assertThrows(ValidationException.class, () -> service.crear(sinAnio));

        LibroDTO sinAutor = dtoValido();
        sinAutor.setAutorId(null);
        assertThrows(ValidationException.class, () -> service.crear(sinAutor));

        assertThrows(ValidationException.class, () -> service.crear(null));
        verify(libroDao, never()).insert(any(), any());
    }
}
