package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.entity.Profile;
import org.springframework.data.jpa.domain.Specification;

public class ProfileSpecification {

    private ProfileSpecification() {
    }

    public static Specification<Profile> hasGender(String gender) {
        return (root, query, cb) -> cb.equal(root.get("gender"), gender);
    }

    public static Specification<Profile> hasCity(String city) {
        return (root, query, cb) -> cb.equal(root.get("city"), city);
    }

    public static Specification<Profile> hasState(String state) {
        return (root, query, cb) -> cb.equal(root.get("state"), state);
    }

    public static Specification<Profile> hasGotra(String gotra) {
        return (root, query, cb) -> cb.equal(root.get("gotra"), gotra);
    }

    public static Specification<Profile> hasMaritalStatus(String maritalStatus) {
        return (root, query, cb) -> cb.equal(root.get("maritalStatus"), maritalStatus);
    }

    public static Specification<Profile> hasEducation(String education) {
        return (root, query, cb) -> cb.equal(root.get("education"), education);
    }

    public static Specification<Profile> hasCaste(String caste) {
        return (root, query, cb) -> cb.equal(root.get("caste"), caste);
    }

    public static Specification<Profile> hasManglik(String manglik) {
        return (root, query, cb) -> cb.equal(root.get("manglik"), manglik);
    }

    public static Specification<Profile> hasHeight(String height) {
        return (root, query, cb) -> cb.equal(root.get("height"), height);
    }

    public static Specification<Profile> withFilters(String city, String gender, Integer minAge, Integer maxAge, String profession) {

        return (root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            if (city != null && !city.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("city")), "%" + city.trim().toLowerCase() + "%"));
            }
            if (gender != null && !gender.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("gender")), gender.trim().toLowerCase()));
            }
            if (minAge != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("age"), minAge));
            }
            if (maxAge != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("age"), maxAge));
            }
            if (profession != null && !profession.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("profession")), "%" + profession.trim().toLowerCase() + "%"));
            }

            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }
}