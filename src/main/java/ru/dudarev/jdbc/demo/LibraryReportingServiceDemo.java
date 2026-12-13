package ru.dudarev.jdbc.demo;

import ru.dudarev.jdbc.model.GenreStatistics;
import ru.dudarev.jdbc.model.MonthlyReport;
import ru.dudarev.jdbc.model.ReaderActivity;
import ru.dudarev.jdbc.service.LibraryReportingService;

import java.time.YearMonth;
import java.util.List;

public class LibraryReportingServiceDemo {

    public static void main(String[] args) {
        LibraryReportingService service = new LibraryReportingService();

        try {
            System.out.println("========================================");
            System.out.println("       LIBRARY REPORTING SERVICE");
            System.out.println("========================================");

            System.out.println("\n1. ЕЖЕМЕСЯЧНЫЙ ОТЧЁТ");

            YearMonth currentMonth = YearMonth.now();
            MonthlyReport monthlyReport = service.getMonthlyReport(currentMonth);

            System.out.println("Месяц: " + monthlyReport.month());
            System.out.println("Количество выдач: " + monthlyReport.booksIssued());
            System.out.println("Количество возвратов: " + monthlyReport.booksReturned());

            System.out.println("\n2. СТАТИСТИКА ПО ЖАНРАМ");

            List<GenreStatistics> genreStatistics = service.getGenreStatistics();

            if (genreStatistics.isEmpty()) {
                System.out.println("Книги отсутствуют.");
            } else {
                for (GenreStatistics statistics : genreStatistics) {
                    System.out.println(
                            "Жанр: " + statistics.genre()
                                    + ", книг: " + statistics.bookCount()
                                    + ", всего экземпляров: "
                                    + statistics.totalCopies()
                                    + ", доступно: "
                                    + statistics.availableCopies()
                    );
                }
            }

            System.out.println("\n3. АКТИВНОСТЬ ЧИТАТЕЛЕЙ");

            List<ReaderActivity> readerActivities = service.getReaderActivity();

            if (readerActivities.isEmpty()) {
                System.out.println("Зарегистрированных читателей нет.");
            } else {
                for (ReaderActivity activity : readerActivities) {
                    System.out.println(
                            "Читатель: " + activity.readerName()
                                    + ", email: " + activity.readerEmail()
                                    + ", всего выдач: " + activity.totalLoans()
                                    + ", возвращено: " + activity.returnedLoans()
                                    + ", активно: " + activity.activeLoans()
                    );
                }
            }

            System.out.println("\n========================================");
            System.out.println("       ОТЧЁТЫ СФОРМИРОВАНЫ");
            System.out.println("========================================");

        } catch (Exception e) {
            System.err.println("Ошибка формирования отчётов: "
                    + e.getMessage());
            e.printStackTrace();
        }
    }
}
