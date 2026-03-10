package com.alura.literalura.service;

import com.alura.literalura.dto.AuthorDTO;
import com.alura.literalura.dto.BookDTO;
import com.alura.literalura.dto.GutendexResponse;
import com.alura.literalura.model.Author;
import com.alura.literalura.model.Book;
import com.alura.literalura.repository.AuthorRepository;
import com.alura.literalura.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GutendexClient gutendexClient;

    @Autowired
    public BookService(BookRepository bookRepository, AuthorRepository authorRepository, GutendexClient gutendexClient) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.gutendexClient = gutendexClient;
    }

    @Transactional
    public void searchAndSaveBook(String title) {
        // Step 1: Check if book is already in DB
        Optional<Book> existingBook = bookRepository.findByTitleIgnoreCase(title);
        if (existingBook.isPresent()) {
            System.out.println("El libro ya se encuentra registrado en la base de datos.");
            System.out.println(existingBook.get());
            return;
        }

        // Step 2: Fetch from Gutendex
        GutendexResponse response = gutendexClient.searchBooksByTitle(title);
        
        if (response.results() == null || response.results().isEmpty()) {
            System.out.println("Libro no encontrado en la API Gutendex.");
            return;
        }

        // Step 3: Get the first result
        BookDTO bookDTO = response.results().get(0);
        
        // Double check against exact title since API search can be fuzzy
        Optional<Book> exactExistingBook = bookRepository.findByTitleIgnoreCase(bookDTO.title());
        if (exactExistingBook.isPresent()) {
            System.out.println("El libro ya se encuentra registrado en la base de datos.");
            return;
        }

        // Step 4: Map Author DTO to Entity
        Author author = null;
        if (bookDTO.authors() != null && !bookDTO.authors().isEmpty()) {
            AuthorDTO authorDTO = bookDTO.authors().get(0);
            
            // Check if author exists
            Optional<Author> existingAuthor = authorRepository.findByNameIgnoreCase(authorDTO.name());
            if (existingAuthor.isPresent()) {
                author = existingAuthor.get();
            } else {
                author = new Author(authorDTO.name(), authorDTO.birthYear(), authorDTO.deathYear());
                authorRepository.save(author);
            }
        }

        // Step 5: Map Book DTO to Entity and save
        String language = bookDTO.languages() != null && !bookDTO.languages().isEmpty() ? bookDTO.languages().get(0) : "unknown";
        Book book = new Book(bookDTO.title(), language, bookDTO.downloadCount(), author);
        
        bookRepository.save(book);

        System.out.println("Libro guardado exitosamente:");
        System.out.println(book);
    }

    public void listRegisteredBooks() {
        List<Book> books = bookRepository.findAll();
        if (books.isEmpty()) {
            System.out.println("No hay libros registrados.");
        } else {
            books.forEach(System.out::println);
        }
    }

    public void listRegisteredAuthors() {
        List<Author> authors = authorRepository.findAll();
        if (authors.isEmpty()) {
            System.out.println("No hay autores registrados.");
        } else {
            authors.forEach(System.out::println);
        }
    }

    public void listLivingAuthorsInYear(Integer year) {
        List<Author> authors = authorRepository.findAuthorsAliveInYear(year);
        if (authors.isEmpty()) {
            System.out.println("No se encontraron autores vivos en ese año.");
        } else {
            authors.forEach(System.out::println);
        }
    }

    public void listBooksByLanguage(String language) {
        List<Book> books = bookRepository.findByLanguageIgnoreCase(language);
        if (books.isEmpty()) {
            System.out.println("No se encontraron libros en ese idioma.");
        } else {
            books.forEach(System.out::println);
        }
    }
}
