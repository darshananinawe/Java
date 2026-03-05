package com.api.remitGuru.component.domain;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.TimeZone;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class CreateTransferFileINDB extends CreateTransferFile {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public CreateTransferFileINDB(){

		repository = new SQLRepository();
	}
	
	public String downloadFile(ArrayList fileGenerateInfo)
	{
		ArrayList transferData = new ArrayList();
		ArrayList data = new ArrayList();
		String fileString = "";
		
		try
		{
			transferData = getTransferFileData(fileGenerateInfo);
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFile :: getTransferFileData()", "CreateTransferFileINDB.java", "CreateTransferFileINDB", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}
		
		try
		{
			if(transferData!= null && transferData.size() >0)
			{
				if(((String)fileGenerateInfo.get(4)).equals("V")) //Verification File
				{
					if(((String)fileGenerateInfo.get(5)).equals("D")) //Debit File
					{
						data = getAccountVerificationDebitFileData(transferData, fileGenerateInfo);
					}
					else //Credit File
					{
						data = getAccountVerificationDebitFileData(transferData, fileGenerateInfo);	
					}
				}
				else //Transaction File
				{
					if(((String)fileGenerateInfo.get(5)).equals("D")) //Debit File
					{
						data = getTransactionDebitFileData(transferData, fileGenerateInfo);
					}
					else //Credit File
					{
						data = getTransactionDebitFileData(transferData, fileGenerateInfo);		
					}
				}

				fileString = writeToFile(data);
			}
			else
			{
				Logger.log("No Record Found for fileGenerateInfo : " + fileGenerateInfo, "CreateTransferFileINDB.java", "CreateTransferFileINDB", null, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFile :: process transferData", "CreateTransferFileINDB.java", "CreateTransferFileINDB", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}

		transferData = null;
		data = null;

		return fileString;
	}
	
	public ArrayList getAccountVerificationDebitFileData(ArrayList transferData, ArrayList fileGenerateInfo)throws Throwable {
		
		ArrayList fileData = new ArrayList();
		ArrayList userData = new ArrayList();
		
		userData.add("SrNo");
		userData.add("Entry Date");
		userData.add("FileType");
		userData.add("Tracking Number");
		userData.add("Login ID");
		userData.add("Name");
		userData.add("Bank Name");
		userData.add("Routing Number");
		userData.add("Account Number");
		userData.add("Account Type");
		userData.add("Account Holder");
		userData.add("Country Code");
		userData.add("Currency Code");
		userData.add("Credit");
		userData.add("Debit");
		userData.add("Transaction Debit");
		userData.add("Receipient Account Holder Name");
		userData.add("Receipient Bank");
		userData.add("Receipient Account Number");
		userData.add("Receipient Bank Routing Number");
		userData.add("Receipient Bank BIC/swift Code");

		Logger.log("getAccountVerificationDebitFileData userData : " + userData, "CreateTransferFileINDB.java", "CreateTransferFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

		fileData.add(userData);
		
		String fileType = (String)fileGenerateInfo.get(4);
		
		DateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
		String entryDate = df.format(new java.util.Date());
		int srNo = 0;		//	for Serial number

		for (int i = 0; i < transferData.size(); i++)
		{
			String [] temp = (String [])transferData.get(i);
			String accountType = temp[4];
			if (accountType.equals("S"))
			{
				accountType = "SA";
			}
			else
			{
				accountType = "CK";			
			}

			String[] creDebt = new String[] {temp[10], temp[11], temp[12], temp[13]};
			int count = 0;		//	for Tracking Number
						
			for(int j = 0; j < creDebt.length; j++)
			{
				if(!creDebt[j].equals("0.00"))
				{
					srNo++;
			
					userData = new ArrayList();
		
					userData.add(srNo);				//Sr No			
					userData.add(entryDate);		//Entry Date
					userData.add(fileType);			//File Type
					
					if(j != creDebt.length - 1)
						userData.add("RGC"+(count + 1)+temp[20]);			//Tracking Number
					else
						userData.add("RGD"+(creDebt.length - count)+temp[20]);			//Tracking Number
					
					userData.add(temp[16]);				//Login Id
					userData.add(temp[18]+" "+temp[19]);//Name
					userData.add(temp[5]);				//Bank Name
					userData.add(temp[2]);				//Routing No
					userData.add(temp[3]);				//Acc No
					userData.add(accountType);			//Acc Type
					userData.add(temp[6]);				//Acc Holder
					userData.add(temp[8]);				//Country Code
					userData.add(temp[9]);				//Currency Code
					
					if(j != creDebt.length - 1)
					{
						userData.add(creDebt[j]);		//Credit
						userData.add("0.00");			//Debit
					}
					else
					{
						userData.add("0.00");			//Credit
						userData.add(temp[13]);			//Debit
					}
					userData.add("NA");					//Transaction Debit
					userData.add("IndusInd Bank Limited");	//Receipient Account Holder Name
					userData.add("Bank of New york Mellon");	//Receipient Bank
					userData.add("01-5-00104");	//Receipient Account Number
					userData.add("24200012");	//Receipient Bank Routing Number
					userData.add("MELNCATT");	//Receipient Bank BIC/swift Code	
					
					fileData.add(userData);
				}
				
				count++;
			}
		}
		
		userData = null;
		
		return fileData;
		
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

	public ArrayList getTransactionDebitFileData(ArrayList transferData, ArrayList fileGenerateInfo) throws Throwable {

		ArrayList fileData = new ArrayList();
		ArrayList userData = null;
	
		DateFormat edtFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm:ss a, zzz");  

		TimeZone edt = TimeZone.getTimeZone("America/New_York");  
		edtFormat.setTimeZone(edt); 

		DateFormat df = new SimpleDateFormat("dd-MMM-yyyy");
		String entryDate = df.format(new java.util.Date());

		String groupName = "";

		ArrayList bankData = new ArrayList();
		String [] bankDataArray = null;
		try
		{
			bankData  = getBankDetails(fileGenerateInfo);
		}
		catch(Throwable t)
		{	
			Logger.log("Error in downloadFile :: getTransactionDebitFileData() : getGroupName", "CreateTransferFileINDB.java", "CreateTransferFileINDB", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}

		if(bankData!= null && bankData.size() >0)
		{
			bankDataArray = (String [])bankData.get(0);
		}

		bankData = null;
		String rgtn = "", routingNo = "", accountType = "", accountNo = "", bankName = "", custName = "", amount = ""; 
/*
		Date now = new Date();

        DateFormat defaultDf = DateFormat.getDateTimeInstance();
        DateFormat shortDf = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
        shortDf = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.FULL);
*/        
        userData = new ArrayList();

		userData.add("SrNo");
		userData.add("Entry Date");
		userData.add("FileType");
		userData.add("Tracking Number");
		userData.add("Login ID");
		userData.add("Name");
		userData.add("Bank Name");
		userData.add("Routing Number");
		userData.add("Account Number");
		userData.add("Account Type");
		userData.add("Account Holder");
		userData.add("Country Code");
		userData.add("Currency Code");
		userData.add("Credit");
		userData.add("Debit");
		userData.add("Transaction Debit");
		userData.add("Receipient Account Holder Name");
		userData.add("Receipient Bank");
		userData.add("Receipient Account Number");
		userData.add("Receipient Bank Routing Number");
		userData.add("Receipient Bank BIC/swift Code");

        Logger.log("userData : " + userData, "CreateTransferFileINDB.java", "CreateTransferFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

        fileData.add(userData);

        String fileType = (String)fileGenerateInfo.get(4);
        
		for (int i = 0;i < transferData.size(); i++)
		{
			String [] temp = (String [])transferData.get(i);
	
			rgtn		= temp[0];
			routingNo	= temp[2];
			accountType	= temp[4];
			if (accountType.equals("S"))
			{
				accountType = "SA";
			}
			else
			{
				accountType = "CK";			
			}
			accountNo	= temp[3];
			bankName	= temp[5];
			custName	= temp[6];

			amount		= temp[10];
			
			DecimalFormat df1 = new DecimalFormat("0.00");
			amount = df1.format(Double.parseDouble(""+amount));

			String checkDigit = (Integer.parseInt(routingNo) % 10) + "";

			Logger.log("bankDataArray : " + bankDataArray, "CreateTransferFileINDB.java", "CreateTransferFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));


			userData = new ArrayList();

			userData.add((i+1));		//Sr No
			userData.add(entryDate);	//Entry Date
			userData.add(fileType);		//File Type
			userData.add("RG"+temp[58]);	//Tracking Number
			
			Logger.log("userData1 : " + userData, "CreateTransferFileINDB.java", "CreateTransferFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			userData.add(temp[13]);		//Login Id
			userData.add(temp[15]+" "+temp[16]);	//Name
			userData.add(temp[5]);		//Bank Name
			userData.add(temp[2]);		//Routing No
			userData.add(accountNo);	//Acc No

			Logger.log("userData2 : " + userData, "CreateTransferFileINDB.java", "CreateTransferFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			userData.add(accountType);	//Acc Type
			userData.add(temp[6]);		//Acc Holder
			userData.add(temp[8]);		//Country Code
			userData.add(temp[9]);		//Currency Code
			userData.add("NA");			//Credit
			userData.add("NA");			//Debit
			userData.add(temp[10]);		//Transaction Debit
			userData.add("IndusInd Bank Limited");	//Receipient Account Holder Name
			userData.add("Bank of New york Mellon");	//Receipient Bank
			userData.add("01-5-00104");	//Receipient Account Number
			userData.add("24200012");	//Receipient Bank Routing Number
			userData.add("MELNCATT");	//Receipient Bank BIC/swift Code
			Logger.log("userData3 : " + userData, "CreateTransferFileINDB.java", "CreateTransferFileINDB", null, Logger.INFO, (String)fileGenerateInfo.get(0));

			fileData.add(userData);
		}
		
		userData = null;
		entryDate = null;

		return fileData;		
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
				if(j == 135)
				{
					fileData += "";
				}
				else
				{
					fileData += ""+recordData.get(j)+"";
				}
				if (j != recordDataSize - 1)
				{
					fileData += "|";
				}
				else
				{
					if (i != arrayLen - 1)
					{
						fileData += "\n";
						//fileData += "<br>";
					}
				}
			}
		} 
		return fileData;
	}

}
