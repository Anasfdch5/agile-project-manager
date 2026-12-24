package com.ensa.agile.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;
import java.util.TreeSet;

public final class PaginationUtils {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private PaginationUtils() {
    }

    public static Pageable validate(
            Pageable pageable,
            Set<String> allowedSortProperties) {

        if (pageable == null) {
            return PageRequest.of(0, DEFAULT_PAGE_SIZE);
        }

        for (Sort.Order order : pageable.getSort()) {
            if (!allowedSortProperties.contains(order.getProperty())) {
                throw new IllegalArgumentException(
                        "Champ de tri non autorisé : " + order.getProperty()
                                + ". Champs autorisés : "
                                + new TreeSet<>(allowedSortProperties)
                );
            }
        }

        if (!pageable.isPaged()) {
            return PageRequest.of(
                    0,
                    DEFAULT_PAGE_SIZE,
                    pageable.getSort()
            );
        }

        if (pageable.getPageNumber() < 0) {
            throw new IllegalArgumentException(
                    "Le numéro de page ne peut pas être négatif"
            );
        }

        if (pageable.getPageSize() < 1) {
            throw new IllegalArgumentException(
                    "La taille de page doit être supérieure ou égale à 1"
            );
        }

        int safeSize = Math.min(pageable.getPageSize(), MAX_PAGE_SIZE);

        return PageRequest.of(
                pageable.getPageNumber(),
                safeSize,
                pageable.getSort()
        );
    }
}