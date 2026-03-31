package com.campusmart.campus_mart.config;

import com.campusmart.campus_mart.model.Category;
import com.campusmart.campus_mart.model.Listing;
import com.campusmart.campus_mart.model.User;
import com.campusmart.campus_mart.repository.CategoryRepository;
import com.campusmart.campus_mart.repository.ListingRepository;
import com.campusmart.campus_mart.repository.UserRepository;
import com.campusmart.campus_mart.utils.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, 
                                     ListingRepository listingRepository,
                                     CategoryRepository categoryRepository,
                                     PasswordUtil passwordUtil) {
        return args -> {
            if (userRepository.count() == 0) {
                log.info("Creating initial data...");

                User admin = new User();
                admin.setName("Admin User");
                admin.setEmail("admin@campusmart.com");
                admin.setPasswordHash(passwordUtil.hashPassword("admin123"));
                admin.setRole("ADMIN");
                admin.setRating(5.0);
                admin.setTotalSales(0);
                admin.setEmailVerified(true);
                admin.setIsActive(true);
                admin.setCreatedAt(LocalDateTime.now());
                admin = userRepository.save(admin);

                User seller = new User();
                seller.setName("John Seller");
                seller.setEmail("seller@campusmart.com");
                seller.setPasswordHash(passwordUtil.hashPassword("seller123"));
                seller.setRole("SELLER");
                seller.setRating(4.5);
                seller.setTotalSales(10);
                seller.setEmailVerified(true);
                seller.setIsActive(true);
                seller.setCreatedAt(LocalDateTime.now());
                seller = userRepository.save(seller);

                User user = new User();
                user.setName("Jane Buyer");
                user.setEmail("user@campusmart.com");
                user.setPasswordHash(passwordUtil.hashPassword("user123"));
                user.setRole("USER");
                user.setRating(4.0);
                user.setTotalSales(0);
                user.setEmailVerified(true);
                user.setIsActive(true);
                user.setCreatedAt(LocalDateTime.now());
                user = userRepository.save(user);

                if (categoryRepository.count() == 0) {
                    String[][] categories = {
                        {"Textbooks", "fa-book"}, {"Electronics", "fa-laptop"},
                        {"Furniture", "fa-couch"}, {"Clothing", "fa-tshirt"},
                        {"Services", "fa-hand-sparkles"}, {"Freebies", "fa-gift"},
                        {"Sports", "fa-futbol"}, {"Other", "fa-ellipsis-h"}
                    };
                    for (int i = 0; i < categories.length; i++) {
                        Category cat = new Category();
                        cat.setName(categories[i][0]);
                        cat.setIcon(categories[i][1]);
                        cat.setDisplayOrder(i + 1);
                        cat.setIsActive(true);
                        categoryRepository.save(cat);
                    }
                }

                if (listingRepository.count() == 0) {
                    Listing l1 = new Listing();
                    l1.setUser(seller);
                    l1.setTitle("MacBook Pro 2021 - M1 Chip");
                    l1.setDescription("13-inch MacBook Pro with M1 chip, 8GB RAM, 256GB SSD. Excellent condition, battery health 98%.");
                    l1.setCategory("Electronics");
                    l1.setPrice(750.00);
                    l1.setNegotiable(true);
                    l1.setConditionStatus("Excellent");
                    l1.setLocation("Student Center");
                    l1.setStatus("active");
                    l1.setViews(45);
                    l1.setCreatedAt(LocalDateTime.now());
                    l1.setUpdatedAt(LocalDateTime.now());
                    listingRepository.save(l1);

                    Listing l2 = new Listing();
                    l2.setUser(seller);
                    l2.setTitle("Calculus Textbook - 8th Edition");
                    l2.setDescription("Like new condition, minor highlighting on first few pages. Great for MATH101!");
                    l2.setCategory("Textbooks");
                    l2.setPrice(35.00);
                    l2.setNegotiable(true);
                    l2.setConditionStatus("Good");
                    l2.setLocation("Library");
                    l2.setStatus("active");
                    l2.setViews(23);
                    l2.setCreatedAt(LocalDateTime.now());
                    l2.setUpdatedAt(LocalDateTime.now());
                    listingRepository.save(l2);

                    Listing l3 = new Listing();
                    l3.setUser(seller);
                    l3.setTitle("IKEA MALM Study Desk");
                    l3.setDescription("White study desk, 55x26 inches. Perfect condition, moving out sale!");
                    l3.setCategory("Furniture");
                    l3.setPrice(40.00);
                    l3.setNegotiable(true);
                    l3.setConditionStatus("Good");
                    l3.setLocation("Dorm A");
                    l3.setStatus("active");
                    l3.setViews(18);
                    l3.setCreatedAt(LocalDateTime.now());
                    l3.setUpdatedAt(LocalDateTime.now());
                    listingRepository.save(l3);

                    Listing l4 = new Listing();
                    l4.setUser(seller);
                    l4.setTitle("Mechanical Keyboard - Corsair K70");
                    l4.setDescription("RGB backlighting, Cherry MX Red switches. Used for 6 months, like new.");
                    l4.setCategory("Electronics");
                    l4.setPrice(60.00);
                    l4.setNegotiable(true);
                    l4.setConditionStatus("Like New");
                    l4.setLocation("Engineering Building");
                    l4.setStatus("active");
                    l4.setViews(12);
                    l4.setCreatedAt(LocalDateTime.now());
                    l4.setUpdatedAt(LocalDateTime.now());
                    listingRepository.save(l4);
                }

                log.info("========================================");
                log.info("  Initial Data Created Successfully!");
                log.info("========================================");
                log.info("  ADMIN:   admin@campusmart.com / admin123");
                log.info("  SELLER:  seller@campusmart.com / seller123");
                log.info("  USER:    user@campusmart.com / user123");
                log.info("========================================");
            }
        };
    }
}
