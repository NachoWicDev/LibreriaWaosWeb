# LibreriaWaos Web 📚

CRUD de una Librería con interfaz web, desarrollado con **Java 21, Spring Boot 3, Spring Data JPA, JSF + PrimeFaces y MySQL**.
Evolución del proyecto de consola: misma arquitectura en capas, pero ahora con interfaz web, modales de compra / stock y tests automatizados.

![Java](https://img.shields.io/badge/Java-21-orange) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-green) ![Maven](https://img.shields.io/badge/Maven-3.9-blue) ![MySQL](https://img.shields.io/badge/MySQL-8.0-blue) ![JSF](https://img.shields.io/badge/JSF-PrimeFaces-purple) ![Tests](https://img.shields.io/badge/Tests-21%2F21-brightgreen)

## 🎥 Demostración en Acción
- Listado de Libros con gestión completa desde la web
  ![Listado de Libros](libreria-web-libros.png)

- Comprar con cantidad a elegir
  ![Comprar Libro](libreria-web-comprar.png)

- Listado de Autores con gestión completa desde la web
  ![Listado de Autores](libreria-web-autores.png)

## ✨ Características
- **Arquitectura en Capas**: Separación clara entre Entidades, Repositorios (JPA), Servicios y Controladores JSF.
- **Interfaz Web con PrimeFaces**: Tablas con paginación, diálogos modales, notificaciones y tema oscuro.
- **CRUD Completo de Libros y Autores**: Crear, editar, eliminar y listar desde `index.xhtml`.
- **Compra con Cantidad**: Modal `Comprar Libro` donde se elige cuántas copias comprar de una vez.
- **Gestión de Stock**: Botón `Recargar Stock` y actualización automática de `disponible` según `existencias`.
- **Relaciones JPA**: Mapeo `@OneToMany` y `@ManyToOne` entre Autor y Libro.
- **Excepciones de Negocio**: Uso de excepciones personalizadas (`RecursoNoEncontradoException`, `ConflictoException`, etc.).
- **Aplicación de BigDecimal**: Precisión en el manejo de datos de índole monetaria con `precio`.
- **Validaciones**: No se puede agregar un libro si el Autor no existe o si los datos son inválidos. No se puede comprar más copias de las que hay en stock.
- **Tests Automatizados**: 22 tests con JUnit 5 + Mockito, en verde.
    - `AutorServicioTest`: 9 tests
    - `LibroServicioTest`: 12 tests
- **Sin Hardcode**: Las credenciales de la BD están en `application.properties`, el cual está excluido de Git mediante `.gitignore`.

## 🛠️ Stack Tecnológico
| Capa          | Tecnología                  |
|---------------|-----------------------------|
| Lenguaje      | Java 21                     |
| Framework     | Spring Boot 3               |
| Frontend Web  | JSF + PrimeFaces            |
| Persistencia  | Spring Data JPA / Hibernate |
| Base de Datos | MySQL 8.0                   |
| Build         | Maven 3.9                   |
| Tests         | JUnit 5 + Mockito           |
| Utilidades    | Lombok                      |

## 🗄️ Esquema de Base de Datos
```sql
CREATE DATABASE IF NOT EXISTS libreria_waos_web_db;
USE libreria_waos_web_db;

CREATE TABLE autor (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    nacionalidad VARCHAR(255)
);

CREATE TABLE libro (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(100) NOT NULL,
    id_autor INT NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    ventas INT DEFAULT 0,
    existencias INT NOT NULL,
    disponible BOOLEAN,
    FOREIGN KEY (id_autor) REFERENCES autor(id) ON DELETE CASCADE
);
```

## 🚀 Cómo Ejecutar

### 1. Prerrequisitos
Tener instalado: JDK 21, Maven y MySQL Server.

### 2. Configuración
Renombra el archivo application_example.properties (ubicado en src/main/resources/) a application.properties.
Edita el archivo con tus credenciales de MySQL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/libreria_waos_v2
spring.datasource.username=root
spring.datasource.password=tu_password
```

### 3. Ejecución
Puedes ejecutar el proyecto desde tu IDE (IntelliJ IDEA) ejecutando la clase LibreriaWaosSpringApplication, o desde la terminal con:

```bash
mvn spring-boot:run
```

### 4. Tests
```bash
mvn test
```

## 📂 Estructura del Proyecto
```
LibreriaWaosWeb/
├── src/
│   ├── main/
│   │   ├── java/gm/libreria_waos_web/
│   │   │   ├── controlador/  # Managed Beans JSF (indexControlador)
│   │   │   ├── exception/    # Excepciones personalizadas
│   │   │   ├── modelo/       # Entidades JPA (Autor, Libro)
│   │   │   ├── repositorio/  # Interfaces JpaRepository
│   │   │   ├── servicio/     # Lógica de negocio (AutorServicio, LibroServicio)
│   │   │   └── LibreriaWaosSpringApplication.java
│   │   ├── resources/
│   │   │   ├── application_example.properties  # Plantilla de configuración
│   │   │   └── logback-spring.xml              # Configuración de logs
│   │   └── webapp/
│   │       ├── index.xhtml   # Página principal / Autores
│   │       └── libros.xhtml  # Gestión de Libros
│   └── test/
│       └── java/gm/libreria_waos_web/servicio/
│           ├── AutorServicioTest.java
│           └── LibroServicioTest.java
├── pom.xml                   # Dependencias Maven: Spring Boot, JPA, MySQL, PrimeFaces
├── .gitignore
└── README.md
```

## 📈 Mejoras Futuras

Buscador por título / autor en la tabla de libros.

Filtro por disponibilidad.

Validación visual de stock en el modal de compra.

Migrar a API REST + frontend con Angular o React.

# Hecho por Nacho Wic (@NachoWicDev) | Proyecto de práctica Spring Boot Jr