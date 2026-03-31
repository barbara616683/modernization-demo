package com.kgi.account.controller;

import com.kgi.account.model.BalanceResponse;
import com.kgi.account.model.ErrorResponse;
import com.kgi.account.model.Transaction;
import com.kgi.account.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 帳戶控制器
 * 
 * 提供帳戶查詢相關的 RESTful API 端點
 */
@RestController
@RequestMapping("/api/account")
public class AccountController {
    
    private static final String CURRENCY_TWD = "TWD";
    private static final String ERROR_ACCOUNT_NOT_FOUND = "帳戶不存在";
    
    private final AccountService accountService;
    
    /**
     * 建構子注入
     * 
     * @param accountService 帳戶服務
     */
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }
    
    /**
     * 查詢帳戶餘額
     * 
     * @param accountId 帳號 ID
     * @return 若帳號存在，回傳 200 OK 與餘額資訊；若帳號不存在，回傳 404 Not Found 與錯誤訊息
     */
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<?> getBalance(@PathVariable String accountId) {
        BigDecimal balance = accountService.getBalance(accountId);
        
        // 檢查帳號是否存在
        if (balance.compareTo(BigDecimal.ZERO) == 0 && !accountService.accountExists(accountId)) {
            ErrorResponse errorResponse = new ErrorResponse(ERROR_ACCOUNT_NOT_FOUND, accountId);
            return ResponseEntity.status(404).body(errorResponse);
        }
        
        BalanceResponse response = new BalanceResponse(accountId, balance, CURRENCY_TWD);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 查詢交易記錄
     * 
     * @param accountId 帳號 ID
     * @return 若帳號存在，回傳 200 OK 與交易記錄列表；若帳號不存在，回傳 404 Not Found 與錯誤訊息
     */
    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<?> getTransactions(@PathVariable String accountId) {
        // 檢查帳號是否存在
        if (!accountService.accountExists(accountId)) {
            ErrorResponse errorResponse = new ErrorResponse(ERROR_ACCOUNT_NOT_FOUND, accountId);
            return ResponseEntity.status(404).body(errorResponse);
        }
        
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        return ResponseEntity.ok(transactions);
    }
}
