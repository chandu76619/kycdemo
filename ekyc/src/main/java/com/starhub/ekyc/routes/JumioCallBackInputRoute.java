package com.starhub.ekyc.routes;

import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import com.starhub.ekyc.config.ClientCredentialsConfig;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.model.request.JumioCallBackRequest;
import com.starhub.ekyc.model.response.CommonResponse;
import com.starhub.ekyc.processor.CallBackProcessor;
import com.starhub.ekyc.processor.ClientCallbackProcessor;
import com.starhub.ekyc.processor.EKYCDBProcessor;
import com.starhub.ekyc.processor.HeaderValidationProcessor;
import com.starhub.ekyc.processor.JumioTokenProcessor;
import com.starhub.ekyc.utils.EKYCUtils;
import com.starhub.ekyc.utils.route.BaseRouteBuilder;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JumioCallBackInputRoute extends BaseRouteBuilder   {

	@Autowired
	Environment env;
	
	@Autowired
	EKYCUtils ekycUtil;
	
	@Autowired
	CallBackProcessor callbackProcessor;
	
	@Autowired
	JumioTokenProcessor tokenProcessor;
	
	@Autowired
	ClientCredentialsConfig clientConfig;
	
	@Autowired
	EKYCDBProcessor dbProcessor;
	
	@Autowired
	ClientCallbackProcessor clientCallbackProcessor;
	
	@Override
	public void configure() throws Exception {

		super.configure();

		rest(env.getProperty("VERSION"))
		.post(ApplicationConstants.WORKFLOW_CALLBACK_ROUTE)
		.id(ApplicationConstants.WORKFLOW_CALLBACK_ID)
		.type(JumioCallBackRequest.class)
		.route()
		.process(new HeaderValidationProcessor())
		.process(setApiNameViaProcess(ApplicationConstants.API_EKYC_02))
		.process(exchange->{
			
			exchange.setProperty(ApplicationConstants.CALLBACK_REQUEST ,exchange.getIn().getBody(JumioCallBackRequest.class));
			
			JumioCallBackRequest callbackReq=exchange.getIn().getBody(JumioCallBackRequest.class);
			log.info("callback request:"+ callbackReq);
			
			exchange.setProperty(ApplicationConstants.ACCOUNT_ID, callbackReq.getAccount().getId());
			exchange.setProperty(ApplicationConstants.WORKFLOWEXECUTION_ID, callbackReq.getWorkflowExecution().getId());
			CommonResponse response = new CommonResponse();			
	    	response.setStatus(ApplicationConstants.SUCCESSFUL);
	    	response.setCode(ApplicationConstants.SUCCESSFUL_CODE);
			response.setDesc("Success");
			response.setTimestamp(EKYCUtils.getDateForCommonRes());
			response.setTransactionId(
					String.valueOf(exchange.getProperty(ApplicationConstants.CAMEL_REST_HEADER_TRX_ID)));
			exchange.getIn().setBody(response);	    	
			
			ekycUtil.manageMDCContext( ApplicationConstants.MDC_SET,exchange);	
		})
		.wireTap("direct:jumiocallback")
		.end();		
		
		from("direct:jumiocallback")
		.process(callbackProcessor)
		.process(exchange->{
			ekycUtil.manageMDCContext( ApplicationConstants.MDC_GET,exchange);	
			ekycUtil.retrieveClientConfig(exchange);
			
		})
		.to("direct:retrievedetails")/** for retrieving workflow execution details from jumio **/ 
		.choice()
		.when(simple("${exchangeProperty.IS_CALLBACK_ENABLED} != null && ${exchangeProperty.IS_CALLBACK_ENABLED.toUpperCase()} == 'Y'"))
		.setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.REQUEST_INITIATED))
		.process(clientCallbackProcessor)
		.marshal().json(JsonLibrary.Jackson)
		.setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
		.log(LoggingLevel.INFO, ApplicationConstants.CLIENT_HEADER)
		.log(LoggingLevel.INFO, ApplicationConstants.CLIENT_REQUEST)
		.marshal().json(JsonLibrary.Jackson)
		.toD("${exchangeProperty.CLIENT_ENDPOINT}?bridgeEndpoint=true&sslContextParameters=#sslContextParameters")
		.setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.RESPONSE_RECEIVED))
		.process(clientCallbackProcessor)
		.end()		;

		    	}
	
}
