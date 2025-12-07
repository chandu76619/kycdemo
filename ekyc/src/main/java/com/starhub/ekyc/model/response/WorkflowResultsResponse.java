package com.starhub.ekyc.model.response;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowResultsResponse {
	
	private Workflow workflow;
    private WFResultAccount account;
    private String createdAt;
    private String startedAt;
    private String completedAt;
    private List<Credential> credentials;
    private Decision decision;
    private Capabilities capabilities;

}
