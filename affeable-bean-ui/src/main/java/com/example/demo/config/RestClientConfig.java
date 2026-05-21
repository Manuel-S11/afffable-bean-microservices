package com.example.demo.config;

import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

@Configurable
public class RestClientConfig {

	@Bean
	public RestClient restClient() {
		
		return RestClient
				.builder()
				.build();
	}
}
