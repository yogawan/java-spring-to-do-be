package com.yogawan.crudapi.service;

import java.util.List;

import com.yogawan.crudapi.dto.request.ProductRequest;
import com.yogawan.crudapi.dto.response.ProductResponse;
import com.yogawan.crudapi.entity.Product;
import com.yogawan.crudapi.exception.ProductNotFoundException;
import com.yogawan.crudapi.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

	private final ProductRepository productRepository;

	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Transactional
	public ProductResponse create(ProductRequest request) {
		Product product = new Product(request.name(), request.description(), request.price());
		return toResponse(productRepository.save(product));
	}

	@Transactional(readOnly = true)
	public List<ProductResponse> findAll() {
		return productRepository.findAll().stream()
				.map(ProductService::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public ProductResponse findById(Long id) {
		return productRepository.findById(id)
				.map(ProductService::toResponse)
				.orElseThrow(() -> new ProductNotFoundException(id));
	}

	@Transactional
	public ProductResponse update(Long id, ProductRequest request) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ProductNotFoundException(id));
		product.setName(request.name());
		product.setDescription(request.description());
		product.setPrice(request.price());
		return toResponse(productRepository.save(product));
	}

	@Transactional
	public void delete(Long id) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ProductNotFoundException(id));
		productRepository.delete(product);
	}

	private static ProductResponse toResponse(Product product) {
		return new ProductResponse(
				product.getId(),
				product.getName(),
				product.getDescription(),
				product.getPrice(),
				product.getCreatedAt(),
				product.getUpdatedAt());
	}

}
