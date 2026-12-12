
package com.example.onlinestore.service;

import com.example.onlinestore.model.Product;
import com.example.onlinestore.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.apache.coyote.Response;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Sort;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository;

//Constructor
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

//GET ALL
    public List<Product> getAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll();
    }
//GET BY ID
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));
    }

//ADD
    public Product addProduct(Product product) {
        product.setId(null);
        return productRepository.save(product);
    }
//UPDATE
    public Product updateProduct(Long id, String name, double price, String category) {
        Product product = getProductById(id);

        product.setName(name);
        product.setPrice(price);
        product.setCategory(category);

        return productRepository.save(product);
    }
//DELETE
@Transactional
public void deleteProduct(Long id){
    if ((!productRepository.existsById(id))){
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
    }
    productRepository.deleteById(id);
}


    public List<Product> searchProducts(String name){
        return productRepository.findByNameContainingIgnoreCase(name);
    }
    public List<Product> searchCategories(String category){
        return productRepository.findByCategoryIgnoreCase(category);
    }
    public List<Product> searchPrices(double min, double max){
        return productRepository.findByPriceBetween(min, max);
    }
    public List<Product> findByCategoryAndPriceRange(){
        return productRepository.findByCategoryAndPriceRange( "Smartphones",
                100000,
                500000
        );
    }

    // Pagination + Sorting
    public Page<Product> getProductsPage(
            int page,
            int size,
            String sortBy,
            String direction
    ) {
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page cannot be negative"
            );
        }
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Size must be between 1 and 100"
            );
        }
        if (sortBy == null ||
                !List.of("id", "name", "price", "category").contains(sortBy)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sort field"
            );
        }
        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be asc or desc"
            );
        }
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );
        return productRepository.findAll(pageable);
    }
@Transactional
    public Product updateProduct(Long id, Product updatedProduct) {
        Product product = productRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));
        product.setName(updatedProduct.getName());
        product.setPrice(updatedProduct.getPrice());
        product.setCategory(updatedProduct.getCategory());

        return product;
}
}
