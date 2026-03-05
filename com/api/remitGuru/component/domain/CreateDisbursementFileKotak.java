package com.api.remitGuru.component.domain;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class CreateDisbursementFileKotak extends CreateDisbursementFile {
	

	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public CreateDisbursementFileKotak(){

		repository = new SQLRepository();
	}
	
	public String downloadFile(ArrayList fileGenerateInfo)
	{
		ArrayList disbursementData = new ArrayList();
		ArrayList data = new ArrayList();
		String fileString = "", fileType = "";
		
		try
		{
			fileType = (String)fileGenerateInfo.get(4);
			
			if(fileType.equals("NEFT_BENEFITS"))
			{
				fileGenerateInfo.set(4, "NEFT");
				disbursementData = getDisbursementFileDataWithBenefits(fileGenerateInfo);
			}
			else
			{
				disbursementData = getDisbursementFileData(fileGenerateInfo);
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFile :: getTransferFileData()", "CreateDisbursementFileKotak.java", "CreateDisbursementFileKotak", t, Logger.CRITICAL,(String)fileGenerateInfo.get(0));
		}
		
		try
		{
			if(disbursementData != null && disbursementData.size() >0)
			{
				if(fileType.equals("NEFT_BENEFITS"))
					data = getTransactionDebitFileData(disbursementData, fileGenerateInfo);
				else
					data = getTransactionDebitNeftFileData(disbursementData, fileGenerateInfo);
				
				fileString = writeToFile(data);
			}
			else
			{
				Logger.log("No Record Found for fileGenerateInfo : " + fileGenerateInfo, "CreateDisbursementFileKotak.java", "CreateDisbursementFileKotak", null, Logger.CRITICAL,(String)fileGenerateInfo.get(0));
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFile :: process disbursementData", "CreateDisbursementFileKotak.java", "CreateDisbursementFileKotak", t, Logger.CRITICAL,(String)fileGenerateInfo.get(0));
		}

		disbursementData = null;
		data = null;

		return fileString;
	}
	
	/**********************************************************************************

	*  Method Description:	This method is responsible for retrieving Transaction Data  
							(Debit) in the Kotak Bank Format for Kotak Bank

	*  Method List: getTransactionDebitFileData()

	*  List of JSPs associated with this class: ***none***

	*  Created Date:5/3/2012

	*  Version: 

	*  Author: 

	***********************************************************************************/

	public ArrayList getTransactionDebitFileData(ArrayList disbursementData, ArrayList fileGenerateInfo) throws Throwable	{

		ArrayList fileData = new ArrayList();
		ArrayList userData = new ArrayList();

		userData.add("Client_Code");
		userData.add("Product_Code");
		userData.add("Payment_Type");
		userData.add("Payment_Ref_No.");
		userData.add("Payment_Date");
		userData.add("Dr_Ac_No");
		userData.add("Amount");
		userData.add("Beneficiary_Code");
		userData.add("Beneficiary_Name");
		userData.add("IFSC Code");
		userData.add("Beneficiary_Acc_No");
		userData.add("Beneficiary_Email");
		userData.add("Beneficiary_Mobile");
		userData.add("Debit_Narration");
		userData.add("Credit_Narration");
		userData.add("Enrichment_1");
		userData.add("Enrichment_2");
		
		fileData.add(userData);
		
		DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
		String paymentDate = df.format(new java.util.Date());		

		String rgtn = "", amount = ""; 
        		
		for (int i = 0;i < disbursementData.size(); i++)
		{
			String [] temp = (String [])disbursementData.get(i);
			rgtn		= temp[0];
			amount		= temp[61];
			
		/*	if(amount.substring(amount.indexOf('.')+1,amount.length()).length() > 2)
				amount = amount.substring(0,amount.indexOf('.'));
		*/	
			DecimalFormat df1 = new DecimalFormat("0.00");
			amount = df1.format(Double.parseDouble(""+amount));

			userData = new ArrayList();
			
			userData.add("AVENT");		//Client code
			userData.add("RPAY");		//Product code
			if(temp[36] != null && temp[36].equals("KOTAK MAHINDRA BANK") || temp[36].equals("ING VYSYA BANK LTD"))
				userData.add("IFT");		//Payment Type
			else
				userData.add("NEFT");		//Payment Type
			userData.add(checkMaxLength(rgtn, 15));			//Payment Reference Number

			userData.add(paymentDate);		//Payment Date
			userData.add("1511171449");		//Debit Account No.
			userData.add(amount);			//Amount
		
			userData.add("");				//Beneficiary_Code
			userData.add(checkMaxLength(temp[30] + " " + temp[32], 120));	//Beneficiary_Name

			userData.add(temp[38] == null ? "" : checkMaxLength(temp[38], 11));		//IFSC Code 

			userData.add(temp[37] == null ? "" : checkMaxLength(temp[37], 20));		//Beneficiary Bank A/c Number check for Kotak
			
			userData.add("");			//Beneficiary E-mail
			userData.add("");			//Beneficiary Mobile
			
			userData.add("ORP Reward - "+rgtn);			//Debit Narration
			userData.add("ORP Reward");			//Credit Narration

			// merchant specific
			userData.add("");						//Enrichment 1 
			userData.add("");						//Enrichment 2

			Logger.log("userData : " + userData, "CreateDisbursementFileKotak.java", "CreateDisbursementFileKotak", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			fileData.add(userData);
		}
		
		userData = null;
		paymentDate = null;

		return fileData;		
	}
	
	public ArrayList getTransactionDebitNeftFileData(ArrayList disbursementData, ArrayList fileGenerateInfo) throws Throwable {

		ArrayList fileData = new ArrayList();
		ArrayList userData = new ArrayList();
		
		DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
		String paymentDate = df.format(new java.util.Date());
		
		Map<String, String> purposeMap = new HashMap<String, String>();
		purposeMap.put("Family Maintenance", "FAMILY_MAINTENANCE");
		purposeMap.put("Savings Own Account", "TRANSFER_FROM_SELF");
		purposeMap.put("Insurance Premium", "PAYMENTS_FOR_PREMIUM");
		purposeMap.put("Loan Repayment", "EMI_PAYMENTS_FOR_REPAYMENT_OF_LOANS");
		purposeMap.put("Education (Tuition, Boarding etc.)", "TUITION_FEE");
		purposeMap.put("Real Estate Purchase", "PAYMENTS_FOR_PURCHASE_OF_RESIDENTIAL_PROPERTY");
		purposeMap.put("Savings in NRE Account", "TRANSFER_FROM_SELF");
		purposeMap.put("Medical Expenses", "PAYMENT_FOR_MEDICAL_TREATMENT_OF_DEPENDENTS");
		purposeMap.put("Towards Hotel Accommodation", "PAYMENT_TOWARDS_HOTEL_ACCOMODATION");
		purposeMap.put("Travel Expenses", "PAYMENTS_FOR_TRAVEL");		

		String rgtn = "", amount = "", senderAdd = "", beneAccType = "", rgtnCount = "0";
		String debitAccNo = EnvProperties.getPropertyValue("RG_Kotak_NEFT_Disb_Debit_AccNo") == null ? "" : EnvProperties.getPropertyValue("RG_Kotak_NEFT_Disb_Debit_AccNo"); 
        		
		for (int i = 0;i < disbursementData.size(); i++)
		{
			String [] temp = (String [])disbursementData.get(i);
			rgtn	  = temp[67];
			amount	  = temp[35];
			senderAdd = (temp[14] + " " + temp[15] + " " + temp[16] + " " + temp[17] + " " + temp[18] + " " + temp[19] + " " + temp[20] + " " + temp[21]).replaceAll("[^a-zA-Z0-9]", " ").replaceAll("\\s+", " ");
			beneAccType = temp[66].equals("S") || temp[66].equals("NO") ? "SAVING" : temp[66].equals("N") ? "NRE" : "CURRENT";
			rgtnCount	= (temp[61] == null ? "0" : temp[61]);
			
			DecimalFormat df1 = new DecimalFormat("0.00");
			amount = df1.format(Double.parseDouble(""+amount));
			
			if(Integer.parseInt("" + rgtnCount) > 1)
			{
				rgtn = ((char)(Integer.parseInt("" + rgtnCount) + 63)) + rgtn;
			}

			userData = new ArrayList();

			userData.add(checkMaxLength(EnvProperties.getPropertyValue("RG_Kotak_NEFT_Disb_Client_Code"), 10));		//Client Code
			userData.add("NETPAY");		//Product Code
			if(temp[36] != null && temp[36].equals("KOTAK MAHINDRA BANK") || temp[36].equals("ING VYSYA BANK LTD"))
				userData.add("IFT");		//Payment Type
			else
				userData.add("NEFT");		//Payment Type
			userData.add(checkMaxLength(rgtn, 20));			//Payment Reference Number

			userData.add(paymentDate);		//Payment Date
			userData.add(checkMaxLength(debitAccNo, 15));		//Debit A/c No.
			userData.add(amount);			//Amount

			userData.add("M");		//Bank Code Indicator
			userData.add("");		//Blank Field

			userData.add(checkMaxLength(temp[30] + " " + temp[32], 40));	//Beneficiary Name
			userData.add("");		//Blank Field

			userData.add(temp[38] == null ? "" : checkMaxLength(temp[38], 11));		//Beneficiary Branch / IFSC Code 
			userData.add(temp[37] == null ? "" : checkMaxLength(temp[37], 20));		//Beneficiary Bank A/c Number check for Kotak

			userData.add("");		//Blank Field
			userData.add("");		//Blank Field
			userData.add("");		//Blank Field
			userData.add("");		//Blank Field
			userData.add("");		//Blank Field
			userData.add("");		//Blank Field
			userData.add("");		//Blank Field
			userData.add("");		//Blank Field

			userData.add(checkMaxLength(temp[8] + " " + temp[9], 35));		//Remitter
			userData.add(beneAccType);		//Bene A/c Type
			userData.add(checkMaxLength(senderAdd, 70));	//Remitter Address

			userData.add(checkMaxLength(debitAccNo, 210));		//Remitter A/c No.
			userData.add(checkMaxLength(purposeMap.get(temp[39]) == null ? (temp[39].replaceAll("\\s+", "_")).toUpperCase() : purposeMap.get(temp[39]), 210));		//Remit Purpose

			userData.add("");		//Blank Field
			userData.add("");		//Blank Field
			
			Logger.log("userData : " + userData, "CreateDisbursementFileKotak.java", "CreateDisbursementFileKotak", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			fileData.add(userData);
		}
		
		userData = null;
		paymentDate = null;

		return fileData;		
	}

	public String checkMaxLength(String data, int len)
	{
		return data.length() > len ? data.substring(0,len) : data;
	}

	public String writeToFile(ArrayList data)throws Throwable {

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
					fileData += "~";
				}
				else
				{
					if (i != arrayLen - 1)
					{
						fileData += "~" + "\r\n";
					}
					else
						fileData += "~";
				}
			}
		} 

		return fileData;
	}

}
