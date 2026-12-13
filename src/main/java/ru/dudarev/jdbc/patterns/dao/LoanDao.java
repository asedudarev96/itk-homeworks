package ru.dudarev.jdbc.patterns.dao;

import ru.dudarev.jdbc.patterns.model.BookLoan;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanDao {

    Optional<BookLoan> findById(int id);

    List<BookLoan> findAll();

    List<BookLoan> findActiveByReaderId(int readerId);

    List<BookLoan> findActiveByBookId(int bookId);

    List<BookLoan> findOverdueLoans();

    int save(int bookId, int readerId, LocalDate dueDate);

    boolean returnLoan(int loanId);

    int countActiveByReaderId(int readerId);

    boolean deleteById(int id);

    Optional<BookLoan> findByIdForUpdate(Connection connection, int id) throws SQLException;

    int save(Connection connection, int bookId, int readerId, LocalDate dueDate) throws SQLException;

    boolean returnLoan(Connection connection, int loanId) throws SQLException;
}
