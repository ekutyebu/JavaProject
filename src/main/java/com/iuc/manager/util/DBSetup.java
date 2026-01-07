package com.iuc.manager.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Scanner;
import java.util.stream.Collectors;

public class DBSetup {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== IUC Database Setup ===");
        
        String configuredPassword = "";
        try (java.io.InputStream input = java.nio.file.Files.newInputStream(java.nio.file.Paths.get("db.properties"))) {
            java.util.Properties prop = new java.util.Properties();
            prop.load(input);
            configuredPassword = prop.getProperty("db.password", "");
            System.out.println("(Found password in config file)");
        } catch (Exception e) {
            // Ignore
        }

        System.out.println("Enter MySQL Root Password [Press Enter to use config]:");
        String inputPass = scanner.nextLine();
        String password = inputPass.isEmpty() ? configuredPassword : inputPass;

        String baseUrl = "jdbc:mysql://localhost:3306/";
        String params = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        String dbName = "iuc_manager";

        try {
            // 1. Connect to MySQL Server (no DB) to create DB
            System.out.println("Connecting to MySQL...");
            Connection conn = DriverManager.getConnection(baseUrl + params, "root", password);
            Statement stmt = conn.createStatement();

            // 2. Create Database
            System.out.println("Creating Database '" + dbName + "'...");
            stmt.executeUpdate("DROP DATABASE IF EXISTS " + dbName);
            stmt.executeUpdate("CREATE DATABASE " + dbName);
            stmt.close();
            conn.close();

            // 3. Connect to the new DB
            System.out.println("Connecting to '" + dbName + "'...");
            conn = DriverManager.getConnection(baseUrl + dbName + params, "root", password);
            stmt = conn.createStatement();

            // 4. Read and execute schema.sql
            System.out.println("Executing Schema...");
            InputStream is = DBSetup.class.getResourceAsStream("/database/schema.sql");
            if (is == null) {
                // Try file system path if resource stream fails (e.g. running from IDE vs Jar)
                is = java.nio.file.Files.newInputStream(java.nio.file.Paths.get("database/schema.sql"));
            }
            
            String schemaSql = new BufferedReader(new InputStreamReader(is))
                    .lines().collect(Collectors.joining("\n"));

            String[] statements = schemaSql.split(";");
            for (String sql : statements) {
                if (!sql.trim().isEmpty()) {
                    stmt.execute(sql);
                }
            }

            // Phase 3: Mass Seeding
            DatabaseSeeder.seedLargeDataset();

            System.out.println("Database Setup Complete!");
            System.out.println("Users Created: superadmin, admin, lecturer, student");
            
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error: " + e.getMessage());
        }
    }
}
