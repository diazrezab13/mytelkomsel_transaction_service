package com.mytelkomsel.mytelkomsel_transaction_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionData {
    private String trxId;
    private String phone;
    private String productId;
    private String productName;
    private Double amount;
    private String status; // SUCCESS, FAILED
    private LocalDateTime createdAt;
}
