package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.exception.ExtractUploadException;
import com.marksandspencer.dataextract.exception.SharedAccessSignatureException;
import com.marksandspencer.dataextract.service.CloudBlobService;
import com.microsoft.azure.storage.CloudStorageAccount;
import com.microsoft.azure.storage.StorageException;
import com.microsoft.azure.storage.blob.*;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URISyntaxException;
import java.security.InvalidKeyException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.EnumSet;

/**
 * Created by b8569616_Sachin_Shetty on 02/05/2017.
 */
@Service
public class CloudBlobServiceImpl implements CloudBlobService {

    public void uploadDataExtract() {
        try {
            CloudBlobContainer cloudBlobContainer = getCloudBlobContainer();
            CloudBlockBlob blob = cloudBlobContainer.getBlockBlobReference("locations.csv");
            final File filePath = new File("locations.csv");
            blob.upload(new FileInputStream(filePath),filePath.length());
            createSharedAccessPolicy("locationExtractSasPolicy");
        } catch (URISyntaxException | StorageException | IOException e) {
            throw new ExtractUploadException(e.getMessage());
        }

    }

    public String getSharedAccessSignatureUriWithPolicy(){
        String accessTokenUri;
        try {
            CloudBlobContainer cloudBlobContainer = getCloudBlobContainer();
            CloudBlockBlob cloudBlob = cloudBlobContainer.getBlockBlobReference("locations.csv");
            accessTokenUri = cloudBlob.getUri() + "?" + cloudBlob.generateSharedAccessSignature(null, "locationExtractSasPolicy");
        }
        catch (URISyntaxException | InvalidKeyException | StorageException e) {
            throw new SharedAccessSignatureException((e.getMessage()));
        }
        return accessTokenUri;
    }

    public void createSharedAccessPolicy(String policyName)  {
        BlobContainerPermissions blobContainerPermissions;
        try {
            CloudBlobContainer cloudBlobContainer = getCloudBlobContainer();
            blobContainerPermissions = cloudBlobContainer.downloadPermissions();
            SharedAccessBlobPolicy sharedAccessBlobPolicy = new SharedAccessBlobPolicy();
            EnumSet<SharedAccessBlobPermissions> sharedAccessPolicy = EnumSet.of(SharedAccessBlobPermissions.READ);
            sharedAccessBlobPolicy.setPermissions(sharedAccessPolicy);
            sharedAccessBlobPolicy.setSharedAccessExpiryTime(getExpiryDate());
            blobContainerPermissions.getSharedAccessPolicies().put(policyName,sharedAccessBlobPolicy);
            cloudBlobContainer.uploadPermissions(blobContainerPermissions);
        } catch (StorageException e) {
            throw new SharedAccessSignatureException((e.getMessage()));
        }
    }

    private CloudBlobContainer getCloudBlobContainer() {
        final String storageConnectionString = "DefaultEndpointsProtocol=https;AccountName=devdataextractblob;AccountKey=OZ2D4ova9ZlTQCRN6gbAKL3Rcg9VpHHn7ssrea494j7qavlR+ReOCR4U5QZeJfynFmeP4QYQZkwwnckEMtJMog==;EndpointSuffix=core.windows.net";
        try {
            CloudStorageAccount cloudStorageAccount = CloudStorageAccount.parse(storageConnectionString);
            CloudBlobClient cloudBobClient = cloudStorageAccount.createCloudBlobClient();
            CloudBlobContainer cloudBlobContainer = cloudBobClient.getContainerReference("dataextractcontainer");
            cloudBlobContainer.createIfNotExists();
            return cloudBlobContainer;
        } catch (URISyntaxException | InvalidKeyException | StorageException e) {
            throw new SharedAccessSignatureException((e.getMessage()));
        }
    }

    public CloudBlobContainer getCloudBlobContainerForTest(){
        return getCloudBlobContainer();
    }

    private Date getExpiryDate() {
        Instant currentInstant = Instant.now().plus(10, ChronoUnit.HOURS);
        return Date.from(currentInstant);
    }
}
