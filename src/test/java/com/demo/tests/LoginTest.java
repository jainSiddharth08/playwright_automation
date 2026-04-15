package com.demo.tests;

import com.demo.tests.dataproviders.TestDataProvider;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

public class LoginTest extends BaseTest {

    @Test(
            groups = {"smoke", "regression"},
            dataProvider = "validLogins",
            dataProviderClass = TestDataProvider.class
    )
    public void successfulLoginShouldOpenInventory(Map<String, String> testData) {
        loginPage.open();

        Assert.assertTrue(loginPage.isLoaded(), "Login page should be visible.");

        inventoryPage = loginPage.loginAs(testData.get("username"), testData.get("password"));

        Assert.assertTrue(inventoryPage.isLoaded(), "Inventory page should be loaded after login.");
        Assert.assertEquals(inventoryPage.getTitleText(), testData.get("expectedTitle"));
    }

    @Test(
            groups = {"regression"},
            dataProvider = "invalidLogins",
            dataProviderClass = TestDataProvider.class
    )
    public void invalidLoginShouldShowErrorMessage(Map<String, String> testData) {
        loginPage.open()
                .attemptLogin(testData.get("username"), testData.get("password"));

        Assert.assertEquals(loginPage.getErrorMessage(), testData.get("expectedError"));
    }
}
