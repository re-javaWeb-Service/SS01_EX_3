package com.re.bt3;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private List<Product> products = new ArrayList<>();
    private AtomicLong nextId = new AtomicLong(1);

    static class Product {
        private Long id; private String name; private String quality;
        public Product() {}
        public Product(Long id, String name, String quality) { this.id = id; this.name = name; this.quality = quality; }
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getQuality() { return quality; }
        public void setQuality(String quality) { this.quality = quality; }
    }

    @GetMapping
    public ResponseEntity<List<Product>> getProducts(){
        return new ResponseEntity<>(products,HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Product> addProduct(@RequestBody Product product){
        if(product.getId()==null){
            product.setId(nextId.getAndIncrement());
            products.add(product);
            return new ResponseEntity<Product>(product,HttpStatus.OK);
        }
        return ResponseEntity.badRequest().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product ){
        Optional<Product> existsProduct = products.stream().filter(s->s.getId().equals(id)).findFirst();
        if(existsProduct.isEmpty()){
            return  ResponseEntity.notFound().build();
        }
        Product product1 = existsProduct.get();
        product1.setName(product.getName());
        product1.setQuality(product.getQuality());
        return new ResponseEntity(product1,HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {

        Optional<Product> existsProduct = products.stream()
                .filter(s -> s.getId().equals(id))
                .findFirst();

        if (existsProduct.isEmpty()) {
            return ResponseEntity.notFound().build(); // 404
        }

        products.remove(existsProduct.get());

        return ResponseEntity.noContent().build(); // 204
    }
}

