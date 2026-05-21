package com.store.convenience.specification;

import com.store.convenience.entity.Product;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecification {

    private ProductSpecification() {}

    public static Specification<Product> hasKeyword(String keyword) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%");
    }

    // Thêm
    public static Specification<Product> hasPriceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return (root, query, cb) ->
                cb.between(root.get("price"), minPrice, maxPrice);
    }

    public static Specification<Product> hasCategoryId(Long categoryId) {
        return (root, query, cb) ->
                cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Product> isActive() {
        return (root, query, cb) ->
                cb.isTrue(root.get("active"));
    }

    // Fetch join để tránh N+1 — chỉ áp dụng cho query lấy data, không áp dụng cho count query
    public static Specification<Product> fetchCategory() {
        return (root, query, cb) -> {
            if (query.getResultType() != Long.class && query.getResultType() != long.class) {
                root.fetch("category", JoinType.LEFT);
                query.distinct(true);
            }
            return cb.conjunction();
        };
    }

    public static Specification<Product> buildFilter(String keyword, BigDecimal minPrice, BigDecimal maxPrice, Long categoryId) {
        Specification<Product> spec = Specification
                .where(isActive())
                .and(hasKeyword(keyword))
                .and(fetchCategory());

        if (minPrice != null && maxPrice != null) {
            spec = spec.and(hasPriceBetween(minPrice, maxPrice));
        }

        if (categoryId != null) {
            spec = spec.and(hasCategoryId(categoryId));
        }

        return spec;
    }
}