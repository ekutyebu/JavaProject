package com.iuc.manager.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseUtil {

    private static HikariDataSource dataSource;
    private static boolean initialized = false;
    private static RuntimeException initError = null;

    static {
        try {
            initializeDataSource();
            initializeDatabase();
            initialized = true;
        } catch (Exception e) {
            initError = new RuntimeException("Database initialization failed", e);
            System.err.println("CRITICAL: Database initialization failed in static block!");
            e.printStackTrace();
            throw initError;
        }
    }

    private static void initializeDataSource() {
        HikariConfig config = new HikariConfig();

        // Default to portable SQLite in user home directory
        String userHome = System.getProperty("user.home");
        String dbDir = userHome + "/.iuc-manager";
        java.io.File appDir = new java.io.File(dbDir);

        try {
            if (!appDir.exists()) {
                boolean created = appDir.mkdirs();
                System.out.println("Created application directory: " + dbDir + " (success: " + created + ")");
            }
        } catch (SecurityException e) {
            System.err.println("Warning: Could not create app directory, using current directory: " + e.getMessage());
            // Fallback to current directory
            dbDir = ".";
        }

        String url = "jdbc:sqlite:" + dbDir + "/iuc_manager.db";
        String user = null;
        String pass = null;

        // Try to load from db.properties (for MySQL)
        java.nio.file.Path propPath = java.nio.file.Paths.get("db.properties");
        if (java.nio.file.Files.exists(propPath)) {
            try (java.io.InputStream input = java.nio.file.Files.newInputStream(propPath)) {
                java.util.Properties prop = new java.util.Properties();
                prop.load(input);
                url = prop.getProperty("db.url", url);
                user = prop.getProperty("db.user");
                pass = prop.getProperty("db.password");
                System.out.println("Loaded database config from db.properties.");
            } catch (java.io.IOException ex) {
                System.err.println("Error reading db.properties: " + ex.getMessage());
            }
        } else {
            System.out.println("No db.properties found. Using Portable SQLite mode.");
            System.out.println("Database location: " + dbDir + "/iuc_manager.db");
        }

        config.setJdbcUrl(url);
        if (user != null)
            config.setUsername(user);
        if (pass != null)
            config.setPassword(pass);

        config.setPoolName("IUC-Pool");
        config.setMaximumPoolSize(url.contains("sqlite") ? 1 : 10);

        // Disable connection testing for SQLite
        if (url.contains("sqlite")) {
            config.setConnectionTestQuery(null);
        }

        System.out.println("--- DB CONNECTION ---");
        System.out.println("URL: " + url);
        System.out.println("---------------------");

        dataSource = new HikariDataSource(config);
    }

    private static void initializeDatabase() {
        try (Connection conn = getConnection()) {
            java.sql.DatabaseMetaData meta = conn.getMetaData();

            // 1. Check if 'users' table exists
            boolean usersExists = false;
            try (java.sql.ResultSet rs = meta.getTables(null, null, "users", new String[] { "TABLE" })) {
                if (rs.next())
                    usersExists = true;
            }

            if (!usersExists) {
                System.out.println("Portable Database NOT found. Initializing full schema...");
                executeSchema(conn);
            } else {
                System.out.println("Database exists. Schema verification complete.");
            }
        } catch (SQLException e) {
            System.err.println("Database check/migration failed: " + e.getMessage());
            throw new RuntimeException("Failed to initialize database schema", e);
        }
    }

    private static void executeSchema(Connection conn) {
        String schemaPath = "database/schema.sql";
        System.out.println("Loading schema from: /" + schemaPath);

        try (java.io.InputStream is = DatabaseUtil.class.getResourceAsStream("/" + schemaPath)) {
            if (is == null) {
                throw new RuntimeException("Schema file not found in classpath: /" + schemaPath);
            }

            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(is));
            String schemaSql = reader.lines().collect(java.util.stream.Collectors.joining("\n"));
            String[] statements = schemaSql.split(";");
            int count = 0;

            try (java.sql.Statement stmt = conn.createStatement()) {
                for (String sql : statements) {
                    if (!sql.trim().isEmpty()) {
                        stmt.execute(sql);
                        count++;
                    }
                }
            }
            System.out.println("Executed " + count + " SQL statements. Schema initialized.");

            // Phase 3: Mass Seeding
            DatabaseSeeder.seedLargeDataset();
        } catch (Exception e) {
            System.err.println("CRITICAL: Schema execution failed!");
            e.printStackTrace();
            throw new RuntimeException("Failed to execute schema", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        if (initError != null) {
            throw new SQLException("Database was not properly initialized", initError);
        }
        if (dataSource == null) {
            throw new SQLException("DataSource is not initialized");
        }
        return dataSource.getConnection();
    }

    public static void close() {
        if (dataSource != null) {
            dataSource.close();
        }
    }
}
