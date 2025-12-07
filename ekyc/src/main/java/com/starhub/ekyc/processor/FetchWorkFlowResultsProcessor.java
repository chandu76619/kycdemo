package com.starhub.ekyc.processor;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.google.gson.Gson;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.entity.SHEKYCDocs;
import com.starhub.ekyc.entity.SHEKYCTransDetails;
import com.starhub.ekyc.enums.RequestStatus;
import com.starhub.ekyc.enums.RequestType;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.model.request.WorkFlowResultsRequest;
import com.starhub.ekyc.utils.EKYCUtils;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class FetchWorkFlowResultsProcessor implements Processor {
	
	
	@Autowired
	EKYCDBProcessor dbProcessor;
	
	SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	
	@Override
	public void process(Exchange exchange) throws Exception {
		// TODO Auto-generated method stub
		
		Gson gson=new Gson();
		WorkFlowResultsRequest resultReq=exchange.getIn().getBody(WorkFlowResultsRequest.class);
		exchange.setProperty(ApplicationConstants.TRANSACTION_ID,exchange.getIn().getHeader("TransactionId", String.class));
		String accountId=exchange.getProperty(ApplicationConstants.ACCOUNT_ID, String.class);
		String workflowExecutionId=exchange.getProperty(ApplicationConstants.WORKFLOWEXECUTION_ID, String.class);
		List<SHEKYCDocs> doc =dbProcessor.getWorkflowDocs(accountId,workflowExecutionId);
		
		SHEKYCDocs documentReq=doc.stream().
		filter(document->document.getIdType().equalsIgnoreCase(resultReq.getCategory().getType())&&document.getClassifier().equalsIgnoreCase(resultReq.getCategory().getClassifier())).
		findFirst().
		orElseThrow(()->new EKYCCommonException(ErrorCode.INTERNAL_SERVER_ERROR,"No document href present with provided categoryType:"+resultReq.getCategory().getType()+" and classifier :"+resultReq.getCategory().getClassifier()));
		
		String docHref=documentReq.getEndpoint();
		exchange.setProperty(ApplicationConstants.DOCUMENT_ENDPOINT, docHref);
		
		exchange.setProperty(ApplicationConstants.WORKFLOWDOCUMENT_TRANSACTIONID, exchange.getIn().getHeader("TransactionId", String.class));
		
		SHEKYCTransDetails ekycTransaction = new SHEKYCTransDetails();
		ekycTransaction.setTransactionId(exchange.getIn().getHeader("TransactionId", String.class));
		exchange.setProperty(ApplicationConstants.TRANSACTION_ID ,exchange.getIn().getHeader("TransactionId", String.class));
		ekycTransaction.setApiType(RequestType.RETRIEVE_WORKFLOW_EXECUTION_RESULTS.toString());
		ekycTransaction.setSource(resultReq.getSource());
		ekycTransaction.setRequestPayload(gson.toJson(resultReq));
		ekycTransaction.setCreatedDate(formatter.parse(EKYCUtils.getDateForCommonRes()));
		ekycTransaction.setAccount(dbProcessor.getAccountbyEKYCAccountId(accountId));
		dbProcessor.saveTransaction(ekycTransaction);
		
		
	}

}
