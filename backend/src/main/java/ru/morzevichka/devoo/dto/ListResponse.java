package ru.morzevichka.devoo.dto;

import java.util.Collection;
import java.util.Comparator;
import java.util.function.Function;

public record ListResponse<T>(
        Collection<T> items
) {

    public static <E, D> ListResponse<D> fromEntityCollection(Collection<E> collection, Function<E, D> mapper) {
        return new ListResponse<>(
                collection.stream()
                        .map(mapper)
                        .toList()
        );
    }

    public static <E, D> ListResponse<D> fromEntityCollection(Collection<E> collection, Function<E, D> mapper, Comparator<D> comparator) {
        return new ListResponse<>(
                collection.stream()
                        .map(mapper)
                        .sorted(comparator)
                        .toList()
        );
    }
}
