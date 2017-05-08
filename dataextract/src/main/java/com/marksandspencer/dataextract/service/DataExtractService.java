package com.marksandspencer.dataextract.service;


import com.marksandspencer.dataextract.domain.Location;
import java.util.List;
import java.util.concurrent.Future;

/**
 * Created by b8569616_Sachin_Shetty on 20/04/2017.
 */


public interface DataExtractService {

    List<Location> getLocationListing();

    Future<String> extractData();

    boolean isDataExtractionRunning();

    boolean getLatestExtract();

}
