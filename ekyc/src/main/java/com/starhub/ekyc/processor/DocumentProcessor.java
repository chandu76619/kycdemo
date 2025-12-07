package com.starhub.ekyc.processor;

import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.UUID;

import javax.transaction.Transactional;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.google.gson.Gson;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.entity.SHEKYCAccount;
import com.starhub.ekyc.entity.SHEKYCTransDetails;
import com.starhub.ekyc.enums.RequestStatus;
import com.starhub.ekyc.enums.RequestType;
import com.starhub.ekyc.utils.EKYCUtils;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class DocumentProcessor implements Processor {

	@Autowired
	EKYCDBProcessor dbProcessor;

	SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	Gson gson = new Gson();

	@Override
	@Transactional
	public void process(Exchange exchange) throws Exception {
		// TODO Auto-generated method stub
		String transactionId = null;
		String accountId = exchange.getIn().getHeader(ApplicationConstants.ACCOUNT_ID, String.class);
		String documentEndpoint = exchange.getProperty(ApplicationConstants.DOCUMENT_ENDPOINT, String.class);

		if (exchange.getProperty(ApplicationConstants.API_STAGE, String.class)
				.equalsIgnoreCase(ApplicationConstants.REQUEST_INITIATED)) {

			transactionId = ApplicationConstants.WF_API_NAME + UUID.randomUUID();
			exchange.setProperty(ApplicationConstants.TRANSACTION_ID, transactionId);
			SHEKYCAccount account = dbProcessor.getAccountbyEKYCAccountId(accountId);

			SHEKYCTransDetails ekycTransaction = new SHEKYCTransDetails();
			ekycTransaction.setTransactionId(transactionId);
			ekycTransaction.setApiType(RequestType.RETRIEVE_.toString()
					+ exchange.getProperty(ApplicationConstants.CATEGORY_TYPE, String.class));
			ekycTransaction.setSource(account.getSource());
			ekycTransaction.setRequestPayload(documentEndpoint);
			ekycTransaction.setCreatedDate(formatter.parse(EKYCUtils.getDateForCommonRes()));
			ekycTransaction.setAccount(account);
			ekycTransaction.setEkycAccountRefId(accountId);

			dbProcessor.saveTransaction(ekycTransaction);

		} else if (exchange.getProperty(ApplicationConstants.API_STAGE, String.class)
				.equalsIgnoreCase(ApplicationConstants.RESPONSE_RECEIVED)) {

			transactionId = exchange.getProperty(ApplicationConstants.TRANSACTION_ID, String.class);

			SHEKYCTransDetails documentTransaction = dbProcessor.getTransactionById(transactionId);

			if (exchange.getProperty(ApplicationConstants.CATEGORY_TYPE, String.class)
					.equalsIgnoreCase(ApplicationConstants.CATEGORY_TYPE_PDF))
				documentTransaction.setResponseCode(HttpStatus.SC_MOVED_TEMPORARILY);
			else
				exchange.getIn().getHeader(Exchange.HTTP_RESPONSE_CODE, Integer.class);

			documentTransaction.setResponsePayload(MessageFormat.format(ApplicationConstants.DOCUMENT_RESPONSE_MESSAGE,
					exchange.getProperty(ApplicationConstants.CATEGORY_TYPE, String.class)));
			documentTransaction.setApiStatus(RequestStatus.SUCCESS.toString());
			documentTransaction.setModifiedDate(formatter.parse(EKYCUtils.getDateForCommonRes()));

			dbProcessor.saveTransaction(documentTransaction);

		}

	}

}
