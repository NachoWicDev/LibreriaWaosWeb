package gm.libreria_waos_web.repositorio;

import gm.libreria_waos_web.modelo.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LibroRepositorio extends JpaRepository<Libro, Integer> {
    @Query("SELECT l FROM Libro l JOIN FETCH l.autor ORDER BY l.id")
    List<Libro> findAllOrderById();

    @Query("SELECT l FROM Libro l JOIN FETCH l.autor ORDER BY l.titulo")
    List<Libro> findAllOrderByTitulo();

    @Query("SELECT l FROM Libro l JOIN FETCH l.autor ORDER BY ventas DESC")
    List<Libro> findAllOrderByVentas();

    @Query("SELECT l FROM Libro l JOIN FETCH l.autor ORDER BY l.existencias DESC")
    List<Libro> findAllOrderByExistencias();

    @Query("SELECT l FROM Libro l JOIN FETCH l.autor ORDER BY l.precio DESC")
    List<Libro> findAllOrderByPrecio();

    @Query("SELECT l FROM Libro l JOIN FETCH l.autor ORDER BY l.autor.nombre ASC")
    List<Libro> findAllOrderByAutor();

    boolean existsByTituloAndAutor_Id(String titulo, Integer idAutor);
}
