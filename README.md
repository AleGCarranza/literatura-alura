# LiterAlura

Catálogo de libros desarrollado en Java con Spring Boot que permite buscar y registrar libros consumiendo la API de Gutendex.

## Funcionalidades

1. **Buscar libro por título**: Busca libros en la API Gutendex y los registra en la base de datos
2. **Listar libros registrados**: Muestra todos los libros guardados
3. **Listar autores registrados**: Muestra todos los autores con sus libros
4. **Listar autores vivos en un año**: Filtra autores que estaban vivos en un año específico
5. **Listar libros por idioma**: Filtra libros por código de idioma (ES, EN, FR, PT)

## Tecnologías

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- H2 Database
- Maven
- API Gutendex

## Requisitos

- Java 17 o superior
- Maven 3.6+

## Instalación y Ejecución

```bash
# Clonar el repositorio
git clone <url-del-repositorio>

# Navegar al directorio
cd litealura

# Ejecutar la aplicación
mvn spring-boot:run
```

## Uso

Al ejecutar la aplicación, aparecerá un menú interactivo en la consola:

```
===== LITERALURA =====
1 - Buscar libro por título
2 - Listar libros registrados
3 - Listar autores registrados
4 - Listar autores vivos en un año determinado
5 - Listar libros por idioma
0 - Salir
```

Selecciona una opción ingresando el número correspondiente.

## API Utilizada

[Gutendex](https://gutendex.com/) - API basada en el Proyecto Gutenberg
