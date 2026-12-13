package ru.dudarev.jdbc.patterns;

import ru.dudarev.jdbc.patterns.config.DataSourceConfig;
import ru.dudarev.jdbc.patterns.dao.AuthorDao;
import ru.dudarev.jdbc.patterns.dao.BookDao;
import ru.dudarev.jdbc.patterns.dao.LoanDao;
import ru.dudarev.jdbc.patterns.dao.ReaderDao;
import ru.dudarev.jdbc.patterns.dao.jdbc.JdbcAuthorDao;
import ru.dudarev.jdbc.patterns.dao.jdbc.JdbcBookDao;
import ru.dudarev.jdbc.patterns.dao.jdbc.JdbcLoanDao;
import ru.dudarev.jdbc.patterns.dao.jdbc.JdbcReaderDao;
import ru.dudarev.jdbc.patterns.dto.LibraryStatistics;
import ru.dudarev.jdbc.patterns.model.Book;
import ru.dudarev.jdbc.patterns.service.LibraryService;

import javax.sql.DataSource;
import java.util.List;

public class LibraryApplication {

    public static void main(String[] args) {

        try (DataSourceConfig config = new DataSourceConfig()) {

            DataSource dataSource = config.getDataSource();

            BookDao bookDao = new JdbcBookDao(dataSource);
            AuthorDao authorDao = new JdbcAuthorDao(dataSource);
            ReaderDao readerDao = new JdbcReaderDao(dataSource);
            LoanDao loanDao = new JdbcLoanDao(dataSource);

            LibraryService libraryService = new LibraryService(
                    dataSource,
                    bookDao,
                    authorDao,
                    readerDao,
                    loanDao
            );

            System.out.println("========================================");
            System.out.println("       PATTERNS LIBRARY APPLICATION");
            System.out.println("========================================");

            List<Book> books = libraryService.findAllBooks();

            System.out.println("\nВсего книг в библиотеке: " + books.size());

            System.out.println("\nПервые 5 книг:");

            books.stream()
                    .limit(5)
                    .forEach(System.out::println);

            LibraryStatistics statistics = libraryService.getStatistics();

            System.out.println("\nСтатистика библиотеки:");
            System.out.println(statistics);

            System.out.println("\n========================================");
            System.out.println("       APPLICATION FINISHED");
            System.out.println("========================================");
        }
    }
}
