package com.example.rag.product.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.rag.product.entity.Product;
import com.example.rag.product.service.ProductChatService;
import com.example.rag.product.service.ProductService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {
	private final ProductService productService;
	private final ProductChatService productChatService;

	// ==================== CREATE ====================
	@PostMapping
	public ResponseEntity<Product> create(@RequestBody CreateRequest request) {
		Product product = productService.create(request.name(), request.keywords());
		return ResponseEntity.ok(product);
	}

	// ==================== READ ====================
	@GetMapping("/{id}")
	public ResponseEntity<Product> findById(@PathVariable Long id) {
		return productService.findById(id)
			.map(ResponseEntity::ok)
			.orElse(ResponseEntity.notFound().build());
	}

	@GetMapping
	public ResponseEntity<List<Product>> findAll() {
		return ResponseEntity.ok(productService.findAll());
	}

	// ==================== UPDATE ====================
	@PutMapping("/{id}")
	public ResponseEntity<Product> update(@PathVariable Long id, @RequestBody UpdateRequest request) {
		try {
			Product product = productService.update(id, request.name(), request.keywords());
			return ResponseEntity.ok(product);
		} catch (RuntimeException e) {
			return ResponseEntity.notFound().build();
		}
	}

	// ==================== DELETE ====================
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		productService.delete(id);
		return ResponseEntity.noContent().build();
	}

	// ==================== KNN SEARCH ====================
	@PostMapping("/search")
	public ResponseEntity<List<Product>> knnSearch(
		@RequestBody SearchRequest request) {
		List<Product> results = productService.knnSearch(request.keywords(), request.k());
		return ResponseEntity.ok(results);
	}

	@GetMapping("/{id}/similar")
	public ResponseEntity<List<Product>> findSimilarProducts(
		@PathVariable Long id,
		@RequestParam(defaultValue = "5") int k) {
		try {
			List<Product> results = productService.findSimilarProducts(id, k);
			return ResponseEntity.ok(results);
		} catch (RuntimeException e) {
			return ResponseEntity.notFound().build();
		}
	}

	// ==================== CHAT ====================
	@PostMapping("/chat")
	public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
		var response = productChatService.chat(request.message());
		return ResponseEntity.ok(new ChatResponse(response.message()));
	}

	// ==================== Request DTOs ====================
	public record CreateRequest(String name, List<String> keywords) {
	}

	public record UpdateRequest(String name, List<String> keywords) {
	}

	public record SearchRequest(List<String> keywords, int k) {
		public SearchRequest {
			if (k <= 0)
				k = 10;
		}
	}

	public record ChatRequest(String message) {
	}

	public record ChatResponse(String message) {
	}
}
