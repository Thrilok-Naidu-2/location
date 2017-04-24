package com.marksandspencer.location.domain.environment;

import org.springframework.stereotype.Component;

/**
 * Created by c2072347 on 11/04/2017.
 */
@Component
public class ServerInfo {

    private int port;

    public int getPort() {
        return port;
    }

    public void setPort(final int port) {
        this.port = port;
    }
}
