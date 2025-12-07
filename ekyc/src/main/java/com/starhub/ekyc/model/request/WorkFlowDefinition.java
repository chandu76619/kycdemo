package com.starhub.ekyc.model.request;

import java.util.List;

import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class WorkFlowDefinition {
	
	@NotNull(message = "key attribute in WorkFlowDefinition object should not be null")
	private String key;
//	private List<Credentials> credentials;
//	private Capabilities capabilities;
	
	

}
