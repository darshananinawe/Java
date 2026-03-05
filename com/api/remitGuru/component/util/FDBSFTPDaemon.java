package com.api.remitGuru.component.util;

import java.io.File;
import java.io.FilenameFilter;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.UUID;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;

public class FDBSFTPDaemon {


	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");

	public ArrayList getDisbStatusUpdateMakerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
	
		query.append(" SELECT TOP 20					");
		query.append(" 		a.rgtn,					");//0
		query.append(" 		a.sendGroupId,			"); 
		query.append(" 		a.sendUserId,			"); 
		query.append(" 		a.sendLoginId,			"); 
		query.append("		d.firstName,			");
		query.append("		d.middleName,			");//5
		query.append("		d.lastName, 			");
		query.append(" 		a.sendCountryCode,		"); 
		query.append(" 		a.sendCurrencyCode,		"); 
		query.append(" 		a.sendAmount, 			");
		query.append(" 		CONVERT(VARCHAR, a.bookingDate_tz, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate_tz, 114), ");//10
		query.append(" 		a.recvNickName,			"); 
		query.append(" 		a.recvFirstName,		");
		query.append(" 		a.recvMiddleName,		");
		query.append(" 		a.recvLastName, 		");
		query.append(" 		a.recvCountryCode,		");  //15
		query.append(" 		a.recvCurrencyCode,		"); 
		query.append(" 		a.recvAmount,			"); 
		query.append(" 		b.payAmount,			"); 
		query.append(" 		a.receiveModeCode,		"); 
		query.append(" 		a.recvAccHolderName,	");//20
		query.append(" 		a.recvAccNumber,		");
		query.append(" 		a.recvAccType,			");
		query.append(" 		a.recvMicr,				");
		query.append(" 		a.recvBankName,			");
		query.append(" 		a.recvBankBranch,		");//25
		query.append(" 		a.recvBankCity,			");
		query.append(" 		a.recvBankState,		");
		query.append(" 		a.recvIsSameBank,		");
		query.append(" 		a.recvNearestLogisticCity, ");
		query.append(" 		b.statusCode, 			");//30
		query.append(" 		e.description,	 		");
		query.append(" 		b.recordStatus,	 		");		
		query.append(" 		b.amtArrived,	 		");		
		query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //34
		query.append(" 		b.subStatusCode, 		");//35	
		query.append(" 		a.txnRefNo,		 		");//36
		query.append(" 		a.totalFee,		 		");//37
		query.append(" 		a.conversionRate, 		");//38
		query.append(" 		c.country, 				");//39
		query.append(" 		a.enteredAmount, 		");//40
		query.append(" 		d.uniqueIdentifierValue, ");//41
		query.append(" 		tc.accountNo,			");//42
		query.append(" 		bm.BRANCHNAME,			");//43
		query.append(" 		f.srNo,					");//44
		query.append(" 		bm.solId,				");//45
		query.append(" 		u.loginId,				");//46
		query.append(" 		a.txnAmtPayable,		");//47
		query.append(" 		a.sendRoleId,			");//48
		query.append(" 		a.sendModeCode,			");//49
		query.append(" 		a.programCode,			");//50
		query.append(" 		a.convSendAmount,		");//51
		query.append(" 		b.ResponeCodeDesc,		");//52
		query.append(" 		c.isoCountryCode,		");//53
		query.append(" 		a.recvCountry,			");//54
		query.append(" 		a.recvCurrency			");//55
		query.append(" FROM 						");
		query.append(" 		Transactions a, 		");
		query.append(" 		TransactionStatusDetails b, ");
		query.append(" 		Sender d,				");
		query.append(" 		Status e,				");
		query.append(" 		Country c,				");
		query.append(" 		TxnCipDtls tc,			");
		query.append(" 		BranchMaster bm,		");
		query.append(" 		usermaster   u,			");
		query.append(" 		TransferFileGenerationDetails f ");
		query.append(" WHERE 						");
		query.append(" 		a.rgtn = b.rgtn 		");
		query.append(" AND	a.rgtn = f.transferNo	");
		query.append(" AND	a.sendGroupId = d.groupId	");
		query.append(" AND	a.sendUserId = d.userId		");
		query.append(" AND	a.sendLoginId  = d.loginId	");
		query.append(" AND	b.statusCode = e.statusCode	");
		query.append(" AND	a.recvCountry = c.countryCode ");
		query.append(" AND	a.rgtn = tc.rgtn 			");
		query.append(" AND	a.branchid = bm.branchid	");
		query.append(" AND	a.agentId = u.userId		");
		query.append(" AND	b.recordStatus  = 'A'		");
		query.append(" AND	b.statusCode  = ? 			");
		query.append(" AND	a.sendGroupId		= ?		"); 
		query.append(" ORDER BY a.bookingDate 			");
	
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
			Logger.log(" getDisbStatusUpdateMakerRecords result : " + result.size(), "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbStatusUpdateMakerRecords", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query 		= null;
		}
		
		RGUtil.decryptRowData(result, 4, 5 ,6, 12, 13, 14, 20,42,44);
	
		return result;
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
		catch(Throwable t)
		{
			Logger.log("Error in downloadFile :: getTransferFileData", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
		}
		
		try
		{
			Logger.log(" Data for fileGenerateInfo : " + fileGenerateInfo, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO);
	
			if(transferData!= null && transferData.size() > 0)
			{
				try
				{
					data = getTransactionCreditFileData(transferData, fileGenerateInfo);
					Logger.log(" data : " + data.size(), "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getTransactionCreditFileData : "+t, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
				}
	
				fileString = writeToFile(data);
				Logger.log(" INSIDE fileString : " + fileString, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO);
			}
			else
			{
				Logger.log("No Record Found for fileGenerateInfo : " + fileGenerateInfo, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in downloadFile :: process transferData", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
		}
	
		transferData = null;
		data = null;
	
		return fileString;
	}
	
	public ArrayList getTransactionCreditFileData(ArrayList transferData, ArrayList fileGenerateInfo) throws Throwable 
	{
		ArrayList fileData = new ArrayList();
		ArrayList userData = new ArrayList();
	
		double totalAmount = 0;
	
		String rgtn = "", routingNo = "", accountType = "", accountNo = "", bankName = "", custName = "", amount = "", currencyCode = "", recvAddress = "", txnRefNo = "", bookingDate = "", senderFName = "",senderLName="", recvAccNumber = "", recvAccHolderName = "", recvMobileNo = "", senderAddr = "", recvAddress2 = ""; 
		
		SimpleDateFormat sdf		= null;
		String fileCreationDate = "", inputTime = "", outputTime = "";
		sdf = new SimpleDateFormat("yyMMdd");//for date of file creation
	
		Calendar calendar = Calendar.getInstance();
		fileCreationDate = sdf.format(calendar.getTime());
	
		sdf			= new SimpleDateFormat("HHmm");//for input and output time of file creation
		inputTime	= sdf.format(calendar.getTime());
	
		calendar.add(calendar.MINUTE,1);//increments minutes by 1
		
		outputTime	= sdf.format(calendar.getTime());
		
		String todayDateStr			= null;
	
		sdf				= new SimpleDateFormat("ddMMyyhhmm");
		todayDateStr	= sdf.format(new java.util.Date());
		
		com.api.remitGuru.web.controller.RGUserController rgUserCntrl = new com.api.remitGuru.web.controller.RGUserController();
		RGUtil rgutil = new RGUtil();
		ArrayList holidayList = new ArrayList();
		ArrayList holidayListIN = new ArrayList();
		String dueDate = "";
	
		try
		{
			holidayList = rgUserCntrl.getHolidays((String)fileGenerateInfo.get(1), (String)fileGenerateInfo.get(0));
			//holidayListIN = rgUserCntrl.getHolidays("IN", (String)fileGenerateInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling getHolidays", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
		}
	
		//holidayList.addAll(holidayListIN);
	
		try 
		{
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
			dueDate = sdf1.format(new java.util.Date());
	
			dueDate = rgutil.calculateProcessingDate(dueDate,1,false,false,holidayList,(String)fileGenerateInfo.get(0));
	
			Date d2 = sdf1.parse(dueDate);
			sdf1.applyPattern("yyMMdd");	
			dueDate = sdf1.format(d2);
		}
		catch (Throwable t)
		{
			Logger.log("Error in calculating dueDate", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
			dueDate = "-";
		}
		
		DecimalFormat df2 = new DecimalFormat("000");
		String srNo = df2.format(Integer.parseInt("" + ((String [])transferData.get(0))[59]));
		df2 = new DecimalFormat("00000");
		String srNo2 = df2.format(Integer.parseInt("" + ((String [])transferData.get(0))[59]));
	
		String fileType = (String)fileGenerateInfo.get(4);
		DecimalFormat df1 = new DecimalFormat("0.00");
	
		for(int i = 0;i < transferData.size(); i++)
		{
			String [] temp = (String [])transferData.get(i);
		
			totalAmount += (double)Double.parseDouble(temp[10]);		
	
			rgtn		= temp[0]== null ? "":temp[0];
			routingNo	= temp[2]== null ? "":temp[2];
			accountType	= temp[4]== null ? "":temp[4];
			
			if(accountType.equals("S"))
				accountType = "S";
			else
				accountType = "C";
			
			accountNo		= temp[65] == null ? "":temp[65];
			bankName		= temp[5]== null ? "":temp[5];
			custName		= temp[6]== null ? "":temp[6];
			amount			= temp[42] == null ? "":temp[42];
			currencyCode	= temp[9]== null ? "":temp[9];
			recvAddress 	= temp[47]== null ? "":temp[47];
			txnRefNo 		= temp[63]== null ? "":temp[63];
			bookingDate 	= temp[14]== null ? "":temp[14];
			senderFName 	= temp[15]== null ? "":temp[15];
			senderLName 	= temp[16]== null ? "":temp[16];
			recvAccNumber 	= temp[44]== null ? "":temp[44];
			recvAccHolderName = temp[64]== null ? "":temp[64];
			recvMobileNo	= temp[51]== null ? "":temp[51];
			senderAddr		= temp[21]== null ? "":temp[21];
			recvAddress2	= temp[66]== null ? "":temp[66];
	
			String decAccNo = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decAccNo = encDec.decryptString(accountNo.trim());
			}
			catch(Throwable t)
			{
				decAccNo = accountNo;
				Logger.log("Error while decrypting data getTransactionCreditFileData: "+accountNo, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
			}
			
			String decRecvAddress = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decRecvAddress = encDec.decryptString(recvAddress.trim());
			}
			catch(Throwable t)
			{
				decRecvAddress = recvAddress;
				Logger.log("Error while decrypting data getTransactionCreditFileData: "+recvAddress, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
			}
			String decRecvAddress2 = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decRecvAddress2 = encDec.decryptString(recvAddress2.trim());
			}
			catch(Throwable t)
			{
				decRecvAddress2 = recvAddress2;
				Logger.log("Error while decrypting data getTransactionCreditFileData: "+recvAddress2, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
			}
			
			String decFName = "",decLName="";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decFName = encDec.decryptString(senderFName.trim());
			}
			catch(Throwable t)
			{
				decFName = senderFName;
				Logger.log("Error while decrypting data getTransactionCreditFileData: "+senderFName, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
			}
			
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decLName = encDec.decryptString(senderLName.trim());
			}
			catch(Throwable t)
			{
				decLName = senderLName;
				Logger.log("Error while decrypting data getTransactionCreditFileData: "+senderLName, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
			}
			String decAccNo1 = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decAccNo1 = encDec.decryptString(recvAccNumber.trim());
			}
			catch(Throwable t)
			{
				decAccNo1 = recvAccNumber;
				Logger.log("Error while decrypting data getTransactionCreditFileData: "+recvAccNumber, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
			}
			
			String decAccHolderName = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decAccHolderName = encDec.decryptString(recvAccHolderName.trim());
			}
			catch(Throwable t)
			{
				decAccHolderName = recvAccHolderName;
				Logger.log("Error while decrypting data getTransactionCreditFileData: "+recvAccHolderName, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
			}
			
			String decRecvMobNo = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decRecvMobNo = encDec.decryptString(recvMobileNo.trim());
			}
			catch(Throwable t)
			{
				decRecvMobNo = recvMobileNo;
				Logger.log("Error while decrypting data getTransactionCreditFileData: "+recvMobileNo, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
			}
			
			String decSendAddr="";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decSendAddr = encDec.decryptString(senderAddr.trim());
			}
			catch(Throwable t)
			{
				decSendAddr = senderAddr;
				Logger.log("Error while decrypting data getTransactionCreditFileData: "+senderAddr, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
			}
			
			if((decSendAddr + " " + temp[24]).length() > 35)
				decSendAddr = (decSendAddr + " " + temp[24]).substring(0, 35);
			else
				decSendAddr = decSendAddr + " " + temp[24];
			
			amount = df1.format(Double.parseDouble(""+amount));
	
			if(custName.length() > 35)
				custName = custName.substring(0, 35);
			else
				custName = custName;
	
			String add1 = (temp[21].equals("") ? temp[22] : temp[21]);
			if((add1 + " " + temp[24]).length() > 35)
				add1 = (add1 + " " + temp[24]).substring(0, 35);
			else
				add1 = add1 + " " + temp[24];
	
			String recvFullAddr = decRecvAddress +" "+decRecvAddress2;
			
			try 
			{
				SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
	
				Date d3 = sdf2.parse(bookingDate);
				sdf2.applyPattern("yyMMdd");	
				bookingDate = sdf2.format(d3);
			}
			catch(Throwable t)
			{
				Logger.log("Error in calculating bookingDate", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
				bookingDate = "-";
			}
		
			ArrayList impsCheck = new ArrayList();
			impsCheck = createMultiRefAmtforBony(Double.parseDouble(""+amount), rgtn); //rgtn);
	
			String FDB_SWIFT_CODE = EnvProperties.getPropertyValue("FDB_SWIFT_CODE") == null ? "FIDTNGL0AXXX" : EnvProperties.getPropertyValue("FDB_SWIFT_CODE");
			String MCB_SWIFT_CODE = EnvProperties.getPropertyValue("MCB_SWIFT_CODE") == null ? "MXBSUS30" : EnvProperties.getPropertyValue("MCB_SWIFT_CODE");
			
			if(impsCheck != null && impsCheck.size() > 0)
			{
				for(int ii= 0; ii < impsCheck.size(); ii++)
				{
					String aa[] = (String [])impsCheck.get(ii);
					UUID uuid = UUID.randomUUID();
				
					userData.add("{1:F01"+FDB_SWIFT_CODE+"0000000000}{2:I103"+MCB_SWIFT_CODE+"XXXXN}{3:{108:" + bookingDate + "1522190165}{121:" + uuid + "}}{4:");
					userData.add(":20:"+aa[1]);
					userData.add(":23B:CRED");
	
					if("VND".equals(temp[41]) || "JPY".equals(temp[41]))
						userData.add(":32A:"+bookingDate+temp[41]+((amount.replace(".",",")).substring(0, amount.length()-2)));
					else
						userData.add(":32A:"+bookingDate+temp[41]+(amount.replace(".",",")));
	
					userData.add(":50F:/"+decAccNo);
					userData.add("1/"+(decFName+" "+decLName));//sender name
					userData.add("2/"+checkMaxLength(decSendAddr,33));		// sender address  .replaceAll(","," ")
					
					//if(decSendAddr.length() > 35)
						//userData.add("2/"+(decSendAddr.substring(35,decSendAddr.length())).replaceAll(","," "));		// sender address
					
					String senderadd2 = ((temp[25]+","+temp[27]+","+temp[28])).trim(); //.replaceAll(",,",",")
					/*String senderadd2 =  temp[25] ==null ? "" : temp[25];
	
					if(null !=  temp[27] && !"".equals( temp[27]))
					{
						if("".equals(senderadd2))
							senderadd2 = senderadd2 + temp[27];
						else
							senderadd2 = senderadd2+ "," + temp[27];
					}
	
					if(null !=  temp[28] && !"".equals( temp[28]))
					{
						if("".equals(senderadd2))
							senderadd2 = senderadd2 + temp[28];
						else
							senderadd2 = senderadd2 + "," + temp[28];
					}*/
	
					if(senderadd2.length() > 30)
						senderadd2 = ((temp[25]+","+","+temp[28])).trim(); 
	
					String senderadd2Split = "/";
					if("".equals(senderadd2))
						senderadd2Split = "";
					
					userData.add("3/"+temp[26]+senderadd2Split+senderadd2);
	
	
					if(("NA".equals(temp[74]) || "NANA".equals(temp[74]) || "NANANA".equals(temp[74])))
					{
						String slashReq = "";
						
						if("IN".equals(temp[40]))
							slashReq = "/";
					
						userData.add(":57A:" + slashReq +(("NA".equals(temp[45]) || "NANA".equals(temp[45]) || "NANANA".equals(temp[45]))  ? "" : checkMaxLengthFillX(temp[45],11)));//reciever ifsc code
					}
					else
					{
						String line2 = (("NA".equals(temp[45]) || "NANA".equals(temp[45]) || "NANANA".equals(temp[45]))  ? "" : checkMaxLengthFillX(temp[45],11));
						
						String slashReq = "";
						if(!"".equals(line2))
						{
							slashReq = "/";
					
							if("JP".equals(temp[40]))//"CA".equals(temp[40]) ||
								slashReq = "//";
						}
					
						userData.add(":57A:" + slashReq + temp[74]);//reciever ifsc code
					
						if(!"".equals(line2) && !"IN".equals(temp[40]) && !"US".equals(temp[40]))
							userData.add((("NA".equals(temp[45]) || "NANA".equals(temp[45]) || "NANANA".equals(temp[45]))  ? "" : checkMaxLengthFillX(temp[45],11)));//reciever ifsc code	
					}
					
					
					userData.add(":59F:/"+decAccNo1);//recvAccNumber
					userData.add("1/"+decAccHolderName); // receiver fullName
					userData.add("2/"+checkMaxLength(recvFullAddr, 33));		// receiver address  .replaceAll(","," ")
					
					//if(recvFullAddr.length() > 35)
						//userData.add("2/"+(recvFullAddr.substring(35,recvFullAddr.length())).replaceAll(","," "));		// // receiver address
					
					String recvadd2 = ((temp[49]+","+temp[48]+","+temp[50])).trim(); //.replaceAll(",,",",")
					/*String recvadd2 =  temp[49] ==null ? "" : temp[49];
	
					if(null !=  temp[48] && !"".equals( temp[48]))
					{
						if("".equals(recvadd2))
							recvadd2 = recvadd2 + temp[48];
						else
							recvadd2 = recvadd2+ "," + temp[48];
					}
	
					if(null !=  temp[50] && !"".equals( temp[50]))
					{
						if("".equals(recvadd2))
							recvadd2 = recvadd2 + temp[50];
						else
							recvadd2 = recvadd2 + "," + temp[50];
					}*/
	
					if(recvadd2.length() > 30)
						recvadd2 = ((temp[49]+","+","+temp[50])).trim(); 
	
					String recvadd2Split = "/";
					if("".equals(recvadd2))
						recvadd2Split = "";
	
					userData.add("3/"+temp[75]+recvadd2Split+recvadd2);  //40 -> 75
					
					userData.add(":71A:OUR");
	
	
					String txnType = "P2P";
	
					if("CORPORATE".equals(temp[72]) && "CORPORATE".equals(temp[76])) 
						txnType = "B2B";
					else if("INDIVIDUAL".equals(temp[72]) && "CORPORATE".equals(temp[76]))
						txnType = "P2B";
					else if("CORPORATE".equals(temp[72]) && "INDIVIDUAL".equals(temp[76]))
						txnType = "B2P";
					
					if("CN".equals(temp[40]))
						userData.add(":72:/" + txnType + "/"+temp[9]+"/R//" + temp[69]);//receivingCurrency temp[71]   B2B  based on sender   9- send currency code / 41 recv curr code
					else
						userData.add(":72:/" + txnType + "/"+temp[9]+"/R//" + temp[69] +"/"+  (temp[71] == null ? "" : temp[71]));//receivingCurrency temp[71]   B2B  based on sender   9- send currency code / 41 recv curr code
	
					//userData.add("/INS/TXID/"+temp[8]+"/"+temp[67]);
					
					userData.add("/INS/TXID/NGA/"+temp[67]);
					
					String profession = "";
					if("Personal Income".equalsIgnoreCase(temp[68]))
						profession = "PIE";
					else if("Salaried".equalsIgnoreCase(temp[68]))
						profession = "SAL";
					else if("Business".equalsIgnoreCase(temp[68]))
						profession = "BUS";
					else if("Loan".equalsIgnoreCase(temp[68]))
						profession = "LON";
					else
						profession = "ABC";
	
					userData.add("/SND/" + profession);									//Personal Income -PIE / Salaried -SAL / Business -BUS / Loan -LON
					userData.add("/BNF/"+decRecvMobNo + ("".equals(accountType) ? "" : ("/"+accountType)));// decRecvMobNo.replaceAll("-",""));
					//userData.add("/FXR/45676eiFYkugjSWTxyz57j65n83m");
					userData.add("/FXR/" + (null == temp[73] ? "" : temp[73]));
					
					String nationality = "";
					if(null != temp[77] && !"".equals(temp[77]))
					{
						nationality = temp[77];
					}
					else
					{
						nationality = temp[26];
					}
					//77B:/ORDERRES/NG/LAGOS
					if("TR".equals(temp[40]))
						userData.add(":77B:/ORDERRES/" + nationality + "/"+temp[25]);
					userData.add("-}");
				}
			}
		}
		
		Logger.log(" 7 userData : " + userData, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO);
		
		fileData.add(userData);
	
		userData = null;
	
		return fileData;		
	}
	
	public ArrayList createMultiRefAmtforBony(double sendAmount, String txnRefnumber)
	{
		ArrayList impsCheck = new ArrayList();
		DecimalFormat df1 = new DecimalFormat("0.00");
		double result1 = 0.0; 
	
		try
		{
			if(sendAmount > 7500 && false)
			{
				result1 = sendAmount % 7500;
				int co = (int) (sendAmount / 7500);
	
				if (result1 == 0.0)
					co = co - 1;
	
				for(int ii=0; ii <= co; ii++)
				{
					if((sendAmount - 7500) > 0)
					{
						String aa[] = new String [3];
						if(ii != 0)
							txnRefnumber = createMessageID(txnRefnumber);
						
						aa[0] = "7500.00";
						aa[1] = txnRefnumber;
						impsCheck.add(aa);
						sendAmount = sendAmount - 7500;
					}
					else
					{
						String aa[] = new String [3];
						
						if(ii != 0)
							txnRefnumber = createMessageID(txnRefnumber);
						aa[0] = df1.format(Double.parseDouble(""+sendAmount));
						aa[1] = txnRefnumber;
						impsCheck.add(aa);
					}
				}
			}
			else
			{
				String aa[] = new String [3];
				aa[0] = df1.format(Double.parseDouble(""+sendAmount));  //String.valueOf(sendAmount);
				aa[1] = txnRefnumber;
				impsCheck.add(aa);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while sendAmount : "+sendAmount+" txnRefnumber : "+txnRefnumber, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
		}
		return impsCheck;
	}
	
	public String createMessageID(String rgtn)
	{
		String result = "";
		try
		{
			char lastChar = rgtn.charAt(rgtn.length()-1);
			Logger.log("lastChar : "+lastChar, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO);
			if(!Character.isDigit(lastChar))
			{
				//increment the ascii value of char and update it in RGTN value
				int asciiVal = (int)lastChar + 1;
				Logger.log("ASCII value : "+asciiVal, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO);
				char toAppend = (char)asciiVal;
				String val = rgtn.substring(0,rgtn.length()-1);
				Logger.log("value after removing lastChar char : "+val, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO);
				result = val+toAppend;
			}
			else
			{
				//add A to the start of the RGTN ....
				result = rgtn+"A";
			}
		}
		catch(Throwable t)
		{
			Logger.log("erorr occured at createMessageID() for rgtn : "+rgtn, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
		}
		return result;
	}
	
	public ArrayList getTransferFileData(ArrayList fileGenerateInfo)
	{
		com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result				= new ArrayList();		
	
		if(((String)fileGenerateInfo.get(4)).equals("V"))
		{
			query.append(" SELECT					");
			query.append(" 		b.transferNo,		");//0
			query.append(" 		c.achAccId,			");
			query.append(" 		c.routingNumber,	");
			query.append(" 		c.accountNo,		");
			query.append(" 		c.accountType,		");
			query.append(" 		c.bankName,			");//5
			query.append(" 		c.accountHolder,	");
			query.append(" 		c.debitValue,		");
			query.append(" 		c.countryCode,		");
			query.append(" 		c.currencyCode,		");
			query.append(" 		c.creditValue,		");//10
			query.append(" 		c.creditValue2,		");//11
			query.append(" 		c.creditValue3,		");//12
			query.append(" 		c.debitValue,		");//13
			query.append(" 		c.groupId,			");
			query.append(" 		c.userId,			");
			query.append(" 		c.loginId,			");
			query.append(" 		c.createdDate,		");
			query.append(" 		d.firstName,		"); //18
			query.append(" 		d.lastName,			"); //19
			query.append(" 		b.srDtlNo,			"); //20
			query.append(" 		REPLACE(REPLACE(d.address1, CHAR(13),' '), CHAR(10),' '),	"); //21	
			query.append(" 		REPLACE(REPLACE(d.address2, CHAR(13),' '), CHAR(10),' '),	"); //22	
			query.append(" 		REPLACE(REPLACE(d.address3, CHAR(13),' '), CHAR(10),' '),	"); //23	
			query.append(" 		d.street,			"); //24		
			query.append(" 		d.city,				"); //25		
			query.append(" 		d.countryCode,		"); //26	
			query.append(" 		d.state,			"); //27		
			query.append(" 		d.zip,				"); //28
			query.append(" 		a.srNo				"); //29
			query.append(" FROM						");
			query.append(" 		TransferFileGeneration a,			");
			query.append(" 		TransferFileGenerationDetails b,	");
			query.append(" 		ACHAccount c,				");
			query.append(" 		Sender d					");
			query.append(" WHERE							");
			query.append(" 		a.srNo = b.srNo 			");
			query.append(" 	AND b.transferNo = c.achAccId 	");
			query.append(" 	AND c.userId = d.userId 		");
			query.append(" 	AND c.loginId = d.loginId 		");
			query.append(" 	AND c.groupId = d.groupId 		");
			query.append(" 	AND a.srNo			= ?			");
			query.append(" 	AND a.groupId		= ?			");
			query.append(" 	AND a.countryCode	= ?			");
			query.append(" 	AND a.currencyCode	= ?			");
			query.append(" 	AND a.fileType		= ?			");
	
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
		}
		else
		{
			query.append(" 	SELECT				");
			query.append("	b.transferNo,		"); //0
			query.append(" 	e.achAccId,			");
			query.append(" 	e.routingNumber,	");
			query.append(" 	e.accountNo,		");
			query.append(" 	e.accountType,		");
			query.append(" 	e.bankName,			"); //5
			query.append(" 	e.accountHolder,	");
			query.append(" 	e.referenceNumber,	");
			query.append(" 	c.sendCountryCode,	");
			query.append(" 	c.sendCurrencyCode,	");
			query.append(" 	c.sendAmount,		"); //10
			query.append(" 	c.sendGroupId,		");
			query.append(" 	c.sendUserId,		");
			query.append(" 	c.sendLoginId,		");
			query.append(" 	c.bookingDate_tz,		"); //14
			query.append(" 	d.firstName,		"); //15
			query.append(" 	d.lastName,			"); //16
			query.append(" 	d.emailId,			"); //17		
			query.append(" 	d.telNo,			"); //18		
			query.append(" 	d.fax,				"); //19		
			query.append(" 	d.mobile,			"); //20		
			query.append(" 	REPLACE(REPLACE(d.address1, CHAR(13),' '), CHAR(10),' '),	"); //21	
			query.append(" 	REPLACE(REPLACE(d.address2, CHAR(13),' '), CHAR(10),' '),	"); //22	
			query.append(" 	REPLACE(REPLACE(d.address3, CHAR(13),' '), CHAR(10),' '),	"); //23	
			query.append(" 	d.street,		"); //24		
			query.append(" 	d.city,			"); //25		
			query.append(" 	d.countryCode,	"); //26	
			query.append(" 	d.state,		"); //27		
			query.append(" 	d.zip,			"); //28         
			query.append(" 	c.groupTxnFee,	");   		
			query.append(" 	c.custTxnFee,	"); //30
			query.append(" 	c.conversionRate,	");
			query.append(" 	c.groupTxnSpread,	");		
			query.append(" 	c.rgTxnSpread,		");		
			query.append(" 	c.merchTxnSpread,	");		
			query.append(" 	c.totalspread,		");	//35
			query.append(" 	c.receiveModeCode,	");
			query.append(" 	c.recvFirstName,	");        	
			query.append(" 	c.recvMiddleName,	");        	
			query.append(" 	c.recvLastName,		");     
			query.append(" 	c.recvCountryCode,	");	//40	
			query.append(" 	c.recvCurrencyCode,	");
			query.append(" 	c.recvAmount,		");
			query.append(" 	c.recvBankName,		");
			query.append(" 	c.recvAccNumber,	");
			query.append(" 	c.recvMicr,		"); //45
			query.append(" 	c.fircPurpose,	");
			query.append(" 	REPLACE(REPLACE(c.recvAddress, CHAR(13),' '), CHAR(10),' '),	");
			query.append(" 	c.recvState,	");            	
			query.append(" 	c.recvCity,		");//recvCity
			query.append(" 	c.recvPinCode,	"); //50	
			query.append(" 	c.recvMobileNo,	");
			query.append(" 	c.recvEmailId,	");
			query.append(" 	g.country,		");
			query.append(" 	CONVERT(varchar, f.payDate, 101),	");
			query.append(" 	f.statusCode,	"); //55
			query.append(" 	f.conversionRateApplied, "); //56
			query.append(" 	h.receiveModeDesc,	"); //57
			query.append(" 	b.srDtlNo,		"); //58
			query.append(" 	a.srNo,			"); //59
			query.append(" 	c.recvDob,		"); //60
			query.append(" 	k.dob,			"); //61
			query.append(" 	c.rgtn,			"); //62
			query.append(" 	c.txnRefNo,		"); //63
			query.append(" 	c.recvAccHolderName,"); //64
			query.append(" CASE						");
			query.append("		WHEN c.sendModeCode='CIP' THEN sc.accountNo		");
			query.append("		WHEN c.sendModeCode='IBTR' THEN sc.accountNo	");
			query.append("		WHEN c.sendModeCode='ACH' THEN e.accountNo		");
			query.append(" END 'accountNo',										");	//65
			query.append(" 		REPLACE(REPLACE(c.recvAddress2, CHAR(13),' '), CHAR(10),' '),	");//66
			query.append(" 		d.uniqueIdentifierValue,	");//67
			query.append(" 		tk.sourceOFFunds,		");//68
			query.append(" 		gp.purposeCode,			");//69
			query.append(" 		d.profession,			");//70
			query.append(" 		prf.professionCode,		");//71
			query.append(" 		d.customerType,			");//72
			query.append(" 		c.quoteId,				");//73
			query.append(" 		c.recvBankBranch,		");//74
			query.append(" 		c.recvCountry,			");//75
			query.append(" 		c.receiverType,			");//76
			query.append(" 		d.citizenship			");//77
			query.append(" 	FROM									");
			query.append(" 		TransferFileGeneration a,			");
			query.append(" 		TransferFileGenerationDetails b,	");
			query.append(" 		Transactions c LEFT JOIN TxnAchDtls e on  c.rgtn = e.rgtn ");
			query.append(" 			 LEFT JOIN TxnCipDtls sc LEFT JOIN (select sendAccId,sortcode from senderaccount) o ON sc.sendAccId = o.sendAccId ON c.rgtn = sc.rgtn ");//LEFT JOIN city ct on c.recvCity=ct.cityCode
			query.append(" 			 LEFT JOIN GroupPurpose gp ON convert(varchar, gp.purposeId ) = c.fircPurpose, ");
			
			query.append("		TxnKycDtls tk,		");
	
			query.append(" 		Sender d			");		
			query.append(" 			 LEFT JOIN Profession prf ON prf.prfId = d.profession, ");
	
			query.append(" 		TransactionStatusDetails f,	");
			query.append(" 		Country g,			");
			query.append(" 		ReceiveMode h,		");
			query.append(" 		UserMaster k		");
			query.append(" 	WHERE					");
			query.append(" 		a.srNo = b.srNo 	");
			query.append(" 	AND b.transferNo = c.rgtn 		");
			query.append(" 	AND c.sendUserId = d.userId 	");
			query.append(" 	AND c.sendGroupId = d.groupId 	");
			query.append(" 	AND c.sendUserId = k.userId 	");
			query.append(" 	AND c.sendGroupId = k.groupId 	");
			query.append(" 	AND c.rgtn = f.rgtn 			");
			query.append(" 	AND c.rgtn = tk.rgtn 			");
			query.append(" 	AND c.recvCountry	= g.countryCode		");
			query.append(" 	AND c.receiveModeCode= h.receiveModeCode ");
			query.append(" 	AND f.recordStatus	= 'A' ");
			query.append(" 	AND a.srNo			= ?	");
			query.append(" 	AND a.groupId		= ?	");
			query.append(" 	AND a.countryCode	= ?	");
			query.append(" 	AND a.currencyCode	= ?	");
			query.append(" 	AND a.fileType		= ?	");
	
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
		}
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileGenerateInfo.get(0));
			Logger.log(" getTransferFileData params : " + params + "\n result : " + result.size(), "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			result = null;
			Logger.log("Error in getTransferFileData", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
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
	
	public String writeToFile(ArrayList data)throws Throwable
	{
		int arrayLen = data.size();
		String fileData = "";
		
		for(int i = 0; i < arrayLen; i++)
		{
			ArrayList recordData = (ArrayList)data.get(i);
			int recordDataSize = recordData.size();
			
			for(int j = 0;j < recordDataSize ;j++)
			{
				fileData += ""+recordData.get(j)+"";
	
				if(j != recordDataSize - 1)
				{
					fileData += "\r\n";
				}
				else
				{
					if(i != arrayLen - 1)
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
	
	public String checkMaxLength(String data, int len)
	{
		return data.length() > len ? data.substring(0,len) : data;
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
	
	public String checkMaxLengthFillX(String data, int len)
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
				result = result+"X";
			}
		}
		else
		{
			result = data;
		}
		//return data.length() > len ? data.substring(0,len) : data;
		return result;
	}
	
	public int updateTxnUploadStatus(ArrayList updData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer updQry		        	= new StringBuffer();
		int updateResult		            = -1;
		
		try
		{
			updQry.append("	UPDATE  					");
			updQry.append("	TransactionStatusDetails SET");
			updQry.append("	statusCode		= ?,		");//0
			updQry.append(" statusRemarks	= ?, 		");
			updQry.append("	updatedBy		= ?,		");//1
			updQry.append("	ResponeCodeDesc = ?,		");//1
			updQry.append("	updatedDate		= GETDATE() ");
			updQry.append("	WHERE						");
			updQry.append("		rgtn 			= ?		");//2
			updQry.append("	AND	recordStatus 	= 'A'	");
			
			params.add((String)updData.get(2));//statusCode
			paramTypes.add(0);
			params.add((String)updData.get(4));//statusRemarks
			paramTypes.add(0);
			params.add((String)updData.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)updData.get(5));//updatedBy
			paramTypes.add(0);
			params.add((String)updData.get(1));//rgtn
			paramTypes.add(0);
		
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)updData.get(0));
				Logger.log(" updateTxnUploadStatus updQry : " + updQry + "\n params : " + params + "\n updateResult : " + updateResult, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO);
			}
			catch(Throwable t) 
			{
				Logger.log("Error in updateTxnUploadStatus", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
				updateResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnUploadStatus", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}
		return updateResult;
	}
	
	public ArrayList getDebitTransactionDtls(String groupId,String rgtn)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	
		query.append(" SELECT							");
		query.append("		responseCode,				");
		query.append("		responseMessage	,			");
		query.append("		transactionID	,			");
		query.append("		transactionStatus			");
		query.append(" FROM								");
		query.append("		debitTransactionReqResDtls	");
		query.append("	WHERE rgtn = ?					");
		query.append("	AND responseCode <> ''			");
		query.append("	ORDER BY createdDate DESC 		");
	
		params.add(rgtn); 
		paramTypes.add(0); 
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
	
			//Logger.log(" getDebitTransactionDtls query :"+query + "\n params :" +params+ "\n result :" +result.size(), "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDebitTransactionDtls", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
	
		return result;
	}
	
	public void fdbSFTPFileGenerate(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "FDB_SFTP_FILE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("FDB_SFTP_FILE_DAEMON >> Exception in checking Daemon Status groupId : "+groupId, "FDBSFTPDaemon.java", "FDBSFTPDaemon", e, Logger.CRITICAL, groupId);
		}

		if(daemonResult != null && daemonResult.size() > 0)
		{
			for(int i=0; i < daemonResult.size(); i++)
			{
				String temp[] = (String [])daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}
		
		Logger.log("FDB_SFTP_FILE_DAEMON >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			
			String strGroupId = groupId, sendCountry = "", sendCurrency = "", recvCountry = "", recvCurrency = "", msg = "", fileType = "T", transferType = "C", bankId = "US10", srNo = "", disbursementFile = "", lsResult = "", directory = "/Inflows/", outFilePath = "", fileName = "", rgtn = "",recvIsoCountryCode = "";
			boolean flag = false;

			String strUserId = "",branchSolId = "",txnRefNo = "",agentLoginId = "",txnAmtPayable = "",debitAccountNo= "",sendRoleId = "",sendModeCode = "",programCode = "",sendAmount = "",convSendAmount = "",sftpUploadFlag="";

			Logger.log("Daemon started", "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);

			ArrayList txnData = new ArrayList();
			ArrayList txnInfo = new ArrayList();
			
			String ADMIN_DOWNLOAD_PATH = EnvProperties.getValue("ADMIN_DOWNLOAD_PATH",strGroupId) == null ? EnvProperties.getValue("ADMIN_DOWNLOAD_PATH") : EnvProperties.getValue("ADMIN_DOWNLOAD_PATH",strGroupId);

			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			GroupRiskLimitController grl = new GroupRiskLimitController();
			
			try
			{
				txnInfo.add(strGroupId);
				txnInfo.add("152");

				txnData = getDisbStatusUpdateMakerRecords(txnInfo);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getDisbStatusUpdateMakerRecords", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL,strGroupId);
			}

			int recCount = txnData.size();

			ArrayList fileGenerateInfo = new ArrayList();
			
			for(int x=0; x < recCount; x++)
			{
				String [] temp = (String [])txnData.get(x);
				
				srNo = temp[44] == null  ? "" :temp[44];
				rgtn = temp[0] == null  ? "" :temp[0];
				sendCountry = temp[7] == null  ? "" :temp[7];
				sendCurrency = temp[8] == null  ? "" :temp[8];
				recvCountry = temp[15] == null  ? "" :temp[15];
				recvCurrency = temp[16] == null  ? "" :temp[16];
				sendAmount = temp[9] == null  ? "" :temp[9];
				strUserId 	= temp[2] == null  ? "" :temp[2];
				txnRefNo 	= temp[36] == null  ? "" :temp[36];
				debitAccountNo = temp[42] == null  ? "" :temp[42];
				branchSolId = temp[45] == null  ? "" :temp[45];
				agentLoginId = temp[46] == null  ? "" :temp[46];
				txnAmtPayable = temp[47] == null  ? "" :temp[47];
				sendRoleId = temp[48] == null  ? "" :temp[48];
				sendModeCode = temp[49] == null  ? "" :temp[49];
				programCode = temp[50] == null  ? "" :temp[50];
				convSendAmount = temp[51] == null  ? "" :temp[51];
				sftpUploadFlag = temp[52] == null  ? "N" :temp[52];
				recvIsoCountryCode = temp[53] == null  ? "" :temp[53].toUpperCase();
				
				Logger.log(" srNo : " + srNo + "\n rgtn : " + rgtn + "\n sendCountry : " + sendCountry + "\n sendCurrency : " + sendCurrency+ " sftpUploadFlag :"+sftpUploadFlag , "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);
				
				com.api.remitGuru.component.util.TransFastIntegrations tfIntegration = new com.api.remitGuru.component.util.TransFastIntegrations();
			
				HashMap<String, String> map = new HashMap<String, String>();
			
				ArrayList existData = new ArrayList<>();
				try
				{
					existData = getDebitTransactionDtls(strGroupId,rgtn);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getDebitTransactionDtls", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL,strGroupId);
				}
				
				String responseMessage = "",responseCode = "", responseData = "";
				String transactionID = "",transactionStatus = "", transactionDate = "";
				
				if(null != existData && existData.size() > 0 && "Y".equals(sftpUploadFlag))
					continue;
				
				if(null != existData && existData.size() > 0)
				{
					String [] temp1 = (String [])existData.get(0);
					
					responseCode = temp1[0] == null  ? "" :temp1[0];
					transactionID = temp1[2] == null  ? "" :temp1[2];
				}
				else
				{
					ArrayList <String> exData = new ArrayList <String>();
					
					exData.add(strGroupId);
					exData.add(strUserId);
					exData.add(rgtn);
					exData.add(txnAmtPayable);
					exData.add(txnRefNo);
					exData.add(branchSolId);
					exData.add(agentLoginId);
					exData.add(debitAccountNo);
					exData.add(recvIsoCountryCode);
					exData.add(recvCurrency);
						
					try
					{
						map = tfIntegration.debitTransactionIntegration(exData);
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in debitTransactionIntegration ", "FDBSFTPDaemon.java","FDBSFTPDaemon", t, Logger.CRITICAL, strGroupId);
					}
					
					Logger.log("final debit response respResult : " + map, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);
				
					if(null != map && map.size() > 0)
					{					
						responseMessage 		= map.get("ResponseMessage") == null ? "" : map.get("ResponseMessage").trim();
						responseCode 			= map.get("ResponseCode") == null ? "" : map.get("ResponseCode").trim();
						responseData 			= map.get("Data") == null ? "" : map.get("Data").trim();
						transactionID 			= map.get("TransactionID") == null ? "" : map.get("TransactionID").trim();
						transactionStatus 		= map.get("TransactionStatus") == null ? "" : map.get("TransactionStatus").trim();
						transactionDate 		= map.get("TransactionDate") == null ? "" : map.get("TransactionDate").trim();
					}
				}
					
				if("00".equalsIgnoreCase(responseCode) && !"".equals(transactionID))
				{
					try 
					{
						fileGenerateInfo = new ArrayList();
						
						fileGenerateInfo.add(strGroupId);//0
						fileGenerateInfo.add(sendCountry);
						fileGenerateInfo.add(sendCurrency);
						fileGenerateInfo.add(srNo);
						fileGenerateInfo.add(fileType);
						fileGenerateInfo.add(transferType);//5
						fileGenerateInfo.add(rgtn);
						fileGenerateInfo.add(sendCountry);
						fileGenerateInfo.add(sendCurrency);	
						fileGenerateInfo.add(bankId);//9
						
						disbursementFile = downloadFile(fileGenerateInfo);
						
						java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd");
						String todayDate = sdf.format(new java.util.Date()); 
						long epoch = System.currentTimeMillis()/1000;  
						//fileName = "MT103FIN" + strGroupId + sendCountry + sendCurrency + "_" + srNo + "_" + rgtn + "_" + todayDate + ".txt";
						
						fileName = rgtn+ "_"+epoch+".mcd";
						
						if(!"".equals(disbursementFile))
						{
							java.io.PrintWriter prout = null;
							
							try
							{
								prout = new java.io.PrintWriter(new java.io.FileWriter(ADMIN_DOWNLOAD_PATH + "FDB/" + fileName, false));
								prout.print(disbursementFile);
								flag = true;
							}
							catch(Exception e)
							{
								Logger.log("Error in PrintWriter fileName : " + fileName, "FDBSFTPDaemon.java", "FDBSFTPDaemon", e, Logger.CRITICAL,strGroupId);
							}
							finally
							{
								prout.close();
								prout = null;
							}
							
							Logger.log(" fileName got ended : " + fileName + "\n flag : " + flag, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);
							
							if(flag && !"Y".equals(sftpUploadFlag))
							{
								try
								{
									String hostname = EnvProperties.getPropertyValue("FDB_SFTP_HOSTNAME") == null ? "0" : EnvProperties.getPropertyValue("FDB_SFTP_HOSTNAME");
									String sftpUser = EnvProperties.getPropertyValue("FDB_SFTP_USERNAME") == null ? "0" : EnvProperties.getPropertyValue("FDB_SFTP_USERNAME");
									String privateKey = EnvProperties.getPropertyValue("FDB_SFTP_PRIVATEKEY") == null ? "0" : EnvProperties.getPropertyValue("FDB_SFTP_PRIVATEKEY");
									String port = EnvProperties.getPropertyValue("FDB_SFTP_PORT") == null ? "22" : EnvProperties.getPropertyValue("FDB_SFTP_PORT");

									JSch jsch = new JSch();
									Session session1 = null;
									Channel channel = null;
									ChannelSftp sftpChannel = null;
		
									try 
									{
										session1 = jsch.getSession(sftpUser, hostname, Integer.parseInt(port));
										session1.setPassword(privateKey);
										session1.setConfig("StrictHostKeyChecking", "no");
		
										session1.connect();
		
										Logger.log(" session1 isConnected : " + session1.isConnected(), "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);
		
										if(session1.isConnected())
										{
											channel = session1.openChannel("sftp");
											channel.connect();
		
											Logger.log(" channel isConnected : " + channel.isConnected(), "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);
		
											if(channel.isConnected())
											{
												sftpChannel 	= (ChannelSftp) channel;
												File localFile 	= new File(ADMIN_DOWNLOAD_PATH + "FDB/" );
												
												FilenameFilter textFilter = new FilenameFilter() 
												{
													public boolean accept(File dir, String name) 
													{
														boolean fileExist = (name.toLowerCase().endsWith(".txt")) || (name.toLowerCase().endsWith(".xls")) || (name.toLowerCase().endsWith(".csv"))|| (name.toLowerCase().endsWith(".mcd"));
														return fileExist;
													}
												};					
		
												File[] files = localFile.listFiles(textFilter);
		
												Logger.log(" localFile.isDirectory() : " + localFile.isDirectory() + "\n files : " + files.length, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);
		
												if(localFile.isDirectory()) 
												{
													outFilePath = ADMIN_DOWNLOAD_PATH + "FDB/" + fileName;
													
													sftpChannel.put(outFilePath, fileName);
	
													lsResult = "Y";
													msg		 = lsResult;
													Logger.log("HERE File put on sftp successful : " + fileName, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);
													/*for(File file : files) 
													{
														if(fileName.equals(file.getName()))
														{
															outFilePath = ADMIN_DOWNLOAD_PATH + "FDB/" + fileName;
															
															sftpChannel.put(outFilePath, fileName);
			
															lsResult = "Y";
															msg		 = lsResult;
															Logger.log(" HERE ", "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);
															break;
														}
													}*/
												}
												else
												{
													lsResult = "N";
													msg	  	 = "Directory Not Found";
												}
											}
											else
											{
												msg = "Exception while connecting channel";
												Logger.log("Exception while channel.isConnected() : " +channel.isConnected(), "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);
											}
										}
										else
										{
											msg = "Connection Failed";		
											Logger.log("Connection Failure session1.isConnected() : " +session1.isConnected(), "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);
										}
		
										sftpChannel.exit();
										session1.disconnect();
									}
									catch(JSchException e) 
									{
										msg = "Exception while connecting SFTP";	
										Logger.log("Exception while connecting SFTP JSchException : " , "FDBSFTPDaemon.java", "FDBSFTPDaemon", e, Logger.CRITICAL,strGroupId);
									}
									catch(Exception e) 
									{
										msg = "Exception while connecting SFTP";
										Logger.log("Exception while connecting SFTP : " , "FDBSFTPDaemon.java", "FDBSFTPDaemon", e, Logger.CRITICAL,strGroupId);
									}
									finally 
									{
										if(sftpChannel != null)
										{
											sftpChannel.disconnect();
											sftpChannel = null;
										}
											
										if(channel != null)
										{
											channel.disconnect();
											channel = null;
										}
											
										if(session1 != null)
										{
											session1.disconnect();
											session1 = null;
										}
										else
										{
											session1 = null;
										}
									}
								}
								catch(Throwable e) 
								{
									msg = "Exception while putting file in SFTP";
									Logger.log(" Exception while putting file in SFTP : " + e, "FDBSFTPDaemon.java", "FDBSFTPDaemon", e, Logger.CRITICAL,strGroupId);
								}
							}
							else
							{
								Logger.log(" NO File flag : " + flag, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);
							}
						}
						else
						{
							Logger.log(" NO Record Found : ", "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);
						}
					}
					catch(Throwable t) 
					{
						disbursementFile = null;
						Logger.log("Error in FDBSFTPDaemon.java ", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL,strGroupId);
					}
					finally
					{
						disbursementFile = null;
						fileGenerateInfo = null;
					}
		
					sftpUploadFlag = lsResult;
					
					Logger.log(" msg : " + msg + "\n lsResult : " + lsResult+ " sftpUploadFlag :"+sftpUploadFlag, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);
					
					ArrayList txnDataUpdate = new ArrayList();
		
					txnDataUpdate.add(strGroupId);
					txnDataUpdate.add(rgtn);
					txnDataUpdate.add("154");
					txnDataUpdate.add("FDB_SFTP_DAEMON");
					txnDataUpdate.add(fileName);
					txnDataUpdate.add(lsResult);
					
					int result = -1;
					
					try
					{
						if("Y".equalsIgnoreCase(lsResult))
							result = updateTxnUploadStatus(txnDataUpdate);
						else
							result = -1;
					}
					catch(Throwable t)
					{
						Logger.log("Error: Record Not Added : " + t, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL,strGroupId);
					}
					
					if(result == -1)
					{
						msg = "fail";
					}
					else
					{
						msg = "success";
						
						// add limits also update amount arrived
						
						ArrayList<String[]> rgtnData = new ArrayList<String[]>();
						try
						{
							rgtnData  = txnQueryCntrl.getTransactionDtl(groupId, strUserId, rgtn); //txnQueryCntrl. //loginId
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "FDBSFTPDaemon.jsp", "FDBSFTPDaemon", t, Logger.CRITICAL,groupId);
						}
						
						String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", convRate = "",
								intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "",
								agencyId = "", branchId = "", agentId = "" , p_txnType = "RF", p_noopDay = "",
								 subStatusCode = "",amtPayable= "";
						
						if(rgtnData != null && rgtnData.size() > 0)
						{
							String [] temp1	= (String [])rgtnData.get(0);			
							
							roleId 				= temp1[59] == null ? "" : temp1[59];
							
							sendCountryCode 	= temp1[5] == null ? "" : temp1[5];
							sendCurrencyCode 	= temp1[6] == null ? "" : temp1[6];
							recvCountryCode 	= temp1[24] == null ? "" : temp1[24];
							recvCurrencyCode 	= temp1[25] == null ? "" : temp1[25];
							sendAmount 			= temp1[7] == null ? "" : temp1[7];
							convSendAmount		= temp1[87] == null ? "" : temp1[87];
							convRate			= temp1[57] == null ? "" : temp1[57]; //temp[65] == null ? "" : temp[65];
							sendModeCode 		= temp1[8] == null ? "" : temp1[8];
							programCode			= temp1[26] == null ? "" : temp1[26];
							amtPayable 			= temp1[67] == null ? "" : temp1[67];
						}
						
						String limitApplicableFlag =  "P";
						limitApplicableFlag = grl.checkLimitApplicableFlag(groupId);
						
						String limitWithFeeFlag =  "N";
						limitWithFeeFlag = grl.getLimitWithFeeFlag(groupId);
						
						ArrayList<String> transactionData = new ArrayList<String>();

						transactionData.add(rgtn);//0
						transactionData.add(groupId);//1
						transactionData.add(strUserId);//2
						transactionData.add(strUserId);//3
						transactionData.add(roleId);//4
						transactionData.add(sendCountryCode);//5
						transactionData.add(sendCurrencyCode);//6
						transactionData.add(recvCountryCode);//7
						transactionData.add(recvCurrencyCode);//8
						
						if("N".equals(limitWithFeeFlag))
						{
							transactionData.add(convSendAmount);//9
						}
						else
						{
							transactionData.add(sendAmount);//9
						}
						
						transactionData.add(sendModeCode);//10
						transactionData.add(programCode);//11
						transactionData.add(limitApplicableFlag);//12
						
						int result1	= -1;
						
						try
						{
							result1  = txnQueryCntrl.updateSenderTransactionDetails(transactionData);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in updateSenderTransactionDetails()  ", "FDBSFTPDaemon.java","FDBSFTPDaemon", t, Logger.CRITICAL,groupId);
						}
				
						Logger.log( "updateSenderTransactionDetails result :  " + result1, "FDBSFTPDaemon.java","FDBSFTPDaemon", null, Logger.INFO,groupId);
						
						int amtupdateReult= -1;
						ArrayList amtArrivedData = new ArrayList();
			
						amtArrivedData.add(groupId);
						amtArrivedData.add(rgtn);
						amtArrivedData.add(amtPayable);//amount collected
		
						try
						{
							amtupdateReult = txnQueryCntrl.updateAmtArrivedInTransactionStatus(amtArrivedData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling updateAmtArrivedInTransactionStatus for rgtn : " + rgtn, "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL,groupId);
						}
		
						Logger.log(" updateAmtArrivedInTransactionStatus for rgtn : " +rgtn + " amtupdateReult : "+amtupdateReult, "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,groupId);
					}
				}
				else
				{
					String limitApplicableFlag =  "P";
					limitApplicableFlag = grl.checkLimitApplicableFlag(strGroupId);
					
					String limitWithFeeFlag =  "N";
					limitWithFeeFlag = grl.getLimitWithFeeFlag(strGroupId);
					
					ArrayList<String> transactionData = new ArrayList<String>();
		
					transactionData.add(rgtn);//0
					transactionData.add(strGroupId);//1
					transactionData.add(strUserId);//2
					transactionData.add(strUserId);//3
					transactionData.add(sendRoleId);//4
					transactionData.add(sendCountry);//5
					transactionData.add(sendCurrency);//6
					transactionData.add(recvCountry);//7
					transactionData.add(recvCurrency);//8
					
					if("N".equals(limitWithFeeFlag))
					{
						transactionData.add(convSendAmount);//9
					}
					else
					{
						transactionData.add(sendAmount);//9
					}
					
					transactionData.add(sendModeCode);//10
					transactionData.add(programCode);//11
					
					int result	= -1;
					
					try
					{
						result  = txnQueryCntrl.updateTransactionCancelStatus(transactionData);
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in updateTransactionCancelStatus()  ", "API_Transactions.java","Transactions", t, Logger.CRITICAL,strGroupId);
					}
					
					Logger.log( "Deleted result :  " + result, "FDBSFTPDaemon.java","FDBSFTPDaemon", null, Logger.INFO,strGroupId);		
				}
			}
			
			Logger.log(" msg : " + msg + "\n *********** END *********** " , "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO,strGroupId);

		}
		else
		{
			Logger.log("FDBSFTPDaemon Daemon not Active:" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "FDBSFTPDaemon.java", "FDBSFTPDaemon", null, Logger.INFO, groupId);
		}
	}
	
	public ArrayList checkDaemonStatus(String groupId, String daemonName)
	{
		ArrayList daemonResult   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");
		
		if(!"ORACLE".equals(repository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");
		
		query.append(" WHERE				");
		query.append(" 		groupId = ?		");
		query.append(" 	AND	daemonName = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(daemonName);
		paramTypes.add(0);

		try
		{
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "FircosoftContinuityWrite.java", "FircosoftContinuityWrite", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "FDBSFTPDaemon.java", "FDBSFTPDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public static void main(String[] args) 
	{
		DownloadReceiveTransactionDaemon daemon = new DownloadReceiveTransactionDaemon();
		daemon.processDaemon();
	}

	public void processDaemon()
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					//if("BT".equals(((String)grpArr[i])) || "BPI".equals(((String)grpArr[i])))
					if("FDB".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "FDBSFTPDaemon.java","FDBSFTPDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						FDBSFTPDaemon fdbTxn = new FDBSFTPDaemon();
					
						fdbTxn.fdbSFTPFileGenerate((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "FDBSFTPDaemon.java","FDBSFTPDaemon", t, Logger.CRITICAL);
		}
	}


}
