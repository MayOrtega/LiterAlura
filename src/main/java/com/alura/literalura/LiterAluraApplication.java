package com.alura.literalura;

import com.alura.literalura.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Scanner;

@SpringBootApplication
public class LiterAluraApplication implements CommandLineRunner {

    private final BookService bookService;

    @Autowired
    public LiterAluraApplication(BookService bookService) {
        this.bookService = bookService;
    }

    public static void main(String[] args) {
        SpringApplication.run(LiterAluraApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        int option = -1;

        while (option != 0) {
            System.out.println("\n=====================================");
            System.out.println("        LITERALURA CATALOG           ");
            System.out.println("=====================================");
            System.out.println("1 - Buscar libro por título");
            System.out.println("2 - Listar libros registrados");
            System.out.println("3 - Listar autores registrados");
            System.out.println("4 - Listar autores vivos en un determinado año");
            System.out.println("5 - Listar libros por idioma");
            System.out.println("0 - Salir");
            System.out.println("=====================================");
            System.out.print("Elige una opción: ");
            
            try {
                option = Integer.parseInt(scanner.nextLine());
                
                switch (option) {
                    case 1:
                        System.out.print("Ingresa el nombre del libro a buscar: ");
                        String title = scanner.nextLine();
                        bookService.searchAndSaveBook(title);
                        break;
                    case 2:
                        bookService.listRegisteredBooks();
                        break;
                    case 3:
                        bookService.listRegisteredAuthors();
                        break;
                    case 4:
                        System.out.print("Ingresa el año: ");
                        int year = Integer.parseInt(scanner.nextLine());
                        bookService.listLivingAuthorsInYear(year);
                        break;
                    case 5:
                        System.out.print("Ingresa el idioma (ej. 'en', 'es', 'fr'): ");
                        String lang = scanner.nextLine();
                        bookService.listBooksByLanguage(lang);
                        break;
                    case 0:
                        System.out.println("Gracias por usar LiterAlura...");
                        break;
                    default:
                        System.out.println("Opción inválida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingresa un número válido.");
            } catch (Exception e) {
                System.out.println("Ocurrió un error: " + e.getMessage());
            }
        }
    }
}
