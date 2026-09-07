package com.example.splitcreditcardbill.models;

import java.time.OffsetDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Transaction {
    private String name;
    private String cardNo;
    private Double amount;
    private OffsetDateTime date;
}
