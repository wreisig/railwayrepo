package com.heroku.java;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

@SpringBootApplication
@Controller
public class GettingStartedApplication {
    private final DataSource dataSource;

    @Autowired
    public GettingStartedApplication(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/database")
    String database(Map<String, Object> model) throws SQLException {
        System.out.println("Will accessed /database");
        try (Connection connection = dataSource.getConnection()) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS table_timestamp_and_random_string "
                        + "(tick timestamp, random_string varchar(50))");
            }

            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT INTO table_timestamp_and_random_string (tick, random_string) VALUES (now(), ?)")) {
                insert.setString(1, getRandomString());
                insert.executeUpdate();
            }

            final var output = new ArrayList<String>();
            try (Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery(
                         "SELECT tick, random_string FROM table_timestamp_and_random_string")) {
                while (resultSet.next()) {
                    output.add("Read from DB: " + resultSet.getTimestamp("tick")
                            + " | Random string: " + resultSet.getString("random_string"));
                }
            }

            model.put("records", output);
            return "database";
        }
    }

    private static String getRandomString() {
        return UUID.randomUUID().toString();
    }

    public static void main(String[] args) {
        SpringApplication.run(GettingStartedApplication.class, args);
    }
}
