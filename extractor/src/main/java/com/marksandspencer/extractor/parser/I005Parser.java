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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.marksandspencer.extractor.domain.persistence.Location.ContactLocationType;
import static com.marksandspencer.extractor.domain.persistence.Location.LegacyValues;
import static com.marksandspencer.extractor.domain.persistence.Location.LocationCategory;
import static com.marksandspencer.extractor.domain.persistence.Location.LocationProfile;

@Component
public class I005Parser {

	public static final String DECIMAL_POINT = ".";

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
				location.setLocationDescription(retrieveLocationDesc(site));
				location.setLatitude(convertLatitude(site.getSiteLatitude()));
				location.setLongitude(convertLongitude(site.getSiteLongitude()));

				location.setLocationCategory(retrieveCategory(site));

				location.setTelephone(retrieveTelephone(site));

				location.setEmail(retrieveEmail(site));
				location.setAddress(retrieveAddress(site));
				location.setLocationProfile(retrieveProfile(site));
				location.setLocationStatus(retrieveLocationStatus(site));
				location.setCurrencyCode(
						site.getPos() != null && site.getPos().getPosCurrency() != null
								? site.getPos().getPosCurrency() : null);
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
			return site.getContacts().getSupplierName();
		}
		return null;
	}

	private String retrieveLocationDesc(final SiteCdf.Site site) {
		if (site.getContacts() != null) {
			return site.getContacts().getSupplierAliasName();
		}
		return null;
	}

	private String convertLatitude(final String latitude) {
		// example value=003723W, we want to store as DD.MM.SS.X
		if (latitude == null) {
			return null;
		}
		final int length = latitude.length();
		String processed = "";
		final String dd = latitude.substring(0, 2);
		final String mm = latitude.substring(2, 4);
		final String ss = latitude.substring(4, length - 1);
		final String ns = latitude.substring(length - 1, length);
		processed = dd + DECIMAL_POINT + mm + DECIMAL_POINT + ss + DECIMAL_POINT + ns;
		return processed;
	}

	private String convertLongitude(final String longitude) {
		// example value=0003723W, we want to store as DDD.MM.SS.X
		if (longitude == null) {
			return null;
		}
		final int length = longitude.length();
		String processed = "";
		final String ddd = longitude.substring(0, 3);
		final String mm = longitude.substring(3, 5);
		final String ss = longitude.substring(5, length - 1);
		final String ew = longitude.substring(length - 1, length);
		processed = ddd + DECIMAL_POINT + mm + DECIMAL_POINT + ss + DECIMAL_POINT + ew;
		return processed;
	}

	private boolean isContactsWithTelephoneNumber(final SiteCdf.Site site) {
		return (site.getContacts() != null && site.getContacts().getTelephoneNo() != null);
	}

	private Telephone retrieveTelephone(final SiteCdf.Site site) {
		if (isContactsWithTelephoneNumber(site)) {
			Telephone telephone = new Telephone();
			telephone.setPhoneNumber(site.getContacts().getTelephoneNo());
			// For now we default this phone type
			telephone.setPhoneType(ContactLocationType.OFFICE_PHONE_1.toString());
			return telephone;
		}
		return null;
	}

	private LocationCategory retrieveCategory(final SiteCdf.Site site) {
		if (site.getSiteCat() != null) {
			if ("A".equalsIgnoreCase(site.getSiteCat())) {
				return LocationCategory.STORE;
			} else if ("B".equalsIgnoreCase(site.getSiteCat())) {
				return LocationCategory.DISTRIBUTION_CENTER;
			}
		}
		return null;
	}

	private LocationProfile retrieveProfile(final SiteCdf.Site site) {
		if (site.getSiteProfile() != null) {
			if ("Z001".equalsIgnoreCase(site.getSiteProfile())) {
				return LocationProfile.M_S_STORES;
			} else if ("Z002".equalsIgnoreCase(site.getSiteProfile())) {
				return LocationProfile.M_S_DISTRIBUTION_CENTRES;
			} else if ("Z003".equalsIgnoreCase(site.getSiteProfile())) {
				return LocationProfile.PARTNER_STORES;
			} else if ("Z004".equalsIgnoreCase(site.getSiteProfile())) {
				return LocationProfile.DUMMY_STORES_M_S;
			} else if ("Z005".equalsIgnoreCase(site.getSiteProfile())) {
				return LocationProfile.DO_NOT_USE;
			} else if ("Z006".equalsIgnoreCase(site.getSiteProfile())) {
				return LocationProfile.PARTNER_DC;
			} else if ("Z007".equalsIgnoreCase(site.getSiteProfile())) {
				return LocationProfile.FSV_LOCATIONS;
			}
		}
		return null;
	}

	private Location.Email retrieveEmail(final SiteCdf.Site site) {
		if (site.getContacts() != null && site.getContacts().getEmailId() != null) {
			Location.Email email = new Location.Email();
			email.setEmailAddress(site.getContacts().getEmailId());
			// For now we are defaulting this type
			email.setEmailType(ContactLocationType.OFFICE_PHONE_1);
			return email;
		}
		return null;
	}

	private Address retrieveAddress(final SiteCdf.Site site) {
		final Address address = new Address();
		if (site.getContacts() != null) {
			if (site.getContacts().getPostalAddress() != null) {
				address.setAddressLine(site.getContacts().getPostalAddress().getStreet());
				address.setCity(site.getContacts().getPostalAddress().getCity());
				address.setCountry(site.getContacts().getPostalAddress().getCtryCode());
			}
			address.setPostcode(site.getContacts().getCompanyPostalCode());

			return address;
		}
		return null;
	}

	private boolean atLeastOneCustomerNotNull(final SiteCdf.Site site) {
		for (SiteCdf.Site.Customer customer: site.getCustomer()) {
			if (customerIsNotNull(customer)) {
				return true;
			}
		}
		return false;
	}

	private boolean customerIsNotNull(final SiteCdf.Site.Customer customer) {
		return (customer != null
				&& customer.getRole() != null
				&& customer.getLastName() != null
				&& customer.getDeptNo() != null);
	}

	private String retrieveLegacyShortDesc(final SiteCdf.Site site) {
		if (site.getCustomer() != null && atLeastOneCustomerNotNull(site)) {
			//Very clumsy attempt to prevent null pointer exception in filtered statement
			SiteCdf.Site.Customer invalidCustomer = new SiteCdf.Site.Customer();
			invalidCustomer.setLastName("");

			SiteCdf.Site.Customer customer = site.getCustomer().stream().filter(this::customerIsNotNull).filter(this::isCustomerWithLastNameToStore).findFirst().orElse(invalidCustomer);
			if (isValidLegacyShortDescLength(customer.getLastName())) {
				return customer.getLastName();
			} else {
				logger.info("Incompatible length for legacyShortDesc: " + customer.getLastName() + ". Should be 2 | 3 chars, ignoring.");
			}
		}
		return null;
	}

	private boolean isValidLegacyShortDescLength(final String legacyShortDesc) {
		return (legacyShortDesc.length() == 2 || legacyShortDesc.length() == 3);
	}

	private boolean isCustomerWithLastNameToStore(final SiteCdf.Site.Customer customer) {
		return (customer.getDeptNo().equals(LegacyValues.LEGACY_DEPT_NO.toString())
					&& customer.getRole().equals(LegacyValues.LEGACY_ROLE.toString()));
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

		if (site.getIntlLocNo1() == null || site.getIntLocNo2() == null || site.getIntLocNoInd() == null) {
			throw new IllegalArgumentException(
					"One or more mandatory parameters is missing in I005 Message. "
							+ "intlLocNo1 is " + site.getIntlLocNo1()
							+ "intlLocNo2 is " + site.getIntLocNo2()
							+ "intLocNoInd is " + site.getIntLocNoInd());
		}
	}
}
