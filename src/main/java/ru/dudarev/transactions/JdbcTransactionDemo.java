package ru.dudarev.transactions;

import java.util.List;

public class JdbcTransactionDemo {

    public static void main(String[] args) {

        LibraryManager manager = new LibraryManager();

        System.out.println("========================================");
        System.out.println("   УПРАВЛЕНИЕ ТРАНЗАКЦИЯМИ В JDBC");
        System.out.println("========================================");

        System.out.println("\n1. ИСХОДНОЕ СОСТОЯНИЕ");

        System.out.println("Доступно экземпляров книги №1: " + manager.getAvailableCopies(1));

        System.out.println("\n2. ВЫДАЧА КНИГИ");

        boolean borrowed = manager.borrowBook(1, 1);

        System.out.println("Выдача книги №1 читателю №1: " + borrowed);

        System.out.println("Доступно экземпляров после выдачи: " + manager.getAvailableCopies(1));

        System.out.println("\n3. ВЫДАЧА НЕДОСТУПНОЙ КНИГИ");

        boolean unavailableBorrow = manager.borrowBook(3, 1);

        System.out.println("Выдача книги №3: " + unavailableBorrow);

        System.out.println("Доступно экземпляров книги №3: " + manager.getAvailableCopies(3));

        System.out.println("\n4. ПРОВЕРКА НЕСУЩЕСТВУЮЩЕЙ КНИГИ");

        boolean invalidBook = manager.borrowBook(999, 1);

        System.out.println("Выдача несуществующей книги: " + invalidBook);

        System.out.println("\n5. АКТИВНЫЕ ВЫДАЧИ");

        List<BookLoan> activeLoans = manager.getActiveLoans();

        for (BookLoan loan : activeLoans) {
            System.out.println(loan);
        }

        System.out.println("\n6. ВОЗВРАТ КНИГИ");

        int loanId = activeLoans.stream()
                .filter(loan ->
                        loan.getBookId() == 1 &&
                                loan.getReaderId() == 1
                )
                .mapToInt(BookLoan::getId)
                .findFirst()
                .orElse(-1);

        boolean returned = loanId > 0 && manager.returnBook(loanId);

        System.out.println("ID выдачи: " + loanId);
        System.out.println("Возврат книги: " + returned);

        System.out.println("Доступно экземпляров после возврата: " + manager.getAvailableCopies(1));

        System.out.println("\n7. ПОВТОРНЫЙ ВОЗВРАТ");

        boolean repeatedReturn = loanId > 0 && manager.returnBook(loanId);

        System.out.println("Повторный возврат книги: " + repeatedReturn);
        System.out.println("\n8. ИТОГОВОЕ СОСТОЯНИЕ");

        System.out.println("Доступно экземпляров книги №1: " + manager.getAvailableCopies(1));

        System.out.println("Количество активных выдач: " + manager.getActiveLoans().size());

        System.out.println("\nДемонстрация завершена.");
    }
}
