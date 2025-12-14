package com.shop.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.dto.ProductDto;
import com.shop.dto.ProductUpsertRequest;
import com.shop.model.Product;
import com.shop.repository.ProductRepository;
import com.shop.util.PriceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;

    public List<ProductDto> listAll() {
        return productRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public ProductDto getByMasp(String masp) {
        return productRepository.findByMasp(masp)
                .map(this::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
    }

    public Product getEntityByIdOrMasp(Long productId, String masp) {
        if (productId != null) {
            return productRepository.findById(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        }
        if (masp != null && !masp.isBlank()) {
            return productRepository.findByMasp(masp)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        }
        throw new IllegalArgumentException("productId or masp is required");
    }

    public ProductDto create(ProductUpsertRequest req) {
        if (productRepository.existsByMasp(req.getMasp())) {
            throw new IllegalArgumentException("masp already exists");
        }
        Product p = new Product();
        apply(p, req);
        return toDto(productRepository.save(p));
    }

    public ProductDto update(String masp, ProductUpsertRequest req) {
        Product p = productRepository.findByMasp(masp)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        // keep masp stable unless explicitly changed
        if (req.getMasp() != null && !req.getMasp().equals(masp)) {
            if (productRepository.existsByMasp(req.getMasp())) {
                throw new IllegalArgumentException("masp already exists");
            }
            p.setMasp(req.getMasp());
        }
        apply(p, req);
        return toDto(productRepository.save(p));
    }

    public void delete(String masp) {
        Product p = productRepository.findByMasp(masp)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        productRepository.delete(p);
    }

    private void apply(Product p, ProductUpsertRequest req) {
        p.setName(req.getName());
        p.setCompany(req.getCompany());
        p.setImg(req.getImg());

        long priceVnd = PriceUtil.parseVnd(req.getPrice());
        p.setPriceVnd(priceVnd);
        p.setPriceText(PriceUtil.formatVnd(priceVnd));

        p.setStar(req.getStar());
        p.setRateCount(req.getRateCount());

        if (req.getPromo() != null) {
            p.setPromoName(req.getPromo().getName());
            p.setPromoValueText(req.getPromo().getValue());
        } else {
            p.setPromoName(null);
            p.setPromoValueText(null);
        }

        try {
            Map<String, String> detail = req.getDetail();
            p.setDetailJson(detail == null ? null : objectMapper.writeValueAsString(detail));
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid detail JSON");
        }

        if (p.getMasp() == null || p.getMasp().isBlank()) {
            p.setMasp(req.getMasp());
        }
    }

    public ProductDto toDto(Product p) {
        Map<String, String> detail = null;
        if (p.getDetailJson() != null && !p.getDetailJson().isBlank()) {
            try {
                detail = objectMapper.readValue(p.getDetailJson(), new TypeReference<>() {});
            } catch (Exception ignored) {
            }
        }

        ProductDto.PromoDto promo = null;
        if (p.getPromoName() != null && !p.getPromoName().isBlank()) {
            promo = ProductDto.PromoDto.builder()
                    .name(p.getPromoName())
                    .value(p.getPromoValueText() == null ? "" : p.getPromoValueText())
                    .build();
        }

        return ProductDto.builder()
                .id(p.getId())
                .masp(p.getMasp())
                .name(p.getName())
                .company(p.getCompany())
                .img(p.getImg())
                .price(p.getPriceText())
                .star(p.getStar())
                .rateCount(p.getRateCount())
                .promo(promo)
                .detail(detail)
                .build();
    }
}
