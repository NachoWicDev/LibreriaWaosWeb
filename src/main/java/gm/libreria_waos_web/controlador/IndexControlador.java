package gm.libreria_waos_web.controlador;

import gm.libreria_waos_web.exception.ConflictoException;
import gm.libreria_waos_web.exception.RecursoNoEncontradoException;
import gm.libreria_waos_web.exception.ValidacionException;
import gm.libreria_waos_web.modelo.Autor;
import gm.libreria_waos_web.modelo.Libro;
import gm.libreria_waos_web.servicio.AutorServicio;
import gm.libreria_waos_web.servicio.IAutorServicio;
import gm.libreria_waos_web.servicio.ILibroServicio;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import lombok.Data;
import lombok.ToString;
import org.primefaces.PrimeFaces;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.Serializable;
import java.util.List;

@Named("indexControlador")
@Data
@ViewScoped
@ToString(exclude = "libroSeleccionado")
// @ViewScoped: Conserva los datos del controlador durante toda la vista actual (hasta que se recargue o cambie de página).
public class IndexControlador implements Serializable {
    @Autowired
    private IAutorServicio autorServicio;
    private List<Autor> autores;
    @Autowired
    private ILibroServicio libroServicio;
    private List<Libro> libros;
    private static final Logger logger = LoggerFactory.getLogger(IndexControlador.class);
    private Libro libroSeleccionado = new Libro(); // Inicializado para evitar NullPointerException
    private Integer idAutorSeleccionado = null;

    @PostConstruct
    public void init() {
        cargarDatos();
        this.autores = autorServicio.listarAutoresParaWeb();
    }

    public void cargarDatos() {
        this.libros = this.libroServicio.listarLibrosParaWeb();
        for (Libro libro : this.libros) {
            logger.info("\n" + libro.toString());
        }
    }

    public void agregarLibro() {
        logger.info("Iniciando método agregarLibro() desde la web...");
        this.libroSeleccionado = new Libro();
        this.idAutorSeleccionado = null;
    }

    public void guardarLibro() {
        logger.info("Iniciando método guardarLibro() desde la web...");
        try {
            // 1. Buscar el autor completo a partir del ID que llegó de la vista.
            if (idAutorSeleccionado != null) {
                Autor autorCompleto = autorServicio.buscarAutorPorIdWeb(idAutorSeleccionado);
                this.libroSeleccionado.setAutor(autorCompleto);
            }

            // 2. Validar si el libro es nuevo para guardarlo, si ya existe, lo modifica.
            if (this.libroSeleccionado.getId() == null) {
                // Guarda el libro en la BD.
                this.libroServicio.guardarLibroWeb(this.libroSeleccionado);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Libro agregado correctamente"));
            } else {
                // Edita libro existente en la BD.
                this.libroServicio.guardarLibroWeb(this.libroSeleccionado);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Libro actualizado correctamente"));
            }

            // 2. Recargar tabla en la web.
            cargarDatos();

            // 3. Limpiar el formulario.
            this.libroSeleccionado = new Libro();
            this.idAutorSeleccionado = null;
        } catch (ValidacionException | ConflictoException e) {
            // Si hay error, el mensaje de error se muestra en el growl.
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public void eliminarLibro() {
        logger.info("Iniciando método eliminarLibro() desde la web...");
        try {
            // 1. Guardar el título para el mensaje antes de eliminar
            String tituloEliminado = this.libroSeleccionado.getTitulo();

            // 2. Eliminar cliente de la BD.
            this.libroServicio.eliminarLibroWeb(this.libroSeleccionado);

            // 3. Eliminar el registro de la lista de libros.
            this.libros.remove(this.libroSeleccionado);

            // 4. Limpiar el formulario
            this.libroSeleccionado = new Libro();
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Libro eliminado"));
            PrimeFaces.current().ajax().update("forma-libros:mensajes", "forma-libros:libros-tabla");

            // 5. Mensaje de éxito.
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Éxito", "El libro '" + tituloEliminado + "' fue eliminado"));
        } catch (RecursoNoEncontradoException e) {
            // Si el libro no existe
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Atención", e.getMessage()));
        } catch (Exception e) {
            // Para errores genéricos
            logger.error("Error al eliminar el libro"); // Para guardar Stacktrace
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Error", "No se pudo eliminar el libro. Contacte al administrador"));
        }
    }
}
