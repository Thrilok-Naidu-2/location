package com.marksandspencer.dataextract.testdata;


import java.util.List;

import static java.util.Arrays.asList;

public class TestDataFactory {

    public static List<TestData> buildTestDataAsList() {
        TestData testData1 = new TestData("12345601", "1377", "TEST RETAIL PARK" );
        TestData testData2 = new TestData("12345602", "1378", "TEST SIMPLY FOOD" );
        return asList(testData1, testData2);
    }
}
