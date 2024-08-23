package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.LocationConfig;
import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.kafka.SiteConstants;
import com.marksandspencer.extractor.domain.persistence.Address;
import com.marksandspencer.extractor.domain.persistence.Facilities;
import com.marksandspencer.extractor.domain.persistence.FilteredLocationEvents;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.domain.persistence.LocationEnums;
import com.marksandspencer.extractor.domain.persistence.LocationStatus;
import com.marksandspencer.extractor.domain.persistence.StockMaintainIndicator;
import com.marksandspencer.extractor.domain.persistence.Telephone;
import com.marksandspencer.extractor.parser.utils.LatitudeUtils;
import com.marksandspencer.extractor.parser.utils.LongitudeUtils;
import com.marksandspencer.extractor.repository.FilteredLocationRepository;
import com.marksandspencer.helper.location.DateParserUtils;
import com.marksandspencer.utils.middleware.service.M030Service;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.checkdigit.CheckDigitException;
import org.apache.commons.validator.routines.checkdigit.EAN13CheckDigit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;


@Component
public class I005Parser {

    private final CommonUtils commonUtils;

    private final M030Service m030Service;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private LocationConfig locationConfig;

    private static final String SAP_SITE_INVALID_GLN = "Found invalid GLN for the SapSiteCode";

    private static final String SAP_SITE_EA13_VALIDATION_FAILED = "EAN-13 CheckSum validation failed";

    private static final String SAP_SITE_INTLOC_DIFFERENT = "sapSiteCode and IntLocNo2 are different for the given message";

    private List<FilteredLocationEvents> filteredLocationEventsList = new ArrayList<>();

    @Value("${shouldSaveFilteredLocations}")
    private boolean shouldSaveFilteredLocations;

    @Autowired
    private FilteredLocationRepository filteredLocationRepository;

    @Autowired
    public I005Parser(CommonUtils commonUtils, M030Service m030Service, LocationConfig locationConfig, FilteredLocationRepository filteredLocationRepository) {
        this.commonUtils = commonUtils;
        this.m030Service = m030Service;
        this.locationConfig = locationConfig;
        this.filteredLocationRepository = filteredLocationRepository;
    }

    public List<Location> parse(final SiteCdf siteCdf) {
        validateMessage(siteCdf);
        List<Location> locationList = new ArrayList<Location>();

        if (siteCdf.getPayload().getSite() != null) {
            locationList = siteCdf.getPayload().getSite().stream()
                    .filter(this::isValidSite)
                    .map(site -> parseLocation(siteCdf, site))
                    .filter(Objects::nonNull)
                    .collect(toList());
        }
        if (shouldSaveFilteredLocations) {
            filteredLocationRepository.saveAll(filteredLocationEventsList);
        }
        return locationList;
    }

    private Location parseLocation(SiteCdf siteCdf, SiteCdf.Site site) {
        try {

            final Location location = new Location();

            location.setLocationId(retrieveLocationId(site));
            MDC.put("locationId", location.getLocationId());
            location.setOffset(MDC.get("offset"));

            location.setSapSiteCode(site.getSite());
            final LocalDate closingDate = DateParserUtils.formatDate(site.getClosingDate());
            final LocalDate openingDate = DateParserUtils.formatDate(site.getOpeningDate());
            location.setLocationClosingDate(closingDate);
            location.setLocationOpeningDate(openingDate);
            location.setLocationName(retrieveLocationName(site));
            location.setLocationDescription(retrieveLocationDesc(site));
            location.setLatitude(LatitudeUtils.format(site.getSiteLatitude()));
            location.setLongitude(LongitudeUtils.format(site.getSiteLongitude()));

            location.setLocationCategory(retrieveCategory(site));

            location.setTelephone(retrieveTelephone(site));

            location.setEmail(retrieveEmail(site));
            location.setAddress(retrieveAddress(site));
            location.setLocationProfile(retrieveProfile(site));
            location.setLocationStatus(retrieveLocationStatus(site));
            location.setCurrencyCode(retrieveCurrencyCode(site));
            location.setLanguage(retrieveLanguage(site));
            location.setLegacyShortDesc(retrieveLegacyShortDesc(site));
            location.setFacilities(retrieveStoreFacilities(site));
            location.setMessageId(retrieveMessageId(siteCdf.getHeader()));
            location.setLastUpdatedSource(retrieveLastUpdatedSource(siteCdf.getHeader()));
            location.setSalesOrganisation(commonUtils.requiredShortFieldConversion(site.getSalesOrg(), "SalesOrg"));
            location.setDistributionChannel(commonUtils.requiredShortFieldConversion(site.getDistrChannel(), "DistrChannel"));
            location.setPriceList(retrievePriceList(site));
            if (site.getHfssFlag() != null) {
                location.setHfssFlag(retrieveHfssFlag(site));
            }
            final LocalDate hfssDate = DateParserUtils.formatDate(site.getHfssDate());

            location.setHfssDate(hfssDate);
            location.setOperatorId(retrieveOperatorId(site));
            location.setcHType(retrieveCHType(site.getSiteTypePriority()));
            location.setStockMaintainInd(retrieveStockMaintainIndicator(site));
            location.setFoodType(retrievefoodType(site));
            location.setLocationType(retrieveLocationType(site));
            return location;
        } catch (Exception exception) {
            logger.error("Could not parse site.", exception);

            //Continue processing for other sites.
            return null;
        } finally {
            MDC.remove("locationId");
        }
    }

    private boolean isSapSiteCodeEqualsIntLocNo2(String siteId, String intLocNo2, String salesOrg, String locationType, FilteredLocationEvents filteredLocationEvents) {
        boolean isSapSiteCodeEqualsIntLocNo2;
        logger.debug("sapSiteCode {} and IntLocNo2 {}", siteId, intLocNo2);

        List<String> saleOrgIdsToIgnoreForSiteIdValidation = locationConfig.getSaleOrgIdsToIgnoreForSiteIdValidation();
        if (saleOrgIdsToIgnoreForSiteIdValidation != null && locationConfig.getSaleOrgIdsToIgnoreForSiteIdValidation().contains(salesOrg)) {
            logger.debug("SapSiteCodeIntLocNo2 validation exception for salesOrg {}", salesOrg);
            return true;
        }

        List<String> locationTypeToIgnoreForSiteIdValidation = locationConfig.getLocationTypeToIgnoreForSiteIdValidation();
        if (locationTypeToIgnoreForSiteIdValidation != null && locationConfig.getLocationTypeToIgnoreForSiteIdValidation().contains(locationType)) {
            logger.debug("SapSiteCodeIntLocNo2 validation exception for locationType {}", locationType);
            return true;
        }

        try {
            String zeroPaddedSiteId = String.format("%05d", Integer.parseInt(siteId));
            if (!StringUtils.equals(zeroPaddedSiteId, intLocNo2)) {
                logger.warn("sapSiteCode {} and IntLocNo2 {} are different for the given message", siteId, intLocNo2);
                isSapSiteCodeEqualsIntLocNo2 = false;
                filteredLocationEvents.setSapSiteCode(zeroPaddedSiteId);
                filteredLocationEvents.setLastUpdated(Instant.now());
                filteredLocationEvents.setFilteredReason(SAP_SITE_INTLOC_DIFFERENT);
                filteredLocationEventsList.add(filteredLocationEvents);

            } else {
                isSapSiteCodeEqualsIntLocNo2 = true;
            }
        } catch (NumberFormatException nfe) {
            logger.warn("sapSiteCode {} is invalid for the given message", siteId);
            isSapSiteCodeEqualsIntLocNo2 = false;
        }
        return isSapSiteCodeEqualsIntLocNo2;
    }

    private LocationEnums.FoodType retrievefoodType(final SiteCdf.Site site) {
        if (site.getStoreTypeCode() == null) {
            return null;
        }
        return SiteConstants.storeTypeCodeFoodTypeMap.get(site.getStoreTypeCode().trim());
    }

    private LocationEnums.CHType retrieveCHType(final SiteCdf.Site.SiteTypePriority siteTypePriority) {
        if (siteTypePriority == null || siteTypePriority.getLocationTypeId() == null) {
            return null;
        }
        return SiteConstants.locationTypeIdCHTypeMap.get(siteTypePriority.getLocationTypeId().trim());
    }

    private LocationEnums.LocationType retrieveLocationType(final SiteCdf.Site site) {
        return (site.getLocationType() != null) ? SiteConstants.locationTypeNameMap.get(site.getLocationType().trim()) : null;
    }

    private String retrievePriceList(SiteCdf.Site site) {
        String priceList = null;
        if (CollectionUtils.isNotEmpty(site.getArticleGroupList()) && site.getArticleGroupList().get(0) != null) {
            priceList = site.getArticleGroupList().get(0).getItemPriceListType();
        }
        return priceList;
    }

    private String retrieveCurrencyCode(SiteCdf.Site site) {

        String currencyCode = null;

        if (site.getPos() != null) {
            currencyCode = site.getPos().getPosCurrency();
        }

        return (String) commonUtils.requiredShortFieldConversion(currencyCode, "PosCurrency");
    }

    private String retrieveLanguage(SiteCdf.Site site) {
        String language;
        if (site.getContacts() != null && site.getContacts().getLangKey() != null) {
            try {
                language = m030Service.getTwoCharLangCodeFromOneCharLangKey(site.getContacts().getLangKey());
            } catch (NoSuchElementException e) {
                // in case any unexpected value comes for language in xml setting it as null
                language = null;
            }
        } else {
            // in case language keys is missing in xml setting the default value
            language = "EN";
        }
        return commonUtils.requiredShortFieldConversion(language, "language");
    }

    private Facilities retrieveStoreFacilities(final SiteCdf.Site site) {
        final Facilities facilities = new Facilities();
        facilities.setFoods(Boolean.FALSE);
        facilities.setCH(Boolean.FALSE);
        if (site.getCustomers() != null) {
            for (final SiteCdf.Site.Customer cust : site.getCustomers()) {
                if (SiteConstants.ROLE_Z2.equals(cust.getRole()) && SiteConstants.DEP_ZSIT.equals(cust.getDeptNo())) {
                    facilities.setFoods(true);
                    break;
                }
            }
        }

        if (site.getSiteTypePriority() != null) {
            if (Arrays.asList(SiteConstants.LOCATION_ID).contains(site.getSiteTypePriority().getLocationTypeId())) {
                facilities.setCH(true);
            }
        }

        if (site.getArticleGroupList() == null) {
            return facilities;
        }

        // For each article group, filter out those that have a null deptNo.
        // Otherwise map to the deptNo, get a distinct list of depts and return as array
        final List<String> depts = site.getArticleGroupList().stream().filter(a -> a.getDeptNo() != null).map(SiteCdf.Site.ArticleGroup::getDeptNo).distinct().collect(toList());

        for (final String dept : depts) {
            switch (dept.trim().toUpperCase()) {
                case "ZF01":
                    facilities.setBakery(true);
                    break;
                case "ZF02":
                    facilities.setDeli(true);
                    break;
                case "ZF03":
                    facilities.setPatisserie(true);
                    break;
                case "ZF04":
                    facilities.setCoffeeShop(true);
                    break;
                case "ZF05":
                    facilities.setNewSellingChannel(true);
                    break;
                case "ZF06":
                    facilities.setCustomerOrdering(true);
                    break;
                case "ZF07":
                    facilities.setHotFoodSeating(true);
                    break;
                case "ZF08":
                    facilities.setTillPointSales(true);
                    break;
                default:
                    break;
            }
        }

        return facilities;
    }

    private Instant retrieveLastUpdatedSource(final SiteCdf.Header header) {
        String createdAt = header != null ? header.getCreatedAt() : null;
        return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedTimestamp", Instant.class);
    }

    private String retrieveMessageId(final SiteCdf.Header header) {
        String messageId = header != null ? header.getMessageId() : null;
        return (String) commonUtils.requiredFieldConversion(messageId, "MessageId");
    }


    private String retrieveLocationId(final SiteCdf.Site site) {
        final String intlLocNo2 = site.getIntLocNo2();
        final String intLocNo1 = site.getIntlLocNo1();
        final String intLocNoInd = site.getIntLocNoInd();
        return intLocNo1 + intlLocNo2 + intLocNoInd;
    }

    private LocationStatus retrieveLocationStatus(final SiteCdf.Site site) {
        final LocationStatus locationStatus = new LocationStatus();

        String blockingReason = null;

        if (site.getLayout() != null && site.getLayout().getBlockingReason() != null) {
            blockingReason = site.getLayout().getBlockingReason();
            locationStatus.setBlockFromDate(
                    DateParserUtils.formatDate(site.getLayout().getBlockFromDate()));
            locationStatus.setBlockToDate(
                    DateParserUtils.formatDate(site.getLayout().getBlockToDate()));
        }

        blockingReason = (String) commonUtils.requiredFieldConversion(blockingReason, "BlockingReason");

        locationStatus.setBlockingReason(SiteConstants.blockingReasonMap.get(blockingReason));

        return locationStatus;
    }

    private String retrieveLocationName(final SiteCdf.Site site) {
        String locationName = null;
        if (site.getContacts() != null) {
            locationName = site.getContacts().getSupplierName();
        }
        return (String) commonUtils.requiredFieldConversion(locationName, "SupplierName");
    }

    private String retrieveLocationDesc(final SiteCdf.Site site) {

        String supplierAliasName = null;

        if (site.getContacts() != null) {
            supplierAliasName = site.getContacts().getSupplierAliasName();
        }

        return (String) commonUtils.requiredFieldConversion(supplierAliasName, "SupplierAliasName");
    }

    private boolean isContactsWithTelephoneNumber(final SiteCdf.Site site) {
        return (site.getContacts() != null && !StringUtils.isBlank(site.getContacts().getTelephoneNo()));
    }

    private Telephone retrieveTelephone(final SiteCdf.Site site) {
        if (isContactsWithTelephoneNumber(site)) {
            final Telephone telephone = new Telephone();
            telephone.setPhoneNumber(site.getContacts().getTelephoneNo());
            // For now we default this phone type
            telephone.setPhoneType(LocationEnums.ContactLocationType.OFFICE_PHONE_1.toString());
            return telephone;
        }
        return null;
    }

    private LocationEnums.LocationCategory retrieveCategory(final SiteCdf.Site site) {
        if (site.getSiteCat() != null) {
            if ("A".equalsIgnoreCase(site.getSiteCat())) {
                return LocationEnums.LocationCategory.STORE;
            } else if ("B".equalsIgnoreCase(site.getSiteCat())) {
                return LocationEnums.LocationCategory.DISTRIBUTION_CENTER;
            }
        }
        return LocationEnums.LocationCategory.NOT_DEFINED;
    }

    private LocationEnums.LocationProfile retrieveProfile(final SiteCdf.Site site) {
        if (site.getSiteProfile() != null) {
            if ("Z001".equalsIgnoreCase(site.getSiteProfile())) {
                return LocationEnums.LocationProfile.M_S_STORES;
            } else if ("Z002".equalsIgnoreCase(site.getSiteProfile())) {
                return LocationEnums.LocationProfile.M_S_DISTRIBUTION_CENTRES;
            } else if ("Z003".equalsIgnoreCase(site.getSiteProfile())) {
                return LocationEnums.LocationProfile.PARTNER_STORES;
            } else if ("Z004".equalsIgnoreCase(site.getSiteProfile())) {
                return LocationEnums.LocationProfile.DUMMY_STORES_M_S;
            } else if ("Z005".equalsIgnoreCase(site.getSiteProfile())) {
                return LocationEnums.LocationProfile.DO_NOT_USE;
            } else if ("Z006".equalsIgnoreCase(site.getSiteProfile())) {
                return LocationEnums.LocationProfile.PARTNER_DC;
            } else if ("Z007".equalsIgnoreCase(site.getSiteProfile())) {
                return LocationEnums.LocationProfile.FSV_LOCATIONS;
            }
        }
        return LocationEnums.LocationProfile.NOT_DEFINED;
    }

    private Location.Email retrieveEmail(final SiteCdf.Site site) {
        if (site.getContacts() != null && !StringUtils.isBlank(site.getContacts().getEmailId())) {
            final Location.Email email = new Location.Email();
            email.setEmailAddress(site.getContacts().getEmailId());
            // For now we are defaulting this type
            email.setEmailType(LocationEnums.ContactLocationType.OFFICE_PHONE_1);
            return email;
        }
        return null;
    }

    private Address retrieveAddress(final SiteCdf.Site site) {
        final Address address = new Address();

        String addressLine = null;
        String city = null;
        String country = null;
        String postcode = null;

        if (site.getContacts() != null) {
            if (site.getContacts().getPostalAddress() != null) {
                addressLine = site.getContacts().getPostalAddress().getStreet();
                city = site.getContacts().getPostalAddress().getCity();
                country = site.getContacts().getPostalAddress().getCtryCode();
            }
            postcode = site.getContacts().getCompanyPostalCode();
        }

        address.setAddressLine((String) commonUtils.requiredFieldConversion(addressLine, "Street"));
        address.setCity((String) commonUtils.requiredFieldConversion(city, "City"));
        address.setCountry((String) commonUtils.requiredShortFieldConversion(country, "CtryCode"));
        address.setPostcode((String) commonUtils.requiredFieldConversion(postcode, "CompanyPostalCode"));

        return address;
    }

    private boolean isNotNullCustomer(final SiteCdf.Site.Customer customer) {
        return (customer != null
                && customer.getRole() != null
                && customer.getLastName() != null
                && customer.getDeptNo() != null);
    }

    private String retrieveLegacyShortDesc(final SiteCdf.Site site) {
        if (site.getCustomers() != null) {
            final SiteCdf.Site.Customer customer = site.getCustomers().stream().filter(this::isNotNullCustomer).filter(this::isCustomerWithLastNameToStore).findFirst().orElse(null);
            if (customer != null) {
                if (isValidLegacyShortDescLength(customer.getLastName())) {
                    return customer.getLastName();
                } else {
                    logger.warn("Incompatible length for legacyShortDesc: {}. Should be 2 | 3 chars, ignoring.", customer.getLastName());
                }
            }
        }
        return null;
    }

    private boolean isValidLegacyShortDescLength(final String legacyShortDesc) {
        return (legacyShortDesc.length() == 2 || legacyShortDesc.length() == 3);
    }

    private boolean isCustomerWithLastNameToStore(final SiteCdf.Site.Customer customer) {
        return (customer.getDeptNo().equals(LocationEnums.LegacyValues.LEGACY_DEPT_NO.toString())
                && customer.getRole().equals(LocationEnums.LegacyValues.LEGACY_ROLE.toString()));
    }

    private void validateMessage(final SiteCdf siteCdf) {
        validateHeaderExists(siteCdf);
        validatePayloadExists(siteCdf);
    }

    private void validateHeaderExists(final SiteCdf siteCdf) {
        if (siteCdf.getHeader() == null) {
            throw new IllegalArgumentException("Header is null for I005 message.");
        }
    }

    private void validatePayloadExists(final SiteCdf siteCdf) {

        if (siteCdf.getPayload() == null) {
            throw new IllegalArgumentException("Payload is null for I005 message with header timestamp "
                    + (siteCdf.getHeader() != null ? siteCdf.getHeader().getCreatedAt() : null));
        }
    }

    private String retrieveOperatorId(SiteCdf.Site site) {
        String operatorId = null;
        if (site.getCustomers() != null) {
            for (final SiteCdf.Site.Customer cust : site.getCustomers()) {
                if (cust.getPartners() != null) {
                    for (final SiteCdf.Site.Customer.Partner partner : cust.getPartners()) {
                        if (partner != null) {
                            if (SiteConstants.PARTNERFUNCCODE.equals(partner.getPartnerFuncCode())) {
                                operatorId = partner.getPartnerNo();
                            }

                        }
                    }
                }
            }
        }
        return operatorId;
    }

    private boolean isValidSite(final SiteCdf.Site site) {
        boolean isValid;
        FilteredLocationEvents filteredLocationEvents = new FilteredLocationEvents();
        //"\\d+" matches whether the site is number instead of string
        if (site.getSite() != null && site.getSite().matches("\\d+")) {
            if (site.getIntlLocNo1() == null || site.getIntLocNo2() == null || site.getIntLocNoInd() == null || site.getIntlLocNo1().matches("^0*$")) {
                logger.warn(
                        "Found invalid GLN for the SapSiteCode {}. intlLocNo1 is {} intlLocNo2 is {} intLocNoInd is {}",
                        site.getSite(), site.getIntlLocNo1(), site.getIntLocNo2(), site.getIntLocNoInd());
                filteredLocationEvents.setSapSiteCode(site.getSite());
                filteredLocationEvents.setLastUpdated(Instant.now());
                filteredLocationEvents.setFilteredReason(SAP_SITE_INVALID_GLN);
                filteredLocationEventsList.add(filteredLocationEvents);

                return false;
            } else if (isCheckSumValid(site)) {
                isValid = isSapSiteCodeEqualsIntLocNo2(site.getSite(), site.getIntLocNo2(), site.getSalesOrg(), site.getLocationType(), filteredLocationEvents);
            } else {
                isValid = false;
                filteredLocationEvents.setSapSiteCode(site.getSite());
                filteredLocationEvents.setLastUpdated(Instant.now());
                filteredLocationEvents.setFilteredReason(SAP_SITE_EA13_VALIDATION_FAILED);
                filteredLocationEventsList.add(filteredLocationEvents);

            }
            return isValid;

        } else {
            logger.info("Location not saved due to invalid SapSiteCode {}", site.getSite());
            return false;
        }
    }


    private boolean isCheckSumValid(final SiteCdf.Site site) {
        String checkDigit;
        boolean isCheckSumValid = false;
        try {
            // %05d The given string should be length of 5 if its below 5 then it adds remaining length of zero's to the left
            String validIntLocNo2 = String.format("%05d", Integer.parseInt(site.getIntLocNo2()));
            String glnNumber = site.getIntlLocNo1() + validIntLocNo2;
            checkDigit = EAN13CheckDigit.EAN13_CHECK_DIGIT.calculate(glnNumber);
            if (checkDigit.equals(site.getIntLocNoInd())) {
                isCheckSumValid = true;
                site.setIntLocNo2(validIntLocNo2);
            } else {
                logger.warn("EAN-13 CheckSum validation failed for GLN {} with given check digit {} for the SapSiteCode {}. Expected check digit is - {}", glnNumber, site.getIntLocNoInd(), site.getSite(), checkDigit);
            }

        } catch (CheckDigitException | NumberFormatException e) {
            logger.warn("Error while performing EAN-13 validation with check digit {} for intLocNoc1 {} and intLocNoc2 {}", site.getIntLocNoInd(), site.getIntlLocNo1(), site.getIntLocNo2());
        }

        return isCheckSumValid;
    }

    private List<StockMaintainIndicator> retrieveStockMaintainIndicator(final SiteCdf.Site site) {
        List<StockMaintainIndicator> stockMaintainIndicatorList = null;
        if (!CollectionUtils.isEmpty(site.getCustomers())) {

            stockMaintainIndicatorList = site.getCustomers().stream()
                    .map(this::setStockMaintainIndicator)
                    .collect(Collectors.toList());
        }
        return stockMaintainIndicatorList;
    }

    private StockMaintainIndicator setStockMaintainIndicator(final SiteCdf.Site.Customer customer) {
        StockMaintainIndicator stockMaintainInd = new StockMaintainIndicator();
        stockMaintainInd.setNodeId((String) commonUtils.requiredFieldConversion(customer.getStockMaintainDeptCode(), "StockMaintainDeptCode"));
        stockMaintainInd.setIndicator((customer.getStockMaintainInd() != null && customer.getStockMaintainInd().equalsIgnoreCase("Y")) ? true : false);
        return stockMaintainInd;
    }

    private String retrieveHfssFlag(SiteCdf.Site site) {
        String hfssFlag = null;
        if (site.getHfssFlag() != null) {
            if (StringUtils.equals(site.getHfssFlag(), "X")) {
                hfssFlag = "Y";
            }
        }
        return hfssFlag;

    }

}
