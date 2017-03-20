package com.marksandspencer.location.kafka;

/**
 * Created by b8966378 on 20/03/2017.
 */
public class KafkaMessage {
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    private String id;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    private String message;

    public KafkaMessage(String message) {
        this.message = message;

    }
}
