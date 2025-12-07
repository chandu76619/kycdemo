package com.starhub.ekyc.model.request;

import java.util.Map;

import lombok.Data;

@Data
public class Capabilities {
	
    private Map<String, Object> watchlistScreening;
    private DocumentVerification documentVerification;
    private EKYCCheck ekycCheck;
    private WorkFlowDecision workflowDecision;
    private Map<String, Object> ruleset;


}
