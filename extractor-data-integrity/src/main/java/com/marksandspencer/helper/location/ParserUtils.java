package com.marksandspencer.helper.location;

import com.marksandspencer.extractor.domain.kafka.I0882Message;

import java.util.function.Predicate;

/*
 * Utility File to hold all common business methods
 */
public class ParserUtils {

	private static boolean mdHeaderNotEmpty(final I0882Message message) {
		return message.getPayload() != null
				&& message.getPayload().getFranchiseDataSet() != null
				&& message.getPayload().getFranchiseDataSet().getIdoc() != null
				&& message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader() != null;
	}


	public static I0882Message.MdHeader getMdHeaderFromI0882Message(final I0882Message message) {
		if (mdHeaderNotEmpty(message)) {
			return message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader();
		} else {
			return null;
		}
	}

	public static Predicate<I0882Message.MdInterfaceItem> isLocationIdPresent() {
		return mdInterfaceItem -> null != mdInterfaceItem && null != mdInterfaceItem.getLocationCode();
	}

	public static String getMessageIDocNumber(final I0882Message message) {

		if (message.getPayload() != null
				&& message.getPayload().getFranchiseDataSet() != null
				&& message.getPayload().getFranchiseDataSet().getIdoc() != null
				&& message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata() != null
				&& message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata().getDocNum() != null) {
			return message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata().getDocNum();
		}
		return null;
	}

}
