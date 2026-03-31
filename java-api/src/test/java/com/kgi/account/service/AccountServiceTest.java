package com.kgi.account.service;

import com.kgi.account.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AccountService 單元測試
 * 
 * 測試帳戶服務的業務邏輯
 */
@DisplayName("帳戶服務測試")
class AccountServiceTest {
    
    private AccountService accountService;
    
    @BeforeEach
    void setUp() {
        accountService = new AccountService();
    }
    
    @Test
    @DisplayName("測試查詢存在的帳戶餘額 - ACC001")
    void testGetBalance_ExistingAccount_ACC001() {
        // Given
        String accountId = "ACC001";
        BigDecimal expectedBalance = new BigDecimal("50000.00");
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertNotNull(actualBalance);
        assertEquals(0, expectedBalance.compareTo(actualBalance), 
            "ACC001 的餘額應該是 50000.00");
    }
    
    @Test
    @DisplayName("測試查詢存在的帳戶餘額 - ACC002")
    void testGetBalance_ExistingAccount_ACC002() {
        // Given
        String accountId = "ACC002";
        BigDecimal expectedBalance = new BigDecimal("120000.00");
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertNotNull(actualBalance);
        assertEquals(0, expectedBalance.compareTo(actualBalance), 
            "ACC002 的餘額應該是 120000.00");
    }
    
    @Test
    @DisplayName("測試查詢存在的帳戶餘額 - ACC003")
    void testGetBalance_ExistingAccount_ACC003() {
        // Given
        String accountId = "ACC003";
        BigDecimal expectedBalance = new BigDecimal("8500.50");
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertNotNull(actualBalance);
        assertEquals(0, expectedBalance.compareTo(actualBalance), 
            "ACC003 的餘額應該是 8500.50");
    }
    
    @Test
    @DisplayName("測試查詢不存在的帳戶餘額")
    void testGetBalance_NonExistingAccount() {
        // Given
        String accountId = "ACC999";
        
        // When
        BigDecimal actualBalance = accountService.getBalance(accountId);
        
        // Then
        assertNotNull(actualBalance);
        assertEquals(0, BigDecimal.ZERO.compareTo(actualBalance), 
            "不存在的帳戶應該回傳 BigDecimal.ZERO");
    }
    
    @Test
    @DisplayName("測試帳號存在性檢查 - 存在的帳號")
    void testAccountExists_ExistingAccount() {
        // Given
        String accountId = "ACC001";
        
        // When
        boolean exists = accountService.accountExists(accountId);
        
        // Then
        assertTrue(exists, "ACC001 應該存在");
    }
    
    @Test
    @DisplayName("測試帳號存在性檢查 - 不存在的帳號")
    void testAccountExists_NonExistingAccount() {
        // Given
        String accountId = "ACC999";
        
        // When
        boolean exists = accountService.accountExists(accountId);
        
        // Then
        assertFalse(exists, "ACC999 不應該存在");
    }
    
    @Test
    @DisplayName("測試查詢交易記錄 - 應回傳 3 筆交易")
    void testGetRecentTransactions_ReturnsThreeTransactions() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        
        // Then
        assertNotNull(transactions);
        assertEquals(3, transactions.size(), "應該回傳 3 筆交易記錄");
    }
    
    @Test
    @DisplayName("測試交易記錄內容 - 第 1 筆交易（ATM 提款）")
    void testGetRecentTransactions_FirstTransaction() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        Transaction firstTransaction = transactions.get(0);
        
        // Then
        assertNotNull(firstTransaction);
        assertEquals(0, new BigDecimal("-500").compareTo(firstTransaction.getAmount()), 
            "第 1 筆交易金額應該是 -500");
        assertEquals("ATM 提款", firstTransaction.getDescription(), 
            "第 1 筆交易描述應該是 'ATM 提款'");
        assertNotNull(firstTransaction.getDate(), "交易日期不應該為 null");
        assertNotNull(firstTransaction.getBalance(), "交易後餘額不應該為 null");
    }
    
    @Test
    @DisplayName("測試交易記錄內容 - 第 2 筆交易（薪資入帳）")
    void testGetRecentTransactions_SecondTransaction() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        Transaction secondTransaction = transactions.get(1);
        
        // Then
        assertNotNull(secondTransaction);
        assertEquals(0, new BigDecimal("3000").compareTo(secondTransaction.getAmount()), 
            "第 2 筆交易金額應該是 3000");
        assertEquals("薪資入帳", secondTransaction.getDescription(), 
            "第 2 筆交易描述應該是 '薪資入帳'");
        assertNotNull(secondTransaction.getDate(), "交易日期不應該為 null");
        assertNotNull(secondTransaction.getBalance(), "交易後餘額不應該為 null");
    }
    
    @Test
    @DisplayName("測試交易記錄內容 - 第 3 筆交易（信用卡繳費）")
    void testGetRecentTransactions_ThirdTransaction() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        Transaction thirdTransaction = transactions.get(2);
        
        // Then
        assertNotNull(thirdTransaction);
        assertEquals(0, new BigDecimal("-1200").compareTo(thirdTransaction.getAmount()), 
            "第 3 筆交易金額應該是 -1200");
        assertEquals("信用卡繳費", thirdTransaction.getDescription(), 
            "第 3 筆交易描述應該是 '信用卡繳費'");
        assertNotNull(thirdTransaction.getDate(), "交易日期不應該為 null");
        assertNotNull(thirdTransaction.getBalance(), "交易後餘額不應該為 null");
    }
    
    @Test
    @DisplayName("測試交易記錄日期順序 - 應按時間降序排列")
    void testGetRecentTransactions_DateOrder() {
        // Given
        String accountId = "ACC001";
        
        // When
        List<Transaction> transactions = accountService.getRecentTransactions(accountId);
        
        // Then
        assertTrue(transactions.get(0).getDate().isAfter(transactions.get(1).getDate()), 
            "第 1 筆交易日期應該晚於第 2 筆");
        assertTrue(transactions.get(1).getDate().isAfter(transactions.get(2).getDate()), 
            "第 2 筆交易日期應該晚於第 3 筆");
    }
    
    @Test
    @DisplayName("測試所有測試帳戶都存在")
    void testAllTestAccountsExist() {
        // Given & When & Then
        assertTrue(accountService.accountExists("ACC001"), "ACC001 應該存在");
        assertTrue(accountService.accountExists("ACC002"), "ACC002 應該存在");
        assertTrue(accountService.accountExists("ACC003"), "ACC003 應該存在");
    }
    
    @Test
    @DisplayName("測試金額精度 - 使用 BigDecimal")
    void testBalancePrecision() {
        // Given
        String accountId = "ACC003";
        
        // When
        BigDecimal balance = accountService.getBalance(accountId);
        
        // Then
        assertNotNull(balance);
        assertEquals(2, balance.scale(), "金額應該保留 2 位小數");
        assertEquals("8500.50", balance.toString(), "金額字串應該是 '8500.50'");
    }
}
