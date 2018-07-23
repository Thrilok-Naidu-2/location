package com.marksandspencer.dataextract.repository;


import com.marksandspencer.dataextract.domain.LocationGroupInfo;
import org.springframework.stereotype.Repository;


@Repository
public interface LocationGroupMasterGroupingRepository  {

    LocationGroupInfo findGroupRelationShipsByParentGroupId();

}
