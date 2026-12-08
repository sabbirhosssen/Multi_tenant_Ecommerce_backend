package com.sabbirhosssen.saas_ecommerce_backend.controller;

import com.sabbirhosssen.saas_ecommerce_backend.config.TenantContext;
import com.sabbirhosssen.saas_ecommerce_backend.model.Product;
import com.sabbirhosssen.saas_ecommerce_backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products" )
@RequiredArgsConstructor
//@CrossOrigin(origins = "*")
@Slf4j
public class ProductController {

    private final ProductRepository productRepository;

    @GetMapping
    public ResponseEntity<Page<Product>> getAllProducts(Pageable pageable) {
        Long tenantId = TenantContext.getCurrentTenant();
        log.debug("Fetching all products for tenant: {}", tenantId);

        if (tenantId == null) {
            return ResponseEntity.badRequest().build();
        }

        Page<Product> products = productRepository.findActiveProductsForTenant(tenantId, pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Long tenantId = TenantContext.getCurrentTenant();
        log.debug("Fetching product with ID: {} for tenant: {}", id, tenantId);

        if (tenantId == null) {
            return ResponseEntity.badRequest().build();
        }

        return productRepository.findByIdForTenant(tenantId, id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<Page<Product>> getProductsByCategory(
            @PathVariable String category,
            Pageable pageable) {
        Long tenantId = TenantContext.getCurrentTenant();
        log.debug("Fetching products in category: {} for tenant: {}", category, tenantId);

        if (tenantId == null) {
            return ResponseEntity.badRequest().build();
        }

        Page<Product> products = productRepository.findByCategoryForTenant(tenantId, category, pageable);
        return ResponseEntity.ok(products);
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        Long tenantId = TenantContext.getCurrentTenant();
        log.debug("Creating new product: {} for tenant: {}", product.getName(), tenantId);

        if (tenantId == null) {
            return ResponseEntity.badRequest().build();
        }
        product.setId(null);
        product.setTenantId(tenantId);
        Product savedProduct = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestBody Product productDetails) {
        Long tenantId = TenantContext.getCurrentTenant();
        log.debug("Updating product with ID: {} for tenant: {}", id, tenantId);

        if (tenantId == null) {
            return ResponseEntity.badRequest().build();
        }

        return productRepository.findByIdForTenant(tenantId, id)
                .map(product -> {
                    product.setName(productDetails.getName());
                    product.setDescription(productDetails.getDescription());
                    product.setPrice(productDetails.getPrice());
                    product.setCategory(productDetails.getCategory());
                    product.setStockQuantity(productDetails.getStockQuantity());
                    product.setIsActive(productDetails.getIsActive());
                    Product updated = productRepository.save(product);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        Long tenantId = TenantContext.getCurrentTenant();
        log.debug("Deleting product with ID: {} for tenant: {}", id, tenantId);

        if (tenantId == null) {
            return ResponseEntity.badRequest().build();
        }

        if (productRepository.findByIdForTenant(tenantId, id).isPresent()) {
            productRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
