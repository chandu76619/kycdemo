package com.starhub.ekyc.routes;

import org.apache.camel.Exchange;
import org.apache.camel.model.rest.RestParamType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.model.request.Account;
import com.starhub.ekyc.model.request.Accountdto;
import com.starhub.ekyc.processor.AccountProceessor;
import com.starhub.ekyc.processor.HeaderValidationProcessor;
import com.starhub.ekyc.utils.EKYCUtils;
import com.starhub.ekyc.utils.route.BaseRouteBuilder;
@Component
@EnableConfigurationProperties
public class AccountRoutes extends BaseRouteBuilder {

    @Autowired
    Environment env;

    @Autowired
    EKYCUtils ekycUtil;

    @Autowired
    private AccountProceessor accountprocessor;

    @Override
    public void configure() throws Exception {

        super.configure();

        // REST endpoint
        rest(env.getProperty("VERSION"))
            .post(ApplicationConstants.CREATE_ACCOUNT_)
            .consumes("application/json")
            .produces("application/json")
            .type(Accountdto.class)
            .route()
                // Validate mandatory headers (transactionId, etc.)
                .process(new HeaderValidationProcessor())
                
                // Set API name for logging
                .process(setApiNameViaProcess(ApplicationConstants.API_EKYC_01))
                
                // Initialize API stage for processing
                .setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.REQUEST_INITIATED))
                
                // Forward to direct route
                .to("direct:account");
        rest(env.getProperty("VERSION"))
        .get(ApplicationConstants.Featch_Details_byid)
        .param().name("accountId").type(RestParamType.path).required(true).endParam()
        .produces("application/json")
        .route()
            .routeId("getAccountRoute")
            // Validate mandatory headers
            .process(new HeaderValidationProcessor())
            // Set API name for logging
            .process(setApiNameViaProcess(ApplicationConstants.API_EKYC_01))
            // Initialize API stage
            .setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.REQUEST_INITIATED))
            // Forward to direct route
            .to("direct:account");

       /* // Direct route for account processing
        from("direct:account")
            .routeId("createAccountRoute")

            // Validate request body
            .process(exchange -> {
                ekycUtil.validateRequest(exchange, Accountdto.class);
            })

            // Process account creation
            .process(accountprocessor);
    }*/
        from("direct:account")
        .routeId("accountProcessorRoute")
        .process(exchange -> {
            String method = exchange.getIn().getHeader(Exchange.HTTP_METHOD, String.class);
            if (ApplicationConstants.POST.equalsIgnoreCase(method)) {
                ekycUtil.validateRequest(exchange, Accountdto.class);
            }
        })
        .process(accountprocessor);
}}