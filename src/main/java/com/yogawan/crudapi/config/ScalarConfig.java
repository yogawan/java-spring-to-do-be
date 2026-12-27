package com.yogawan.crudapi.config;

import com.scalar.maven.core.ScalarProperties;
import com.scalar.maven.webmvc.ScalarWebMvcController;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;

@Controller
public class ScalarConfig extends ScalarWebMvcController {

	@Override
	protected ScalarProperties configureProperties(ScalarProperties properties, HttpServletRequest request) {
		properties.setUrl("/v3/api-docs");
		properties.setPageTitle("Product CRUD API Reference");
		return properties;
	}

}
