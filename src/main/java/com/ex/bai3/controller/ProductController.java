package com.ex.bai3.controller;
import com.ex.bai3.entity.Product;
import com.ex.bai3.repository.ProductRepository;
import com.ex.bai3.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductRepository productRepository;

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return new ResponseEntity<>(
                productService.getAllProducts(),
                HttpStatus.OK
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {

        try {
            return new ResponseEntity<>(
                    productService.getProductById(id),
                    HttpStatus.OK
            );
        } catch (RuntimeException e) {
            return new ResponseEntity<>(
                    e.getMessage(),
                    HttpStatus.NOT_FOUND
            );
        }
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(
            @Valid @RequestBody Product product
    ) {

        return new ResponseEntity<>(
                productService.createProduct(product),
                HttpStatus.CREATED
        );
    }

    // Bài 4
    // Cập nhật toàn bộ sản phẩm (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFull(
            @PathVariable Long id,
            @Valid @RequestBody Product product
    ) {

        // Kiểm tra tồn tại
        Optional<Product> optionalProduct = productRepository.findById(id);

        if (optionalProduct.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Giữ nguyên id cũ
        product.setId(id);

        // Lưu cập nhật
        Product updatedProduct = productRepository.save(product);

        return ResponseEntity.ok(updatedProduct);
    }


    // Cập nhật một phần sản phẩm (PATCH)
    @PatchMapping("/{id}")
    public ResponseEntity<?> updatePartial(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates
    ) {

        Optional<Product> optionalProduct = productRepository.findById(id);

        if (optionalProduct.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Product existingProduct = optionalProduct.get();

        // Cập nhật name nếu có
        if (updates.containsKey("name")) {
            existingProduct.setName(updates.get("name").toString());
        }

        // Cập nhật price nếu có
        if (updates.containsKey("price")) {
            existingProduct.setPrice(
                    Double.parseDouble(updates.get("price").toString())
            );
        }

        Product updatedProduct = productRepository.save(existingProduct);

        return ResponseEntity.ok(updatedProduct);
    }


    // Xóa sản phẩm (DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        // Kiểm tra tồn tại
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        // Xóa
        productRepository.deleteById(id);

        // 204 No Content
        return ResponseEntity.noContent().build();
    }
}
