package com.shop.seeder;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.model.Product;
import com.shop.model.Role;
import com.shop.model.User;
import com.shop.repository.ProductRepository;
import com.shop.repository.UserRepository;
import com.shop.util.PriceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ObjectMapper objectMapper;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        seedAdmin();
        seedProductsIfEmpty();
    }

    private void seedAdmin() {
        userRepository.findByUsername("admin").orElseGet(() -> userRepository.save(
                User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("adadad"))
                        .role(Role.ADMIN)
                        .off(false)
                        .build()
        ));
    }

    private void seedProductsIfEmpty() throws Exception {
        if (productRepository.count() > 0) return;

        ClassPathResource res = new ClassPathResource("seed/products.json");
        String json = new String(res.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        List<Map<String, Object>> items = objectMapper.readValue(json, new TypeReference<>() {});

        for (Map<String, Object> item : items) {
            String masp = (String) item.get("masp");
            String name = (String) item.get("name");
            String company = (String) item.get("company");
            String img = (String) item.get("img");
            String priceText = (String) item.get("price");
            Number star = (Number) item.getOrDefault("star", 0);
            Number rateCount = (Number) item.getOrDefault("rateCount", 0);

            @SuppressWarnings("unchecked")
            Map<String, Object> promo = (Map<String, Object>) item.get("promo");

            @SuppressWarnings("unchecked")
            Map<String, String> detail = (Map<String, String>) item.get("detail");

            long priceVnd = PriceUtil.parseVnd(priceText);

            Product p = Product.builder()
                    .masp(masp)
                    .name(name)
                    .company(company)
                    .img(img)
                    .priceVnd(priceVnd)
                    .priceText(PriceUtil.formatVnd(priceVnd))
                    .star(star == null ? 0 : star.intValue())
                    .rateCount(rateCount == null ? 0 : rateCount.intValue())
                    .promoName(promo == null ? null : (String) promo.get("name"))
                    .promoValueText(promo == null ? null : String.valueOf(promo.getOrDefault("value", "")))
                    .detailJson(detail == null ? null : objectMapper.writeValueAsString(detail))
                    .build();

            productRepository.save(p);
        }
    }
}
