package com.example.rag.product.entity;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.Array;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String name;

	@JdbcTypeCode(SqlTypes.VECTOR)
	@Array(length = 384)
	private float[] embedding;

	@OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ProductKeyword> keywords = new ArrayList<>();

	public void addKeyword(ProductKeyword keyword) {
		keywords.add(keyword);
		keyword.setProduct(this);
	}

	public void removeKeyword(ProductKeyword keyword) {
		keywords.remove(keyword);
		keyword.setProduct(null);
	}

	public void addKeyword(String keywordText) {
		ProductKeyword keyword = new ProductKeyword(keywordText);
		addKeyword(keyword);
	}
}
