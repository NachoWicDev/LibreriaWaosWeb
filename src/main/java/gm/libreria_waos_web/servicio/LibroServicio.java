package gm.libreria_waos_web.servicio;

import gm.libreria_waos_web.exception.StockInsuficienteException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import gm.libreria_waos_web.exception.ConflictoException;
import gm.libreria_waos_web.exception.ValidacionException;
import gm.libreria_waos_web.modelo.Libro;
import gm.libreria_waos_web.repositorio.AutorRepositorio;
import gm.libreria_waos_web.repositorio.LibroRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LibroServicio implements ILibroServicio {
    @Autowired
    private LibroRepositorio libroRepositorio;

    @Autowired
    private AutorRepositorio autorRepositorio;

    private static final Logger logger = LoggerFactory.getLogger(LibroServicio.class);

    @Override
    @Transactional
    public void guardarLibro(Libro libro) {
        // 1. Calcular y settear valores por defecto
        if (libro.getId() == null) {
            libro.setVentas(0);
        }

        // 2. Validar datos básicos.
        validarLibro(libro.getTitulo(), libro.getAutor().getId(), libro.getPrecio(), libro.getExistencias(), libro.getVentas(), libro.getDisponible());

        // 3. Normalizar disponible según existencias
        libro.setDisponible(libro.getExistencias() != null && libro.getExistencias() > 0);

        // 4. Validar que no esté duplicado si es nuevo.
        if (libro.getId() == null) {
            validarLibroDuplicado(libro.getTitulo(), libro.getAutor().getId());
            libro.setVentas(0);
        }

        // 5. Guardar en la Base de Datos.
        libroRepositorio.save(libro);
        logger.info("Libro guardado desde la Web: \n" + libro.toString());
    }

    @Override
    @Transactional
    public void eliminarLibro(Libro libro) {
        String titulo = libro.getTitulo();
        libroRepositorio.delete(libro);
        logger.info("El libro '" + titulo + "' ha sido eliminado con éxito.");
    }

    @Override
    @Transactional
    public void comprarLibroWeb(Libro libro, Integer cantidad) {
        // 1. Validar que hay Stock suficiente.
        if (libro.getExistencias() < cantidad) {
            throw new StockInsuficienteException("No hay suficiente Stock. Solo quedan: " + libro.getExistencias() + " unidades.");
        }

        // 2. Restar Existencias y sumar Ventas.
        libro.setExistencias(libro.getExistencias() - cantidad);
        libro.setVentas(libro.getVentas() + cantidad);

        // 3. Actualizar disponibilidad.
        libro.setDisponible(libro.getExistencias() > 0);

        // 4. Guardar en la Base de Datos.
        libroRepositorio.save(libro);
        logger.info("Compra realizada: " + cantidad + " unidades de '" + libro.getTitulo() + "'");
    }

    @Override
    @Transactional
    public void recargarStock(Libro libro, Integer cantidad) {
        // 1. Validar que la cantidad sea válida
        if (cantidad == null || cantidad <= 0) {
            throw new ValidacionException("La cantidad a recargar debe ser mayor a 0.");
        }

        // 2. Sumar Existencias.
        libro.setExistencias(libro.getExistencias() + cantidad);

        // 3. Actualizar disponibilidad.
        libro.setDisponible(libro.getExistencias() > 0);

        // 4. Guardar en la Base de Datos.
        libroRepositorio.save(libro);
        logger.info("Stock recargado: " + cantidad + " unidades de '" + libro.getTitulo() + "'");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Libro> listarLibrosPorId() {
        return libroRepositorio.findAllOrderById();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Libro> listarLibrosPorTitulo() {
        return libroRepositorio.findAllOrderByTitulo();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Libro> listarLibrosPorVentas() {
        return libroRepositorio.findAllOrderByVentas();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Libro> listarLibrosPorExistencias() {
        return libroRepositorio.findAllOrderByExistencias();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Libro> listarLibrosPorPrecio() {
        return libroRepositorio.findAllOrderByPrecio();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Libro> listarLibrosPorAutor() {
        return libroRepositorio.findAllOrderByAutor();
    }

    @Transactional(readOnly = true)
    public void validarLibroDuplicado(String titulo, Integer idAutor) {
        // Validar que el libro no se encuentre en la BD a la hora de crearlo.
        boolean existe = libroRepositorio.existsByTituloAndAutor_Id(titulo.trim(), idAutor);
        if (existe) throw new ConflictoException("Ya existe '" + titulo + "' para este Autor.");
    }

    private void validarLibro(String titulo, Integer idAutor, BigDecimal precio, Integer existencias, Integer ventas, Boolean disponible) {
        // Validaciones de conlfictos con valores del libro.
        if (titulo == null || titulo.isBlank()) throw new ValidacionException("El título es obligatorio.");
        if (titulo.trim().length() > 100) throw new ValidacionException("El título no puede pasar de 100 caracteres.");
        if (idAutor == null || idAutor <= 0) throw new ValidacionException("El ID del Autor debe ser mayor a 0.");
        if (precio == null || precio.compareTo(BigDecimal.ZERO) < 0)
            throw new ValidacionException("El precio debe ser mayor o igual a 0.");
        if (existencias == null || existencias < 0)
            throw new ValidacionException("El stock debe ser mayor o igual a 0.");
        if (ventas == null || ventas < 0) throw new ValidacionException("Las ventas deben ser igual o mayores a 0.");
        if (disponible == null) throw new ValidacionException("El valor Disponible no puede ser Nulo.");

        boolean debeEstarDisponible = existencias > 0;
        if (!disponible.equals(debeEstarDisponible)) {
            throw new ValidacionException("El valor Disponible y la cantidad de Existencias no coinciden.");
        }
    }
}
