package com.starhub.ekyc.processor;

import java.text.SimpleDateFormat;
import java.util.UUID;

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
import com.starhub.ekyc.model.request.Account;
import com.starhub.ekyc.model.response.JumioWorkflowStatusResponse;
import com.starhub.ekyc.utils.EKYCUtils;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class WorkflowStatusProcessor implements Processor {

	@Autowired
	EKYCDBProcessor dbProcessor;

	SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	Gson gson = new Gson();

	@Override
	public void process(Exchange exchange) throws Exception {
		// TODO Auto-generated method stub

		String date = EKYCUtils.getDateForCommonRes();
		String transactionId=null;

		if (exchange.getProperty(ApplicationConstants.API_STAGE, String.class)
				.equalsIgnoreCase(ApplicationConstants.REQUEST_INITIATED)) {
			transactionId=ApplicationConstants.WF_API_NAME+UUID.randomUUID();

			exchange.setProperty(ApplicationConstants.TRANSACTION_ID,
					transactionId);
			
			String workflowStatusUrl = exchange.getProperty(ApplicationConstants.WF_STATUS_URL, String.class);

			String source = exchange.getIn().getHeader("source", String.class);
			String accountId = exchange.getIn().getHeader("accountId", String.class);

			SHEKYCAccount account = dbProcessor.getAccountbyEKYCAccountId(accountId);

			SHEKYCTransDetails ekycTransaction = new SHEKYCTransDetails();
			ekycTransaction.setTransactionId(transactionId);
			ekycTransaction.setApiType(RequestType.RETRIEVE_WORKFLOW_EXECUTION_STATUS.toString());
			ekycTransaction.setSource(source);
			ekycTransaction.setRequestPayload(workflowStatusUrl);
			ekycTransaction.setCreatedDate(formatter.parse(date));
			ekycTransaction.setEkycAccountRefId(accountId);
			ekycTransaction.setAccount(account);

			dbProcessor.saveTransaction(ekycTransaction);

		} else if (exchange.getProperty(ApplicationConstants.API_STAGE, String.class)
				.equalsIgnoreCase(ApplicationConstants.RESPONSE_RECEIVED)) {

			JumioWorkflowStatusResponse statusResponse = exchange.getIn().getBody(JumioWorkflowStatusResponse.class);

			exchange.setProperty(ApplicationConstants.WF_STATUS, statusResponse.getWorkflowExecution().getStatus());

			SHEKYCTransDetails transDetails = dbProcessor
					.getTransactionById(exchange.getProperty(ApplicationConstants.TRANSACTION_ID, String.class));
			SHEKYCAccount ekycAccount = transDetails.getAccount();

			ekycAccount.setStatus(
					AccountStatus.STATUS_VERIFIED.toString() );
			ekycAccount.setCallbackExpiryTime(null);
			ekycAccount.setModifiedDate(formatter.parse(date));

			transDetails.setResponseCode(exchange.getIn().getHeader(Exchange.HTTP_RESPONSE_CODE, Integer.class));
			transDetails.setApiStatus(RequestStatus.SUCCESS.toString());
			transDetails.setResponseStatus(statusResponse.getWorkflowExecution().getStatus());
			transDetails.setResponsePayload(gson.toJson(statusResponse));
			transDetails.setModifiedDate(formatter.parse(date));
			transDetails.setAccount(ekycAccount);

			dbProcessor.saveTransaction(transDetails);

		}

	}

}
