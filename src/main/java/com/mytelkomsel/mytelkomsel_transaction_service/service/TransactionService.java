package com.mytelkomsel.mytelkomsel_transaction_service.service;

import com.mytelkomsel.mytelkomsel_transaction_service.dto.TransactionData;
import com.mytelkomsel.mytelkomsel_transaction_service.dto.WebResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TransactionService {
    
    @Autowired
    private RestTemplate restTemplate;
    
    private final Map<String, TransactionData> trxStorage = new ConcurrentHashMap<>();

    private final String USER_SERVICE_URL = "http://localhost:8082/api/user/topup";

    public TransactionData createTransaction(String phone, String productId, String productName, Double price) {
        String trxId = "TRX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        // 1. Buat request body untuk kirim ke User Service
        // Kita kirim nominal MINUS (-) agar saldo berkurang
        Map<String, Object> request = new HashMap<>();
        request.put("phone", phone);
        request.put("balance", -price); 

        try {
            // 2. Panggil API User Service secara sinkron
            ResponseEntity<WebResponse> response = restTemplate.postForEntity(
                USER_SERVICE_URL, request, WebResponse.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                // Jika User Service berhasil potong saldo
                TransactionData successTrx = new TransactionData(
                    trxId, phone, productId, productName, price, "SUCCESS", LocalDateTime.now()
                );
                trxStorage.put(trxId, successTrx);
                return successTrx;
            }
        } catch (Exception e) {
            System.err.println("Deduct Saldo Gagal: " + e.getMessage());
        }

        // 3. Jika gagal (saldo tidak cukup / user tidak ada), status FAILED
        TransactionData failedTrx = new TransactionData(
            trxId, phone, productId, productName, price, "FAILED", LocalDateTime.now()
        );
        trxStorage.put(trxId, failedTrx);
        return failedTrx;
    }

    public List<TransactionData> getHistoryByPhone(String phone) {
        return trxStorage.values().stream()
                .filter(t -> t.getPhone().equals(phone))
                .sorted(Comparator.comparing(TransactionData::getCreatedAt).reversed())
                .toList();
    }
}
