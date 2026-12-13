package ru.dudarev.jdbc.patterns.dto;

public class LibraryStatistics {

    private final int totalBooks;
    private final int availableCopies;
    private final int totalReaders;
    private final int activeLoans;
    private final int overdueLoans;

    public LibraryStatistics(
            int totalBooks,
            int availableCopies,
            int totalReaders,
            int activeLoans,
            int overdueLoans
    ) {
        this.totalBooks = totalBooks;
        this.availableCopies = availableCopies;
        this.totalReaders = totalReaders;
        this.activeLoans = activeLoans;
        this.overdueLoans = overdueLoans;
    }

    public int getTotalBooks() {
        return totalBooks;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public int getTotalReaders() {
        return totalReaders;
    }

    public int getActiveLoans() {
        return activeLoans;
    }

    public int getOverdueLoans() {
        return overdueLoans;
    }

    @Override
    public String toString() {
        return "LibraryStatistics{" +
                "totalBooks=" + totalBooks +
                ", availableCopies=" + availableCopies +
                ", totalReaders=" + totalReaders +
                ", activeLoans=" + activeLoans +
                ", overdueLoans=" + overdueLoans +
                '}';
    }
}
