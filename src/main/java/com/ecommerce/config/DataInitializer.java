package com.ecommerce.config;

import com.ecommerce.entity.*;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            seedUsers();
        }
        if (categoryRepository.count() == 0) {
            seedCategories();
        }
        if (productRepository.count() == 0) {
            seedProducts();
        }
        log.info("✅ ShopWave data initialization complete.");
    }

    private void seedUsers() {
        User admin = User.builder()
                .firstName("Admin").lastName("ShopWave")
                .username("admin").email("admin@shopwave.com")
                .password(passwordEncoder.encode("admin123"))
                .role(User.Role.ADMIN).build();

        User customer = User.builder()
                .firstName("John").lastName("Doe")
                .username("johndoe").email("john@example.com")
                .password(passwordEncoder.encode("password123"))
                .role(User.Role.CUSTOMER).build();

        userRepository.saveAll(List.of(admin, customer));
        log.info("✅ Seeded {} users", 2);
    }

    private void seedCategories() {
        List<Category> categories = List.of(
            Category.builder().name("Electronics").slug("electronics")
                .description("Smartphones, laptops, accessories and more")
                .imageUrl("https://images.unsplash.com/photo-1498049794561-7780e7231661?w=400").build(),
            Category.builder().name("Clothing").slug("clothing")
                .description("Trendy fashion for men and women")
                .imageUrl("https://images.unsplash.com/photo-1441986300917-64674bd600d8?w=400").build(),
            Category.builder().name("Books").slug("books")
                .description("Bestsellers, textbooks, and more")
                .imageUrl("https://images.unsplash.com/photo-1507842217343-583bb7270b66?w=400").build(),
            Category.builder().name("Home & Kitchen").slug("home-kitchen")
                .description("Everything for your home")
                .imageUrl("https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400").build(),
            Category.builder().name("Sports").slug("sports")
                .description("Sports equipment and activewear")
                .imageUrl("https://images.unsplash.com/photo-1517649763962-0c623066013b?w=400").build(),
            Category.builder().name("Beauty").slug("beauty")
                .description("Skincare, makeup, and personal care")
                .imageUrl("https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=400").build()
        );
        categoryRepository.saveAll(categories);
        log.info("✅ Seeded {} categories", categories.size());
    }

    private void seedProducts() {
        Category electronics = categoryRepository.findBySlug("electronics").orElseThrow();
        Category clothing   = categoryRepository.findBySlug("clothing").orElseThrow();
        Category books      = categoryRepository.findBySlug("books").orElseThrow();
        Category home       = categoryRepository.findBySlug("home-kitchen").orElseThrow();
        Category sports     = categoryRepository.findBySlug("sports").orElseThrow();
        Category beauty     = categoryRepository.findBySlug("beauty").orElseThrow();

        List<Product> products = List.of(
            Product.builder().name("Wireless Noise-Cancelling Headphones")
                .description("Premium over-ear headphones with 30-hour battery, active noise cancellation, and hi-fi audio quality. Perfect for music lovers and remote workers.")
                .price(new BigDecimal("79.99")).originalPrice(new BigDecimal("129.99"))
                .stock(50).brand("SoundCore").rating(4.5).reviewCount(128).featured(true)
                .imageUrl("https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400")
                .category(electronics).build(),

            Product.builder().name("4K Ultra HD Smart TV – 55\"")
                .description("Crystal-clear 4K display with HDR10+, built-in streaming apps, and voice assistant support. Transform your living room experience.")
                .price(new BigDecimal("499.99")).originalPrice(new BigDecimal("699.99"))
                .stock(20).brand("VisionTech").rating(4.7).reviewCount(89).featured(true)
                .imageUrl("https://images.unsplash.com/photo-1593359677879-a4bb92f4834b?w=400")
                .category(electronics).build(),

            Product.builder().name("Mechanical Gaming Keyboard – RGB")
                .description("Tactile blue switches, per-key RGB lighting, N-key rollover, and aircraft-grade aluminum frame. Built for competitive gaming.")
                .price(new BigDecimal("59.99")).originalPrice(new BigDecimal("89.99"))
                .stock(75).brand("KeyMaster").rating(4.6).reviewCount(203)
                .imageUrl("https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400")
                .category(electronics).build(),

            Product.builder().name("Slim Fit Oxford Shirt – Navy")
                .description("Classic slim-fit Oxford shirt crafted from 100% premium cotton. Perfect for business casual or weekend outings.")
                .price(new BigDecimal("34.99")).originalPrice(new BigDecimal("49.99"))
                .stock(100).brand("StyleCo").rating(4.3).reviewCount(56).featured(true)
                .imageUrl("https://images.unsplash.com/photo-1594938298603-c8148c4b1a68?w=400")
                .category(clothing).build(),

            Product.builder().name("Women's Running Leggings")
                .description("High-waist compression leggings with moisture-wicking fabric and hidden side pockets. Ideal for yoga, running, or gym sessions.")
                .price(new BigDecimal("29.99")).originalPrice(new BigDecimal("44.99"))
                .stock(80).brand("ActiveWear").rating(4.8).reviewCount(312)
                .imageUrl("https://images.unsplash.com/photo-1506629082955-511b1aa562c8?w=400")
                .category(clothing).build(),

            Product.builder().name("Clean Code – Robert C. Martin")
                .description("A handbook of agile software craftsmanship. One of the most influential programming books every developer should read.")
                .price(new BigDecimal("24.99")).originalPrice(new BigDecimal("34.99"))
                .stock(60).brand("Prentice Hall").rating(4.9).reviewCount(1247).featured(true)
                .imageUrl("https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400")
                .category(books).build(),

            Product.builder().name("Stainless Steel Cookware Set – 12pc")
                .description("Professional-grade 12-piece cookware set with tri-ply construction for even heat distribution. Oven and dishwasher safe.")
                .price(new BigDecimal("149.99")).originalPrice(new BigDecimal("249.99"))
                .stock(30).brand("ChefMate").rating(4.6).reviewCount(78)
                .imageUrl("https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400")
                .category(home).build(),

            Product.builder().name("Yoga Mat – Non-Slip 6mm")
                .description("Eco-friendly TPE yoga mat with alignment lines, carrying strap, and superior grip for hot yoga, Pilates, and stretching.")
                .price(new BigDecimal("39.99")).originalPrice(new BigDecimal("59.99"))
                .stock(90).brand("ZenFit").rating(4.7).reviewCount(455).featured(true)
                .imageUrl("https://images.unsplash.com/photo-1599901860904-17e6ed7083a0?w=400")
                .category(sports).build(),

            Product.builder().name("Vitamin C Serum – 20%")
                .description("Brightening serum with 20% Vitamin C, hyaluronic acid, and niacinamide. Reduces dark spots and evens skin tone in 4 weeks.")
                .price(new BigDecimal("19.99")).originalPrice(new BigDecimal("35.99"))
                .stock(150).brand("GlowLab").rating(4.8).reviewCount(924)
                .imageUrl("https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400")
                .category(beauty).build(),

            Product.builder().name("Bluetooth Earbuds – True Wireless")
                .description("Compact TWS earbuds with 8-hour playtime, IPX5 water resistance, and touch controls. Crystal clear calls and deep bass.")
                .price(new BigDecimal("49.99")).originalPrice(new BigDecimal("79.99"))
                .stock(65).brand("SoundCore").rating(4.4).reviewCount(387)
                .imageUrl("https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=400")
                .category(electronics).build(),

            Product.builder().name("Denim Jacket – Vintage Wash")
                .description("Classic unisex denim jacket with vintage wash finish and slightly oversized fit. A wardrobe essential for every season.")
                .price(new BigDecimal("54.99")).originalPrice(new BigDecimal("79.99"))
                .stock(45).brand("UrbanEdge").rating(4.5).reviewCount(167)
                .imageUrl("https://images.unsplash.com/photo-1551537482-f2075a1d41f2?w=400")
                .category(clothing).build(),

            Product.builder().name("Espresso Machine – 15 Bar")
                .description("Professional 15-bar pressure espresso machine with built-in milk frother. Make barista-quality coffee at home.")
                .price(new BigDecimal("189.99")).originalPrice(new BigDecimal("289.99"))
                .stock(25).brand("BrewMaster").rating(4.6).reviewCount(134).featured(true)
                .imageUrl("https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=400")
                .category(home).build()
        );

        productRepository.saveAll(products);
        log.info("✅ Seeded {} products", products.size());
    }
}
