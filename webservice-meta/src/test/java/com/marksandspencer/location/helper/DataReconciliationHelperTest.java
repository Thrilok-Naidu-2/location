package com.marksandspencer.location.helper;

import org.hamcrest.core.IsNull;
import org.junit.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;

public class DataReconciliationHelperTest {

	public static final String TEST_FILE_WITH_TWO_RECORDS = "5012068004376\n5012068004377";

	public static final String TEST_FILE_WITH_TWO_RECORDS_WITH_STRING = "5012068004376\nabcd\n5012068004377";

	public static final String TEXT_PLAIN = "text/plain";

	public static final String LOCATION_ID1 = "5012068004376";

	public static final String LOCATION_ID2 = "5012068004377";

	public static final String LOCATION_ID3 = "5012068004378";

	public static final String LOCATION_ID4 = "5012068004379";

	public static final String LOCATION_ID5 = "5012068004380";

	public static final String LOCATION_ID6 = "5012068004381";

	MockMultipartFile file;

	@Test
	public void shouldGetCSVContents() throws IOException {
		file = new MockMultipartFile("data", "filename.txt", TEXT_PLAIN, TEST_FILE_WITH_TWO_RECORDS.getBytes());

		final List<String> resultList = DataReconciliationHelper.getCSVContents(file);
		assertThat(resultList, IsNull.notNullValue());
		assertThat(resultList.size(), is(2));
		assertThat(resultList.get(0), is(LOCATION_ID1));
		assertThat(resultList.get(1), is(LOCATION_ID2));
	}


	@Test
	public void shouldGetCSVContentsIgnoreString() throws IOException {
		file = new MockMultipartFile("data", "filename.txt", TEXT_PLAIN, TEST_FILE_WITH_TWO_RECORDS_WITH_STRING.getBytes());

		final List<String> resultList = DataReconciliationHelper.getCSVContents(file);
		assertThat(resultList, IsNull.notNullValue());
		assertThat(resultList.size(), is(2));
		assertThat(resultList.get(0), is(LOCATION_ID1));
		assertThat(resultList.get(1), is(LOCATION_ID2));
	}


	@Test
	public void shouldReturnAdditionalRecordsFromLists() throws IOException, ParseException {
		List<String> list1 = new ArrayList<>();
		List<String> list2 = new ArrayList<>();
		List<String> onlyInList1 = new ArrayList<>();
		List<String> onlyInList2 = new ArrayList<>();

		list1.add(LOCATION_ID1);
		list1.add(LOCATION_ID3);
		list1.add(LOCATION_ID4);
		list1.add(LOCATION_ID5);

		list2.add(LOCATION_ID1);
		list2.add(LOCATION_ID3);
		list2.add(LOCATION_ID4);
		list2.add(LOCATION_ID6);
		DataReconciliationHelper.compareSortedLists(list1, list2, onlyInList1, onlyInList2);
		assertThat(onlyInList1.size(), is(1));
		assertThat(onlyInList1.get(0), is(LOCATION_ID5));

		assertThat(onlyInList2.size(), is(1));
		assertThat(onlyInList2.get(0), is(LOCATION_ID6));

	}


	@Test
	public void shouldReturnNoAdditionalRecordsData() throws IOException, ParseException {
		List<String> list1 = new ArrayList<>();
		List<String> list2 = new ArrayList<>();
		List<String> onlyInList1 = new ArrayList<>();
		List<String> onlyInList2 = new ArrayList<>();

		list1.add(LOCATION_ID1);
		list1.add(LOCATION_ID3);
		list1.add(LOCATION_ID4);
		list1.add(LOCATION_ID6);

		list2.add(LOCATION_ID1);
		list2.add(LOCATION_ID3);
		list2.add(LOCATION_ID4);
		list2.add(LOCATION_ID6);
		DataReconciliationHelper.compareSortedLists(list1, list2, onlyInList1, onlyInList2);
		assertThat(onlyInList1.size(), is(0));
		assertThat(onlyInList2.size(), is(0));
	}
}
