package com.starhub.ekyc.processor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.starhub.ekyc.entity.Account;
import com.starhub.ekyc.entity.WorkflowExecution;
import com.starhub.ekyc.entity.Workflowresponsedetails;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.model.response.WorkflowExecutionStatusResponse;
import com.starhub.ekyc.repository.AccountRepository;
import com.starhub.ekyc.repository.WorkflowExecutionrepo;
import com.starhub.ekyc.repository.Workflowresponsedetailsrepo;

@Component
public class WorkflowExecutiondbprocessor {

    @Autowired
    private WorkflowExecutionrepo workflowrepo;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private Workflowresponsedetailsrepo workflowresponsedetailsrepo;

    public WorkflowExecutionStatusResponse getdetails(Long accountId, String workflowid) throws EKYCCommonException {

        if (accountId == null) {
            throw new EKYCCommonException(ErrorCode.BAD_REQUEST, "AccountId is required");
        }
        if (workflowid == null || workflowid.isBlank()) {
            throw new EKYCCommonException(ErrorCode.BAD_REQUEST, "WorkflowExecutionId is required");
        }

        Account account = accountRepository.findByAccountId(accountId);
        if (account == null) {
            throw new EKYCCommonException(ErrorCode.PAGE_NOT_FOUND, "Account not found");
        }

        WorkflowExecution workflow = workflowrepo.findByWorkflowIdAndAccount(workflowid, account);
        if (workflow == null) {
            throw new EKYCCommonException(ErrorCode.PAGE_NOT_FOUND, "Workflow execution not found");
        }

        return new WorkflowExecutionStatusResponse(account, workflow);
    }

    public Workflowresponsedetails savedetails(Workflowresponsedetails workflowresponsedetails) {
        return workflowresponsedetailsrepo.save(workflowresponsedetails);
    }
}
