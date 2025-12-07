package com.starhub.ekyc.routes;

import java.util.List;

import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.model.dataformat.JsonDataFormat;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.entity.SHEKYCAccount;
import com.starhub.ekyc.model.request.Account;
import com.starhub.ekyc.model.request.WorkFlowExecutionStatusRequest;
import com.starhub.ekyc.model.response.JumioWorkflowStatusResponse;
import com.starhub.ekyc.processor.ClientCallbackProcessor;
import com.starhub.ekyc.processor.EKYCDBProcessor;
import com.starhub.ekyc.processor.HeaderValidationProcessor;
import com.starhub.ekyc.processor.JumioTokenProcessor;
import com.starhub.ekyc.processor.WorkflowStatusProcessor;
import com.starhub.ekyc.utils.EKYCUtils;
import com.starhub.ekyc.utils.route.BaseRouteBuilder;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class EKYCCallBackRecoveryCronRoute extends BaseRouteBuilder {

	
	@Autowired
	Environment env;
	
	@Autowired
	EKYCUtils ekycUtil;
	
	@Autowired
	EKYCDBProcessor dbProcessor;
	
	@Autowired
	JumioTokenProcessor tokenProcessor;
	
	@Autowired
	WorkflowStatusProcessor statusProcessor;
	
	@Autowired
	ClientCallbackProcessor clientCallbackProcessor;
	
	@Override
	public void configure() throws Exception {

		super.configure();
		
		JsonDataFormat dataFormat = new JsonDataFormat();
	    dataFormat.setUnmarshalType(JumioWorkflowStatusResponse.class);
		
		// from("timer:lostCallbackTimer?period={{ekyc.recovery.timer.period}}")
		rest(env.getProperty("VERSION"))
		.post(ApplicationConstants.PROCESS_PENDING_ACCOUNTS)
		.id(ApplicationConstants.PROCESS_PENDING_ACCOUNTS_ID)
		.route()
		.process(new HeaderValidationProcessor())
		.process(setApiNameViaProcess(ApplicationConstants.API_EKYC_06))
		.process(exchange->{
		List<SHEKYCAccount> pendingAccounts	=dbProcessor.getPendingCallBackAccounts();
		exchange.getIn().setBody(pendingAccounts);
		log.info("No of pending accounts to process:"+pendingAccounts.size());
		})
		.split(body())
		.setHeader(ApplicationConstants.AUTHORIZATION,simple("Bearer ${exchangeProperty.JUMIO_TOKEN}"))
		.setHeader(Exchange.HTTP_METHOD, constant(ApplicationConstants.GET))
		.setHeader("Accept",constant(MediaType.APPLICATION_JSON))
		.setHeader(ApplicationConstants.ACCOUNT_ID,simple("${body.ekycAccountId}"))
		.setHeader(ApplicationConstants.WORKFLOWEXECUTION_ID,simple("${body.ekycWorkflowId}"))
		.setHeader(ApplicationConstants.SOURCE,simple("${body.source}"))
		//.toD
		.to("direct:pendingstatus");
		
		    from("direct:pendingstatus")
		    .process(exchange -> {
		    	String accountId=exchange.getIn().getHeader(ApplicationConstants.ACCOUNT_ID,String.class);
		    	String workflowExecutionId =exchange.getIn().getHeader(ApplicationConstants.WORKFLOWEXECUTION_ID,String.class);
		    	log.info("Processing account:"+accountId);
		    	
		    	ekycUtil.retrieveClientConfig(exchange);
		    	
		    	exchange.setProperty(ApplicationConstants.ACCOUNT_ID, accountId);
		    	exchange.setProperty(ApplicationConstants.WORKFLOWEXECUTION_ID, workflowExecutionId);
		    	String workflowStatusUrl = UriComponentsBuilder
						.fromUriString(env.getProperty("WORKFLOWSTATUS_URL"))
						.buildAndExpand(accountId, workflowExecutionId).toUriString();
				log.debug("Jumio workflowstatusUrl:" + workflowStatusUrl);
				exchange.setProperty(ApplicationConstants.WF_STATUS_URL, workflowStatusUrl);
		    	
		    })
		    .setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.REQUEST_INITIATED))
		    .process(statusProcessor)
		    .process(tokenProcessor)
		    .removeHeaders("*")
		    .setHeader("Authorization", simple("Bearer ${exchangeProperty.JUMIO_TOKEN}"))
	        .setHeader(Exchange.HTTP_METHOD, constant(ApplicationConstants.GET))	
	    	.setHeader(Exchange.CONTENT_TYPE, constant(MediaType.APPLICATION_JSON_VALUE))
	    	.log(LoggingLevel.INFO, ApplicationConstants.JUMIO_HEADER)
			.marshal().json(JsonLibrary.Jackson)
			.toD("${exchangeProperty.WF_STATUS_URL}?bridgeEndpoint=true&sslContextParameters=#sslContextParameters")
			.unmarshal(dataFormat)
			.setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.RESPONSE_RECEIVED))
			.process(statusProcessor)
		    .to("direct:retrievedetails")
		    .choice()
			.when(simple("${exchangeProperty.IS_CALLBACK_ENABLED} != null && ${exchangeProperty.IS_CALLBACK_ENABLED.toUpperCase()} == 'Y'"))
			.setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.REQUEST_INITIATED))
			.process(clientCallbackProcessor)
			.marshal().json(JsonLibrary.Jackson)
			.setHeader(Exchange.CONTENT_TYPE, constant(MediaType.APPLICATION_JSON_VALUE))
			.log(LoggingLevel.INFO, ApplicationConstants.CLIENT_HEADER)
			.log(LoggingLevel.INFO, ApplicationConstants.CLIENT_REQUEST)
//			.marshal().json(JsonLibrary.Jackson)
//			.toD("${exchangeProperty.CLIENT_ENDPOINT}?bridgeEndpoint=true&sslContextParameters=#sslContextParameters")
//			.setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.RESPONSE_RECEIVED))
//			.process(clientCallbackProcessor)
			.end();	

            }
	
}
