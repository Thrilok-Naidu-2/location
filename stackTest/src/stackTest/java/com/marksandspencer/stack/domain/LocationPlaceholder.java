package com.marksandspencer.stack.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "#{applicationConfig.getCollectionName()}")
public class LocationPlaceholder {

    @Id
    private String locationId;

}
