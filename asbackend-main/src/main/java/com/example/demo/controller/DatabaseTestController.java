package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class DatabaseTestController {

    @Autowired
    private DataSource dataSource;

    @GetMapping("/database-schema")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getDatabaseSchema() {
        try {
            Connection connection = dataSource.getConnection();
            DatabaseMetaData metaData = connection.getMetaData();
            
            // Get all tables first
            ResultSet tables = metaData.getTables(null, null, "%", new String[]{"TABLE"});
            List<String> tableNames = new ArrayList<>();
            while (tables.next()) {
                tableNames.add(tables.getString("TABLE_NAME"));
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("allTables", tableNames);
            
            // Get rewards table structure if it exists
            if (tableNames.contains("rewards")) {
                ResultSet columns = metaData.getColumns(null, null, "rewards", null);
                
                List<Map<String, Object>> columnInfo = new ArrayList<>();
                while (columns.next()) {
                    Map<String, Object> column = new HashMap<>();
                    column.put("columnName", columns.getString("COLUMN_NAME"));
                    column.put("dataType", columns.getString("TYPE_NAME"));
                    column.put("columnSize", columns.getInt("COLUMN_SIZE"));
                    column.put("nullable", columns.getInt("NULLABLE"));
                    column.put("columnDef", columns.getString("COLUMN_DEF"));
                    column.put("isNullable", columns.getString("IS_NULLABLE"));
                    columnInfo.add(column);
                }
                response.put("rewardsTableColumns", columnInfo);
            } else {
                response.put("rewardsTableColumns", "Table 'rewards' does not exist");
            }
            
            connection.close();
            
            response.put("message", "Database schema retrieved successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Failed to retrieve database schema: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}