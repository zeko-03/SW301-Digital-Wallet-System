package com.team122.digitalwallet.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {

        String schema = readSchema();

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            String[] queries = schema.split(";");

            for (String query : queries) {

                if (!query.trim().isEmpty()) {
                    statement.execute(query);
                }
            }
        }

        System.out.println("Database initialized successfully.");
    }

    private String readSchema() throws IOException {

        try (InputStream input =
                     getClass().getClassLoader().getResourceAsStream("schema.sql")) {

            if (input == null) {
                throw new IOException("schema.sql file was not found.");
            }

            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}