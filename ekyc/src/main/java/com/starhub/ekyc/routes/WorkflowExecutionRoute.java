package com.starhub.ekyc.routes;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.rest.RestBindingMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.apache.camel.model.rest.RestParamType;

import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.processor.WorkflowExecutionProcessor;

@Component
public class WorkflowExecutionRoute extends RouteBuilder {

    @Autowired
    private WorkflowExecutionProcessor workflowExecutionProcessor;

    private static final String VERSION = "/v1/jumio";

    @Override
    public void configure() throws Exception {

        // Global exception handling for this route
        onException(Exception.class)
            .handled(true)
            .process(exchange -> {
                Exception exception = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
                String message = exception != null ? exception.getMessage() : "Internal Server Error";
                exchange.getMessage().setHeader(Exchange.CONTENT_TYPE, MediaType.APPLICATION_JSON);
                exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, 500);
                exchange.getMessage().setBody("{\"error\":\"" + message + "\"}");
            });

        // REST endpoint using existing RouteConfig settings
        rest(VERSION)
        .get(ApplicationConstants.workflow)
        .description("Get workflow execution status")
        .param().name("transactionId").type(RestParamType.query).required(false).endParam()
        .param().name("accountId").type(RestParamType.query).required(true).endParam()
        .param().name("workflowExecutionId").type(RestParamType.query).required(true).endParam()
        .produces(MediaType.APPLICATION_JSON_VALUE)
        .to("direct:workflowStatus");

        // Route to call the processor
        from("direct:workflowStatus")
            .routeId("workflowStatusRoute")
            .process(workflowExecutionProcessor);
    }
}
