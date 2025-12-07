package com.starhub.ekyc.model.request;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.starhub.ekyc.model.response.Credential;
import com.starhub.ekyc.model.response.Data;
import com.starhub.ekyc.model.response.Decision;
import com.starhub.ekyc.model.response.WFResultAccount;
import com.starhub.ekyc.model.response.Workflow;


@lombok.Data
@JsonInclude(value = Include.NON_EMPTY )
public class ClientCallbackRequest {
	
	 	private Workflow workflow;
	    private WFResultAccount account;
	    private String createdAt;
	    private String startedAt;
	    private String completedAt;
	    private List<Credential> credentials;
	    private Decision decision;
	    private Data data;
	    private Report report;
}
