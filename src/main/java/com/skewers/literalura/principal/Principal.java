package com.skewers.literalura.principal;

import com.skewers.literalura.model.*;
import com.skewers.literalura.repository.AutoresRepository;
import com.skewers.literalura.repository.LibrosRepository;
import com.skewers.literalura.service.ConsumoAPI;
import com.skewers.literalura.service.ConvierteDatos;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoApi = new ConsumoAPI();
    private final String URL_BASE = "https://gutendex.com/books?search=";
    private final String URL_FIN = "%20great";
    private ConvierteDatos conversor = new ConvierteDatos();
    private LibrosRepository libroRepositorio;

    public Principal(){}

    public Principal(LibrosRepository librosRepository){
        this.libroRepositorio = librosRepository;
    }


    public void muestraMenu(){
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    1 - Buscar libro por titulo
                    2 - Buscar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                  
                    0 - Salir
                    """;
            System.out.println(menu);
            opcion = teclado.nextInt();
            teclado.nextLine();

            switch(opcion){
                case 1:
                    buscarLibros();
                    break;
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

            List<Libro> librosAGuardar = datos.resultados().stream()
                    .flatMap(datosLibro -> datosLibro.autores().stream()
                            .map(datosAutor -> new Libro(datosLibro, datosAutor)))
                    .collect(Collectors.toList());

            libroRepositorio.saveAll(librosAGuardar);

            System.out.println("Guardados " + librosAGuardar.size() + " libros");

        } catch (Exception e) {
            System.err.println("Error durante la búsqueda: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void testApiDirectamente() {
        try {
            // Prueba con una búsqueda fija primero
            String url = "https://gutendex.com/books?search=great+expectations";
            System.out.println("Probando URL: " + url);

            String json = consumoApi.obtenerDatos(url);
            System.out.println("Longitud del JSON: " + (json != null ? json.length() : 0));
            System.out.println("Primeros 500 caracteres:");
            System.out.println(json != null ? json.substring(0, Math.min(json.length(), 500)) : "NULL");

            // Intenta convertir
            Resultados datos = conversor.obtenerDatos(json, Resultados.class);
            System.out.println("¡Éxito! Libros encontrados: " + datos.resultados().size());

        } catch (Exception e) {
            System.err.println("Error en prueba: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
