package com.example.rag.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.rag.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
