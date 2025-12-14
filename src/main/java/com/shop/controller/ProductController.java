package com.shop.controller;

import com.shop.dto.ProductDto;
import com.shop.dto.ProductUpsertRequest;
import com.shop.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public List<ProductDto> list() {
        return productService.listAll();
    }

    @GetMapping("/{masp}")
    public ProductDto get(@PathVariable String masp) {
        return productService.getByMasp(masp);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ProductDto create(@Valid @RequestBody ProductUpsertRequest req) {
        return productService.create(req);
    }

    @PutMapping("/{masp}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductDto update(@PathVariable String masp, @Valid @RequestBody ProductUpsertRequest req) {
        return productService.update(masp, req);
    }

    @DeleteMapping("/{masp}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable String masp) {
        productService.delete(masp);
    }
}
