package ru.dudarev.jdbc.patterns;

import ru.dudarev.jdbc.patterns.config.DataSourceConfig;
import ru.dudarev.jdbc.patterns.dao.*;
import ru.dudarev.jdbc.patterns.dao.jdbc.*;
import ru.dudarev.jdbc.patterns.model.*;
import ru.dudarev.jdbc.patterns.service.LibraryService;

import javax.sql.DataSource;

public class LibraryTransactionTest {

    public static void main(String[] args) {

        try (DataSourceConfig config = new DataSourceConfig()) {

            DataSource dataSource = config.getDataSource();

            AuthorDao authorDao = new JdbcAuthorDao(dataSource);
            BookDao bookDao = new JdbcBookDao(dataSource);
            ReaderDao readerDao = new JdbcReaderDao(dataSource);
            LoanDao loanDao = new JdbcLoanDao(dataSource);

            LibraryService service = new LibraryService(dataSource, bookDao, authorDao, readerDao, loanDao);

            int authorId = 0;
            int readerId = 0;
            int bookId = 0;

            try {
                authorId = authorDao.save(new Author(0, "Transaction Test Author"));
                readerId = readerDao.save(new Reader(0, "Transaction Test Reader",
                        "transaction-test@example.com"));

                bookId = bookDao.save(new Book(
                        0, "TRANSACTION-TEST-001", "Transaction Test Book",
                        new Author(authorId, "Transaction Test Author"),
                        Genre.FICTION, 2026, "Temporary test book", 1, 1
                ));

                System.out.println("До выдачи: " + bookDao.findById(bookId).orElseThrow().getAvailableCopies());

                int loanId = service.borrowBook(bookId, readerId);

                System.out.println("После выдачи: " + bookDao.findById(bookId).orElseThrow().getAvailableCopies());

                service.returnBook(loanId);

                System.out.println("После возврата: " + bookDao.findById(bookId).orElseThrow().getAvailableCopies());

                System.out.println("Статус выдачи: " + loanDao.findById(loanId).orElseThrow().getStatus());

            } finally {
                if (bookId != 0) {
                    bookDao.deleteById(bookId);
                }
                if (readerId != 0) {
                    readerDao.deleteById(readerId);
                }
                if (authorId != 0) {
                    authorDao.deleteById(authorId);
                }
            }
        }
    }
}
