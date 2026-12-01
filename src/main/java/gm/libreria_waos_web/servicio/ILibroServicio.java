package gm.libreria_waos_web.servicio;

import gm.libreria_waos_web.modelo.Libro;
import java.util.List;

public interface ILibroServicio {
    List<Libro> listarLibrosParaWeb();
    void guardarLibroWeb(Libro libro);
    void eliminarLibroWeb(Libro libro);
}
