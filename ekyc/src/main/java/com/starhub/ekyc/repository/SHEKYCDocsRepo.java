package com.starhub.ekyc.repository;

import java.util.List;

import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.starhub.ekyc.entity.SHEKYCDocs;

@Repository
public interface SHEKYCDocsRepo  extends JpaRepository<SHEKYCDocs, Long>{

	@Query(value = "SELECT * FROM SH_EKYC_ACCOUNT_DOCS WHERE EKYC_ACCOUNT_REF_ID=:accountId AND WORKFLOWEXECUTION_ID=:workflowExecutionId",nativeQuery = true)
	List<SHEKYCDocs> getByAccountAndWorkFlowId(String accountId, String workflowExecutionId);

	@Query(value ="UPDATE TABLE SH_EKYC_ACCOUNT_DOCS SET DOCUMENT_CONTENT=:content WHERE ID=:docId ",nativeQuery = true)
	void saveDocContent(Long docId, String content);

	
}
