package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.RegisteredService;
import com.marksandspencer.location.domain.RegisteredServiceForm;
import com.marksandspencer.location.domain.RegistryServiceListing;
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

import static org.mockito.Matchers.any;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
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
	private LocationWebController regstryWebController;

	private MockMvc mockMvc;

	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		this.mockMvc = MockMvcBuilders.standaloneSetup(regstryWebController).build();
	}

    @Test
    public void shouldGetRegistryListing() throws Exception {
		final ArrayList<RegistryServiceListing> listing = LocationFactory.getLocationList();
        given(locationServiceMock.getLocationsListings()).willReturn(LocationFactory.getLocationList());
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("serviceRegistry"))
                .andExpect(model().attributeExists("listing"))
                .andExpect(model().attribute("listing", is(listing)));
    }

    @Test
    public void shouldAddService() throws Exception {
		final RegisteredServiceForm service = getRegisteredServiceForm();
		final RegisteredService registeredService = LocationFactory.createLocation(service);
        given(locationServiceMock.addLocation(any())).willReturn(registeredService);
        mockMvc.perform(post("/save/").param("name", service.getName())
                .param("description", service.getDescription())
                .param("location", service.getLocation()))
                .andExpect(status().is3xxRedirection());
        verify(locationServiceMock, atLeastOnce()).addLocation(any());
    }

	@Test
	public void shouldDeleteService() throws Exception {
		mockMvc.perform(post("/delete/{name}", "Price-Service"))
				.andExpect(status().is3xxRedirection());
		verify(locationServiceMock, atLeastOnce()).deleteByLocationId("Price-Service");
	}

	private RegisteredServiceForm getRegisteredServiceForm() {
		final RegisteredServiceForm registeredServiceForm = new RegisteredServiceForm();
		registeredServiceForm.setName("price-service");
		registeredServiceForm.setDescription("Price Service");
		registeredServiceForm.setLocation("http://api.marksandspencer.com/location/v1/services/price-service");
		return registeredServiceForm;
	}
}
