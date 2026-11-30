
package com.example.onlinestore.service;

import com.example.onlinestore.model.Product;
import com.example.onlinestore.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
//Constructor
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

//GETALL
    public List<Product> getAllProducts() {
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
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Product not found"
            );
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



}
