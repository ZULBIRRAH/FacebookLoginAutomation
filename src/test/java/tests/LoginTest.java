package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;
import pages.LoginPage;

import io.github.bonigarcia.wdm.WebDriverManager;

public class LoginTest {

    WebDriver driver;
    LoginPage loginPage;

    @BeforeClass
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://www.facebook.com/");
        loginPage = new LoginPage(driver);
    }

    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return new Object[][] {
                {"invaliduser@example.com", "wrongpass", false},  // invalid login
                {"username", "password", true}      // change with valid username and password
        };
    }

    @Test(dataProvider = "loginData")
    public void testLogin(String username, String password, boolean expectedResult) {
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLogin();

        if (!expectedResult) {
            String error = loginPage.getErrorMessage();
            Assert.assertTrue(error.contains("isn't connected to an account")
                            || error.contains("The password you entered is incorrect"),
                    "Expected error message for invalid login");
        } else {
            Assert.assertTrue(loginPage.isLoggedIn(), "Expected login to succeed for valid credentials");
        }

        driver.get("https://www.facebook.com/"); // reset page for next data set
    }

    @AfterClass
    public void tearDown() {
        driver.quit();
    }
}
