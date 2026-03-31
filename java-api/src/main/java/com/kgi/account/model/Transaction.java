package com.kgi.account.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易記錄 DTO
 * 
 * 用於回傳帳戶交易記錄資訊
 */
public class Transaction {
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime date;
    private BigDecimal amount;
    private String description;
    private BigDecimal balance;
    
    /**
     * 預設建構子
     */
    public Transaction() {
    }
    
    /**
     * 完整建構子
     * 
     * @param date 交易日期時間
     * @param amount 交易金額（正數為入帳，負數為支出）
     * @param description 交易描述
     * @param balance 交易後餘額
     */
    public Transaction(LocalDateTime date, BigDecimal amount, String description, BigDecimal balance) {
        this.date = date;
        this.amount = amount;
        this.description = description;
        this.balance = balance;
    }
    
    /**
     * 取得交易日期時間
     * 
     * @return 交易日期時間
     */
    public LocalDateTime getDate() {
        return date;
    }
    
    /**
     * 設定交易日期時間
     * 
     * @param date 交易日期時間
     */
    public void setDate(LocalDateTime date) {
        this.date = date;
    }
    
    /**
     * 取得交易金額
     * 
     * @return 交易金額
     */
    public BigDecimal getAmount() {
        return amount;
    }
    
    /**
     * 設定交易金額
     * 
     * @param amount 交易金額
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    /**
     * 取得交易描述
     * 
     * @return 交易描述
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * 設定交易描述
     * 
     * @param description 交易描述
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * 取得交易後餘額
     * 
     * @return 交易後餘額
     */
    public BigDecimal getBalance() {
        return balance;
    }
    
    /**
     * 設定交易後餘額
     * 
     * @param balance 交易後餘額
     */
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
