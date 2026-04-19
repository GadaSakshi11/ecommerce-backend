package com.sakshi.ecommerce.controller;

import com.sakshi.ecommerce.dto.ProductDTO;
import com.sakshi.ecommerce.entity.Product;
import com.sakshi.ecommerce.repository.ProductRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository){
        this.productRepository = productRepository;
    }

    @PostMapping
    public Product addProduct(@RequestBody Product product) {
        return productRepository.save(product);
    }

    @GetMapping
    public List<ProductDTO> getProducts() {
        return productRepository.findAll().stream().map(p -> {
            ProductDTO dto = new ProductDTO();
            dto.setName(p.getName());
            dto.setPrice(p.getPrice());
            return dto;
        }).toList();
    }
}
