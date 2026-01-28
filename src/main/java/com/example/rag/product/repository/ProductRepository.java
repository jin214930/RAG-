package com.example.rag.product.repository;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Score;
import org.springframework.data.domain.SearchResults;
import org.springframework.data.domain.Vector;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.rag.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
	SearchResults<Product> searchByEmbeddingNear(Vector vector, Score score, Limit limit);
}
