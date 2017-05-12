package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.LocationService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;


import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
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
		this.mockMvc = MockMvcBuilders.standaloneSetup(locationWebController).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).build();
	}

    @Test
    public void shouldGetLocationListing() throws Exception {
		final Page<LocationListing> listing = LocationFactory.getLocationListPage();
        given(locationServiceMock.getLocationListing(anyString(), anyObject())).willReturn(LocationFactory.getLocationListPage());
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("locationRegistry"))
                .andExpect(model().attributeExists("listing"))
                .andExpect(model().attribute("listing", is(listing)));
    }
}
