package com.marksandspencer.extractor.domain.projection;

public interface LocationIdWithSapSiteCode {
    String getLocationId();

    String getSapSiteCode();

    void setLocationId(String locationId);

    void setSapSiteCode(String sapSiteCode);

}
