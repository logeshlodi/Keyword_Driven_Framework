package com.utilities;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelUtilities {

	FileInputStream file;
	XSSFWorkbook workBook;
	XSSFSheet sheet;
	XSSFCell cell;
	public static String LocatorColumnValue;
	public static String LocatorName;
	public static String LocatorValue;
	
	public static String KeywordColumnValue;
	public static String DataColumnValue;
	
	public static int totalRows;

	String location = "src\\test\\resources\\TestDataCore.xlsx";

	public void readExcelFile(String location) throws IOException {

		file = new FileInputStream(location);

		workBook = new XSSFWorkbook(file);

		sheet = workBook.getSheet("Login to OrangeHRM");
		
		totalRows = sheet.getLastRowNum();

	}


	public void getlocators_Keyword_Data(int row, int locatorCell, int keywordCell, int dataCell) {

		/*
		 * cell = sheet.getRow(row).getCell(column);
		 * 
		 * String cellValue = cell.getStringCellValue();
		 */
		LocatorColumnValue = sheet.getRow(row).getCell(locatorCell).toString().trim();

		//System.out.println(LocatorColumnValue);

		if(!LocatorColumnValue.contains("NA") ) {

			LocatorName = LocatorColumnValue.split("=")[0].toString().trim();
			LocatorValue = LocatorColumnValue.split("=")[1].toString().trim();
		} else {
			LocatorName = "NA";
			LocatorValue = "NA";
		}

		//System.out.println(LocatorName +" : "+LocatorValue);
		
		KeywordColumnValue = sheet.getRow(row).getCell(keywordCell).toString().trim();
		DataColumnValue = sheet.getRow(row).getCell(dataCell).toString().trim();
		System.out.println(LocatorName +" : "+LocatorValue + " Keyword : "+KeywordColumnValue + " Data : "+DataColumnValue);


	}

}
