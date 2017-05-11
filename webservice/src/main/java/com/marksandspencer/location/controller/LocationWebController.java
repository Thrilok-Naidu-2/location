package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.LocationForm;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.LocationService;
import org.springframework.data.domain.Pageable;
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
	public ModelAndView getAllLocations(final ModelAndView mv, final Pageable pageable) {
		mv.addObject("listing", locationService.getLocationListing("", pageable));
		mv.addObject("location", new LocationForm());
		mv.setViewName("locationRegistry");
		return mv;
	}

	@RequestMapping(value = "/save", method = RequestMethod.POST)
	public String addLocation(@ModelAttribute(value = "location") final LocationForm locationForm) {
		locationService.addLocation(LocationFactory.createLocation(locationForm));
		return "redirect:/";
	}

	@RequestMapping(value = "/delete/{locationId}", method = RequestMethod.POST)
	public String deleteLocation(@PathVariable final String locationId) {
		locationService.deleteByLocationId(locationId);
		return "redirect:/";
	}
}
