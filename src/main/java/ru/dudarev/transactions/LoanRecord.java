package ru.dudarev.transactions;

import java.time.LocalDate;

public class LoanRecord {

    private final String isbn;
    private final String readerId;
    private final LocalDate borrowedDate;

    private LocalDate returnedDate;

    public LoanRecord(String isbn, String readerId, LocalDate borrowedDate, LocalDate returnedDate) {
        this.isbn = isbn;
        this.readerId = readerId;
        this.borrowedDate = borrowedDate;
        this.returnedDate = returnedDate;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getReaderId() {
        return readerId;
    }

    public LocalDate getBorrowedDate() {
        return borrowedDate;
    }

    public LocalDate getReturnedDate() {
        return returnedDate;
    }

    public void setReturnedDate(LocalDate returnedDate) {
        this.returnedDate = returnedDate;
    }

    public boolean isActive() {
        return returnedDate == null;
    }

    @Override
    public String toString() {
        return "LoanRecord{" +
                "isbn='" + isbn + '\'' +
                ", readerId='" + readerId + '\'' +
                ", borrowedDate=" + borrowedDate +
                ", returnedDate=" + returnedDate +
                '}';
    }
}

