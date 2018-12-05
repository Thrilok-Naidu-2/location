package com.marksandspencer.location.configuration;


import com.marksandspencer.location.domain.environment.ServerInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.context.ServletWebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ApplicationEventListener implements ApplicationListener<ServletWebServerInitializedEvent> {

    @Autowired
    ServerInfo serverInfo;


    @Override
    @EventListener
    public void onApplicationEvent(final ServletWebServerInitializedEvent event) {
        final int port = event.getWebServer().getPort();
        serverInfo.setPort(port);
    }
}
