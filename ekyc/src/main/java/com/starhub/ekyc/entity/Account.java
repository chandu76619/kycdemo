package com.starhub.ekyc.entity;


import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private Long accountId;
    @Column(name = "href")
    private String href;

    
    public Account() {}

    
    public long getAcountid() {
		return accountId;
	}

	public void setAcountid(long acountid) {
		accountId = acountid;
	}

	
    public Integer getId() {
		return id;
	}


	public void setId(Integer id) {
		this.id = id;
	}


	public String getHref() { return href; }
    public void setHref(String href) { this.href = href; }
}
