package com.marksandspencer.extractor.domain.kafka.location.times;

import com.thoughtworks.xstream.annotations.XStreamAlias;

public class GoodsReceipt {

	@XStreamAlias("Validity")
	private Validity validity;

	public Validity getValidity() {
		return validity;
	}

	public void setValidity(final Validity validity) {
		this.validity = validity;
	}
}
