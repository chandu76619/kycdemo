package com.starhub.ekyc.model.request;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

@Data
@JsonInclude(value = Include.NON_NULL)
@JsonIgnoreProperties
public class Account {
	
	
	private String userReference;
	@NotNull(message = "customerInternalReference should not be null")
	@Pattern(regexp = "^[a-zA-Z0-9_-]{1,100}$", message = "Invalid customer reference format")
	private String customerInternalReference;
	@NotNull(message = "source should not be null")
	private String source;
//	private String reportingCriteria;
	private String callbackUrl;
//	private String tokenLifetime;
//	private Web web;
	private @Valid WorkFlowDefinition workflowDefinition;
//	private UserConsent userConsent;
//	private OverrideSettings overrideSettings;
	
	

}
