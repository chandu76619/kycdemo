package com.starhub.ekyc.entity;


import java.time.OffsetDateTime;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ForeignKey;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "workflow_executions")
@Getter
@Setter
public class WorkflowExecution {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
private String workflowId;
    @Column(name = "href")
    private String href;

    @Column(name = "definition_key")
    private String definitionKey;

    @Column(name = "status")
    private String status;

    // Many executions belong to one account

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "account_id", // Changed from "id" to "account_id"
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_workflow_account"))
    private Account account;

}
