package com.demo.tests.dataproviders;

import com.demo.framework.utils.CsvUtils;
import org.testng.annotations.DataProvider;

import java.util.List;
import java.util.Map;

public final class TestDataProvider {

    private TestDataProvider() {
    }

    @DataProvider(name = "validLogins", parallel = true)
    public static Object[][] validLogins() {
        return buildDataProvider("VALID_LOGIN");
    }

    @DataProvider(name = "invalidLogins", parallel = true)
    public static Object[][] invalidLogins() {
        return buildDataProvider("INVALID_LOGIN");
    }

    private static Object[][] buildDataProvider(String scenario) {
        List<Map<String, String>> rows = CsvUtils.readRows("login-data.csv")
                .stream()
                .filter(row -> scenario.equalsIgnoreCase(row.get("scenario")))
                .filter(row -> "Y".equalsIgnoreCase(row.get("runMode")))
                .toList();

        Object[][] data = new Object[rows.size()][1];
        for (int index = 0; index < rows.size(); index++) {
            data[index][0] = rows.get(index);
        }
        return data;
    }
}
