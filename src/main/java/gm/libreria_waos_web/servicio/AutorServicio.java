package gm.libreria_waos_web.servicio;

import gm.libreria_waos_web.LibreriaWaosWebApplication;
import gm.libreria_waos_web.exception.ConflictoException;
import gm.libreria_waos_web.exception.ValidacionException;
import gm.libreria_waos_web.modelo.Autor;
import gm.libreria_waos_web.repositorio.AutorRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

@Service
public class AutorServicio implements IAutorServicio {
    @Autowired
    private AutorRepositorio autorRepositorio;

    private static final Logger logger = LoggerFactory.getLogger(LibreriaWaosWebApplication.class);

    @Override
    @Transactional
    public void guardarAutor(Autor autor) {
        // 1. Validación del autor
        validarAutor(autor.getNombre(), autor.getNacionalidad());

        // 2. Si es nuevo, validar duplicado
        if (autor.getId() == null) {
            validarDuplicado(autor.getNombre(), autor.getNacionalidad());
        }

        // 3. Guardar en la Base de Datos y hacer log.
        autorRepositorio.save(autor);

        // 4. Hacer log.
        logger.info("Autor guardado desde la web: " + autor.getNombre());
    }

    @Override
    @Transactional
    public void eliminarAutor(Autor autor) {
        // 1. Guardar el nombre del Autor para notificar su eliminación por log.
        String nombre = autor.getNombre();

        // 2. Eliminar al Autor de la Base de Datos.
        autorRepositorio.delete(autor);

        // 3. Hacer log.
        logger.info("El Autor '" + nombre + "' ha sido eliminado con éxito.");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Autor> listarAutoresParaWeb() {
        return autorRepositorio.findAllConLibros();
    }

    @Override
    @Transactional(readOnly = true)
    public Autor buscarAutorPorIdWeb(Integer id) {
        return autorRepositorio.findById(id).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Autor> listarAutoresPorId() {
        return autorRepositorio.findAllOrderById();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Autor> listarAutoresPorNombre() {
        return autorRepositorio.findAllOrderByNombre();
    }

    public List<Autor> listarAutoresPorNacionalidad() {
        return autorRepositorio.findAllOrderByNacionalidad();
    }

    private void validarDuplicado(String nombre, String nacionalidad) {
        // Validar que el Autor no se encuentre en la BD a la hora de crearlo.
        boolean existe = autorRepositorio.existsByNombreAndNacionalidad(nombre, nacionalidad);
        if (existe)
            throw new ConflictoException("Ya existe el autor '" + nombre + "' de nacionalidad " + nacionalidad + " en la Base de Datos.");
    }

    private void validarAutor(String nombre, String nacionalidad) {
        if (nombre == null || nombre.isBlank()) throw new ValidacionException("El Nombre es obligatorio.");
        if (nacionalidad == null || nacionalidad.isBlank()) throw new ValidacionException("La Nacionalidad es obligatoria.");
    }
}
