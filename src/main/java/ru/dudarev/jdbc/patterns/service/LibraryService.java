package ru.dudarev.jdbc.patterns.service;

import ru.dudarev.jdbc.patterns.dao.AuthorDao;
import ru.dudarev.jdbc.patterns.dao.BookDao;
import ru.dudarev.jdbc.patterns.dao.LoanDao;
import ru.dudarev.jdbc.patterns.dao.ReaderDao;
import ru.dudarev.jdbc.patterns.dto.BookSearchCriteria;
import ru.dudarev.jdbc.patterns.dto.LibraryStatistics;
import ru.dudarev.jdbc.patterns.exception.DataAccessException;
import ru.dudarev.jdbc.patterns.model.Author;
import ru.dudarev.jdbc.patterns.model.Book;
import ru.dudarev.jdbc.patterns.model.BookLoan;
import ru.dudarev.jdbc.patterns.model.Reader;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LibraryService {

    private static final Logger LOGGER = Logger.getLogger(LibraryService.class.getName());

    private static final int LOAN_PERIOD_DAYS = 14;

    private final DataSource dataSource;
    private final BookDao bookDao;
    private final AuthorDao authorDao;
    private final ReaderDao readerDao;
    private final LoanDao loanDao;

    public LibraryService(
            DataSource dataSource,
            BookDao bookDao,
            AuthorDao authorDao,
            ReaderDao readerDao,
            LoanDao loanDao
    ) {
        this.dataSource = dataSource;
        this.bookDao = bookDao;
        this.authorDao = authorDao;
        this.readerDao = readerDao;
        this.loanDao = loanDao;
    }


    public Optional<Book> findBookById(int id) {
        return bookDao.findById(id);
    }

    public Optional<Book> findBookByIsbn(String isbn) {
        return bookDao.findByIsbn(isbn);
    }

    public List<Book> findAllBooks() {
        return bookDao.findAll();
    }

    public List<Book> findBooksByAuthor(int authorId) {
        return bookDao.findByAuthorId(authorId);
    }

    public List<Book> searchBooks(BookSearchCriteria criteria) {
        return bookDao.search(criteria);
    }

    public int createBook(Book book) {
        if (book.getAuthor() == null) {
            throw new IllegalArgumentException("Book author must not be null");
        }

        if (authorDao.findById(book.getAuthor().getId()).isEmpty()) {
            throw new IllegalArgumentException("Author not found");
        }

        return bookDao.save(book);
    }

    public boolean updateBook(Book book) {
        if (book.getAuthor() == null || authorDao.findById(book.getAuthor().getId()).isEmpty()) {
            throw new IllegalArgumentException("Author not found");
        }

        return bookDao.update(book);
    }

    public boolean deleteBook(int id) {
        return bookDao.deleteById(id);
    }


    public Optional<Author> findAuthorById(int id) {
        return authorDao.findById(id);
    }

    public Optional<Author> findAuthorByName(String name) {
        return authorDao.findByName(name);
    }

    public List<Author> findAllAuthors() {
        return authorDao.findAll();
    }

    public int createAuthor(Author author) {
        return authorDao.save(author);
    }

    public boolean updateAuthor(Author author) {
        return authorDao.update(author);
    }

    public boolean deleteAuthor(int id) {
        return authorDao.deleteById(id);
    }

    public Optional<Reader> findReaderById(int id) {
        return readerDao.findById(id);
    }

    public Optional<Reader> findReaderByEmail(String email) {
        return readerDao.findByEmail(email);
    }

    public List<Reader> findAllReaders() {
        return readerDao.findAll();
    }

    public int createReader(Reader reader) {
        return readerDao.save(reader);
    }

    public boolean updateReader(Reader reader) {
        return readerDao.update(reader);
    }

    public boolean deleteReader(int id) {
        return readerDao.deleteById(id);
    }

    public Optional<BookLoan> findLoanById(int id) {
        return loanDao.findById(id);
    }

    public List<BookLoan> findAllLoans() {
        return loanDao.findAll();
    }

    public List<BookLoan> findActiveLoansByReader(int readerId) {
        return loanDao.findActiveByReaderId(readerId);
    }

    public List<BookLoan> findActiveLoansByBook(int bookId) {
        return loanDao.findActiveByBookId(bookId);
    }

    public List<BookLoan> findOverdueLoans() {
        return loanDao.findOverdueLoans();
    }

    public int countActiveLoansByReader(int readerId) {
        return loanDao.countActiveByReaderId(readerId);
    }

    public boolean deleteLoan(int id) {
        return loanDao.deleteById(id);
    }

    public int borrowBook(int bookId, int readerId) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            try {
                Book book = bookDao.findByIdForUpdate(connection, bookId).orElseThrow(() ->
                                new IllegalArgumentException("Book not found: " + bookId));

                if (readerDao.findById(readerId).isEmpty()) {
                    throw new IllegalArgumentException("Reader not found: " + readerId);
                }

                if (book.getAvailableCopies() <= 0) {
                    throw new IllegalStateException("No available copies of the book");
                }

                LocalDate dueDate = LocalDate.now().plusDays(LOAN_PERIOD_DAYS);

                bookDao.updateAvailableCopies(connection, bookId, book.getAvailableCopies() - 1);

                int loanId = loanDao.save(connection, bookId, readerId, dueDate);

                connection.commit();

                LOGGER.info("Book borrowed. Book ID: " + bookId + ", reader ID: " + readerId
                        + ", loan ID: " + loanId);

                return loanId;

            } catch (Exception exception) {
                rollback(connection, exception);
                throw exception;
            }

        } catch (SQLException exception) {
            throw new DataAccessException("Failed to borrow book", exception);
        }
    }

    public void returnBook(int loanId) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            try {
                BookLoan loan = loanDao.findByIdForUpdate(connection, loanId).orElseThrow(() ->
                                new IllegalArgumentException("Loan not found: " + loanId));

                if (!"BORROWED".equals(loan.getStatus())) {
                    throw new IllegalStateException("Loan has already been returned");
                }

                Book book = bookDao.findByIdForUpdate(connection, loan.getBookId()).orElseThrow(() ->
                                new IllegalStateException("Book not found: " + loan.getBookId()));

                loanDao.returnLoan(connection, loanId);

                bookDao.updateAvailableCopies(connection, book.getId(), book.getAvailableCopies() + 1);

                connection.commit();

                LOGGER.info("Book returned. Loan ID: " + loanId);

            } catch (Exception exception) {
                rollback(connection, exception);
                throw exception;
            }

        } catch (SQLException exception) {
            throw new DataAccessException("Failed to return book", exception);
        }
    }

    public LibraryStatistics getStatistics() {
        List<Book> books = bookDao.findAll();
        List<Reader> readers = readerDao.findAll();
        List<BookLoan> loans = loanDao.findAll();

        int availableCopies = books.stream()
                .mapToInt(Book::getAvailableCopies)
                .sum();

        int activeLoans = (int) loans.stream()
                .filter(loan -> "BORROWED".equals(loan.getStatus()))
                .count();

        int overdueLoans = (int) loans.stream()
                .filter(BookLoan::isOverdue)
                .count();

        return new LibraryStatistics(books.size(), availableCopies, readers.size(), activeLoans, overdueLoans);
    }

    private void rollback(Connection connection, Exception originalException) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            originalException.addSuppressed(rollbackException);

            LOGGER.log(Level.SEVERE, "Failed to rollback transaction", rollbackException
            );
        }
    }
}
