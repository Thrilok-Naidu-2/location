package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationForm;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.LocationService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;

import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class LocationWebControllerTest {

	@Mock
	private LocationService locationServiceMock;

	@InjectMocks
	private LocationWebController locationWebController;

	private MockMvc mockMvc;

	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		this.mockMvc = MockMvcBuilders.standaloneSetup(locationWebController).build();
	}

    @Test
    public void shouldGetLocationListing() throws Exception {
		final ArrayList<LocationListing> listing = LocationFactory.getLocationList();
        given(locationServiceMock.getLocationListing("", "", "")).willReturn(LocationFactory.getLocationList());
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("locationRegistry"))
                .andExpect(model().attributeExists("listing"))
                .andExpect(model().attribute("listing", is(listing)));
    }

	@Test
    public void shouldAddLocation() throws Exception {
		final LocationForm locationForm = getLocationForm();
		final Location location = LocationFactory.createLocation(locationForm);
        given(locationServiceMock.addLocation(any())).willReturn(location);
        mockMvc.perform(post("/save/").param("locationId", locationForm.getLocationId())
                .param("site", locationForm.getSite())
                .param("storeTypeCode", locationForm.getStoreTypeCode()))
                .andExpect(status().is3xxRedirection());
        verify(locationServiceMock, atLeastOnce()).addLocation(any());
    }

	@Test
	public void shouldDeleteService() throws Exception {
		mockMvc.perform(post("/delete/{locationId}", "8A9B001"))
				.andExpect(status().is3xxRedirection());
		verify(locationServiceMock, atLeastOnce()).deleteByLocationId("8A9B001");
	}

	private LocationForm getLocationForm() {
		final LocationForm locationForm = new LocationForm();
		locationForm.setLocationId("8A9B001");
		locationForm.setSite("Donnington");
		locationForm.setStoreTypeCode("Food - Hall");
		return locationForm;
	}
}
