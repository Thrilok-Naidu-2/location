package com.marksandspencer.extractor.domain.kafka.location.times;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamAsAttribute;

public class TimeRange {

	@XStreamAlias("MorningFrom")
	@XStreamAsAttribute
	private String morningFrom;

	@XStreamAlias("Noon")
	@XStreamAsAttribute
	private String noon;

	public String getMorningFrom() {
		return morningFrom;
	}

	public void setMorningFrom(final String morningFrom) {
		this.morningFrom = morningFrom;
	}

	public String getNoon() {
		return noon;
	}

	public void setNoon(final String noon) {
		this.noon = noon;
	}
}
