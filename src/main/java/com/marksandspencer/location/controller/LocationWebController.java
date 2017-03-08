package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.RegisteredServiceForm;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.LocationService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class LocationWebController {

	private final LocationService locationService;

	public LocationWebController(final LocationService locationService) {
		this.locationService = locationService;
	}

	@RequestMapping(value = "/", method = RequestMethod.GET)
	public ModelAndView getAllRegisteredServices(final ModelAndView mv) {
		mv.addObject("listing", locationService.getLocationsListings());
		mv.addObject("service", new RegisteredServiceForm());
		mv.setViewName("serviceRegistry");
		return mv;
	}

	@RequestMapping(value = "/save", method = RequestMethod.POST)
	public String addService(@ModelAttribute(value = "service") final RegisteredServiceForm service) {
		locationService.addLocation(LocationFactory.createLocation(service));
		return "redirect:/";
	}

	@RequestMapping(value = "/delete/{name}", method = RequestMethod.POST)
	public String deleteService(@PathVariable final String name) {
		locationService.deleteByLocationId(name);
		return "redirect:/";
	}
}
