package com.alura.litealura;

import com.alura.litealura.model.Autor;
import com.alura.litealura.model.Libro;
import com.alura.litealura.repository.AutorRepository;
import com.alura.litealura.repository.LibroRepository;
import com.alura.litealura.service.GutendexService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@SpringBootApplication
public class LitealuraApplication implements CommandLineRunner {

    @Autowired
    private LibroRepository libroRepository;
    
    @Autowired
    private AutorRepository autorRepository;
    
    private final GutendexService gutendexService = new GutendexService();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        SpringApplication.run(LitealuraApplication.class, args);
    }

    @Override
    public void run(String... args) {
        mostrarMenu();
    }

    private void mostrarMenu() {
        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n===== LITERALURA =====");
            System.out.println("1 - Buscar libro por título");
            System.out.println("2 - Listar libros registrados");
            System.out.println("3 - Listar autores registrados");
            System.out.println("4 - Listar autores vivos en un año determinado");
            System.out.println("5 - Listar libros por idioma");
            System.out.println("0 - Salir");
            System.out.print("Seleccione una opción: ");
            
            try {
                opcion = Integer.parseInt(scanner.nextLine());
                
                switch (opcion) {
                    case 1 -> buscarLibroPorTitulo();
                    case 2 -> listarLibrosRegistrados();
                    case 3 -> listarAutoresRegistrados();
                    case 4 -> listarAutoresVivosEnAnio();
                    case 5 -> listarLibrosPorIdioma();
                    case 0 -> System.out.println("¡Hasta luego!");
                    default -> System.out.println("Opción inválida");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingrese un número válido");
            }
        }
    }

    private void buscarLibroPorTitulo() {
        System.out.print("Ingrese el título del libro: ");
        String titulo = scanner.nextLine();
        
        Optional<Libro> libroExistente = libroRepository.findByTituloIgnoreCase(titulo);
        if (libroExistente.isPresent()) {
            System.out.println("El libro ya está registrado en la base de datos:");
            System.out.println(libroExistente.get());
            return;
        }
        
        try {
            JsonNode libroJson = gutendexService.buscarLibroPorTitulo(titulo);
            if (libroJson == null) {
                System.out.println("Libro no encontrado en la API");
                return;
            }
            
            String tituloLibro = libroJson.get("title").asText();
            JsonNode autoresJson = libroJson.get("authors");
            String idioma = libroJson.get("languages").get(0).asText().toUpperCase();
            Integer descargas = libroJson.get("download_count").asInt();
            
            Autor autor = null;
            if (autoresJson.isArray() && autoresJson.size() > 0) {
                JsonNode autorJson = autoresJson.get(0);
                String nombreAutor = autorJson.get("name").asText();
                Integer anioNacimiento = autorJson.has("birth_year") && !autorJson.get("birth_year").isNull() 
                    ? autorJson.get("birth_year").asInt() : null;
                Integer anioFallecimiento = autorJson.has("death_year") && !autorJson.get("death_year").isNull() 
                    ? autorJson.get("death_year").asInt() : null;
                
                Optional<Autor> autorExistente = autorRepository.findByNombreIgnoreCase(nombreAutor);
                if (autorExistente.isPresent()) {
                    autor = autorExistente.get();
                } else {
                    autor = new Autor(nombreAutor, anioNacimiento, anioFallecimiento);
                    autor = autorRepository.save(autor);
                }
            }
            
            Libro libro = new Libro(tituloLibro, autor, idioma, descargas);
            libroRepository.save(libro);
            
            System.out.println("Libro registrado exitosamente:");
            System.out.println(libro);
            
        } catch (Exception e) {
            System.out.println("Error al buscar el libro: " + e.getMessage());
        }
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados");
            return;
        }
        System.out.println("\n===== LIBROS REGISTRADOS =====");
        libros.forEach(System.out::println);
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados");
            return;
        }
        System.out.println("\n===== AUTORES REGISTRADOS =====");
        autores.forEach(autor -> {
            System.out.println(autor);
            System.out.println("Libros: " + autor.getLibros().stream()
                .map(Libro::getTitulo)
                .reduce((a, b) -> a + ", " + b)
                .orElse("Ninguno"));
            System.out.println();
        });
    }

    private void listarAutoresVivosEnAnio() {
        System.out.print("Ingrese el año: ");
        try {
            Integer anio = Integer.parseInt(scanner.nextLine());
            List<Autor> autores = autorRepository.findAutoresVivosEnAnio(anio);
            
            if (autores.isEmpty()) {
                System.out.println("No hay autores vivos en el año " + anio);
                return;
            }
            
            System.out.println("\n===== AUTORES VIVOS EN " + anio + " =====");
            autores.forEach(autor -> {
                System.out.println(autor);
                System.out.println();
            });
        } catch (NumberFormatException e) {
            System.out.println("Por favor ingrese un año válido");
        }
    }

    private void listarLibrosPorIdioma() {
        System.out.println("Ingrese el idioma (ES, EN, FR, PT): ");
        String idioma = scanner.nextLine().toUpperCase();
        
        List<Libro> libros = libroRepository.findByIdioma(idioma);
        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados en el idioma " + idioma);
            return;
        }
        
        System.out.println("\n===== LIBROS EN " + idioma + " =====");
        libros.forEach(System.out::println);
    }
}
