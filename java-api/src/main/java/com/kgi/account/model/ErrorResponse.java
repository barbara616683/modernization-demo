package com.kgi.account.model;

/**
 * 錯誤回應 DTO
 * 
 * 用於回傳 API 錯誤訊息
 */
public class ErrorResponse {
    
    private String error;
    private String accountId;
    
    /**
     * 預設建構子
     */
    public ErrorResponse() {
    }
    
    /**
     * 完整建構子
     * 
     * @param error 錯誤訊息
     * @param accountId 帳號 ID
     */
    public ErrorResponse(String error, String accountId) {
        this.error = error;
        this.accountId = accountId;
    }
    
    /**
     * 取得錯誤訊息
     * 
     * @return 錯誤訊息
     */
    public String getError() {
        return error;
    }
    
    /**
     * 設定錯誤訊息
     * 
     * @param error 錯誤訊息
     */
    public void setError(String error) {
        this.error = error;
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
}
