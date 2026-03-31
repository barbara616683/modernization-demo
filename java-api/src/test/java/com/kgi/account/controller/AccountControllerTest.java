package com.kgi.account.controller;

import com.kgi.account.model.BalanceResponse;
import com.kgi.account.model.ErrorResponse;
import com.kgi.account.model.Transaction;
import com.kgi.account.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * AccountController 單元測試
 * 
 * 使用 Mockito 測試控制器的 HTTP 請求處理邏輯
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("帳戶控制器測試")
class AccountControllerTest {
    
    @Mock
    private AccountService accountService;
    
    @InjectMocks
    private AccountController accountController;
    
    @BeforeEach
    void setUp() {
        // Mockito 會自動初始化 @Mock 和 @InjectMocks 註解的物件
    }
    
    @Test
    @DisplayName("測試查詢存在的帳戶餘額 - 應回傳 200 OK")
    void testGetBalance_ExistingAccount_Returns200() {
        // Given
        String accountId = "ACC001";
        BigDecimal balance = new BigDecimal("50000.00");
        
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // When
        ResponseEntity<?> response = accountController.getBalance(accountId);
        
        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BalanceResponse);
        
        BalanceResponse balanceResponse = (BalanceResponse) response.getBody();
        assertEquals(accountId, balanceResponse.getAccountId());
        assertEquals(0, balance.compareTo(balanceResponse.getBalance()));
        assertEquals("TWD", balanceResponse.getCurrency());
        
        verify(accountService, times(1)).getBalance(accountId);
        verify(accountService, times(1)).accountExists(accountId);
    }
    
    @Test
    @DisplayName("測試查詢不存在的帳戶餘額 - 應回傳 404 Not Found")
    void testGetBalance_NonExistingAccount_Returns404() {
        // Given
        String accountId = "ACC999";
        
        when(accountService.getBalance(accountId)).thenReturn(BigDecimal.ZERO);
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When
        ResponseEntity<?> response = accountController.getBalance(accountId);
        
        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody() instanceof ErrorResponse);
        
        ErrorResponse errorResponse = (ErrorResponse) response.getBody();
        assertEquals("帳戶不存在", errorResponse.getError());
        assertEquals(accountId, errorResponse.getAccountId());
        
        verify(accountService, times(1)).getBalance(accountId);
        verify(accountService, times(1)).accountExists(accountId);
    }
    
    @Test
    @DisplayName("測試查詢餘額為零但帳戶存在 - 應回傳 200 OK")
    void testGetBalance_ZeroBalanceButAccountExists_Returns200() {
        // Given
        String accountId = "ACC004";
        BigDecimal balance = BigDecimal.ZERO;
        
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // When
        ResponseEntity<?> response = accountController.getBalance(accountId);
        
        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof BalanceResponse);
        
        BalanceResponse balanceResponse = (BalanceResponse) response.getBody();
        assertEquals(0, BigDecimal.ZERO.compareTo(balanceResponse.getBalance()));
        
        verify(accountService, times(1)).getBalance(accountId);
        verify(accountService, times(1)).accountExists(accountId);
    }
    
    @Test
    @DisplayName("測試查詢 ACC002 帳戶餘額")
    void testGetBalance_ACC002() {
        // Given
        String accountId = "ACC002";
        BigDecimal balance = new BigDecimal("120000.00");
        
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // When
        ResponseEntity<?> response = accountController.getBalance(accountId);
        
        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        BalanceResponse balanceResponse = (BalanceResponse) response.getBody();
        assertEquals(0, new BigDecimal("120000.00").compareTo(balanceResponse.getBalance()));
    }
    
    @Test
    @DisplayName("測試查詢 ACC003 帳戶餘額（小數點精度）")
    void testGetBalance_ACC003_WithDecimal() {
        // Given
        String accountId = "ACC003";
        BigDecimal balance = new BigDecimal("8500.50");
        
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // When
        ResponseEntity<?> response = accountController.getBalance(accountId);
        
        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        BalanceResponse balanceResponse = (BalanceResponse) response.getBody();
        assertEquals(0, new BigDecimal("8500.50").compareTo(balanceResponse.getBalance()));
    }
    
    @Test
    @DisplayName("測試查詢存在帳戶的交易記錄 - 應回傳 200 OK")
    void testGetTransactions_ExistingAccount_Returns200() {
        // Given
        String accountId = "ACC001";
        List<Transaction> mockTransactions = Arrays.asList(
            new Transaction(LocalDateTime.now().minusDays(1), new BigDecimal("-500"), "ATM 提款", new BigDecimal("50000.00")),
            new Transaction(LocalDateTime.now().minusDays(2), new BigDecimal("3000"), "薪資入帳", new BigDecimal("50500.00")),
            new Transaction(LocalDateTime.now().minusDays(5), new BigDecimal("-1200"), "信用卡繳費", new BigDecimal("47500.00"))
        );
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(mockTransactions);
        
        // When
        ResponseEntity<?> response = accountController.getTransactions(accountId);
        
        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof List);
        
        @SuppressWarnings("unchecked")
        List<Transaction> transactions = (List<Transaction>) response.getBody();
        assertEquals(3, transactions.size());
        
        verify(accountService, times(1)).accountExists(accountId);
        verify(accountService, times(1)).getRecentTransactions(accountId);
    }
    
    @Test
    @DisplayName("測試查詢不存在帳戶的交易記錄 - 應回傳 404 Not Found")
    void testGetTransactions_NonExistingAccount_Returns404() {
        // Given
        String accountId = "ACC999";
        
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When
        ResponseEntity<?> response = accountController.getTransactions(accountId);
        
        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertTrue(response.getBody() instanceof ErrorResponse);
        
        ErrorResponse errorResponse = (ErrorResponse) response.getBody();
        assertEquals("帳戶不存在", errorResponse.getError());
        assertEquals(accountId, errorResponse.getAccountId());
        
        verify(accountService, times(1)).accountExists(accountId);
        verify(accountService, never()).getRecentTransactions(anyString());
    }
    
    @Test
    @DisplayName("測試交易記錄內容正確性")
    void testGetTransactions_ContentValidation() {
        // Given
        String accountId = "ACC001";
        Transaction transaction1 = new Transaction(
            LocalDateTime.now().minusDays(1), 
            new BigDecimal("-500"), 
            "ATM 提款", 
            new BigDecimal("50000.00")
        );
        List<Transaction> mockTransactions = Arrays.asList(transaction1);
        
        when(accountService.accountExists(accountId)).thenReturn(true);
        when(accountService.getRecentTransactions(accountId)).thenReturn(mockTransactions);
        
        // When
        ResponseEntity<?> response = accountController.getTransactions(accountId);
        
        // Then
        @SuppressWarnings("unchecked")
        List<Transaction> transactions = (List<Transaction>) response.getBody();
        Transaction firstTransaction = transactions.get(0);
        
        assertEquals(0, new BigDecimal("-500").compareTo(firstTransaction.getAmount()));
        assertEquals("ATM 提款", firstTransaction.getDescription());
        assertEquals(0, new BigDecimal("50000.00").compareTo(firstTransaction.getBalance()));
        assertNotNull(firstTransaction.getDate());
    }
    
    @Test
    @DisplayName("測試錯誤回應格式一致性")
    void testErrorResponseFormat() {
        // Given
        String accountId = "ACC999";
        
        when(accountService.getBalance(accountId)).thenReturn(BigDecimal.ZERO);
        when(accountService.accountExists(accountId)).thenReturn(false);
        
        // When
        ResponseEntity<?> balanceResponse = accountController.getBalance(accountId);
        ResponseEntity<?> transactionsResponse = accountController.getTransactions(accountId);
        
        // Then
        ErrorResponse balanceError = (ErrorResponse) balanceResponse.getBody();
        ErrorResponse transactionsError = (ErrorResponse) transactionsResponse.getBody();
        
        assertEquals(balanceError.getError(), transactionsError.getError());
        assertEquals(balanceError.getAccountId(), transactionsError.getAccountId());
    }
    
    @Test
    @DisplayName("測試 Service 方法被正確呼叫")
    void testServiceMethodInvocations() {
        // Given
        String accountId = "ACC001";
        BigDecimal balance = new BigDecimal("50000.00");
        
        when(accountService.getBalance(accountId)).thenReturn(balance);
        when(accountService.accountExists(accountId)).thenReturn(true);
        
        // When
        accountController.getBalance(accountId);
        
        // Then
        verify(accountService).getBalance(accountId);
        verify(accountService).accountExists(accountId);
        verifyNoMoreInteractions(accountService);
    }
}
