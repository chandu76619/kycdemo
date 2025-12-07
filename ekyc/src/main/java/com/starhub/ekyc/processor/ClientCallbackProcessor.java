package com.starhub.ekyc.processor;

import java.text.SimpleDateFormat;
import java.util.UUID;

import javax.transaction.Transactional;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.google.gson.Gson;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.entity.SHEKYCAccount;
import com.starhub.ekyc.entity.SHEKYCTransDetails;
import com.starhub.ekyc.enums.AccountStatus;
import com.starhub.ekyc.enums.RequestStatus;
import com.starhub.ekyc.enums.RequestType;
import com.starhub.ekyc.model.request.ClientCallbackRequest;
import com.starhub.ekyc.model.response.JumioWorkflowStatusResponse;
import com.starhub.ekyc.utils.EKYCUtils;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class ClientCallbackProcessor implements Processor {
	@Autowired
	EKYCDBProcessor dbProcessor;

	
	SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	Gson gson = new Gson();
	
	@Override
	@Transactional
	public void process(Exchange exchange) throws Exception {
		// TODO Auto-generated method stub
	
		String date = EKYCUtils.getDateForCommonRes();
		String transactionId=null;

		
		
		if (exchange.getProperty(ApplicationConstants.API_STAGE, String.class)
				.equalsIgnoreCase(ApplicationConstants.REQUEST_INITIATED)) {
			
			transactionId=ApplicationConstants.WF_API_NAME + UUID.randomUUID();
			exchange.setProperty(ApplicationConstants.TRANSACTION_ID,transactionId );
			

			ClientCallbackRequest callbackReq=exchange.getProperty(ApplicationConstants.CLIENT_CALLBACK_REQUEST,ClientCallbackRequest.class);
			
			String accountId=callbackReq.getAccount().getId();
			
			SHEKYCAccount account =dbProcessor.getAccountbyEKYCAccountId(accountId);
			//account.setCallbackExpiryTime(null);
			
			SHEKYCTransDetails ekycTransaction = new SHEKYCTransDetails();
			ekycTransaction.setTransactionId(transactionId);
			exchange.setProperty(ApplicationConstants.TRANSACTION_ID ,exchange.getIn().getHeader("TransactionId", String.class));
			ekycTransaction.setApiType(RequestType.OCP_CALLBACK.toString());
			ekycTransaction.setSource(account.getSource());
			ekycTransaction.setRequestPayload(gson.toJson(exchange.getIn().getBody()));
			ekycTransaction.setCreatedDate(formatter.parse(date));
			ekycTransaction.setEkycAccountRefId(accountId);		
			ekycTransaction.setAccount(account);


			dbProcessor.saveTransaction(ekycTransaction);


		} else if (exchange.getProperty(ApplicationConstants.API_STAGE, String.class)
				.equalsIgnoreCase(ApplicationConstants.RESPONSE_RECEIVED)) {

			String clientResponse = exchange.getIn().getBody(String.class);
			transactionId=exchange.getProperty(ApplicationConstants.TRANSACTION_ID, String.class);

					
			SHEKYCTransDetails transDetails = dbProcessor.getTransactionById(transactionId);

			
			transDetails.setResponseCode(exchange.getIn().getHeader(Exchange.HTTP_RESPONSE_CODE, Integer.class));
			transDetails.setApiStatus(RequestStatus.SUCCESS.toString());
			transDetails.setResponsePayload(clientResponse);
			transDetails.setModifiedDate(formatter.parse(date));
			transDetails.setAccount(transDetails.getAccount());
			
			dbProcessor.saveTransaction(transDetails);

		}
		
	}
	

}
