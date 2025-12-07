package com.starhub.ekyc.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.starhub.ekyc.entity.Account;
@Repository
public interface AccountRepository extends JpaRepository<Account, Integer>{

	
	public Account findByAccountId(Long accountId);
}
