package ru.dudarev.jdbc.patterns.dto;

public class BookSearchCriteria {

    private final String title;
    private final Integer authorId;
    private final Integer yearFrom;
    private final Integer yearTo;
    private final Boolean availableOnly;

    public BookSearchCriteria(
            String title,
            Integer authorId,
            Integer yearFrom,
            Integer yearTo,
            Boolean availableOnly
    ) {
        this.title = title;
        this.authorId = authorId;
        this.yearFrom = yearFrom;
        this.yearTo = yearTo;
        this.availableOnly = availableOnly;
    }

    public String getTitle() {
        return title;
    }

    public Integer getAuthorId() {
        return authorId;
    }

    public Integer getYearFrom() {
        return yearFrom;
    }

    public Integer getYearTo() {
        return yearTo;
    }

    public Boolean getAvailableOnly() {
        return availableOnly;
    }
}
