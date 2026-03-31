package com.kgi.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 凱基銀行帳戶查詢 API 應用程式進入點
 * 
 * Spring Boot 應用程式主類別
 */
@SpringBootApplication
public class AccountApplication {
    
    /**
     * 應用程式主方法
     * 
     * @param args 命令列參數
     */
    public static void main(String[] args) {
        SpringApplication.run(AccountApplication.class, args);
        System.out.println("===========================================");
        System.out.println("凱基銀行帳戶查詢 API (Java/Spring Boot) 已啟動");
        System.out.println("API 端點：http://localhost:8080");
        System.out.println("===========================================");
        System.out.println("測試指令：");
        System.out.println("  curl http://localhost:8080/api/account/ACC001/balance");
        System.out.println("  curl http://localhost:8080/api/account/ACC001/transactions");
        System.out.println("===========================================");
    }
}
