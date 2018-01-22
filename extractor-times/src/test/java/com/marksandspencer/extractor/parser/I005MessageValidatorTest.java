package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I005Message;
import com.marksandspencer.extractor.domain.kafka.I005Message.Header;
import com.marksandspencer.extractor.domain.kafka.I005Message.Payload;
import com.marksandspencer.extractor.domain.kafka.I005Message.Site;
import com.marksandspencer.extractor.exception.MessageValidationException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_header;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_message;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_payload;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class I005MessageValidatorTest {

	private static final String INTL_LOC_NO_1 = "1000000";

	private static final String INT_LOC_NO_2 = "00439";

	private static final String INT_LOC_NO_IND = "6";

	private static final String MESSAGE_CREATED_AT = "2017-09-18T15:00:41";

	private static final String MESSAGE_ID = "58A21E99F2840C30E10080000A9020E8";

	@Mock
	private Site site;

	private I005MessageValidator i005MessageValidator = new I005MessageValidator();

	@Test
	public void messageIsValidIfHasNoHeaderAndPayload() {

		I005Message message = i005_message(
				header(),
				payload());

		i005MessageValidator.validateMessage(message);
	}

	@Test(expected = MessageValidationException.class)
	public void messageIsInvalidIfHasNoHeader() {

		I005Message message = i005_message(
				null,
				payload());

		i005MessageValidator.validateMessage(message);
	}

	@Test(expected = MessageValidationException.class)
	public void messageIsInvalidIfHasNoPayload() {

		I005Message message = i005_message(
				header(),
				null);

		i005MessageValidator.validateMessage(message);
	}

	@Test
	public void siteIsValidIfHasAllLocationIdPartsWithCorrectValues() {

		locationIds(INTL_LOC_NO_1, INT_LOC_NO_2, INT_LOC_NO_IND);

		boolean validSite = i005MessageValidator.isValidSite(site);

		assertTrue(validSite);
	}

	@Test
	public void siteIsInvalidIfIdPart1IsMissing() {

		locationIds(null, INT_LOC_NO_2, INT_LOC_NO_IND);

		boolean validSite = i005MessageValidator.isValidSite(site);

		assertFalse(validSite);
	}

	@Test
	public void siteIsInvalidIfIdPart2IsMissing() {

		locationIds(INTL_LOC_NO_1, null, INT_LOC_NO_IND);

		boolean validSite = i005MessageValidator.isValidSite(site);

		assertFalse(validSite);
	}

	@Test
	public void siteIsInvalidIfIdPart3IsMissing() {

		locationIds(INTL_LOC_NO_1, INT_LOC_NO_2, null);

		boolean validSite = i005MessageValidator.isValidSite(site);

		assertFalse(validSite);
	}

	@Test
	public void siteIsInvalidIfIdPart1IsAllZeros() {

		locationIds("0", INT_LOC_NO_2, INT_LOC_NO_IND);
		assertFalse(i005MessageValidator.isValidSite(site));

		locationIds("00000000", INT_LOC_NO_2, INT_LOC_NO_IND);
		assertFalse(i005MessageValidator.isValidSite(site));
	}

	private void locationIds(String intlLocNo1, String intLocNo2, String intLocNoInd) {
		when(site.getIntlLocNo1()).thenReturn(intlLocNo1);
		when(site.getIntLocNo2()).thenReturn(intLocNo2);
		when(site.getIntLocNoInd()).thenReturn(intLocNoInd);
	}

	private Header header() {
		return i005_header(MESSAGE_CREATED_AT, MESSAGE_ID);
	}

	private Payload payload() {
		return i005_payload(site);
	}

}