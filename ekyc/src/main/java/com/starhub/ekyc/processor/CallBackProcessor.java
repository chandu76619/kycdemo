package com.starhub.ekyc.processor;

import java.text.SimpleDateFormat;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.google.gson.Gson;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.entity.SHEKYCAccount;
import com.starhub.ekyc.entity.SHEKYCTransDetails;
import com.starhub.ekyc.enums.AccountStatus;
import com.starhub.ekyc.enums.RequestStatus;
import com.starhub.ekyc.enums.RequestType;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.model.request.JumioCallBackRequest;
import com.starhub.ekyc.model.response.CommonResponse;
import com.starhub.ekyc.utils.EKYCUtils;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CallBackProcessor implements Processor {

	@Autowired
	EKYCDBProcessor dbProcessor;

	SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	Gson gson = new Gson();

	@Override
	public void process(Exchange exchange) throws Exception {

		String date = EKYCUtils.getDateForCommonRes();

		JumioCallBackRequest callbackReq = exchange.getProperty(ApplicationConstants.CALLBACK_REQUEST,
				JumioCallBackRequest.class);
		String accountId = callbackReq.getAccount().getId();
		
		SHEKYCAccount ekycAccount = dbProcessor.getAccountbyEKYCAccountId(accountId);
		exchange.getIn().setHeader("source", ekycAccount.getSource());

		
		ekycAccount.setStatus(AccountStatus.CALLBACK_RECIEVED.toString());
		ekycAccount.setModifiedDate(formatter.parse(date));
		ekycAccount.setCallbackExpiryTime(null);
		
		SHEKYCTransDetails ekycTransaction = new SHEKYCTransDetails();
		ekycTransaction.setTransactionId(exchange.getIn().getHeader(ApplicationConstants.TRANSACTION_ID, String.class));
		exchange.setProperty(ApplicationConstants.TRANSACTION_ID,
				exchange.getIn().getHeader(ApplicationConstants.TRANSACTION_ID, String.class));
		ekycTransaction.setApiType(RequestType.JUMIO_CALLBACK.toString());
		ekycTransaction.setRequestPayload(gson.toJson(callbackReq));
		ekycTransaction.setSource(ApplicationConstants.SOURCE_JUMIO);
		ekycTransaction.setApiStatus(RequestStatus.SUCCESS.toString());
		ekycTransaction.setResponseStatus(callbackReq.getWorkflowExecution().getStatus());		
		ekycTransaction.setResponseCode(HttpStatus.OK.value());
		ekycTransaction.setCreatedDate(formatter.parse(date));
		ekycTransaction.setEkycAccountRefId(accountId);		
		ekycTransaction.setAccount(ekycAccount);

		dbProcessor.saveTransaction(ekycTransaction);

	}

}
