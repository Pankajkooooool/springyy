package com.servicenest.util;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.regex.Pattern;

public class AdvancedDataMaskingSerializer extends JsonSerializer<String> {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+]?[0-9\\s\\-\\(\\)]{7,15}$");
    private static final Pattern CREDIT_CARD_PATTERN = Pattern.compile("^[0-9]{13,19}$");

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null || value.isEmpty()) {
            gen.writeString(value);
            return;
        }

        // Check if current user has admin privileges
        boolean isAdmin = hasAdminRole();
        
        // Admin users see less masking, regular users see full masking
        String maskedValue = isAdmin ? maskForAdmin(value) : maskForUser(value);
        gen.writeString(maskedValue);
    }

    private boolean hasAdminRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getAuthorities() != null) {
            return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        }
        return false;
    }

    private String maskForAdmin(String value) {
        // Admin sees partial masking for debugging purposes
        if (EMAIL_PATTERN.matcher(value).matches()) {
            return maskEmail(value, false); // Less aggressive masking
        } else if (PHONE_PATTERN.matcher(value).matches()) {
            return maskPhone(value, false);
        } else if (CREDIT_CARD_PATTERN.matcher(value).matches()) {
            return maskCreditCard(value, false);
        } else if (isPersonalName(value)) {
            return maskName(value, false);
        }
        return value; // No masking for other data types for admin
    }

    private String maskForUser(String value) {
        // Regular users see full masking
        if (EMAIL_PATTERN.matcher(value).matches()) {
            return maskEmail(value, true);
        } else if (PHONE_PATTERN.matcher(value).matches()) {
            return maskPhone(value, true);
        } else if (CREDIT_CARD_PATTERN.matcher(value).matches()) {
            return maskCreditCard(value, true);
        } else if (isPersonalName(value)) {
            return maskName(value, true);
        }
        return value;
    }

    private String maskEmail(String email, boolean aggressive) {
        String[] parts = email.split("@");
        if (parts.length != 2) return email;

        String username = parts[0];
        String domain = parts[1];

        if (aggressive) {
            // Show only first character and domain
            String maskedUsername = username.length() > 1 
                ? username.charAt(0) + "*".repeat(Math.max(1, username.length() - 1))
                : username;
            return maskedUsername + "@" + domain;
        } else {
            // Show first 2 characters for admin
            String maskedUsername = username.length() > 2 
                ? username.substring(0, 2) + "*".repeat(Math.max(1, username.length() - 2))
                : username;
            return maskedUsername + "@" + domain;
        }
    }

    private String maskPhone(String phone, boolean aggressive) {
        // Remove all non-digit characters for processing
        String digitsOnly = phone.replaceAll("[^0-9]", "");
        
        if (digitsOnly.length() < 4) return phone;

        if (aggressive) {
            // Show only last 2 digits
            return "*".repeat(digitsOnly.length() - 2) + digitsOnly.substring(digitsOnly.length() - 2);
        } else {
            // Show last 4 digits for admin
            int visibleDigits = Math.min(4, digitsOnly.length());
            return "*".repeat(digitsOnly.length() - visibleDigits) + 
                   digitsOnly.substring(digitsOnly.length() - visibleDigits);
        }
    }

    private String maskCreditCard(String cardNumber, boolean aggressive) {
        if (cardNumber.length() < 4) return cardNumber;

        if (aggressive) {
            // Show only last 4 digits
            return "*".repeat(cardNumber.length() - 4) + cardNumber.substring(cardNumber.length() - 4);
        } else {
            // Show first 4 and last 4 for admin
            if (cardNumber.length() <= 8) {
                return "*".repeat(cardNumber.length() - 4) + cardNumber.substring(cardNumber.length() - 4);
            } else {
                return cardNumber.substring(0, 4) + "*".repeat(cardNumber.length() - 8) + 
                       cardNumber.substring(cardNumber.length() - 4);
            }
        }
    }

    private String maskName(String name, boolean aggressive) {
        if (name.length() <= 2) return name;

        if (aggressive) {
            // Show only first character
            return name.charAt(0) + "*".repeat(name.length() - 1);
        } else {
            // Show first and last character for admin
            if (name.length() <= 3) {
                return name.charAt(0) + "*".repeat(name.length() - 1);
            } else {
                return name.charAt(0) + "*".repeat(name.length() - 2) + name.charAt(name.length() - 1);
            }
        }
    }

    private boolean isPersonalName(String value) {
        // Simple heuristic: contains only letters, spaces, and common name characters
        return value.matches("^[A-Za-z\\s\\-\\.]+$") && value.length() > 1 && value.length() < 50;
    }

    // Static utility methods for programmatic masking
    public static String maskSensitiveData(String value, DataType dataType, boolean isAdmin) {
        if (value == null || value.isEmpty()) return value;

        AdvancedDataMaskingSerializer serializer = new AdvancedDataMaskingSerializer();
        
        return switch (dataType) {
            case EMAIL -> serializer.maskEmail(value, !isAdmin);
            case PHONE -> serializer.maskPhone(value, !isAdmin);
            case CREDIT_CARD -> serializer.maskCreditCard(value, !isAdmin);
            case NAME -> serializer.maskName(value, !isAdmin);
            case ADDRESS -> maskAddress(value, !isAdmin);
            case SSN -> maskSSN(value, !isAdmin);
            default -> value;
        };
    }

    private static String maskAddress(String address, boolean aggressive) {
        if (address == null || address.length() < 10) return address;
        
        if (aggressive) {
            // Show only first 10 characters
            return address.substring(0, Math.min(10, address.length())) + "*".repeat(Math.max(0, address.length() - 10));
        } else {
            // Show first 20 characters for admin
            return address.substring(0, Math.min(20, address.length())) + "*".repeat(Math.max(0, address.length() - 20));
        }
    }

    private static String maskSSN(String ssn, boolean aggressive) {
        if (ssn == null || ssn.length() < 4) return ssn;
        
        if (aggressive) {
            // Show only last 4 characters
            return "*".repeat(ssn.length() - 4) + ssn.substring(ssn.length() - 4);
        } else {
            // Show last 4 with format for admin
            String digitsOnly = ssn.replaceAll("[^0-9]", "");
            if (digitsOnly.length() >= 9) {
                return "***-**-" + digitsOnly.substring(digitsOnly.length() - 4);
            } else {
                return "*".repeat(ssn.length() - 4) + ssn.substring(ssn.length() - 4);
            }
        }
    }

    public enum DataType {
        EMAIL,
        PHONE,
        CREDIT_CARD,
        NAME,
        ADDRESS,
        SSN,
        OTHER
    }
}