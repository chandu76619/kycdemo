package com.starhub.ekyc.entity;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;

import com.fasterxml.jackson.annotation.JsonBackReference;

import lombok.Data;

@Entity(name = "SH_EKYC_TRANS_DETAILS")
@Data
public class SHEKYCTransDetails {
	
	@Id
	private String transactionId;
	private String apiType;
	private String source;
	private String requestPayload;
	private String responsePayload;
    private String apiStatus;
    private String responseStatus;
	private int responseCode;
	private Date createdDate;
	private Date modifiedDate;
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name = "account_record_id")
	@Cascade(CascadeType.ALL)
	private SHEKYCAccount account;
	private String ekycAccountRefId;
	private String remarks;

}
