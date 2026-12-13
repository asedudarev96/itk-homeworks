package ru.dudarev.map.task2;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

enum Genre {
    FICTION, SCIENCE, HISTORY, BIOGRAPHY,
    FANTASY, MYSTERY, ROMANCE, TECHNOLOGY
}

enum BookStatus {
    AVAILABLE, BORROWED, RESERVED, UNDER_MAINTENANCE
}

enum ReaderType {
    STUDENT, TEACHER, STAFF, EXTERNAL
}

class Book implements Comparable<Book> {

    private final String isbn;
    private String title;
    private String author;
    private Genre genre;
    private int publicationYear;
    private String description;

    private BookStatus status;
    private LocalDate dueDate;
    private String borrowedBy;
    private String reservedBy;

    public Book(String isbn, String title, String author, Genre genre, int publicationYear) {
        this(isbn, title, author, genre, publicationYear, "");
    }

    public Book(String isbn, String title, String author, Genre genre, int publicationYear, String description) {

        if (isbn == null || isbn.isBlank()
                || title == null || title.isBlank()
                || author == null || author.isBlank()
                || genre == null
                || publicationYear <= 0
                || publicationYear > LocalDate.now().getYear()) {
            throw new IllegalArgumentException("Некорректные данные книги");
        }

        this.isbn = isbn.trim();
        this.title = title.trim();
        this.author = author.trim();
        this.genre = genre;
        this.publicationYear = publicationYear;
        this.description = description == null ? "" : description.trim();
        this.status = BookStatus.AVAILABLE;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public Genre getGenre() {
        return genre;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public String getDescription() {
        return description;
    }

    public BookStatus getStatus() {
        return status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getBorrowedBy() {
        return borrowedBy;
    }

    public String getReservedBy() {
        return reservedBy;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Название не может быть пустым");
        }
        this.title = title.trim();
    }

    public void setAuthor(String author) {
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Автор не может быть пустым");
        }
        this.author = author.trim();
    }

    public void setGenre(Genre genre) {
        this.genre = Objects.requireNonNull(genre);
    }

    public void setPublicationYear(int year) {
        if (year <= 0 || year > LocalDate.now().getYear()) {
            throw new IllegalArgumentException("Некорректный год издания");
        }
        this.publicationYear = year;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public void setStatus(BookStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void setBorrowedBy(String borrowedBy) {
        this.borrowedBy = borrowedBy;
    }

    public void setReservedBy(String reservedBy) {
        this.reservedBy = reservedBy;
    }

    @Override
    public int compareTo(Book other) {
        int result = author.compareToIgnoreCase(other.author);

        if (result != 0) {
            return result;
        }

        result = title.compareToIgnoreCase(other.title);

        if (result != 0) {
            return result;
        }

        return isbn.compareTo(other.isbn);
    }

    @Override
    public String toString() {
        return String.format("%s - '%s' (%d) [%s, %s]", author, title, publicationYear, genre, status);
    }
}

class Reader {

    private final String readerId;
    private final String name;
    private final ReaderType type;
    private final String email;
    private final LocalDate registrationDate;

    private final Set<Genre> preferredGenres = new HashSet<>();

    public Reader(String readerId, String name, ReaderType type, String email) {

        if (readerId == null || readerId.isBlank()
                || name == null || name.isBlank()
                || type == null
                || email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Некорректные данные читателя");
        }

        this.readerId = readerId.trim();
        this.name = name.trim();
        this.type = type;
        this.email = email.trim();
        this.registrationDate = LocalDate.now();
    }

    public String getReaderId() {
        return readerId;
    }

    public String getName() {
        return name;
    }

    public ReaderType getType() {
        return type;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public Set<Genre> getPreferredGenres() {
        return Collections.unmodifiableSet(preferredGenres);
    }

    public void addPreferredGenre(Genre genre) {
        preferredGenres.add(Objects.requireNonNull(genre));
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %s", name, type, email);
    }
}

class LoanRecord {

    private final String isbn;
    private final String readerId;
    private final LocalDate borrowedDate;

    private LocalDate returnedDate;

    public LoanRecord(String isbn, String readerId) {
        this(isbn, readerId, LocalDate.now());
    }

    public LoanRecord(String isbn, String readerId, LocalDate borrowedDate) {
        this.isbn = Objects.requireNonNull(isbn);
        this.readerId = Objects.requireNonNull(readerId);
        this.borrowedDate = Objects.requireNonNull(borrowedDate);
    }

    public LoanRecord(LoanRecord source) {
        this.isbn = source.isbn;
        this.readerId = source.readerId;
        this.borrowedDate = source.borrowedDate;
        this.returnedDate = source.returnedDate;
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
        if (returnedDate != null && returnedDate.isBefore(borrowedDate)) {
            throw new IllegalArgumentException("Дата возврата не может быть раньше даты выдачи");
        }
        this.returnedDate = returnedDate;
    }

    public boolean isReturned() {
        return returnedDate != null;
    }

    @Override
    public String toString() {
        return String.format("Читатель: %s, выдача: %s, возврат: %s", readerId, borrowedDate,
                returnedDate == null ? "не возвращена" : returnedDate);
    }
}

public class LibraryManagementSystem {

    private final HashMap<String, Book> booksByIsbn;
    private final TreeMap<String, Book> booksByTitle;
    private final LinkedHashMap<String, Book> recentlyAddedBooks;
    private final EnumMap<Genre, List<Book>> booksByGenre;

    private final HashMap<String, Reader> readersById;
    private final TreeMap<ReaderType, List<Reader>> readersByType;
    private final HashMap<String, List<Book>> borrowedBooks;

    private final TreeMap<String, Reader> readersByName;
    private final HashMap<String, BigDecimal> finesByReader;
    private final HashMap<String, List<String>> notifications;
    private final List<LoanRecord> loanRecords;
    private final EnumMap<Genre, Integer> genreStatistics;

    private static final BigDecimal DAILY_FINE = new BigDecimal("50.00");

    private static final int RECORD_RETENTION_DAYS = 365;

    private final Clock clock;

    public LibraryManagementSystem() {
        this(Clock.systemDefaultZone());
    }

    public LibraryManagementSystem(Clock clock) {

        this.clock = Objects.requireNonNull(clock);

        booksByIsbn = new HashMap<>();
        booksByTitle = new TreeMap<>();
        recentlyAddedBooks = new LinkedHashMap<>();
        booksByGenre = new EnumMap<>(Genre.class);

        readersById = new HashMap<>();
        readersByType = new TreeMap<>();
        borrowedBooks = new HashMap<>();

        readersByName = new TreeMap<>();
        finesByReader = new HashMap<>();
        notifications = new HashMap<>();
        loanRecords = new ArrayList<>();
        genreStatistics = new EnumMap<>(Genre.class);

        for (Genre genre : Genre.values()) {
            booksByGenre.put(genre, new ArrayList<>());
            genreStatistics.put(genre, 0);
        }

        for (ReaderType type : ReaderType.values()) {
            readersByType.put(type, new ArrayList<>());
        }
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private String createTitleKey(Book book) {
        return book.getTitle().toLowerCase(Locale.ROOT) + "|" + book.getIsbn();
    }

    private String createReaderNameKey(Reader reader) {
        return reader.getName().toLowerCase(Locale.ROOT) + "|" + reader.getReaderId();
    }

    private void addBookToIndexes(Book book) {

        booksByIsbn.put(book.getIsbn(), book);
        booksByTitle.put(createTitleKey(book), book);
        booksByGenre.get(book.getGenre()).add(book);

        genreStatistics.merge(book.getGenre(), 1, Integer::sum);
    }

    private void removeBookFromIndexes(Book book) {

        booksByIsbn.remove(book.getIsbn());
        booksByTitle.remove(createTitleKey(book));
        booksByGenre.get(book.getGenre()).remove(book);

        genreStatistics.merge(book.getGenre(), -1, Integer::sum);

        recentlyAddedBooks.remove(book.getIsbn());
    }

    private void addNotification(String readerId, String message) {

        notifications.computeIfAbsent(readerId, key -> new ArrayList<>()).add(today() + ": " + message);
    }

    private boolean isValidDays(int days) {
        return days > 0;
    }

    protected void beforeBookUpdate(int index, String isbn) {

    }

    public synchronized boolean addBook(Book book) {

        if (book == null || booksByIsbn.containsKey(book.getIsbn())) {
            return false;
        }

        addBookToIndexes(book);
        recentlyAddedBooks.put(book.getIsbn(), book);

        return true;
    }

    public synchronized boolean removeBook(String isbn) {

        Book book = booksByIsbn.get(isbn);

        if (book == null) {
            return false;
        }

        if (book.getStatus() == BookStatus.BORROWED || book.getStatus() == BookStatus.RESERVED) {
            return false;
        }

        removeBookFromIndexes(book);

        return true;
    }

    public synchronized boolean registerReader(Reader reader) {

        if (reader == null || readersById.containsKey(reader.getReaderId())) {
            return false;
        }

        readersById.put(reader.getReaderId(), reader);
        readersByType.get(reader.getType()).add(reader);
        readersByName.put(createReaderNameKey(reader), reader);

        borrowedBooks.put(reader.getReaderId(), new ArrayList<>());
        finesByReader.put(reader.getReaderId(), BigDecimal.ZERO);
        notifications.put(reader.getReaderId(), new ArrayList<>());

        return true;
    }

    public synchronized boolean borrowBook(
            String isbn, String readerId, int days) {

        Book book = booksByIsbn.get(isbn);
        Reader reader = readersById.get(readerId);

        if (book == null || reader == null || !isValidDays(days)) {
            return false;
        }

        boolean canBorrow = book.getStatus() == BookStatus.AVAILABLE
                || (book.getStatus() == BookStatus.RESERVED
                && readerId.equals(book.getReservedBy()));

        if (!canBorrow) {
            return false;
        }

        book.setStatus(BookStatus.BORROWED);
        book.setBorrowedBy(readerId);
        book.setReservedBy(null);
        book.setDueDate(today().plusDays(days));

        borrowedBooks.get(readerId).add(book);

        loanRecords.add(new LoanRecord(isbn, readerId, today()));

        addNotification(readerId, "Книга выдана: " + book.getTitle() + ". Вернуть до: " + book.getDueDate());

        return true;
    }

    public synchronized boolean returnBook(String isbn) {

        Book book = booksByIsbn.get(isbn);

        if (book == null || book.getStatus() != BookStatus.BORROWED) {
            return false;
        }

        String readerId = book.getBorrowedBy();

        List<Book> readerBooks = borrowedBooks.get(readerId);

        if (readerBooks == null || !readerBooks.contains(book)) {
            return false;
        }

        LoanRecord activeRecord = null;

        for (int i = loanRecords.size() - 1; i >= 0; i--) {

            LoanRecord record = loanRecords.get(i);

            if (record.getIsbn().equals(isbn)
                    && record.getReaderId().equals(readerId)
                    && !record.isReturned()) {

                if (activeRecord != null) {
                    return false;
                }

                activeRecord = record;
            }
        }

        if (activeRecord == null) {
            return false;
        }

        LocalDate currentDate = today();

        if (book.getDueDate() != null && currentDate.isAfter(book.getDueDate())) {

            long overdueDays = ChronoUnit.DAYS.between(book.getDueDate(), currentDate);

            BigDecimal fine = DAILY_FINE.multiply(BigDecimal.valueOf(overdueDays));

            finesByReader.merge(readerId, fine, BigDecimal::add);

            addNotification(readerId, "Просрочка возврата книги: " + overdueDays + " дн. Штраф: " + fine);
        }

        activeRecord.setReturnedDate(currentDate);

        readerBooks.remove(book);

        addNotification(readerId, "Книга возвращена: " + book.getTitle());

        book.setBorrowedBy(null);
        book.setDueDate(null);
        book.setStatus(BookStatus.AVAILABLE);

        return true;
    }

    public synchronized Book findBookByIsbn(String isbn) {
        return booksByIsbn.get(isbn);
    }

    public synchronized List<Book> findBooksByAuthor(String author) {

        if (author == null || author.isBlank()) {
            return new ArrayList<>();
        }

        return booksByIsbn.values().stream()
                .filter(book -> book.getAuthor()
                        .equalsIgnoreCase(author.trim()))
                .sorted()
                .collect(Collectors.toList());
    }

    public synchronized List<Book> getBooksByGenre(Genre genre) {

        if (genre == null) {
            return new ArrayList<>();
        }

        return new ArrayList<>(booksByGenre.getOrDefault(genre, new ArrayList<>()));
    }

    public synchronized List<Book> getRecentlyAddedBooks(int count) {

        if (count <= 0) {
            return new ArrayList<>();
        }

        List<Book> result = new ArrayList<>(recentlyAddedBooks.values());

        Collections.reverse(result);

        return result.stream()
                .limit(count)
                .collect(Collectors.toList());
    }

    public synchronized List<Book> getBooksSortedByTitle() {
        return new ArrayList<>(booksByTitle.values());
    }

    public synchronized List<Book> getBooksSortedByYear() {

        TreeMap<Integer, List<Book>> sortedBooks = new TreeMap<>();

        for (Book book : booksByIsbn.values()) {
            sortedBooks.computeIfAbsent(
                    book.getPublicationYear(),
                    key -> new ArrayList<>()
            ).add(book);
        }

        List<Book> result = new ArrayList<>();

        sortedBooks.values().forEach(list -> {
            list.sort(Comparator.comparing(
                    Book::getTitle,
                    String.CASE_INSENSITIVE_ORDER
            ));
            result.addAll(list);
        });

        return result;
    }

    public synchronized List<Reader> getReadersSortedByName() {
        return new ArrayList<>(readersByName.values());
    }

    public synchronized Map<String, Object> getLibraryStatistics() {

        Map<String, Object> statistics = new LinkedHashMap<>();

        long borrowedCount = booksByIsbn.values().stream()
                .filter(book -> book.getStatus() == BookStatus.BORROWED)
                .count();

        long availableCount = booksByIsbn.values().stream()
                .filter(book -> book.getStatus() == BookStatus.AVAILABLE)
                .count();

        long reservedCount = booksByIsbn.values().stream()
                .filter(book -> book.getStatus() == BookStatus.RESERVED)
                .count();

        long maintenanceCount = booksByIsbn.values().stream()
                .filter(book -> book.getStatus()
                        == BookStatus.UNDER_MAINTENANCE)
                .count();

        Genre popularGenre = genreStatistics.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);

        statistics.put("Всего книг", booksByIsbn.size());
        statistics.put("Доступных книг", availableCount);
        statistics.put("Выданных книг", borrowedCount);
        statistics.put("Зарезервированных книг", reservedCount);
        statistics.put("На обслуживании", maintenanceCount);
        statistics.put("Просроченных книг", getOverdueBooks().size());
        statistics.put("Всего читателей", readersById.size());
        statistics.put("Всего выдач за всё время", loanRecords.size());
        statistics.put("Популярный жанр", popularGenre);
        statistics.put("Количество жанров", Genre.values().length);

        return statistics;
    }

    public synchronized Map<Genre, Integer> getGenreStatistics() {
        return new EnumMap<>(genreStatistics);
    }

    public synchronized List<Reader> getMostActiveReaders(int count) {

        if (count <= 0) {
            return new ArrayList<>();
        }

        Map<String, Long> activity = loanRecords.stream()
                .collect(Collectors.groupingBy(
                        LoanRecord::getReaderId,
                        Collectors.counting()
                ));

        return readersById.values().stream()
                .sorted(Comparator
                        .<Reader>comparingLong(
                                reader -> activity.getOrDefault(
                                        reader.getReaderId(), 0L
                                )
                        )
                        .reversed()
                        .thenComparing(
                                Reader::getName,
                                String.CASE_INSENSITIVE_ORDER
                        )
                        .thenComparing(Reader::getReaderId))
                .limit(count)
                .collect(Collectors.toList());
    }

    public synchronized void updateMultipleBooks(
            Map<String, Book> bookUpdates) {

        if (bookUpdates == null || bookUpdates.isEmpty()) {
            return;
        }

        for (Map.Entry<String, Book> entry : bookUpdates.entrySet()) {

            String isbn = entry.getKey();
            Book updatedBook = entry.getValue();

            if (isbn == null || updatedBook == null
                    || !isbn.equals(updatedBook.getIsbn())
                    || !booksByIsbn.containsKey(isbn)) {

                throw new IllegalArgumentException("Некорректные данные массового обновления: " + isbn);
            }

            Book existing = booksByIsbn.get(isbn);

            if (existing.getStatus() == BookStatus.BORROWED || existing.getStatus() == BookStatus.RESERVED) {

                throw new IllegalStateException("Нельзя обновлять выданную или зарезервированную книгу: " + isbn);
            }

            if (updatedBook.getStatus() != BookStatus.AVAILABLE
                    && updatedBook.getStatus()
                    != BookStatus.UNDER_MAINTENANCE) {

                throw new IllegalArgumentException("Некорректный статус обновляемой книги: " + isbn);
            }
        }

        Map<String, Map<?, ?>> backup = createBackup();

        try {

            int index = 0;

            for (Map.Entry<String, Book> entry : bookUpdates.entrySet()) {

                String isbn = entry.getKey();

                beforeBookUpdate(index, isbn);

                Book oldBook = booksByIsbn.get(isbn);
                Book newBook = entry.getValue();

                boolean wasRecentlyAdded = recentlyAddedBooks.containsKey(isbn);

                removeBookFromIndexes(oldBook);
                addBookToIndexes(newBook);

                if (wasRecentlyAdded) {
                    recentlyAddedBooks.put(isbn, newBook);
                }

                index++;
            }

        } catch (RuntimeException exception) {

            restoreBackup(backup);

            throw exception;
        }
    }

    public synchronized Map<String, Book> getAllAvailableBooks() {

        return booksByIsbn.entrySet().stream()
                .filter(entry ->
                        entry.getValue().getStatus() == BookStatus.AVAILABLE)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (first, second) -> first,
                        LinkedHashMap::new
                ));
    }

    public synchronized Map<String, Book> getOverdueBooks() {

        return booksByIsbn.entrySet().stream()
                .filter(entry -> {

                    Book book = entry.getValue();

                    return book.getStatus() == BookStatus.BORROWED
                            && book.getDueDate() != null
                            && book.getDueDate().isBefore(today());
                })
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (first, second) -> first,
                        LinkedHashMap::new
                ));
    }

    public synchronized boolean reserveBook(String isbn, String readerId) {

        Book book = booksByIsbn.get(isbn);

        if (book == null || !readersById.containsKey(readerId)) {
            return false;
        }

        if (book.getStatus() != BookStatus.AVAILABLE) {
            return false;
        }

        book.setStatus(BookStatus.RESERVED);
        book.setReservedBy(readerId);

        addNotification(readerId, "Книга зарезервирована: " + book.getTitle());

        return true;
    }

    public synchronized boolean renewBook(
            String isbn, int additionalDays) {

        Book book = booksByIsbn.get(isbn);

        if (book == null || !isValidDays(additionalDays)
                || book.getStatus() != BookStatus.BORROWED
                || book.getDueDate() == null) {
            return false;
        }

        if (book.getDueDate().isBefore(today())) {
            return false;
        }

        book.setDueDate(book.getDueDate().plusDays(additionalDays));

        addNotification(book.getBorrowedBy(), "Срок возврата продлён. Новая дата: " + book.getDueDate());

        return true;
    }

    public synchronized List<String> getBookBorrowHistory(String isbn) {

        return loanRecords.stream()
                .filter(record -> record.getIsbn().equals(isbn))
                .map(LoanRecord::toString)
                .collect(Collectors.toList());
    }

    public synchronized int cleanupOldRecords() {

        LocalDate expirationDate = today().minusDays(RECORD_RETENTION_DAYS);

        int oldSize = loanRecords.size();

        loanRecords.removeIf(record -> record.isReturned() && record.getReturnedDate().isBefore(expirationDate));

        return oldSize - loanRecords.size();
    }

    public synchronized boolean sendBookToMaintenance(String isbn) {

        Book book = booksByIsbn.get(isbn);

        if (book == null || book.getStatus() != BookStatus.AVAILABLE) {
            return false;
        }

        book.setStatus(BookStatus.UNDER_MAINTENANCE);

        return true;
    }

    public synchronized boolean returnBookFromMaintenance(String isbn) {

        Book book = booksByIsbn.get(isbn);

        if (book == null || book.getStatus() != BookStatus.UNDER_MAINTENANCE) {
            return false;
        }

        book.setStatus(BookStatus.AVAILABLE);

        return true;
    }

    public synchronized boolean validateDataIntegrity() {

        if (booksByGenre.size() != Genre.values().length
                || genreStatistics.size() != Genre.values().length
                || readersByType.size() != ReaderType.values().length) {
            return false;
        }

        if (booksByIsbn.size() != booksByTitle.size()) {
            return false;
        }

        Set<String> indexedGenreIsbns = new HashSet<>();

        for (Genre genre : Genre.values()) {

            List<Book> genreBooks = booksByGenre.get(genre);

            if (genreBooks == null || !Objects.equals(genreStatistics.get(genre), genreBooks.size())) {
                return false;
            }

            for (Book book : genreBooks) {

                if (book == null
                        || book.getGenre() != genre
                        || booksByIsbn.get(book.getIsbn()) != book
                        || !indexedGenreIsbns.add(book.getIsbn())) {
                    return false;
                }
            }
        }

        if (indexedGenreIsbns.size() != booksByIsbn.size()) {
            return false;
        }

        for (Map.Entry<String, Book> entry : booksByIsbn.entrySet()) {

            String isbn = entry.getKey();
            Book book = entry.getValue();

            if (book == null || !isbn.equals(book.getIsbn())) {
                return false;
            }

            if (booksByTitle.get(createTitleKey(book)) != book) {
                return false;
            }

            if (!booksByGenre.get(book.getGenre()).contains(book)) {
                return false;
            }

            if (book.getStatus() == null) {
                return false;
            }

            if (book.getStatus() == BookStatus.BORROWED) {

                if (book.getBorrowedBy() == null
                        || book.getDueDate() == null
                        || book.getReservedBy() != null
                        || !readersById.containsKey(book.getBorrowedBy())) {
                    return false;
                }

                List<Book> readerBooks =
                        borrowedBooks.get(book.getBorrowedBy());

                if (readerBooks == null || !readerBooks.contains(book)) {
                    return false;
                }

            } else {

                if (book.getBorrowedBy() != null || book.getDueDate() != null) {
                    return false;
                }
            }

            if (book.getStatus() == BookStatus.RESERVED) {

                if (book.getReservedBy() == null || !readersById.containsKey(book.getReservedBy())) {
                    return false;
                }

            } else if (book.getReservedBy() != null) {
                return false;
            }
        }

        for (Map.Entry<String, Book> entry : recentlyAddedBooks.entrySet()) {

            if (booksByIsbn.get(entry.getKey()) != entry.getValue()) {
                return false;
            }
        }

        if (readersByName.size() != readersById.size()) {
            return false;
        }

        Set<String> indexedReaderIds = new HashSet<>();

        for (ReaderType type : ReaderType.values()) {

            List<Reader> readers = readersByType.get(type);

            if (readers == null) {
                return false;
            }

            for (Reader reader : readers) {

                if (reader == null
                        || reader.getType() != type
                        || readersById.get(reader.getReaderId()) != reader
                        || !indexedReaderIds.add(reader.getReaderId())) {
                    return false;
                }
            }
        }

        if (indexedReaderIds.size() != readersById.size()) {
            return false;
        }

        for (Map.Entry<String, Reader> entry : readersById.entrySet()) {

            Reader reader = entry.getValue();

            if (reader == null
                    || !entry.getKey().equals(reader.getReaderId())
                    || readersByName.get(createReaderNameKey(reader)) != reader) {
                return false;
            }

            if (!borrowedBooks.containsKey(entry.getKey())
                    || !finesByReader.containsKey(entry.getKey())
                    || !notifications.containsKey(entry.getKey())) {
                return false;
            }

            BigDecimal fine = finesByReader.get(entry.getKey());

            if (fine == null || fine.compareTo(BigDecimal.ZERO) < 0) {
                return false;
            }
        }

        for (Map.Entry<String, List<Book>> entry : borrowedBooks.entrySet()) {

            if (!readersById.containsKey(entry.getKey()) || entry.getValue() == null) {
                return false;
            }

            Set<String> borrowedIsbns = new HashSet<>();

            for (Book book : entry.getValue()) {

                if (book == null
                        || book.getStatus() != BookStatus.BORROWED
                        || !entry.getKey().equals(book.getBorrowedBy())
                        || booksByIsbn.get(book.getIsbn()) != book
                        || !borrowedIsbns.add(book.getIsbn())) {
                    return false;
                }
            }
        }

        Map<String, Integer> activeLoans = new HashMap<>();

        for (LoanRecord record : loanRecords) {

            if (record == null
                    || !readersById.containsKey(record.getReaderId())
                    || record.getIsbn() == null
                    || record.getBorrowedDate() == null) {
                return false;
            }

            if (record.isReturned() && record.getReturnedDate().isBefore(record.getBorrowedDate())) {
                return false;
            }

            if (!record.isReturned()) {

                String key = record.getIsbn() + "|" + record.getReaderId();

                activeLoans.merge(key, 1, Integer::sum);
            }
        }

        for (Book book : booksByIsbn.values()) {

            if (book.getStatus() == BookStatus.BORROWED) {

                String key = book.getIsbn() + "|" + book.getBorrowedBy();

                if (activeLoans.getOrDefault(key, 0) != 1) {
                    return false;
                }
            }
        }

        for (Map.Entry<String, Integer> entry : activeLoans.entrySet()) {

            if (entry.getValue() != 1) {
                return false;
            }

            String[] parts = entry.getKey().split("\\|", 2);

            Book book = booksByIsbn.get(parts[0]);

            if (book == null
                    || book.getStatus() != BookStatus.BORROWED
                    || !parts[1].equals(book.getBorrowedBy())) {
                return false;
            }
        }

        return true;
    }

    public synchronized Map<String, Map<?, ?>> createBackup() {

        Map<String, Map<?, ?>> backup = new LinkedHashMap<>();

        backup.put("booksByIsbn", new HashMap<>(booksByIsbn));
        backup.put("booksByTitle", new TreeMap<>(booksByTitle));

        backup.put("recentlyAddedBooks", new LinkedHashMap<>(recentlyAddedBooks));

        EnumMap<Genre, List<Book>> genreCopy = new EnumMap<>(Genre.class);

        booksByGenre.forEach((genre, books) -> genreCopy.put(genre, new ArrayList<>(books)));

        backup.put("booksByGenre", genreCopy);

        backup.put("readersById", new HashMap<>(readersById));

        TreeMap<ReaderType, List<Reader>> readerTypeCopy = new TreeMap<>();

        readersByType.forEach((type, readers) -> readerTypeCopy.put(type, new ArrayList<>(readers)));

        backup.put("readersByType", readerTypeCopy);

        HashMap<String, List<Book>> borrowedCopy = new HashMap<>();

        borrowedBooks.forEach((id, books) -> borrowedCopy.put(id, new ArrayList<>(books)));

        backup.put("borrowedBooks", borrowedCopy);

        backup.put("readersByName", new TreeMap<>(readersByName));
        backup.put("finesByReader", new HashMap<>(finesByReader));

        HashMap<String, List<String>> notificationCopy = new HashMap<>();

        notifications.forEach((id, messages) -> notificationCopy.put(id, new ArrayList<>(messages)));

        backup.put("notifications", notificationCopy);

        backup.put("genreStatistics", new EnumMap<>(genreStatistics));

        Map<Integer, LoanRecord> loanRecordsCopy = new LinkedHashMap<>();

        for (int i = 0; i < loanRecords.size(); i++) {
            loanRecordsCopy.put(i, new LoanRecord(loanRecords.get(i)));
        }

        backup.put("loanRecords", loanRecordsCopy);

        Map<String, List<String>> historyCopy = new HashMap<>();

        for (LoanRecord record : loanRecords) {
            historyCopy.computeIfAbsent(
                    record.getIsbn(),
                    key -> new ArrayList<>()
            ).add(record.toString());
        }

        backup.put("loanHistory", historyCopy);

        return backup;
    }

    @SuppressWarnings("unchecked")
    private void restoreBackup(Map<String, Map<?, ?>> backup) {

        booksByIsbn.clear();
        booksByIsbn.putAll((Map<String, Book>) backup.get("booksByIsbn"));

        booksByTitle.clear();
        booksByTitle.putAll((Map<String, Book>) backup.get("booksByTitle"));

        recentlyAddedBooks.clear();
        recentlyAddedBooks.putAll((Map<String, Book>) backup.get("recentlyAddedBooks"));

        booksByGenre.clear();

        Map<Genre, List<Book>> genreCopy = (Map<Genre, List<Book>>) backup.get("booksByGenre");

        genreCopy.forEach((genre, books) -> booksByGenre.put(genre, new ArrayList<>(books)));

        readersById.clear();
        readersById.putAll((Map<String, Reader>) backup.get("readersById"));

        readersByType.clear();

        Map<ReaderType, List<Reader>> typeCopy = (Map<ReaderType, List<Reader>>) backup.get("readersByType");

        typeCopy.forEach((type, readers) -> readersByType.put(type, new ArrayList<>(readers)));

        borrowedBooks.clear();

        Map<String, List<Book>> borrowedCopy = (Map<String, List<Book>>) backup.get("borrowedBooks");

        borrowedCopy.forEach((id, books) -> borrowedBooks.put(id, new ArrayList<>(books)));

        readersByName.clear();
        readersByName.putAll((Map<String, Reader>) backup.get("readersByName"));

        finesByReader.clear();
        finesByReader.putAll((Map<String, BigDecimal>) backup.get("finesByReader"));

        notifications.clear();

        Map<String, List<String>> notificationCopy = (Map<String, List<String>>) backup.get("notifications");

        notificationCopy.forEach((id, messages) -> notifications.put(id, new ArrayList<>(messages)));

        genreStatistics.clear();
        genreStatistics.putAll((Map<Genre, Integer>) backup.get("genreStatistics"));

        loanRecords.clear();

        Map<Integer, LoanRecord> recordsCopy = (Map<Integer, LoanRecord>) backup.get("loanRecords");

        recordsCopy.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry ->
                        loanRecords.add(new LoanRecord(entry.getValue())));
    }

    public synchronized List<Book> recommendBooks(String readerId, int count) {

        Reader reader = readersById.get(readerId);

        if (reader == null || count <= 0) {
            return new ArrayList<>();
        }

        Set<Genre> preferredGenres = new HashSet<>(reader.getPreferredGenres());

        for (LoanRecord record : loanRecords) {

            if (record.getReaderId().equals(readerId)) {

                Book book = booksByIsbn.get(record.getIsbn());

                if (book != null) {
                    preferredGenres.add(book.getGenre());
                }
            }
        }

        return booksByIsbn.values().stream()
                .filter(book -> preferredGenres.contains(book.getGenre()))
                .filter(book -> book.getStatus() == BookStatus.AVAILABLE)
                .sorted(Comparator
                        .comparing(
                                Book::getTitle,
                                String.CASE_INSENSITIVE_ORDER
                        )
                        .thenComparing(Book::getIsbn))
                .limit(count)
                .collect(Collectors.toList());
    }

    public synchronized BigDecimal getReaderFine(String readerId) {
        return finesByReader.getOrDefault(readerId, BigDecimal.ZERO);
    }

    public synchronized boolean payFine(String readerId) {

        if (!readersById.containsKey(readerId)) {
            return false;
        }

        BigDecimal fine = finesByReader.get(readerId);

        if (fine == null || fine.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        finesByReader.put(readerId, BigDecimal.ZERO);

        addNotification(readerId, "Штраф оплачен: " + fine);

        return true;
    }

    public synchronized List<Book> searchBooksByKeyword(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return new ArrayList<>();
        }

        String search = keyword.trim().toLowerCase(Locale.ROOT);

        return booksByIsbn.values().stream()
                .filter(book ->
                        book.getTitle().toLowerCase(Locale.ROOT).contains(search)
                                || book.getAuthor().toLowerCase(Locale.ROOT)
                                .contains(search)
                                || book.getDescription().toLowerCase(Locale.ROOT)
                                .contains(search))
                .sorted()
                .collect(Collectors.toList());
    }

    public synchronized List<String> getReaderNotifications(String readerId) {

        return new ArrayList<>(notifications.getOrDefault(readerId, new ArrayList<>()));
    }

    public synchronized boolean clearReaderNotifications(
            String readerId) {

        List<String> messages = notifications.get(readerId);

        if (messages == null) {
            return false;
        }

        messages.clear();

        return true;
    }

    public synchronized int notifyUpcomingReturns(int daysBefore) {

        if (daysBefore < 0) {
            return 0;
        }

        int notificationCount = 0;
        LocalDate currentDate = today();
        LocalDate limit = currentDate.plusDays(daysBefore);

        for (Book book : booksByIsbn.values()) {

            if (book.getStatus() == BookStatus.BORROWED
                    && book.getDueDate() != null
                    && !book.getDueDate().isBefore(currentDate)
                    && !book.getDueDate().isAfter(limit)) {

                addNotification(
                        book.getBorrowedBy(),
                        "Скоро необходимо вернуть книгу: "
                                + book.getTitle() + ". Дата возврата: " + book.getDueDate());

                notificationCount++;
            }
        }

        return notificationCount;
    }

    public synchronized int notifyOverdueBooks() {

        int notificationCount = 0;

        for (Book book : getOverdueBooks().values()) {

            addNotification(book.getBorrowedBy(), "Просрочена книга: " + book.getTitle()
                    + ". Дата возврата: " + book.getDueDate());

            notificationCount++;
        }

        return notificationCount;
    }

    public synchronized Set<String> getAllBookIsbns() {
        return new HashSet<>(booksByIsbn.keySet());
    }

    public synchronized List<Book> getAllBooks() {
        return new ArrayList<>(booksByIsbn.values());
    }

    public synchronized int getBookCount() {
        return booksByIsbn.size();
    }

    private static class MutableClock extends Clock {

        private Instant instant;
        private final ZoneId zone;

        public MutableClock(Instant instant, ZoneId zone) {
            this.instant = Objects.requireNonNull(instant);
            this.zone = Objects.requireNonNull(zone);
        }

        public void setInstant(Instant instant) {
            this.instant = Objects.requireNonNull(instant);
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return new MutableClock(instant, zone);
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }

    private static void demonstrateRollback() {

        System.out.println("\n--- ПРОВЕРКА ОТКАТА МАССОВОГО ОБНОВЛЕНИЯ ---");

        LibraryManagementSystem failingLibrary = new LibraryManagementSystem() {

            @Override
            protected void beforeBookUpdate(int index, String isbn) {

                if (index == 1) {
                    throw new IllegalStateException("Искусственная ошибка для проверки rollback");
                }
            }
        };

        Book first = new Book("RB-001", "Старое название 1",
                "Автор 1", Genre.FICTION, 2020);

        Book second = new Book("RB-002", "Старое название 2",
                "Автор 2", Genre.SCIENCE, 2021);

        failingLibrary.addBook(first);
        failingLibrary.addBook(second);

        Map<String, Book> updates = new LinkedHashMap<>();

        updates.put("RB-001", new Book("RB-001", "Новое название 1",
                "Автор 1", Genre.FICTION, 2020));

        updates.put("RB-002", new Book("RB-002", "Новое название 2",
                "Автор 2", Genre.SCIENCE, 2021));

        try {
            failingLibrary.updateMultipleBooks(updates);
        } catch (IllegalStateException exception) {
            System.out.println("Ожидаемая ошибка: " + exception.getMessage());
        }

        System.out.println("Первая книга после rollback: " + failingLibrary.findBookByIsbn("RB-001").getTitle());

        System.out.println("Вторая книга после rollback: " + failingLibrary.findBookByIsbn("RB-002").getTitle());

        System.out.println("Целостность после rollback: " + failingLibrary.validateDataIntegrity());
    }

    private static void demonstrateConcurrentBorrowing()
            throws InterruptedException, ExecutionException {

        System.out.println("\n--- ПРОВЕРКА КОНКУРЕНТНОЙ ВЫДАЧИ ---");

        LibraryManagementSystem library = new LibraryManagementSystem();

        library.addBook(new Book(
                "THREAD-001",
                "Многопоточность в Java",
                "Автор",
                Genre.TECHNOLOGY,
                2022
        ));

        int threadCount = 8;

        for (int i = 1; i <= threadCount; i++) {
            library.registerReader(new Reader(
                    "T" + i,
                    "Читатель " + i,
                    ReaderType.STUDENT,
                    "reader" + i + "@mail.com"
            ));
        }

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);

        List<Future<Boolean>> results = new ArrayList<>();

        try {

            for (int i = 1; i <= threadCount; i++) {

                final String readerId = "T" + i;

                results.add(executor.submit(() -> {

                    ready.countDown();
                    start.await();

                    return library.borrowBook(
                            "THREAD-001",
                            readerId,
                            14
                    );
                }));
            }

            ready.await();
            start.countDown();

            int successfulBorrows = 0;

            for (Future<Boolean> result : results) {
                if (result.get()) {
                    successfulBorrows++;
                }
            }

            System.out.println("Количество потоков: " + threadCount);

            System.out.println("Успешных выдач одной книги: " + successfulBorrows);

            System.out.println("Целостность данных: " + library.validateDataIntegrity());

        } finally {
            executor.shutdownNow();
        }
    }

    private static void demonstrateDatesAndFines() {

        System.out.println("\n--- ПРОВЕРКА ДАТ, ШТРАФОВ И ОЧИСТКИ ---");

        MutableClock clock = new MutableClock(Instant.parse("2025-01-01T10:00:00Z"), ZoneId.of("UTC"));

        LibraryManagementSystem library = new LibraryManagementSystem(clock);

        library.registerReader(new Reader(
                "DATE-001",
                "Тестовый читатель",
                ReaderType.STUDENT,
                "date@mail.com"
        ));

        library.addBook(new Book(
                "DATE-BOOK-001",
                "Книга для проверки дат",
                "Автор",
                Genre.FICTION,
                2020
        ));

        library.borrowBook("DATE-BOOK-001", "DATE-001", 1);

        clock.setInstant(Instant.parse("2025-01-04T10:00:00Z"));

        System.out.println("Просроченных книг: " + library.getOverdueBooks().size());

        library.notifyOverdueBooks();

        library.returnBook("DATE-BOOK-001");

        System.out.println("Штраф после просрочки: " + library.getReaderFine("DATE-001"));

        System.out.println("История до очистки: " + library.getBookBorrowHistory("DATE-BOOK-001").size());

        clock.setInstant(Instant.parse("2026-01-05T10:00:00Z"));

        int removedRecords = library.cleanupOldRecords();

        System.out.println("Удалено старых записей: " + removedRecords
        );

        System.out.println("История после очистки: " + library.getBookBorrowHistory("DATE-BOOK-001").size()
        );

        System.out.println("Целостность после очистки: " + library.validateDataIntegrity());
    }

    private static void demonstrateMaintenance() {

        System.out.println("\n--- ПРОВЕРКА ОБСЛУЖИВАНИЯ КНИГИ ---");

        LibraryManagementSystem library = new LibraryManagementSystem();

        library.addBook(new Book(
                "MAINT-001",
                "Книга на обслуживании",
                "Автор",
                Genre.HISTORY,
                2020
        ));

        System.out.println("Отправка на обслуживание: " + library.sendBookToMaintenance("MAINT-001"));

        System.out.println("Статус: " + library.findBookByIsbn("MAINT-001").getStatus());

        System.out.println("Возврат из обслуживания: " + library.returnBookFromMaintenance("MAINT-001"));

        System.out.println("Статус после возврата: " + library.findBookByIsbn("MAINT-001").getStatus());

        System.out.println("Целостность: " + library.validateDataIntegrity());
    }

    public static void main(String[] args)
            throws InterruptedException, ExecutionException {

        LibraryManagementSystem library = new LibraryManagementSystem();

        System.out.println("========================================");
        System.out.println("   СИСТЕМА УПРАВЛЕНИЯ БИБЛИОТЕКОЙ");
        System.out.println("========================================");

        System.out.println("\n1. ДОБАВЛЕНИЕ КНИГ");

        library.addBook(new Book(
                "978-3-16-148410-0",
                "Война и мир",
                "Лев Толстой",
                Genre.FICTION,
                1869,
                "Исторический роман о войне и жизни русского общества."
        ));

        library.addBook(new Book(
                "978-0-7432-7356-5",
                "Краткая история времени",
                "Стивен Хокинг",
                Genre.SCIENCE,
                1988,
                "Космология, физика и происхождение Вселенной."
        ));

        library.addBook(new Book(
                "978-5-389-08245-8",
                "Мастер и Маргарита",
                "Михаил Булгаков",
                Genre.FICTION,
                1967,
                "Роман о Москве, любви и философии."
        ));

        library.addBook(new Book(
                "978-5-17-090123-4",
                "Чистый код",
                "Роберт Мартин",
                Genre.TECHNOLOGY,
                2008,
                "Программирование, Java и принципы чистого кода."
        ));

        library.addBook(new Book(
                "978-5-699-12034-7",
                "Властелин колец",
                "Джон Толкин",
                Genre.FANTASY,
                1954,
                "Фэнтези, магия и приключения."
        ));

        library.addBook(new Book(
                "978-5-04-100123-4",
                "Война и мир",
                "Лев Толстой",
                Genre.HISTORY,
                1869,
                "Другое издание романа."
        ));

        System.out.println("Добавлено книг: " + library.getBookCount());

        System.out.println(
                "Повторное добавление: "
                        + library.addBook(new Book(
                        "978-3-16-148410-0",
                        "Другая книга",
                        "Другой автор",
                        Genre.FICTION,
                        2000
                ))
        );

        System.out.println("\n2. РЕГИСТРАЦИЯ ЧИТАТЕЛЕЙ");

        library.registerReader(new Reader("R001", "Иван Иванов",
                ReaderType.STUDENT, "ivan@university.edu"));

        library.registerReader(new Reader("R002", "Мария Петрова",
                ReaderType.TEACHER, "maria@university.edu"));

        library.registerReader(new Reader("R003", "Алексей Сидоров",
                ReaderType.STAFF, "alex@library.edu"));

        System.out.println("Зарегистрировано читателей: " + library.readersById.size());

        System.out.println("\n3. ВЫДАЧА КНИГ");

        System.out.println("Выдача книги Ивану: " + library.borrowBook("978-3-16-148410-0", "R001", 14));

        System.out.println("Выдача книги Марии: " + library.borrowBook("978-0-7432-7356-5", "R002", 14));

        System.out.println("Повторная выдача той же книги: " + library.borrowBook("978-3-16-148410-0", "R002", 14));

        System.out.println("\n4. ПОИСК ПО ISBN");

        System.out.println(library.findBookByIsbn("978-3-16-148410-0"));


        System.out.println("\n5. ПОИСК ПО АВТОРУ");

        library.findBooksByAuthor("Лев Толстой").forEach(System.out::println);

        System.out.println("\n6. КНИГИ ЖАНРА FICTION");

        library.getBooksByGenre(Genre.FICTION).forEach(System.out::println);

        System.out.println("\n7. НЕДАВНО ДОБАВЛЕННЫЕ КНИГИ");

        library.getRecentlyAddedBooks(3).forEach(System.out::println);

        System.out.println("\n8. СОРТИРОВКА ПО НАЗВАНИЮ");

        library.getBooksSortedByTitle().forEach(System.out::println);

        System.out.println("\n9. СОРТИРОВКА ПО ГОДУ");

        library.getBooksSortedByYear().forEach(System.out::println);

        System.out.println("\n10. ЧИТАТЕЛИ ПО ИМЕНИ");

        library.getReadersSortedByName().forEach(System.out::println);

        System.out.println("\n11. ОБЩАЯ СТАТИСТИКА");

        library.getLibraryStatistics().forEach((key, value) -> System.out.println(key + ": " + value));

        System.out.println("\nСТАТИСТИКА ПО ЖАНРАМ");

        library.getGenreStatistics().forEach((genre, count) -> System.out.println(genre + ": " + count));

        System.out.println("\n12. ДОСТУПНЫЕ КНИГИ");

        library.getAllAvailableBooks().forEach((isbn, book) -> System.out.println(isbn + ": " + book));

        System.out.println("\n13. РЕЗЕРВИРОВАНИЕ КНИГИ");

        System.out.println("Резервирование: " + library.reserveBook("978-5-17-090123-4", "R003"));

        System.out.println("Выдача другому читателю: " + library.borrowBook("978-5-17-090123-4", "R001", 14));

        System.out.println("Выдача зарезервировавшему читателю: " + library.borrowBook("978-5-17-090123-4", "R003", 14));

        System.out.println("\n14. ПРОДЛЕНИЕ СРОКА");

        System.out.println("Продление: " + library.renewBook("978-3-16-148410-0", 7));

        System.out.println("\n15. ИСТОРИЯ ВЫДАЧ");

        library.getBookBorrowHistory("978-3-16-148410-0").forEach(System.out::println);

        System.out.println("\n16. РЕКОМЕНДАЦИИ");

        Reader ivan = library.readersById.get("R001");
        ivan.addPreferredGenre(Genre.FANTASY);

        library.recommendBooks("R001", 5).forEach(System.out::println);

        System.out.println("\n17. ПОИСК ПО КЛЮЧЕВЫМ СЛОВАМ");

        library.searchBooksByKeyword("Java").forEach(System.out::println);

        System.out.println("\n18. УВЕДОМЛЕНИЯ");

        library.notifyUpcomingReturns(14);

        library.getReaderNotifications("R001").forEach(System.out::println);

        System.out.println("\n19. ШТРАФЫ");

        System.out.println("Штраф Ивана: " + library.getReaderFine("R001"));

        System.out.println("\n20. МАССОВОЕ ОБНОВЛЕНИЕ");

        Map<String, Book> updates = new LinkedHashMap<>();

        updates.put(
                "978-5-699-12034-7",
                new Book(
                        "978-5-699-12034-7",
                        "Властелин колец: Братство кольца",
                        "Джон Толкин",
                        Genre.FANTASY,
                        1954,
                        "Фэнтези, магия и приключения."
                )
        );

        library.updateMultipleBooks(updates);

        System.out.println("Обновлённая книга: " + library.findBookByIsbn("978-5-699-12034-7"));

        System.out.println("\n21. ВОЗВРАТ КНИГИ");

        System.out.println("Возврат: " + library.returnBook("978-3-16-148410-0"));

        System.out.println(
                "Статус: " + library.findBookByIsbn("978-3-16-148410-0").getStatus());

        System.out.println("\n22. САМЫЕ АКТИВНЫЕ ЧИТАТЕЛИ");

        library.getMostActiveReaders(3).forEach(System.out::println);

        System.out.println("\n23. ДЕМОНСТРАЦИЯ МЕТОДОВ MAP");

        System.out.println("keySet(): " + library.getAllBookIsbns());

        System.out.println("values(): " + library.getAllBooks().size() + " книг");

        System.out.println("containsKey(): " + library.booksByIsbn.containsKey("978-3-16-148410-0"));

        System.out.println("getOrDefault(): " + library.finesByReader.getOrDefault("R001", BigDecimal.ZERO));

        System.out.println("\n24. ПРОВЕРКА ЦЕЛОСТНОСТИ");

        System.out.println("Данные корректны: " + library.validateDataIntegrity());

        System.out.println("\n25. СОЗДАНИЕ РЕЗЕРВНОЙ КОПИИ");

        Map<String, Map<?, ?>> backup = library.createBackup();

        backup.forEach((name, data) -> System.out.println(name + ": " + data.size() + " записей"));

        System.out.println("\n26. УДАЛЕНИЕ КНИГИ");

        System.out.println("Удаление: " + library.removeBook("978-5-17-090123-4"));

        System.out.println("Количество книг: " + library.getBookCount());

        System.out.println("\n27. ФИНАЛЬНАЯ ПРОВЕРКА");

        System.out.println("Целостность данных: " + library.validateDataIntegrity());

        System.out.println("Всего книг: " + library.getBookCount());

        demonstrateRollback();
        demonstrateConcurrentBorrowing();
        demonstrateDatesAndFines();
        demonstrateMaintenance();

        System.out.println("\n========================================");
        System.out.println("       ДЕМОНСТРАЦИЯ ЗАВЕРШЕНА");
        System.out.println("========================================");
    }
}
