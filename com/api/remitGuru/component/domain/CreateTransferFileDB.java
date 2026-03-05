package com.api.remitGuru.component.domain;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class CreateTransferFileDB extends CreateTransferFile {
	

	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public CreateTransferFileDB(){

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
			Logger.log("Error in downloadFile :: getTransferFileData()", "CreateTransferFileDB.java", "CreateTransferFileDB", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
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
				Logger.log("No Record Found for fileGenerateInfo : " + fileGenerateInfo, "CreateTransferFileDB.java", "CreateTransferFileDB", null, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFile :: process transferData", "CreateTransferFileDB.java", "CreateTransferFileDB", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}

		transferData = null;
		data = null;

		return fileString;
	}
	
	/**********************************************************************************

	*  Method Description:	This method is responsible for retrieving aCH Account Verification Data 
							(Debit) in the Deutsche Bank Format for Deutsche Bank

	*  Method List: getAccountVerificationDebitFileData()

	*  List of JSPs associated with this class: ***none***

	*  Created Date:5/3/2012

	*  Version:

	*  Author: 

	***********************************************************************************/
	public ArrayList getAccountVerificationDebitFileData(ArrayList transferData, ArrayList fileGenerateInfo)throws Throwable	{
		
		ArrayList fileData = new ArrayList();
		ArrayList userData = null;

		DateFormat df = new SimpleDateFormat("dd.MM.yyyy");
		String processingDate = df.format(new java.util.Date());

		ArrayList groupData = new ArrayList();
		Group group = new Group();
		String groupName = "";

		try
		{
			groupData  = group.getGroupName((String)fileGenerateInfo.get(0)); 
		}
		catch(Throwable t)
		{	
			Logger.log("Error in downloadFile :: getTransactionDebitFileData() : getGroupName", "CreateTransferFileDB.java", "CreateTransferFileDB", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}
		
		if(groupData!= null && groupData.size() >0)
		{
			groupName = ((String [])groupData.get(0))[2];
		}

		group = null;
		groupData = null;
		
		ArrayList bankData = new ArrayList();
		String [] bankDataArray = null;
		try
		{
			bankData  = getBankDetails(fileGenerateInfo);
		}
		catch(Throwable t)
		{	
			Logger.log("Error in downloadFile :: getTransactionDebitFileData() : getGroupName", "CreateTransferFileDB.java", "CreateTransferFileDB", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}
		
		if(bankData!= null && bankData.size() >0)
		{
			bankDataArray = (String [])bankData.get(0);
		}

		bankData = null;
		String achId = "", routingNo = "", accountType = "", accountNo = "", bankName = "", custName = "", amount = ""; 
		int creditDebitNo = 1;
		
		if(((String)fileGenerateInfo.get(5)).equals("C")) //Credit File
		{
			creditDebitNo = EnvProperties.getValue("ACH_ACC_VERIFICATION_CREDIT_COUNT",(String)fileGenerateInfo.get(0)) == null ? 1 : Integer.parseInt(""+EnvProperties.getValue("ACH_ACC_VERIFICATION_CREDIT_COUNT",(String)fileGenerateInfo.get(0)));
		}
		else
		{
			creditDebitNo = 1;				
		}
		
		for (int i = 0;i < transferData.size(); i++)
		{
			String [] temp = (String [])transferData.get(i);
			
			for(int j = 0;j < creditDebitNo; j++)
			{	
				achId		= temp[0];
				routingNo	= temp[2];
				accountType	= temp[4];
				if (accountType.equals("S"))
				{
					accountType = "SA";
				}
				else
				{
					accountType = "CA";			
				}
				accountNo	= temp[3];
				bankName	= temp[5];
				custName	= temp[6];
				
				if(((String)fileGenerateInfo.get(5)).equals("D")) //Debit File
				{
					amount	= temp[13];
				}
				else
				{
					if(j == 0)
						amount	= temp[10];
					else if(j == 1)
						amount	= temp[11];
					else if(j == 2)
						amount	= temp[12]; 
					else
						amount 	= "0.00";
				}
	
				DecimalFormat df1 = new DecimalFormat("0.00");
				amount = df1.format(Double.parseDouble(""+amount));
	
				String checkDigit = (Integer.parseInt(routingNo) % 10) + "";
	
				userData = new ArrayList();
				
				userData.add(bankDataArray[5]);//Sponsered Bank account no for DB 
				userData.add("USD");
				userData.add("E");
				userData.add(processingDate);
				userData.add("");
				userData.add(processingDate);
				userData.add("WEB");
				userData.add("IAT");
				userData.add(((String)fileGenerateInfo.get(3)) + ((String)fileGenerateInfo.get(4)) + ((String)fileGenerateInfo.get(5))); //srNo + fileType + transferType
				userData.add("");
				userData.add("");
				
				userData.add("");			
	
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				
				if(groupName.length() > 10)
				{
					userData.add(groupName.substring(0,10));//Group Name
				}
				else
				{
					userData.add(groupName);//Group Name
				}
	
				userData.add(amount);
				userData.add("USD");
				userData.add(achId);
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
	
				userData.add(temp[18] + " " + temp[19]);//Sender First Name Last Name 
	
				userData.add("");
	
				userData.add("NOTAV");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("NOTAV");
				userData.add("NOTAV");
	
				userData.add("US");
				userData.add(achId);//39
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add("");
				userData.add(accountNo);
				userData.add("USD");
				userData.add(accountType);
				userData.add(custName);			
	
				if(bankName.length() > 35)
				{
					userData.add(bankName.substring(0,35));
				}
				else
				{
					userData.add(bankName);
				}
	
				userData.add(routingNo);
				userData.add("25-ZZZ");
	
				for(int bnankCnt = 0; bnankCnt < 74; bnankCnt++)
				{
					userData.add("");
				}
	
				fileData.add(userData);
			}
		}
		
		userData = null;
		processingDate = null;

		return fileData;
	}
	/**********************************************************************************

	*  Method Description:	This method is responsible for retrieving Transaction Data  
							(Debit) in the Deutsche Bank Format for Deutsche Bank

	*  Method List: getTransactionDebitFileData()

	*  List of JSPs associated with this class: ***none***

	*  Created Date:5/3/2012

	*  Version: 

	*  Author: 

	***********************************************************************************/

	public ArrayList getTransactionDebitFileData(ArrayList transferData, ArrayList fileGenerateInfo) throws Throwable	{

		ArrayList fileData = new ArrayList();
		ArrayList userData = null;

		DateFormat df = new SimpleDateFormat("dd.MM.yyyy");
		String processingDate = df.format(new java.util.Date());

		ArrayList groupData = new ArrayList();
		Group group = new Group();
		String groupName = "";

		try
		{
			groupData  = group.getGroupName((String)fileGenerateInfo.get(0)); 
		}
		catch(Throwable t)
		{	
			Logger.log("Error in downloadFile :: getTransactionDebitFileData() : getGroupName", "CreateTransferFileDB.java", "CreateTransferFileDB", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}
		
		if(groupData!= null && groupData.size() >0)
		{
			groupName = ((String [])groupData.get(0))[2];
		}

		group = null;
		groupData = null;
		
		ArrayList bankData = new ArrayList();
		String [] bankDataArray = null;
		try
		{
			bankData  = getBankDetails(fileGenerateInfo);
		}
		catch(Throwable t)
		{	
			Logger.log("Error in downloadFile :: getTransactionDebitFileData() : getGroupName", "CreateTransferFileDB.java", "CreateTransferFileDB", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}
		
		if(bankData!= null && bankData.size() >0)
		{
			bankDataArray = (String [])bankData.get(0);
		}

		bankData = null;
		String rgtn = "", routingNo = "", accountType = "", accountNo = "", bankName = "", custName = "", amount = ""; 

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
				accountType = "CA";			
			}
			accountNo	= temp[3];
			bankName	= temp[5];
			custName	= temp[6];

			amount		= temp[10];
			
			DecimalFormat df1 = new DecimalFormat("0.00");
			amount = df1.format(Double.parseDouble(""+amount));

			String checkDigit = (Integer.parseInt(routingNo) % 10) + "";
			
			userData = new ArrayList();
			
			userData.add(bankDataArray[5]);//Sponsered Bank account no for DB 
			userData.add("USD");
			userData.add("E");
			userData.add(processingDate);
			userData.add("");
			userData.add(processingDate);
			userData.add("WEB");
			userData.add("IAT");
			userData.add(((String)fileGenerateInfo.get(3)) + ((String)fileGenerateInfo.get(4)) + ((String)fileGenerateInfo.get(5))); //srNo + fileType + transferType
			userData.add("");
			userData.add("");
			
			userData.add("");			

			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			
			if(groupName.length() > 10)
			{
				userData.add(groupName.substring(0,10));//Group Name
			}
			else
			{
				userData.add(groupName);//Group Name
			}

			userData.add(amount);
			userData.add("USD");
			userData.add(rgtn);
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");

			userData.add(temp[15] + " " + temp[16]);//Sender First Name Last Name 

			userData.add("");

			userData.add("NOTAV");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("NOTAV");
			userData.add("NOTAV");

			userData.add("US");
			userData.add(rgtn);//39
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add("");
			userData.add(accountNo);
			userData.add("USD");
			userData.add(accountType);
			userData.add(custName);			

			if(bankName.length() > 35)
			{
				userData.add(bankName.substring(0,35));
			}
			else
			{
				userData.add(bankName);
			}

			userData.add(routingNo);
			userData.add("25-ZZZ");

			for(int bnankCnt = 0; bnankCnt < 74; bnankCnt++)
			{
				userData.add("");
			}

			fileData.add(userData);
		}
		
		userData = null;
		processingDate = null;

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
					fileData += ";";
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
