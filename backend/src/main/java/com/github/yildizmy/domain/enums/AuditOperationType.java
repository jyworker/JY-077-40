package com.github.yildizmy.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AuditOperationType {

    CREATE("Create"),
    UPDATE("Update"),
    DELETE("Delete"),
    TRANSFER("Transfer"),
    LOGIN("Login"),
    WITHDRAW("Withdraw"),
    DEPOSIT("Deposit");

    private String label;
}
