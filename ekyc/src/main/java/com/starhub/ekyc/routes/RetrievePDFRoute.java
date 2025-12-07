package com.starhub.ekyc.routes;

import org.apache.camel.Exchange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.entity.SHEKYCDocs;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.processor.DocumentProcessor;
import com.starhub.ekyc.processor.EKYCDBProcessor;
import com.starhub.ekyc.processor.HeaderValidationProcessor;
import com.starhub.ekyc.utils.route.BaseRouteBuilder;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class RetrievePDFRoute extends BaseRouteBuilder {
	@Autowired
	Environment env;

	@Autowired
	DocumentProcessor documentProcessor;

	@Autowired
	EKYCDBProcessor dbProcessor;

	@Override
	public void configure() throws Exception {

		super.configure();

		
		rest(env.getProperty("VERSION"))
		.get("/{accountId}/credentials/{workflowExecutionId}/PDF")
		.id("retrieve pdf")
		.route()
		.process(new HeaderValidationProcessor())
		.process(setApiNameViaProcess(ApplicationConstants.API_EKYC_05))
		.process(exchange -> {
			String accountId = exchange.getIn().getHeader(ApplicationConstants.ACCOUNT_ID, String.class);
			String workFlowId = exchange.getIn().getHeader(ApplicationConstants.WORKFLOWEXECUTION_ID, String.class);

			exchange.setProperty(ApplicationConstants.CATEGORY_TYPE, ApplicationConstants.CATEGORY_TYPE_PDF);			
			SHEKYCDocs ekycDoc = dbProcessor.getWorkflowDocs(accountId, workFlowId).stream()
					.filter(doc -> doc.getClassifier().equalsIgnoreCase(ApplicationConstants.CATEGORY_TYPE_PDF)).findFirst()
					.orElseThrow(() -> new EKYCCommonException(ErrorCode.BAD_REQUEST,
							ApplicationConstants.NO_RECORD_FOUND.toString()+"For given category :"+ApplicationConstants.CATEGORY_TYPE_PDF));

			String docEndPoint = ekycDoc.getEndpoint();

			exchange.setProperty(ApplicationConstants.DOCUMENT_ENDPOINT, docEndPoint);

		})
		.setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.REQUEST_INITIATED))
		.process(documentProcessor)
		.setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.RESPONSE_RECEIVED))
		.process(documentProcessor)
		.setHeader("Location", simple("${exchangeProperty.DOCUMENT_EP}"))
		.setHeader(ApplicationConstants.AXWAY_REDIRECT_CODE, constant(302))
		.end();
	}

}
