package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.kafka.SiteConstants;
import com.marksandspencer.extractor.domain.persistence.Address;
import com.marksandspencer.extractor.domain.persistence.Facilities;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.domain.persistence.LocationStatus;
import com.marksandspencer.extractor.domain.persistence.Telephone;
import com.marksandspencer.extractor.parser.utils.LatitudeUtils;
import com.marksandspencer.extractor.parser.utils.LongitudeUtils;
import com.marksandspencer.helper.location.DateParserUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.marksandspencer.extractor.domain.persistence.Location.ContactLocationType;
import static com.marksandspencer.extractor.domain.persistence.Location.LegacyValues;
import static com.marksandspencer.extractor.domain.persistence.Location.LocationCategory;
import static com.marksandspencer.extractor.domain.persistence.Location.LocationProfile;

@Component
public class I005Parser {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public List<Location> parse(final SiteCdf siteCdf) {
		final List<Location> locationList = new ArrayList<Location>();
		validateMessage(siteCdf);

		if (siteCdf.getPayload().getSite() != null) {
			for (final SiteCdf.Site site : siteCdf.getPayload().getSite()) {
				if (isValidSite(site) ) {
					final Location location = new Location();

					location.setLocationId(retrieveLocationId(site));
					location.setSapSiteCode(StringUtils.right(site.getIntLocNo2(), 4));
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
					location.setCurrencyCode(
							site.getPos() != null && site.getPos().getPosCurrency() != null
									? site.getPos().getPosCurrency() : null);
					location.setLegacyShortDesc(retrieveLegacyShortDesc(site));
					location.setFacilities(retrieveStoreFacilities(site));
					location.setLastUpdatedTimestamp(retrieveLastUpdatedTimestamp(siteCdf.getHeader()));
					locationList.add(location);
				}
			}
		}
		return locationList;
	}

	private Facilities retrieveStoreFacilities(final SiteCdf.Site site) {
		final Facilities facilities = new Facilities();
		if (site.getArticleGroupList() == null) {
			return facilities;
		}

		// For each article group, filter out those that have a null deptNo.
		// Otherwise map to the deptNo, get a distinct list of depts and return as array
		final List<String> depts = site.getArticleGroupList().stream().filter(a -> a.getDeptNo() != null).map(SiteCdf.Site.ArticleGroup::getDeptNo).distinct().collect(Collectors.toList());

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
		return locationStatus;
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

	private boolean isContactsWithTelephoneNumber(final SiteCdf.Site site) {
		return (site.getContacts() != null && site.getContacts().getTelephoneNo() != null);
	}

	private Telephone retrieveTelephone(final SiteCdf.Site site) {
		if (isContactsWithTelephoneNumber(site)) {
			final Telephone telephone = new Telephone();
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
			final Location.Email email = new Location.Email();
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

	private boolean isNotNullCustomer(final SiteCdf.Site.Customer customer) {
		return (customer != null
				&& customer.getRole() != null
				&& customer.getLastName() != null
				&& customer.getDeptNo() != null);
	}

	private String retrieveLegacyShortDesc(final SiteCdf.Site site) {
		if (site.getCustomer() != null) {
			final SiteCdf.Site.Customer customer = site.getCustomer().stream().filter(this::isNotNullCustomer).filter(this::isCustomerWithLastNameToStore).findFirst().orElse(null);
			if (customer != null) {
				if (isValidLegacyShortDescLength(customer.getLastName())) {
					return customer.getLastName();
				} else {
					logger.info("Incompatible length for legacyShortDesc: " + customer.getLastName() + ". Should be 2 | 3 chars, ignoring.");
				}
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

	private boolean isValidSite(final SiteCdf.Site site) {

		if (site.getIntlLocNo1() == null || site.getIntLocNo2() == null || site.getIntLocNoInd() == null || site.getIntlLocNo1().matches("^0*$")) {
			logger.error(
					"One or more mandatory parameters is missing/invalid in I005 Message. "
							+ " intlLocNo1 is " + site.getIntlLocNo1()
							+ " intlLocNo2 is " + site.getIntLocNo2()
							+ " intLocNoInd is " + site.getIntLocNoInd());
			return false;
		}
		return true;
	}
}
