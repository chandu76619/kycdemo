package com.starhub.ekyc.routes;

import java.util.List;
import java.util.Map;

import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.component.jackson.JacksonDataFormat;
import org.apache.camel.model.dataformat.JsonDataFormat;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.apache.camel.model.rest.RestParamType;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.starhub.ekyc.config.ClientCredentialsConfig;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.entity.SHEKYCTransDetails;
import com.starhub.ekyc.enums.RequestType;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.model.request.Account;
import com.starhub.ekyc.model.request.WorkFlowExecutionStatusRequest;
import com.starhub.ekyc.model.response.CommonResponse;
import com.starhub.ekyc.model.response.JumioWorkflowStatusResponse;
import com.starhub.ekyc.model.response.WorkflowResultsResponse;
import com.starhub.ekyc.processor.EKYCDBProcessor;
import com.starhub.ekyc.processor.GeneratePDFProcessor;
import com.starhub.ekyc.processor.HeaderValidationProcessor;
import com.starhub.ekyc.processor.JumioTokenProcessor;
import com.starhub.ekyc.processor.WorkflowExecutionResultsProcessor;
import com.starhub.ekyc.processor.WorkflowStatusProcessor;
import com.starhub.ekyc.utils.EKYCUtils;
import com.starhub.ekyc.utils.route.BaseRouteBuilder;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class WorkflowExecutionResultsInputRoute extends BaseRouteBuilder {
	
	
	@Autowired
	Environment env;
	
	@Autowired
	EKYCUtils ekycUtil;
	
	@Autowired
	EKYCDBProcessor dbProcessor;
	
	@Autowired
	WorkflowStatusProcessor statusProcessor;
	
	@Autowired
	JumioTokenProcessor tokenProcessor;
	
	@Override
	public void configure() throws Exception {

		super.configure();
		

		JsonDataFormat dataFormat = new JsonDataFormat();
	    dataFormat.setUnmarshalType(JumioWorkflowStatusResponse.class);

		rest(env.getProperty("VERSION"))
		.get(ApplicationConstants.WORKFLOW_RESULT_ROUTE)
		.id(ApplicationConstants.WORKFLOW_RESULT_ID)
		 .params(getParamDefinitions())
         .param().name("accountId").type(RestParamType.query).endParam()
         .param().name("workflowExecutionId").type(RestParamType.query).endParam()
         .param().name("source").type(RestParamType.query).endParam()
		.outType(CommonResponse.class)
		.route()
		.process(new HeaderValidationProcessor())
		.process(setApiNameViaProcess(ApplicationConstants.API_EKYC_03))
		.to("direct:workflowexecutionresults");
		
		    from("direct:workflowexecutionresults")
		    .process(exchange -> {
		    	String accountId=exchange.getIn().getHeader(ApplicationConstants.ACCOUNT_ID,String.class);
		    	String workflowExecutionId =exchange.getIn().getHeader(ApplicationConstants.WORKFLOWEXECUTION_ID,String.class);
		    	WorkFlowExecutionStatusRequest workflowStatusReq=new WorkFlowExecutionStatusRequest();
		    	workflowStatusReq.setAccountId(accountId);
		    	workflowStatusReq.setWorkflowExecutionId(workflowExecutionId);
		    	workflowStatusReq.setSource(exchange.getIn().getHeader("source",String.class));	
		    	
		    	exchange.getIn().setBody(workflowStatusReq)	; 
		    	ekycUtil.validateRequest(exchange, WorkFlowExecutionStatusRequest.class);
		    	ekycUtil.retrieveClientConfig(exchange);
		    	exchange.setProperty(ApplicationConstants.ACCOUNT_ID, accountId);
		    	exchange.setProperty(ApplicationConstants.WORKFLOWEXECUTION_ID, workflowExecutionId);   		
		    	findCallBackTransaction(exchange);
		    })
		    .choice()
		    .when(simple("${exchangeProperty.IS_CALLBACK_DONE} != null && ${exchangeProperty.IS_CALLBACK_DONE.toUpperCase()} == 'Y'"))
		    .process(exchange->{
		    	Gson gson=new Gson();
		    	String workflowResultResponse=  	exchange.getProperty(ApplicationConstants.WORKFLOWEXECUTION_RESULT ,String.class);
		    	WorkflowResultsResponse wfResultResponse= gson.fromJson(workflowResultResponse,WorkflowResultsResponse.class);
		    	exchange.getIn().setBody(wfResultResponse);
		    	ekycUtil.prepareClientPayload(exchange);		    	
		    })
		    .otherwise()
		    .to("direct:workflowstatus");
		    
		    
		    
		     from("direct:workflowstatus")
		    .process(exchange->{
		    	
		    	String accountId = exchange.getProperty(ApplicationConstants.ACCOUNT_ID, String.class);
				String workflowExecutionId = exchange.getProperty(ApplicationConstants.WORKFLOWEXECUTION_ID,
						String.class);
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
			.end();
		    
	}
            

	
	public void findCallBackTransaction(Exchange exchange) throws EKYCCommonException {
		String accountId = exchange.getProperty(ApplicationConstants.ACCOUNT_ID, String.class);

		List<SHEKYCTransDetails> transactionList = dbProcessor.fetchTransactionsByAccountId(accountId);
		transactionList.stream()
				.filter(transaction -> transaction.getApiType().equalsIgnoreCase(RequestType.JUMIO_CALLBACK.toString()))
				.forEach(transaction -> {
					exchange.setProperty(ApplicationConstants.IS_CALLBACK_DONE, "Y");
					String workflowResultsResponse = transactionList.stream()
							.filter(wftransaction -> wftransaction.getApiType()
									.equalsIgnoreCase(RequestType.RETRIEVE_WORKFLOW_RESULTS.toString()))
							.findFirst().get().getResponsePayload();
					exchange.setProperty(ApplicationConstants.WORKFLOWEXECUTION_RESULT, workflowResultsResponse);
				});

	}
	
}
