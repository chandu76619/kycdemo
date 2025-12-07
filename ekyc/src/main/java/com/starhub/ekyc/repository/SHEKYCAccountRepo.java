package com.starhub.ekyc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.starhub.ekyc.entity.SHEKYCAccount;

@Repository
public interface SHEKYCAccountRepo extends JpaRepository<SHEKYCAccount, Long>{



	@Query(value = "SELECT * FROM SH_EKYC_ACCOUNT_DETAILS WHERE EKYC_ACCOUNT_ID=:accountId ",nativeQuery = true)
	SHEKYCAccount getAccountbyEKYCAccountId(String accountId);

	
	@Query(value="SELECT * FROM SH_EKYC_ACCOUNT_DETAILS WHERE CALLBACK_EXPIRY_TIME<=NOW()",nativeQuery=true)
	List<SHEKYCAccount> getPendingAccounts();

}
