package com.starhub.ekyc.entity;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import lombok.Data;

@Entity(name = "SH_EKYC_ACCOUNT_DETAILS")
@Data
public class SHEKYCAccount {
	
	@Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sh_ekyc_account_seq_gen")
    @SequenceGenerator(
        name = "sh_ekyc_account_seq_gen",
        sequenceName = "EKYC_ACCOUNT_SEQ", 
        allocationSize = 1 
    )
	private Long recordId;
	private String custInternalRefId;
	private String userReference;
	private String source;
	private int workflowKey;
	private String status;
	private String ekycAccountId;
	private String ekycWorkflowId;
	private Date createdDate;
	private Date modifiedDate;
	private Date callbackExpiryTime;
	private String remarks;


}
