package com.starhub.ekyc.processor;

import java.text.SimpleDateFormat;
import java.util.concurrent.atomic.LongAccumulator;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import com.google.gson.Gson;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.model.request.Accountdto;
import com.starhub.ekyc.model.response.AccountResponse;
import com.starhub.ekyc.utils.EKYCUtils;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class AccountProceessor implements Processor{
	@Autowired
	Environment env;
	@Autowired
	private Accounddbprocessor accounddbprocessor;
	SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	Gson gson = new Gson();

	
	@Override
	public void process(Exchange exchange) throws Exception {
	    String date = EKYCUtils.getDateForCommonRes();
	    String transactionId = exchange.getIn().getHeader("transactionId", String.class);

	    if (transactionId == null || transactionId.isBlank()) {
	        log.error("TransactionId is missing in headers");
	        throw new EKYCCommonException(ErrorCode.BAD_REQUEST, "transactionId is mandatory");
	    }

	    String apiStage = exchange.getProperty(ApplicationConstants.API_STAGE, String.class);
	    String httpMethod = exchange.getIn().getHeader(Exchange.HTTP_METHOD, String.class);
 if (ApplicationConstants.REQUEST_INITIATED.equalsIgnoreCase(apiStage)) {
	    	if (ApplicationConstants.POST.equalsIgnoreCase(httpMethod)) {
	        Accountdto accountdto = exchange.getIn().getBody(Accountdto.class);
	        log.info("Request Body: {}", gson.toJson(accountdto));

	        if (accountdto.getAccountId() == null) {
	            throw new EKYCCommonException(ErrorCode.BAD_REQUEST, "accountId is mandatory");
	        }

	        log.info("Saving account with ID: {}", accountdto.getAccountId());

	        // Save to DB
	        AccountResponse response = accounddbprocessor.savedetails(accountdto);
	        Long accountId = accountdto.getAccountId();

            log.info("Fetching account details for ID: {}", accountId);

            
	        // Send Response
	        exchange.getMessage().setBody(response);
	        exchange.getMessage().setHeader(Exchange.CONTENT_TYPE, "application/json");
	        exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, 200);

	        log.info("Account saved successfully with DB id: {}", response.getId());
	    }
	    
	    else if(ApplicationConstants.GET.equalsIgnoreCase(httpMethod)) {
	    	Long accountId = exchange.getIn().getHeader("accountId",Long.class);
	    	if (accountId == null) {
                throw new EKYCCommonException(ErrorCode.BAD_REQUEST, "accountId is mandatory");
            }

            log.info("Fetching account for ID: {}", accountId);
            AccountResponse accountResponse = accounddbprocessor.findbyid(accountId);
            
            exchange.getMessage().setBody(accountResponse);
	        exchange.getMessage().setHeader(Exchange.CONTENT_TYPE, "application/json");
	        exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, 200);

	    }
	}

	}
}

