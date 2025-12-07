package com.starhub.ekyc.processor;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.print.Doc;
import javax.transaction.Transactional;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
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
import com.starhub.ekyc.model.response.Credential;
import com.starhub.ekyc.model.response.Part;
import com.starhub.ekyc.model.response.WorkflowResultsResponse;
import com.starhub.ekyc.utils.EKYCUtils;

import io.jsonwebtoken.io.IOException;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class WorkflowExecutionResultsProcessor implements Processor {

	@Autowired
	EKYCDBProcessor dbProcessor;
	
	@Autowired
	Environment env;

	SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	Gson gson = new Gson();

	@Override
	@Transactional
	public void process(Exchange exchange) throws Exception {
		// TODO Auto-generated method stub

		String transactionId = null;
		Gson gson=new Gson();
		String accountId = exchange.getProperty(ApplicationConstants.ACCOUNT_ID, String.class);
		String workflowExecutionId=exchange.getProperty(ApplicationConstants.WORKFLOWEXECUTION_ID, String.class);
		SHEKYCAccount ekycAccount = dbProcessor.getAccountbyEKYCAccountId(accountId);
		

		/**Storing workflow result request in transactions db **/
		if (exchange.getProperty(ApplicationConstants.API_STAGE, String.class)
				.equalsIgnoreCase(ApplicationConstants.REQUEST_INITIATED)) {
			
			transactionId=ApplicationConstants.WF_API_NAME + UUID.randomUUID();
			exchange.setProperty(ApplicationConstants.TRANSACTION_ID,transactionId );
			SHEKYCTransDetails transaction = new SHEKYCTransDetails();
			transaction.setApiType(RequestType.RETRIEVE_WORKFLOW_RESULTS.toString());
			transaction.setSource(ApplicationConstants.SOURCE_OCP);
			transaction.setCreatedDate(formatter.parse(EKYCUtils.getDateForCommonRes()));
			transaction.setRequestPayload(exchange.getProperty(ApplicationConstants.WF_RESULTS_URL, String.class));
			transaction.setTransactionId(transactionId);
			transaction.setEkycAccountRefId(accountId);
			transaction.setAccount(ekycAccount);

			log.info("Transaction entity befire request saving :"+transaction);
			dbProcessor.saveTransaction(transaction);

			
		} else if (exchange.getProperty(ApplicationConstants.API_STAGE, String.class)
				.equalsIgnoreCase(ApplicationConstants.RESPONSE_RECEIVED)) {
			WorkflowResultsResponse workflowResults = exchange.getIn().getBody(WorkflowResultsResponse.class);

			transactionId=exchange.getProperty(ApplicationConstants.TRANSACTION_ID, String.class);
			SHEKYCTransDetails transaction = dbProcessor.getTransactionById(transactionId);
			ekycAccount=transaction.getAccount();
			List<SHEKYCDocs> docList = extractDocsFromWorkflowResponse(workflowResults, exchange);

			ekycAccount.setStatus(AccountStatus.RESULT_RECIEVED.toString());
			ekycAccount.setModifiedDate(formatter.parse(EKYCUtils.getDateForCommonRes()));
			

			transaction.setApiStatus(RequestStatus.SUCCESS.toString());
			transaction.setResponseStatus(exchange.getProperty(ApplicationConstants.WF_RESULT_STATUS, String.class));
			transaction.setResponsePayload(gson.toJson(workflowResults));
			transaction.setModifiedDate(formatter.parse(EKYCUtils.getDateForCommonRes()));
			transaction.setResponseCode(exchange.getIn().getHeader(Exchange.HTTP_RESPONSE_CODE, Integer.class));
			transaction.setAccount(ekycAccount);


			if(docList!=null & docList.size()>0) {
			docList.stream().forEach(doc ->{ doc.setTransaction(transaction);
											 doc.setWorkflowExecutionId(workflowExecutionId);
											 });
			log.info("docs list before saving  :"+docList);

			List<SHEKYCDocs> savedDoc	=	dbProcessor.saveRetrievedDocs(docList);
			}
			else
				dbProcessor.saveTransaction(transaction);
			}

	}

	public List<SHEKYCDocs> extractDocsFromWorkflowResponse(WorkflowResultsResponse workflowResultsResponse, Exchange exchange)
			throws IOException, EKYCCommonException {
	
		List<SHEKYCDocs> docs = new ArrayList<>();
		//String categories = exchange.getProperty(ApplicationConstants.CLIENT_DOCUMENTS,String.class);

		try {
			String clientCategories = env.getProperty("JUMIO.RESULT.CATEGORIES");
	        String accountId = workflowResultsResponse.getAccount().getId();
	        String workflowResultStatus = workflowResultsResponse.getDecision() != null
	                ? workflowResultsResponse.getDecision().getType()
	                : workflowResultsResponse.getWorkflow().getStatus();

	        
	        exchange.setProperty(ApplicationConstants.WF_RESULT_STATUS, workflowResultStatus);

	        List<Credential> credentials = workflowResultsResponse.getCredentials();
	        if (credentials != null && !credentials.isEmpty()) {

	            for (Credential credential : credentials) {
	                String category = credential.getCategory();

	                // Check if this category is one we need to capture
	                if (category != null && clientCategories.contains(category)) {
	                    List<Part> parts = credential.getParts();

	                    if (parts != null && !parts.isEmpty()) {
	                        for (Part part : parts) {
	                            String classifier = part.getClassifier();
	                            String href = part.getHref();

	                            if (href != null && !href.isEmpty()) {
	                                SHEKYCDocs doc = new SHEKYCDocs();
	                                doc.setIdType(category);
	                                doc.setClassifier(classifier);
	                                doc.setEndpoint(href);
	                                doc.setEkycAccountRefId(accountId);
	                                docs.add(doc);
	                            }
	                        }
	                    }
	                }
	            }
	        }
		}
	        catch (Exception e) {
				// TODO Auto-generated catch block
				throw new EKYCCommonException(ErrorCode.INTERNAL_SERVER_ERROR,
						"Encountered Error while parsing workflow results Response with error :" + e.getMessage());
			}

		return docs;
		
	}
}
