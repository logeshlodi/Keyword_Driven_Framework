package com.actionKeywords;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.opera.OperaDriver;
import org.openqa.selenium.support.ui.Select;

import com.executionEngine.Engine;
import com.utilities.ExcelUtilities;

import io.github.bonigarcia.wdm.WebDriverManager;

public class ActionKeywords {

	static WebDriver driver;

	// openBrowser()
	public static void openBrowser() {

		if (ExcelUtilities.DataColumnValue.equalsIgnoreCase("firefox")) {
			driver = new FirefoxDriver();
			driver.manage().window().maximize();
		} else if (ExcelUtilities.DataColumnValue.equalsIgnoreCase("chrome")) {
			driver = new ChromeDriver();
			driver.manage().window().maximize();
		}

		/*
		 * switch (ExcelUtilities.DataColumnValue) { case "chrome":
		 * WebDriverManager.chromedriver().setup(); driver = new ChromeDriver();
		 * driver.manage().window().maximize(); break; case "firefox":
		 * WebDriverManager.firefoxdriver().setup(); driver = new FirefoxDriver();
		 * driver.manage().window().maximize(); break; case "opera":
		 * WebDriverManager.operadriver().setup(); driver = new OperaDriver();
		 * driver.manage().window().maximize(); break; case "edge":
		 * WebDriverManager.edgedriver().setup(); driver = new EdgeDriver();
		 * driver.manage().window().maximize(); break; case "chromium":
		 * WebDriverManager.chromiumdriver().setup(); // driver = new ChromiumDriver();
		 * driver.manage().window().maximize(); break; default:
		 * WebDriverManager.chromedriver().setup(); driver = new ChromeDriver();
		 * driver.manage().window().maximize(); break; }
		 */

	}

	// gotoURL()
	public static void gotoURL() {
		driver.get(ExcelUtilities.DataColumnValue);
	}

	// enterUserName()
	public static void enterUserName() {
		WebElement userName = driver.findElement(Engine.locator);
		userName.sendKeys(ExcelUtilities.DataColumnValue);
	}

	// enterPassword()
	public static void enterPassword() {
		WebElement password = driver.findElement(Engine.locator);
		password.sendKeys(ExcelUtilities.DataColumnValue);
	}

	// click()
	public static void click() {
		WebElement searchButton = driver.findElement(Engine.locator);
		searchButton.click();
	}

	/*
	 * //clickLogin() public static void clickLogin() { WebElement loginButton =
	 * driver.findElement(By.id("btnLogin")); loginButton.click(); }
	 * 
	 * //clickDirectory() public static void clickDirectory() { WebElement directory
	 * = driver.findElement(By.linkText("Directory")); directory.click(); }
	 */

	// selectQALead()
	public static void selectQALead() {
		WebElement dropDown = driver.findElement(Engine.locator);
		Select selectQALead = new Select(dropDown);
		selectQALead.selectByVisibleText(ExcelUtilities.DataColumnValue);
	}

	/*
	 * //clickSearch() public static void clickSearch() { WebElement searchButton =
	 * driver.findElement(By.id("searchBtn")); searchButton.click(); }
	 */

}
