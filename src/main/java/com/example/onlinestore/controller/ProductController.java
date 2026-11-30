package com.example.onlinestore.controller;


import com.example.onlinestore.model.Product;
import com.example.onlinestore.service.ProductService;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.onlinestore.dto.ProductResponse;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestBody;
import com.example.onlinestore.dto.ProductRequest;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;


import java.util.List;

@RestController
@RequestMapping("/api/products")


public class ProductController {

    private final ProductService productService;


    public ProductController(ProductService productService) {
        this.productService = productService;

    }
@GetMapping
    public List<Product> getAllProducts(){
        return productService.getAllProducts();
}


//Получить товар по ID
@GetMapping("/{id}")
public ProductResponse getProductById(@PathVariable Long id) {
    Product product = productService.getProductById(id);
    if (product == null) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
    return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getPrice(),
            product.getCategory());
}

    @PostMapping
    public Product createProduct(@Valid @RequestBody ProductRequest request) {

        Product product = new Product();

        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());

        return productService.addProduct(product);
    }
@PutMapping("/{id}")
    public Product updateProduct(
            @PathVariable Long id,
            @RequestBody Product product) {
        return productService.updateProduct(id, product.getName(), product.getPrice(),product.getCategory());

}
@DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id) {
         productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
}
@GetMapping("/search")
    public List<Product> searchProducts(@RequestParam String name){
        return productService.searchProducts(name);
}
@GetMapping("/category")
    public List<Product> searchCategories(@RequestParam String category){
        return productService.searchCategories(category);
}
@GetMapping("/price")
    public List<Product> searchPrices(@RequestParam double min, @RequestParam double max){
        return productService.searchPrices(min, max);
}

@GetMapping("/filter")
    public List<Product> filterProducts(@RequestParam String category, @RequestParam double minPrice, @RequestParam double maxPrice){
        return productService.findByCategoryAndPriceRange();
}
    // Pagination + Sorting
    @GetMapping("/page")
    public Page<Product> getProductsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "price") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return productService.getProductsPage(
                page,
                size,
                sortBy,
                direction
        );
    }


}
