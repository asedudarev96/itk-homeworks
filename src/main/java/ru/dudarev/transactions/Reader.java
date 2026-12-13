package ru.dudarev.transactions;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class Reader {

    private final String readerId;
    private final String name;
    private final ReaderType readerType;
    private final String email;
    private final LocalDate registrationDate;

    private final Set<Genre> preferredGenres;

    public Reader(String readerId, String name, ReaderType readerType, String email, LocalDate registrationDate) {
        this.readerId = readerId;
        this.name = name;
        this.readerType = readerType;
        this.email = email;
        this.registrationDate = registrationDate;

        this.preferredGenres = new HashSet<>();
    }

    public String getReaderId() {
        return readerId;
    }

    public String getName() {
        return name;
    }

    public ReaderType getReaderType() {
        return readerType;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public Set<Genre> getPreferredGenres() {
        return preferredGenres;
    }

    public void addPreferredGenre(Genre genre) {
        preferredGenres.add(genre);
    }

    public void removePreferredGenre(Genre genre) {
        preferredGenres.remove(genre);
    }

    @Override
    public String toString() {
        return "Reader{" +
                "readerId='" + readerId + '\'' +
                ", name='" + name + '\'' +
                ", readerType=" + readerType +
                ", email='" + email + '\'' +
                ", registrationDate=" + registrationDate +
                ", preferredGenres=" + preferredGenres +
                '}';
    }
}
