package ru.dudarev.jdbc.demo;

import ru.dudarev.jdbc.model.Book;
import ru.dudarev.jdbc.service.AdvancedLibraryService;

import java.util.List;

public class AdvancedLibraryServiceDemo {

    public static void main(String[] args) {

        AdvancedLibraryService service = new AdvancedLibraryService();

        try {
            System.out.println("========================================");
            System.out.println("   ADVANCED LIBRARY SERVICE");
            System.out.println("========================================");

            System.out.println("\n1. ПОЛНОТЕКСТОВЫЙ ПОИСК");

            List<Book> searchResults = service.searchBooks("история", 10);

            if (searchResults.isEmpty()) {
                System.out.println("Книги по запросу не найдены.");
            } else {
                for (Book book : searchResults) {
                    System.out.println(book);
                }
            }

            System.out.println("\n2. ПРОСРОЧЕННЫЕ ВЫДАЧИ");

            List<AdvancedLibraryService.LoanNotification> overdueLoans = service.findOverdueLoans();

            if (overdueLoans.isEmpty()) {
                System.out.println("Просроченных выдач нет.");
            } else {
                for (AdvancedLibraryService.LoanNotification loan : overdueLoans) {
                    System.out.println(
                            "Читатель: " + loan.readerName()
                                    + ", книга: " + loan.bookTitle()
                                    + ", срок возврата: " + loan.dueDate()
                                    + ", просрочка: " + loan.overdueDays() + " дн."
                    );
                }
            }

            System.out.println("\n3. ПОПУЛЯРНОСТЬ АВТОРОВ");

            List<AdvancedLibraryService.AuthorPopularity> popularity = service.getAuthorPopularity(10);

            if (popularity.isEmpty()) {
                System.out.println("Данных о выдачах пока нет.");
            } else {
                for (AdvancedLibraryService.AuthorPopularity author : popularity) {
                    System.out.println("Автор: " + author.author() + ", количество выдач: " + author.loanCount());
                }
            }

            System.out.println("\n4. УВЕДОМЛЕНИЯ ЧИТАТЕЛЯМ");

            List<AdvancedLibraryService.LoanNotification> notifications = service.generateNotifications();

            if (notifications.isEmpty()) {
                System.out.println("Уведомлений нет.");
            } else {
                for (AdvancedLibraryService.LoanNotification notification : notifications) {
                    System.out.println("Email: " + notification.readerEmail());
                    System.out.println(notification.getMessage());
                    System.out.println("----------------------------------------");
                }
            }

            System.out.println("\n========================================");
            System.out.println("   АНАЛИЗ ЗАВЕРШЁН");
            System.out.println("========================================");

        } catch (Exception e) {
            System.err.println("Ошибка выполнения: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
