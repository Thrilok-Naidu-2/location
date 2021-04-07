package com.marksandspencer.extractor.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import javax.validation.constraints.NotNull;

/**
 * Created by 1556292 on 10/18/2018.
 */
@Configuration("DatabaseConfig")
public class DatabaseConfig {

    @Value("${spring.data.mongodb.host}")
    private String host;

    @NotNull
    @Value("${spring.data.mongodb.database}")
    private String database;

    @Value("${spring.data.mongodb.username:}")
    private String username;

    @Value("${spring.data.mongodb.password:}")
    private String password;

    @Value("${spring.data.mongodb.replicaset:}")
    private String replicaSet;

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;

    @Value("${security.azureConn:false}")
    private boolean azureConn;

    private String uri;

    @PostConstruct
    public void setMongoUri() {
        if (host.startsWith("localhost")) {
            this.uri = "mongodb://" + getHost();
        } else {
            this.uri = "mongodb+srv://" + getUsername() + ":" + getPassword() + "@" + getHost() + "/?replicaSet=" + getReplicaSet();
        }
    }

    public String getHost() {
        return host;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    public String getUri() {
        return this.uri;
    }

    public String getReplicaSet() {
        return replicaSet;
    }

    public int getMaxConnectionIdleTimeInMs() {
        return maxConnectionIdleTimeInMs;
    }

    public boolean isAzureConn() {
        return azureConn;
    }
}
