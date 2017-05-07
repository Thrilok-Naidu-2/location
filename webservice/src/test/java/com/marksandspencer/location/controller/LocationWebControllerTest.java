package com.marksandspencer.location.controller;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
}
