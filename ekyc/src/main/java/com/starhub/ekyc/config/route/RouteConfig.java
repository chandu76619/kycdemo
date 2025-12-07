package com.starhub.ekyc.config.route;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.rest.RestBindingMode;
import org.springframework.stereotype.Component;

@Component
public class RouteConfig extends RouteBuilder {

	@Override
	public void configure() throws Exception {

		restConfiguration()
		.component("servlet")
		.bindingMode(RestBindingMode.json)
		.apiContextPath("/api-doc")
		.apiProperty("api.title", "ekyc-common-service Rest APIs")
		.apiProperty("api.version", "0.0.1")
		.apiProperty("base.path", "ekyc")
		.apiProperty("cors", "true");
	}
}
