package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.domain.persistence.LocationEnums;
import com.marksandspencer.extractor.domain.persistence.LocationEnums.CHType;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.extractor.utils.I0005MessageFactory;
import com.marksandspencer.helper.location.DateParserUtils;
import com.marksandspencer.utils.middleware.service.M030Service;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

import static com.marksandspencer.extractor.utils.I0005MessageFactory.buildMockedSiteCdfFacilityTest;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class I005ParserTest {

    @Mock
    private M030Service m030Service;

    private I005Parser parser;

    @Before
    public void setUp() {
        parser = new I005Parser(new CommonUtils(), m030Service);
    }

    @Test
    public void testParserWhenSiteCdfIsValidIsSuccessful() {
        final List<Location> locationList = parser.parse(I0005MessageFactory.buildMockedSiteCdf());
        final Location location = locationList.get(0);
        assertThat(location.getCurrencyCode(), is("EUR"));
        assertThat(location.getLocationId(), is("1234567012349") );
        assertThat(location.getSapSiteCode(), is("0437"));
        assertThat(location.getLocationDescription(), is("SUPPLIER LONG DESC") );
        assertThat(location.getLocationName(), is("SUPPLIER"));
        assertThat(location.getLocationStatus().getBlockingReason(), is("OpenForDelivery"));
        assertThat(location.getLastUpdatedSource().toString(), is(DateParserUtils.formatDateTime(I0005MessageFactory.LAST_UPDATED_SOURCE).toString()));
        assertThat(location.getLegacyShortDesc(), is("042"));
        assertThat(location.getMessageId(), is(I0005MessageFactory.MESSAGE_ID));
    }

    @Test
    public void testParserWhenSiteCdfFacilityIsValidIsSuccessful() {
        final List<Location> locationList = parser.parse(buildMockedSiteCdfFacilityTest());
        final Location location = locationList.get(0);
        assertThat(location.getCurrencyCode(), is("EUR"));
        assertThat(location.getLocationId(), is("1234567012349"));
        assertThat(location.getSapSiteCode(), is("0437"));
        assertThat(location.getLocationDescription(), is("SUPPLIER LONG DESC"));
        assertThat(location.getLocationName(), is("SUPPLIER"));
        assertThat(location.getLocationStatus().getBlockingReason(), is("OpenForDelivery"));
        assertThat(location.getLastUpdatedSource().toString(), is(DateParserUtils.formatDateTime(I0005MessageFactory.LAST_UPDATED_SOURCE).toString()));
        assertThat(location.getFacilities().getTillPointSales(), is(true));
        assertThat(location.getFacilities().getNewSellingChannel(), is(true));
	    assertThat(location.getFacilities().getBakery(), is(false));
        assertThat(location.getFacilities().getFoods(), is(true));
        assertThat(location.getMessageId(), is(I0005MessageFactory.MESSAGE_ID));
    }

    @Test
    public void testParserMultipleSitesSuccess() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        siteMessage.getPayload().getSite().add(I0005MessageFactory.buildMockedSite());
        siteMessage.getPayload().getSite().add(I0005MessageFactory.buildMockedSite());
        siteMessage.getPayload().getSite().add(I0005MessageFactory.buildMockedSite());
        final List<Location> locationList = parser.parse(siteMessage);
        assertEquals(4, locationList.size());
    }

    @Test
    public void testParserTwoSitesParamsSuccess() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        site.setIntlLocNo1("7654321");
        site.setIntLocNo2("04321");
        site.setIntLocNoInd("9");
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertEquals(2, locationList.size());
        assertThat(locationList.get(0).getLocationId(), is("1234567012349") );
        assertThat(locationList.get(1).getLocationId(), is("7654321043219") );
    }

    @Test
    public void testTelephoneIsNotSaved() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        final SiteCdf.Site.Contacts contact = new SiteCdf.Site.Contacts();
        contact.setTelephoneNo(null);
        site.setContacts(contact);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertNull(locationList.get(1).getTelephone());
    }


    @Test
    public void testTelephoneIsSaved() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        final SiteCdf.Site.Contacts contact = new SiteCdf.Site.Contacts();
        contact.setTelephoneNo("0151 472 1200");
        site.setContacts(contact);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertThat(locationList.get(1).getTelephone().getPhoneNumber(), is("0151 472 1200"));
    }

    @Test
    public void testLatitudeIsConverted() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        final String latitude = "003723N";
        site.setSiteLatitude(latitude);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertThat(locationList.get(1).getLatitude(), is("00.37.23.N"));
    }

    @Test
    public void testLongitudeIsConverted() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        final String longitude = "0003723W";
        site.setSiteLongitude(longitude);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertThat(locationList.get(1).getLongitude(), is("000.37.23.W"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldThrowExceptionWhenHeaderIsMissing() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.setHeader(null);
        parser.parse(siteCdf);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParserShouldThrowExceptionWhenPayloadIsMissing() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.setPayload(null);
        parser.parse(siteCdf);
    }

    @Test
    public void testParserShouldNotSaveLocationWhenMandatoryParameterIsMissing() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).setIntlLocNo1(null);
        List<Location> locationList = parser.parse(siteCdf);
        assertEquals("Location should not be added when mandatory parameter is missing" , 0 , locationList.size());
    }

    @Test
    public void testParserShouldNotSaveLocationWhenSiteNumberIsInvalid() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).setIntlLocNo1("0000000");
        siteCdf.getPayload().getSite().get(0).setIntLocNo2("00000");
        siteCdf.getPayload().getSite().get(0).setIntLocNoInd("0");
        List<Location> locationList = parser.parse(siteCdf);
        assertEquals("Location should not be added when site number is invalid" , 0 , locationList.size());
    }

    @Test
    public void testParserShouldSaveSalesOrgDistributionChannelPriceList() throws Exception {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).setSalesOrg("1000");
        siteCdf.getPayload().getSite().get(0).setDistrChannel("01");
        SiteCdf.Site.ArticleGroup articleGroup = new SiteCdf.Site.ArticleGroup();
        articleGroup.setItemPriceListType("41");

        List list = new ArrayList();
        list.add(articleGroup);

        siteCdf.getPayload().getSite().get(0).setArticleGroupList(list);

        List<Location> locationList = parser.parse(siteCdf);
        assertEquals("SalesOrg did not match" , "1000" , locationList.get(0).getSalesOrganisation());
        assertEquals("DistributionChannel did not match" , "01" , locationList.get(0).getDistributionChannel());
        assertEquals("PriceList did not match" , "41" , locationList.get(0).getPriceList());
    }

    @Test
    public void testParserShouldReturnNotDefinedWhenUnexpectedLanguageCodeIsGiven() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).getContacts().setLangKey("?");
        when(m030Service.getTwoCharLangCodeFromOneCharLangKey(anyString())).thenThrow(NoSuchElementException.class);
        List<Location> locationList = parser.parse(siteCdf);
        assertEquals("Language is not defined" , "ND" , locationList.get(0).getLanguage());
    }

    @Test
    public void testParserShouldReturnNullWhenUnexpectedLanguageCodeIsGiven() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        siteCdf.getPayload().getSite().get(0).getContacts().setLangKey(null);
        List<Location> locationList = parser.parse(siteCdf);
        assertEquals("Language set to default" , "EN" , locationList.get(0).getLanguage());
    }

    @Test
    public void testParseWhenHeaderDataisMissing() {
        final List<Location> locationList = parser.parse(I0005MessageFactory.buildMockedSiteCdfWithoutHeaderValues());
        final Location location = locationList.get(0);
        assertThat(location.getMessageId(), is(I0005MessageFactory.NOT_DEFINED_VALUE));
        assertThat(location.getLastUpdatedSource().toString(), is(DateParserUtils.formatDateTime(I0005MessageFactory.NOT_DEFINED_LAST_UPDATED_SOURCE).toString()));

    }

    @Test
    public void testOperatorId() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site.Customer.Partner partner = new SiteCdf.Site.Customer.Partner();
        partner.setPartnerNo("N0100007");
        partner.setPartnerFuncCode("ZO");
        siteCdf.getPayload().getSite().get(0).getCustomers().get(0).setPartners(Collections.singletonList(partner));
        List<Location> locationList = parser.parse(siteCdf);
        assertEquals( 1 , locationList.size(), 0);
        assertEquals("OperatorId validation" , "N0100007" , locationList.get(0).getOperatorId());
    }

    @Test
    public void testOperatorIdNullCheck() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site.Customer.Partner partner = new SiteCdf.Site.Customer.Partner();
        partner.setPartnerNo("N0100007");
        partner.setPartnerFuncCode("AO");
        siteCdf.getPayload().getSite().get(0).getCustomers().get(0).setPartners(Collections.singletonList(partner));
        List<Location> locationList = parser.parse(siteCdf);
        assertEquals( 1 , locationList.size(), 0);
        assertEquals("OperatorId validation" , null, locationList.get(0).getOperatorId());
    }

    @Test
    public void testCHTypeIFtLocationTypeIsNull() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        siteMessage.getPayload().getSite().add(I0005MessageFactory.buildMockedSite());
        siteMessage.getPayload().getSite().get(0).setSiteTypePriority(null);
        assertNull(parser.parse(siteMessage).get(0).getcHType());

        final SiteCdf.Site.SiteTypePriority siteTypePriority = new SiteCdf.Site.SiteTypePriority();
        siteTypePriority.setLocationTypeId(null);
        siteMessage.getPayload().getSite().get(0).setSiteTypePriority(siteTypePriority);
        assertNull(parser.parse(siteMessage).get(0).getcHType());
    }

    @Test
    public void testCHTypeMapping() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        siteMessage.getPayload().getSite().add(I0005MessageFactory.buildMockedSite());
        checkCHTypeMapping(siteMessage, "0001", CHType.THIRD_PARTY_DC);
        checkCHTypeMapping(siteMessage, "0002", CHType.FSV_SUPPLIER);
        checkCHTypeMapping(siteMessage, "0003", CHType.CON_STORE);
        checkCHTypeMapping(siteMessage, "0004", CHType.DIRECT_SUPPLIER);
        checkCHTypeMapping(siteMessage, "0005", CHType.ECOMM_STORE);
        checkCHTypeMapping(siteMessage, "0006", CHType.ECOM_DC);
        checkCHTypeMapping(siteMessage, "0007", CHType.HOLDING_CENTRE);
        checkCHTypeMapping(siteMessage, "0008", CHType.INTERNATIONAL_CM_STORE);
        checkCHTypeMapping(siteMessage, "0009", CHType.INTERNATIONAL_DC);
        checkCHTypeMapping(siteMessage, "0010", CHType.INTERNATIONAL_WHOLESALE_STORE);
        checkCHTypeMapping(siteMessage, "0011", CHType.NATIONAL_DC);
        checkCHTypeMapping(siteMessage, "0012", CHType.OUTLET_DC);
        checkCHTypeMapping(siteMessage, "0013", CHType.OUTLET_STORE);
        checkCHTypeMapping(siteMessage, "0014", CHType.REGIONAL_DC);
        checkCHTypeMapping(siteMessage, "0015", CHType.MAINCHAIN_STORE);
        checkCHTypeMapping(siteMessage, "0016", CHType.INTERNATIONAL_WHOLESALE_ACCOUNT);
        checkCHTypeMapping(siteMessage, "0017", CHType.INTERNATIONAL_CROSSDOCK);
        checkCHTypeMapping(siteMessage, "0018", CHType.PORT);
        checkCHTypeMapping(siteMessage, "0019", CHType.FOODS_SITE);
        checkCHTypeMapping(siteMessage, "0020", CHType.INTERNATIONAL_HUB);
    }

    private void checkCHTypeMapping(final SiteCdf siteMessage, final String locationTypeId, final LocationEnums.CHType chType) {
        siteMessage.getPayload().getSite().get(0).setSiteTypePriority(new SiteCdf.Site.SiteTypePriority());
        siteMessage.getPayload().getSite().get(0).getSiteTypePriority().setLocationTypeId(locationTypeId);
        final List<Location> locationList = parser.parse(siteMessage);
        assertEquals(locationList.get(0).getcHType(), chType);
    }

    @Test
    public void testStockMaintainIndIsSaved() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        final List<SiteCdf.Site.Customer> customers = new ArrayList<>();
        final SiteCdf.Site.Customer customer = new SiteCdf.Site.Customer();
        customer.setStockMaintainDeptCode("F5-F01");
        customer.setStockMaintainInd("Y");
        customers.add(customer);
        site.setCustomers(customers);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertThat(locationList.get(1).getStockMaintainInd().get(0).getNodeId(), is("F5-F01"));
        assertTrue(locationList.get(1).getStockMaintainInd().get(0).isIndicator());
    }

    @Test
    public void testStockMaintainIndShouldReturnNotDefinedAndFalseWhenNullIsGiven() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        final List<SiteCdf.Site.Customer> customers = new ArrayList<>();
        final SiteCdf.Site.Customer customer = new SiteCdf.Site.Customer();
        customer.setStockMaintainDeptCode(null);
        customer.setStockMaintainInd(null);
        customers.add(customer);
        site.setCustomers(customers);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertThat(locationList.get(1).getStockMaintainInd().get(0).getNodeId(), is(I0005MessageFactory.NOT_DEFINED_VALUE));
        assertFalse(locationList.get(1).getStockMaintainInd().get(0).isIndicator());
    }

    @Test
    public void testStockMaintainIndShouldReturnNotDefinedAndFalseWhenEmptyIsGiven() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        final SiteCdf.Site site = I0005MessageFactory.buildMockedSite();
        final List<SiteCdf.Site.Customer> customers = new ArrayList<>();
        final SiteCdf.Site.Customer customer = new SiteCdf.Site.Customer();
        customer.setStockMaintainDeptCode("");
        customer.setStockMaintainInd("");
        customers.add(customer);
        site.setCustomers(customers);
        siteMessage.getPayload().getSite().add(site);

        final List<Location> locationList = parser.parse(siteMessage);
        assertThat(locationList.get(1).getStockMaintainInd().get(0).getNodeId(), is(I0005MessageFactory.NOT_DEFINED_VALUE));
        assertFalse(locationList.get(1).getStockMaintainInd().get(0).isIndicator());
    }

    @Test
    public void testFoodTypeMapping() {
        final SiteCdf siteMessage = I0005MessageFactory.buildMockedSiteCdf();
        siteMessage.getPayload().getSite().add(I0005MessageFactory.buildMockedSite());
        checkFoodTypeMapping(siteMessage, "R", LocationEnums.FoodType.TRADING_STORE);
        checkFoodTypeMapping(siteMessage, "B", LocationEnums.FoodType.CHILLED_AND_AMBIENT_DC);
        checkFoodTypeMapping(siteMessage, "C", LocationEnums.FoodType.NON_TRADING_STORE);
        checkFoodTypeMapping(siteMessage, "S", LocationEnums.FoodType.FROZEN_DC);
        checkFoodTypeMapping(siteMessage, "T", LocationEnums.FoodType.LONG_LIFE_DC);
        checkFoodTypeMapping(siteMessage, "I", LocationEnums.FoodType.EXPORT_DC);
    }

    private void checkFoodTypeMapping(final SiteCdf siteMessage, final String storeTypeCode, final LocationEnums.FoodType foodType) {
        final List<SiteCdf.Site> siteList = new ArrayList<>();
        siteList.add(I0005MessageFactory.buildMockedSite());
        siteMessage.getPayload().setSite(siteList);
        siteMessage.getPayload().getSite().get(0).setStoreTypeCode(storeTypeCode);
        final List<Location> locationList = parser.parse(siteMessage);
        assertEquals(locationList.get(0).getFoodType(), foodType);
    }

    @Test
    public void testFoodType() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        SiteCdf.Site site = new SiteCdf.Site();
        site.setStoreTypeCode("C");
        site.setIntlLocNo1("1234567");
        site.setIntLocNo2("01234");
        site.setIntLocNoInd("9");
        siteCdf.getPayload().setSite(Collections.singletonList(site));
        List<Location> locationList = parser.parse(siteCdf);
        assertEquals( 1 , locationList.size(), 0);
        assertEquals("FoodType validation" , LocationEnums.FoodType.NON_TRADING_STORE, locationList.get(0).getFoodType());
    }

    @Test
    public void testFoodTypeNullCheck() {
        final SiteCdf siteCdf = I0005MessageFactory.buildMockedSiteCdf();
        SiteCdf.Site site = new SiteCdf.Site();
        site.setStoreTypeCode("A");
        site.setIntlLocNo1("1234567");
        site.setIntLocNo2("01234");
        site.setIntLocNoInd("9");
        siteCdf.getPayload().setSite(Collections.singletonList(site));
        List<Location> locationList = parser.parse(siteCdf);
        assertEquals( 1 , locationList.size(), 0);
        assertEquals("FoodType validation" , null, locationList.get(0).getFoodType());
    }

}
