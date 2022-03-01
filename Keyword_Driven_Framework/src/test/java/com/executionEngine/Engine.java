package com.executionEngine;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.openqa.selenium.By;
import org.openqa.selenium.interactions.Locatable;

import com.actionKeywords.ActionKeywords;
import com.constants.Constants;
import com.utilities.ExcelUtilities;
import com.utilities.Locators;

public class Engine {

	ActionKeywords actionKeywords;
	Method[] methods;
	
	public static String keyword;
	public static By locator;
	
	

	//Also we can use Constructor to avoid initialize the object
	public void getActionKeywords( ) {

		actionKeywords = new ActionKeywords();
		methods = actionKeywords.getClass().getMethods();

	}

	public void executeKeywords() throws Exception {

		for(int i=0; i<methods.length; i++) {
			if(methods[i].getName().equalsIgnoreCase(ExcelUtilities.KeywordColumnValue)) {
				methods[i].invoke(actionKeywords);
				break;
			}
		}
	}

	public void findWebElementsToBeUsed() {

		switch (ExcelUtilities.LocatorName) {
		case Constants.ID:
			locator = Locators.getId(ExcelUtilities.LocatorValue);
			break;
		case Constants.NAME:
			locator = Locators.getName(ExcelUtilities.LocatorValue);
			break;
		case Constants.CLASS_NAME:
			locator = Locators.getClassName(ExcelUtilities.LocatorValue);
			break;
		case Constants.TAGNAME:
			locator = Locators.getTagName(ExcelUtilities.LocatorValue);
			break;
		case Constants.LINK_TEXT:
			locator = Locators.getLinkText(ExcelUtilities.LocatorValue);
			break;
		case Constants.PARTIAL_LINK_TEXT:
			locator = Locators.getPartialLinkText(ExcelUtilities.LocatorValue);
			break;
		case Constants.XPATH:
			locator = Locators.getXpath(ExcelUtilities.LocatorValue);
			break;
		case Constants.CSS_SELECTOR:
			locator = Locators.getCssSelector(ExcelUtilities.LocatorValue);
			break;
		}
	}

	public static void main(String[] args) throws Exception {

		ExcelUtilities utilities = new ExcelUtilities();
		utilities.readExcelFile("src\\test\\resources\\TestDataCore.xlsx");

		Engine engine = new Engine();
		engine.getActionKeywords();

		

		for(int row=1; row<=ExcelUtilities.totalRows ; row++) {

			//keyword = utilities.getlocators_Keyword_Data(row, 3);
			//keyword = utilities.getlocators_Keyword_Data(row, locatorColumn, keywordColumn, dataColumn);

			utilities.getlocators_Keyword_Data(row, Constants.LOCATOR_COLUMN, Constants.KEYWORD_COLUMN, Constants.DATA_COLUMN);

			engine.findWebElementsToBeUsed();
			
			engine.executeKeywords();

			/*
			 * if(keyword.equalsIgnoreCase("openBrowser")) { ActionKeywords.openBrowser();
			 * }else if(keyword.equalsIgnoreCase("gotoURL")) { ActionKeywords.gotoURL();
			 * }else if(keyword.equalsIgnoreCase("enterUserName")) {
			 * ActionKeywords.enterUserName(); }else
			 * if(keyword.equalsIgnoreCase("enterPassword")) {
			 * ActionKeywords.enterPassword(); }else
			 * if(keyword.equalsIgnoreCase("clickLogin")) { ActionKeywords.clickLogin();
			 * }else if(keyword.equalsIgnoreCase("clickDirectory")) {
			 * ActionKeywords.clickDirectory(); }else
			 * if(keyword.equalsIgnoreCase("selectQALead")) { ActionKeywords.selectQALead();
			 * }else if(keyword.equalsIgnoreCase("clickSearch")) {
			 * ActionKeywords.clickSearch(); }
			 */

		}
	}
}
