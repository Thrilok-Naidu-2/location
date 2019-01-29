package com.marksandspencer.location.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import springfox.documentation.builders.ParameterBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.schema.ModelRef;
import springfox.documentation.service.Parameter;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebMvc
@EnableSwagger2
public class SwaggerConfig {

	@Value("${location.uuid.key:x-transaction-id}")
	private String appUuidKey;

	/**
	 * Build an api to use for Swagger documentation.
	 *
	 * @return api path built for swagger.
	 */
	@Bean
	public Docket api() {
		return new Docket(DocumentationType.SWAGGER_2)
				.globalOperationParameters(getOperationParameters())
				.select()
				.apis(RequestHandlerSelectors.withClassAnnotation(RestController.class))
				.paths(PathSelectors.any())
				.build();
	}

	private List<Parameter> getOperationParameters() {
		final Parameter applicationNameParam = new ParameterBuilder()
				.name("Application-Name")
				.description("Application-Name needs to be present for every request")
				.modelRef(new ModelRef("string"))
				.parameterType("header")
				.required(true)
				.build();
		final Parameter transactionIdParam = new ParameterBuilder()
				.name(appUuidKey)
				.description("x-transaction-id keeps track of the request/response transactions.")
				.modelRef(new ModelRef("string"))
				.parameterType("header")
				.required(false)
				.build();
		return Arrays.asList(applicationNameParam, transactionIdParam);
	}
}
