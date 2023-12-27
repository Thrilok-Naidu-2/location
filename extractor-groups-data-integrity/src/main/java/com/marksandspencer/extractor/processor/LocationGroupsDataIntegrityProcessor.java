package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.LocationGroupsMetaData;
import com.marksandspencer.extractor.kafka.ksql.LocationGroupsFullDocEventPullQueryRepository;
import com.marksandspencer.extractor.repository.LocationGroupsMetaDataRepository;
import org.javers.common.collections.Collections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Qualifier("LocationGroupsDataIntegrityProcessor")
public class LocationGroupsDataIntegrityProcessor implements DataIntegrityProcessor {

    private static final String IDOC_FROM_SAP = "IDocsFromSap.. {}";

    private static final String RECON_LOCATION = "reconLocation.. {}";

    @Autowired
    LocationGroupsMetaDataRepository locationGroupsMetaDataRepository;

    public LocationGroupsDataIntegrityProcessor(final LocationGroupsMetaDataRepository locationGroupsMetaDataRepository, final ApplicationConfig applicationConfig) {
        this.locationGroupsMetaDataRepository = locationGroupsMetaDataRepository;
        this.applicationConfig = applicationConfig;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    ApplicationConfig applicationConfig;

    @Autowired
    LocationGroupsFullDocEventPullQueryRepository locationGroupsFullDocEventPullQueryRepository;


    @Override
    public DataIntegrityResult getDataintegrityResultforClfmas(final I0882Message message, final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime) {

        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        boolean shouldEnableEventStreamRecon = applicationConfig.isShouldEnableEventStreamRecon();

        List<String> defaultList = new ArrayList<>();
        dataIntegrityResult.setSapManifestError("");
        dataIntegrityResult.setOtherMinorMismatch(defaultList);
        dataIntegrityResult.setMissingIDOCsInES(defaultList);
        dataIntegrityResult.setMissingSiteIdsInES(defaultList);
        dataIntegrityResult.setMissingGroupNameDescriptionInES(defaultList);

        logger.debug("message type CLFMAS");

        final List<LocationGroupsMetaData> fullLocationList = locationGroupsMetaDataRepository.findLocationGroupsMetaDataByCreatedTimeStampBetween(startTime, endTime);
        logger.debug("Count of locationGroupsMetaData updated for date range {}", fullLocationList.size());

        reconcileIdocCount(mdInterface, dataIntegrityResult);
        logger.debug("Completed reconcileIdocCount");

        if (!isManifestErrorSet(dataIntegrityResult)) {

            reconcileSiteCount(mdInterface, dataIntegrityResult);
            logger.debug("Completed reconcileSiteCount");

        }
        if (!isManifestErrorSet(dataIntegrityResult)) {

            reconcileTimestamps(mdInterface, startTime, endTime, dataIntegrityResult);
            logger.debug("Completed reconcileTimestamps");

            reconcileIdocsAndSiteIds(mdInterface, startTime, endTime, dataIntegrityResult);
            logger.debug("Completed reconcileIdocsAndSiteIds");

            reconcileMissingSite(mdInterface, startTime, endTime, dataIntegrityResult);
            logger.debug("Completed reconcileMissingSite");

            if (shouldEnableEventStreamRecon) {
                reconcileMissingLocationGroupEvents(mdInterface, startTime, endTime, dataIntegrityResult);
                logger.debug("Completed reconcileMissingLocationGroupEvents");
            }
        }
        return dataIntegrityResult;

    }

    private void reconcileMissingLocationGroupEvents(I0882Message.MdInterface mdInterface, Instant startTime, Instant endTime, DataIntegrityResult dataIntegrityResult) {

        long windowStart = startTime.toEpochMilli();
        long windowEnd = endTime.toEpochMilli();
        List<String> streamData = locationGroupsFullDocEventPullQueryRepository.getLocationGroupsFullDocEvents(windowStart, windowEnd);
        try {
            List<String> siteIdFromEvents = streamData.stream().map(glnString -> glnString.substring(glnString.length() - 5, glnString.length() - 1)).collect(Collectors.toList());
            final List<String> sitesFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getSite() != null).map(item -> item.getSite()).distinct().collect(Collectors.toList());
            List<String> missingSiteIdsinEsDistinct = (List<String>) Collections.difference(sitesFromSap, siteIdFromEvents);
            dataIntegrityResult.setMissingLocationGroupEvents(missingSiteIdsinEsDistinct);
        } catch (Exception e) {
            logger.error("Event recon failed", e);
        }
    }

    @Override
    public DataIntegrityResult getDataintegrityResultforClsmas(final I0882Message message, final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime) {

        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        List<String> defaultList = new ArrayList<>();
        dataIntegrityResult.setSapManifestError("");
        dataIntegrityResult.setOtherMinorMismatch(defaultList);
        dataIntegrityResult.setMissingIDOCsInES(defaultList);
        dataIntegrityResult.setMissingGroupNameDescriptionInES(defaultList);
        dataIntegrityResult.setMissingSiteIdsInES(defaultList);

        logger.debug("message type CLSMAS");

        final List<LocationGroupsMetaData> fullLocationList = locationGroupsMetaDataRepository.findLocationGroupsMetaDataByCreatedTimeStampBetween(startTime, endTime);
        logger.debug("Count of location updated for date range {}", fullLocationList.size());

        reconcileIdocCount(mdInterface, dataIntegrityResult);
        logger.debug("Completed reconcileIdocCount");

        if (!isManifestErrorSet(dataIntegrityResult)) {

            reconcileClassCount(mdInterface, dataIntegrityResult);
            logger.debug("Completed reconcileClassCount");
        }

        if (!isManifestErrorSet(dataIntegrityResult)) {

            reconcileTimestamps(mdInterface, startTime, endTime, dataIntegrityResult);
            logger.debug("Completed reconcileTimestamps");

            reconcileIdocsAndGroupNameDescriptions(mdInterface, startTime, endTime, dataIntegrityResult);
            logger.debug("Completed reconcileIdocsAndGroupNameDescriptions");

            reconcileMissingClass(mdInterface, startTime, endTime, dataIntegrityResult);
            logger.debug("Completed reconcileMissingClass");

        }

        return dataIntegrityResult;

    }


    private void reconcileIdocCount(final I0882Message.MdInterface mdInterface, final DataIntegrityResult dataIntegrityResult) {


        final List<String> idocsFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getiDocNum() != null).map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
        logger.debug(IDOC_FROM_SAP, idocsFromSap.size());

        dataIntegrityResult.setIdocCount(Integer.parseInt(mdInterface.getIdocCount()));

        if (idocsFromSap.size() != Integer.parseInt(mdInterface.getIdocCount())) {

            dataIntegrityResult.setSapManifestError("IDOC mismatch in I0882 message with IDOC numbers: " + idocsFromSap);

        }

    }


    private void reconcileSiteCount(final I0882Message.MdInterface mdInterface, final DataIntegrityResult dataIntegrityResult) {


        final List<String> idocsFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getiDocNum() != null).map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
        final List<String> sitesFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getSite() != null).map(item -> item.getSite()).distinct().collect(Collectors.toList());
        logger.debug("sitesFromSap.. {}", sitesFromSap.size());
        dataIntegrityResult.setSiteCount(Integer.parseInt((mdInterface.getSiteCount())));

        if (sitesFromSap.size() != Integer.parseInt(mdInterface.getSiteCount())) {

            dataIntegrityResult.setSapManifestError("Site Id mismatch in I0882 message with IDOC number(s): " + idocsFromSap);

        }


    }

    private void reconcileClassCount(final I0882Message.MdInterface mdInterface, final DataIntegrityResult dataIntegrityResult) {

        final List<String> idocsFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getiDocNum() != null).map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
        final List<String> classFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getClassDesc() != null).map(item -> item.getClassDesc()).distinct().collect(Collectors.toList());
        logger.debug("classFromSap.. {}", classFromSap.size());
        dataIntegrityResult.setClassCount(Integer.parseInt(mdInterface.getClassCount()));

        if (classFromSap.size() != Integer.parseInt(mdInterface.getClassCount())) {

            dataIntegrityResult.setSapManifestError("Class mismatch in I0882 message with IDOC number(s): " + idocsFromSap);

        }


    }


    private void reconcileTimestamps(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {

        final List<LocationGroupsMetaData> reconLocation = locationGroupsMetaDataRepository.findLocationGroupsMetaDataByCreatedTimeStampBetween(startTime, endTime);
        logger.debug(RECON_LOCATION, reconLocation.size());
        final List<I0882Message.MdInterfaceItem> mdInterfaceItems = mdInterface.getMdInterfaceItems();
        final List<String> missMatchingInstants = new ArrayList<>();

        for (I0882Message.MdInterfaceItem mdInterfaceItem : mdInterfaceItems) {
            for (LocationGroupsMetaData item : reconLocation) {
                if (mdInterfaceItem.getiDocNum().equals(item.getId()) && item.getCreatedTimeStamp().compareTo(getTimeStampInstant(mdInterfaceItem)) != 0) {
                    missMatchingInstants.add("created Timestamp: manifest value: " + getTimeStampInstant(mdInterfaceItem) + "  I0006 value: " + item.getCreatedTimeStamp());
                }
            }
        }

        if (!missMatchingInstants.isEmpty()) {
            dataIntegrityResult.setOtherMinorMismatch(missMatchingInstants);

        }
    }


    private void reconcileIdocsAndSiteIds(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {


        final List<String> idocsFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getiDocNum() != null).map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
        logger.debug(IDOC_FROM_SAP, idocsFromSap.size());
        final List<String> sitesFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getSite() != null).map(item -> item.getSite()).distinct().collect(Collectors.toList());
        final List<LocationGroupsMetaData> reconLocation = locationGroupsMetaDataRepository.findLocationGroupsMetaDataByCreatedTimeStampBetween(startTime, endTime);
        logger.debug(RECON_LOCATION, reconLocation.size());
        final List<String> siteIdsFromReconCollection = reconLocation.stream().filter(item -> item.getSiteId() != null).flatMap(item -> item.getSiteId().stream()).distinct().collect(Collectors.toList());

        List<String> missingSite = (List<String>) Collections.difference(sitesFromSap, siteIdsFromReconCollection);

        if (missingSite.isEmpty()) {
            return;
        }

        List<String> idocsInEs = reconLocation.stream().filter(item -> item.getId() != null).map(item -> item.getId()).distinct().collect(Collectors.toList());


        List<String> missingIdocsinEs = (List<String>) Collections.difference(idocsFromSap, idocsInEs);

        dataIntegrityResult.setMissingIDOCsInES(missingIdocsinEs);

        if (!missingIdocsinEs.isEmpty()) {

            List<String> missingSiteIdsInES = mdInterface.getMdInterfaceItems().stream()
                    .filter(item -> item.getSite() != null)
                    .filter(item -> missingIdocsinEs.contains(item.getiDocNum()))
                    .map(I0882Message.MdInterfaceItem::getSite)
                    .distinct().collect(Collectors.toList());

            List<String> missingSiteIdsinEsDistinct = (List<String>) Collections.difference(missingSiteIdsInES, siteIdsFromReconCollection);

            dataIntegrityResult.setMissingSiteIdsInES(missingSiteIdsinEsDistinct);

        }

    }


    private void reconcileIdocsAndGroupNameDescriptions(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {


        final List<String> idocsFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getiDocNum() != null).map(item -> item.getiDocNum()).distinct().collect(Collectors.toList());
        logger.debug(IDOC_FROM_SAP, idocsFromSap.size());
        final List<String> classFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getClassDesc() != null).map(item -> item.getClassDesc()).distinct().collect(Collectors.toList());
        final List<LocationGroupsMetaData> reconLocation = locationGroupsMetaDataRepository.findLocationGroupsMetaDataByCreatedTimeStampBetween(startTime, endTime);
        logger.debug(RECON_LOCATION, reconLocation.size());
        final List<String> classFromReconCollection = reconLocation.stream().filter(item -> item.getGroupNameDescription() != null).flatMap(item -> item.getGroupNameDescription().stream()).distinct().collect(Collectors.toList());

        List<String> missingClass = (List<String>) Collections.difference(classFromSap, classFromReconCollection);

        if (missingClass.isEmpty()) {
            return;
        }

        List<String> idocsInEs = reconLocation.stream().filter(item -> item.getId() != null).map(item -> item.getId()).distinct().collect(Collectors.toList());

        List<String> missingIdocsinEs = (List<String>) Collections.difference(idocsFromSap, idocsInEs);

        dataIntegrityResult.setMissingIDOCsInES(missingIdocsinEs);

        if (!missingIdocsinEs.isEmpty()) {

            List<String> missingGroupNameDescriptionsInES = mdInterface.getMdInterfaceItems().stream()
                    .filter(item -> item.getClassDesc() != null)
                    .filter(item -> missingIdocsinEs.contains(item.getiDocNum()))
                    .map(I0882Message.MdInterfaceItem::getClassDesc)
                    .distinct().collect(Collectors.toList());

            List<String> missingGroupNameDescriptionsInESDistinct = (List<String>) Collections.difference(missingGroupNameDescriptionsInES, classFromReconCollection);

            dataIntegrityResult.setMissingGroupNameDescriptionInES(missingGroupNameDescriptionsInESDistinct);

        }

    }


    private void reconcileMissingSite(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {


        final List<I0882Message.MdInterfaceItem> mdInterfaceItems = mdInterface.getMdInterfaceItems();
        final List<LocationGroupsMetaData> reconLocation = locationGroupsMetaDataRepository.findLocationGroupsMetaDataByCreatedTimeStampBetween(startTime, endTime);
        logger.debug(RECON_LOCATION, reconLocation.size());

        List<String> idocForSiteId = new ArrayList<>();
        Set<String> missingSiteIds = new HashSet<>();
        Set<String> offsets = new HashSet<>();

        for (I0882Message.MdInterfaceItem mdInterfaceItem : mdInterfaceItems) {
            for (LocationGroupsMetaData item : reconLocation) {
                List<String> siteIds = item.getSiteId();
                if (mdInterfaceItem.getiDocNum().equals(item.getId()) && siteIds == null && mdInterfaceItem.getSite() == null) {
                    continue;
                }
                if (mdInterfaceItem.getiDocNum().equals(item.getId()) && siteIds == null && mdInterfaceItem.getSite() != null) {
                    missingSiteIds.add(mdInterfaceItem.getSite());
                    idocForSiteId.add(mdInterfaceItem.getiDocNum());
                    offsets.addAll(item.getOffSet());
                    continue;
                }
                updateMissingSiteIdIdocOffset(siteIds, mdInterfaceItem, item, missingSiteIds, idocForSiteId, offsets);
            }
        }

        if (!missingSiteIds.isEmpty()) {
            dataIntegrityResult.setSapManifestError("Site IDs: " + missingSiteIds + " not found in IDOC numbers: " + idocForSiteId + " at offsets: " + offsets);
        }
    }

    private void updateMissingSiteIdIdocOffset(List<String> siteIds, I0882Message.MdInterfaceItem mdInterfaceItem, LocationGroupsMetaData item, Set<String> missingSiteIds, List<String> idocForSiteId, Set<String> offsets) {

        if (siteIds != null && mdInterfaceItem.getiDocNum().equals(item.getId())) {
            int count = 0;
            for (int i = 0; i < siteIds.size(); i++) {
                if (!mdInterfaceItem.getSite().equals(item.getSiteId().get(i))) {
                    count++;
                    if (count == siteIds.size()) {
                        missingSiteIds.add(mdInterfaceItem.getSite());
                        idocForSiteId.add(mdInterfaceItem.getiDocNum());
                        offsets.addAll(item.getOffSet());
                    }
                }
            }
        }
    }


    private void reconcileMissingClass(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {

        final List<I0882Message.MdInterfaceItem> mdInterfaceItems = mdInterface.getMdInterfaceItems();
        final List<LocationGroupsMetaData> reconLocation = locationGroupsMetaDataRepository.findLocationGroupsMetaDataByCreatedTimeStampBetween(startTime, endTime);
        logger.debug(RECON_LOCATION, reconLocation.size());


        Set<String> missingClass = new HashSet<>();
        Set<String> offsets = new HashSet<>();
        List<String> idocForClass = new ArrayList<>();

        for (I0882Message.MdInterfaceItem mdInterfaceItem : mdInterfaceItems) {
            for (LocationGroupsMetaData item : reconLocation) {
                List<String> classes = item.getGroupNameDescription();
                if (mdInterfaceItem.getiDocNum().equals(item.getId()) && classes == null && mdInterfaceItem.getClassDesc() == null) {
                    continue;
                }
                if (mdInterfaceItem.getiDocNum().equals(item.getId()) && classes == null && mdInterfaceItem.getClassDesc() != null) {
                    missingClass.add(mdInterfaceItem.getClassDesc());
                    idocForClass.add(mdInterfaceItem.getiDocNum());
                    offsets.addAll(item.getOffSet());
                    continue;
                }
                updateMissingClassIdocOffset(classes, mdInterfaceItem, item, missingClass, idocForClass, offsets);
            }
        }

        if (!missingClass.isEmpty()) {
            dataIntegrityResult.setSapManifestError("Group Name-Description(s): " + missingClass + " not found in IDOC numbers: " + idocForClass + " at offsets: " + offsets);
        }
    }

    private void updateMissingClassIdocOffset(List<String> classes, I0882Message.MdInterfaceItem mdInterfaceItem, LocationGroupsMetaData item, Set<String> missingClass, List<String> idocForClass, Set<String> offsets) {
        if (classes != null && mdInterfaceItem.getiDocNum().equals(item.getId())) {
            int count = 0;
            for (int i = 0; i < classes.size(); i++) {
                if (!mdInterfaceItem.getClassDesc().equals(item.getGroupNameDescription().get(i))) {
                    count++;
                    if (count == classes.size()) {
                        missingClass.add(mdInterfaceItem.getClassDesc());
                        idocForClass.add(mdInterfaceItem.getiDocNum());
                        offsets.addAll(item.getOffSet());
                    }
                }
            }
        }
    }


    private boolean isManifestErrorSet(DataIntegrityResult dataIntegrityResult) {

        if (dataIntegrityResult.getSapManifestError() == null || dataIntegrityResult.getSapManifestError().isEmpty()) {
            return false;
        }
        return true;
    }

    private Instant getTimeStampInstant(I0882Message.MdInterfaceItem mdInterfaceItem) {

        String createdAtFromSap = mdInterfaceItem.getiDocCreationDate();
        String createdTimeFromSap = mdInterfaceItem.getiDocCreationTime();
        String createdTimeStampFromSap = createdAtFromSap + createdTimeFromSap;

        LocalDateTime localDateTime = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").parse(createdTimeStampFromSap, LocalDateTime::from);
        Instant createdTimeStampFromSapInInstant = localDateTime.toInstant(ZoneOffset.UTC);
        return createdTimeStampFromSapInInstant;

    }
}










