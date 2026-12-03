package gm.libreria_waos_web.controlador;

import gm.libreria_waos_web.exception.ConflictoException;
import gm.libreria_waos_web.exception.RecursoNoEncontradoException;
import gm.libreria_waos_web.exception.StockInsuficienteException;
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
    private Libro libroSeleccionado = new Libro(); // Inicializado para evitar NullPointerException.
    private Integer cantidadAComprar = 1; // Valor por defecto.
    private Integer cantidadARecargar = 1; // Valor por defecto.
    private Integer idAutorSeleccionado = null; // Valor por defecto.
    private String tablaSeleccionada = "libros"; // "libros" o "autores".
    private String ordenSeleccionado = "id"; // "id", "titulo", "autor", "nombre", "nacionalidad", "ventas", "precio" o "existencias".

    public void recargarStock() {
        logger.info("Iniciando recarga de Stock...");
        try {
            // 1. Se procesa la recarga de Stock.
            libroServicio.recargarStock(this.libroSeleccionado, this.cantidadARecargar);

            // 2. Recarga la tabla de Libros.
            cargarDatosLibros();

            // 3. Se notifica al usuario la recarga
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Stock Recargado",
                    "Se agregaron: " + cantidadARecargar + " unidades de '" + libroSeleccionado.getTitulo() + "'"));
        } catch (ValidacionException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error de validación al recargar Stock."));
        } catch (Exception e) {
            logger.error("Error al recargar Stock.");
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo recargar el Stock."));
        }
    }

    public void comprarLibro() {
        logger.info("Iniciando compra de libro...");
        try {
            // 1. Se procesa la compra.
            libroServicio.comprarLibroWeb(this.libroSeleccionado, this.cantidadAComprar);

            // 2. Recarga la tabla de Libros.
            cargarDatosLibros();

            // 3. Avisa al usuario si la compra fue exitosa.
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Compra Exitosa",
                    "Se compraron " + cantidadAComprar + " unidades de '" + libroSeleccionado.getTitulo() + "'"));

            // 4. Resetea el valor de cantidadAComprar
            this.cantidadAComprar = 1;
        } catch (StockInsuficienteException e) {
            // Cartel específico para falta de Stock (Warn en lugar de Error)
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Existencias Insuficientes", e.getMessage()));
        } catch (ValidacionException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public void cambiarTabla() {
        this.ordenSeleccionado = "id"; // Resetea la lista.
        if ("autores".equals(tablaSeleccionada)) {
            cargarDatosAutores(); // Recarga la lista de Autores.
        } else {
            cargarDatosLibros(); // Recarga la lista de Libros.
        }
    }

    public void ordenarTabla() {
        if ("autores".equals(tablaSeleccionada)) {
            // Lógica de ordenamiento de Autores.
            switch (ordenSeleccionado) {
                case "id" -> this.autores = autorServicio.listarAutoresPorId();
                case "nombre" -> this.autores = autorServicio.listarAutoresPorNombre();
                case "nacionalidad" -> this.autores = autorServicio.listarAutoresPorNacionalidad();
            }
        } else {
            // Lógica de ordenamiento de Libros
            switch (ordenSeleccionado) {
                case "id" -> this.libros = libroServicio.listarLibrosPorId();
                case "titulo" -> this.libros = libroServicio.listarLibrosPorTitulo();
                case "ventas" -> this.libros = libroServicio.listarLibrosPorVentas();
                case "existencias" -> this.libros = libroServicio.listarLibrosPorExistencias();
                case "autor" -> this.libros = libroServicio.listarLibrosPorAutor();
                case "precio" -> this.libros = libroServicio.listarLibrosPorPrecio();
            }
        }
    }

    @PostConstruct
    public void init() {
        cargarDatosLibros();
        this.autores = autorServicio.listarAutoresParaWeb();
    }

    public void cargarDatosLibros() {
        this.libros = this.libroServicio.listarLibrosPorId();
        for (Libro libro : this.libros) {
            logger.info(libro.toString());
        }
    }

    public void cargarDatosAutores() {
        this.autores = autorServicio.listarAutoresParaWeb();
        for (Autor autor : this.autores) {
            logger.info(autor.toString());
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
                this.libroServicio.guardarLibro(this.libroSeleccionado);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Libro Agregado", "Libro agregado correctamente"));
            } else {
                // Edita libro existente en la BD.
                this.libroServicio.guardarLibro(this.libroSeleccionado);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Libro Modificado", "Libro actualizado correctamente"));
            }

            // 2. Recargar tabla en la web.
            cargarDatosLibros();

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
            this.libroServicio.eliminarLibro(this.libroSeleccionado);

            // 3. Recargar tabla.
            cargarDatosLibros();

            // 4. Limpiar el formulario
            this.libroSeleccionado = new Libro();

            // 5. Mensaje de éxito.
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Libro Eliminado", "El libro '" + tituloEliminado + "' fue eliminado"));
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
