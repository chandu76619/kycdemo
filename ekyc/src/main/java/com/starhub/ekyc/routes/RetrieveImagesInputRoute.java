package com.starhub.ekyc.routes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.model.request.RetrieveDocumentsRequest;
import com.starhub.ekyc.processor.DocumentProcessor;
import com.starhub.ekyc.processor.EKYCDBProcessor;
import com.starhub.ekyc.processor.FetchWorkFlowResultsProcessor;
import com.starhub.ekyc.processor.HeaderValidationProcessor;
import com.starhub.ekyc.processor.JumioTokenProcessor;
import com.starhub.ekyc.utils.EKYCUtils;
import com.starhub.ekyc.utils.route.BaseRouteBuilder;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class RetrieveImagesInputRoute extends BaseRouteBuilder {
	
	
	@Autowired
	Environment env;
	
	@Autowired
	EKYCUtils ekycUtil;
	
	@Autowired
	JumioTokenProcessor tokenProcessor;
	
	@Autowired
	FetchWorkFlowResultsProcessor fetchWorkflowResults;
	
	@Autowired
	DocumentProcessor docProcessor;
	
	@Autowired
	EKYCDBProcessor dbprocessor;
	
	@Override
	public void configure() throws Exception {

		super.configure();

		rest(env.getProperty("VERSION"))
		.get("/{accountId}/credentials/{workflowExecutionId}/parts/{categoryType}")
		.id("retrieve images")
		.route()
		.process(new HeaderValidationProcessor())
		.process(setApiNameViaProcess(ApplicationConstants.API_EKYC_04))
		.to("direct:fetchdocuments");
		
		from("direct:fetchdocuments").process(exchange -> {

			RetrieveDocumentsRequest docReq=new RetrieveDocumentsRequest();
			String accountId=exchange.getIn().getHeader(ApplicationConstants.ACCOUNT_ID, String.class);
			String workflowExecutionId=exchange.getIn().getHeader(ApplicationConstants.WORKFLOWEXECUTION_ID, String.class);
			String categoryType=exchange.getIn().getHeader(ApplicationConstants.CATEGORY_TYPE, String.class);

			docReq.setAccountId(accountId);
			docReq.setWorkflowExecutionId(workflowExecutionId);
			docReq.setCategoryType(categoryType);
			
			exchange.getIn().setBody(docReq);
			
			String source=dbprocessor.getAccountbyEKYCAccountId(accountId).getSource();
			exchange.getIn().setHeader("source", source);
			
			ekycUtil.validateRequest(exchange, RetrieveDocumentsRequest.class);
			ekycUtil.retrieveClientConfig(exchange);
		})
		.to("direct:imagedownload")
		 .end();
            }

			/*
			 * private FetchResultDocumentResponse setdocumentResponseFields(Exchange
			 * exchange) { // TODO Auto-generated method stub
			 * 
			 * WorkFlowResultsRequest wfResultsReq
			 * =exchange.getProperty(ApplicationConstants.WORKFLOWRESULT_REQUEST,
			 * WorkFlowResultsRequest.class); FetchResultDocumentResponse docResp=new
			 * FetchResultDocumentResponse();
			 * docResp.setDocumentType(wfResultsReq.getCategory().getType()); String
			 * format=!wfResultsReq.getCategory().getType().equalsIgnoreCase("PDF")?
			 * ApplicationConstants.MIME_TYPE_IMAGE:ApplicationConstants.MIME_TYPE_PDF;
			 * docResp.setMimeType(format); String
			 * content=exchange.getIn().getBody(String.class); docResp.setContent(content);
			 * return docResp; }
			 */

}
