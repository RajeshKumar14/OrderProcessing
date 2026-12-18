package com.kpmg.PaymentService.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {
	
	@Bean
	public OpenAPI paymentOpenApi() {
		final String authName = "Internal-service";
		return new OpenAPI()
				.info(new Info().title("Payment Service API").description("Internal Payment Authorization Service")
						.version("1.0.0"))
				.addSecurityItem(new SecurityRequirement().addList(authName))
				.components(new Components().addSecuritySchemes(authName, 
						new SecurityScheme()
						.name("x-internal-token")
						.type(SecurityScheme.Type.APIKEY)
						.in(SecurityScheme.In.HEADER)));
	}
}
