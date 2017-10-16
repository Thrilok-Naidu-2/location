package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.kafka.SiteConstants;
import com.marksandspencer.extractor.domain.persistence.Address;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.domain.persistence.LocationStatus;
import com.marksandspencer.extractor.domain.persistence.Telephone;
import com.marksandspencer.helper.date.LocalDateTimeConverter;
import com.marksandspencer.helper.location.DateParserUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class I005Parser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    Location location;

    private final LocalDateTimeConverter localDateTimeConverter = new LocalDateTimeConverter();

    public List<Location> parse(final SiteCdf siteCdf) {
        final List<Location> locationList = new ArrayList<Location>();
        validateMessage(siteCdf);

        if (siteCdf.getPayload() != null && siteCdf.getPayload().getSite() != null) {
            for (SiteCdf.Site site : siteCdf.getPayload().getSite()) {
                validateSiteIdsExists(site);
                final Location location = new Location();

                location.setLocationId(retrieveLocationId(site));
                location.setSapSiteCode(StringUtils.right(site.getIntLocNo2(), 4));
                final LocalDate closingDate = DateParserUtils.formatDate(site.getClosingDate());
                final LocalDate openingDate = DateParserUtils.formatDate(site.getOpeningDate());
                location.setLocationClosingDate(closingDate);
                location.setLocationOpeningDate(openingDate);
                location.setLocationName(retrieveLocationName(site));
                //Location Description and locationName are same
                location.setLocationDescription(retrieveLocationName(site));
//                location.setLocationClass(site.getStoreClass());
                location.setLatitude(site.getSiteLatitude());
                location.setLongitude(site.getSiteLongitude());

                location.setLocationCategory(retrieveCategory(site));

                location.setTelephone(retrieveTelephone(site));

                location.setEmail(retrieveEmail(site));
                location.setAddress(retrieveAddress(site));
                location.setLocationProfile(retrieveProfile(site));
                location.setLocationStatus(retrieveLocationStatus(site));
                location.setCurrencyCode(
                        site.getPos() != null && site.getPos().getPosCurrency() != null
                                ? site.getPos().getPosCurrency() : null);
//                location.setCustomers(retrieveCustomer(site));
                location.setLegacyShortDesc(retrieveLegacyShortDesc(site));
                location.setLastUpdatedTimestamp(retrieveLastUpdatedTimestamp(siteCdf.getHeader()));
                locationList.add(location);
            }
        }
        return locationList;
    }

    private Instant retrieveLastUpdatedTimestamp(final SiteCdf.Header header) {
        if (header != null) {
            final String createdAt = header.getCreatedAt();
            if (createdAt != null) {
                return DateParserUtils.formatDateTime(createdAt);
            }
        }
        return null;
    }

    private String retrieveLocationId(final SiteCdf.Site site) {
        final String intlLocNo2 = site.getIntLocNo2();
        final String intLocNo1 = site.getIntlLocNo1();
        final String intLocNoInd = site.getIntLocNoInd();
        return intLocNo1 + intlLocNo2 + intLocNoInd;
    }

    private LocationStatus retrieveLocationStatus(final SiteCdf.Site site) {
        final LocationStatus locationStatus = new LocationStatus();
        if (site.getLayout() != null && site.getLayout().getBlockingReason() != null) {
            locationStatus.setBlockingReason(SiteConstants.blockingReasonMap.get(site.getLayout().getBlockingReason()));
            locationStatus.setBlockFromDate(
                    DateParserUtils.formatDate(site.getLayout().getBlockFromDate()));
            locationStatus.setBlockToDate(
                    DateParserUtils.formatDate(site.getLayout().getBlockToDate()));
            return locationStatus;
        }
        return null;
    }

    private String retrieveLocationName(final SiteCdf.Site site) {
        if (site.getContacts() != null) {
            if (site.getContacts().getPartnerName2() != null) {
                return site.getContacts().getPartnerName2();
            } else if (site.getContacts().getSupplierName() != null) {
                return site.getContacts().getSupplierName();
            } else {
                return site.getContacts().getSupplierAliasName();
            }
        }
        return null;
    }

    private Telephone retrieveTelephone(final SiteCdf.Site site) {
        if (site.getContacts() != null) {
            if (site.getContacts().getTelephoneNo() != null) {
                Telephone telephone = new Telephone();
                telephone.setPhoneNumber(site.getContacts().getTelephoneNo());
                telephone.setPhoneType("Office1");
                return telephone;
            }
        }
        return  null;
    }

    private Location.LocationCategory retrieveCategory(final SiteCdf.Site site) {
        if (site.getSiteCat() != null) {
            if ("A".equalsIgnoreCase(site.getSiteCat())) {
                return Location.LocationCategory.STORE;
            } else if ("B".equalsIgnoreCase(site.getSiteCat())) {
                return Location.LocationCategory.DISTRIBUTION_CENTER;
            }
        }
        return  null;
    }

    private Location.LocationProfile retrieveProfile(final SiteCdf.Site site) {
        if (site.getSiteProfile() != null) {
            if ("Z001".equalsIgnoreCase(site.getSiteProfile())) {
                return Location.LocationProfile.M_S_STORES;
            } else if ("Z002".equalsIgnoreCase(site.getSiteProfile())) {
                return Location.LocationProfile.M_S_DISTRIBUTION_CENTRES;
            } else if ("Z003".equalsIgnoreCase(site.getSiteProfile())) {
                return Location.LocationProfile.PARTNER_STORES;
            } else if ("Z004".equalsIgnoreCase(site.getSiteProfile())) {
                return Location.LocationProfile.DUMMY_STORES_M_S;
            } else if ("Z005".equalsIgnoreCase(site.getSiteProfile())) {
                return Location.LocationProfile.DO_NOT_USE;
            } else if ("Z006".equalsIgnoreCase(site.getSiteProfile())) {
                return Location.LocationProfile.PARTNER_DC;
            } else if ("Z007".equalsIgnoreCase(site.getSiteProfile())) {
                return Location.LocationProfile.FSV_LOCATIONS;
            }
        }
        return  null;
    }

    private String retrieveEmail(final SiteCdf.Site site) {
        if (site.getContacts() != null) {
            return site.getContacts().getEmailId();
        }
        return  null;
    }

    private Address retrieveAddress(final SiteCdf.Site site) {
        final Address address = new Address();
        if (site.getContacts() != null) {
            if (site.getContacts().getPostalAddress() != null) {
                address.setAddressLine(site.getContacts().getPostalAddress().getStreet());
                address.setCity(site.getContacts().getPostalAddress().getCity());
                address.setCountry(site.getContacts().getPostalAddress().getCtryName());
            }
            address.setPostcode(site.getContacts().getCompanyPostalCode());

            return address;
        }
        return  null;
    }

    private String retrieveLegacyShortDesc(final SiteCdf.Site site) {
        if (site.getCustomer() != null) {
            for (SiteCdf.Site.Customer customer : site.getCustomer()) {
                if (customer.getRole() != null
                        && customer.getLastName() != null
                        && customer.getDeptNo() != null) {
                    if (isCustomerWithLastNameToStore(site, customer)
                            && isValidLegacyShortDescLength(customer.getLastName())) {
                        return customer.getLastName();
                    } else if (!isValidLegacyShortDescLength(customer.getLastName())) {
                        logger.info("Incompatible length for legacyShortDesc: " + customer.getLastName()
                                + ". Should be 2 | 3 chars, ignoring.");
                    }
                }
            }
        }
        return null;
    }

    private boolean isValidLegacyShortDescLength(final String legacyShortDesc) {
        return (legacyShortDesc.length() == 2 || legacyShortDesc.length() == 3);
    }

    private boolean isCustomerWithLastNameToStore(final SiteCdf.Site site, final SiteCdf.Site.Customer customer) {
        return (customer.getDeptNo().equals("ZSIT")
                && customer.getRole().equals("Z2"));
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

    private void validateSiteIdsExists(final SiteCdf.Site site) {

        if (site.getIntlLocNo1() == null || site.getIntLocNo2() == null || site.getIntLocNoInd() == null ) {
            throw new IllegalArgumentException(
                    "One or more mandatory parameters is missing in I005 Message. "
                            + "intlLocNo1 is " + site.getIntlLocNo1()
                            + "intlLocNo2 is " + site.getIntLocNo2()
                            + "intLocNoInd is " + site.getIntLocNoInd());
        }
    }
}
