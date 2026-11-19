package com.shopeasy.ecommerce_backend.controller;
import com.shopeasy.ecommerce_backend.entity.Product;
import com.shopeasy.ecommerce_backend.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository){
        this.productRepository=productRepository;
    }
    @GetMapping
    public List<Product> getAllProducts(){
        return productRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id){
        Optional<Product> product = productRepository.findById(id);

        if(product.isPresent()){
            return ResponseEntity.ok(product.get());
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product){
        product.setId(null);

        if(product.getRating() == null){
            product.setRating(0.0);
        }
        if(product.getReviews() == null){
            product.setReviews(0);
        }
        if(product.getImage() == null || product.getImage().isBlank()){
            product.setImage("https://placehold.co/300x300?text=New");
        }

        Product saved = productRepository.save(product);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody Product data){
        Optional<Product> existing = productRepository.findById(id);

        if(existing.isEmpty()){
            return ResponseEntity.notFound().build();
        }

        Product product = existing.get();
        product.setName(data.getName());
        product.setPrice(data.getPrice());
        product.setOldPrice(data.getOldPrice());
        product.setCategory(data.getCategory());
        product.setBrand(data.getBrand());
        product.setStock(data.getStock());

        return ResponseEntity.ok(productRepository.save(product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id){
        if(!productRepository.existsById(id)){
            return ResponseEntity.notFound().build();
        }

        productRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

}
