package gm.libreria_waos_web.repositorio;

import gm.libreria_waos_web.modelo.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


public interface AutorRepositorio extends JpaRepository<Autor, Integer> {
    @Query("SELECT DISTINCT a FROM Autor a LEFT JOIN FETCH a.libros")
    List<Autor> findAllConLibros();

    @Query("SELECT a FROM Autor a ORDER BY a.id")
    List<Autor> findAllOrderById();

    @Query("SELECT a FROM Autor a ORDER BY a.nombre ASC")
    List<Autor> findAllOrderByNombre();

    @Query("SELECT a FROM Autor a ORDER BY a.nacionalidad ASC")
    List<Autor> findAllOrderByNacionalidad();

    boolean existsByNombreAndNacionalidad(String nombre, String nacionalidad);
}
