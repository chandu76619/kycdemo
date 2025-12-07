package com.starhub.ekyc.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class Workflowresponsedetails {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	private String Accountid;
	private String Accounthref;
	private String workflowid;
	private String workflowhref;
	private String workflowstatus;

@Column(length = 4000)
    private String responseJson;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public String getAccountid() {
		return Accountid;
	}
	public void setAccountid(String accountid) {
		Accountid = accountid;
	}
	public String getAccounthref() {
		return Accounthref;
	}
	public void setAccounthref(String accounthref) {
		Accounthref = accounthref;
	}
	public String getWorkflowid() {
		return workflowid;
	}
	public void setWorkflowid(String workflowid) {
		this.workflowid = workflowid;
	}
	public String getWorkflowhref() {
		return workflowhref;
	}
	public void setWorkflowhref(String workflowhref) {
		this.workflowhref = workflowhref;
	}
	public String getWorkflowstatus() {
		return workflowstatus;
	}
	public void setWorkflowstatus(String workflowstatus) {
		this.workflowstatus = workflowstatus;
	}
	public String getResponseJson() {
		return responseJson;
	}
	public void setResponseJson(String responseJson) {
		this.responseJson = responseJson;
	}
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}
	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}
	
	
}
