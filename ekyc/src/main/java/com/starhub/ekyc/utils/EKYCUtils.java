package com.starhub.ekyc.utils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import org.apache.camel.Exchange;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.starhub.ekyc.config.ClientCredentialsConfig;
import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.model.request.Account;
import com.starhub.ekyc.model.request.CategoryParts;
import com.starhub.ekyc.model.request.ClientCallbackRequest;
import com.starhub.ekyc.model.request.ClientCredentials;
import com.starhub.ekyc.model.request.PartResponse;
import com.starhub.ekyc.model.request.Report;
import com.starhub.ekyc.model.response.CommonResponse;
import com.starhub.ekyc.model.response.Credential;
import com.starhub.ekyc.model.response.Part;
import com.starhub.ekyc.model.response.WorkflowResultsResponse;

@Component
public class EKYCUtils {

	
	@Autowired
	ClientCredentialsConfig clientConfig;
	
	@Autowired
	private Environment env;

	public static String getDateForCommonRes() {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		String date = sdf.format(new Date());

		return date;
	}

	public <T> void validateRequest(Exchange exchange, Class<T> requestClass) throws EKYCCommonException {

		T request = exchange.getIn().getBody(requestClass);

		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		Validator validator = factory.getValidator();
		Set<ConstraintViolation<T>> violations = validator.validate(request);

		if (!violations.isEmpty()) {
			StringBuilder builder = new StringBuilder();
			violations.forEach(violation -> builder.append("" + violation.getMessage()));
			throw new EKYCCommonException(com.starhub.ekyc.exception.ErrorCode.BAD_REQUEST, builder.toString());
	
			
		}
		
	}

	public void prepareClientPayload(Exchange exchange) {

		String clientDocuments = env.getProperty("JUMIO.RESULT.CATEGORIES")	;	
		String ocpBaseUrl = env.getProperty("OCP_BASE_URL");
		WorkflowResultsResponse executionResultsResponse = exchange.getIn().getBody(WorkflowResultsResponse.class);
		ClientCallbackRequest callback = new ClientCallbackRequest();

		callback.setWorkflow(executionResultsResponse.getWorkflow());
		callback.setAccount(executionResultsResponse.getAccount());
		callback.setCreatedAt(executionResultsResponse.getCreatedAt());
		callback.setStartedAt(executionResultsResponse.getStartedAt());
		callback.setCompletedAt(executionResultsResponse.getCompletedAt());
		callback.setDecision(executionResultsResponse.getDecision());

		if (executionResultsResponse.getCapabilities() != null
				&& !executionResultsResponse.getCapabilities().getExtraction().isEmpty()) {
			callback.setData(executionResultsResponse.getCapabilities().getExtraction().get(0).getData());
		}

		List<Credential> filteredCredentials = new ArrayList<>();

		if (executionResultsResponse.getCredentials() != null) {
			for (Credential credential : executionResultsResponse.getCredentials()) {

				// Match category with configured document types
				if (clientDocuments != null && clientDocuments.contains(credential.getCategory())) {

					List<Part> transformedParts = new ArrayList<>();

					if (credential.getParts() != null) {
						for (Part part : credential.getParts()) {
							Part p = new Part();
							p.setClassifier(part.getClassifier());

							if (part.getHref() != null && !part.getHref().isEmpty()) {
//								String newHref = part.getHref().replace(
//										"https://retrieval.apac-1.jumio.ai/api/v1/accounts",
//										serviceBaseUrl + "/ekyc/v1/jumio");
								String newHref =ocpBaseUrl + env.getProperty("VERSION")+"/"+
										executionResultsResponse.getAccount().getId()+"/credentials/"+
										executionResultsResponse.getWorkflow().getId()+"/parts/"+part.getClassifier();		
								p.setHref(newHref);

							}
							transformedParts.add(p);
						}
					}
					Credential filteredCredential = new Credential();
					filteredCredential.setId(credential.getId());
					filteredCredential.setCategory(credential.getCategory());
					filteredCredential.setLabel(credential.getLabel());
					filteredCredential.setParts(transformedParts);

					filteredCredentials.add(filteredCredential);
				}
			}
		}
		callback.setCredentials(filteredCredentials);
		
		if(!executionResultsResponse.getWorkflow().getStatus().equalsIgnoreCase(ApplicationConstants.WORKFLOWEXECUTION_STATUS_INITIATED)){			
			Report report=new Report();
			report.setWorkflowId(executionResultsResponse.getWorkflow().getId());
			String pdfHref=ocpBaseUrl + env.getProperty("VERSION")+"/"+
					executionResultsResponse.getAccount().getId()+"/credentials/"+
					executionResultsResponse.getWorkflow().getId()+"/"+ApplicationConstants.CATEGORY_TYPE_PDF;
			report.setHref(pdfHref);
			callback.setReport(report);
			}
		
		exchange.setProperty(ApplicationConstants.CLIENT_CALLBACK_REQUEST,callback);
		
		CommonResponse response = new CommonResponse();
		response.setStatus(ApplicationConstants.SUCCESSFUL);
		response.setCode(ApplicationConstants.SUCCESSFUL_CODE);
		response.setTimestamp(EKYCUtils.getDateForCommonRes());
		response.setTransactionId(
				String.valueOf(exchange.getProperty(ApplicationConstants.CAMEL_REST_HEADER_TRX_ID)));
		response.setResponseInfo(callback);
		
		exchange.getIn().setBody(response);
		

	}
	
	public void retrieveClientConfig(Exchange exchange) throws EKYCCommonException {
		
		String source=exchange.getIn().getHeader("source",String.class);
		
		ClientCredentials creds=clientConfig.getClientList().stream().filter(client->client.getClientId().equalsIgnoreCase(source)).findFirst()
		.orElseThrow(()-> new EKYCCommonException(ErrorCode.BAD_REQUEST,"Unknown source :"+source))	;	
		
			exchange.setProperty(ApplicationConstants.IS_CALLBACK_ENABLED,creds.getDoCallback()) ;
			exchange.setProperty(ApplicationConstants.CLIENT_ENDPOINT, creds.getEndpoint());				


		
	}

	
	
	public void manageMDCContext(String operation,Exchange exchange) {
		
		if(operation.equalsIgnoreCase(ApplicationConstants.MDC_SET)) {
			Map<String, String> mdcMap = MDC.getCopyOfContextMap();
	        exchange.setProperty("mdcMap", mdcMap);		
		}
		else if(operation.equalsIgnoreCase(ApplicationConstants.MDC_GET)) {
			  Map<String, String> mdcMap = exchange.getProperty("mdcMap",Map.class);
		        if (mdcMap != null) {
		            MDC.setContextMap(mdcMap); // Restore MDC in new thread
		        }
		}
		
		
		
	}
}
