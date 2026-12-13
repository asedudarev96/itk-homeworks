package ru.dudarev.transactions;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class LibraryManagementSystem {

    private final Map<String, Book> booksByIsbn = new HashMap<>();
    private final Map<String, Reader> readersById = new HashMap<>();
    private final Map<String, List<Book>> borrowedBooks = new HashMap<>();
    private final List<LoanRecord> loanRecords = new ArrayList<>();

    public synchronized boolean addBook(Book book) {

        if (book == null || booksByIsbn.containsKey(book.getIsbn())) {
            return false;
        }

        booksByIsbn.put(book.getIsbn(), book);

        return true;
    }

    public synchronized boolean registerReader(Reader reader) {

        if (reader == null || readersById.containsKey(reader.getReaderId())) {
            return false;
        }

        readersById.put(reader.getReaderId(), reader);

        return true;
    }

    public synchronized boolean borrowBook(String isbn, String readerId, int days) {

        if (isbn == null || readerId == null || days <= 0) {
            return false;
        }

        Book book = booksByIsbn.get(isbn);
        Reader reader = readersById.get(readerId);

        if (book == null || reader == null) {
            return false;
        }

        if (book.getStatus() != BookStatus.AVAILABLE) {
            return false;
        }

        book.setStatus(BookStatus.BORROWED);
        book.setBorrowedBy(readerId);
        book.setDueDate(LocalDate.now().plusDays(days));

        borrowedBooks.computeIfAbsent(readerId, key -> new ArrayList<>()).add(book);

        loanRecords.add(new LoanRecord(isbn, readerId, LocalDate.now(), null));

        return true;
    }

    public synchronized boolean returnBook(String isbn) {

        if (isbn == null) {
            return false;
        }

        Book book = booksByIsbn.get(isbn);

        if (book == null || book.getStatus() != BookStatus.BORROWED) {
            return false;
        }

        String readerId = book.getBorrowedBy();

        List<Book> readerBooks = borrowedBooks.get(readerId);

        if (readerBooks != null) {
            readerBooks.remove(book);

            if (readerBooks.isEmpty()) {
                borrowedBooks.remove(readerId);
            }
        }

        book.setStatus(BookStatus.AVAILABLE);
        book.setBorrowedBy(null);
        book.setDueDate(null);

        for (int i = loanRecords.size() - 1; i >= 0; i--) {

            LoanRecord record = loanRecords.get(i);

            if (record.getIsbn().equals(isbn) && record.getReaderId().equals(readerId) && record.isActive()) {

                record.setReturnedDate(LocalDate.now());
                break;
            }
        }

        return true;
    }

    public synchronized Book findBook(String isbn) {
        return booksByIsbn.get(isbn);
    }

    public synchronized Reader findReader(String readerId) {
        return readersById.get(readerId);
    }

    public synchronized List<Book> getAllBooks() {
        return new ArrayList<>(booksByIsbn.values());
    }

    public synchronized List<Reader> getAllReaders() {
        return new ArrayList<>(readersById.values());
    }

    public synchronized List<Book> getBorrowedBooks(String readerId) {

        return new ArrayList<>(borrowedBooks.getOrDefault(readerId, List.of()));
    }

    public synchronized List<LoanRecord> getLoanRecords() {
        return new ArrayList<>(loanRecords);
    }

    public synchronized List<Book> findBooksByTitle(String title) {

        if (title == null) {
            return List.of();
        }

        List<Book> result = new ArrayList<>();

        for (Book book : booksByIsbn.values()) {

            if (book.getTitle().toLowerCase().contains(title.toLowerCase())) {

                result.add(book);
            }
        }

        return result;
    }

    public synchronized List<Book> findBooksByGenre(Genre genre) {

        List<Book> result = new ArrayList<>();

        for (Book book : booksByIsbn.values()) {

            if (book.getGenre() == genre) {
                result.add(book);
            }
        }

        return result;
    }

    public synchronized Map<Genre, Integer> getGenreStatistics() {

        Map<Genre, Integer> statistics = new TreeMap<>();

        for (Genre genre : Genre.values()) {
            statistics.put(genre, 0);
        }

        for (Book book : booksByIsbn.values()) {

            statistics.merge(book.getGenre(), 1, Integer::sum);
        }

        return statistics;
    }

    public synchronized boolean removeBook(String isbn) {

        Book book = booksByIsbn.get(isbn);

        if (book == null || book.getStatus() == BookStatus.BORROWED) {
            return false;
        }

        booksByIsbn.remove(isbn);

        return true;
    }

    public synchronized boolean removeReader(String readerId) {

        if (borrowedBooks.containsKey(readerId)) {
            return false;
        }

        return readersById.remove(readerId) != null;
    }

    public synchronized void printLibraryStatistics() {

        System.out.println("Книг: " + booksByIsbn.size());
        System.out.println("Читателей: " + readersById.size());
        System.out.println("Записей выдачи: " + loanRecords.size());

        long activeLoans = loanRecords.stream().filter(LoanRecord::isActive).count();

        System.out.println("Активных выдач: " + activeLoans);
    }

    public static void main(String[] args) {

        LibraryManagementSystem library = new LibraryManagementSystem();

        Book book = new Book(
                "978-5-17-090123-4",
                "Война и мир",
                "Лев Толстой",
                Genre.FICTION,
                1869,
                "Роман-эпопея"
        );

        Reader reader = new Reader(
                "R001",
                "Алексей Иванов",
                ReaderType.STUDENT,
                "ivanov@example.com",
                LocalDate.now()
        );

        library.addBook(book);
        library.registerReader(reader);

        System.out.println("Выдача: " + library.borrowBook(book.getIsbn(), reader.getReaderId(), 14));

        System.out.println("Статус книги: " + book.getStatus());

        System.out.println("Возврат: " + library.returnBook(book.getIsbn()));

        System.out.println("Статус книги: " + book.getStatus());

        library.printLibraryStatistics();
    }
}

