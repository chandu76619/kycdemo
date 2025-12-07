package com.starhub.ekyc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.starhub.ekyc.entity.SHEKYCTransDetails;

@Repository
public interface SHEKYCTransDetailsRepo extends JpaRepository<SHEKYCTransDetails, String> {

	
	@Query(value="SELECT B.* FROM SH_EKYC_ACCOUNT_DETAILS A, SH_EKYC_TRANS_DETAILS B WHERE A.RECORD_ID=B.ACCOUNT_RECORD_ID AND A.EKYC_ACCOUNT_ID=:accountId",nativeQuery = true)
	List<SHEKYCTransDetails> findTransactionsbyAccountId(String accountId);

}
