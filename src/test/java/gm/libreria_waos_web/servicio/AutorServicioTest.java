package gm.libreria_waos_web.servicio;

import gm.libreria_waos_web.exception.ConflictoException;
import gm.libreria_waos_web.exception.ValidacionException;
import gm.libreria_waos_web.modelo.Autor;
import gm.libreria_waos_web.repositorio.AutorRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutorServicioTest {

    @Mock
    private AutorRepositorio autorRepositorio;

    @InjectMocks
    private AutorServicio autorServicio;

    private Autor autor;

    @BeforeEach
    void setUp() {
        autor = Autor.builder().id(null).nombre("Borges").nacionalidad("Argentina").build();
    }

    @Test
    void guardarAutor_nuevo_ok() {
        when(autorRepositorio.existsByNombreAndNacionalidad("Borges", "Argentina")).thenReturn(false);
        assertDoesNotThrow(() -> autorServicio.guardarAutor(autor));
        verify(autorRepositorio).save(autor);
    }

    @Test
    void guardarAutor_duplicado_lanzaConflicto() {
        when(autorRepositorio.existsByNombreAndNacionalidad(anyString(), anyString())).thenReturn(true);
        assertThrows(ConflictoException.class, () -> autorServicio.guardarAutor(autor));
        verify(autorRepositorio, never()).save(any());
    }

    @Test
    void guardarAutor_nombreVacio_lanzaValidacion() {
        autor.setNombre(" ");
        assertThrows(ValidacionException.class, () -> autorServicio.guardarAutor(autor));
    }

    @Test
    void guardarAutor_nacionalidadVacia_lanzaValidacion() {
        autor.setNacionalidad(null);
        assertThrows(ValidacionException.class, () -> autorServicio.guardarAutor(autor));
    }

    @Test
    void guardarAutor_existente_noValidaDuplicado() {
        // Si tiene ID, es edición, no debe llamar a existsBy...
        autor.setId(5);
        autorServicio.guardarAutor(autor);
        verify(autorRepositorio, never()).existsByNombreAndNacionalidad(anyString(), anyString());
        verify(autorRepositorio).save(autor);
    }

    @Test
    void eliminarAutor_llamaDelete() {
        autorServicio.eliminarAutor(autor);
        verify(autorRepositorio).delete(autor);
    }

    @Test
    void buscarAutorPorId_existe() {
        autor.setId(1);
        when(autorRepositorio.findById(1)).thenReturn(Optional.of(autor));
        assertEquals("Borges", autorServicio.buscarAutorPorIdWeb(1).getNombre());
    }

    @Test
    void buscarAutorPorId_noExiste_devuelveNull() {
        when(autorRepositorio.findById(99)).thenReturn(Optional.empty());
        assertNull(autorServicio.buscarAutorPorIdWeb(99));
    }

    @Test
    void listarAutores_delegan() {
        when(autorRepositorio.findAllConLibros()).thenReturn(List.of(autor));
        when(autorRepositorio.findAllOrderById()).thenReturn(List.of(autor));
        when(autorRepositorio.findAllOrderByNombre()).thenReturn(List.of(autor));
        when(autorRepositorio.findAllOrderByNacionalidad()).thenReturn(List.of(autor));

        assertEquals(1, autorServicio.listarAutoresParaWeb().size());
        assertEquals(1, autorServicio.listarAutoresPorId().size());
        assertEquals(1, autorServicio.listarAutoresPorNombre().size());
        assertEquals(1, autorServicio.listarAutoresPorNacionalidad().size());
    }
}