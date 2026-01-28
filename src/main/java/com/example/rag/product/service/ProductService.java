package com.example.rag.product.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.rag.product.document.ProductDocument;
import com.example.rag.product.entity.Product;
import com.example.rag.product.entity.ProductKeyword;
import com.example.rag.product.repository.ProductDocumentRepository;
import com.example.rag.product.repository.ProductRepository;

import co.elastic.clients.elasticsearch._types.KnnSearch;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {
	private final ProductRepository productRepository;
	private final ProductDocumentRepository productDocumentRepository;
	private final EmbeddingModel embeddingModel;
	private final ElasticsearchTemplate elasticsearchTemplate;

	protected Product _create(String name, List<String> keywords) {
		Product product = new Product();
		product.setName(name);

		keywords.forEach(product::addKeyword);
		return productRepository.save(product);
	}

	@Transactional
	public Product create(String name, List<String> keywords) {
		Product product = this._create(name, keywords);
		List<float[]> embeddings = embeddingModel.embed(keywords);
		ProductDocument document = new ProductDocument();
		document.setId(product.getId());
		document.setEmbedding(calculateAverage(embeddings));
		productDocumentRepository.save(document);
		return product;
	}

	public Optional<Product> findById(Long id) {
		return productRepository.findById(id);
	}

	public List<Product> findAll() {
		return productRepository.findAll().stream().toList();
	}

	public Optional<ProductDocument> findDocumentById(Long id) {
		return productDocumentRepository.findById(id);
	}

	@Transactional
	public Product update(Long id, String name, List<String> keywords) {
		Product product = productRepository.findById(id)
			.orElseThrow(() -> new RuntimeException("Product not found: " + id));

		product.setName(name);
		product.getKeywords().clear();
		keywords.forEach(product::addKeyword);

		Product savedProduct = productRepository.save(product);

		ProductDocument doc = productDocumentRepository.findById(id)
			.orElse(new ProductDocument());
		doc.setId(savedProduct.getId());

		if (!keywords.isEmpty()) {
			List<float[]> embeddings = embeddingModel.embed(keywords);
			doc.setEmbedding(calculateAverage(embeddings));
		}

		productDocumentRepository.save(doc);
		return savedProduct;
	}

	@Transactional
	public void delete(Long id) {
		productRepository.deleteById(id);
		productDocumentRepository.deleteById(id);
	}

	public List<Product> knnSearch(List<String> keywords, int k) {
		if (keywords == null || keywords.isEmpty()) {
			return List.of();
		}

		List<float[]> embeddings = embeddingModel.embed(keywords);
		float[] queryVector = calculateAverage(embeddings);

		List<ProductDocument> docs = knnSearchByVector(queryVector, "embedding", k, k * 2);
		List<Long> ids = docs.stream().map(ProductDocument::getId).toList();

		// KNN 결과 순서대로 정렬
		Map<Long, Product> productMap = productRepository.findAllById(ids).stream()
			.collect(Collectors.toMap(Product::getId, p -> p));

		return ids.stream()
			.map(productMap::get)
			.filter(Objects::nonNull)
			.toList();
	}

	@Transactional(readOnly = true)
	public List<Product> findSimilarProducts(Long id, int k) {
		Product product = productRepository.findById(id)
			.orElseThrow(() -> new RuntimeException("Product not found: " + id));

		List<String> keywords = product.getKeywords().stream()
			.map(ProductKeyword::getKeyword)
			.toList();

		return knnSearch(keywords, k + 1).stream()
			.filter(p -> !p.getId().equals(id))
			.limit(k)
			.toList();
	}

	public List<ProductDocument> knnSearchByVector(float[] queryVector, String field, int k, int numCandidates) {
		List<Float> vectorList = toFloatList(queryVector);

		KnnSearch knnSearch = KnnSearch.of(knn -> knn
			.queryVector(vectorList)
			.field(field)
			.k(k)
			.numCandidates(numCandidates)
		);

		NativeQuery query = NativeQuery.builder()
			.withKnnSearches(knnSearch)
			.build();

		SearchHits<ProductDocument> searchHits = elasticsearchTemplate.search(query, ProductDocument.class);
		return searchHits.getSearchHits().stream()
			.map(SearchHit::getContent)
			.toList();
	}

	private List<Float> toFloatList(float[] array) {
		List<Float> list = new java.util.ArrayList<>(array.length);
		for (float v : array) {
			list.add(v);
		}
		return list;
	}

	private float[] calculateAverage(List<float[]> vectors) {
		if (vectors.isEmpty())
			return new float[0];

		int dimension = vectors.get(0).length;
		float[] sum = new float[dimension];

		for (float[] vector : vectors) {
			for (int i = 0; i < dimension; i++) {
				sum[i] += vector[i];
			}
		}

		for (int i = 0; i < dimension; i++) {
			sum[i] /= vectors.size();
		}

		return sum;
	}
}
