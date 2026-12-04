package gm.libreria_waos_web.servicio;

import gm.libreria_waos_web.exception.ConflictoException;
import gm.libreria_waos_web.exception.StockInsuficienteException;
import gm.libreria_waos_web.exception.ValidacionException;
import gm.libreria_waos_web.modelo.Autor;
import gm.libreria_waos_web.modelo.Libro;
import gm.libreria_waos_web.repositorio.AutorRepositorio;
import gm.libreria_waos_web.repositorio.LibroRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibroServicioTest {

    @Mock
    private LibroRepositorio libroRepositorio;

    @Mock
    private AutorRepositorio autorRepositorio;

    @InjectMocks
    private LibroServicio libroServicio;

    private Autor autor;
    private Libro libro;

    @BeforeEach
    void setUp() {
        autor = Autor.builder().id(1).nombre("Borges").nacionalidad("Argentina").build();
        // OJO: disponible tiene que coincidir con existencias > 0, sino tu validarLibro() tira error
        libro = Libro.builder()
                .id(null)
                .titulo("El Aleph")
                .autor(autor)
                .precio(new BigDecimal("150.00"))
                .existencias(10)
                .ventas(0)
                .disponible(true)
                .build();
    }

    @Test
    void guardarLibro_nuevo_ok() {
        when(libroRepositorio.existsByTituloAndAutor_Id("El Aleph", 1)).thenReturn(false);
        when(libroRepositorio.save(any(Libro.class))).thenAnswer(i -> i.getArgument(0));

        assertDoesNotThrow(() -> libroServicio.guardarLibro(libro));
        verify(libroRepositorio).save(libro);
        assertEquals(0, libro.getVentas());
        assertTrue(libro.getDisponible());
    }

    @Test
    void guardarLibro_duplicado_lanzaConflicto() {
        when(libroRepositorio.existsByTituloAndAutor_Id("El Aleph", 1)).thenReturn(true);

        assertThrows(ConflictoException.class, () -> libroServicio.guardarLibro(libro));
        verify(libroRepositorio, never()).save(any());
    }

    @Test
    void guardarLibro_tituloVacio_lanzaValidacion() {
        libro.setTitulo("   ");
        assertThrows(ValidacionException.class, () -> libroServicio.guardarLibro(libro));
    }

    @Test
    void guardarLibro_precioNegativo_lanzaValidacion() {
        libro.setPrecio(new BigDecimal("-5"));
        assertThrows(ValidacionException.class, () -> libroServicio.guardarLibro(libro));
    }

    @Test
    void guardarLibro_disponibleNoCoincide_lanzaValidacion() {
        libro.setExistencias(10);
        libro.setDisponible(false); // debería ser true
        assertThrows(ValidacionException.class, () -> libroServicio.guardarLibro(libro));
    }

    @Test
    void guardarLibro_existenciasCero_poneDisponibleFalse() {
        libro.setExistencias(0);
        libro.setDisponible(false);
        when(libroRepositorio.existsByTituloAndAutor_Id(anyString(), anyInt())).thenReturn(false);

        libroServicio.guardarLibro(libro);
        assertFalse(libro.getDisponible());
    }

    @Test
    void comprarLibro_ok_restaStockYSumaVentas() {
        libro.setId(1);
        libro.setExistencias(10);
        libro.setVentas(2);

        libroServicio.comprarLibroWeb(libro, 3);

        assertEquals(7, libro.getExistencias());
        assertEquals(5, libro.getVentas());
        assertTrue(libro.getDisponible());
        verify(libroRepositorio).save(libro);
    }

    @Test
    void comprarLibro_ultimoEjemplar_poneDisponibleFalse() {
        libro.setExistencias(1);
        libro.setVentas(0);
        libroServicio.comprarLibroWeb(libro, 1);
        assertEquals(0, libro.getExistencias());
        assertFalse(libro.getDisponible());
    }

    @Test
    void comprarLibro_sinStock_lanzaStockInsuficiente() {
        libro.setExistencias(2);
        assertThrows(StockInsuficienteException.class, () -> libroServicio.comprarLibroWeb(libro, 5));
        verify(libroRepositorio, never()).save(any());
    }

    @Test
    void recargarStock_ok() {
        libro.setExistencias(0);
        libro.setDisponible(false);
        libroServicio.recargarStock(libro, 5);
        assertEquals(5, libro.getExistencias());
        assertTrue(libro.getDisponible());
        verify(libroRepositorio).save(libro);
    }

    @Test
    void recargarStock_cantidadInvalida_lanzaValidacion() {
        assertThrows(ValidacionException.class, () -> libroServicio.recargarStock(libro, 0));
        assertThrows(ValidacionException.class, () -> libroServicio.recargarStock(libro, null));
        assertThrows(ValidacionException.class, () -> libroServicio.recargarStock(libro, -3));
    }

    @Test
    void eliminarLibro_llamaDelete() {
        libroServicio.eliminarLibro(libro);
        verify(libroRepositorio).delete(libro);
    }

    @Test
    void listarMetodos_deleganEnRepositorio() {
        when(libroRepositorio.findAllOrderById()).thenReturn(List.of(libro));
        when(libroRepositorio.findAllOrderByTitulo()).thenReturn(List.of(libro));
        when(libroRepositorio.findAllOrderByVentas()).thenReturn(List.of(libro));
        when(libroRepositorio.findAllOrderByExistencias()).thenReturn(List.of(libro));
        when(libroRepositorio.findAllOrderByPrecio()).thenReturn(List.of(libro));
        when(libroRepositorio.findAllOrderByAutor()).thenReturn(List.of(libro));

        assertEquals(1, libroServicio.listarLibrosPorId().size());
        assertEquals(1, libroServicio.listarLibrosPorTitulo().size());
        assertEquals(1, libroServicio.listarLibrosPorVentas().size());
        assertEquals(1, libroServicio.listarLibrosPorExistencias().size());
        assertEquals(1, libroServicio.listarLibrosPorPrecio().size());
        assertEquals(1, libroServicio.listarLibrosPorAutor().size());
    }
}