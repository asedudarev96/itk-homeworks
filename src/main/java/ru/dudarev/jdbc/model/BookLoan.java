package ru.dudarev.jdbc.model;

import java.time.LocalDate;
import java.sql.Connection;

public class BookLoan {

    private final int id;
    private final int bookId;
    private final int readerId;
    private final LocalDate loanDate;
    private final LocalDate dueDate;
    private final LocalDate returnDate;
    private final String status;

    public BookLoan(
            int id,
            int bookId,
            int readerId,
            LocalDate loanDate,
            LocalDate dueDate,
            LocalDate returnDate,
            String status
    ) {
        this.id = id;
        this.bookId = bookId;
        this.readerId = readerId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getBookId() {
        return bookId;
    }

    public int getReaderId() {
        return readerId;
    }

    public LocalDate getLoanDate() {
        return loanDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public String getStatus() {
        return status;
    }

    public boolean isOverdue() {
        return "BORROWED".equals(status)
                && dueDate != null
                && dueDate.isBefore(LocalDate.now());
    }

    @Override
    public String toString() {
        return "BookLoan{" +
                "id=" + id +
                ", bookId=" + bookId +
                ", readerId=" + readerId +
                ", loanDate=" + loanDate +
                ", dueDate=" + dueDate +
                ", returnDate=" + returnDate +
                ", status='" + status + '\'' +
                '}';
    }
}
