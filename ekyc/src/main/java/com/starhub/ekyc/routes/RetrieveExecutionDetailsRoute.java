package com.starhub.ekyc.routes;

import java.io.InputStream;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.model.dataformat.JsonDataFormat;
import org.apache.commons.io.IOUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.starhub.ekyc.config.ClientCredentialsConfig;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.entity.SHEKYCAccount;
import com.starhub.ekyc.entity.SHEKYCDocs;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.model.request.ClientCredentials;
import com.starhub.ekyc.model.request.JumioCallBackRequest;
import com.starhub.ekyc.model.response.CommonResponse;
import com.starhub.ekyc.model.response.JumioWorkflowStatusResponse;
import com.starhub.ekyc.model.response.WorkflowResultsResponse;
import com.starhub.ekyc.processor.ClientCallbackProcessor;
import com.starhub.ekyc.processor.EKYCDBProcessor;
import com.starhub.ekyc.processor.GeneratePDFProcessor;
import com.starhub.ekyc.processor.HeaderValidationProcessor;
import com.starhub.ekyc.processor.JumioTokenProcessor;
import com.starhub.ekyc.processor.WorkflowExecutionResultsProcessor;
import com.starhub.ekyc.utils.EKYCUtils;
import com.starhub.ekyc.utils.route.BaseRouteBuilder;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class RetrieveExecutionDetailsRoute  extends BaseRouteBuilder   {

	@Autowired
	Environment env;
	
	@Autowired
	JumioTokenProcessor tokenProcessor;
	
	@Autowired
	WorkflowExecutionResultsProcessor resultsProcessor;
	
	@Autowired
	EKYCDBProcessor dbProcessor;
	
	@Autowired
	ClientCredentialsConfig clientConfig;
	
	@Autowired
	GeneratePDFProcessor generatePdfProcessor;
	
	@Autowired
	EKYCUtils ekycUtil;
	
	@Autowired
	ClientCallbackProcessor callbackProcessor;
	
	@Override
	public void configure() throws Exception {

		super.configure();
		
		JsonDataFormat dataFormat = new JsonDataFormat();
		  dataFormat.setUnmarshalType(WorkflowResultsResponse.class);

		from("direct:retrievedetails")
		.process(exchange -> {
					String accountId = exchange.getProperty(ApplicationConstants.ACCOUNT_ID, String.class);
					String workflowExecutionId = exchange.getProperty(ApplicationConstants.WORKFLOWEXECUTION_ID,
							String.class);
					log.debug("Results to be fetched for account id:" + accountId);
					String workflowResultsUrl = UriComponentsBuilder
							.fromUriString(env.getProperty("WORKFLOWRESULTS_URL"))
							.buildAndExpand(accountId, workflowExecutionId).toUriString();
					log.info("Jumio workflowResultsUrl:" + workflowResultsUrl);
					exchange.setProperty(ApplicationConstants.WF_RESULTS_URL, workflowResultsUrl);

				})
		.process(tokenProcessor)
	    .setHeader(ApplicationConstants.AUTHORIZATION,simple("Bearer ${exchangeProperty.JUMIO_TOKEN}"))
	    .setHeader(Exchange.HTTP_METHOD, constant(ApplicationConstants.GET))	
	    .setHeader(Exchange.CONTENT_TYPE, constant(MediaType.APPLICATION_JSON))
	    .log(LoggingLevel.INFO, ApplicationConstants.JUMIO_HEADER)
		.setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.REQUEST_INITIATED))
		.process(resultsProcessor)
		.toD("${exchangeProperty.WF_RESULTS_URL}?bridgeEndpoint=true&sslContextParameters=#sslContextParameters")		
		.unmarshal(dataFormat)
		.setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.RESPONSE_RECEIVED))
		.process(resultsProcessor)	/** updating transactions table with workflow results response and updating docs table with document hrefs **/
		.bean(ekycUtil,"prepareClientPayload")
	    .bean(ekycUtil, "manageMDCContext( '" + ApplicationConstants.MDC_SET + "')")
		.wireTap("direct:fetchdocumentcontent")
		.end();		
		
		/**This flow is to fetch the presigned url and save it to db by calling jumio generate api**/ 
		 from("direct:fetchdocumentcontent")
		.choice()
		.when(simple(" ${exchangeProperty.WF_RESULT_STATUS.toUpperCase()} != 'INITIATED' " ))
		.process(exchange->{
			ekycUtil.manageMDCContext( ApplicationConstants.GET,exchange);
			String workflowResultsUrl=UriComponentsBuilder.
	    			fromUriString(env.getProperty("WORKFLOWGENERATE_URL"))
	    			.buildAndExpand(exchange.getProperty(ApplicationConstants.ACCOUNT_ID,String.class) ,exchange.getProperty(ApplicationConstants.WORKFLOWEXECUTION_ID,String.class)).toUriString();
	    	
			exchange.setProperty(ApplicationConstants.WF_GENERATE_PDF_URL, workflowResultsUrl);
		})
		.setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.REQUEST_INITIATED))
	    .setHeader(ApplicationConstants.AUTHORIZATION,simple("Bearer ${exchangeProperty.JUMIO_TOKEN}"))
        .setHeader(Exchange.HTTP_METHOD, constant(ApplicationConstants.GET))	
  	    .setHeader(Exchange.CONTENT_TYPE, constant(MediaType.APPLICATION_JSON_VALUE))
  	    .log(LoggingLevel.INFO, ApplicationConstants.JUMIO_HEADER)
  	    .log(LoggingLevel.INFO, "Endpoint to fetch presigned url :: ${exchangeProperty.WF_GENERATE_PDF_URL}")
		.process(generatePdfProcessor)
		.toD("${exchangeProperty.WF_GENERATE_PDF_URL}?bridgeEndpoint=true&sslContextParameters=#sslContextParameters")		
		.convertBodyTo(String.class)
		.setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.RESPONSE_RECEIVED))
		.process(generatePdfProcessor)
		.end();
//		.process(exchange->{
//			List<SHEKYCDocs> ekycDocs =	dbProcessor.getWorkflowDocs(exchange.getProperty(ApplicationConstants.ACCOUNT_ID, String.class), exchange.getProperty(ApplicationConstants.WORKFLOWEXECUTION_ID, String.class));
//			
//			exchange.getIn().setBody(ekycDocs);
//			
//		})
//		.split(body())
//		.process(tokenProcessor)
//		.setHeader("docId",simple("${body.docId}"))
//		.setHeader("Authorization",simple("Bearer ${exchangeProperty.JUMIO_TOKEN}"))
//		.setHeader(Exchange.HTTP_METHOD, constant("GET"))
//		.setHeader("Accept",constant("application/octet-stream"))
//		.toD("${body.retrievalEndPoint}?bridgeEndpoint=true&sslContextParameters=#sslContextParameters")
//		.process(exchange -> {
//            InputStream inputStream = exchange.getIn().getBody(InputStream.class);
//            byte[] docBytes =  IOUtils.toByteArray(inputStream);
//            String base64Content = Base64.getEncoder().encodeToString(docBytes);
//            Long docId=exchange.getIn().getHeader("docId",Long.class);
//            dbProcessor.saveDocContent(docId,base64Content);
//        })
//		.end();

		    	}
	
}
