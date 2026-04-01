package com.panaderia.cajero.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private boolean databaseConsoleEnabled;
    private String baseUrl;

    public boolean isDatabaseConsoleEnabled() {
        return databaseConsoleEnabled;
    }

    public void setDatabaseConsoleEnabled(boolean databaseConsoleEnabled) {
        this.databaseConsoleEnabled = databaseConsoleEnabled;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
}
