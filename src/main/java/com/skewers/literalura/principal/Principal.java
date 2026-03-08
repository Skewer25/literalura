package com.skewers.literalura.principal;

import com.skewers.literalura.model.*;
import com.skewers.literalura.repository.AutoresRepository;
import com.skewers.literalura.repository.LibrosRepository;
import com.skewers.literalura.service.ConsumoAPI;
import com.skewers.literalura.service.ConvierteDatos;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoApi = new ConsumoAPI();
    private final String URL_BASE = "https://gutendex.com/books/?search=";
    private ConvierteDatos conversor = new ConvierteDatos();
    private LibrosRepository libroRepositorio;
    private AutoresRepository autorRepository;
    private List<Libro> libros;
    private List<Autor> autores;

    public Principal(){}

    public Principal(LibrosRepository librosRepository, AutoresRepository autoresRepository){
        this.libroRepositorio = librosRepository;
        this.autorRepository = autoresRepository;
    }


    public void muestraMenu(){
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                        1 - Buscar libro por titulo
                        2 - Mostrar libros registrados
                        3 - Listar autores registrados
                        4 - Listar autores vivos en un determinado año
                        5 - Listar libros por idioma
                        
                        0 - Salir
                        """;
            System.out.println(menu);
            opcion = teclado.nextInt();
            teclado.nextLine();

            switch (opcion) {
                case 1:
                    buscarLibros();
                    break;
                case 2:
                    mostrarLibrosRegistrados();
                    break;
                case 3:
                    listarAutoresRegistrados();
                    break;
                case 4:
                    listarAutoresVivosEnDeterminadoAnio();
                    break;
                case 5:
                    listarLibrosPorIdioma();
                    break;
                case 0:
                    System.out.println("Saliendo del programa");
                    break;
                default:
                    System.out.println("Opcion no valida. Intente de nuevo.");
            }
        }
    }
    private void buscarLibros() {
        try {
            System.out.println("Escriba el título del libro o el nombre del autor que desea buscar:");
            String titulo = teclado.nextLine();

            if (titulo == null || titulo.trim().isEmpty()) {
                System.out.println("La búsqueda no puede estar vacía.");
                return;
            }

            String tituloCodificado = URLEncoder.encode(titulo.trim(), StandardCharsets.UTF_8);
            String url = URL_BASE + tituloCodificado;

            String json = consumoApi.obtenerDatos(url);

            if (json == null || json.trim().isEmpty()) {
                System.out.println("La API no devolvió datos.");
                return;
            }

            Resultados datos = conversor.obtenerDatos(json, Resultados.class);

            if (datos == null || datos.resultados() == null || datos.resultados().isEmpty()) {
                System.out.println("No se encontraron resultados.");
                return;
            }

            System.out.println("Libros encontrados: " + datos.resultados().size());

            List<Libro> librosAGuardar = new ArrayList<>();

            for (DatosLibro datosLibro : datos.resultados()) {
                for (DatosAutor datosAutor : datosLibro.autores()) {
                    Autor autorExistente = autorRepository.findByNombreContainsIgnoreCase(datosAutor.nombreAutor());

                    Autor autor;
                    if (autorExistente != null) {
                        autor = autorExistente;
                    } else {
                        autor = new Autor(datosAutor);
                        autorRepository.save(autor);
                    }

                    boolean libroExiste = libroRepositorio.existsByTituloAndAutorId(datosLibro.titulo(), autor.getId());

                    if (!libroExiste) {
                        Libro nuevoLibro = new Libro(datosLibro, autor);
                        librosAGuardar.add(nuevoLibro);
                    }
                }
            }
            if (!librosAGuardar.isEmpty()) {
                libroRepositorio.saveAll(librosAGuardar);
                System.out.println("Guardados " + librosAGuardar.size() + " libros");
            }

        } catch (Exception e) {
            System.err.println("Error durante la búsqueda: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void mostrarLibrosRegistrados() {
        libros = libroRepositorio.findAll();

        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados.");
            return;
        }

        List<Libro> librosConAutor = libros.stream()
                .filter(libro -> libro.getAutor() != null)
                .collect(Collectors.toList());

        List<Libro> librosSinAutor = libros.stream()
                .filter(libro -> libro.getAutor() == null)
                .collect(Collectors.toList());

        if (!librosConAutor.isEmpty()) {
            System.out.println("\n--- Libros con autor ---");
            librosConAutor.stream()
                    .sorted(Comparator.comparing(libro -> libro.getAutor().getNombreAutor()))
                    .forEach(System.out::println);
        }

        if (!librosSinAutor.isEmpty()) {
            System.out.println("\n--- Libros sin autor ---");
            librosSinAutor.stream()
                    .sorted(Comparator.comparing(Libro::getTitulo)).forEach(System.out::println);
        }

        System.out.println("\nTotal de libros: " + libros.size());
    }

    private void listarAutoresRegistrados() {
        autores = autorRepository.findAll();

        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados en la base de datos.");
            return;
        }

        autores.stream()
                .sorted(Comparator.comparing(Autor::getNombreAutor))
                .forEach(System.out::println);
        System.out.println("Total de autores:"+autores.size());
    }

    private void listarAutoresVivosEnDeterminadoAnio() {
        System.out.println("Ingrese el año por el que desea filtrar los autores (ej: 1950):");
        var anio = teclado.nextInt();
        teclado.nextLine();

        try {
            List<Autor> autoresVivos = autorRepository.findAutoresVivosEnAnioOrdered(anio);

            if (autoresVivos.isEmpty()) {
                System.out.println("No se encontraron autores vivos en el año "+anio);
                return;
            }

            autoresVivos.stream().forEach(System.out::println);
            System.out.println("Total de autores encontrados: "+autoresVivos.size());
        } catch (NumberFormatException e) {
            System.out.println("Debe ingresar un año valido (numero entero).");
        }
    }

    private void listarLibrosPorIdioma() {
        System.out.println("Escriba el idioma por el que desea filtrar los libros (ej: en):");
        var idioma = teclado.nextLine().trim().toLowerCase();

        if (idioma.isEmpty()) {
            System.out.println("El idioma no puede estar vacío.");
            return;
        }

        List<Libro> libros = libroRepositorio.findByIdiomasContainsIgnoreCase(idioma);

        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros en el idioma: " + idioma);
            return;
        }

        List<Libro> librosConAutor = libros.stream()
                .filter(libro -> libro.getAutor() != null)
                .collect(Collectors.toList());

        List<Libro> librosSinAutor = libros.stream()
                .filter(libro -> libro.getAutor() == null)
                .collect(Collectors.toList());

        if (!librosConAutor.isEmpty()) {
            System.out.println("\n--- Libros con autor ---");
            librosConAutor.stream()
                    .sorted(Comparator.comparing(libro -> libro.getAutor().getNombreAutor()))
                    .forEach(System.out::println);
        }

        if (!librosSinAutor.isEmpty()) {
            System.out.println("\n--- Libros sin autor ---");
            librosSinAutor.forEach(libro ->
                    System.out.println("Título: " + libro.getTitulo() + " (Sin información de autor)"));
        }

        System.out.println("\nTotal de libros encontrados: " + libros.size());
    }
}
