package ru.dudarev.jdbc.model;

public record ReaderActivity(
        int readerId,
        String readerName,
        String readerEmail,
        long totalLoans,
        long returnedLoans,
        long activeLoans
) {
}
