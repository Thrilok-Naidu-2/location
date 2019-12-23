package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.LocationGroupsReconciliation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LocationGroupsReconciliationFactory {

	static List<LocationGroupsReconciliation> reconciliationList;

	public static List<LocationGroupsReconciliation> getClsmas03ReconciledList() {
		reconciliationList = new ArrayList<>();
		reconciliationList.add(createLocationGroupsReconciliation("0000001260978881"));
		reconciliationList.get(0).setiDocType("CLSMAS03");
		reconciliationList.get(0).setGroupNameDescription(Arrays.asList("ZSIR-SSPIreland_7135"));
		return reconciliationList;
	}

	public static List<LocationGroupsReconciliation> getClfmas01ReconciledList() {
		reconciliationList = new ArrayList<>();
		reconciliationList.add(createLocationGroupsReconciliation("0000001972214663"));
		reconciliationList.get(0).setiDocType("CLFMAS01");
		reconciliationList.get(0).setSiteId(Arrays.asList("0000000763"));
		return reconciliationList;
	}


	public static LocationGroupsReconciliation createLocationGroupsReconciliation(String id) {
		LocationGroupsReconciliation locationGroupsReconciliation = new LocationGroupsReconciliation();
		locationGroupsReconciliation.setId(id);

		return locationGroupsReconciliation;

	}
}
