package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I005Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class I005MessageValidator {

	private final Logger logger = LoggerFactory.getLogger(getClass());

	//TODO common parser functionality
	public void validateMessage(final I005Message i005Message) {
		validateHeaderExists(i005Message);
		validatePayloadExists(i005Message);
	}

	//TODO common parser functionality
	private void validateHeaderExists(final I005Message i005Message) {
		if (i005Message.getHeader() == null) {
			throw new IllegalArgumentException("Header is null for I005 message.");
		}
	}

	//TODO common parser functionality
	private void validatePayloadExists(final I005Message i005Message) {

		if (i005Message.getPayload() == null) {
			throw new IllegalArgumentException("Payload is null for I005 message with header timestamp "
					+ (i005Message.getHeader() != null ? i005Message.getHeader().getCreatedAt() : null));
		}
	}

	//TODO common parser functionality
	public boolean isValidSite(final I005Message.Site site) {

		if (site.getIntlLocNo1() == null || site.getIntLocNo2() == null || site.getIntLocNoInd() == null || site.getIntlLocNo1().matches("^0*$")) {
			logger.error(
					"One or more mandatory parameters is missing/invalid in I005 Message. "
							+ " intlLocNo1 is " + site.getIntlLocNo1()
							+ " intlLocNo2 is " + site.getIntLocNo2()
							+ " intLocNoInd is " + site.getIntLocNoInd());
			return false;
		}
		return true;
	}

}
