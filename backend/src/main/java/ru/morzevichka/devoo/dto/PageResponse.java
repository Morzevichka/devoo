package ru.morzevichka.devoo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.domain.Page;

import java.util.Collection;
import java.util.function.Function;

public record PageResponse<T>(
        Collection<T> items,
        long total,
        int page,
        int size,
        @JsonProperty("total_pages")
        int totalPages
) {

    public static <E, D> PageResponse<D> fromPage(Page<E> page, Collection<D> newCollection) {
        return new PageResponse<>(
                newCollection,
                page.getTotalElements(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages()
        );
    }

    public static <E, D> PageResponse<D> fromPage(Page<E> page, Function<E, D> mapper) {
        return new PageResponse<>(
                page.get()
                        .map(mapper)
                        .toList(),
                page.getTotalElements(),
                page.getNumber(),
                page.getSize(),
                page.getTotalPages()
        );
    }
}
