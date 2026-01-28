package com.example.rag.product.repository;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import com.example.rag.product.document.ProductDocument;

public interface ProductDocumentRepository extends ElasticsearchRepository<ProductDocument, Long> {
}
