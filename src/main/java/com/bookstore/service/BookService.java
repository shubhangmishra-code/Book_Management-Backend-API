package com.bookstore.service;

import com.bookstore.dto.BookDTO;
import com.bookstore.dto.BookResponseDTO;
import com.bookstore.entity.Book;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    public Page<BookResponseDTO> getAllBooks(String search, Pageable pageable) {
        Page<Book> books;

        if (search != null && !search.isEmpty()) {
            books = bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
                    search, search, pageable);
        } else {
            books = bookRepository.findAll(pageable);
        }

        List<BookResponseDTO> dtos = books.getContent().stream()
                .map(this::mapToDTO)
                .toList();

        return new PageImpl<>(dtos, pageable, books.getTotalElements());
    }

    public BookResponseDTO getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        return mapToDTO(book);
    }

    public BookResponseDTO addBook(BookDTO bookDTO) {
        // Check if ISBN already exists
        if (bookRepository.findByIsbn(bookDTO.isbn()).isPresent()) {
            throw new IllegalArgumentException("Book with ISBN " + bookDTO.isbn() + " already exists");
        }

        Book book = Book.builder()
                .title(bookDTO.title())
                .author(bookDTO.author())
                .genre(bookDTO.genre())
                .isbn(bookDTO.isbn())
                .price(bookDTO.price())
                .description(bookDTO.description())
                .stockQuantity(bookDTO.stockQuantity())
                .imageUrl(bookDTO.imageUrl())
                .build();

        Book savedBook = bookRepository.save(book);
        return mapToDTO(savedBook);
    }

    public BookResponseDTO updateBook(Long id, BookDTO bookDTO) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        book.setTitle(bookDTO.title());
        book.setAuthor(bookDTO.author());
        book.setGenre(bookDTO.genre());
        book.setPrice(bookDTO.price());
        book.setDescription(bookDTO.description());
        book.setStockQuantity(bookDTO.stockQuantity());
        book.setImageUrl(bookDTO.imageUrl());
        book.setUpdatedAt(System.currentTimeMillis());

        Book updatedBook = bookRepository.save(book);
        return mapToDTO(updatedBook);
    }

    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        bookRepository.delete(book);
    }

    public Page<BookResponseDTO> searchBooksByGenre(String genre, Pageable pageable) {
        Page<Book> books = bookRepository.findByGenreContainingIgnoreCase(genre, pageable);
        List<BookResponseDTO> dtos = books.getContent().stream()
                .map(this::mapToDTO)
                .toList();
        return new PageImpl<>(dtos, pageable, books.getTotalElements());
    }

    private BookResponseDTO mapToDTO(Book book) {
        return new BookResponseDTO(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getGenre(),
                book.getIsbn(),
                book.getPrice(),
                book.getDescription(),
                book.getStockQuantity(),
                book.getImageUrl(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }
}
