package com.starhub.ekyc.processor;

import java.text.SimpleDateFormat;
import java.util.Date;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.starhub.ekyc.constants.ApplicationConstants;
import com.starhub.ekyc.entity.Account;
import com.starhub.ekyc.exception.EKYCCommonException;
import com.starhub.ekyc.exception.ErrorCode;
import com.starhub.ekyc.model.request.Accountdto;
import com.starhub.ekyc.model.response.AccountResponse;
import com.starhub.ekyc.repository.AccountRepository;
@Component
public class Accounddbprocessor {
@Autowired
	private AccountRepository accountRepository;
@Transactional
public AccountResponse savedetails(Accountdto accountdto) {
	
	// DTO -> ENTITY
    Account savedAccount = new Account();
    savedAccount.setAcountid(accountdto.getAccountId());  // ✅ correct name
    savedAccount.setHref(accountdto.getHref());

	Account account1 = accountRepository.save(savedAccount);
	// Map ENTITY -> RESPONSE
    AccountResponse accountResponse = new AccountResponse();
    accountResponse.setId(savedAccount.getId());
    accountResponse.setAccountId(savedAccount.getAcountid());
    accountResponse.setHref(savedAccount.getHref());
    accountResponse.setStatus(ApplicationConstants.SUCCESSFUL_CODE);
    accountResponse.setCode(ApplicationConstants.SUCCESSFUL);
    accountResponse.setDesc(ApplicationConstants.SUCCESSFUL_desc);
    accountResponse.setTimestamp(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));

    return accountResponse;
}

public AccountResponse findbyid(Long accountId) throws EKYCCommonException {
	
	Account account = accountRepository.findByAccountId(accountId);
	if (account == null) {
        throw new EKYCCommonException(ErrorCode.BAD_REQUEST, "Account not found");
    }

		return mapToResponse(account);
	
}
private AccountResponse mapToResponse(Account account) {
    AccountResponse response = new AccountResponse();
    response.setId(account.getId());
    response.setAccountId(account.getAcountid());
    response.setHref(account.getHref());
    response.setStatus(ApplicationConstants.SUCCESSFUL_CODE);
    response.setCode(ApplicationConstants.SUCCESSFUL);
    response.setDesc(ApplicationConstants.SUCCESSFUL_desc);
    response.setTimestamp(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
    return response;
}

}
