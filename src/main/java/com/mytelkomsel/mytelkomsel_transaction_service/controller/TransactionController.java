package com.mytelkomsel.mytelkomsel_transaction_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.mytelkomsel.mytelkomsel_transaction_service.dto.TransactionData;
import com.mytelkomsel.mytelkomsel_transaction_service.dto.WebResponse;
import com.mytelkomsel.mytelkomsel_transaction_service.service.TransactionService;

@RestController
@RequestMapping("/api/transaction")
@CrossOrigin(origins = "*")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @PostMapping("/buy")
    public ResponseEntity<WebResponse<TransactionData>> buyPackage(@RequestBody TransactionData request) {
        // Logika sederhana: buat transaksi
        TransactionData trx = transactionService.createTransaction(
            request.getPhone(), 
            request.getProductId(), 
            request.getProductName(), 
            request.getAmount()
        );
        
        return ResponseEntity.ok(new WebResponse<>(200, "OK", "Transaction Processed", trx));
    }

    @GetMapping("/history/{phone}")
    public ResponseEntity<WebResponse<List<TransactionData>>> getHistory(@PathVariable String phone) {
        List<TransactionData> trx = transactionService.getHistoryByPhone(phone);
        return ResponseEntity.ok(new WebResponse<>(200, "OK", "Success Fetch History", trx));
    }
}
