
package ru.dudarev.jdbc.model;

import java.util.List;

public record Page<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages
) {
    public Page {
        content = List.copyOf(content);
    }

    public boolean hasNext() {
        return pageNumber + 1 < totalPages;
    }

    public boolean hasPrevious() {
        return pageNumber > 0;
    }
}
