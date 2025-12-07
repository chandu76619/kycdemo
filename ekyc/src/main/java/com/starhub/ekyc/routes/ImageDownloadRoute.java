package com.starhub.ekyc.routes;

import java.io.InputStream;
import java.util.Base64;

import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.entity.SHEKYCDocs;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.processor.DocumentProcessor;
import com.starhub.ekyc.processor.EKYCDBProcessor;
import com.starhub.ekyc.processor.JumioTokenProcessor;
import com.starhub.ekyc.utils.route.BaseRouteBuilder;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class ImageDownloadRoute extends BaseRouteBuilder {

	@Autowired
	EKYCDBProcessor dbprocessor;
	
	@Autowired
	JumioTokenProcessor tokenProcessor;
	
	@Autowired
	DocumentProcessor documentProcessor;

	@Override
	public void configure() throws Exception {

		super.configure();

		from("direct:imagedownload").
		process(exchange -> {
			String categoryType = exchange.getIn().getHeader(ApplicationConstants.CATEGORY_TYPE, String.class);
			String accountId = exchange.getIn().getHeader(ApplicationConstants.ACCOUNT_ID, String.class);
			String workflowExecutionId = exchange.getIn().getHeader(ApplicationConstants.WORKFLOWEXECUTION_ID,
					String.class);

			SHEKYCDocs ekycDoc = dbprocessor.getWorkflowDocs(accountId, workflowExecutionId).stream()
					.filter(doc -> doc.getClassifier().equalsIgnoreCase(categoryType)).findFirst()
					.orElseThrow(() -> new EKYCCommonException(ErrorCode.BAD_REQUEST,
							ApplicationConstants.NO_RECORD_FOUND.toString()+"For given category "+categoryType));
					
			String docEndPoint =ekycDoc.getEndpoint();
			
			exchange.setProperty(ApplicationConstants.CATEGORY_TYPE, ekycDoc.getClassifier()+"_IMAGE");

			exchange.setProperty(ApplicationConstants.DOCUMENT_ENDPOINT, docEndPoint);

		})
		.setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.REQUEST_INITIATED))
		.process(documentProcessor)
		.process(tokenProcessor)
		.removeHeaders("*")
		.setHeader(ApplicationConstants.AUTHORIZATION,simple("Bearer ${exchangeProperty.JUMIO_TOKEN}"))
	    .setHeader(Exchange.HTTP_METHOD, constant(ApplicationConstants.GET))	
	    .setHeader("Accept",constant(MediaType.APPLICATION_OCTET_STREAM_VALUE))
	    .log(LoggingLevel.INFO, ApplicationConstants.JUMIO_HEADER)
		.log(LoggingLevel.INFO, "document endpoint : ${exchangeProperty.DOCUMENT_EP} ")	
		.toD("${exchangeProperty.DOCUMENT_EP}?bridgeEndpoint=true&sslContextParameters=#sslContextParameters")
		 .process(exchange -> {
             InputStream inputStream = exchange.getIn().getBody(InputStream.class);
             byte[] docBytes =  IOUtils.toByteArray(inputStream);
             String base64 = Base64.getEncoder().encodeToString(docBytes);
             exchange.getIn().setBody(base64);
         })
		 .setProperty(ApplicationConstants.API_STAGE, constant(ApplicationConstants.RESPONSE_RECEIVED))
		 .process(documentProcessor)
		.end();
	}

}
