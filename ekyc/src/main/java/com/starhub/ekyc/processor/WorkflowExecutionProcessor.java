package com.starhub.ekyc.processor;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.google.gson.Gson;
import com.starhub.ekyc.entity.Workflowresponsedetails;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.model.response.WorkflowExecutionStatusResponse;

import lombok.extern.slf4j.Slf4j;

@Component("workflowExecutionProcessor")
@Slf4j
public class WorkflowExecutionProcessor implements Processor {

    @Autowired
    private WorkflowExecutiondbprocessor workflowExecutiondbprocessor;

    private final SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private final Gson gson = new Gson();

    @Override
    public void process(Exchange exchange) throws Exception {

        String date = formatter.format(new Date());

        // Get headers or generate transactionId
        String transactionId = exchange.getIn().getHeader("transactionId", String.class);
        if (transactionId == null || transactionId.isBlank()) {
            transactionId = "WF-" + UUID.randomUUID();
            throw new EKYCCommonException(ErrorCode.INTERNAL_SERVER_ERROR, "transactionId is required");
        }

        // Get accountId as String and convert to Long
        String accountIdStr = exchange.getIn().getHeader("accountId", String.class);
        if (accountIdStr == null || accountIdStr.isBlank()) {
            throw new IllegalArgumentException("accountId is required");
        }
        Long accountId;
        try {
            accountId = Long.valueOf(accountIdStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("accountId must be a valid number", e);
        }

        String workflowExecutionId = exchange.getIn().getHeader("workflowExecutionId", String.class);
        if (workflowExecutionId == null || workflowExecutionId.isBlank()) {
            throw new IllegalArgumentException("workflowExecutionId is required");
        }

        log.info("Processing workflow execution | transactionId={} | accountId={} | workflowExecutionId={}",
                transactionId, accountId, workflowExecutionId);

        // DB Fetch
        WorkflowExecutionStatusResponse response =
                workflowExecutiondbprocessor.getdetails(accountId, workflowExecutionId); // Uses Long

        // Map response to JSON with UUIDs
        Map<String, Object> accountMap = new LinkedHashMap<>();
        accountMap.put("id", UUID.randomUUID().toString());  // UUID for account
        accountMap.put("href", response.getAccount().getHref());

        Map<String, Object> workflowMap = new LinkedHashMap<>();
        workflowMap.put("id", UUID.randomUUID().toString()); // UUID for workflow execution
        workflowMap.put("href", response.getWorkflowExecution().getHref());
        workflowMap.put("definitionKey", response.getWorkflowExecution().getDefinitionKey() != null
                ? response.getWorkflowExecution().getDefinitionKey() : "string");
        workflowMap.put("status", response.getWorkflowExecution().getStatus() != null
                ? response.getWorkflowExecution().getStatus() : "string");

        Map<String, Object> output = new LinkedHashMap<>();
        output.put("account", accountMap);
        output.put("workflowExecution", workflowMap);

        String jsonResponse = gson.toJson(output);

        // Store in DB entity
        Workflowresponsedetails details = new Workflowresponsedetails();
        details.setAccountid((String) accountMap.get("id"));
        details.setAccounthref((String) accountMap.get("href"));
        details.setWorkflowid((String) workflowMap.get("id"));
        details.setWorkflowhref((String) workflowMap.get("href"));
        details.setWorkflowstatus((String) workflowMap.get("status"));
        details.setResponseJson(jsonResponse);
        details.setCreatedAt(LocalDateTime.now());
        details.setUpdatedAt(LocalDateTime.now());

        workflowExecutiondbprocessor.savedetails(details);

        // Set Camel response
        exchange.getMessage().setHeader(Exchange.CONTENT_TYPE, MediaType.APPLICATION_JSON);
        exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, 200);
        exchange.getMessage().setHeader("transactionId", transactionId);
        exchange.getMessage().setBody(jsonResponse);

        log.info("Workflow execution processed successfully | transactionId={}", transactionId);
    }

}
