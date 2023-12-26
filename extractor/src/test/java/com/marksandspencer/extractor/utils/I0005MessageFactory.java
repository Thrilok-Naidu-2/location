package com.marksandspencer.extractor.utils;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.kafka.SiteConstants;
import com.marksandspencer.extractor.domain.persistence.FilteredLocationEvents;
import com.marksandspencer.extractor.domain.persistence.LocationEnums;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;

public class I0005MessageFactory {

    public static final String LAST_UPDATED_SOURCE = "2017-02-17T14:24:13";

    public static final String MESSAGE_ID = "58A21E99F2840C30E10080000A9020E8";

    public static final String NOT_DEFINED_VALUE = "NotDefined";

    public static final String NOT_DEFINED_LAST_UPDATED_SOURCE = "1970-01-01T00:00:00";

    public static final String SAP_SITE_CODE = "0429";

    public static final String SAP_SITE_CODE_1 = "0066";

    public static final String SAP_SITE_NOT_EQUALS_INTL_LOC2 = "sapSiteCode and IntLocNo2 are different for the given message";

    public static final String INVALID_GLN = "Found invalid GLN for the SapSiteCode";

    public static final String EA13_VALIDATION_FAILURE = "EAN-13 CheckSum validation failed";

    public static FilteredLocationEvents buildFilteredLocationEventsForSapSiteCodeNotEqualsIntLocNo2() {
        FilteredLocationEvents filteredLocationEvents = new FilteredLocationEvents();
        filteredLocationEvents.setSapSiteCode(SAP_SITE_CODE);
        filteredLocationEvents.setLastUpdated(Instant.now());
        filteredLocationEvents.setFilteredReason(SAP_SITE_NOT_EQUALS_INTL_LOC2);
        return filteredLocationEvents;

    }

    public static FilteredLocationEvents buildFilteredLocationEventsForInvalidGLN() {
        FilteredLocationEvents filteredLocationEvents = new FilteredLocationEvents();
        filteredLocationEvents.setSapSiteCode(SAP_SITE_CODE);
        filteredLocationEvents.setLastUpdated(Instant.now());
        filteredLocationEvents.setFilteredReason(INVALID_GLN);
        return filteredLocationEvents;

    }

    public static FilteredLocationEvents buildFilteredLocationEventsForInvalidCheckSum() {
        FilteredLocationEvents filteredLocationEvents = new FilteredLocationEvents();
        filteredLocationEvents.setSapSiteCode(SAP_SITE_CODE_1);
        filteredLocationEvents.setLastUpdated(Instant.now());
        filteredLocationEvents.setFilteredReason(EA13_VALIDATION_FAILURE);
        return filteredLocationEvents;

    }

    public static SiteCdf buildMockedSiteCdfFacilityTest() {
        final SiteCdf siteCdf = new SiteCdf();
        final List<SiteCdf.Site> siteList = new ArrayList<>();
        final SiteCdf.Header header = buildMockedHeader();
        siteCdf.setHeader(header);

        final SiteCdf.Payload payload = new SiteCdf.Payload();

        siteList.add(buildMockedSiteFacilityTest());

        payload.setSite(siteList);
        siteCdf.setPayload(payload);
        return siteCdf;
    }


    public static SiteCdf buildMockedSiteCdf() {
        final SiteCdf siteCdf = new SiteCdf();
        final List<SiteCdf.Site> siteList = new ArrayList<>();
        final SiteCdf.Header header = buildMockedHeader();
        siteCdf.setHeader(header);

        final SiteCdf.Payload payload = new SiteCdf.Payload();

        siteList.add(buildMockedSite());

        payload.setSite(siteList);
        siteCdf.setPayload(payload);
        return siteCdf;
    }

    public static SiteCdf buildMockedSiteCdfWithoutHeaderValues() {
        final SiteCdf siteCdf = new SiteCdf();
        final SiteCdf.Header header = buildMockedHeaderWithoutValues();
        siteCdf.setHeader(header);

        final SiteCdf.Payload payload = new SiteCdf.Payload();
        siteCdf.setPayload(payload);

        final List<SiteCdf.Site> siteList = asList(buildMockedSite());
        payload.setSite(siteList);

        return siteCdf;
    }

    public static SiteCdf.Header buildMockedHeader() {
        final SiteCdf.Header header = new SiteCdf.Header();
        header.setCreatedAt(LAST_UPDATED_SOURCE);
        header.setMessageId(MESSAGE_ID);
        return header;
    }

    public static SiteCdf.Header buildMockedHeaderWithoutValues() {
        final SiteCdf.Header header = new SiteCdf.Header();
        header.setCreatedAt(null);
        header.setMessageId(null);
        return header;
    }

    public static SiteCdf.Site buildMockedSiteFacilityTest() {

        final SiteCdf.Site site = createBasicSite();
        final SiteCdf.Site.Customer customer = site.getCustomers().get(0);

        customer.setDeptNo(SiteConstants.DEP_ZSIT);
        customer.setRole(SiteConstants.ROLE_Z2);

        final SiteCdf.Site.ArticleGroup articleGroup = new SiteCdf.Site.ArticleGroup();
        final SiteCdf.Site.ArticleGroup articleGroup2 = new SiteCdf.Site.ArticleGroup();
        articleGroup.setDeptNo("ZF08");
        articleGroup2.setDeptNo("ZF05");
        final List<SiteCdf.Site.ArticleGroup> articleGroupList = new ArrayList<>(2);
        articleGroupList.add(articleGroup);
        articleGroupList.add(articleGroup2);

        site.setArticleGroupList(articleGroupList);

        return site;
    }

    public static SiteCdf.Site buildMockedSite() {
        final SiteCdf.Site site = createBasicSite();

        final SiteCdf.Site.Customer customer = site.getCustomers().get(0);
        customer.setDeptNo(LocationEnums.LegacyValues.LEGACY_DEPT_NO.toString());
        customer.setStockMaintainDeptCode("F5-F01");
        customer.setStockMaintainDeptCode("Y");

        return site;
    }

    private static SiteCdf.Site createBasicSite() {
        final SiteCdf.Site site = new SiteCdf.Site();
        site.setIntlLocNo1("1234567");
        site.setIntLocNo2("01234");
        site.setIntLocNoInd("6");
        site.setSapSiteCode("1234");

        final SiteCdf.Site.SiteTypePriority  siteTypePriority = new SiteCdf.Site.SiteTypePriority();
        siteTypePriority.setLocationTypeId("0001");

        final SiteCdf.Site.Contacts contacts = new SiteCdf.Site.Contacts();
        contacts.setSupplierName("SUPPLIER");
        contacts.setSupplierAliasName("SUPPLIER LONG DESC");
        contacts.setLangKey("E");
        final SiteCdf.Site.Layout layout = new SiteCdf.Site.Layout();
        layout.setBlockingReason("02");
        final SiteCdf.Site.Pos pos = new SiteCdf.Site.Pos();
        pos.setPosCurrency("EUR");

        final SiteCdf.Site.Customer customer = new SiteCdf.Site.Customer();
        customer.setRole(LocationEnums.LegacyValues.LEGACY_ROLE.toString());
        customer.setLastName("042");
        final List<SiteCdf.Site.Customer> customers = new ArrayList<>();

        site.setContacts(contacts);
        site.setLayout(layout);
        site.setPos(pos);
        customers.add(customer);
        site.setCustomers(customers);

        return site;
    }
}
