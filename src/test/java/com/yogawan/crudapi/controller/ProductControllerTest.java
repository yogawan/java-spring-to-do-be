package com.yogawan.crudapi.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.yogawan.crudapi.dto.response.ProductResponse;
import com.yogawan.crudapi.exception.ProductNotFoundException;
import com.yogawan.crudapi.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

	private static final String VALID_BODY = """
			{"name":"Keyboard","description":"Mechanical","price":"250.00"}
			""";

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ProductService productService;

	private static ProductResponse response() {
		return new ProductResponse(1L, "Keyboard", "Mechanical", new BigDecimal("250.00"),
				LocalDateTime.of(2026, 1, 1, 10, 0), LocalDateTime.of(2026, 1, 1, 10, 0));
	}

	@Test
	void postMembuatProductDanMengembalikan201() throws Exception {
		when(productService.create(any())).thenReturn(response());

		mockMvc.perform(post("/api/products")
						.contentType(MediaType.APPLICATION_JSON)
						.content(VALID_BODY))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "/api/products/1"))
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Keyboard"))
				.andExpect(jsonPath("$.price").value(250.00));
	}

	@Test
	void postDenganBodyTidakValidMengembalikan400ProblemDetail() throws Exception {
		mockMvc.perform(post("/api/products")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"","description":"desc","price":"-5.00"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.title").value("Validation failed"))
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
				.andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("name")));
	}

	@Test
	void getSemuaProductMengembalikan200() throws Exception {
		when(productService.findAll()).thenReturn(java.util.List.of(response()));

		mockMvc.perform(get("/api/products"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(1))
				.andExpect(jsonPath("$[0].name").value("Keyboard"));
	}

	@Test
	void getDetailProductMengembalikan200() throws Exception {
		when(productService.findById(1L)).thenReturn(response());

		mockMvc.perform(get("/api/products/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1));
	}

	@Test
	void getDetailProductTidakDitemukanMengembalikan404() throws Exception {
		when(productService.findById(99L)).thenThrow(new ProductNotFoundException(99L));

		mockMvc.perform(get("/api/products/99"))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"))
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void putMemperbaruiProductMengembalikan200() throws Exception {
		when(productService.update(eq(1L), any())).thenReturn(response());

		mockMvc.perform(put("/api/products/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content(VALID_BODY))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Keyboard"));
	}

	@Test
	void deleteMenghapusProductMengembalikan204() throws Exception {
		mockMvc.perform(delete("/api/products/1"))
				.andExpect(status().isNoContent());

		verify(productService).delete(1L);
	}

	@Test
	void deleteProductTidakDitemukanMengembalikan404() throws Exception {
		doThrow(new ProductNotFoundException(99L)).when(productService).delete(99L);

		mockMvc.perform(delete("/api/products/99"))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
	}

}
