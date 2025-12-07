package com.starhub.ekyc.processor;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.transaction.TransactionScoped;
import javax.transaction.Transactional;

import org.apache.camel.Exchange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.google.gson.Gson;
import com.starhub.ekyc.entity.SHEKYCAccount;
import com.starhub.ekyc.entity.SHEKYCDocs;
import com.starhub.ekyc.entity.SHEKYCTransDetails;
import com.starhub.ekyc.enums.RequestStatus;
import com.starhub.ekyc.enums.RequestType;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.model.request.Account;
import com.starhub.ekyc.repository.SHEKYCAccountRepo;
import com.starhub.ekyc.repository.SHEKYCDocsRepo;
import com.starhub.ekyc.repository.SHEKYCTransDetailsRepo;
import com.starhub.ekyc.utils.EKYCUtils;


@Component
public class EKYCDBProcessor {
	
	
	@Autowired
	SHEKYCAccountRepo accountRepo;
	
	@Autowired
	SHEKYCTransDetailsRepo transactionRepo;
	
	@Autowired
	SHEKYCDocsRepo docsRepo;
	
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");




    @Transactional
	public SHEKYCAccount saveCreateAccountRequest(SHEKYCAccount ekycAccount, SHEKYCTransDetails ekycTransaction) throws EKYCCommonException {
		// TODO Auto-generated method stub
		
    	if(ekycAccount!=null&&ekycTransaction!=null) {
			SHEKYCAccount account= accountRepo.save(ekycAccount);
			ekycTransaction.setAccount(account);
			transactionRepo.save(ekycTransaction);
			return account;
		}
		else {
			throw new EKYCCommonException(ErrorCode.INTERNAL_SERVER_ERROR,"EKYCAccount or Transaction details object cannot be saved as one of them is null");
		}
		
		
	}




	public SHEKYCAccount getAccountbyId(Long recordId) throws EKYCCommonException {
		// TODO Auto-generated method stub
		
		return accountRepo.findById(recordId).
				orElseThrow(()-> new EKYCCommonException(ErrorCode.INTERNAL_SERVER_ERROR, "No account found for given id: "+recordId))
				;
		
	}




	public SHEKYCTransDetails getTransactionById(String transactionId) throws EKYCCommonException {
		// TODO Auto-generated method stub
		
	return 	transactionRepo.findById(transactionId)
		.orElseThrow(()-> new EKYCCommonException(ErrorCode.INTERNAL_SERVER_ERROR, "No transaction found for given id: "+transactionId) );
		
		
	}

	
	public List<SHEKYCDocs> saveRetrievedDocs(List<SHEKYCDocs> docList){
		return docsRepo.saveAll(docList);
	}
	



	public SHEKYCAccount getAccountbyEKYCAccountId(String accountId) throws EKYCCommonException {
		// TODO Auto-generated method stub
		
		SHEKYCAccount account=accountRepo.getAccountbyEKYCAccountId(accountId);
		
		if(account!=null)
			return account;
		else
			throw new EKYCCommonException(ErrorCode.INTERNAL_SERVER_ERROR, "No Account found for given accountId:"+accountId);
					
		
		
	}



	@Transactional
	public SHEKYCTransDetails saveTransaction(SHEKYCTransDetails transaction) {
		// TODO Auto-generated method stub
		return transactionRepo.save(transaction);
	}




	public List<SHEKYCDocs> getWorkflowDocs(String accountId, String workflowExecutionId) throws EKYCCommonException {
		// TODO Auto-generated method stub

		List<SHEKYCDocs> doc = docsRepo.getByAccountAndWorkFlowId(accountId, workflowExecutionId);

		if (doc == null)
			throw new EKYCCommonException(ErrorCode.INTERNAL_SERVER_ERROR,
					"No document endpoints present with accountId: " + accountId + " and workflowExecutionId:"
							+ workflowExecutionId);
		else
			return doc;
	}




	
	@Transactional
	public void saveDocContent(Long docId, String base64Content) {
		// TODO Auto-generated method stub
	
		docsRepo.saveDocContent(docId,base64Content);
		
	}




	public List<SHEKYCAccount> getPendingCallBackAccounts() {
		// TODO Auto-generated method stub
		return accountRepo.getPendingAccounts();
	}




	public List<SHEKYCTransDetails> fetchTransactionsByAccountId(String accountId) throws EKYCCommonException {
		// TODO Auto-generated method stub
		
	 List<SHEKYCTransDetails> transactionList=transactionRepo.findTransactionsbyAccountId(accountId);
		
		if(transactionList!=null &&transactionList.size()>0)
		return transactionList;
		else
			throw new EKYCCommonException(ErrorCode.INTERNAL_SERVER_ERROR, "Transaction records not available for given accountId:"+accountId);
	}



}
