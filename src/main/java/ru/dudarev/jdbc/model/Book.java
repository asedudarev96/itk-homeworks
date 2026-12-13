package ru.dudarev.jdbc.model;

import java.util.Objects;

public class Book implements Comparable<Book> {

    private final int id;
    private final String isbn;
    private final String title;
    private final String author;
    private final Genre genre;
    private final int publicationYear;
    private final String description;
    private final int availableCopies;
    private final int totalCopies;

    public Book(
            int id,
            String isbn,
            String title,
            String author,
            Genre genre,
            int publicationYear,
            String description,
            int availableCopies,
            int totalCopies
    ) {
        this.id = id;
        this.isbn = Objects.requireNonNull(isbn, "ISBN не может быть null");
        this.title = Objects.requireNonNull(title, "Название не может быть null");
        this.author = Objects.requireNonNull(author, "Автор не может быть null");
        this.genre = Objects.requireNonNull(genre, "Жанр не может быть null");
        this.publicationYear = publicationYear;
        this.description = description;
        this.availableCopies = availableCopies;
        this.totalCopies = totalCopies;
    }

    public int getId() {
        return id;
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

    public int getAvailableCopies() {
        return availableCopies;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    @Override
    public int compareTo(Book other) {
        return title.compareToIgnoreCase(other.title);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Book book)) {
            return false;
        }

        return isbn.equals(book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", isbn='" + isbn + '\'' +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", genre=" + genre +
                ", publicationYear=" + publicationYear +
                ", availableCopies=" + availableCopies +
                ", totalCopies=" + totalCopies +
                '}';
    }
}
