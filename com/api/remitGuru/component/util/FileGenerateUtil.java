package com.api.remitGuru.component.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class FileGenerateUtil {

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
			Logger.log("Error in downloadFile : getTransferFileData()", "FileGenerateUtil.jsp", "FileGenerateUtil", t, Logger.CRITICAL);
		}
		
		Logger.log("Data for fileGenerateInfo :" + fileGenerateInfo+": transferData :"+transferData+":", "FileGenerateUtil.jsp", "FileGenerateUtil", null, Logger.INFO);
		
		try
		{
			if(transferData!= null && transferData.size() >0)
			{
				//to generate transaction file
				
				data = getTransactionDebitFileData(transferData, fileGenerateInfo); // MT401 Canada/US

				fileString = writeToFile(data);
				
				try {
					
					String path = EnvProperties.getValue("CSV_FILE_PATH");
					
					String filePath = path + (String)fileGenerateInfo.get(10);

					Logger.log("file path :" + filePath, "FileGenerateUtil.jsp", "FileGenerateUtil", null, Logger.INFO);
					
					FileOutputStream fw = new FileOutputStream(new File(filePath));
					
					fw.write(fileString.getBytes());
					fw.flush();
					fw.close();
					
				} catch (IOException e) {
					Logger.log(e.getMessage(), "FileGenerateUtil.java", "FileGenerateUtil", e, Logger.CRITICAL);
				}
			}
			else
			{
				Logger.log("No Record Found for fileGenerateInfo : " + fileGenerateInfo, "FileGenerateUtil.jsp", "FileGenerateUtil", null, Logger.INFO);
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFile :: process transferData"+transferData, "FileGenerateUtil.jsp", "FileGenerateUtil", t, Logger.CRITICAL);
		}

		transferData = null;
		data = null;

		return fileString;
	}
	
	public ArrayList getTransactionDebitFileData(ArrayList transferData, ArrayList fileGenerateInfo) throws Throwable
	{
		ArrayList fileData = new ArrayList();
		ArrayList userData = new ArrayList();
	
	   String swiftRefernceNo = "0904243136346", poolAccNo = "", creditorName = "", debatorBank = "", debator = "", remInfo = "";
       
	   String bookingDate     = ((String [])transferData.get(0))[14];
	   String senderBank      = ((String [])transferData.get(0))[5];
	   
	   String senderFirstName = ((String [])transferData.get(0))[15];
	   String senderLastName  = ((String [])transferData.get(0))[16];
	   
	   remInfo = senderFirstName +" "+senderLastName;
	   String strBookingDate = "";
	   try 
	   {
			SimpleDateFormat sdf5 = new SimpleDateFormat("yyyy-MM-dd");
			Date d2 = sdf5.parse(bookingDate);
			
			sdf5.applyPattern("yyMMdd");	
			strBookingDate = sdf5.format(d2);
			
		} catch (ParseException e1) {
			// TODO Auto-generated catch block
			Logger.log("Error in dateformat :: process bookingDate"+bookingDate, "FileGenerateUtil.jsp", "FileGenerateUtil", e1, Logger.CRITICAL);
		}
	   
	   userData.add("------------------------------------");
	   userData.add("Identifier :- I");
	   userData.add("Message Type  :- 104");
	   userData.add("Sender :- ICICUS3NM2I");
	   userData.add("Receiver :- IRVTUS3NEDI");
	   userData.add("Send"+"\\"+"Receive Date :- 05 Sep 2024");
	   userData.add("Send"+"\\"+"Receive Time :- 00:00:05");
	   userData.add("M_Fircosoft_Status :- Instance Type and Transmission --------------");
	   userData.add("       Notification (History) of Original sent to SWIFT (ACK)");
	   userData.add("       Priority/Delivery        : Normal");
	   userData.add("       Message Input Reference  : 1429 240904ICICUS3NAM2I6032714011");
	   userData.add("      --------------------------- Message Header -------------------------");
	   userData.add("       Swift Input  : FIN 104 Direct Dbt/Req Dbt Transfr Msg");
	   userData.add("       Sender   : ICICUS3NM2I");
	   userData.add("                  ICICI BANK LIMITED");
	   userData.add("                  NEW YORK,NY US");
	   userData.add("       Receiver : IRVTUS3NEDI");
	   userData.add("                  THE BANK OF NEW YORK MELLON");
	   userData.add("                  ISITC");
	   userData.add("                  NEW YORK,NY US");
	   userData.add("      --------------------------- Message Text ---------------------------");
	   userData.add("        20: Sender's Reference");
	   userData.add("            "+swiftRefernceNo);
	   userData.add("       23E: Instruction Code");
	   userData.add("            OTHR/ACHIAT");
	   userData.add("        30: Requested Execution Date");
	   userData.add("            "+strBookingDate);
	   userData.add("       50K: Creditor - Name & Address");
	   userData.add("            /ICICUS3N - 9557170011");
	   userData.add("            "+creditorName);
	   userData.add("            575 FIFTH AVENUE SUITE 2600");
	   userData.add("            NEW YORK/NY");
	   userData.add("            US/10017");
	   userData.add("       52A: Creditor's Bank - FI BIC");
	   userData.add("            /ICICI Bank Limited");
	   userData.add("            ICICINBBNRI");
	   userData.add("            ICICI BANK LIMITED");
	   userData.add("            CROSS BORDER PAYMENT PROCESSING CENTRE");
	   userData.add("            MUMBAI  IN");
	   userData.add("       26T: Transaction Type Code");
	   userData.add("            WEB");
	   userData.add("       71A: Details of Charges");
	   userData.add("            OUR");
	   userData.add("        21: Transaction Reference");
	   userData.add("            "+poolAccNo);
	   userData.add("       21C: Mandate Reference");
	   userData.add("            240904");
	   userData.add("       32B: Currency and Transaction Amount");
	   userData.add("            Currency       : USD (US DOLLAR)");
	   userData.add("            Amount         :                  #5000,00#");
	   userData.add("       57C: Debtor's Bank");
	   userData.add("            "+debatorBank);
	   userData.add("        59: Debtor - Name & Address");
	   userData.add("            /898084328758");
	   userData.add("            "+debator);
	   userData.add("            14154 Oakham StTampa FL");
	   userData.add("            TAMPA/Florida");
	   userData.add("            US/33626");
	   userData.add("        70: Remittance Information");
	   userData.add("            "+remInfo);
	   userData.add("            14154 Oakham St");
	   userData.add("            Tampa/OTHER");
	   userData.add("            IN/33626");
	   userData.add("       77B: Regulatory Reporting");
	   userData.add("            SAV");
	   userData.add("            ICICI BANK LTD");
	   userData.add("            ICICINBBNRI/IN");
	   userData.add("       32B: Currency and Settlement Amount");
	   userData.add("            Currency       : USD (US DOLLAR)");
	   userData.add("            Amount         :                  #5000,00#");
	   userData.add("       53B: Sender's Correspondent -Location");
	   userData.add("            "+senderBank);
	   userData.add("      --------------------------- Message Trailer ------------------------");
	   userData.add("       {CHK:0C6D91E5EB3F}");
	   userData.add("       PKI Signature: MAC-Equivalent");
	   userData.add("      ---------");
	   userData.add("M_SecondCopyInsert_Time :- ");
	   userData.add("File Type :- A");
	   userData.add("Text :-");
	   userData.add("NA");
	   userData.add("------------------------------------");
	   
	   fileData.add(userData);

	   userData = null;

	   return fileData;		
	}
	
	public ArrayList getTransferFileData(ArrayList fileGenerateInfo)
	{
		com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" 	SELECT									");
		query.append(" 		b.transferNo,						"); //0
		query.append(" 		e.achAccId,							");
		query.append(" 		e.routingNumber,					");
		query.append(" 		e.accountNo,						");
		query.append(" 		e.accountType,						");
		query.append(" 		e.bankName,							"); //5
		query.append(" 		e.accountHolder,					");
		query.append(" 		e.referenceNumber,					");
		query.append(" 		c.sendCountryCode,					");
		query.append(" 		c.sendCurrencyCode,					");
		query.append(" 		c.sendAmount,						"); //10
		query.append(" 		c.sendGroupId,						");
		query.append(" 		c.sendUserId,						");
		query.append(" 		c.sendLoginId,						");
		query.append(" 		c.bookingDate,						"); //14
		query.append(" 		d.firstName,						"); //15
		query.append(" 		d.lastName,							"); //16
		query.append(" 		d.emailId,							"); //17		
		query.append(" 		d.telNo,							"); //18		
		query.append(" 		d.fax,								"); //19		
		query.append(" 		d.mobile,							"); //20		
		query.append(" 		REPLACE(REPLACE(d.address1, CHAR(13),' '), CHAR(10),' '),	"); //21	
		query.append(" 		REPLACE(REPLACE(d.address2, CHAR(13),' '), CHAR(10),' '),	"); //22	
		query.append(" 		REPLACE(REPLACE(d.address3, CHAR(13),' '), CHAR(10),' '),	"); //23	
		query.append(" 		d.street,							"); //24		
		query.append(" 		d.city,								"); //25		
		query.append(" 		d.countryCode,						"); //26	
		query.append(" 		d.state,							"); //27		
		query.append(" 		d.zip,								"); //28         
		query.append(" 		c.groupTxnFee,						");   		
		query.append(" 		c.custTxnFee,						"); //30
		query.append(" 		c.conversionRate,					");
		query.append(" 		c.groupTxnSpread,					");		
		query.append(" 		c.rgTxnSpread,						");		
		query.append(" 		c.merchTxnSpread,					");		
		query.append(" 		c.totalspread,						");	//35
		query.append(" 		c.receiveModeCode,					");
		query.append(" 		c.recvFirstName,					");        	
		query.append(" 		c.recvMiddleName,					");        	
		query.append(" 		c.recvLastName,						");     
		query.append(" 		c.recvCountryCode,					");	//40	
		query.append(" 		c.recvCurrencyCode,					");
		query.append(" 		c.recvAmount,						");
		query.append(" 		c.recvBankName,						");
		query.append(" 		c.recvAccNumber,					");
		query.append(" 		c.recvMicr,							"); //45
		query.append(" 		c.fircPurpose,						");
		query.append(" 		REPLACE(REPLACE(c.recvAddress, CHAR(13),' '), CHAR(10),' '),	");
		query.append(" 		c.recvState,						");            	
		query.append(" 		c.recvCity,							");
		query.append(" 		c.recvPinCode,						"); //50	
		query.append(" 		c.recvMobileNo,						");
		query.append(" 		c.recvEmailId,						");
		query.append(" 		g.country,							");
		query.append(" 		CONVERT(varchar, f.payDate, 101),	");
		query.append(" 		f.statusCode,						"); //55
		query.append(" 		f.conversionRateApplied,			"); //56
		query.append(" 		h.receiveModeDesc,					"); //57
		query.append(" 		b.srDtlNo,							"); //58
		query.append(" 		a.srNo,								"); //59
		query.append(" 		c.recvDob,							"); //60
		query.append(" 		k.dob,								"); //61
		query.append(" 		c.rgtn	,							"); //62
		query.append(" 		c.purposeDesc,						"); //63
		query.append(" 		a.createdDate,						"); //64
		query.append(" 		c.txnRefNo	,						"); //65
		query.append(" 		a.fileNumber						"); //66
		query.append(" 	FROM									");
		query.append(" 		TransferFileGeneration a,			");
		query.append(" 		TransferFileGenerationDetails b,	");
		query.append(" 		Transactions c,						");
		query.append(" 		Sender d,							");
		query.append(" 		TxnAchDtls e,						");
		query.append(" 		TransactionStatusDetails f,			");
		query.append(" 		Country g,							");
		query.append(" 		ReceiveMode h,						");
		query.append(" 		UserMaster k						");
		query.append(" 	WHERE									");
		query.append(" 		a.srNo = b.srNo 					");
		query.append(" 	AND b.transferNo = c.rgtn 				");
		query.append(" 	AND c.sendUserId = d.userId 			");
		//query.append(" 	AND c.sendLoginId = d.loginId 			");
		query.append(" 	AND c.sendGroupId = d.groupId 			");
		query.append(" 	AND c.sendUserId = k.userId 			");
		//query.append(" 	AND c.sendLoginId = k.loginId 			");
		query.append(" 	AND c.sendGroupId = k.groupId 			");
		query.append(" 	AND c.rgtn = e.rgtn 					");
		query.append(" 	AND c.rgtn = f.rgtn 					");
		query.append(" 	AND c.recvCountry	= g.countryCode		");
		query.append(" 	AND c.receiveModeCode= h.receiveModeCode		");
		query.append(" 	AND f.recordStatus	= 'A'				");
		query.append(" 	AND a.srNo			= ?					");
		query.append(" 	AND a.groupId		= ?					");
		query.append(" 	AND a.countryCode	= ?					");
		query.append(" 	AND a.currencyCode	= ?					");
		query.append(" 	AND a.fileType		= ?					");

		params.add((String)fileGenerateInfo.get(3)); //Sr No
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(0)); //GroupId
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(1)); //Country Code
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(2)); //Currency Code
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(4)); //File Type
		paramTypes.add(0);


		try
		{
			Logger.log("getTransferFileData query : "+query + " \n params : " +params , "FileGenerateUtil.java", "FileGenerateUtil", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileGenerateInfo.get(0));
			
			RGUtil.decryptRowData(result, 3,6,7, 15, 16,44);
		}
		catch(Throwable t)
		{
			result = null;
			Logger.log("Error in getTransferFileData", "FileGenerateUtil.java", "FileGenerateUtil", t, Logger.CRITICAL);
		}
		finally
		{
			repository 	= null;
			params 		= null;
			paramTypes 	= null;		
			query 		= null;
		}

		return result;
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
					fileData += "\r\n";
				}
				else
				{
					if (i != arrayLen - 1)
					{
						//fileData += "\r\n";
					}
					else
					{
						//fileData += "\r\n";
					}
				}
			}
		}
		return fileData;
	}
	
	public String checkMaxLengthFillSpace(String data, int len)
	{
		String result = "";
		data = data.replace("\n", "").replace("\r", "");
		int charLen = data.length();
		if(charLen > len)
		{
			result = data.substring(0,len);
		}
		else if(charLen < len)
		{
			result = data;
			for(int i=charLen; i < len; i++)
			{
				result = result+" ";
			}
		}
		else
		{
			result = data;
		}
		//return data.length() > len ? data.substring(0,len) : data;
		return result;
	}
	
	public String checkMaxLengthFillZero(String data, int len)
	{
		String result = "";
		data = data.replace("\n", "").replace("\r", "");
		int charLen = data.length();
		if(charLen > len)
		{
			result = data.substring(0,len);
		}
		else if(charLen < len)
		{
			result = data;
			for(int i=charLen; i < len; i++)
			{
				result = "0"+result;
			}
		}
		else
		{
			result = data;
		}
		//return data.length() > len ? data.substring(0,len) : data;
		//Logger.log(data+" result :" + result ,"FileGenerateUtil.java", "FileGenerateUtil", null, Logger.INFO);
		return result;
	}
}
