package com.api.remitGuru.component.domain;


import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class CreateDisbursementFileINDB extends CreateDisbursementFile 
{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public CreateDisbursementFileINDB(){

		repository = new SQLRepository();
	}
	
	public String downloadFile(ArrayList fileGenerateInfo)
	{
		ArrayList disbursementData = new ArrayList();
		ArrayList data = new ArrayList();
		String fileString = "";
		
		try
		{
			disbursementData = getDisbursementFileData(fileGenerateInfo);
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFile :: getTransferFileData()", "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}
		
		try
		{
			if(disbursementData!= null && disbursementData.size() >0)
			{
				data = getTransactionDebitFileData(disbursementData, fileGenerateInfo);
				fileString = writeToFile(data);
			}
			else
			{
				Logger.log("No Record Found for fileGenerateInfo : " + fileGenerateInfo, "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", null, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFile :: process disbursementData", "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}

		disbursementData = null;
		data = null;

		return fileString;
	}
	
	
	
	/**********************************************************************************

	*  Method Description:	This method is responsible for retrieving Transaction Data  
							(Debit) in the Indus IND Bank Format for Indus IND Bank

	*  Method List: getTransactionDebitFileData()

	*  List of JSPs associated with this class: ***none***

	*  Created Date:5/3/2012

	*  Version: 

	*  Author: 

	***********************************************************************************/

	public ArrayList getTransactionDebitFileData(ArrayList disbursementData, ArrayList fileGenerateInfo) throws Throwable	{

		ArrayList fileData = new ArrayList();
		ArrayList userData = null;
		
		RGUtil rgUtil = new RGUtil();
		
		DateFormat df = new SimpleDateFormat("MM-dd-yyyy");
		String processingDate = df.format(new java.util.Date());
		String exchangeId = "";
		
		if(disbursementData != null && disbursementData.size() > 0)
		{
			String [] tempArr = (String [])disbursementData.get(0);
			exchangeId = tempArr[1].equals("GB") ? "REMG" : tempArr[1].equals("CA") ? "REMC" : "";
		}
		String rgtn = "", amount = "", rgtnCount = "0"; 

		Map<String, String> purposeMap = new HashMap<String, String>();
		purposeMap.put("Savings in NRE Account", "P101");
		purposeMap.put("Education (Tuition, Boarding etc.)", "P106");
		purposeMap.put("Family Maintenance", "P102");
		purposeMap.put("Loan Repayment", "P118");
		purposeMap.put("Savings Own Account", "P102");
		purposeMap.put("Medical Expenses", "P107");
		purposeMap.put("Gifts", "P114");
		purposeMap.put("Employee Compensation", "P115");
		purposeMap.put("Insurance Premium", "P103");
		purposeMap.put("Real Estate Purchase", "P116");
		purposeMap.put("For goods/services", "P111");
		purposeMap.put("Towards Hotel Accommodation", "P108");
		purposeMap.put("Travel Expenses", "P109");
		
		purposeMap.put("Investment in Shares/Debentures", "P104");
		purposeMap.put("Purchase of residential flat", "P105");
		purposeMap.put("Tax Payments", "P112");
		purposeMap.put("EMI Payments", "P113");
		purposeMap.put("Interest on Loans", "P117");

		purposeMap.put("Trade Transactions", "P110");	// Pending Approval
		purposeMap.put("Utility Payments", "P111");
		
        userData = new ArrayList();
		
		//Header Record
        userData.add("1");
        userData.add(exchangeId + (String)fileGenerateInfo.get(3));
        userData.add(processingDate);
        userData.add(disbursementData.size());

        Logger.log("Header userData : " + userData, "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

        fileData.add(userData);

		for (int i = 0;i < disbursementData.size(); i++)
		{
			String [] temp = (String [])disbursementData.get(i);
			rgtn		= temp[0];
			amount		= temp[35];
			rgtnCount	= (temp[61] == null ? "0" : temp[61]);		
			
			if(Integer.parseInt("" + rgtnCount) > 1)
			{
				//rgtn = "RC" + (Integer.parseInt("" + rgtnCount) - 1) + "_" + rgtn;
				rgtn = ((char)(Integer.parseInt("" + rgtnCount) + 63)) + rgtn;
			}			

			if(amount.substring(amount.indexOf('.')+1,amount.length()).length() > 2)
			{
				amount = amount.substring(0,amount.indexOf('.'));
			}
			
			DecimalFormat df1 = new DecimalFormat("0.00");
			amount = df1.format(Double.parseDouble(""+amount));

			userData = new ArrayList();
			
			userData.add("2");
			userData.add(processingDate);		// Transaction Date
			userData.add(rgtn);					// Exchange House Reference Number

			Logger.log("userData1 : " + userData, "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			userData.add("");					//Customer Code
			userData.add(rgUtil.checkMaxLength(temp[8] + " " + temp[9], 35));		//Customer Name
			userData.add("");					//Customer Nationality

			Logger.log("userData2 : " + userData, "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", null, Logger.INFO,(String)fileGenerateInfo.get(0));

			String address[] = rgUtil.splitInParts(temp[14] + " " + temp[15] + " " + temp[16] + " " + temp[17],35);

			userData.add(address[0].replaceAll("\\s+"," "));			//Customer Address 1
			
			if(address.length > 1)
			{
				address[1] = address[1].replaceAll("\\s+"," ");
				
				if(address[1].length() < 6)
				{
					userData.add(address[1] + " " + temp[62]); //Customer Address 2
				}
				else
				{
					userData.add(address[1]); //Customer Address 2
				}
			}
			else
			{
				userData.add(temp[62]); //Customer Address 2
			}			

			Logger.log("userData3 : " + userData, "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			userData.add(rgUtil.checkMaxLength((temp[18].replaceAll(","," ")), 35));		//City
			userData.add(rgUtil.checkMaxLength(temp[20], 35));		//State
			userData.add(temp[62]);									//Country
			userData.add("");										//Zip code
			userData.add("");										//Customer Telephone No.
			userData.add("");										//Customer E-mail

			Logger.log("userData4 : " + userData, "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));			

			if(temp[52] != null && !temp[52].equals(""))
			{
				userData.add(rgUtil.checkMaxLength(temp[52], 30));	//Customer PIN (Personal Identification Number) 
				userData.add("1");									//Type of PIN 
			}
			else if(temp[53] != null && !temp[53].equals(""))
			{
				userData.add(rgUtil.checkMaxLength(temp[53], 30));	//Customer PIN (Personal Identification Number) 
				userData.add("2");									//Type of PIN 
			}
			else if(temp[54] != null && !temp[54].equals(""))
			{
				userData.add(rgUtil.checkMaxLength(temp[54], 30));	//Customer PIN (Personal Identification Number) 
				userData.add("3");									//Type of PIN 
			}
			else if(temp[63] != null && !temp[63].equals(""))
			{
				userData.add(rgUtil.checkMaxLength(temp[63], 30));	//Customer PIN (Personal Identification Number) 
				userData.add("SIN");								//Type of PIN 
			}
			else if((temp[64] != null && !temp[64].equals("")) && (temp[65] != null && !temp[65].equals("")))
			{
				userData.add(rgUtil.checkMaxLength(temp[65], 30));	//Customer PIN (Personal Identification Number) 
				userData.add(rgUtil.checkMaxLength(temp[64], 20));	//Type of PIN 
			}
			else
			{
				userData.add("");							//Customer PIN (Personal Identification Number) 
				userData.add("");							//Type of PIN 
			}
			
			Logger.log("userData5 : " + userData, "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			userData.add("");								//Place of Issue
			userData.add("");								//Date of Issue
			userData.add("");								//Expiry Date
			userData.add(purposeMap.get(temp[39]) == null ? temp[39] : purposeMap.get(temp[39])); //"P102");				//Purpose Code
			
			Logger.log("userData6 : " + userData, "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			userData.add("");								//Beneficiary Code
			userData.add(rgUtil.checkMaxLength(temp[30] + " " + temp[32], 35));		//Beneficiary Name Receiver First Name + Last Name 
			userData.add("");								//Beneficiary Address 1
			userData.add("");								//Beneficiary Address 2
			userData.add("");								//Beneficiary City
			userData.add("");								//Beneficiary State
			userData.add("INDIA");							//Beneficiary Country
			userData.add("");								//Beneficiary Zip
			userData.add("");								//Telephone
			userData.add("");								//E-mail

			Logger.log("userData7 : " + userData, "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			if(temp[37] != null)
				userData.add(rgUtil.checkMaxLength(temp[37], 20));		//Beneficiary Bank A/c Number check for IndusIND
			else
				userData.add("");			
			
			if(temp[36] != null)
				userData.add(rgUtil.checkMaxLength(temp[36], 50));		//Beneficiary Bank Name        Receiver Bank Name 
			else
				userData.add("");		
		
			if(temp[55] != null)
				userData.add(rgUtil.checkMaxLength(temp[55], 50));		//Beneficiary Bank Branch Name Receiver Bank Branch 
			else
				userData.add("");
			
			if(temp[56] != null)
				userData.add(rgUtil.checkMaxLength(temp[56], 35));		//Beneficiary Bank City		   Receiver Bank city 
			else
				userData.add("");
			
			if(temp[57] != null)
				userData.add(rgUtil.checkMaxLength(temp[57], 35));		//Beneficiary Bank State       Receiver Bank State 
			else
				userData.add("");

			userData.add("INDIA");							//Beneficiary Bank Country

			Logger.log("userData8 : " + userData, "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			userData.add("");								//Delivery Address 1
			userData.add("");								//Delivery Address 2
			userData.add("");								//Delivery City
			userData.add("");								//Delivery State
			userData.add("");								//Delivery Country
			userData.add("");								//Delivery Zip
			userData.add("");								//Delivery Telephone
			userData.add("");								//Delivery E-mail
			userData.add("");								//Delivery Landmark

			Logger.log("userData9 : " + userData, "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			if(temp[36] != null && temp[36].equals("INDUSIND BANK LTD"))
				userData.add("1");							//Product Type need 
			else
				userData.add("3");							//Product Type need 

			userData.add(amount);							//Origin. Amount
			userData.add("0.00");							//Origin. Charge 
			userData.add("INR");							//Destination Currency Code
			userData.add(amount);							//Destination Amount 
			userData.add("1.00");							//Exchange Rate

			Logger.log("userData10 : " + userData, "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			userData.add(exchangeId);						//Principal Exchange ID
			userData.add(temp[1].equals("GB") ? "UK" : temp[1]);								//Origin. Country Code	
			userData.add("");								//Origin. Agent Code
			userData.add("");								//Origin. Agent Branch Code
			userData.add(EnvProperties.getValue("INDUS_SPEED_REMIT_USERID_" + temp[1]) == null ? "" : EnvProperties.getValue("INDUS_SPEED_REMIT_USERID_" + temp[1]));				//UserID
			userData.add("INR");							//Origin. Currency Code
			userData.add("IN");								//Destination Country Code
			userData.add("");								//Correspondent Code
			userData.add("");								//Correspondent Branch Code

			if(EnvProperties.getValue("INDUS_SPEED_REMIT_USERID_" + temp[1]) == null)
				Logger.log("In getTransactionDebitFileData(): Value not found in globalremit.xml for INDUS_SPEED_REMIT_USERID_" + temp[1], "CreateDisbursementFileINDB.java", "MissingKeys", null, Logger.INFO, (String)fileGenerateInfo.get(0));
			
			if(temp[38] != null)
				userData.add(temp[38]);						//IFSC Code 
			else
				userData.add("");

			userData.add("");								//Delivery Location
			userData.add("");								//Delivery Location State			
			
			//userData.add("");								//Dummy
		
			Logger.log("userData : " + userData, "CreateDisbursementFileINDB.java", "CreateDisbursementFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));
			
			fileData.add(userData);
		}
		
		rgUtil = null;
		userData = null;
		processingDate = null;

		return fileData;		
	}

	public String writeToFile(ArrayList data)throws Throwable {
		
		//String eol = System.getProperty("line.separator");
		int arrayLen = data.size();
		String fileData = "";
		for (int i = 0;i < arrayLen;i++ )
		{
			ArrayList recordData = (ArrayList)data.get(i);
			int recordDataSize = recordData.size();

			for (int j = 0;j < recordDataSize ;j++ )
			{
				fileData += ""+recordData.get(j)+"";

				if (j != recordDataSize - 1)
				{
					fileData += "|";
				}
				else
				{
					if (i != arrayLen - 1)
					{
						//fileData +=  "|" + "end" + eol;
						fileData +=  "|" + "\r\n";
						//fileData += "|" + "<br>";
					}
					else
					{						
						fileData +=  "|";
					}
				}
			}
		} 

		return fileData;
	}
}
