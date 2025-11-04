package com.servicenest.util;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

public class DataMaskingSerializer extends JsonSerializer<String> {
    
    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null || value.isEmpty()) {
            gen.writeString(value);
            return;
        }
        
        if (value.contains("@")) {
            // Email masking
            String[] parts = value.split("@");
            if (parts.length == 2) {
                String username = parts[0];
                String domain = parts[1];
                String maskedUsername = username.length() > 2 
                    ? username.substring(0, 2) + "*".repeat(username.length() - 2)
                    : username;
                gen.writeString(maskedUsername + "@" + domain);
            } else {
                gen.writeString(value);
            }
        } else if (value.matches("\\d+")) {
            // Phone number masking
            if (value.length() > 4) {
                String masked = "*".repeat(value.length() - 4) + value.substring(value.length() - 4);
                gen.writeString(masked);
            } else {
                gen.writeString(value);
            }
        } else {
            gen.writeString(value);
        }
    }
}