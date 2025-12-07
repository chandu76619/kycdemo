package com.starhub.ekyc.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.starhub.ekyc.entity.Account;
import com.starhub.ekyc.entity.WorkflowExecution;
@Repository
public interface WorkflowExecutionrepo extends JpaRepository<WorkflowExecution, Integer> {

	
	public WorkflowExecution findByWorkflowIdAndAccount(String workflowId, Account account); 
}
