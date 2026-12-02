package gm.libreria_waos_web.servicio;

import gm.libreria_waos_web.modelo.Libro;

import java.util.List;

public interface ILibroServicio {
    void guardarLibro(Libro libro);

    void eliminarLibro(Libro libro);

    List<Libro> listarLibrosPorId();

    List<Libro> listarLibrosPorTitulo();

    List<Libro> listarLibrosPorVentas();

    List<Libro> listarLibrosPorExistencias();

    List<Libro> listarLibrosPorPrecio();

    List<Libro> listarLibrosPorAutor();
}
