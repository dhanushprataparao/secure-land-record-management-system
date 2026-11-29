package com.slrms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Secure Land Record Management System (SLRMS).
 * 
 * This application provides a secure, web-based platform for managing
 * land records, ownership transfers, and document management with
 * role-based access control.
 */
@SpringBootApplication
public class SecureLandRecordApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecureLandRecordApplication.class, args);
    }
}
