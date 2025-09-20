package com.restservice.controller;

import org.springframework.web.bind.annotation.*;
import com.restservice.model.Product;
import com.restservice.service.ProductService;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	@PostMapping
	public Product createProduct(@RequestParam String name, @RequestParam Product.Category category) {
		return productService.create(name, category);
	}

	@GetMapping
	public List<Product> getAllProducts() {
		return productService.getAll();
	}

	@GetMapping("/{id}")
	public Product getProductById(@PathVariable Long id) {
		return productService.getById(id);
	}

	@PutMapping("/{id}")
	public Product updateProduct(@PathVariable Long id, @RequestParam String name, @RequestParam Product.Category category) {
		return productService.update(id, name, category);
	}

	@DeleteMapping("/{id}")
	public void deleteProduct(@PathVariable Long id) {
		productService.delete(id);
	}

	@GetMapping("/category/{category}")
	public List<Product> getProductsByCategory(@PathVariable Product.Category category) {
		return productService.findByCategory(category);
	}
}
