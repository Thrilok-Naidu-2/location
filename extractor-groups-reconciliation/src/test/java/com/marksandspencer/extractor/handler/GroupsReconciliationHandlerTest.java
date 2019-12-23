package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.LocationGroupsReconciliation;
import com.marksandspencer.extractor.factory.LocationGroupsReconciliationFactory;
import com.marksandspencer.extractor.repository.GroupsReconciliationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class GroupsReconciliationHandlerTest {

	GroupsReconciliationHandler groupsReconciliationHandler = new GroupsReconciliationHandler();

	private static final List<LocationGroupsReconciliation> RECONCILIATION_LIST = LocationGroupsReconciliationFactory.getClsmas03ReconciledList();

	private final GroupsReconciliationRepository groupsReconciliationRepository = mock(GroupsReconciliationRepository.class);

	@BeforeEach
	public void before() {
		groupsReconciliationHandler.setGroupsReconciliationRepository(groupsReconciliationRepository);
	}

	@Test
	public void testIfReconciledListIsSaved() {
		groupsReconciliationHandler.saveLocationGroupsReconciliation(RECONCILIATION_LIST);
		verify(groupsReconciliationRepository, times(1)).saveAll(RECONCILIATION_LIST);
	}
}
