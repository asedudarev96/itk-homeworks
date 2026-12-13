package ru.dudarev.jdbc.service;

import ru.dudarev.jdbc.ProductionConfig;
import ru.dudarev.jdbc.config.DatabaseConnection;
import ru.dudarev.jdbc.dao.BookDao;
import ru.dudarev.jdbc.dao.BookLoanDao;
import ru.dudarev.jdbc.dao.ReaderDao;
import ru.dudarev.jdbc.model.Book;
import ru.dudarev.jdbc.model.BookLoan;
import ru.dudarev.jdbc.model.Reader;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class LibraryService {

    private static final int LOAN_PERIOD_DAYS = 14;

    private final BookDao bookDao;
    private final ReaderDao readerDao;
    private final BookLoanDao bookLoanDao;
    private final ProductionConfig productionConfig;

    public LibraryService() {
        this.bookDao = new BookDao();
        this.readerDao = new ReaderDao();
        this.bookLoanDao = new BookLoanDao();
        this.productionConfig = new ProductionConfig();
    }

    public int borrowBook(int bookId, int readerId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                Book book = bookDao.findByIdForUpdate(connection, bookId).orElseThrow(() ->
                        new IllegalArgumentException("Книга с ID " + bookId + " не найдена"));

                Reader reader = readerDao.findById(readerId).orElseThrow(() ->
                        new IllegalArgumentException("Читатель с ID " + readerId + " не найден"));

                if (book.getAvailableCopies() <= 0) {
                    throw new IllegalStateException("Нет доступных экземпляров книги: " + book.getTitle());
                }

                int newAvailableCopies = book.getAvailableCopies() - 1;

                if (!bookDao.updateAvailableCopies(connection, bookId, newAvailableCopies)) {
                    throw new SQLException("Не удалось обновить количество доступных экземпляров");
                }

                LocalDate dueDate = LocalDate.now().plusDays(LOAN_PERIOD_DAYS);

                int loanId = bookLoanDao.save(connection, bookId, readerId, dueDate);

                connection.commit();

                productionConfig.invalidateBook(bookId);

                return loanId;

            } catch (Exception exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public void returnBook(int loanId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                BookLoan loan = bookLoanDao.findByIdForUpdate(connection, loanId).orElseThrow(() ->
                        new IllegalArgumentException("Выдача с ID " + loanId + " не найдена"));

                if (!"BORROWED".equals(loan.getStatus())) {
                    throw new IllegalStateException("Книга уже возвращена");
                }

                Book book = bookDao.findByIdForUpdate(connection, loan.getBookId()).orElseThrow(() ->
                        new IllegalStateException("Книга для выдачи не найдена"));

                if (!bookLoanDao.returnLoan(connection, loanId)) {
                    throw new SQLException("Не удалось обновить статус выдачи");
                }

                int newAvailableCopies = book.getAvailableCopies() + 1;

                if (!bookDao.updateAvailableCopies(connection, book.getId(), newAvailableCopies)) {
                    throw new SQLException("Не удалось обновить количество доступных экземпляров");
                }

                connection.commit();

                productionConfig.invalidateBook(book.getId());

            } catch (Exception exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public Optional<Book> findBookById(int id) throws SQLException {
        return productionConfig.getBookById(id);
    }

    public List<Book> findAllBooks() throws SQLException {
        return bookDao.findAll();
    }

    public int createBook(Book book) throws SQLException {
        return bookDao.save(book);
    }

    public boolean updateBook(Book book) throws SQLException {
        boolean updated = bookDao.update(book);

        if (updated) {
            productionConfig.invalidateBook(book.getId());
        }

        return updated;
    }

    public boolean deleteBook(int id) throws SQLException {
        boolean deleted = bookDao.deleteById(id);

        if (deleted) {
            productionConfig.invalidateBook(id);
        }

        return deleted;
    }

    public Optional<Reader> findReaderById(int id) throws SQLException {
        return readerDao.findById(id);
    }

    public List<Reader> findAllReaders() throws SQLException {
        return readerDao.findAll();
    }

    public List<BookLoan> findAllLoans() throws SQLException {
        return bookLoanDao.findAll();
    }

    public List<BookLoan> findOverdueLoans() throws SQLException {
        return bookLoanDao.findOverdueLoans();
    }

    private void rollback(Connection connection, Exception originalException) throws SQLException {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            originalException.addSuppressed(rollbackException);
        }
    }
    public int getBookCacheSize() {
        return productionConfig.getCacheSize();
    }
}
