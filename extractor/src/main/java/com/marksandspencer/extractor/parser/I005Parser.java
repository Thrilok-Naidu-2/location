package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.kafka.SiteConstants;
import com.marksandspencer.extractor.domain.persistence.Address;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.domain.persistence.LocationStatus;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * Created by c2072347 on 26/04/2017.
 */

@Component
public class I005Parser {

    Location location;

    public Location parse(final SiteCdf siteCdf) {
        location = new Location();
        validate(siteCdf);
        if (siteCdf.getPayload() != null && siteCdf.getPayload().getSite() != null) {
            final SiteCdf.Site site = siteCdf.getPayload().getSite();
            location.setLocationId(retrieveLocationId(site));
            location.setLocationClosingDate(site.getClosingDate());
            location.setLocationOpeningDate(site.getOpeningDate());
            location.setLocationName(retrieveLocationName(site));
            //Location Description and locationName are same
            location.setLocationDescription(retrieveLocationName(site));
            location.setLocationClass(site.getStoreClass());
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
        }
        return location;
    }

    private String retrieveLocationId(final SiteCdf.Site site) {
        final String intlLocNo2 = site.getIntLocNo2();
        return StringUtils.right(intlLocNo2, 4);
    }

    private LocationStatus retrieveLocationStatus(final SiteCdf.Site site) {
        final LocationStatus locationStatus = new LocationStatus();
        if (site.getLayout() != null && site.getLayout().getBlockingReason() != null) {
            locationStatus.setBlockingReason(SiteConstants.blockingReasonMap.get(site.getLayout().getBlockingReason()));
            locationStatus.setBlockFromDate(site.getLayout().getBlockFromDate());
            locationStatus.setBlockToDate(site.getLayout().getBlockToDate());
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

    private String retrieveTelephone(final SiteCdf.Site site) {
        if (site.getContacts() != null) {
            return site.getContacts().getTelephoneNo();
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

    private void validate(final SiteCdf siteCdf) {

        if (siteCdf.getPayload() == null) {
            throw new RuntimeException("Payload is null for I005 message with header timestamp "
                    + (siteCdf.getHeader() != null ? siteCdf.getHeader().getCreatedAt() : null));
        }

        final SiteCdf.Site site = siteCdf.getPayload().getSite();
        //To be uncommented later

//        if (site.getIntlLocNo1() == null ) {
//            throw new RuntimeException(
//                    "The mandatory parameter-intlLocNo1 is missing in I005 Message. "
//                            + "intlLocNo2 is " + site.getIntLocNo2()
//                            + "intLocNoInd is " + site.getIntLocNoInd()
//                            + " Header Timestamp " + (siteCdf.getHeader() != null ? siteCdf.getHeader().getCreatedAt() : null));
//        }

        if (site.getIntLocNo2() == null ) {
            throw new RuntimeException(
                    "The mandatory parameter-intlLocNo2 is missing in I005 Message. "
                            + "intlLocNo1 is " + site.getIntlLocNo1()
                            + "intLocNoInd is " + site.getIntLocNoInd()
                            + " Header Timestamp " + (siteCdf.getHeader() != null ? siteCdf.getHeader().getCreatedAt() : null));
        }

//        if (site.getIntLocNoInd() == null ) {
//            throw new RuntimeException(
//                    "The mandatory parameter-intLocNoInd is missing in I005 Message. "
//                            + "intlLocNo1 is " + site.getIntlLocNo1()
//                            + "intlLocNo2 is " + site.getIntLocNo2()
//                            + " Header Timestamp " + (siteCdf.getHeader() != null ? siteCdf.getHeader().getCreatedAt() : null));
//        }
    }


}
