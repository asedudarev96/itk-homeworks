package ru.dudarev.jdbc.model;

import java.time.YearMonth;

public record MonthlyReport(YearMonth month, long booksIssued, long booksReturned) {

}
