package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.entity.Profile;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ProfileSpecification {

    public static Specification<Profile> withFilters(String city, String gender, Integer minAge, Integer maxAge, String profession) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (city != null && !city.isBlank())
                predicates.add(cb.like(cb.lower(root.get("city")), "%" + city.trim().toLowerCase() + "%"));

            if (gender != null && !gender.isBlank())
                predicates.add(cb.equal(cb.lower(root.get("gender")), gender.trim().toLowerCase()));

            if (profession != null && !profession.isBlank())
                predicates.add(cb.like(cb.lower(root.get("profession")), "%" + profession.trim().toLowerCase() + "%"));

            if (minAge != null)
                predicates.add(cb.greaterThanOrEqualTo(root.get("age"), minAge));

            if (maxAge != null)
                predicates.add(cb.lessThanOrEqualTo(root.get("age"), maxAge));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
