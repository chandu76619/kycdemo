package com.starhub.ekyc.processor;

import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.entity.SHEKYCAccount;
import com.starhub.ekyc.entity.SHEKYCTransDetails;
import com.starhub.ekyc.enums.AccountStatus;
import com.starhub.ekyc.enums.RequestStatus;
import com.starhub.ekyc.enums.RequestType;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.model.request.Account;
import com.starhub.ekyc.model.response.AccountCreationResponse;
import com.starhub.ekyc.utils.EKYCUtils;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CreateAccountProcessor implements Processor {

	@Autowired
	EKYCDBProcessor dbProcessor;

	@Autowired
	Environment env;
	
	SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	Gson gson = new Gson();

	
	
	@Override
	public void process(Exchange exchange) throws Exception {
		String date = EKYCUtils.getDateForCommonRes();

		/** initial condition for inserting create account request into db **/
		if (exchange.getProperty(ApplicationConstants.API_STAGE, String.class)
				.equalsIgnoreCase(ApplicationConstants.REQUEST_INITIATED)) {
			Account account = exchange.getIn().getBody(Account.class);
			String source = account.getSource();
			account.setSource(null);

			String custInternalRefId=account.getCustomerInternalReference().concat(getDateForCustomerReference());
			account.setCustomerInternalReference(custInternalRefId);
			exchange.getIn().setBody(account);
			
			/** Inserting customer account request into account table **/
			SHEKYCAccount ekycAccount = new SHEKYCAccount();
			ekycAccount.setCustInternalRefId(custInternalRefId);
			ekycAccount.setUserReference(account.getUserReference());
			ekycAccount.setSource(source);
			ekycAccount.setStatus(AccountStatus.ACC_CREATION_INITIATED.toString());
			ekycAccount.setWorkflowKey(Integer.parseInt(account.getWorkflowDefinition().getKey()));
			ekycAccount.setCreatedDate(formatter.parse(date));

			/** Inserting customer account request into transactions table **/
			SHEKYCTransDetails ekycTransaction = new SHEKYCTransDetails();
			ekycTransaction.setTransactionId(exchange.getIn().getHeader("TransactionId", String.class));
			exchange.setProperty(ApplicationConstants.TRANSACTION_ID,
					exchange.getIn().getHeader("TransactionId", String.class));
			ekycTransaction.setApiType(RequestType.ACCOUNT_CREATION.toString());
			ekycTransaction.setSource(source);
			ekycTransaction.setRequestPayload(gson.toJson(account));
			ekycTransaction.setCreatedDate(formatter.parse(date));
			ekycTransaction.setAccount(ekycAccount);
			dbProcessor.saveTransaction(ekycTransaction);
		}
		/**
		 * condition for updating create account response after successful response from
		 * jumio
		 **/
		else if (exchange.getProperty(ApplicationConstants.API_STAGE, String.class)
				.equalsIgnoreCase(ApplicationConstants.RESPONSE_RECEIVED)) {

			String response = exchange.getIn().getBody(String.class);
			
			AccountCreationResponse accountResponse =gson.fromJson(response, AccountCreationResponse.class);
			
			//String accountId = extractAccountId(accountResponse);
			
			SHEKYCTransDetails transDetails = dbProcessor
					.getTransactionById(exchange.getProperty(ApplicationConstants.TRANSACTION_ID, String.class));

			SHEKYCAccount kycAccount=transDetails.getAccount();

			kycAccount.setEkycAccountId(accountResponse.getAccount().getId());
			kycAccount.setStatus(AccountStatus.ACC_CREATED.toString());
			kycAccount.setModifiedDate(formatter.parse(date));
			kycAccount.setCallbackExpiryTime(getExpiryTime(formatter.parse(date),Long.parseLong(env.getProperty(ApplicationConstants.CALLBACK_EXPIRY_MINS))));
			kycAccount.setEkycWorkflowId(accountResponse.getWorkflowExecution().getId());

			
			transDetails.setResponseCode(exchange.getIn().getHeader(Exchange.HTTP_RESPONSE_CODE, Integer.class));
			transDetails.setApiStatus(RequestStatus.SUCCESS.toString());
			transDetails.setEkycAccountRefId(accountResponse.getAccount().getId());
			transDetails.setResponsePayload(exchange.getIn().getBody(String.class));
			transDetails.setModifiedDate(formatter.parse(date));
			transDetails.setAccount(kycAccount);

			dbProcessor.saveTransaction(transDetails);

		}

	}

	public  String getDateForCustomerReference() {
		SimpleDateFormat sdf = new SimpleDateFormat("ddMMyyHHmmssSSS");

		String date = sdf.format(new Date());

		return date;
	}

	

	
	public  Date getExpiryTime(Date date, long minutesToAdd) {
        Instant instant = date.toInstant();
        Instant newInstant = instant.plus(Duration.ofMinutes(minutesToAdd));
        return Date.from(newInstant);
    }	
	
	

}
