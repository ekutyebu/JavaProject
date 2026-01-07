package com.iuc.manager.util;

import java.io.FileOutputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBDiagnose {
    public static void main(String[] args) {
        System.out.println("=== IUC Database Diagnostic Tool ===");
        System.out.println("Checking MySQL Connection...");

        String[] commonPasswords = {"Man2001@", "", "root", "password", "admin"};
        String url = "jdbc:mysql://localhost:3306/iuc_manager?createDatabaseIfNotExist=true&serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false";
        
        boolean success = false;
        String workingPassword = null;

        System.out.println("Target URL: " + url);

        for (String pass : commonPasswords) {
            String maskedPass = pass.isEmpty() ? "(empty)" : pass;
            System.out.print("Trying password: '" + maskedPass + "' ... ");
            
            try (Connection conn = DriverManager.getConnection(url, "root", pass)) {
                System.out.println("SUCCESS!");
                success = true;
                workingPassword = pass;
                break;
            } catch (SQLException e) {
                System.out.println("FAILED.");
                System.out.println("   Error Code: " + e.getErrorCode());
                System.out.println("   SQL State: " + e.getSQLState());
                System.out.println("   Message: " + e.getMessage());
                
                if (e.getMessage().contains("Communications link failure")) {
                    System.out.println("   -> CRITICAL: Cannot reach MySQL Server. Is it running?");
                }
                if (e.getMessage().contains("Access denied")) {
                    System.out.println("   -> Auth failed. Wrong password.");
                }
                System.out.println("--------------------------------------------------");
            }
        }

        if (success) {
            System.out.println("\nSUCCESS! Found working credentials.");
            System.out.println("Updating db.properties automatically...");
            updateProperties(workingPassword);
            System.out.println("Done! You can now run the app.");
        } else {
            System.out.println("\n[ERROR] All connection attempts failed.");
        }
    }

    private static void updateProperties(String password) {
        try {
            Properties props = new Properties();
            props.setProperty("db.url", "jdbc:mysql://localhost:3306/iuc_manager");
            props.setProperty("db.user", "root");
            props.setProperty("db.password", password);
            
            try (OutputStream output = new FileOutputStream("db.properties")) {
                props.store(output, "Auto-updated by DBDiagnose");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
