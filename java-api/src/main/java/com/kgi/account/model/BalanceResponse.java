package com.kgi.account.model;

import java.math.BigDecimal;

/**
 * 帳戶餘額回應 DTO
 * 
 * 用於回傳帳戶餘額查詢結果
 */
public class BalanceResponse {
    
    private String accountId;
    private BigDecimal balance;
    private String currency;
    
    /**
     * 預設建構子
     */
    public BalanceResponse() {
    }
    
    /**
     * 完整建構子
     * 
     * @param accountId 帳號 ID
     * @param balance 帳戶餘額
     * @param currency 幣別
     */
    public BalanceResponse(String accountId, BigDecimal balance, String currency) {
        this.accountId = accountId;
        this.balance = balance;
        this.currency = currency;
    }
    
    /**
     * 取得帳號 ID
     * 
     * @return 帳號 ID
     */
    public String getAccountId() {
        return accountId;
    }
    
    /**
     * 設定帳號 ID
     * 
     * @param accountId 帳號 ID
     */
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
    
    /**
     * 取得帳戶餘額
     * 
     * @return 帳戶餘額
     */
    public BigDecimal getBalance() {
        return balance;
    }
    
    /**
     * 設定帳戶餘額
     * 
     * @param balance 帳戶餘額
     */
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
    
    /**
     * 取得幣別
     * 
     * @return 幣別
     */
    public String getCurrency() {
        return currency;
    }
    
    /**
     * 設定幣別
     * 
     * @param currency 幣別
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
