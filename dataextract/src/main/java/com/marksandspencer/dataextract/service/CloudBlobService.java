package com.marksandspencer.dataextract.service;

/**
 * Created by b8569616_Sachin_Shetty on 02/05/2017.
 */
public interface CloudBlobService {
    void uploadDataExtract();
    String getSharedAccessSignatureUriWithPolicy();
    void createSharedAccessPolicy(String policyName);
}
