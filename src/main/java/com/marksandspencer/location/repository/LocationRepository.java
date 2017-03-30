package com.marksandspencer.location.repository;

import com.marksandspencer.location.domain.Site;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationRepository extends MongoRepository<Site, String> {
	public Site findBySiteNo(String siteNo);
}
