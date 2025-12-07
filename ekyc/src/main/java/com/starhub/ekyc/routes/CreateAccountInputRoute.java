package com.starhub.ekyc.routes;

import java.util.Arrays;
import java.util.List;

import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import org.springframework.http.MediaType;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.model.request.Account;
import com.starhub.ekyc.model.response.CommonResponse;
import com.starhub.ekyc.processor.CreateAccountProcessor;
import com.starhub.ekyc.processor.EKYCDBProcessor;
import com.starhub.ekyc.processor.HeaderValidationProcessor;
import com.starhub.ekyc.processor.JumioTokenProcessor;
import com.starhub.ekyc.utils.EKYCUtils;
import com.starhub.ekyc.utils.route.BaseRouteBuilder;

@Component
@EnableConfigurationProperties
public class CreateAccountInputRoute extends BaseRouteBuilder  {
	
	@Autowired
	Environment env;
	
	@Autowired
	EKYCUtils ekycUtil;
	
	@Autowired
	JumioTokenProcessor tokenProcessor;
	
	@Autowired
	CreateAccountProcessor accountProcessor;
	
	@Override
	public void configure() throws Exception {

		super.configure();

		rest(env.getProperty("VERSION"))
		.post(ApplicationConstants.CREATE_ACCOUNT_ROUTE)
		.id(ApplicationConstants.CREATE_ACCOUNT_ID)
		.type(Account.class)
		.route()
		.process(new HeaderValidationProcessor())
		.process(setApiNameViaProcess(ApplicationConstants.API_EKYC_01))//"API-REST-EKYC-01"
		.to("direct:createaccount");
		
		from("direct:createaccount").process(exchange -> {

			ekycUtil.validateRequest(exchange, Account.class);

			Account account = exchange.getIn().getBody(Account.class);

			String workFlowKey = account.getWorkflowDefinition().getKey();

			List<String> acceptedKeys = Arrays.asList(env.getProperty("JUMIO.SUPPORTEDKEYS").split(","));

			if (!acceptedKeys.contains(workFlowKey))
				throw new EKYCCommonException(ErrorCode.BAD_REQUEST,
						"Provided workflowkey :" + workFlowKey + " is not present in configured workflowkeys");

			exchange.setProperty(ApplicationConstants.API_STAGE, ApplicationConstants.REQUEST_INITIATED);
		})
			.process(accountProcessor)
		    .process(tokenProcessor)
		    .removeHeaders("*")
		    .setHeader("Authorization", simple("Bearer ${exchangeProperty.JUMIO_TOKEN}"))
	        .setHeader(Exchange.HTTP_METHOD, constant(ApplicationConstants.POST))	
	    	.setHeader(Exchange.CONTENT_TYPE, constant(MediaType.APPLICATION_JSON_VALUE))
	    	.log(LoggingLevel.INFO, ApplicationConstants.JUMIO_HEADER)
	    	.log(LoggingLevel.INFO,  ApplicationConstants.JUMIO_REQUEST)
			.marshal().json(JsonLibrary.Jackson)
			.toD("{{CREATEACCOUNT_URL}}?bridgeEndpoint=true&sslContextParameters=#sslContextParameters")
			.streamCaching()
			.convertBodyTo(String.class)
			.setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.RESPONSE_RECEIVED))
			.process(accountProcessor)
			.unmarshal().json(JsonLibrary.Jackson)
			.process(exchange->{
				CommonResponse response = new CommonResponse();
				String createAccountResponse=exchange.getIn().getBody(String.class);
				response.setStatus(ApplicationConstants.SUCCESSFUL);
				response.setCode(ApplicationConstants.SUCCESSFUL_CODE);
				response.setTimestamp(EKYCUtils.getDateForCommonRes());
				response.setTransactionId(
						String.valueOf(exchange.getProperty(ApplicationConstants.CAMEL_REST_HEADER_TRX_ID)));
				response.setResponseInfo(createAccountResponse);
				
				exchange.getIn().setBody(response);
			})
            .end();
            }

}
