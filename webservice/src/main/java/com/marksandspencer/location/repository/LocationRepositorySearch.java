package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.Location;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LocationRepositorySearch {

    Page<Location> findByParamsMatchRegex(String locationId, String locationName, String salesOrganisation, Pageable pageable);
}
