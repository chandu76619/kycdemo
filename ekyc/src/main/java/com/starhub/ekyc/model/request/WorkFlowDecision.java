package com.starhub.ekyc.model.request;

import lombok.Data;

@Data
public class WorkFlowDecision {

	private String riskScoreRulesetId;
	private String decisionLabelRulesetId;
}
