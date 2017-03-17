package com.marksandspencer.location.kafka;

/**
 * Created by b8966378 on 16/03/2017.
 */
public class KafkaMessage {
    private String id;
    private String message;

    public KafkaMessage(String message) {
        setMessage(message);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
