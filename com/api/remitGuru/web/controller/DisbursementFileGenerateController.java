package com.api.remitGuru.web.controller;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import javax.naming.Context;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFDataFormat;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;

import com.api.remitGuru.component.controller.DisbursementFileGenerateHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;

public class DisbursementFileGenerateController implements WebController {

	Context 		ctx  	= null;
	DisbursementFileGenerateHandler	dfgh 		= null;	

	public void doLookUp() {

		if (dfgh == null) {
			
			try {
				//ctx = getContextObject(this);
				//dfgh = (DisbursementFileGenerateHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				dfgh = HandlerBeanConfig.get(DisbursementFileGenerateHandler.class);
			}
			catch(Throwable t) {
				Logger.log("Exception in doLookUp", "DisbursementFileGenerateController.java", "Controller", t, Logger.ERROR);
			}
		}
	}
	
	public String downloadFile(ArrayList fileGenerateInfo) throws Throwable {
		
		if (dfgh == null) {
			doLookUp();
		}

		return dfgh.downloadFile(fileGenerateInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	
	public HSSFWorkbook downloadFileExcel(ArrayList fileGenerateInfo, ArrayList userSelectedData)
	{
		ArrayList disbursementData = new ArrayList();
		ArrayList data = new ArrayList();
		String fileString = "";
		HSSFWorkbook hwbDwnld = new HSSFWorkbook();

		String bankId = (String)userSelectedData.get(7);
		
		Boolean isNewXls = false;
		
		try
		{
			isNewXls = (Boolean)userSelectedData.get(8);	// remove this line after 01st June, 2014	
		}
		catch(Exception e)
		{
			isNewXls = false;
		}
		
		try
		{
			if(bankId.equalsIgnoreCase("KKBK"))
				disbursementData = getDisbursementExcelFileDataKKBK(fileGenerateInfo);				
			else
				disbursementData = getDisbursementExcelFileData(fileGenerateInfo);
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFileExcel :: getTransferFileData()", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", t, Logger.CRITICAL, (String)fileGenerateInfo.get(1));
		}
		
		try
		{
			if(disbursementData != null && disbursementData.size() > 0)
			{
				if(bankId.equalsIgnoreCase("KKBK"))
					data = getTransactionDebitExcelFileDataKKBK(disbursementData);
				else
					data = getTransactionDebitExcelFileData(disbursementData);

				if (data != null && data.size() > 0)
				{
					if(bankId.equalsIgnoreCase("KKBK"))
						hwbDwnld = writeToFileExcelKKBK(data, userSelectedData);
					else
					{
						if(isNewXls)													// remove this line after 01st June, 2014
							hwbDwnld = writeToFileExcelINDB(data, userSelectedData);	// remove this line after 01st June, 2014
						else															// remove this line after 01st June, 2014
							hwbDwnld = writeToFileExcel(data, userSelectedData);
					}
				}
			}
			else
			{
				Logger.log("No Record Found for fileGenerateInfo : " + fileGenerateInfo, "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", null, Logger.CRITICAL, (String)fileGenerateInfo.get(1));
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFileExcel :: process disbursementData", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", t, Logger.CRITICAL, (String)fileGenerateInfo.get(1));
		}

		disbursementData = null;
		data = null;

		return hwbDwnld;
	}
	
	public HSSFWorkbook writeToFileExcel(ArrayList data, ArrayList userSelectedData)
	{		
		//String eol = System.getProperty("line.separator");
		int arrayLen = data.size();
	
		HSSFWorkbook hwb=new HSSFWorkbook();

		try
		{
			
			HSSFSheet sheet =  hwb.createSheet((String)userSelectedData.get(0)+" Process");
			//set 1st row 1st column selected
			sheet.showInPane((short)0, (short)0);

			int rowStartIndex = 4;
			double sourceAmountTotal	= 0.0;
			double clientRateTotal		= 0.0;
			double cnvrsnRateTotal		= 0.0;
			double grossTotal			= 0.0;
			double serviceTaxTotal		= 0.0;
			double educationCessTotal	= 0.0;
			double totalFXTotal			= 0.0;
			double netAmountTotal		= 0.0;
			double totalFee				= 0.0;

			// Style the cell with borders all around.
			HSSFCellStyle style1 = hwb.createCellStyle();
			HSSFFont font1 = hwb.createFont();

			font1.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
			style1.setFont(font1);
			style1.setBorderBottom(HSSFCellStyle.BORDER_MEDIUM);
			style1.setBottomBorderColor(HSSFColor.BLACK.index);
			style1.setBorderLeft(HSSFCellStyle.BORDER_MEDIUM);
			style1.setLeftBorderColor(HSSFColor.BLACK.index);
			style1.setBorderRight(HSSFCellStyle.BORDER_MEDIUM);
			style1.setRightBorderColor(HSSFColor.BLACK.index);
			style1.setBorderTop(HSSFCellStyle.BORDER_MEDIUM);
			style1.setTopBorderColor(HSSFColor.BLACK.index);
			//style1.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
			//style1.setFillForegroundColor(HSSFColor.GOLD.index); //HSSFColor.WHITE
			//style1.setFillForegroundColor(HSSFColor.WHITE.index); //HSSFColor.WHITE

			// Style the cell with borders all around.
			HSSFCellStyle style2 = hwb.createCellStyle();
			HSSFFont font2 = hwb.createFont();

			font2.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
			style2.setFont(font2);
			style2.setBorderBottom(HSSFCellStyle.BORDER_MEDIUM);
			style2.setBottomBorderColor(HSSFColor.BLACK.index);
			style2.setBorderLeft(HSSFCellStyle.BORDER_MEDIUM);
			style2.setLeftBorderColor(HSSFColor.BLACK.index);
			style2.setBorderRight(HSSFCellStyle.BORDER_MEDIUM);
			style2.setRightBorderColor(HSSFColor.BLACK.index);
			style2.setBorderTop(HSSFCellStyle.BORDER_MEDIUM);
			style2.setTopBorderColor(HSSFColor.BLACK.index);
			style2.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
			style2.setFillForegroundColor(HSSFColor.GOLD.index); //HSSFColor.WHITE
			//style2.setFillForegroundColor(HSSFColor.WHITE.index); //HSSFColor.WHITE
			
			//sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1)); 
			
			ArrayList headerData = new ArrayList();
			headerData	= (ArrayList)data.get(0);			
			String countryCode = (String)headerData.get(0);

			HSSFRow rowhead1=   sheet.createRow(0);
			HSSFCell cell01 = rowhead1.createCell( 0);
			cell01.setCellValue("Name: Remit Guru");//0 
			cell01.setCellStyle(style2);

			HSSFRow rowhead2=   sheet.createRow(1);
			HSSFCell cell02 = rowhead2.createCell( 0);
			cell02.setCellValue("Account : 00013564403125");//0 
			cell02.setCellStyle(style2);

			HSSFRow rowhead3=   sheet.createRow(2);
			HSSFCell cell03 = rowhead3.createCell( 0);
			cell03.setCellValue("Country : "+ (countryCode.equals("GB")?"UK" : countryCode) );//0 
			cell03.setCellStyle(style2);

			ArrayList excelData = new ArrayList();

			excelData.add("Sr No.");	
			excelData.add("Date of Receipt");
			excelData.add("Utilization Date");
			excelData.add("Tracking Number");
			excelData.add("Payment Method");
			excelData.add("Source Currency");
			excelData.add("Source Amount");
			if(countryCode.equals("CA"))
			{
				excelData.add("Fee");
			}
			excelData.add("Payout Currency");
			excelData.add("Client Rate");
			excelData.add("GROSS");
			excelData.add("Service Tax");
			excelData.add("Education Cess");
			excelData.add("Total FX");
			excelData.add("NET AMT");
			excelData.add("Fast Forex No.");
			excelData.add("IBR");
			excelData.add("Bene Bank");
			excelData.add("Bank Branch Name");
			excelData.add("Purpose of Transaction");
			excelData.add("Beneficiary Account");
			excelData.add("IFSC Code");
			excelData.add("Bene Name");
			excelData.add("Beneficiary Address");
			excelData.add("City/Town");
			excelData.add("Postal Code");
			excelData.add("Bene phone");
			excelData.add("Remitter Name");
			excelData.add("Remitter Account No");
			excelData.add("Remitter Address");
			excelData.add("Town/City");
			excelData.add("State");
			excelData.add("Postal Code");
			excelData.add("National Insurance Number / ID Proof");
			excelData.add("Remitter Phone");

			HSSFRow rowhead=   sheet.createRow(rowStartIndex++);
						
			for (int i=0;i< excelData.size();i++ )
			{
				HSSFCell cell0 = rowhead.createCell(i);
				cell0.setCellValue((String)excelData.get(i));//0 
				cell0.setCellStyle(style1);
				sheet.autoSizeColumn(i);
			}
			 // Style the cell with borders all around.
			HSSFCellStyle style = hwb.createCellStyle();
			HSSFFont font = hwb.createFont();

			font.setBoldweight(HSSFFont.BOLDWEIGHT_NORMAL);
			style.setFont(font);
			style.setBorderBottom(HSSFCellStyle.BORDER_THIN);
			style.setBottomBorderColor(HSSFColor.BLACK.index);
			style.setBorderLeft(HSSFCellStyle.BORDER_THIN);
			style.setLeftBorderColor(HSSFColor.BLACK.index);
			style.setBorderRight(HSSFCellStyle.BORDER_THIN);
			style.setRightBorderColor(HSSFColor.BLACK.index);
			style.setBorderTop(HSSFCellStyle.BORDER_THIN);
			style.setTopBorderColor(HSSFColor.BLACK.index);

			for (int i=0;i<data.size();i++)
			{
		
				ArrayList fileData = new ArrayList();
				fileData	= (ArrayList)data.get(i);
				int startCell = 0;
				String statusCode	= (String)fileData.get(34);
				
				/*if (i==0)
				{
					rowStartIndex = 7;
				}*/

				HSSFRow row=   sheet.createRow(rowStartIndex++);

				HSSFCell dataCell00 = row.createCell(startCell++);
				dataCell00.setCellValue(""+(i+1));
				dataCell00.setCellStyle(style);
				
				HSSFCell dataCell0 = row.createCell(startCell++);
				dataCell0.setCellValue((String)fileData.get(1));//Date of Receipt
				dataCell0.setCellStyle(style);
				
				HSSFCell dataCell02 = row.createCell(startCell++);
				dataCell02.setCellValue((String)fileData.get(1));//Booking Date
				dataCell02.setCellStyle(style);

				HSSFCell dataCell1 = row.createCell(startCell++);
				dataCell1.setCellValue((String)fileData.get(36)); //Tracking Number
				dataCell1.setCellStyle(style);
				//HSSFCellUtil.setAlignment(dataCell1, hwb, HSSFCellStyle.ALIGN_RIGHT);

				HSSFCell dataCell2 = row.createCell(startCell++);
				dataCell2.setCellValue((String)fileData.get(3)); //Payment Method
				dataCell2.setCellStyle(style);
								
				HSSFCell dataCell3 = row.createCell(startCell++);
				dataCell3.setCellValue((String)fileData.get(4));//Source Currency
				dataCell3.setCellStyle(style);
				
				double sAmount = Double.parseDouble((String)fileData.get(5));
				sourceAmountTotal = sourceAmountTotal + sAmount;
				
				if (!statusCode.equals("152"))
				{
					double clientRate = Double.parseDouble((String)fileData.get(7));
					clientRateTotal = clientRateTotal + clientRate;		
					double grossAmount = Double.parseDouble((String)fileData.get(8));
					grossTotal = grossTotal + grossAmount;					
					double serviceTax = Double.parseDouble((String)fileData.get(9));
					serviceTaxTotal = serviceTaxTotal + serviceTax;	
					double eduCess = Double.parseDouble((String)fileData.get(10));
					educationCessTotal = educationCessTotal + eduCess;
					double fxAmount = Double.parseDouble((String)fileData.get(11));
					totalFXTotal = totalFXTotal + fxAmount;
					double netAmount = Double.parseDouble((String)fileData.get(12));
					netAmountTotal = netAmountTotal + netAmount;
					//double cnvrsnRate = Double.parseDouble((String)fileData.get(33));
					//cnvrsnRateTotal = cnvrsnRateTotal + cnvrsnRate;

				}

				HSSFCell dataCell4 = row.createCell(startCell++);
				dataCell4.setCellValue((String)fileData.get(5));//Source Amount
				dataCell4.setCellStyle(style);				

				HSSFCell dataCell5 = row.createCell(startCell++);
				dataCell5.setCellValue((String)fileData.get(6));//Payout Currency
				dataCell5.setCellStyle(style);
				
				HSSFCell dataCell6 = row.createCell(startCell++);
				dataCell6.setCellValue((String)fileData.get(7));//Client Rate
				dataCell6.setCellStyle(style);
				
				HSSFCell dataCell77 = row.createCell(startCell++);
				dataCell77.setCellValue((String)fileData.get(8));//GROSS
				dataCell77.setCellStyle(style);

				HSSFCell dataCell8 = row.createCell(startCell++);//Service Tax
				dataCell8.setCellValue((String)fileData.get(9));//8
				dataCell8.setCellStyle(style);
				
				HSSFCell dataCell9 = row.createCell(startCell++);
				dataCell9.setCellValue((String)fileData.get(10));//9 Education Cess
				dataCell9.setCellStyle(style);

				HSSFCell dataCell10 = row.createCell(startCell++);
				dataCell10.setCellValue((String)fileData.get(11));//Total FX
				dataCell10.setCellStyle(style);

				HSSFCell dataCell11 = row.createCell(startCell++);
				dataCell11.setCellValue((String)fileData.get(12));//Net amount
				dataCell11.setCellStyle(style);

				HSSFCell dataCell12 = row.createCell(startCell++);
				dataCell12.setCellValue((String)fileData.get(13));// Fast Forex No
				dataCell12.setCellStyle(style);

				HSSFCell dataCell7 = row.createCell(startCell++);
				dataCell7.setCellValue((String)fileData.get(33));//IBR
				dataCell7.setCellStyle(style);

				HSSFCell dataCell13 = row.createCell(startCell++);
				dataCell13.setCellValue((String)fileData.get(14));//Bene Bank
				dataCell13.setCellStyle(style);

				HSSFCell dataCell14 = row.createCell(startCell++);
				dataCell14.setCellValue((String)fileData.get(15));//15 Bank Branch Name
				dataCell14.setCellStyle(style);

				HSSFCell dataCell15 = row.createCell(startCell++);
				dataCell15.setCellValue((String)fileData.get(16));// 16 Purpose of Transaction
				dataCell15.setCellStyle(style);

				HSSFCell dataCell16 = row.createCell(startCell++);
				dataCell16.setCellValue((String)fileData.get(17));// 17 Beneficiary Account
				dataCell16.setCellStyle(style);

				HSSFCell dataCell17 = row.createCell(startCell++);
				dataCell17.setCellValue((String)fileData.get(18));//17 IFSC Code
				dataCell17.setCellStyle(style);

				HSSFCell dataCell18 = row.createCell(startCell++);
				dataCell18.setCellValue((String)fileData.get(19));//18 Bene Name
				dataCell18.setCellStyle(style);

				HSSFCell dataCell19 = row.createCell(startCell++);
				dataCell19.setCellValue((String)fileData.get(20));//19 Beneficiary Address
				dataCell19.setCellStyle(style);

				HSSFCell dataCell20 = row.createCell(startCell++);
				dataCell20.setCellValue((String)fileData.get(21));//20 City/Town
				dataCell20.setCellStyle(style);

				HSSFCell dataCell21 = row.createCell(startCell++);
				dataCell21.setCellValue((String)fileData.get(22));//21 Postal Code
				dataCell21.setCellStyle(style);

				HSSFCell dataCell22 = row.createCell(startCell++);
				dataCell22.setCellValue((String)fileData.get(23));//22 Bene phone
				dataCell22.setCellStyle(style);

				HSSFCell dataCell23 = row.createCell(startCell++);
				dataCell23.setCellValue((String)fileData.get(24));//23 Remitter Name
				dataCell23.setCellStyle(style);

				HSSFCell dataCell24 = row.createCell(startCell++);
				dataCell24.setCellValue((String)fileData.get(25));//24 Remitter Account No
				dataCell24.setCellStyle(style);

				HSSFCell dataCell25 = row.createCell(startCell++);
				dataCell25.setCellValue((String)fileData.get(26));//25 Remitter Address
				dataCell25.setCellStyle(style);

				HSSFCell dataCell26 = row.createCell(startCell++);
				dataCell26.setCellValue((String)fileData.get(27));//26 Town/City
				dataCell26.setCellStyle(style);

				HSSFCell dataCell27 = row.createCell(startCell++);
				dataCell27.setCellValue((String)fileData.get(28));//27 State
				dataCell27.setCellStyle(style);

				HSSFCell dataCell28 = row.createCell(startCell++);
				dataCell28.setCellValue((String)fileData.get(29));//28 Postal Code
				dataCell28.setCellStyle(style);

				HSSFCell dataCell29 = row.createCell(startCell++);
				dataCell29.setCellValue((String)fileData.get(30));//29 National Insurance Number / ID Proof
				dataCell29.setCellStyle(style);
				
				HSSFCell dataCell30 = row.createCell(startCell++);
				dataCell30.setCellValue((String)fileData.get(31));//30 Remitter Phone
				dataCell30.setCellStyle(style);

				
				if ((i+1)==data.size())
				{
					HSSFRow row1=   sheet.createRow(rowStartIndex);
					
					String display = "";
					DecimalFormat df1 = new DecimalFormat("0");
					DecimalFormat df2 = new DecimalFormat("0.00");
					
					for (int j=0;j<excelData.size();j++ )
					{
						display = "";
						if (((String)excelData.get(j)).equalsIgnoreCase("Date of Receipt"))
							display = "TOTAL";
						else if (((String)excelData.get(j)).equalsIgnoreCase("Source Amount"))
							display =  df2.format(Double.parseDouble(""+sourceAmountTotal));
						else if (((String)excelData.get(j)).equalsIgnoreCase("IBR") && !statusCode.equals("152"))
							display = "";
						else if (((String)excelData.get(j)).equalsIgnoreCase("GROSS") && !statusCode.equals("152"))
							display =  df2.format(Double.parseDouble(""+grossTotal));
						else if (((String)excelData.get(j)).equalsIgnoreCase("Service Tax") && !statusCode.equals("152"))
							display =  df2.format(Double.parseDouble(""+serviceTaxTotal));
						else if (((String)excelData.get(j)).equalsIgnoreCase("Education Cess") && !statusCode.equals("152"))
							display =  df2.format(Double.parseDouble(""+educationCessTotal));
						else if (((String)excelData.get(j)).equalsIgnoreCase("Total FX") && !statusCode.equals("152"))
							display =  df2.format(Double.parseDouble(""+totalFXTotal));
						else if (((String)excelData.get(j)).equalsIgnoreCase("NET AMT") && !statusCode.equals("152"))
							display =  df2.format(Double.parseDouble(""+netAmountTotal));
						else if (((String)excelData.get(j)).equalsIgnoreCase("Fee")) //changes for Fee for Ca
							display =  df2.format(Double.parseDouble(""+totalFee));
						else
							display = "";

						HSSFCell last = row1.createCell(j);
						last.setCellValue(display);//0 
						last.setCellStyle(style1);

						if ( ((String)excelData.get(j)).equalsIgnoreCase("Fast Forex No.") || ((String)excelData.get(j)).equalsIgnoreCase("IBR"))
							sheet.setColumnWidth(j, 4000);
						else if (((String)excelData.get(j)).equalsIgnoreCase("Tracking Number"))
							sheet.setColumnWidth(j, 5000);
						else if (((String)excelData.get(j)).equalsIgnoreCase("Fee"))
							sheet.setColumnWidth(j, 2000);	
						else
							sheet.autoSizeColumn(j);
					}
				}

			}

			sheet.setSelected(true);

		}
		catch ( Exception ex )
		{ 
		  Logger.log("Error in creating FileExcel :: getTransferFileData()", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", ex, Logger.CRITICAL, (String)userSelectedData.get(0));
		}  
/** new sheet **/
		
		try
		{
			
			HSSFSheet sheet =  hwb.createSheet((String)userSelectedData.get(0)+" Hold");

			int rowStartIndex = 4;
			double sourceAmountTotal	= 0.0;
			double clientRateTotal		= 0.0;
			double cnvrsnRateTotal		= 0.0;
			double grossTotal			= 0.0;
			double serviceTaxTotal		= 0.0;
			double educationCessTotal	= 0.0;
			double totalFXTotal			= 0.0;
			double netAmountTotal		= 0.0;
			int avgCount				= 0;

			// Style the cell with borders all around.
			HSSFCellStyle style1 = hwb.createCellStyle();
			HSSFFont font1 = hwb.createFont();

			font1.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
			style1.setFont(font1);
			style1.setBorderBottom(HSSFCellStyle.BORDER_MEDIUM);
			style1.setBottomBorderColor(HSSFColor.BLACK.index);
			style1.setBorderLeft(HSSFCellStyle.BORDER_MEDIUM);
			style1.setLeftBorderColor(HSSFColor.BLACK.index);
			style1.setBorderRight(HSSFCellStyle.BORDER_MEDIUM);
			style1.setRightBorderColor(HSSFColor.BLACK.index);
			style1.setBorderTop(HSSFCellStyle.BORDER_MEDIUM);
			style1.setTopBorderColor(HSSFColor.BLACK.index);

			// Style the cell with borders all around.
			HSSFCellStyle style2 = hwb.createCellStyle();
			HSSFFont font2 = hwb.createFont();

			font2.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
			style2.setFont(font2);
			style2.setBorderBottom(HSSFCellStyle.BORDER_MEDIUM);
			style2.setBottomBorderColor(HSSFColor.BLACK.index);
			style2.setBorderLeft(HSSFCellStyle.BORDER_MEDIUM);
			style2.setLeftBorderColor(HSSFColor.BLACK.index);
			style2.setBorderRight(HSSFCellStyle.BORDER_MEDIUM);
			style2.setRightBorderColor(HSSFColor.BLACK.index);
			style2.setBorderTop(HSSFCellStyle.BORDER_MEDIUM);
			style2.setTopBorderColor(HSSFColor.BLACK.index);
			style2.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
			style2.setFillForegroundColor(HSSFColor.RED.index); //HSSFColor.WHITE
			//style2.setFillForegroundColor(HSSFColor.WHITE.index); //HSSFColor.WHITE
			
			HSSFPalette palette = hwb.getCustomPalette();
			palette.setColorAtIndex(HSSFColor.RED.index, (byte) 254, (byte) 46, (byte) 46);	// red, green, blue (0-255)
			
			//sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1)); 
			
			ArrayList headerData = new ArrayList();
			headerData	= (ArrayList)data.get(0);			
			String countryCode = (String)headerData.get(0);

			HSSFRow rowhead1=   sheet.createRow(0);
			HSSFCell cell01 = rowhead1.createCell( 0);
			cell01.setCellValue("Name: Remit Guru");//0 
			cell01.setCellStyle(style2);

			HSSFRow rowhead2=   sheet.createRow(1);
			HSSFCell cell02 = rowhead2.createCell( 0);
			cell02.setCellValue("Account : 00013564403125");//0 
			cell02.setCellStyle(style2);

			HSSFRow rowhead3=   sheet.createRow(2);
			HSSFCell cell03 = rowhead3.createCell( 0);
			cell03.setCellValue("Country : "+ (countryCode.equals("GB")?"UK" : countryCode) );//0 
			cell03.setCellStyle(style2);

			ArrayList excelData = new ArrayList();

			excelData.add("Sr No.");	
			excelData.add("Date of Receipt");
			excelData.add("Tracking Number");
			excelData.add("Source Currency");
			excelData.add("Source Amount");
			excelData.add("Reason for Hold");//7
			

			HSSFRow rowhead=   sheet.createRow(rowStartIndex++);
						
			for (int i=0;i< excelData.size();i++ )
			{
				HSSFCell cell0 = rowhead.createCell(i);
				cell0.setCellValue((String)excelData.get(i));//0 
				cell0.setCellStyle(style1);
				sheet.autoSizeColumn(i);
			}
			 // Style the cell with borders all around.
			HSSFCellStyle style = hwb.createCellStyle();
			HSSFFont font = hwb.createFont();

			font.setBoldweight(HSSFFont.BOLDWEIGHT_NORMAL);
			style.setFont(font);
			style.setBorderBottom(HSSFCellStyle.BORDER_THIN);
			style.setBottomBorderColor(HSSFColor.BLACK.index);
			style.setBorderLeft(HSSFCellStyle.BORDER_THIN);
			style.setLeftBorderColor(HSSFColor.BLACK.index);
			style.setBorderRight(HSSFCellStyle.BORDER_THIN);
			style.setRightBorderColor(HSSFColor.BLACK.index);
			style.setBorderTop(HSSFCellStyle.BORDER_THIN);
			style.setTopBorderColor(HSSFColor.BLACK.index);

			ArrayList txnData = new ArrayList();
			ArrayList txnInfo = new ArrayList();
			
			try
			{
				txnInfo.add((String)userSelectedData.get(0));	//Group Id
				txnInfo.add((String)userSelectedData.get(1)); //Send Country
				txnInfo.add((String)userSelectedData.get(2)); //Send Currency
				txnInfo.add((String)userSelectedData.get(3)); //Send Mode 
				txnInfo.add((String)userSelectedData.get(4)); //Receive Country
				txnInfo.add((String)userSelectedData.get(5)); //Receive Currency
				txnInfo.add((String)userSelectedData.get(6)); //Txn Status
				txnInfo.add(""); //criteria
				
				TransactionReconciliationController txnReconciliationCntrl = new TransactionReconciliationController();				

				txnData = txnReconciliationCntrl.getTxnRiskDecisionReconMakerRecords(txnInfo);//txnReconciliationCntrl

				Logger.log("txnInfo "+txnInfo.toString()+"\n"+txnData.size(), "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", null, Logger.INFO, (String)userSelectedData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTxnRiskDecisionReconMakerRecords", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", t, Logger.CRITICAL, (String)userSelectedData.get(0));
			}

			int countRgtn = 0;

			if (txnData != null && txnData.size() > 0)
			{
			
				for (int i=0;i<txnData.size();i++)
				{
					String [] temp	= (String [])txnData.get(i);
					
					if((temp[26] == null || temp[26].equals("") || temp[22].equals("U")))
						continue;

					countRgtn++;
					int startCell = 0;
					avgCount++;
					
					HSSFRow row=   sheet.createRow(rowStartIndex++);

					HSSFCell dataCell00 = row.createCell(startCell++);
					dataCell00.setCellValue(""+(countRgtn));
					dataCell00.setCellStyle(style);

					DateFormat df = new SimpleDateFormat("dd MMM yyyy");
					DateFormat df1 = new SimpleDateFormat("dd-MM-yyyy");
					Date thedate = null;
					try 
					{
						 thedate = df.parse(temp[11].split("@")[0]);
					} 
					catch (Exception e)
					{
						Logger.log("Error in parsingDate", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", e, Logger.CRITICAL, (String)userSelectedData.get(0));
					}

					String processingDate1 = df1.format(thedate);

					
					HSSFCell dataCell0 = row.createCell(startCell++);
					dataCell0.setCellValue(processingDate1);//Date of Receipt
					dataCell0.setCellStyle(style);
					
					HSSFCell dataCell1 = row.createCell(startCell++);
					dataCell1.setCellValue((String)userSelectedData.get(0)+temp[0]); //Tracking Number
					dataCell1.setCellStyle(style);
					//HSSFCellUtil.setAlignment(dataCell1, hwb, HSSFCellStyle.ALIGN_RIGHT);
									
					HSSFCell dataCell3 = row.createCell(startCell++);
					dataCell3.setCellValue(temp[9]);//Source Currency
					dataCell3.setCellStyle(style);

					double sAmount = Double.parseDouble(temp[10]);
					sourceAmountTotal = sourceAmountTotal + sAmount;
					

					HSSFCell dataCell4 = row.createCell(startCell++);
					dataCell4.setCellValue(temp[10]);//Source Amount
					dataCell4.setCellStyle(style);				

					HSSFCell dataCell5 = row.createCell(startCell++);
					dataCell5.setCellValue("KYC Pending");//Reason for Hold
					dataCell5.setCellStyle(style);

				}

				if (countRgtn != 0)
				{
					HSSFRow rowLast=   sheet.createRow(rowStartIndex++);
					
					for (int x=0;x< excelData.size();x++ )
					{
						HSSFCell cellLast = rowLast.createCell(x);
						cellLast.setCellValue("");//0 
						cellLast.setCellStyle(style);
						//sheet.autoSizeColumn(i);
					}
				}

			}
			
			if(countRgtn == 0)
			{
				for (int z=0;z< 5;z++ )										 
				{															
					HSSFRow rowLast=   sheet.createRow(rowStartIndex++);
					
					for (int x=0;x< excelData.size();x++ )
					{
						HSSFCell cellLast = rowLast.createCell(x);
						//cellLast.setCellValue("");//0 
						cellLast.setCellValue(x==0 ? ""+(z+1):"");//0		
						cellLast.setCellStyle(style);
						//sheet.autoSizeColumn(i);
					}
				}

			}
			HSSFRow row1=   sheet.createRow(rowStartIndex);

			String display = "";
			DecimalFormat df1 = new DecimalFormat("0");
			DecimalFormat df2 = new DecimalFormat("0.00");
			
			for (int j=0;j<excelData.size();j++ )
			{
				display = "";
				if (((String)excelData.get(j)).equalsIgnoreCase("Date of Receipt"))
					display = "TOTAL";
				else if (((String)excelData.get(j)).equalsIgnoreCase("Source Amount"))
					display =  df2.format(Double.parseDouble(""+sourceAmountTotal));
				else
					display = "";

				HSSFCell last = row1.createCell(j);
				last.setCellValue(display);//0 
				last.setCellStyle(style1);
				
				if (((String)excelData.get(j)).equalsIgnoreCase("Tracking Number"))
					sheet.setColumnWidth(j, 5000);						
				else
					sheet.autoSizeColumn(j);				
			}

			//sheet.setSelected(true);
		}
		catch ( Exception ex )
		{ 
		  Logger.log("Error in creating FileExcel :: getTransferFileData()", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", ex, Logger.CRITICAL, (String)userSelectedData.get(0));
		}  

		return hwb;
	}

	public HSSFWorkbook downloadFileExcelPull(ArrayList fileGenerateInfo, ArrayList userSelectedData)
	{
		ArrayList disbursementData = new ArrayList();
		ArrayList data = new ArrayList();
		String fileString = "";
		HSSFWorkbook hwbDwnld=new HSSFWorkbook();
		
		try
		{
			disbursementData = getDisbursementExcelFileDataPull(fileGenerateInfo, userSelectedData);
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFileExcel :: getTransferFileData()", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", t, Logger.CRITICAL, (String)fileGenerateInfo.get(1));
		}
		
		try
		{
			if(disbursementData!= null && disbursementData.size() >0)
			{
				data = getTransactionDebitExcelFileData(disbursementData);

				if (data!= null && data.size()>0)
					hwbDwnld = writeToFileExcelPull(data, userSelectedData);
			}
			else
			{
				Logger.log("No Record Found for fileGenerateInfo : " + fileGenerateInfo, "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", null, Logger.CRITICAL, (String)fileGenerateInfo.get(1));
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFileExcel :: process disbursementData", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", t, Logger.CRITICAL, (String)fileGenerateInfo.get(1));
		}

		disbursementData = null;
		data = null;

		return hwbDwnld;
	}
	
	public HSSFWorkbook writeToFileExcelPull(ArrayList data, ArrayList userSelectedData)
	{		
		//String eol = System.getProperty("line.separator");
		int arrayLen = data.size();
	
		HSSFWorkbook hwb=new HSSFWorkbook();
		
		ArrayList headerData = new ArrayList();
		headerData	= (ArrayList)data.get(0);			
		String countryCode = (String)headerData.get(0);
		String sendMode = (String)userSelectedData.get(3);
		String statusCode1	= (String)headerData.get(34);
		
		if(countryCode.equals("CA") && sendMode.equals("PAD"))
		{
			try
			{
				HSSFSheet sheet =  hwb.createSheet("Transaction Sheet");
				sheet.showInPane((short)0, (short)0);
				//sheet.autoSizeColumn((short)100);

				int	  rowStartIndex = 7;
				int	   avgCount	= 0;			
				double minCharges = 0;
				double minCharges1 = 0.0;
				double calculateServiceCharge = 0.00;
				double calculateEduCess = 0.00;	

				// Style the cell with borders all around.
				HSSFCellStyle style1 = hwb.createCellStyle();
				HSSFFont font1 = hwb.createFont();

				font1.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
				style1.setFont(font1);
				style1.setWrapText(true);
				style1.setAlignment(HSSFCellStyle.ALIGN_CENTER);
				style1.setBorderBottom(HSSFCellStyle.BORDER_THIN);
				style1.setBottomBorderColor(HSSFColor.BLACK.index);
				style1.setBorderLeft(HSSFCellStyle.BORDER_THIN);
				style1.setLeftBorderColor(HSSFColor.BLACK.index);
				style1.setBorderRight(HSSFCellStyle.BORDER_THIN);
				style1.setRightBorderColor(HSSFColor.BLACK.index);
				style1.setBorderTop(HSSFCellStyle.BORDER_THIN);
				style1.setTopBorderColor(HSSFColor.BLACK.index);
				//style1.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
				//style1.setFillForegroundColor(HSSFColor.GOLD.index); //HSSFColor.WHITE
				//style1.setFillForegroundColor(HSSFColor.WHITE.index); //HSSFColor.WHITE

				// Style the cell with borders all around.
				HSSFCellStyle style2 = hwb.createCellStyle();
				HSSFFont font2 = hwb.createFont();

				font2.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
				style2.setFont(font2);
				style2.setBorderBottom(HSSFCellStyle.BORDER_THIN);
				style2.setBottomBorderColor(HSSFColor.BLACK.index);
				style2.setBorderLeft(HSSFCellStyle.BORDER_THIN);
				style2.setLeftBorderColor(HSSFColor.BLACK.index);
				style2.setBorderRight(HSSFCellStyle.BORDER_THIN);
				style2.setRightBorderColor(HSSFColor.BLACK.index);
				style2.setBorderTop(HSSFCellStyle.BORDER_THIN);
				style2.setTopBorderColor(HSSFColor.BLACK.index);
				style2.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
				style2.setFillForegroundColor(HSSFColor.GOLD.index); //HSSFColor.WHITE
				//style2.setFillForegroundColor(HSSFColor.WHITE.index); //HSSFColor.WHITE
				
				//sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1)); 
				
				/*ArrayList headerData = new ArrayList();
				headerData	= (ArrayList)data.get(0);			
				String countryCode = (String)headerData.get(0);*/

				HSSFCellStyle colorStyle = hwb.createCellStyle();
				colorStyle.setWrapText(true);
				colorStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.00"));
				colorStyle.setBorderTop(HSSFCellStyle.BORDER_THIN);
				colorStyle.setBorderBottom(HSSFCellStyle.BORDER_THIN);			
				colorStyle.setLeftBorderColor(HSSFColor.BLACK.index);
				colorStyle.setBorderRight(HSSFCellStyle.BORDER_THIN);			
				colorStyle.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
				colorStyle.setFillForegroundColor(HSSFColor.RED.index); 
				
				HSSFPalette palette = hwb.getCustomPalette();
				palette.setColorAtIndex(HSSFColor.RED.index, (byte) 254, (byte) 46, (byte) 46);	// red, green, blue (0-255)
				
				HSSFCellStyle colorStyle1 = hwb.createCellStyle();
				colorStyle1.setWrapText(true);
				colorStyle1.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.00"));
				colorStyle1.setBorderTop(HSSFCellStyle.BORDER_THIN);
				colorStyle1.setBorderBottom(HSSFCellStyle.BORDER_THIN);			
				colorStyle1.setLeftBorderColor(HSSFColor.BLACK.index);
				colorStyle1.setBorderRight(HSSFCellStyle.BORDER_THIN);			
				colorStyle1.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
				colorStyle1.setFillForegroundColor(HSSFColor.YELLOW.index);

				HSSFCellStyle colorStyle2 = hwb.createCellStyle();
				colorStyle2.setWrapText(true);
				colorStyle2.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.00"));
				colorStyle2.setBorderTop(HSSFCellStyle.BORDER_THIN);
				colorStyle2.setBorderBottom(HSSFCellStyle.BORDER_THIN);			
				colorStyle2.setLeftBorderColor(HSSFColor.BLACK.index);
				colorStyle2.setBorderRight(HSSFCellStyle.BORDER_THIN);			
				colorStyle2.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
				colorStyle2.setFillForegroundColor(HSSFColor.LIGHT_GREEN.index);

				HSSFCellStyle colorStyle3 = hwb.createCellStyle();
				colorStyle3.setWrapText(true);
				colorStyle3.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.00"));
				colorStyle3.setBorderTop(HSSFCellStyle.BORDER_THIN);
				colorStyle3.setBorderBottom(HSSFCellStyle.BORDER_THIN);			
				colorStyle3.setLeftBorderColor(HSSFColor.BLACK.index);
				colorStyle3.setBorderRight(HSSFCellStyle.BORDER_THIN);			
				colorStyle3.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
				colorStyle3.setFillForegroundColor(HSSFColor.SKY_BLUE.index);

				HSSFRow rowhead1 = sheet.createRow(0);
				HSSFCell cell01 = rowhead1.createCell(0);
				cell01.setCellValue("Name: Remit Guru");//0 
				cell01.setCellStyle(style2);

				HSSFRow rowhead2 = sheet.createRow(1);
				HSSFCell cell02 = rowhead2.createCell(0);
				cell02.setCellValue("Account : 00013564403137");//0 
				cell02.setCellStyle(style2);

				HSSFRow rowhead3 = sheet.createRow(2);
				HSSFCell cell03 = rowhead3.createCell(0);
				cell03.setCellValue("Country : "+ countryCode);//0 
				cell03.setCellStyle(style2);

				ArrayList excelData = new ArrayList();

				excelData.add("Sr No.");	
				excelData.add("Date of Utilization");
				excelData.add("RET Ticket");
				excelData.add("Tracking Number");
				excelData.add("Source Currency");
				excelData.add("transaction wise FC Amount Received");//cell should come in red color
				excelData.add("IBR Rate from IBL Treasry");//cell should come in red color
				excelData.add("INR Gross Amount Received");//cell should come in red color
				excelData.add("Remit Guru FCY Fee");//cell should be in navy blue color
				excelData.add("FC Amount to be paid to the Bene");// cell should be in yellow color 
				excelData.add("FCTT on the overall conversion");//cell should come in red color
				excelData.add("Education Cess tax on on overall conversion");//cell should come in red color
				excelData.add("Client Rate");// cell should be in yellow color 
				excelData.add("INR Payable to client");// cell should be in yellow color 
				excelData.add("FCTT");// cell should be in yellow color 
				excelData.add("Education Cess tax");// cell should be in yellow color 
				excelData.add("INR Paid to the bene after tax deduction");// cell should be in yellow color 
				excelData.add("INR Net Amount left after payment to bene");// cell should be in green color
				excelData.add("Bene Bank");
				excelData.add("Bank Branch Name");
				excelData.add("Purpose of Transaction");
				excelData.add("Beneficiary Account");
				excelData.add("IFSC Code");
				excelData.add("Bene Name");
				excelData.add("Beneficiary Address");
				excelData.add("City/Town");
				excelData.add("Postal Code");
				excelData.add("Bene phone");
				excelData.add("Remitter Name");
				excelData.add("Remitter Account No");
				excelData.add("Remitter Address");
				excelData.add("Town/City");
				excelData.add("State");
				excelData.add("Postal Code");
				excelData.add("ID Proof");
				excelData.add("Remitter Phone");

				HSSFRow rowhead	 =  sheet.createRow(rowStartIndex++);
				int firstRowIndex  =  rowStartIndex + 1;
				rowhead.setHeightInPoints(25.25f);  
						
				for(int i=0;i< excelData.size();i++ )
				{
					HSSFCell cell0 = rowhead.createCell(i);
					cell0.setCellValue((String)excelData.get(i));//0 
					if(((String)excelData.get(i)).equalsIgnoreCase("transaction wise FC Amount Received"))
						cell0.setCellStyle(colorStyle);
					else if(((String)excelData.get(i)).equalsIgnoreCase("IBR Rate from IBL Treasry") && !statusCode1.equals("152")  && !statusCode1.equals("122"))
						cell0.setCellStyle(colorStyle);
					else if(((String)excelData.get(i)).equalsIgnoreCase("INR Gross Amount Received") && !statusCode1.equals("152")  && !statusCode1.equals("122"))
						cell0.setCellStyle(colorStyle);
					else if(((String)excelData.get(i)).equalsIgnoreCase("Remit Guru FCY Fee"))
						cell0.setCellStyle(colorStyle3);
					else if(((String)excelData.get(i)).equalsIgnoreCase("FC Amount to be paid to the Bene") && !statusCode1.equals("152") && !statusCode1.equals("122"))
						cell0.setCellStyle(colorStyle1);
					else if(((String)excelData.get(i)).equalsIgnoreCase("FCTT on the overall conversion") && !statusCode1.equals("152") && !statusCode1.equals("122"))
						cell0.setCellStyle(colorStyle);
					else if(((String)excelData.get(i)).equalsIgnoreCase("Education Cess tax on on overall conversion") && !statusCode1.equals("152") && !statusCode1.equals("122"))
						cell0.setCellStyle(colorStyle);
					else if(((String)excelData.get(i)).equalsIgnoreCase("Client Rate") && !statusCode1.equals("152") && !statusCode1.equals("122"))
						cell0.setCellStyle(colorStyle1);
					else if(((String)excelData.get(i)).equalsIgnoreCase("INR Payable to client") && !statusCode1.equals("152") && !statusCode1.equals("122"))
						cell0.setCellStyle(colorStyle1);
					else if(((String)excelData.get(i)).equalsIgnoreCase("FCTT") && !statusCode1.equals("152") && !statusCode1.equals("122"))
						cell0.setCellStyle(colorStyle1);
					else if(((String)excelData.get(i)).equalsIgnoreCase("Education Cess tax") && !statusCode1.equals("152") && !statusCode1.equals("122"))
						cell0.setCellStyle(colorStyle1);
					else if(((String)excelData.get(i)).equalsIgnoreCase("INR Paid to the bene after tax deduction") && !statusCode1.equals("152")  && !statusCode1.equals("122"))
						cell0.setCellStyle(colorStyle1);
					else if(((String)excelData.get(i)).equalsIgnoreCase("INR Net Amount left after payment to bene") && !statusCode1.equals("152")  && !statusCode1.equals("122"))
						cell0.setCellStyle(colorStyle2);
					else
						cell0.setCellStyle(style1);
						//sheet.setColumnWidth(i, 5000);	
				}
				// Style the cell with borders all around.
				HSSFCellStyle style = hwb.createCellStyle();
				HSSFFont font = hwb.createFont();

				font.setBoldweight(HSSFFont.BOLDWEIGHT_NORMAL);
				style.setFont(font);
				style.setBorderBottom(HSSFCellStyle.BORDER_THIN);
				style.setBottomBorderColor(HSSFColor.BLACK.index);
				style.setBorderLeft(HSSFCellStyle.BORDER_THIN);
				style.setLeftBorderColor(HSSFColor.BLACK.index);
				style.setBorderRight(HSSFCellStyle.BORDER_THIN);
				style.setRightBorderColor(HSSFColor.BLACK.index);
				style.setBorderTop(HSSFCellStyle.BORDER_THIN);
				style.setTopBorderColor(HSSFColor.BLACK.index);

				HSSFCellStyle cs = hwb.createCellStyle();
				HSSFDataFormat dfc = hwb.createDataFormat();
				cs.setDataFormat(dfc.getFormat("0"));

				HSSFCellStyle cs1 = hwb.createCellStyle();
				HSSFDataFormat dfc1 = hwb.createDataFormat();
				cs1.setDataFormat(dfc1.getFormat("0.00"));

				for(int i=0;i<data.size();i++)
				{
					ArrayList fileData = new ArrayList();
					fileData	= (ArrayList)data.get(i);
					int startCell = 0;
					DecimalFormat df = new DecimalFormat("0.00");
					avgCount++;
					String statusCode	= (String)fileData.get(34);
					
					/*if (i==0)
					{
						rowStartIndex = 7;
					}*/

					HSSFRow row=   sheet.createRow(rowStartIndex++);

					HSSFCell dataCell00 = row.createCell(startCell++);
					dataCell00.setCellValue(""+(i+1));//Sr No.
					dataCell00.setCellStyle(style);
					
					HSSFCell dataCell1 = row.createCell(startCell++);
					dataCell1.setCellValue((String)fileData.get(1));//Date of Utilization
					dataCell1.setCellStyle(style);
					
					HSSFCell dataCell2 = row.createCell(startCell++);
					dataCell2.setCellValue((((String)fileData.get(13)).equals("") || ((String)fileData.get(13)).equals("0")) ? "" : (String)fileData.get(13));//RET Ticket
					dataCell2.setCellStyle(style);

					HSSFCell dataCell3 = row.createCell(startCell++);
					dataCell3.setCellValue("RG"+(String)fileData.get(2)); //Tracking Number
					dataCell3.setCellStyle(style);
					//HSSFCellUtil.setAlignment(dataCell1, hwb, HSSFCellStyle.ALIGN_RIGHT);

					HSSFCell dataCell4 = row.createCell(startCell++);
					dataCell4.setCellValue((String)fileData.get(4));//Source Currency
					dataCell4.setCellStyle(style);
					
					HSSFCell dataCell5 = row.createCell((short)startCell++);
					dataCell5.setCellValue(Double.parseDouble((String)fileData.get(5)));//txn FC amount
					dataCell5.setCellStyle(colorStyle);
					
					/*calculation for FCTT and EDU Tax starts here*/
	/*
					double txnFCAmount = Double.parseDouble((String)fileData.get(5));
					if(txnFCAmount >100000)
					{
						minCharges = 120;
						minCharges1 = 0.06;
						txnFCAmount  = txnFCAmount - 100000;
					}
					else
					{
						minCharges = 30;
						minCharges1 = 0.12;
					}				
					double calculateCurrentCharge = (txnFCAmount) * (minCharges1/100);	
							
					if(calculateCurrentCharge<30)
					{
						calculateServiceCharge = 30;
					}
					else
					{
						calculateServiceCharge = Math.round(minCharges + calculateCurrentCharge);
					}
					calculateEduCess = Math.round((calculateServiceCharge) * 3/100);
	*/
					/*calcualation for FCTT and EDU Tax ends here*/
					
					int status = Integer.parseInt(statusCode);

					if(status >= 201)
					{
						HSSFCell dataCell6 = row.createCell(startCell++);
						dataCell6.setCellValue(((String)fileData.get(33)).equals("") ? Double.parseDouble("0") : Double.parseDouble((String)fileData.get(33)));//IBR Rate
						dataCell6.setCellStyle(colorStyle);

						HSSFCell dataCell7 = row.createCell(startCell++);
						dataCell7.setCellFormula("ROUND(F" + (dataCell5.getRowIndex()+1) + "*G" + (dataCell6.getRowIndex()+1) + ",0)");	// INR gross
						dataCell7.setCellStyle(colorStyle);
						
						try
						{
							calculateServiceCharge = 0.00;
							calculateEduCess = 0.00;
							Double destAmt = Double.parseDouble((String)fileData.get(5)) * Double.parseDouble((String)fileData.get(33));
						
							BigDecimal bigDestAmt = new BigDecimal("" + destAmt);
							Logger.log("bigDestAmt : "+bigDestAmt, "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", null, Logger.INFO, (String)userSelectedData.get(0));
							
							ArrayList<String[]> taxList = calculateServiceTax((String)userSelectedData.get(0), (String)userSelectedData.get(1), (String)userSelectedData.get(2), (String)userSelectedData.get(4), (String)userSelectedData.get(5), ""+bigDestAmt);

							if(taxList != null && taxList.size() > 0)
							{
								calculateServiceCharge = Math.round(Double.parseDouble("" + taxList.get(0)[0]));
								calculateEduCess = Math.round(Double.parseDouble("" + taxList.get(0)[1]));
							}
						}
						catch(Throwable t)
						{
							calculateServiceCharge = 0.00;
							calculateEduCess = 0.00;
							Logger.log("Error in calculateServiceTax", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", t, Logger.CRITICAL, (String)userSelectedData.get(0));
						}

						HSSFCell dataCell8 = row.createCell(startCell++);
						dataCell8.setCellValue(Double.parseDouble((String)fileData.get(35)));// FCY fee
						dataCell8.setCellStyle(colorStyle3);

						HSSFCell dataCell9 = row.createCell(startCell++);
						dataCell9.setCellFormula("F" + (dataCell5.getRowIndex()+1) + "-I" + (dataCell8.getRowIndex()+1) );	// FC amt to be paid
						dataCell9.setCellStyle(colorStyle1);

						HSSFCell dataCell10 = row.createCell(startCell++);
						dataCell10.setCellValue(calculateServiceCharge);// FCTT
						dataCell10.setCellStyle(colorStyle);

						HSSFCell dataCell11 = row.createCell(startCell++);
						dataCell11.setCellValue(calculateEduCess);// Edu tax
						dataCell11.setCellStyle(colorStyle);

						HSSFCell dataCell12 = row.createCell(startCell++);
						dataCell12.setCellValue(Double.parseDouble(""+(String)fileData.get(7)));// Client rate
						dataCell12.setCellStyle(colorStyle1);

						HSSFCell dataCell13 = row.createCell(startCell++);
						dataCell13.setCellFormula("ROUND(J" + (dataCell9.getRowIndex()+1) + "*M" + (dataCell12.getRowIndex()+1) + ",0)");// INR payable client
						dataCell13.setCellStyle(colorStyle1);

						HSSFCell dataCell14 = row.createCell(startCell++);
						dataCell14.setCellValue(Math.round(Double.parseDouble(""+(String)fileData.get(9))));// FCTT
						dataCell14.setCellStyle(colorStyle1);

						HSSFCell dataCell15 = row.createCell(startCell++);
						dataCell15.setCellValue(Math.round(Double.parseDouble(""+(String)fileData.get(10))));// Edu tax
						dataCell15.setCellStyle(colorStyle1);

						HSSFCell dataCell16 = row.createCell(startCell++);
						dataCell16.setCellFormula("N" + (dataCell13.getRowIndex()+1) + "-O" + (dataCell14.getRowIndex()+1) + "-P" + (dataCell15.getRowIndex()+1) ); // INR paid
						dataCell16.setCellStyle(colorStyle1);

						HSSFCell dataCell17 = row.createCell(startCell++);
						dataCell17.setCellFormula("H" + (dataCell7.getRowIndex()+1) + "-Q" + (dataCell16.getRowIndex()+1) + "-K" + (dataCell10.getRowIndex()+1) + "-L" + (dataCell11.getRowIndex()+1));	// INR amt left
						dataCell17.setCellStyle(colorStyle2);
					}
					else
					{
						HSSFCell dataCell6 = row.createCell(startCell++);
						dataCell6.setCellValue("");//IBR Rate
						dataCell6.setCellStyle(style);

						HSSFCell dataCell7 = row.createCell(startCell++);
						dataCell7.setCellValue("");	// INR gross
						dataCell7.setCellStyle(style);

						HSSFCell dataCell8 = row.createCell(startCell++);
						dataCell8.setCellValue(Double.parseDouble((String)fileData.get(35)));// FCY fee
						dataCell8.setCellStyle(colorStyle3);

						HSSFCell dataCell9 = row.createCell(startCell++);
						dataCell9.setCellValue("");	// FC amt to be paid
						dataCell9.setCellStyle(style);

						HSSFCell dataCell10 = row.createCell(startCell++);
						dataCell10.setCellValue("");// FCTT
						dataCell10.setCellStyle(style);

						HSSFCell dataCell11 = row.createCell(startCell++);
						dataCell11.setCellValue("");// Edu tax
						dataCell11.setCellStyle(style);

						HSSFCell dataCell12 = row.createCell(startCell++);
						dataCell12.setCellValue("");// Client rate
						dataCell12.setCellStyle(style);

						HSSFCell dataCell13 = row.createCell(startCell++);
						dataCell13.setCellValue("");// INR payable client
						dataCell13.setCellStyle(style);

						HSSFCell dataCell14 = row.createCell(startCell++);
						dataCell14.setCellValue("");// FCTT
						dataCell14.setCellStyle(style);

						HSSFCell dataCell15 = row.createCell(startCell++);
						dataCell15.setCellValue("");// Edu tax
						dataCell15.setCellStyle(style);

						HSSFCell dataCell16 = row.createCell(startCell++);
						dataCell16.setCellValue(""); // FC amt to be paid
						dataCell16.setCellStyle(style);

						HSSFCell dataCell17 = row.createCell(startCell++);
						dataCell17.setCellValue("");	// INR amt left
						dataCell17.setCellStyle(style);
					}

					
					HSSFCell dataCell18 = row.createCell(startCell++);
					dataCell18.setCellValue((String)fileData.get(14));// Bene Bank   
					dataCell18.setCellStyle(style);


					HSSFCell dataCell19 = row.createCell(startCell++);
					dataCell19.setCellValue((String)fileData.get(15));// Bank Branch Name    
					dataCell19.setCellStyle(style);

					HSSFCell dataCell20 = row.createCell(startCell++);
					dataCell20.setCellValue((String)fileData.get(16));// Purpose of Transaction  
					dataCell20.setCellStyle(style);

					HSSFCell dataCell21 = row.createCell(startCell++);
					dataCell21.setCellValue((String)fileData.get(17));// Beneficiary Account
					dataCell21.setCellStyle(style);

					HSSFCell dataCell22 = row.createCell(startCell++);
					dataCell22.setCellValue((String)fileData.get(18));// IFSC Code  done
					dataCell22.setCellStyle(style);

					HSSFCell dataCell23 = row.createCell(startCell++);
					dataCell23.setCellValue((String)fileData.get(19));// Bene Name
					dataCell23.setCellStyle(style);

					
					HSSFCell dataCell24 = row.createCell(startCell++);
					dataCell24.setCellValue((String)fileData.get(20));// Beneficiary Address
					dataCell24.setCellStyle(style);				

					
					HSSFCell dataCell25 = row.createCell(startCell++);
					dataCell25.setCellValue((String)fileData.get(21));// City/Town
					dataCell25.setCellStyle(style);

					HSSFCell dataCell26 = row.createCell(startCell++);
					dataCell26.setCellValue((String)fileData.get(22));// Postal Code
					dataCell26.setCellStyle(style);

					HSSFCell dataCell27 = row.createCell(startCell++);
					dataCell27.setCellValue((String)fileData.get(23));// Bene phone
					dataCell27.setCellStyle(style);


					HSSFCell dataCell28 = row.createCell(startCell++);
					dataCell28.setCellValue((String)fileData.get(24));// Remitter Name
					dataCell28.setCellStyle(style);

					HSSFCell dataCell29 = row.createCell(startCell++);
					dataCell29.setCellValue((String)fileData.get(25));//  Remitter Account No  
					dataCell29.setCellStyle(style);

					HSSFCell dataCell31 = row.createCell(startCell++);
					dataCell31.setCellValue((String)fileData.get(26));// Remitter Address
					dataCell31.setCellStyle(style);

					HSSFCell dataCell32 = row.createCell(startCell++);
					dataCell32.setCellValue((String)fileData.get(27));// Beneficiary Address   
					dataCell32.setCellStyle(style);

					HSSFCell dataCell33 = row.createCell(startCell++);
					dataCell33.setCellValue((String)fileData.get(28));//  Town/City 
					dataCell33.setCellStyle(style);


					HSSFCell dataCell34 = row.createCell(startCell++);
					dataCell34.setCellValue((String)fileData.get(29));//  postal
					dataCell34.setCellStyle(style);


					HSSFCell dataCell35 = row.createCell(startCell++);
					dataCell35.setCellValue((String)fileData.get(30));//  SIN
					dataCell35.setCellStyle(style);


					HSSFCell dataCell36 = row.createCell(startCell++);
					dataCell36.setCellValue((String)fileData.get(31));//  Remitter phone
					dataCell36.setCellStyle(style);


					int lastRowIndex  =  rowStartIndex;

					if((i+1)==data.size())
					{
						HSSFRow row1=   sheet.createRow(rowStartIndex);
						
						String display = "";
						DecimalFormat df1 = new DecimalFormat("0");
						DecimalFormat df2 = new DecimalFormat("0.00");
						
						for(int j=0;j<excelData.size();j++ )
						{
							display = "";
							HSSFCell last = row1.createCell(j);
							if(((String)excelData.get(j)).equalsIgnoreCase("transaction wise FC Amount Received"))
							{
								last.setCellFormula("SUM(F" + (firstRowIndex) + ":F" + (lastRowIndex) + ")");
								last.setCellStyle(colorStyle);
							}
							else if(((String)excelData.get(j)).equalsIgnoreCase("IBR Rate from IBL Treasry") && !statusCode.equals("152")  && !statusCode.equals("122"))
								last.setCellStyle(colorStyle);
							else if(((String)excelData.get(j)).equalsIgnoreCase("INR Gross Amount Received") && !statusCode.equals("152")  && !statusCode.equals("122"))
							{
								//display = "2";
								last.setCellFormula("SUM(H" + (firstRowIndex) + ":H" + (lastRowIndex) + ")");
								last.setCellStyle(colorStyle);
							}
							else if(((String)excelData.get(j)).equalsIgnoreCase("Remit Guru FCY Fee"))
							{
								last.setCellFormula("SUM(I" + (firstRowIndex) + ":I" + (lastRowIndex) + ")");
								last.setCellStyle(colorStyle3);
							}
							else if(((String)excelData.get(j)).equalsIgnoreCase("FC Amount to be paid to the Bene") && !statusCode.equals("152")  && !statusCode.equals("122"))
							{
								last.setCellFormula("SUM(J" + (firstRowIndex) + ":J" + (lastRowIndex) + ")");
								last.setCellStyle(colorStyle1);
							}
							else if(((String)excelData.get(j)).equalsIgnoreCase("Client Rate") && !statusCode.equals("152")  && !statusCode.equals("122"))
								last.setCellStyle(colorStyle1);
							else if(((String)excelData.get(j)).equalsIgnoreCase("INR Payable to client") && !statusCode.equals("152")  && !statusCode.equals("122"))
							{
								last.setCellFormula("SUM(N" + (firstRowIndex) + ":N" + (lastRowIndex) + ")");
								last.setCellStyle(colorStyle1);
							}
							else if(((String)excelData.get(j)).equalsIgnoreCase("FCTT") && !statusCode.equals("152")  && !statusCode.equals("122"))
								last.setCellStyle(colorStyle1);
							else if(((String)excelData.get(j)).equalsIgnoreCase("Education Cess tax") && !statusCode.equals("152")  && !statusCode.equals("122"))
								last.setCellStyle(colorStyle1);
							else if(((String)excelData.get(j)).equalsIgnoreCase("INR Paid to the bene after tax deduction") && !statusCode.equals("152")  && !statusCode.equals("122"))
							{
								last.setCellFormula("SUM(Q" + (firstRowIndex) + ":Q" + (lastRowIndex) + ")");
								last.setCellStyle(colorStyle1);
							}
							else if(((String)excelData.get(j)).equalsIgnoreCase("INR Net Amount left after payment to bene") && !statusCode.equals("152")  && !statusCode.equals("122"))
							{
								last.setCellFormula("SUM(R" + (firstRowIndex) + ":R" + (lastRowIndex) + ")");
								last.setCellStyle(colorStyle2);
							}
							else
							{
								display = "";
								last.setCellStyle(style1);
							}

							//HSSFCell last = row1.createCell(j);
							//last.setCellValue(display);//0 
							//last.setCellStyle(style1);

							if(((String)excelData.get(j)).equalsIgnoreCase("Tracking Number") || ((String)excelData.get(j)).equalsIgnoreCase("transaction wise FC Amount Received") || ((String)excelData.get(j)).equalsIgnoreCase("INR Gross Amount Received") || ((String)excelData.get(j)).equalsIgnoreCase("FC Amount to be paid to the Bene") || ((String)excelData.get(j)).equalsIgnoreCase("Education Cess tax on on overall conversion") || ((String)excelData.get(j)).equalsIgnoreCase("INR Paid to the bene after tax deduction") || ((String)excelData.get(j)).equalsIgnoreCase("INR Net Amount left after payment to bene"))
								sheet.setColumnWidth(j, 5000);
							else if(((String)excelData.get(j)).equalsIgnoreCase("IBR Rate from IBL Treasry") || ((String)excelData.get(j)).equalsIgnoreCase("FCTT on the overall conversion"))
								sheet.setColumnWidth(j, 4000);
							else if(((String)excelData.get(j)).equalsIgnoreCase("Remit Guru FCY Fee") || ((String)excelData.get(j)).equalsIgnoreCase("Education Cess tax"))
								sheet.setColumnWidth(j, 3000);	
							else
								sheet.autoSizeColumn(j);
						}
					}
				}
			}	
			catch( Exception ex )
			{ 
			  Logger.log("Error in creating FileExcel :: getTransferFileData()", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", ex, Logger.CRITICAL, (String)userSelectedData.get(0));
			}  	
		}
		return hwb;
	}
	
	public HSSFWorkbook writeToFileExcelKKBK(ArrayList data, ArrayList userSelectedData)
	{		
		int arrayLen = data.size();
	
		HSSFWorkbook hwb = new HSSFWorkbook();

		try
		{
			HSSFSheet sheet =  hwb.createSheet((String)userSelectedData.get(0)+" " + (String)(((ArrayList)data.get(0)).get(3)));
			sheet.showInPane((short)0, (short)0);

			int rowStartIndex = 0;
			
			String nostroAccCode = "";
			String nostroAccCodes = EnvProperties.getPropertyValue("KKBK_Nostro_Account_Code") == null ? "" : EnvProperties.getPropertyValue("KKBK_Nostro_Account_Code");

			if(!nostroAccCodes.equals(""))
			{
				String sendCountry = (String)userSelectedData.get(1);
				String[] accArray = nostroAccCodes.split("\\|");

				for(String accCode : accArray)
				{
					if(sendCountry.equals(accCode.split("~")[0]))
					{
						nostroAccCode = accCode.split("~")[1];
						break;
					}
					
					if((accCode.split("~")[0]).equalsIgnoreCase("DEFAULT"))
						nostroAccCode = accCode.split("~")[1];
				}
			}
			
			HSSFCellStyle style = hwb.createCellStyle();
			HSSFFont font = hwb.createFont();

			font.setBoldweight(HSSFFont.BOLDWEIGHT_NORMAL);
			style.setFont(font);
			style.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.00"));
//			style.setBorderBottom(HSSFCellStyle.BORDER_THIN);
			style.setBottomBorderColor(HSSFColor.BLACK.index);
//			style.setBorderLeft(HSSFCellStyle.BORDER_THIN);
			style.setLeftBorderColor(HSSFColor.BLACK.index);
//			style.setBorderRight(HSSFCellStyle.BORDER_THIN);
			style.setRightBorderColor(HSSFColor.BLACK.index);
//			style.setBorderTop(HSSFCellStyle.BORDER_THIN);
			style.setTopBorderColor(HSSFColor.BLACK.index);
			
			HSSFCellStyle style1 = hwb.createCellStyle();
			HSSFFont font1 = hwb.createFont();

			font1.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
			style1.setFont(font1);
			style1.setBorderBottom(HSSFCellStyle.BORDER_THIN);
			style1.setBottomBorderColor(HSSFColor.BLACK.index);
			style1.setBorderLeft(HSSFCellStyle.BORDER_THIN);
			style1.setLeftBorderColor(HSSFColor.BLACK.index);
			style1.setBorderRight(HSSFCellStyle.BORDER_THIN);
			style1.setRightBorderColor(HSSFColor.BLACK.index);
			style1.setBorderTop(HSSFCellStyle.BORDER_THIN);
			style1.setTopBorderColor(HSSFColor.BLACK.index);

			ArrayList excelData = new ArrayList();

			excelData.add("TXN Ref No.");	
			excelData.add("RETDEAL");
			excelData.add("Trx date");
			excelData.add("CURRENT_STATUS");
			excelData.add("Nostro VALUE_DATE");
			excelData.add("Currency");
			excelData.add("NOSTRO_AMOUNT");
			excelData.add("CUST_AMOUNT");
			excelData.add("DIFF.");
			excelData.add("REMITTER_NAME");
			excelData.add("BENEFICIARY_NAME");
			excelData.add("PAYMENT_MODE");
			excelData.add("PURPOSE");
			excelData.add("Nostro_Account_Code");
			excelData.add("RATE");
			excelData.add("INR Amt");
			excelData.add("NOSTRO Refno");
			excelData.add("Customer Rate");

			HSSFRow rowhead = sheet.createRow(rowStartIndex++);

			for(int i=0; i<excelData.size(); i++)
			{
				HSSFCell cell0 = rowhead.createCell(i);
				cell0.setCellValue((String)excelData.get(i));
				cell0.setCellStyle(style1);
		
				if(i==0 || i==3|| i==11|| i==16 || i==6 || i==7)
					sheet.setColumnWidth(i,3800);	
				else if( i==9|| i==10 || i==12 || i==13)
					sheet.setColumnWidth(i,4500);	
				else
					sheet.setColumnWidth(i,2500);	
			}

			for(int i=0; i<data.size(); i++)
			{
				int startCell = 0;
				ArrayList fileData = new ArrayList();
				fileData = (ArrayList)data.get(i);
				String statusCode = (String)fileData.get(12);

				HSSFRow row = sheet.createRow(rowStartIndex++);

				HSSFCell dataCell00 = row.createCell(startCell++);
				dataCell00.setCellValue((String)fileData.get(13));	//Txn Ref No
				dataCell00.setCellStyle(style);

				HSSFCell dataCell01 = row.createCell(startCell++);
				dataCell01.setCellValue((String)fileData.get(14));	//RETDEAL
				dataCell01.setCellStyle(style);

				HSSFCell dataCell02 = row.createCell(startCell++);
				dataCell02.setCellValue((String)fileData.get(1));	//Booking Date
				dataCell02.setCellStyle(style);

				HSSFCell dataCell03 = row.createCell(startCell++);
				dataCell03.setCellValue("Amount Arrived");	//Current Status
				dataCell03.setCellStyle(style);

				HSSFCell dataCell04 = row.createCell(startCell++);
				dataCell04.setCellValue((String)fileData.get(2));	//Nostro Date
				dataCell04.setCellStyle(style);

				HSSFCell dataCell05 = row.createCell(startCell++);
				dataCell05.setCellValue((String)fileData.get(3));	//Send Currency
				dataCell05.setCellStyle(style);

				HSSFCell dataCell06 = row.createCell(startCell++);
				dataCell06.setCellValue(Double.parseDouble((String)fileData.get(4)));	//Nostro Amount
				dataCell06.setCellStyle(style);

				HSSFCell dataCell07 = row.createCell(startCell++);
				dataCell07.setCellValue(Double.parseDouble((String)fileData.get(5)));	//Customer Amount
				dataCell07.setCellStyle(style);

				HSSFCell dataCell08 = row.createCell(startCell++);
				dataCell08.setCellFormula("G" + (dataCell06.getRowIndex()+1) + "-H" + (dataCell07.getRowIndex()+1));	//Diff
				dataCell08.setCellStyle(style);

				HSSFCell dataCell09 = row.createCell(startCell++);
				dataCell09.setCellValue((String)fileData.get(6));	//Remitter Name
				dataCell09.setCellStyle(style);

				HSSFCell dataCell10 = row.createCell(startCell++);
				dataCell10.setCellValue((String)fileData.get(7));	//Beneficiary Name
				dataCell10.setCellStyle(style);

				HSSFCell dataCell11 = row.createCell(startCell++);
				dataCell11.setCellValue((String)fileData.get(8));	//Payment Mode
				dataCell11.setCellStyle(style);

				HSSFCell dataCell12 = row.createCell(startCell++);
				dataCell12.setCellValue((String)fileData.get(9));	//Purpose
				dataCell12.setCellStyle(style);

				HSSFCell dataCell13 = row.createCell(startCell++);
				dataCell13.setCellValue(nostroAccCode);				//Nostro Account Code
				dataCell13.setCellStyle(style);

				HSSFCell dataCell14 = row.createCell(startCell++);
				dataCell14.setCellValue(Double.parseDouble((String)fileData.get(10)));	//IBR Rate
				dataCell14.setCellStyle(style);

			//	int status = Integer.parseInt(statusCode);

			//	if(status >= 201)
			//	{
					HSSFCell dataCell15 = row.createCell(startCell++);
					dataCell15.setCellFormula("G" + (dataCell07.getRowIndex()+1) + "*O" + (dataCell14.getRowIndex()+1));	//INR Amount
					dataCell15.setCellStyle(style);
			//	}
			//	else
			/*	{
					HSSFCell dataCell15 = row.createCell(startCell++);
					dataCell15.setCellValue("");	//INR Amount
					dataCell15.setCellStyle(style);
				}
			*/
				HSSFCell dataCell16 = row.createCell(startCell++);
				dataCell16.setCellValue("");	//Nostro Ref No
				dataCell16.setCellStyle(style);

				HSSFCell dataCell17 = row.createCell(startCell++);
				dataCell17.setCellValue(Double.parseDouble((String)fileData.get(11)));	//Customer Rate
				dataCell17.setCellStyle(style);				
			}

			sheet.setSelected(true);
		}
		catch ( Exception ex )
		{ 
		  Logger.log("Error in creating FileExcel writeToFileExcelKKBK() :: getTransferFileData()", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", ex, Logger.CRITICAL, (String)userSelectedData.get(0));
		}
		
		
		try
		{
			
			HSSFSheet sheet =  hwb.createSheet((String)userSelectedData.get(0)+" Hold");

			int rowStartIndex = 4;
			double sourceAmountTotal	= 0.0;
			double clientRateTotal		= 0.0;
			double cnvrsnRateTotal		= 0.0;
			double grossTotal			= 0.0;
			double serviceTaxTotal		= 0.0;
			double educationCessTotal	= 0.0;
			double totalFXTotal			= 0.0;
			double netAmountTotal		= 0.0;
			int avgCount				= 0;

			// Style the cell with borders all around.
			HSSFCellStyle style1 = hwb.createCellStyle();
			HSSFFont font1 = hwb.createFont();

			font1.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
			style1.setFont(font1);
			style1.setBorderBottom(HSSFCellStyle.BORDER_MEDIUM);
			style1.setBottomBorderColor(HSSFColor.BLACK.index);
			style1.setBorderLeft(HSSFCellStyle.BORDER_MEDIUM);
			style1.setLeftBorderColor(HSSFColor.BLACK.index);
			style1.setBorderRight(HSSFCellStyle.BORDER_MEDIUM);
			style1.setRightBorderColor(HSSFColor.BLACK.index);
			style1.setBorderTop(HSSFCellStyle.BORDER_MEDIUM);
			style1.setTopBorderColor(HSSFColor.BLACK.index);

			// Style the cell with borders all around.
			HSSFCellStyle style2 = hwb.createCellStyle();
			HSSFFont font2 = hwb.createFont();

			font2.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
			style2.setFont(font2);
			style2.setBorderBottom(HSSFCellStyle.BORDER_MEDIUM);
			style2.setBottomBorderColor(HSSFColor.BLACK.index);
			style2.setBorderLeft(HSSFCellStyle.BORDER_MEDIUM);
			style2.setLeftBorderColor(HSSFColor.BLACK.index);
			style2.setBorderRight(HSSFCellStyle.BORDER_MEDIUM);
			style2.setRightBorderColor(HSSFColor.BLACK.index);
			style2.setBorderTop(HSSFCellStyle.BORDER_MEDIUM);
			style2.setTopBorderColor(HSSFColor.BLACK.index);
			style2.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
			style2.setFillForegroundColor(HSSFColor.RED.index); //HSSFColor.WHITE
			//style2.setFillForegroundColor(HSSFColor.WHITE.index); //HSSFColor.WHITE
			
			//HSSFPalette palette = hwb.getCustomPalette();
			//palette.setColorAtIndex(HSSFColor.RED.index, (byte) 254, (byte) 46, (byte) 46);	// red, green, blue (0-255)
			
			//sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1)); 
			
			ArrayList headerData = new ArrayList();
			headerData	= (ArrayList)data.get(0);			
			String countryCode = (String)headerData.get(15);

			ArrayList excelData = new ArrayList();

			excelData.add("Sr No.");	
			excelData.add("Date of Receipt");
			excelData.add("Tracking Number");
			excelData.add("Source Currency");
			excelData.add("Source Amount");
			excelData.add("Reason for Hold");//7
			

			HSSFRow rowhead=   sheet.createRow(rowStartIndex++);
						
			for (int i=0;i< excelData.size();i++ )
			{
				HSSFCell cell0 = rowhead.createCell(i);
				cell0.setCellValue((String)excelData.get(i));//0 
				cell0.setCellStyle(style1);
				sheet.autoSizeColumn(i);
			}
			 // Style the cell with borders all around.
			HSSFCellStyle style = hwb.createCellStyle();
			HSSFFont font = hwb.createFont();

			font.setBoldweight(HSSFFont.BOLDWEIGHT_NORMAL);
			style.setFont(font);
			style.setBorderBottom(HSSFCellStyle.BORDER_THIN);
			style.setBottomBorderColor(HSSFColor.BLACK.index);
			style.setBorderLeft(HSSFCellStyle.BORDER_THIN);
			style.setLeftBorderColor(HSSFColor.BLACK.index);
			style.setBorderRight(HSSFCellStyle.BORDER_THIN);
			style.setRightBorderColor(HSSFColor.BLACK.index);
			style.setBorderTop(HSSFCellStyle.BORDER_THIN);
			style.setTopBorderColor(HSSFColor.BLACK.index);

			ArrayList txnData = new ArrayList();
			ArrayList txnInfo = new ArrayList();
			
			try
			{
				txnInfo.add((String)userSelectedData.get(0));	//Group Id
				txnInfo.add((String)userSelectedData.get(1)); //Send Country
				txnInfo.add((String)userSelectedData.get(2)); //Send Currency
				txnInfo.add((String)userSelectedData.get(3)); //Send Mode 
				txnInfo.add((String)userSelectedData.get(4)); //Receive Country
				txnInfo.add((String)userSelectedData.get(5)); //Receive Currency
				txnInfo.add((String)userSelectedData.get(6)); //Txn Status
				txnInfo.add(""); //criteria
				
				TransactionReconciliationController txnReconciliationCntrl = new TransactionReconciliationController();	
				
				txnData = txnReconciliationCntrl.getTxnRiskDecisionReconMakerRecords(txnInfo);//txnReconciliationCntrl

				Logger.log("txnInfo "+txnInfo.toString()+"\n"+txnData.size(), "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", null, Logger.INFO, (String)userSelectedData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTxnRiskDecisionReconMakerRecords", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", t, Logger.CRITICAL, (String)userSelectedData.get(0));
			}

			int countRgtn = 0;

			if (txnData != null && txnData.size() > 0)
			{
			
				for (int i=0;i<txnData.size();i++)
				{
					String [] temp	= (String [])txnData.get(i);
										
					if((temp[26] == null || temp[26].equals("") || temp[22].equals("U")))
						continue;

					countRgtn++;
					int startCell = 0;
					avgCount++;
					
					HSSFRow row=   sheet.createRow(rowStartIndex++);

					HSSFCell dataCell00 = row.createCell(startCell++);
					dataCell00.setCellValue(""+(countRgtn));
					dataCell00.setCellStyle(style);

					DateFormat df = new SimpleDateFormat("dd MMM yyyy");
					DateFormat df1 = new SimpleDateFormat("dd-MM-yyyy");
					Date thedate = null;
					try 
					{
						 thedate = df.parse(temp[11].split("@")[0]);
					} 
					catch (Exception e)
					{
						Logger.log("Error in parsingDate", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", e, Logger.CRITICAL, (String)userSelectedData.get(0));
					}

					String processingDate1 = df1.format(thedate);

					
					HSSFCell dataCell0 = row.createCell(startCell++);
					dataCell0.setCellValue(processingDate1);//Date of Receipt
					dataCell0.setCellStyle(style);
					
					HSSFCell dataCell1 = row.createCell(startCell++);
					dataCell1.setCellValue(temp[28]); //Tracking Number
					dataCell1.setCellStyle(style);
					//HSSFCellUtil.setAlignment(dataCell1, hwb, HSSFCellStyle.ALIGN_RIGHT);
									
					HSSFCell dataCell3 = row.createCell(startCell++);
					dataCell3.setCellValue(temp[9]);//Source Currency
					dataCell3.setCellStyle(style);

					double sAmount = Double.parseDouble(temp[10]);
					sourceAmountTotal = sourceAmountTotal + sAmount;
					

					HSSFCell dataCell4 = row.createCell(startCell++);
					dataCell4.setCellValue(temp[10]);//Source Amount
					dataCell4.setCellStyle(style);				

					HSSFCell dataCell5 = row.createCell(startCell++);
					dataCell5.setCellValue("KYC Pending");//Reason for Hold
					dataCell5.setCellStyle(style);

				}

				if (countRgtn != 0)
				{
					HSSFRow rowLast=   sheet.createRow(rowStartIndex++);
					
					for (int x=0;x< excelData.size();x++ )
					{
						HSSFCell cellLast = rowLast.createCell(x);
						cellLast.setCellValue("");//0 
						cellLast.setCellStyle(style);
						//sheet.autoSizeColumn(i);
					}
				}

			}
			
			if(countRgtn == 0)
			{
				for (int z=0;z< 5;z++ )										 
				{															
					HSSFRow rowLast=   sheet.createRow(rowStartIndex++);
					
					for (int x=0;x< excelData.size();x++ )
					{
						HSSFCell cellLast = rowLast.createCell(x);
						//cellLast.setCellValue("");//0 
						cellLast.setCellValue(x==0 ? ""+(z+1):"");//0		
						cellLast.setCellStyle(style);
						//sheet.autoSizeColumn(i);
					}
				}

			}
			HSSFRow row1=   sheet.createRow(rowStartIndex);

			String display = "";
			DecimalFormat df1 = new DecimalFormat("0");
			DecimalFormat df2 = new DecimalFormat("0.00");
			
			for (int j=0;j<excelData.size();j++ )
			{
				display = "";
				if (((String)excelData.get(j)).equalsIgnoreCase("Date of Receipt"))
					display = "TOTAL";
				else if (((String)excelData.get(j)).equalsIgnoreCase("Source Amount"))
					display =  df2.format(Double.parseDouble(""+sourceAmountTotal));
				else
					display = "";

				HSSFCell last = row1.createCell(j);
				last.setCellValue(display);//0 
				last.setCellStyle(style1);
				
				if (((String)excelData.get(j)).equalsIgnoreCase("Tracking Number"))
					sheet.setColumnWidth(j, 5000);						
				else
					sheet.autoSizeColumn(j);				
			}
			//sheet.setSelected(true);
		}
		catch ( Exception ex )
		{ 
		  Logger.log("Error in creating FileExcel :: getTransferFileData()", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", ex, Logger.CRITICAL, (String)userSelectedData.get(0));
		}
		return hwb;
	}
	
	public HSSFWorkbook writeToFileExcelINDB(ArrayList data, ArrayList userSelectedData)
	{		
		int arrayLen = data.size();
	
		HSSFWorkbook hwb=new HSSFWorkbook();
		
		ArrayList headerData = new ArrayList();
		headerData	= (ArrayList)data.get(0);			
		String countryCode = (String)headerData.get(0);
		String sendMode = (String)userSelectedData.get(3);
		String statusCode1	= (String)headerData.get(34);
		
		try
		{
			HSSFSheet sheet =  hwb.createSheet((String)userSelectedData.get(0)+" Process");
			sheet.showInPane((short)0, (short)0);
			//sheet.autoSizeColumn((short)100);

			int	  rowStartIndex = 7;
			int	   avgCount	= 0;			
			double minCharges = 0;
			double minCharges1 = 0.0;
			double calculateServiceCharge = 0.00;
			double calculateEduCess = 0.00;	

			// Style the cell with borders all around.
			HSSFCellStyle style1 = hwb.createCellStyle();
			HSSFFont font1 = hwb.createFont();

			font1.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
			style1.setFont(font1);
			style1.setWrapText(true);
			style1.setAlignment(HSSFCellStyle.ALIGN_CENTER);
			style1.setBorderBottom(HSSFCellStyle.BORDER_THIN);
			style1.setBottomBorderColor(HSSFColor.BLACK.index);
			style1.setBorderLeft(HSSFCellStyle.BORDER_THIN);
			style1.setLeftBorderColor(HSSFColor.BLACK.index);
			style1.setBorderRight(HSSFCellStyle.BORDER_THIN);
			style1.setRightBorderColor(HSSFColor.BLACK.index);
			style1.setBorderTop(HSSFCellStyle.BORDER_THIN);
			style1.setTopBorderColor(HSSFColor.BLACK.index);
			//style1.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
			//style1.setFillForegroundColor(HSSFColor.GOLD.index); //HSSFColor.WHITE
			//style1.setFillForegroundColor(HSSFColor.WHITE.index); //HSSFColor.WHITE

			// Style the cell with borders all around.
			HSSFCellStyle style2 = hwb.createCellStyle();
			HSSFFont font2 = hwb.createFont();

			font2.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
			style2.setFont(font2);
			style2.setBorderBottom(HSSFCellStyle.BORDER_THIN);
			style2.setBottomBorderColor(HSSFColor.BLACK.index);
			style2.setBorderLeft(HSSFCellStyle.BORDER_THIN);
			style2.setLeftBorderColor(HSSFColor.BLACK.index);
			style2.setBorderRight(HSSFCellStyle.BORDER_THIN);
			style2.setRightBorderColor(HSSFColor.BLACK.index);
			style2.setBorderTop(HSSFCellStyle.BORDER_THIN);
			style2.setTopBorderColor(HSSFColor.BLACK.index);
			style2.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
			style2.setFillForegroundColor(HSSFColor.GOLD.index); //HSSFColor.WHITE
			//style2.setFillForegroundColor(HSSFColor.WHITE.index); //HSSFColor.WHITE
			
			//sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1)); 

			HSSFCellStyle colorStyle = hwb.createCellStyle();
			colorStyle.setWrapText(true);
			colorStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.00"));
			colorStyle.setBorderTop(HSSFCellStyle.BORDER_THIN);
			colorStyle.setBorderBottom(HSSFCellStyle.BORDER_THIN);			
			colorStyle.setLeftBorderColor(HSSFColor.BLACK.index);
			colorStyle.setBorderRight(HSSFCellStyle.BORDER_THIN);			
			colorStyle.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
			colorStyle.setFillForegroundColor(HSSFColor.RED.index); 
			
			HSSFPalette palette = hwb.getCustomPalette();
			palette.setColorAtIndex(HSSFColor.RED.index, (byte) 254, (byte) 46, (byte) 46);	// red, green, blue (0-255)
			
			HSSFCellStyle colorStyle1 = hwb.createCellStyle();
			colorStyle1.setWrapText(true);
			colorStyle1.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.00"));
			colorStyle1.setBorderTop(HSSFCellStyle.BORDER_THIN);
			colorStyle1.setBorderBottom(HSSFCellStyle.BORDER_THIN);			
			colorStyle1.setLeftBorderColor(HSSFColor.BLACK.index);
			colorStyle1.setBorderRight(HSSFCellStyle.BORDER_THIN);			
			colorStyle1.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
			colorStyle1.setFillForegroundColor(HSSFColor.YELLOW.index);

			HSSFCellStyle colorStyle2 = hwb.createCellStyle();
			colorStyle2.setWrapText(true);
			colorStyle2.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.00"));
			colorStyle2.setBorderTop(HSSFCellStyle.BORDER_THIN);
			colorStyle2.setBorderBottom(HSSFCellStyle.BORDER_THIN);			
			colorStyle2.setLeftBorderColor(HSSFColor.BLACK.index);
			colorStyle2.setBorderRight(HSSFCellStyle.BORDER_THIN);			
			colorStyle2.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
			colorStyle2.setFillForegroundColor(HSSFColor.LIGHT_GREEN.index);

			HSSFCellStyle colorStyle3 = hwb.createCellStyle();
			colorStyle3.setWrapText(true);
			colorStyle3.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.00"));
			colorStyle3.setBorderTop(HSSFCellStyle.BORDER_THIN);
			colorStyle3.setBorderBottom(HSSFCellStyle.BORDER_THIN);			
			colorStyle3.setLeftBorderColor(HSSFColor.BLACK.index);
			colorStyle3.setBorderRight(HSSFCellStyle.BORDER_THIN);			
			colorStyle3.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
			colorStyle3.setFillForegroundColor(HSSFColor.SKY_BLUE.index);

			HSSFRow rowhead1 = sheet.createRow(0);
			HSSFCell cell01 = rowhead1.createCell(0);
			cell01.setCellValue("Name: Remit Guru");//0 
			cell01.setCellStyle(style2);

			HSSFRow rowhead2 = sheet.createRow(1);
			HSSFCell cell02 = rowhead2.createCell(0);
			cell02.setCellValue("Account : 00013564403125");//0 
			cell02.setCellStyle(style2);

			HSSFRow rowhead3 = sheet.createRow(2);
			HSSFCell cell03 = rowhead3.createCell(0);
			cell03.setCellValue("Country : "+ (countryCode.equals("GB") ? "UK" : countryCode));//0 
			cell03.setCellStyle(style2);

			ArrayList excelData = new ArrayList();

			excelData.add("Sr No.");	
			excelData.add("Date of Utilization");
			excelData.add("RET Ticket");
			excelData.add("Tracking Number");
			excelData.add("Source Currency");
			excelData.add("transaction wise FC Amount Received");//cell should come in red color
			excelData.add("IBR Rate from IBL Treasry");//cell should come in red color
			excelData.add("INR Gross Amount Received");//cell should come in red color
			excelData.add("Remit Guru FCY Fee");//cell should be in navy blue color
			excelData.add("FC Amount to be paid to the Bene");// cell should be in yellow color 
			excelData.add("FCTT on the overall conversion");//cell should come in red color
			excelData.add("Education Cess tax on on overall conversion");//cell should come in red color
			excelData.add("Client Rate");// cell should be in yellow color 
			excelData.add("INR Payable to client");// cell should be in yellow color 
			excelData.add("FCTT");// cell should be in yellow color 
			excelData.add("Education Cess tax");// cell should be in yellow color 
			excelData.add("INR Paid to the bene after tax deduction");// cell should be in yellow color 
			excelData.add("INR Net Amount left after payment to bene");// cell should be in green color
			excelData.add("Bene Bank");
			excelData.add("Bank Branch Name");
			excelData.add("Purpose of Transaction");
			excelData.add("Beneficiary Account");
			excelData.add("IFSC Code");
			excelData.add("Bene Name");
			excelData.add("Beneficiary Address");
			excelData.add("City/Town");
			excelData.add("Postal Code");
			excelData.add("Bene phone");
			excelData.add("Remitter Name");
			excelData.add("Remitter Account No");
			excelData.add("Remitter Address");
			excelData.add("Town/City");
			excelData.add("State");
			excelData.add("Postal Code");
			excelData.add("ID Proof");
			excelData.add("Remitter Phone");

			HSSFRow rowhead	 =  sheet.createRow(rowStartIndex++);
			int firstRowIndex  =  rowStartIndex + 1;
			rowhead.setHeightInPoints(25.25f);  
					
			for(int i=0;i< excelData.size();i++ )
			{
				HSSFCell cell0 = rowhead.createCell(i);
				cell0.setCellValue((String)excelData.get(i));//0 
				if(((String)excelData.get(i)).equalsIgnoreCase("transaction wise FC Amount Received"))
					cell0.setCellStyle(colorStyle);
				else if(((String)excelData.get(i)).equalsIgnoreCase("IBR Rate from IBL Treasry") && !statusCode1.equals("152") && !statusCode1.equals("122"))
					cell0.setCellStyle(colorStyle);
				else if(((String)excelData.get(i)).equalsIgnoreCase("INR Gross Amount Received") && !statusCode1.equals("152") && !statusCode1.equals("122"))
					cell0.setCellStyle(colorStyle);
				else if(((String)excelData.get(i)).equalsIgnoreCase("Remit Guru FCY Fee"))
					cell0.setCellStyle(colorStyle3);
				else if(((String)excelData.get(i)).equalsIgnoreCase("FC Amount to be paid to the Bene") && !statusCode1.equals("152") && !statusCode1.equals("122"))
					cell0.setCellStyle(colorStyle1);
				else if(((String)excelData.get(i)).equalsIgnoreCase("FCTT on the overall conversion") && !statusCode1.equals("152") && !statusCode1.equals("122"))
					cell0.setCellStyle(colorStyle);
				else if(((String)excelData.get(i)).equalsIgnoreCase("Education Cess tax on on overall conversion") && !statusCode1.equals("152") && !statusCode1.equals("122"))
					cell0.setCellStyle(colorStyle);
				else if(((String)excelData.get(i)).equalsIgnoreCase("Client Rate") && !statusCode1.equals("152") && !statusCode1.equals("122"))
					cell0.setCellStyle(colorStyle1);
				else if(((String)excelData.get(i)).equalsIgnoreCase("INR Payable to client") && !statusCode1.equals("152") && !statusCode1.equals("122"))
					cell0.setCellStyle(colorStyle1);
				else if(((String)excelData.get(i)).equalsIgnoreCase("FCTT") && !statusCode1.equals("152") && !statusCode1.equals("122"))
					cell0.setCellStyle(colorStyle1);
				else if(((String)excelData.get(i)).equalsIgnoreCase("Education Cess tax") && !statusCode1.equals("152") && !statusCode1.equals("122"))
					cell0.setCellStyle(colorStyle1);
				else if(((String)excelData.get(i)).equalsIgnoreCase("INR Paid to the bene after tax deduction") && !statusCode1.equals("152") && !statusCode1.equals("122"))
					cell0.setCellStyle(colorStyle1);
				else if(((String)excelData.get(i)).equalsIgnoreCase("INR Net Amount left after payment to bene") && !statusCode1.equals("152") && !statusCode1.equals("122"))
					cell0.setCellStyle(colorStyle2);
				else
					cell0.setCellStyle(style1);
					//sheet.setColumnWidth(i, 5000);	
			}
			// Style the cell with borders all around.
			HSSFCellStyle style = hwb.createCellStyle();
			HSSFFont font = hwb.createFont();

			font.setBoldweight(HSSFFont.BOLDWEIGHT_NORMAL);
			style.setFont(font);
			style.setBorderBottom(HSSFCellStyle.BORDER_THIN);
			style.setBottomBorderColor(HSSFColor.BLACK.index);
			style.setBorderLeft(HSSFCellStyle.BORDER_THIN);
			style.setLeftBorderColor(HSSFColor.BLACK.index);
			style.setBorderRight(HSSFCellStyle.BORDER_THIN);
			style.setRightBorderColor(HSSFColor.BLACK.index);
			style.setBorderTop(HSSFCellStyle.BORDER_THIN);
			style.setTopBorderColor(HSSFColor.BLACK.index);

			HSSFCellStyle cs = hwb.createCellStyle();
			HSSFDataFormat dfc = hwb.createDataFormat();
			cs.setDataFormat(dfc.getFormat("0"));

			HSSFCellStyle cs1 = hwb.createCellStyle();
			HSSFDataFormat dfc1 = hwb.createDataFormat();
			cs1.setDataFormat(dfc1.getFormat("0.00"));

			for(int i=0;i<data.size();i++)
			{
				ArrayList fileData = new ArrayList();
				fileData	= (ArrayList)data.get(i);
				int startCell = 0;
				DecimalFormat df = new DecimalFormat("0.00");
				avgCount++;
				String statusCode	= (String)fileData.get(34);
				
				HSSFRow row=   sheet.createRow(rowStartIndex++);

				HSSFCell dataCell00 = row.createCell(startCell++);
				dataCell00.setCellValue(""+(i+1));//Sr No.
				dataCell00.setCellStyle(style);
				
				HSSFCell dataCell1 = row.createCell(startCell++);
				dataCell1.setCellValue((String)fileData.get(1));//Date of Utilization
				dataCell1.setCellStyle(style);
				
				HSSFCell dataCell2 = row.createCell(startCell++);
				dataCell2.setCellValue((((String)fileData.get(13)).equals("") || ((String)fileData.get(13)).equals("0")) ? "" : (String)fileData.get(13));//RET Ticket
				dataCell2.setCellStyle(style);

				HSSFCell dataCell3 = row.createCell(startCell++);
				dataCell3.setCellValue((String)userSelectedData.get(0)+(String)fileData.get(2)); //Tracking Number
				dataCell3.setCellStyle(style);
				//HSSFCellUtil.setAlignment(dataCell1, hwb, HSSFCellStyle.ALIGN_RIGHT);

				HSSFCell dataCell4 = row.createCell(startCell++);
				dataCell4.setCellValue((String)fileData.get(4));//Source Currency
				dataCell4.setCellStyle(style);
				
				HSSFCell dataCell5 = row.createCell((short)startCell++);
				dataCell5.setCellValue(Double.parseDouble((String)fileData.get(5)));//txn FC amount
				dataCell5.setCellStyle(colorStyle);
				
				int status = Integer.parseInt(statusCode);

				if(status >= 201)
				{
					HSSFCell dataCell6 = row.createCell(startCell++);
					dataCell6.setCellValue(((String)fileData.get(33)).equals("") ? Double.parseDouble("0") : Double.parseDouble((String)fileData.get(33)));//IBR Rate
					dataCell6.setCellStyle(colorStyle);

					HSSFCell dataCell7 = row.createCell(startCell++);
					dataCell7.setCellFormula("ROUND(F" + (dataCell5.getRowIndex()+1) + "*G" + (dataCell6.getRowIndex()+1) + ",0)");	// INR gross
					dataCell7.setCellStyle(colorStyle);
					
					try
					{
						calculateServiceCharge = 0.00;
						calculateEduCess = 0.00;
						Double destAmt = Double.parseDouble((String)fileData.get(5)) * Double.parseDouble((String)fileData.get(33));
						
						BigDecimal bigDestAmt = new BigDecimal("" + destAmt);
						Logger.log("bigDestAmt : "+bigDestAmt, "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", null, Logger.INFO, (String)userSelectedData.get(0));

						ArrayList<String[]> taxList = calculateServiceTax((String)userSelectedData.get(0), (String)userSelectedData.get(1), (String)userSelectedData.get(2), (String)userSelectedData.get(4), (String)userSelectedData.get(5), ""+bigDestAmt);

						if(taxList != null && taxList.size() > 0)
						{
							calculateServiceCharge = Math.round(Double.parseDouble("" + taxList.get(0)[0]));
							calculateEduCess = Math.round(Double.parseDouble("" + taxList.get(0)[1]));
						}
					}
					catch(Throwable t)
					{
						calculateServiceCharge = 0.00;
						calculateEduCess = 0.00;
						Logger.log("Error in calculateServiceTax", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", t, Logger.CRITICAL, (String)userSelectedData.get(0));
					}

					HSSFCell dataCell8 = row.createCell(startCell++);
					dataCell8.setCellValue(Double.parseDouble((String)fileData.get(35)));// FCY fee
					dataCell8.setCellStyle(colorStyle3);

					HSSFCell dataCell9 = row.createCell(startCell++);
					dataCell9.setCellFormula("F" + (dataCell5.getRowIndex()+1) + "-I" + (dataCell8.getRowIndex()+1) );	// FC amt to be paid
					dataCell9.setCellStyle(colorStyle1);

					HSSFCell dataCell10 = row.createCell(startCell++);
					dataCell10.setCellValue(calculateServiceCharge);// FCTT
					dataCell10.setCellStyle(colorStyle);

					HSSFCell dataCell11 = row.createCell(startCell++);
					dataCell11.setCellValue(calculateEduCess);// Edu tax
					dataCell11.setCellStyle(colorStyle);

					HSSFCell dataCell12 = row.createCell(startCell++);
					dataCell12.setCellValue(Double.parseDouble(""+(String)fileData.get(7)));// Client rate
					dataCell12.setCellStyle(colorStyle1);

					HSSFCell dataCell13 = row.createCell(startCell++);
					dataCell13.setCellFormula("ROUND(J" + (dataCell9.getRowIndex()+1) + "*M" + (dataCell12.getRowIndex()+1) + ",0)");// INR payable client
					dataCell13.setCellStyle(colorStyle1);

					HSSFCell dataCell14 = row.createCell(startCell++);
					dataCell14.setCellValue(Math.round(Double.parseDouble(""+(String)fileData.get(9))));// FCTT
					dataCell14.setCellStyle(colorStyle1);

					HSSFCell dataCell15 = row.createCell(startCell++);
					dataCell15.setCellValue(Math.round(Double.parseDouble(""+(String)fileData.get(10))));// Edu tax
					dataCell15.setCellStyle(colorStyle1);

					HSSFCell dataCell16 = row.createCell(startCell++);
					dataCell16.setCellFormula("N" + (dataCell13.getRowIndex()+1) + "-O" + (dataCell14.getRowIndex()+1) + "-P" + (dataCell15.getRowIndex()+1) ); // INR paid
					dataCell16.setCellStyle(colorStyle1);

					HSSFCell dataCell17 = row.createCell(startCell++);
					dataCell17.setCellFormula("H" + (dataCell7.getRowIndex()+1) + "-Q" + (dataCell16.getRowIndex()+1) + "-K" + (dataCell10.getRowIndex()+1) + "-L" + (dataCell11.getRowIndex()+1));	// INR amt left
					dataCell17.setCellStyle(colorStyle2);
				}
				else
				{
					HSSFCell dataCell6 = row.createCell(startCell++);
					dataCell6.setCellValue("");//IBR Rate
					dataCell6.setCellStyle(style);

					HSSFCell dataCell7 = row.createCell(startCell++);
					dataCell7.setCellValue("");	// INR gross
					dataCell7.setCellStyle(style);

					HSSFCell dataCell8 = row.createCell(startCell++);
					dataCell8.setCellValue(Double.parseDouble((String)fileData.get(35)));// FCY fee
					dataCell8.setCellStyle(colorStyle3);

					HSSFCell dataCell9 = row.createCell(startCell++);
					dataCell9.setCellValue("");	// FC amt to be paid
					dataCell9.setCellStyle(style);

					HSSFCell dataCell10 = row.createCell(startCell++);
					dataCell10.setCellValue("");// FCTT
					dataCell10.setCellStyle(style);

					HSSFCell dataCell11 = row.createCell(startCell++);
					dataCell11.setCellValue("");// Edu tax
					dataCell11.setCellStyle(style);

					HSSFCell dataCell12 = row.createCell(startCell++);
					dataCell12.setCellValue("");// Client rate
					dataCell12.setCellStyle(style);

					HSSFCell dataCell13 = row.createCell(startCell++);
					dataCell13.setCellValue("");// INR payable client
					dataCell13.setCellStyle(style);

					HSSFCell dataCell14 = row.createCell(startCell++);
					dataCell14.setCellValue("");// FCTT
					dataCell14.setCellStyle(style);

					HSSFCell dataCell15 = row.createCell(startCell++);
					dataCell15.setCellValue("");// Edu tax
					dataCell15.setCellStyle(style);

					HSSFCell dataCell16 = row.createCell(startCell++);
					dataCell16.setCellValue(""); // FC amt to be paid
					dataCell16.setCellStyle(style);

					HSSFCell dataCell17 = row.createCell(startCell++);
					dataCell17.setCellValue("");	// INR amt left
					dataCell17.setCellStyle(style);
				}
				
				HSSFCell dataCell18 = row.createCell(startCell++);
				dataCell18.setCellValue((String)fileData.get(14));// Bene Bank   
				dataCell18.setCellStyle(style);

				HSSFCell dataCell19 = row.createCell(startCell++);
				dataCell19.setCellValue((String)fileData.get(15));// Bank Branch Name    
				dataCell19.setCellStyle(style);

				HSSFCell dataCell20 = row.createCell(startCell++);
				dataCell20.setCellValue((String)fileData.get(16));// Purpose of Transaction  
				dataCell20.setCellStyle(style);

				HSSFCell dataCell21 = row.createCell(startCell++);
				dataCell21.setCellValue((String)fileData.get(17));// Beneficiary Account
				dataCell21.setCellStyle(style);

				HSSFCell dataCell22 = row.createCell(startCell++);
				dataCell22.setCellValue((String)fileData.get(18));// IFSC Code  done
				dataCell22.setCellStyle(style);

				HSSFCell dataCell23 = row.createCell(startCell++);
				dataCell23.setCellValue((String)fileData.get(19));// Bene Name
				dataCell23.setCellStyle(style);

				HSSFCell dataCell24 = row.createCell(startCell++);
				dataCell24.setCellValue((String)fileData.get(20));// Beneficiary Address
				dataCell24.setCellStyle(style);				
				
				HSSFCell dataCell25 = row.createCell(startCell++);
				dataCell25.setCellValue((String)fileData.get(21));// City/Town
				dataCell25.setCellStyle(style);

				HSSFCell dataCell26 = row.createCell(startCell++);
				dataCell26.setCellValue((String)fileData.get(22));// Postal Code
				dataCell26.setCellStyle(style);

				HSSFCell dataCell27 = row.createCell(startCell++);
				dataCell27.setCellValue((String)fileData.get(23));// Bene phone
				dataCell27.setCellStyle(style);

				HSSFCell dataCell28 = row.createCell(startCell++);
				dataCell28.setCellValue((String)fileData.get(24));// Remitter Name
				dataCell28.setCellStyle(style);

				HSSFCell dataCell29 = row.createCell(startCell++);
				dataCell29.setCellValue((String)fileData.get(25));//  Remitter Account No  
				dataCell29.setCellStyle(style);

				HSSFCell dataCell31 = row.createCell(startCell++);
				dataCell31.setCellValue((String)fileData.get(26));// Remitter Address
				dataCell31.setCellStyle(style);

				HSSFCell dataCell32 = row.createCell(startCell++);
				dataCell32.setCellValue((String)fileData.get(27));// Beneficiary Address   
				dataCell32.setCellStyle(style);

				HSSFCell dataCell33 = row.createCell(startCell++);
				dataCell33.setCellValue((String)fileData.get(28));//  Town/City 
				dataCell33.setCellStyle(style);

				HSSFCell dataCell34 = row.createCell(startCell++);
				dataCell34.setCellValue((String)fileData.get(29));//  postal
				dataCell34.setCellStyle(style);

				HSSFCell dataCell35 = row.createCell(startCell++);
				dataCell35.setCellValue((String)fileData.get(30));//  SIN
				dataCell35.setCellStyle(style);

				HSSFCell dataCell36 = row.createCell(startCell++);
				dataCell36.setCellValue((String)fileData.get(31));//  Remitter phone
				dataCell36.setCellStyle(style);

				int lastRowIndex  =  rowStartIndex;

				if((i+1)==data.size())
				{
					HSSFRow row1=   sheet.createRow(rowStartIndex);
					
					String display = "";
					DecimalFormat df1 = new DecimalFormat("0");
					DecimalFormat df2 = new DecimalFormat("0.00");
					
					for(int j=0;j<excelData.size();j++ )
					{
						display = "";
						HSSFCell last = row1.createCell(j);
						if(((String)excelData.get(j)).equalsIgnoreCase("transaction wise FC Amount Received"))
						{
							last.setCellFormula("SUM(F" + (firstRowIndex) + ":F" + (lastRowIndex) + ")");
							last.setCellStyle(colorStyle);
						}
						else if(((String)excelData.get(j)).equalsIgnoreCase("IBR Rate from IBL Treasry") && !statusCode.equals("152")  && !statusCode.equals("122"))
							last.setCellStyle(colorStyle);
						else if(((String)excelData.get(j)).equalsIgnoreCase("INR Gross Amount Received") && !statusCode.equals("152")  && !statusCode.equals("122"))
						{
							//display = "2";
							last.setCellFormula("SUM(H" + (firstRowIndex) + ":H" + (lastRowIndex) + ")");
							last.setCellStyle(colorStyle);
						}
						else if(((String)excelData.get(j)).equalsIgnoreCase("Remit Guru FCY Fee"))
						{
							last.setCellFormula("SUM(I" + (firstRowIndex) + ":I" + (lastRowIndex) + ")");
							last.setCellStyle(colorStyle3);
						}
						else if(((String)excelData.get(j)).equalsIgnoreCase("FC Amount to be paid to the Bene") && !statusCode.equals("152")  && !statusCode.equals("122"))
						{
							last.setCellFormula("SUM(J" + (firstRowIndex) + ":J" + (lastRowIndex) + ")");
							last.setCellStyle(colorStyle1);
						}
						else if(((String)excelData.get(j)).equalsIgnoreCase("Client Rate") && !statusCode.equals("152")  && !statusCode.equals("122"))
							last.setCellStyle(colorStyle1);
						else if(((String)excelData.get(j)).equalsIgnoreCase("INR Payable to client") && !statusCode.equals("152")  && !statusCode.equals("122"))
						{
							last.setCellFormula("SUM(N" + (firstRowIndex) + ":N" + (lastRowIndex) + ")");
							last.setCellStyle(colorStyle1);
						}
						else if(((String)excelData.get(j)).equalsIgnoreCase("FCTT") && !statusCode.equals("152")  && !statusCode.equals("122"))
							last.setCellStyle(colorStyle1);
						else if(((String)excelData.get(j)).equalsIgnoreCase("Education Cess tax") && !statusCode.equals("152")  && !statusCode.equals("122"))
							last.setCellStyle(colorStyle1);
						else if(((String)excelData.get(j)).equalsIgnoreCase("INR Paid to the bene after tax deduction") && !statusCode.equals("152")  && !statusCode.equals("122"))
						{
							last.setCellFormula("SUM(Q" + (firstRowIndex) + ":Q" + (lastRowIndex) + ")");
							last.setCellStyle(colorStyle1);
						}
						else if(((String)excelData.get(j)).equalsIgnoreCase("INR Net Amount left after payment to bene") && !statusCode.equals("152")  && !statusCode.equals("122"))
						{
							last.setCellFormula("SUM(R" + (firstRowIndex) + ":R" + (lastRowIndex) + ")");
							last.setCellStyle(colorStyle2);
						}
						else
						{
							display = "";
							last.setCellStyle(style1);
						}

						//HSSFCell last = row1.createCell(j);
						//last.setCellValue(display);//0 
						//last.setCellStyle(style1);

						if(((String)excelData.get(j)).equalsIgnoreCase("Tracking Number") || ((String)excelData.get(j)).equalsIgnoreCase("transaction wise FC Amount Received") || ((String)excelData.get(j)).equalsIgnoreCase("INR Gross Amount Received") || ((String)excelData.get(j)).equalsIgnoreCase("FC Amount to be paid to the Bene") || ((String)excelData.get(j)).equalsIgnoreCase("Education Cess tax on on overall conversion") || ((String)excelData.get(j)).equalsIgnoreCase("INR Paid to the bene after tax deduction") || ((String)excelData.get(j)).equalsIgnoreCase("INR Net Amount left after payment to bene"))
							sheet.setColumnWidth(j, 5000);
						else if(((String)excelData.get(j)).equalsIgnoreCase("IBR Rate from IBL Treasry") || ((String)excelData.get(j)).equalsIgnoreCase("FCTT on the overall conversion"))
							sheet.setColumnWidth(j, 4000);
						else if(((String)excelData.get(j)).equalsIgnoreCase("Remit Guru FCY Fee") || ((String)excelData.get(j)).equalsIgnoreCase("Education Cess tax"))
							sheet.setColumnWidth(j, 3000);	
						else
							sheet.autoSizeColumn(j);
					}
				}
			}
		}
		catch( Exception ex )
		{ 
		  Logger.log("Error in creating FileExcel :: writeToFileExcelINDB", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", ex, Logger.CRITICAL, (String)userSelectedData.get(0));
		}

		/** new sheet **/
		
		try
		{			
			HSSFSheet sheet =  hwb.createSheet((String)userSelectedData.get(0)+" Hold");

			int rowStartIndex = 4;
			double sourceAmountTotal	= 0.0;
			double clientRateTotal		= 0.0;
			double cnvrsnRateTotal		= 0.0;
			double grossTotal			= 0.0;
			double serviceTaxTotal		= 0.0;
			double educationCessTotal	= 0.0;
			double totalFXTotal			= 0.0;
			double netAmountTotal		= 0.0;
			int avgCount				= 0;

			// Style the cell with borders all around.
			HSSFCellStyle style1 = hwb.createCellStyle();
			HSSFFont font1 = hwb.createFont();

			font1.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
			style1.setFont(font1);
			style1.setBorderBottom(HSSFCellStyle.BORDER_MEDIUM);
			style1.setBottomBorderColor(HSSFColor.BLACK.index);
			style1.setBorderLeft(HSSFCellStyle.BORDER_MEDIUM);
			style1.setLeftBorderColor(HSSFColor.BLACK.index);
			style1.setBorderRight(HSSFCellStyle.BORDER_MEDIUM);
			style1.setRightBorderColor(HSSFColor.BLACK.index);
			style1.setBorderTop(HSSFCellStyle.BORDER_MEDIUM);
			style1.setTopBorderColor(HSSFColor.BLACK.index);

			// Style the cell with borders all around.
			HSSFCellStyle style2 = hwb.createCellStyle();
			HSSFFont font2 = hwb.createFont();

			font2.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
			style2.setFont(font2);
			style2.setBorderBottom(HSSFCellStyle.BORDER_MEDIUM);
			style2.setBottomBorderColor(HSSFColor.BLACK.index);
			style2.setBorderLeft(HSSFCellStyle.BORDER_MEDIUM);
			style2.setLeftBorderColor(HSSFColor.BLACK.index);
			style2.setBorderRight(HSSFCellStyle.BORDER_MEDIUM);
			style2.setRightBorderColor(HSSFColor.BLACK.index);
			style2.setBorderTop(HSSFCellStyle.BORDER_MEDIUM);
			style2.setTopBorderColor(HSSFColor.BLACK.index);
			style2.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND );
			style2.setFillForegroundColor(HSSFColor.RED.index); //HSSFColor.WHITE
			//style2.setFillForegroundColor(HSSFColor.WHITE.index); //HSSFColor.WHITE
			
			HSSFPalette palette = hwb.getCustomPalette();
			palette.setColorAtIndex(HSSFColor.RED.index, (byte) 254, (byte) 46, (byte) 46);	// red, green, blue (0-255)
			
			//sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1)); 

			HSSFRow rowhead1=   sheet.createRow(0);
			HSSFCell cell01 = rowhead1.createCell( 0);
			cell01.setCellValue("Name: Remit Guru");//0 
			cell01.setCellStyle(style2);

			HSSFRow rowhead2=   sheet.createRow(1);
			HSSFCell cell02 = rowhead2.createCell( 0);
			cell02.setCellValue("Account : 00013564403125");//0 
			cell02.setCellStyle(style2);

			HSSFRow rowhead3=   sheet.createRow(2);
			HSSFCell cell03 = rowhead3.createCell( 0);
			cell03.setCellValue("Country : "+ (countryCode.equals("GB") ? "UK" : countryCode) );//0 
			cell03.setCellStyle(style2);

			ArrayList excelData = new ArrayList();

			excelData.add("Sr No.");	
			excelData.add("Date of Receipt");
			excelData.add("Tracking Number");
			excelData.add("Source Currency");
			excelData.add("Source Amount");
			excelData.add("Reason for Hold");//7

			HSSFRow rowhead=   sheet.createRow(rowStartIndex++);
						
			for (int i=0;i< excelData.size();i++ )
			{
				HSSFCell cell0 = rowhead.createCell(i);
				cell0.setCellValue((String)excelData.get(i));//0 
				cell0.setCellStyle(style1);
				sheet.autoSizeColumn(i);
			}
			 // Style the cell with borders all around.
			HSSFCellStyle style = hwb.createCellStyle();
			HSSFFont font = hwb.createFont();

			font.setBoldweight(HSSFFont.BOLDWEIGHT_NORMAL);
			style.setFont(font);
			style.setBorderBottom(HSSFCellStyle.BORDER_THIN);
			style.setBottomBorderColor(HSSFColor.BLACK.index);
			style.setBorderLeft(HSSFCellStyle.BORDER_THIN);
			style.setLeftBorderColor(HSSFColor.BLACK.index);
			style.setBorderRight(HSSFCellStyle.BORDER_THIN);
			style.setRightBorderColor(HSSFColor.BLACK.index);
			style.setBorderTop(HSSFCellStyle.BORDER_THIN);
			style.setTopBorderColor(HSSFColor.BLACK.index);

			ArrayList txnData = new ArrayList();
			ArrayList txnInfo = new ArrayList();
			
			try
			{
				txnInfo.add((String)userSelectedData.get(0));	//Group Id
				txnInfo.add((String)userSelectedData.get(1)); //Send Country
				txnInfo.add((String)userSelectedData.get(2)); //Send Currency
				txnInfo.add((String)userSelectedData.get(3)); //Send Mode 
				txnInfo.add((String)userSelectedData.get(4)); //Receive Country
				txnInfo.add((String)userSelectedData.get(5)); //Receive Currency
				txnInfo.add((String)userSelectedData.get(6)); //Txn Status
				txnInfo.add(""); //criteria
				
				com.api.remitGuru.web.controller.TransactionReconciliationController txnReconciliationCntrl = new com.api.remitGuru.web.controller.TransactionReconciliationController();				

				txnData = txnReconciliationCntrl.getTxnRiskDecisionReconMakerRecords(txnInfo);//txnReconciliationCntrl

				Logger.log("txnInfo "+txnInfo.toString()+"\n"+txnData.size(), "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", null, Logger.INFO, (String)userSelectedData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTxnRiskDecisionReconMakerRecords", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", t, Logger.CRITICAL, (String)userSelectedData.get(0));
			}

			int countRgtn = 0;

			if (txnData != null && txnData.size() > 0)
			{
				for (int i=0;i<txnData.size();i++)
				{
					String [] temp	= (String [])txnData.get(i);
					
					if((temp[26] == null || temp[26].equals("") || temp[22].equals("U")))
						continue;

					countRgtn++;
					int startCell = 0;
					avgCount++;
					
					HSSFRow row =   sheet.createRow(rowStartIndex++);

					HSSFCell dataCell00 = row.createCell(startCell++);
					dataCell00.setCellValue(""+(countRgtn));
					dataCell00.setCellStyle(style);

					DateFormat df = new SimpleDateFormat("dd MMM yyyy");
					DateFormat df1 = new SimpleDateFormat("dd-MM-yyyy");
					Date thedate = null;
					try 
					{
						 thedate = df.parse(temp[11].split("@")[0]);
					} 
					catch (Exception e)
					{
						Logger.log("Error in parsingDate", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", e, Logger.CRITICAL, (String)userSelectedData.get(0));
					}

					String processingDate1 = df1.format(thedate);

					
					HSSFCell dataCell0 = row.createCell(startCell++);
					dataCell0.setCellValue(processingDate1);//Date of Receipt
					dataCell0.setCellStyle(style);
					
					HSSFCell dataCell1 = row.createCell(startCell++);
					dataCell1.setCellValue((String)userSelectedData.get(0)+temp[0]); //Tracking Number
					dataCell1.setCellStyle(style);
					//HSSFCellUtil.setAlignment(dataCell1, hwb, HSSFCellStyle.ALIGN_RIGHT);
									
					HSSFCell dataCell3 = row.createCell(startCell++);
					dataCell3.setCellValue(temp[9]);//Source Currency
					dataCell3.setCellStyle(style);

					double sAmount = Double.parseDouble(temp[10]);
					sourceAmountTotal = sourceAmountTotal + sAmount;
					

					HSSFCell dataCell4 = row.createCell(startCell++);
					dataCell4.setCellValue(temp[10]);//Source Amount
					dataCell4.setCellStyle(style);				

					HSSFCell dataCell5 = row.createCell(startCell++);
					dataCell5.setCellValue("KYC Pending");//Reason for Hold
					dataCell5.setCellStyle(style);
				}

				if (countRgtn != 0)
				{
					HSSFRow rowLast=   sheet.createRow(rowStartIndex++);
					
					for (int x=0;x< excelData.size();x++ )
					{
						HSSFCell cellLast = rowLast.createCell(x);
						cellLast.setCellValue("");//0 
						cellLast.setCellStyle(style);
						//sheet.autoSizeColumn(i);
					}
				}
			}
			
			if(countRgtn == 0)
			{
				for (int z=0;z< 5;z++ )
				{
					HSSFRow rowLast =   sheet.createRow(rowStartIndex++);
					
					for (int x=0; x<excelData.size(); x++)
					{
						HSSFCell cellLast = rowLast.createCell(x);
						//cellLast.setCellValue("");//0 
						cellLast.setCellValue(x==0 ? ""+(z+1):"");//0
						cellLast.setCellStyle(style);
						//sheet.autoSizeColumn(i);
					}
				}
			}
			
			HSSFRow row1 =   sheet.createRow(rowStartIndex);

			String display = "";
			DecimalFormat df1 = new DecimalFormat("0");
			DecimalFormat df2 = new DecimalFormat("0.00");
			
			for (int j=0;j<excelData.size();j++ )
			{
				display = "";
				if (((String)excelData.get(j)).equalsIgnoreCase("Date of Receipt"))
					display = "TOTAL";
				else if (((String)excelData.get(j)).equalsIgnoreCase("Source Amount"))
					display =  df2.format(Double.parseDouble(""+sourceAmountTotal));
				else
					display = "";

				HSSFCell last = row1.createCell(j);
				last.setCellValue(display);//0 
				last.setCellStyle(style1);
				
				if (((String)excelData.get(j)).equalsIgnoreCase("Tracking Number"))
					sheet.setColumnWidth(j, 5000);
				else
					sheet.autoSizeColumn(j);
			}

			//sheet.setSelected(true);
		}
		catch ( Exception ex )
		{ 
		  Logger.log("Error in creating FileExcel :: writeToFileExcelINDB", "DisbursementFileGenerateController.java", "DisbursementFileGenerateController", ex, Logger.CRITICAL, (String)userSelectedData.get(0));
		}

		return hwb;
	}
	
	public ArrayList calculateServiceTax(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String amountINR) throws Throwable {
		
		if (dfgh == null) {
			doLookUp();
		}

		return dfgh.calculateServiceTax( groupId, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, amountINR, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getDisbursementExcelFileData(ArrayList fileGenerateInfo)throws Throwable {
		
		if (dfgh == null) {
			doLookUp();
		}

		return dfgh.getDisbursementExcelFileData(fileGenerateInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionDebitExcelFileData(ArrayList disbursementData) throws Throwable {
		
		if (dfgh == null) {
			doLookUp();
		}

		return dfgh.getTransactionDebitExcelFileData(disbursementData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDisbursementExcelFileDataPull(ArrayList txnData, ArrayList userData) throws Throwable {
		
		if (dfgh == null) {
			doLookUp();
		}

		return dfgh.getDisbursementExcelFileDataPull(txnData,userData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getDisbursementExcelFileDataKKBK(ArrayList fileGenerateInfo) throws Throwable {
		
		if (dfgh == null) {
			doLookUp();
		}

		return dfgh.getDisbursementExcelFileDataKKBK(fileGenerateInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getTransactionDebitExcelFileDataKKBK(ArrayList disbursementData) throws Throwable {
		
		if (dfgh == null) {
			doLookUp();
		}

		return dfgh.getTransactionDebitExcelFileDataKKBK(disbursementData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
}
