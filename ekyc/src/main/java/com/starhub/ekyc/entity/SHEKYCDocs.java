package com.starhub.ekyc.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;

import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;

import lombok.Data;

@Entity(name = "SH_EKYC_ACCOUNT_DOCS")
@Data
public class SHEKYCDocs {
	
	@Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sh_ekyc_docs_seq_gen")
    @SequenceGenerator(
        name = "sh_ekyc_docs_seq_gen",
        sequenceName = "EKYC_DOC_SEQ", 
        allocationSize = 1 
    )
	private Long id;
	private String idType;
	private String classifier;
	private String endpoint;
	private String documentContent;
	private String ekycAccountRefId;
	@Column(name = "workflowexecution_id")
	private String workflowExecutionId;
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name = "transaction_ref_id")
	@Cascade(CascadeType.ALL)
	private SHEKYCTransDetails transaction;
	

}
