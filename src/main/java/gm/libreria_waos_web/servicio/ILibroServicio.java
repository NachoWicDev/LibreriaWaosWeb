package gm.libreria_waos_web.servicio;

import gm.libreria_waos_web.modelo.Libro;

import java.util.List;

public interface ILibroServicio {
    void guardarLibro(Libro libro);

    void eliminarLibro(Libro libro);

    void comprarLibroWeb(Libro libro, Integer cantidad);

    void recargarStock(Libro libro, Integer cantidad);

    List<Libro> listarLibrosPorId();

    List<Libro> listarLibrosPorTitulo();

    List<Libro> listarLibrosPorVentas();

    List<Libro> listarLibrosPorExistencias();

    List<Libro> listarLibrosPorPrecio();

    List<Libro> listarLibrosPorAutor();
}
