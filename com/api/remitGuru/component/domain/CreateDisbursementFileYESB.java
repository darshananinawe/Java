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

public class CreateDisbursementFileYESB extends CreateDisbursementFile {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public CreateDisbursementFileYESB(){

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
			Logger.log("Error in downloadFile :: getTransferFileData()", "CreateDisbursementFileYESB.java", "CreateDisbursementFileYESB", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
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
				Logger.log("No Record Found for fileGenerateInfo : " + fileGenerateInfo, "CreateDisbursementFileYESB.java", "CreateDisbursementFileYESB", null, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFile :: process disbursementData", "CreateDisbursementFileYESB.java", "CreateDisbursementFileYESB", t, Logger.CRITICAL,(String)fileGenerateInfo.get(0));
		}

		disbursementData = null;
		data = null;

		return fileString;
	}
	
	public ArrayList getTransactionDebitFileData(ArrayList disbursementData, ArrayList fileGenerateInfo) throws Throwable {

		ArrayList fileData = new ArrayList();
		ArrayList userData = new ArrayList();
		
		RGUtil rgUtil = new RGUtil();
		
		DateFormat df = new SimpleDateFormat("dd/MM/yyyy");
		String uploadDate = df.format(new java.util.Date());
		
		df = new SimpleDateFormat("ddMMyyyy");
		String todayDate = df.format(new java.util.Date());
		
		DecimalFormat df1 = new DecimalFormat("0.00");
		
		String sendCurr = (String)fileGenerateInfo.get(8);
		
		Map<String, String> purposeMap = new HashMap<String, String>();
		purposeMap.put("Savings Own Account", "PC01");
		purposeMap.put("Family Maintenance", "PC02");
		purposeMap.put("Life Insurance Premium", "PC03");
		purposeMap.put("Insurance Premium", "PC03");
		purposeMap.put("Investments", "PC04");
		purposeMap.put("Real Estate Purchase", "PC05");

		String rgtn = "", amount = "", remitterId = "", custCode = "YESAVE"+sendCurr+todayDate+"01";
		String debitAccNo = EnvProperties.getPropertyValue("RG_YESB_NEFT_Disb_Debit_AccNo") == null ? "" : EnvProperties.getPropertyValue("RG_YESB_NEFT_Disb_Debit_AccNo");
		Double totalAmt = 0.00;
		int count = 0;
		
		userData.add("H");			//Header Indicator
		userData.add(padSpaceZero(uploadDate, 10, " "));	//Upload Date
		userData.add(padSpaceZero(custCode,20," "));		//Customer Code
		
		fileData.add(userData);
		
		for(int i=0; i<disbursementData.size(); i++)
		{
			String [] temp = (String [])disbursementData.get(i);
			rgtn	  = temp[0];
			amount	  = temp[35];
			count++;
			
			String remitterAdd[] = rgUtil.splitInParts(temp[14] + " " + temp[15] + " " + temp[16] + " " + temp[17] + " " + temp[18] + " " + temp[19] + " " + temp[20] + " " + temp[21],35);
			String beneficAdd[] = rgUtil.splitInParts(temp[40] + " " + temp[41] + " " + temp[42] + " " + temp[43],35);

			if(temp[52] != null && !temp[52].equals(""))
				remitterId = temp[52];
			else if(temp[53] != null && !temp[53].equals(""))
				remitterId = temp[53];
			else if(temp[54] != null && !temp[54].equals(""))
				remitterId = temp[54];
			else if(temp[63] != null && !temp[63].equals(""))
				remitterId = temp[63];
			else if(temp[65] != null && !temp[65].equals(""))
				remitterId = temp[65];
			
			amount = df1.format(Double.parseDouble(""+amount));
			
			totalAmt += Double.parseDouble(""+amount);

			userData = new ArrayList();

			userData.add("D");			//Detail Indicator

			if(temp[36] != null && temp[36].equals("YES BANK LTD"))
				userData.add(padSpaceZero("A",3," "));		//Msg Type
			else
				userData.add("N06");		//Msg Type

			userData.add(checkMaxLength(padSpaceZero(debitAccNo,15,"0"), 15));		//Ordering Account Number
			userData.add(checkMaxLength(padSpaceZero(temp[8] + " " + temp[9],35," "), 35));			//Remitter Name

			userData.add(checkMaxLength(padSpaceZero((remitterAdd[0]).replaceAll("[^a-zA-Z0-9]", " ").replaceAll("\\s+", " "),35," "), 35));		//Remitter Address Line 1
			
			if(remitterAdd.length > 1)
				userData.add(checkMaxLength(padSpaceZero((remitterAdd[1]).replaceAll("[^a-zA-Z0-9]", " ").replaceAll("\\s+", " "),35," "), 35));		//Remitter Address Line 2
			else
				userData.add(padSpaceZero("",35," "));

			if(remitterAdd.length > 2)
				userData.add(checkMaxLength(padSpaceZero((remitterAdd[2]).replaceAll("[^a-zA-Z0-9]", " ").replaceAll("\\s+", " "),35," "), 35));		//Remitter Address Line 3
			else
				userData.add(padSpaceZero("",35," "));
				
			userData.add(temp[38] == null ? "" : checkMaxLength(padSpaceZero(temp[38],11," "), 11));		//Beneficiary Bank IFSC Code
			userData.add(temp[37] == null ? "" : checkMaxLength(padSpaceZero(temp[37],34," "), 34));		//Beneficiary A/c Number
			userData.add(checkMaxLength(padSpaceZero(temp[30] + " " + temp[32],35," "), 35));	//Beneficiary Name

			userData.add(checkMaxLength(padSpaceZero((beneficAdd[0]).replaceAll("[^a-zA-Z0-9]", " ").replaceAll("\\s+", " "),35," "), 35));		//Beneficiary Add Line 1

			if(beneficAdd.length > 1)
				userData.add(checkMaxLength(padSpaceZero((beneficAdd[1]).replaceAll("[^a-zA-Z0-9]", " ").replaceAll("\\s+", " "),35," "), 35));		//Beneficiary Add Line 2
			else
				userData.add(padSpaceZero("",35," "));

			if(beneficAdd.length > 2)
				userData.add(checkMaxLength(padSpaceZero((beneficAdd[2]).replaceAll("[^a-zA-Z0-9]", " ").replaceAll("\\s+", " "),35," "), 35));		//Beneficiary Add Line 3
			else
				userData.add(padSpaceZero("",35," "));
			
			if(beneficAdd.length > 3)
				userData.add(checkMaxLength(padSpaceZero((beneficAdd[3]).replaceAll("[^a-zA-Z0-9]", " ").replaceAll("\\s+", " "),35," "), 35));		//Beneficiary Add Line 4
			else
				userData.add(padSpaceZero("",35," "));

			userData.add(padSpaceZero(rgtn,16," "));		//Txn Ref No
			userData.add(padSpaceZero(uploadDate,10," "));	//Payment Date
			userData.add(checkMaxLength(padSpaceZero(amount,14,"0"), 14));	//Amount
			userData.add(checkMaxLength(purposeMap.get(temp[39]) == null ? padSpaceZero("PC02",27," ") : padSpaceZero(purposeMap.get(temp[39]),27," "), 27));	//Purpose Code

			userData.add(checkMaxLength(padSpaceZero(remitterId,33," "), 33));		//Remitter Identification No
			userData.add(padSpaceZero("I",33," "));		//Individual / Non Individual
			userData.add(padSpaceZero("",33," "));		//Remitter Mobile No
			userData.add(padSpaceZero("",33," "));		//Add Info 4

			Logger.log("userData : " + userData, "CreateDisbursementFileKotak.java", "CreateDisbursementFileKotak", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			fileData.add(userData);
		}
		
		userData = new ArrayList();
		
		userData.add("F");		//Footer Indicator
		userData.add(padSpaceZero(""+count,5,"0"));	//Count
		userData.add(checkMaxLength(padSpaceZero(""+df1.format(totalAmt),14,"0"), 14));		//Amount
		
		fileData.add(userData);

		userData = null;
		uploadDate = null;

		return fileData;		
	}

	public String checkMaxLength(String data, int len)
	{
		return data.length() > len ? data.substring(0,len) : data;
	}
	
	public String padSpaceZero(String data, int len, String str)
	{
		String temp = "";
		for(int i=0; i<len-data.length(); i++)
			temp += str;
		if(str.equals("0"))
			return temp+data;
		else
			return data+temp;
	}

	public String writeToFile(ArrayList data)throws Throwable {

		int arrayLen = data.size();
		String fileData = "";
		for (int i = 0; i < arrayLen; i++)
		{
			ArrayList recordData = (ArrayList)data.get(i);
			int recordDataSize = recordData.size();

			for (int j = 0; j < recordDataSize; j++ )
			{
				fileData += ""+recordData.get(j)+"";

				if (j != recordDataSize - 1)
				{
					fileData += "";
				}
				else
				{
					if (i != arrayLen - 1)
					{
						fileData += "\r\n";
					}
					else
						fileData += "\r\n";
				}
			}
		} 

		return fileData;
	}

}
