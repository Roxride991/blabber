package com.example.core.repository.specification;

import com.example.core.entity.Post;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;

public interface PostSpecification {

    static Specification<Post> withFilter(PostFilter filter) {
        // Начинаем с null — Specification.and() сам обработает это правильно
        Specification<Post> spec = null;

        if (filter.getAuthorId() != null) {
            spec = spec == null ? isEquals(filter.getAuthorId(), "author", "id")
                    : spec.and(isEquals(filter.getAuthorId(), "author", "id"));
        }

        if (filter.getTag() != null && !filter.getTag().isBlank()) {
            spec = spec == null ? contains("tag", filter.getTag())
                    : spec.and(contains("tag", filter.getTag()));
        }

        if (filter.getText() != null && !filter.getText().isBlank()) {
            spec = spec == null ? contains("text", filter.getText())
                    : spec.and(contains("text", filter.getText()));
        }

        // Если все фильтры пустые — вернуть "всё" (нейтральный элемент)
        return spec == null ? (root, query, cb) -> cb.conjunction() : spec;
    }

    private static <T> Specification<Post> isEquals(T object, String... fieldPath) {
        return (root, query, criteriaBuilder) -> {
            Path<?> path = root;
            for (String field : fieldPath) {
                path = path.get(field);
            }
            return criteriaBuilder.equal(path, object);
        };
    }

    private static Specification<Post> contains(String fieldName, String keyword) {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get(fieldName)),
                    "%" + keyword.toLowerCase() + "%"
            );
        };
    }
}