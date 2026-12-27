package com.yogawan.crudapi.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.yogawan.crudapi.dto.request.ProductRequest;
import com.yogawan.crudapi.dto.response.ProductResponse;
import com.yogawan.crudapi.entity.Product;
import com.yogawan.crudapi.exception.ProductNotFoundException;
import com.yogawan.crudapi.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

	@Mock
	private ProductRepository productRepository;

	@InjectMocks
	private ProductService productService;

	private static ProductRequest request() {
		return new ProductRequest("Keyboard", "Mechanical keyboard", new BigDecimal("250.00"));
	}

	@Test
	void createMenyimpanProductDanMengembalikanResponse() {
		when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
			Product product = invocation.getArgument(0);
			var entity = new Product(product.getName(), product.getDescription(), product.getPrice());
			var idField = Product.class.getDeclaredField("id");
			idField.setAccessible(true);
			idField.set(entity, 1L);
			return entity;
		});

		ProductResponse result = productService.create(request());

		ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
		verify(productRepository).save(captor.capture());
		assertThat(captor.getValue().getName()).isEqualTo("Keyboard");
		assertThat(result.id()).isEqualTo(1L);
		assertThat(result.name()).isEqualTo("Keyboard");
		assertThat(result.price()).isEqualByComparingTo("250.00");
	}

	@Test
	void findAllMengembalikanSemuaProduct() {
		Product product = new Product("Mouse", "Wireless", new BigDecimal("100.00"));
		when(productRepository.findAll()).thenReturn(List.of(product));

		List<ProductResponse> result = productService.findAll();

		assertThat(result).hasSize(1);
		assertThat(result.getFirst().name()).isEqualTo("Mouse");
	}

	@Test
	void findByIdMengembalikanProduct() {
		Product product = new Product("Mouse", "Wireless", new BigDecimal("100.00"));
		when(productRepository.findById(5L)).thenReturn(Optional.of(product));

		ProductResponse result = productService.findById(5L);

		assertThat(result.name()).isEqualTo("Mouse");
	}

	@Test
	void findByIdMelemparExceptionSaatTidakDitemukan() {
		when(productRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> productService.findById(99L))
				.isInstanceOf(ProductNotFoundException.class)
				.hasMessageContaining("99");
	}

	@Test
	void updateMemperbaruiFieldProduct() {
		Product product = new Product("Old", "Old desc", new BigDecimal("10.00"));
		when(productRepository.findById(2L)).thenReturn(Optional.of(product));
		when(productRepository.save(product)).thenReturn(product);

		ProductResponse result = productService.update(2L, request());

		assertThat(result.name()).isEqualTo("Keyboard");
		assertThat(result.description()).isEqualTo("Mechanical keyboard");
		assertThat(result.price()).isEqualByComparingTo("250.00");
	}

	@Test
	void updateMelemparExceptionSaatTidakDitemukan() {
		when(productRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> productService.update(99L, request()))
				.isInstanceOf(ProductNotFoundException.class);
		verify(productRepository, never()).save(any());
	}

	@Test
	void deleteMenghapusProduct() {
		Product product = new Product("Mouse", "Wireless", new BigDecimal("100.00"));
		when(productRepository.findById(3L)).thenReturn(Optional.of(product));

		productService.delete(3L);

		verify(productRepository).delete(product);
	}

	@Test
	void deleteMelemparExceptionSaatTidakDitemukan() {
		when(productRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> productService.delete(99L))
				.isInstanceOf(ProductNotFoundException.class);
		verify(productRepository, never()).delete(any());
	}

}
