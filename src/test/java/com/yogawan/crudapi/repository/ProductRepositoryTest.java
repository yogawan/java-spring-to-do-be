package com.yogawan.crudapi.repository;

import java.math.BigDecimal;

import com.yogawan.crudapi.config.JpaAuditingConfig;
import com.yogawan.crudapi.entity.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(JpaAuditingConfig.class)
class ProductRepositoryTest {

	@Autowired
	private ProductRepository productRepository;

	@Test
	void saveMengisiAuditTimestampDanId() {
		Product saved = productRepository.saveAndFlush(
				new Product("Laptop", "Gaming laptop", new BigDecimal("1500.00")));

		assertThat(saved.getId()).isNotNull();
		assertThat(saved.getCreatedAt()).isNotNull();
		assertThat(saved.getUpdatedAt()).isNotNull();
		assertThat(productRepository.findById(saved.getId())).contains(saved);
	}

}
