package edu.neusoft.mall.chronic_disease_diet_assistant.model;

import java.util.List;

public record PageResult<T>(List<T> records, int page, int size, long total) {

    public long totalPages() {
        if (size <= 0) {
            return 0;
        }
        return (total + size - 1) / size;
    }

    public boolean hasPrevious() {
        return page > 1;
    }

    public boolean hasNext() {
        return page < totalPages();
    }
}
