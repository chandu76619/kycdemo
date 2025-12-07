package com.starhub.ekyc.exception.processor;

import java.net.ConnectException;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.entity.SHEKYCTransDetails;
import com.starhub.ekyc.enums.RequestStatus;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.model.response.CommonResponse;
import com.starhub.ekyc.model.response.ErrorResponse;
import com.starhub.ekyc.processor.EKYCDBProcessor;

import org.apache.camel.Exchange;
import org.apache.camel.Message;
import org.apache.camel.Processor;

import org.apache.camel.http.base.HttpOperationFailedException;
import org.apache.camel.support.DefaultMessage;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class EKYCExceptionProcessor implements Processor {


	/**
	 * Method to handle exceptions and return Error response based on the type of status code.
	 * @param exchange object from the Route.
	 * @throws Exception
	 */
	
	@Autowired
	EKYCDBProcessor dbProcessor;

	@Override
	public void process(Exchange exchange)  {
		
		SHEKYCTransDetails transaction=new SHEKYCTransDetails();
		Gson gson=new Gson();
		
		try {
			HttpOperationFailedException httpException  = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, HttpOperationFailedException.class);
			HttpClientErrorException httpClientException  = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, HttpClientErrorException.class);
			ConnectException backendException = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, ConnectException.class);

			String transactionId=exchange.getProperty(ApplicationConstants.TRANSACTION_ID, String.class);
			
			 transaction=dbProcessor.getTransactionById(exchange.getProperty(ApplicationConstants.TRANSACTION_ID, String.class));
			transaction.setApiStatus(RequestStatus.FAILURE.toString());
			
			CommonResponse response = new CommonResponse();
			if(transactionId==null)
			 transactionId = getTransId(exchange.getIn().getHeaders());
			
			response.setTransactionId(transactionId);

			if(ObjectUtils.isNotEmpty(httpClientException)) {
				ObjectMapper objectMapper = new ObjectMapper();
				Object responseInfo = null;
				if(ObjectUtils.isNotEmpty(httpClientException.getResponseBodyAsString())) {
					responseInfo = objectMapper.readValue(httpClientException.getResponseBodyAsString(), Object.class);
					transaction.setRemarks(httpClientException.getMessage());
				    transaction.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());

				}else {
					String errorResponse = "{\"error\":\""+httpClientException.getStatusText()+"\",\"error_description\":\"Error from JUMIO\"}";
					responseInfo = objectMapper.readValue(errorResponse, Object.class);
					transaction.setRemarks(httpClientException.getStatusText());
					transaction.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
				}
				
				response.setResponseInfo(responseInfo);
				response.setStatus("Failure");
				response.setCode(String.valueOf("500"));
				response.setDesc(ApplicationConstants.ERR_RES_JUMIO);
				response.setTimestamp(getDateForCommonRes());

				Message msg = new DefaultMessage(exchange.getContext());
				msg.setHeader(Exchange.HTTP_RESPONSE_CODE, String.valueOf("500"));
				msg.setBody(response);
				exchange.setMessage(msg);

			}
			else if (httpException != null && findByCode(httpException.getStatusCode()).isPresent()) {
				
				response.setStatus("Failure");
				response.setCode(String.valueOf("500"));
				response.setTimestamp(getDateForCommonRes());
				String responseBody = httpException.getResponseBody();
				Object responseInfo = null;
				ObjectMapper objectMapper = new ObjectMapper();
				
				if(ObjectUtils.isNotEmpty(responseBody)) {
					responseInfo = objectMapper.readValue(responseBody, Object.class);	
					transaction.setRemarks(httpException.getMessage());
					transaction.setResponseCode(httpException.getStatusCode());

					
				}else {
					String errorResponse = "{\"error\":\""+httpException.getStatusText()+"\",\"error_description\":\"Error from JUMIO\"}";
					responseInfo = objectMapper.readValue(errorResponse, Object.class);
					transaction.setRemarks(httpException.getStatusText());
					transaction.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());

				}

				response.setResponseInfo(responseInfo);
				response.setDesc(ApplicationConstants.ERR_RES_JUMIO);
				response.setTimestamp(getDateForCommonRes());
				Message msg = new DefaultMessage(exchange.getContext());
				msg.setHeader(Exchange.HTTP_RESPONSE_CODE, String.valueOf("500"));
				msg.setBody(response);
				exchange.setMessage(msg);
			}
			else if (backendException != null) {
				ErrorCode err=null;
				if(backendException.getMessage()!=null && backendException.getMessage().contains("Internal Server Error")) {
					err = ErrorCode.valueOf(500);
				}if(backendException.getMessage()!=null && backendException.getMessage().contains("Not Implemented")) {
					err = ErrorCode.valueOf(501);
				}if(backendException.getMessage()!=null && backendException.getMessage().contains("Bad Gateway")) {
					err = ErrorCode.valueOf(502);
				}if(backendException.getMessage()!=null && backendException.getMessage().contains("Service Unavailable")) {
					err = ErrorCode.valueOf(503);
				}if(backendException.getMessage()!=null && backendException.getMessage().contains("Gateway Timeout")) {
					err = ErrorCode.valueOf(504);
				}else {
					err = ErrorCode.valueOf(500);

				}


				response.setTransactionId(transactionId);
				response.setStatus("Failure");
				response.setCode(String.valueOf(err.getCode()));
				response.setDesc(backendException.getMessage());
				response.setTimestamp(getDateForCommonRes());
				Object responseInfo = null;
				
				String errMsg=null;
				
				if(ObjectUtils.isNotEmpty(backendException.getMessage())){
					errMsg=backendException.getMessage();
				}else {
					errMsg="internal error";
				}
				
				ObjectMapper objectMapper = new ObjectMapper();
				String errorResponse = "{\"error\":\""+String.valueOf(err.getCode())+"\",\"error_description\":\""+errMsg+"\"}";
				transaction.setRemarks(errorResponse);
				transaction.setResponseCode(err.getCode());

				
				responseInfo = objectMapper.readValue(errorResponse, Object.class);
				response.setResponseInfo(responseInfo);
				
				Message msg = new DefaultMessage(exchange.getContext());
				msg.setHeader(Exchange.HTTP_RESPONSE_CODE, String.valueOf(err.getCode()));
				msg.setBody(response);
				exchange.setMessage(msg);

				//	setExceptionLogging
			}
			else {
				Exception exception = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);
				StackTraceElement[] stackTraceElements = exception.getStackTrace();
				StackTraceElement stackTraceElement = stackTraceElements[0];
				log.info("Internal Error : "+stackTraceElement);

				response.setStatus("Failure");
				response.setCode(String.valueOf("500"));
				response.setDesc(exception.getMessage());
				response.setTimestamp(getDateForCommonRes());
				Object responseInfo = null;
				transaction.setRemarks(exception.getMessage());
				transaction.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());

				
				ObjectMapper objectMapper = new ObjectMapper();
				String errorResponse = "{\"error\":\""+500+"\",\"error_description\":\"internal error\"}";
				responseInfo = objectMapper.readValue(errorResponse, Object.class);
				response.setResponseInfo(responseInfo);
				
				Message msg = new DefaultMessage(exchange.getContext());
				msg.setHeader(Exchange.HTTP_RESPONSE_CODE, String.valueOf("500"));
				msg.setBody(response);
				exchange.setMessage(msg);
			}
			
			transaction.setResponsePayload(gson.toJson(response));

		}
		catch(Exception e){
			log.info("in catch block exception is  :{}",e.getMessage());
			StackTraceElement[] stackTraceElements = e.getStackTrace();
			StackTraceElement stackTraceElement = stackTraceElements[0];
			log.info("Internal Error : "+stackTraceElement);

			CommonResponse response = new CommonResponse();
			String transactionId = getTransId(exchange.getIn().getHeaders());
			response.setTransactionId(transactionId);
			response.setStatus("Failure");
			response.setCode(String.valueOf("500"));
			response.setDesc(e.getMessage());
			response.setTimestamp(getDateForCommonRes());
			
			transaction.setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
			transaction.setRemarks(e.getMessage());
			
			Object responseInfo = null;
			ObjectMapper objectMapper = new ObjectMapper();
			String errorResponse = "{\"error\":\""+500+"\",\"error_description\":\"internal error\"}";
			try {
				responseInfo = objectMapper.readValue(errorResponse, Object.class);
			}
			 catch (Exception exception) {
				 log.info("Error : "+exception.getMessage());
			}
			
			response.setResponseInfo(responseInfo);
			transaction.setResponsePayload(gson.toJson(response));
			
			Message msg = new DefaultMessage(exchange.getContext());
			msg.setHeader(Exchange.HTTP_RESPONSE_CODE, String.valueOf("500"));
			msg.setBody(response);
			exchange.setMessage(msg);

		}
		finally {
			dbProcessor.saveTransaction(transaction);
		}
	}

	/**
	 * Method to find Error codes based on the status.
	 * @param exchange object from the Route.
	 */

	public static Optional<ErrorCode> findByCode(int code) {
		return Arrays.stream(ErrorCode.values()).filter(errorCode -> errorCode.getCode() == code).findFirst();
	}



	public void processEKYCOrderException(Exchange exchange) {

		String traceId = MDC.get(ApplicationConstants.CORRELATION_ID_LOG_VAR_NAME);
		EKYCCommonException exception = exchange.getProperty(Exchange.EXCEPTION_CAUGHT,
				EKYCCommonException.class);
		SHEKYCTransDetails transaction=new SHEKYCTransDetails();
		
	

		
		ErrorCode err = exception.getErrorCode();
		ErrorResponse errorResponse=new ErrorResponse();
		errorResponse.setErrorCode(String.valueOf(err.getCode()));
		
		if(err.getCode()==ErrorCode.BAD_REQUEST.getCode())
			errorResponse.setErrorMessage("Validation Failure");
		else
		{
			try {
				  transaction=dbProcessor.getTransactionById(exchange.getProperty(ApplicationConstants.TRANSACTION_ID, String.class));
				} catch (EKYCCommonException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			errorResponse.setErrorMessage("Internal Server Error");
			transaction.setResponseCode(err.getCode());
			transaction.setRemarks(exception.getMessage());
			
		}
		

		log.error(ApplicationConstants.EKYC_EXCEPTION_LOG + exception.getMessage());

		Gson jsondata = new Gson();
		CommonResponse response = new CommonResponse();

		
		
		
		String transactionId = getTransId(exchange.getIn().getHeaders());

		
		
		response.setTransactionId(transactionId);
		response.setStatus("Failure");
		response.setCode(String.valueOf(err.getCode()));
		response.setDesc(exception.getMessage());
		response.setTimestamp(getDateForCommonRes());
		response.setResponseInfo(errorResponse);
		
		
		if(err.getCode()!=ErrorCode.BAD_REQUEST.getCode()) {
		transaction.setResponsePayload(jsondata.toJson(response));
		dbProcessor.saveTransaction(transaction);;
		}
		
		//response.setCorrelationId(traceId);
		Message msg = new DefaultMessage(exchange.getContext());
		msg.setHeader(Exchange.HTTP_RESPONSE_CODE, String.valueOf(err.getCode()));
		msg.setBody(response);
		exchange.setMessage(msg);
	}

	public String getTransId(Map<String, Object>  request) {

		if (ObjectUtils.isNotEmpty(request.get("TransactionId"))) {
			return request.get("TransactionId").toString();
		} else {
			log.info("Transaction Id must be given");
		}

		Date date = new Date();
		SimpleDateFormat sdf = new SimpleDateFormat("ddMMyyyy");
		String transactionID = "API-REST-" + sdf.format(date) + "-" + UUID.randomUUID();

		log.info("Logic to generate TransID in Local: " + transactionID);

		return transactionID;

	}

	public static String getDateForCommonRes(){
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");

		String date = sdf.format(new Date());

		return date;
	}


}
