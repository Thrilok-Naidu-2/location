package com.marksandspencer.location.configuration;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.EmbeddedServletContainerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import com.marksandspencer.location.domain.environment.ServerInfo;



/**
 * Created by c2072347 on 11/04/2017.
 */

@Component
public class ApplicationEventListener implements ApplicationListener<EmbeddedServletContainerInitializedEvent> {

    @Autowired
    ServerInfo serverInfo;


    @Override
    @EventListener
    public void onApplicationEvent(final EmbeddedServletContainerInitializedEvent event) {
        final int port = event.getEmbeddedServletContainer().getPort();
        serverInfo.setPort(port);
    }
}
