package com.starhub.ekyc.processor;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.transaction.Transactional;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.entity.SHEKYCAccount;
import com.starhub.ekyc.entity.SHEKYCDocs;
import com.starhub.ekyc.entity.SHEKYCTransDetails;
import com.starhub.ekyc.enums.AccountStatus;
import com.starhub.ekyc.enums.RequestStatus;
import com.starhub.ekyc.enums.RequestType;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.utils.EKYCUtils;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class GeneratePDFProcessor implements Processor {

	@Autowired
	EKYCDBProcessor dbProcessor;

	SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	Gson gson = new Gson();

	@Override
	@Transactional
	public void process(Exchange exchange) throws Exception {
		// TODO Auto-generated method stub

		String transactionId = null;
		String accountId = exchange.getProperty(ApplicationConstants.ACCOUNT_ID, String.class);
		SHEKYCAccount ekycAccount = dbProcessor.getAccountbyEKYCAccountId(accountId);

		if (exchange.getProperty(ApplicationConstants.API_STAGE, String.class)
				.equalsIgnoreCase(ApplicationConstants.REQUEST_INITIATED)) {
			transactionId = ApplicationConstants.WF_API_NAME + UUID.randomUUID();
			exchange.setProperty(ApplicationConstants.TRANSACTION_ID,transactionId );
			SHEKYCTransDetails transaction = new SHEKYCTransDetails();
			transaction.setApiType(RequestType.RETRIEVE_PRESIGNED_URL.toString());
			transaction.setSource(ApplicationConstants.SOURCE_OCP);
			transaction.setCreatedDate(formatter.parse(EKYCUtils.getDateForCommonRes()));
			transaction.setRequestPayload(exchange.getProperty(ApplicationConstants.WF_GENERATE_PDF_URL, String.class));
			transaction.setTransactionId(transactionId);
			transaction.setEkycAccountRefId(accountId);
			transaction.setAccount(ekycAccount);
			
			dbProcessor.saveTransaction(transaction);

		} else if (exchange.getProperty(ApplicationConstants.API_STAGE, String.class)
				.equalsIgnoreCase(ApplicationConstants.RESPONSE_RECEIVED)) {
	
			String generatePdfResponse = exchange.getIn().getBody(String.class);

	
			transactionId=exchange.getProperty(ApplicationConstants.TRANSACTION_ID, String.class);

			
			SHEKYCTransDetails transaction =  dbProcessor.getTransactionById(transactionId);
			transaction.setApiStatus(RequestStatus.SUCCESS.toString());
			transaction.setResponsePayload(generatePdfResponse);
			transaction.setModifiedDate(formatter.parse(EKYCUtils.getDateForCommonRes()));
			transaction.setResponseCode(exchange.getIn().getHeader(Exchange.HTTP_RESPONSE_CODE, Integer.class));
			transaction.setAccount(ekycAccount);

			List<SHEKYCDocs> docList = extractPreSignedUrl(generatePdfResponse, exchange);
			docList.stream().forEach(doc -> doc.setTransaction(transaction));
			dbProcessor.saveRetrievedDocs(docList);
		}

	}

	private List<SHEKYCDocs> extractPreSignedUrl(String generatePdfResponse, Exchange exchange)
			throws EKYCCommonException {
		// TODO Auto-generated method stub

		ObjectMapper mapper = new ObjectMapper();
		JsonNode root;
		List<SHEKYCDocs> docs = new ArrayList<SHEKYCDocs>();
		String accountId = exchange.getProperty(ApplicationConstants.ACCOUNT_ID, String.class);
		String workflowExecutionId = exchange.getProperty(ApplicationConstants.WORKFLOWEXECUTION_ID, String.class);



		try {
			root = mapper.readTree(generatePdfResponse);
			String downloadPDFUrl = root.path("presignedUrl").asText();
			SHEKYCDocs doc = new SHEKYCDocs();
			doc.setIdType(ApplicationConstants.CATEGORY_TYPE_PDF);
			doc.setClassifier(ApplicationConstants.CATEGORY_TYPE_PDF);
			doc.setEndpoint(downloadPDFUrl);
			doc.setEkycAccountRefId(accountId);
			doc.setWorkflowExecutionId(workflowExecutionId);
			docs.add(doc);

		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			throw new EKYCCommonException(ErrorCode.INTERNAL_SERVER_ERROR,
					"Encountered Error while parsing generate pdf Response with error :" + e.getMessage());
		}

		return docs;
	}

}
