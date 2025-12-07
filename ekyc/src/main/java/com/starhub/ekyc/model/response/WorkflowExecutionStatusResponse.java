
package com.starhub.ekyc.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.starhub.ekyc.entity.WorkflowExecution;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkflowExecutionStatusResponse {

    @JsonProperty("account")
    private com.starhub.ekyc.entity.Account account;

    @JsonProperty("workflowExecution")
    private WorkflowExecution workflowExecution;

	

	public WorkflowExecution getWorkflowExecution() {
		return workflowExecution;
	}

	public void setWorkflowExecution(WorkflowExecution workflowExecution) {
		this.workflowExecution = workflowExecution;
	}

	
	
   
}
