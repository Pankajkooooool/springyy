package com.servicenest.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;

public class PageableUtils {

    // Default page size
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    // Create pageable with validation
    public static Pageable createPageable(Integer page, Integer size, String sortBy, String sortDirection) {
        // Validate and set defaults
        int pageNumber = (page != null && page >= 0) ? page : 0;
        int pageSize = validatePageSize(size);
        
        // Create sort if specified
        Sort sort = createSort(sortBy, sortDirection);
        
        return PageRequest.of(pageNumber, pageSize, sort);
    }

    // Create sort with validation
    public static Sort createSort(String sortBy, String sortDirection) {
        if (sortBy == null || sortBy.trim().isEmpty()) {
            return Sort.unsorted();
        }

        Sort.Direction direction = Sort.Direction.ASC;
        if ("desc".equalsIgnoreCase(sortDirection) || "descending".equalsIgnoreCase(sortDirection)) {
            direction = Sort.Direction.DESC;
        }

        return Sort.by(direction, sortBy);
    }

    // Create multi-field sort
    public static Sort createMultiSort(List<SortField> sortFields) {
        if (sortFields == null || sortFields.isEmpty()) {
            return Sort.unsorted();
        }

        List<Sort.Order> orders = new ArrayList<>();
        for (SortField field : sortFields) {
            Sort.Direction direction = "desc".equalsIgnoreCase(field.direction) 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
            orders.add(new Sort.Order(direction, field.field));
        }

        return Sort.by(orders);
    }

    // Validate page size
    private static int validatePageSize(Integer size) {
        if (size == null || size <= 0) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }

    // Common sort fields for different entities
    public static class CommonSorts {
        
        // User sorts
        public static final String USER_NAME = "name";
        public static final String USER_EMAIL = "email";
        public static final String USER_CREATED_AT = "createdAt";
        public static final String USER_ROLE = "role";
        public static final String USER_STATUS = "status";

        // Booking sorts
        public static final String BOOKING_DATE = "bookingDateTime";
        public static final String BOOKING_CREATED_AT = "createdAt";
        public static final String BOOKING_STATUS = "status";
        public static final String BOOKING_AMOUNT = "totalAmount";

        // Payment sorts
        public static final String PAYMENT_AMOUNT = "amount";
        public static final String PAYMENT_DATE = "createdAt";
        public static final String PAYMENT_STATUS = "paymentStatus";
        public static final String PAYMENT_METHOD = "paymentMethod";

        // Review sorts
        public static final String REVIEW_RATING = "rating";
        public static final String REVIEW_DATE = "createdAt";
        public static final String REVIEW_PROVIDER = "serviceProvider.name";

        // Service sorts
        public static final String SERVICE_NAME = "name";
        public static final String SERVICE_CATEGORY = "category.name";
        public static final String SERVICE_CREATED_AT = "createdAt";

        // Provider sorts
        public static final String PROVIDER_NAME = "name";
        public static final String PROVIDER_RATING = "rating";
        public static final String PROVIDER_REVIEWS = "totalReviews";
        public static final String PROVIDER_BOOKINGS = "totalBookings";
        public static final String PROVIDER_STATUS = "providerStatus";
    }

    // Sort field class
    public static class SortField {
        public final String field;
        public final String direction;

        public SortField(String field, String direction) {
            this.field = field;
            this.direction = direction;
        }

        public static SortField asc(String field) {
            return new SortField(field, "asc");
        }

        public static SortField desc(String field) {
            return new SortField(field, "desc");
        }
    }

    // Predefined sort combinations
    public static class PredefinedSorts {
        
        public static Sort usersByNameAsc() {
            return Sort.by(Sort.Direction.ASC, CommonSorts.USER_NAME);
        }

        public static Sort usersByCreatedDateDesc() {
            return Sort.by(Sort.Direction.DESC, CommonSorts.USER_CREATED_AT);
        }

        public static Sort bookingsByDateDesc() {
            return Sort.by(Sort.Direction.DESC, CommonSorts.BOOKING_DATE);
        }

        public static Sort bookingsByAmountDesc() {
            return Sort.by(Sort.Direction.DESC, CommonSorts.BOOKING_AMOUNT);
        }

        public static Sort paymentsByDateDesc() {
            return Sort.by(Sort.Direction.DESC, CommonSorts.PAYMENT_DATE);
        }

        public static Sort paymentsByAmountDesc() {
            return Sort.by(Sort.Direction.DESC, CommonSorts.PAYMENT_AMOUNT);
        }

        public static Sort reviewsByRatingDesc() {
            return Sort.by(Sort.Direction.DESC, CommonSorts.REVIEW_RATING);
        }

        public static Sort reviewsByDateDesc() {
            return Sort.by(Sort.Direction.DESC, CommonSorts.REVIEW_DATE);
        }

        public static Sort providersByRatingDesc() {
            return Sort.by(Sort.Direction.DESC, CommonSorts.PROVIDER_RATING);
        }

        public static Sort providersByNameAsc() {
            return Sort.by(Sort.Direction.ASC, CommonSorts.PROVIDER_NAME);
        }

        public static Sort servicesByNameAsc() {
            return Sort.by(Sort.Direction.ASC, CommonSorts.SERVICE_NAME);
        }

        public static Sort servicesByCategoryAsc() {
            return Sort.by(Sort.Direction.ASC, CommonSorts.SERVICE_CATEGORY);
        }
    }

    // Filter utilities
    public static class FilterUtils {
        
        public static boolean isValidSortField(String field, String[] allowedFields) {
            if (field == null || allowedFields == null) {
                return false;
            }
            
            for (String allowedField : allowedFields) {
                if (allowedField.equals(field)) {
                    return true;
                }
            }
            return false;
        }

        public static String sanitizeSortField(String field, String[] allowedFields, String defaultField) {
            if (isValidSortField(field, allowedFields)) {
                return field;
            }
            return defaultField;
        }
    }
}