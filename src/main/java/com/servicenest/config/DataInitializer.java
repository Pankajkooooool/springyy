package com.servicenest.config;

import com.servicenest.model.*;
import com.servicenest.model.enums.ProviderStatus;
import com.servicenest.model.enums.UserRole;
import com.servicenest.model.enums.UserStatus;
import com.servicenest.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("!test") // Don't run in test environment
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ServiceCategoryRepository serviceCategoryRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private ServiceProviderServiceRepository serviceProviderServiceRepository;

    @Override
    public void run(String... args) throws Exception {
        // Create default admin user if not exists
        if (!userRepository.existsByEmail("admin@servicenest.com")) {
            User admin = new User();
            admin.setName("System Administrator");
            admin.setEmail("admin@servicenest.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setPhone("1234567890");
            admin.setAddress("ServiceNest HQ");
            admin.setRole(UserRole.ADMIN);
            admin.setStatus(UserStatus.ACTIVE);
            
            userRepository.save(admin);
            System.out.println("Default admin user created: admin@servicenest.com / admin123");
        }

        // Create sample customer if not exists
        if (!userRepository.existsByEmail("customer@example.com")) {
            User customer = new User();
            customer.setName("John Customer");
            customer.setEmail("customer@example.com");
            customer.setPassword(passwordEncoder.encode("customer123"));
            customer.setPhone("9876543210");
            customer.setAddress("123 Customer Street");
            customer.setRole(UserRole.CUSTOMER);
            customer.setStatus(UserStatus.ACTIVE);
            
            userRepository.save(customer);
            System.out.println("Sample customer created: customer@example.com / customer123");
        }

        // Create sample service provider if not exists
        if (!userRepository.existsByEmail("provider@example.com")) {
            User provider = new User();
            provider.setName("Jane Provider");
            provider.setEmail("provider@example.com");
            provider.setPassword(passwordEncoder.encode("provider123"));
            provider.setPhone("5555555555");
            provider.setAddress("456 Provider Avenue");
            provider.setRole(UserRole.SERVICE_PROVIDER);
            provider.setStatus(UserStatus.ACTIVE);
            
            provider = userRepository.save(provider);
            System.out.println("Sample service provider created: provider@example.com / provider123");

            // Create service provider profile
            if (!serviceProviderRepository.findByUserId(provider.getId()).isPresent()) {
                ServiceProvider serviceProvider = new ServiceProvider(provider, "Jane Provider", 
                    "Certified Professional Cleaner, Licensed Plumber", 
                    "Cleaning, Plumbing, Home Maintenance");
                serviceProvider.setBio("Experienced home service provider with 5+ years in the industry");
                serviceProvider.setYearsOfExperience(5);
                serviceProvider.setServiceArea("Downtown, Midtown, Suburbs");
                serviceProvider.setProviderStatus(ProviderStatus.APPROVED);
                serviceProviderRepository.save(serviceProvider);
                System.out.println("Sample service provider profile created");
            }
        }

        // Create sample service categories
        createSampleServiceCategories();
        
        // Create sample services
        createSampleServices();
    }
}

    private void createSampleServiceCategories() {
        String[] categories = {
            "Cleaning", "Home Cleaning and Maintenance Services",
            "Plumbing", "Plumbing and Water System Services", 
            "Electrical", "Electrical Installation and Repair Services",
            "Beauty & Salon", "Beauty and Personal Care Services",
            "Appliance Repair", "Home Appliance Repair and Maintenance",
            "Gardening", "Garden and Landscaping Services"
        };

        for (int i = 0; i < categories.length; i += 2) {
            String name = categories[i];
            String description = categories[i + 1];
            
            if (!serviceCategoryRepository.existsByName(name)) {
                ServiceCategory category = new ServiceCategory(name, description);
                serviceCategoryRepository.save(category);
                System.out.println("Created service category: " + name);
            }
        }
    }

    private void createSampleServices() {
        // Get categories
        ServiceCategory cleaning = serviceCategoryRepository.findByName("Cleaning").orElse(null);
        ServiceCategory plumbing = serviceCategoryRepository.findByName("Plumbing").orElse(null);
        ServiceCategory electrical = serviceCategoryRepository.findByName("Electrical").orElse(null);
        ServiceCategory beauty = serviceCategoryRepository.findByName("Beauty & Salon").orElse(null);

        if (cleaning != null) {
            createServiceIfNotExists("House Cleaning", "Complete house cleaning service", cleaning);
            createServiceIfNotExists("Deep Cleaning", "Thorough deep cleaning service", cleaning);
            createServiceIfNotExists("Office Cleaning", "Commercial office cleaning", cleaning);
        }

        if (plumbing != null) {
            createServiceIfNotExists("Pipe Repair", "Pipe installation and repair", plumbing);
            createServiceIfNotExists("Drain Cleaning", "Drain unclogging and cleaning", plumbing);
            createServiceIfNotExists("Faucet Installation", "Faucet and fixture installation", plumbing);
        }

        if (electrical != null) {
            createServiceIfNotExists("Wiring Installation", "Electrical wiring and installation", electrical);
            createServiceIfNotExists("Light Fixture Setup", "Light fixture installation and setup", electrical);
            createServiceIfNotExists("Electrical Repair", "General electrical repairs", electrical);
        }

        if (beauty != null) {
            createServiceIfNotExists("Haircut", "Professional haircut service", beauty);
            createServiceIfNotExists("Hair Styling", "Hair styling and treatment", beauty);
            createServiceIfNotExists("Manicure", "Professional manicure service", beauty);
        }
    }

    private void createServiceIfNotExists(String name, String description, ServiceCategory category) {
        if (!serviceRepository.existsByNameAndCategory(name, category)) {
            Service service = new Service(name, description, category);
            serviceRepository.save(service);
            System.out.println("Created service: " + name + " in category: " + category.getName());
        }
    }