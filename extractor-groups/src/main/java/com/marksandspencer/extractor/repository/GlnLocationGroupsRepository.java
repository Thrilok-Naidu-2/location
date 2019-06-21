package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.GlnLocationGroups;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface GlnLocationGroupsRepository extends MongoRepository<GlnLocationGroups, String> {

    @Query(value = "{parentGroups: {$elemMatch : {groups : {$elemMatch : {groupId : ?0}}}}}")
    List<GlnLocationGroups> findByGroupId(String groupId);
}
