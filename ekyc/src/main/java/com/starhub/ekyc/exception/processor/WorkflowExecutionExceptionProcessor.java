package com.starhub.ekyc.exception.processor;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.google.gson.Gson;
import com.starhub.ekyc.entity.Workflowresponsedetails;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.processor.WorkflowExecutiondbprocessor;

import lombok.extern.slf4j.Slf4j;

@Component("workflowExecutionExceptionProcessor")
@Slf4j
public class WorkflowExecutionExceptionProcessor implements Processor {

    private final SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private final Gson gson = new Gson();

    @Override
    public void process(Exchange exchange) throws Exception {
        String date = formatter.format(new Date());
        String transactionId = exchange.getIn().getHeader("transactionId", String.class);
        if (transactionId == null || transactionId.isBlank()) {
            transactionId = "WF-" + UUID.randomUUID();
        }

        Exception exception = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Exception.class);

        int statusCode;
        String errorCode;
        String message;

        if (exception instanceof EKYCCommonException ex) {
            ErrorCode code = ex.getErrorCode();
            switch (code) {
                case BAD_REQUEST -> statusCode = 400;
                case UNAUTHORIZED -> statusCode = 401;
                case FORBIDDEN -> statusCode = 403;
                case PAGE_NOT_FOUND -> statusCode = 404;
                default -> statusCode = 500;
            }
            errorCode = code.name();
            message = ex.getMessage();
        } else {
            statusCode = 500;
            errorCode = ErrorCode.INTERNAL_SERVER_ERROR.name();
            message = "Unexpected error occurred";
        }

        log.error("Workflow execution error | transactionId={} | status={} | code={} | message={}",
                transactionId, statusCode, errorCode, message, exception);

        Map<String, Object> errorBody = new LinkedHashMap<>();
        errorBody.put("transactionId", transactionId);
        errorBody.put("errorCode", errorCode);
        errorBody.put("message", message);
        errorBody.put("timestamp", date);

        String errorJson = gson.toJson(errorBody);

        exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, statusCode);
        exchange.getMessage().setHeader(Exchange.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        exchange.getMessage().setHeader("transactionId", transactionId);
        exchange.getMessage().setBody(errorJson);

        exchange.setProperty(Exchange.ROUTE_STOP, true);
    }
}
