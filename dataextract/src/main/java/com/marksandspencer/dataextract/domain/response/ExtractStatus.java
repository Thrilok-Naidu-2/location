package com.marksandspencer.dataextract.domain.response;

/**
 * Created by b8569616_Sachin_Shetty on 20/04/2017.
 */
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;


@Document(collection="ExtractStatus")
public class ExtractStatus {

    public ExtractStatus(String extractName,Date extractTime,String extractStatus){
        this.extractName = extractName;
        this.extractTime = extractTime;
        this.extractStatus = extractStatus;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Id
    private String id;
    private String extractName;

    private Date extractTime;

    private String extractStatus;

    public String getExtractName() {
        return extractName;
    }

    public Date getExtractTime() {
        return extractTime;
    }

    public String getExtractStatus() {
        return extractStatus;
    }

    public void setExtractName(String extractName) {
        this.extractName = extractName;
    }

    public void setExtractTime(Date extractTime) {
        this.extractTime = extractTime;
    }

    public void setExtractStatus(String extractStatus) {
        this.extractStatus = extractStatus;
    }


}
