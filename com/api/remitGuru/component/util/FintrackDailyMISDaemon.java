package com.api.remitGuru.component.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;

import com.api.remitGuru.web.controller.GroupController;

public class FintrackDailyMISDaemon {

	private com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();

	public void callDaemon(String groupId)
	{
		ArrayList txnData  = new ArrayList();
		ArrayList<String[]> reportData = new ArrayList<>();
		
		ArrayList groupServiceData = new ArrayList<>();
		GroupController groupCntrl = new GroupController();
		try
		{
			groupServiceData = groupCntrl.getGroupServiceList(groupId);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getGroupServiceList()  ", "FintrackDailyMISDaemon.java","FintrackDailyMISDaemon", t, Logger.CRITICAL,groupId);
		}
		
		int exchnageRateDecimals = 2, destAmtDecimals = 0, sendAmtRoundingOption = 0, sendAmtDecimals = 0,roundingOption = 0,exRateRoundingOption = 0,newBeneCoolingPeriod = 0, profileUpdateTxnDiff = 0, ferExpiryDays = 0; 
		String liveRate = "N"; 
		
		if(groupServiceData != null && groupServiceData.size() > 0)
		{
			String[] tempGS = (String[])groupServiceData.get(0);
			
			exchnageRateDecimals = Integer.parseInt(tempGS[26] == null ? "2" : tempGS[26]);
			exRateRoundingOption = Integer.parseInt(tempGS[38] == null ? "1" : tempGS[38]);
		}

		String updatedDate = getCurrentDate(); // Use the current date for updatedDate

		try
		{
			txnData = getFintrackReportDetails(groupId,updatedDate);
		}
		catch (Throwable t)
		{
			Logger.log(	"Error in getFintrackReportDetails()", "FintrackDailyMISDaemon.java","FintrackDailyMISDaemon", t, Logger.CRITICAL,groupId);
		}
		
		Logger.log("txnData.size() :" +txnData.size(), "FintrackDailyMISDaemon.java","FintrackDailyMISDaemon", null, Logger.INFO,groupId);
		
		if(txnData != null && txnData.size() > 0)
		{
			for(int x = 0; x < txnData.size(); x++)
			{
				String [] temp	= (String [])txnData.get(x);
				String [] temp2 = new String[100];
				String [] temp1 = new String[100];
				
				if(x == 0)
				{
					temp2[0] = "Sr.No.";
					temp2[1] = "Transaction_ID";
					temp2[2] = "Customer_ID";
					temp2[3] = "Trans_Credit_Debit";
					temp2[4] = "A_Time_Of_Transaction";
					temp2[5] = "A_Date_Of_Transaction";
					temp2[6] = "A_Amount_Of_Transaction";
					temp2[7] = "CAD Amount";
					temp2[8] = "A_rule_24_indicator";
					temp2[9] = "A_Currency_Code";
					temp2[10]= "A_ExchangeRate";							
					temp2[11] = "B_Full_Name";
					temp2[12] = "B_Surname";
					temp2[13] = "B_Given_Name";
					temp2[14] = "B_Name_Initial";
					temp2[15] = "B_Street";
					temp2[16] = "B_City";
					temp2[17] = "B_Country";
					temp2[18] = "B_Proviance";
					temp2[19] = "B_Zip";
					temp2[20] = "B_Phone_Number";
					temp2[21] = "B_Person_Date_Of_Birth";
					temp2[22] = "B_Client_Occupation";
					temp2[23] = "B_Client_Identifier";
					temp2[24] = "B_Client_Identifier_Other";
					temp2[25] = "B_Client_Identifier_Number";
					temp2[26] = "B_Client_Account_Number";
					temp2[27] = "C_Location";
					temp2[28] = "C_Full_Name";
					temp2[29] = "C_Surname";
					temp2[30] = "C_Given_Name";
					temp2[31] = "C_Name_Initial";
					temp2[32] = "C_Street";
					temp2[33] = "C_City";
					temp2[34] = "C_Country";
					temp2[35] = "C_Proviance";
					temp2[36] = "C_Zip";
					temp2[37] = "D_Full_Name";
					temp2[38] = "D_Surname";
					temp2[39] = "D_Given_Name";
					temp2[40] = "D_Name_Initial";
					temp2[41] = "D_Street";
					temp2[42] = "D_City";
					temp2[43] = "D_Proviance";
					temp2[44] = "D_Country";
					temp2[45] = "D_Zip";
					temp2[46] = "D_Client_Occupation";
					temp2[47] = "D_Client_Identifier_Other";
					temp2[48] = "D_Client_Identifier";
					temp2[49] = "D_Client_Identifier_Number";
					temp2[50] = "D_Person_Date_Of_Birth";
					temp2[51] = "E_Location";
					temp2[52] = "E_Full Name";
					temp2[53] = "E_Surname";
					temp2[54] = "E_Given Name";
					temp2[55] = "E_Name_Initial";
					temp2[56] = "E_Street";
					temp2[57] = "E_City";
					temp2[58] = "E_Country";
					temp2[59] = "E_Proviance";
					temp2[60] = "E_Zip";
					temp2[61] = "F_Full_Name";
					temp2[62] = "F_Surname";
					temp2[63] = "F_Given_Name";
					temp2[64] = "F_Name_Initial";
					temp2[65] = "F_Street";
					temp2[66] = "F_City";
					temp2[67] = "F_Proviance";
					temp2[68] = "F_Country";
					temp2[69] = "F_Zip";
					temp2[70] = "F_Phone_Number";
					temp2[71] = "F_Person_Date_Of_Birth";
					temp2[72] = "F_Client_Occupation";
					temp2[73] = "F_Client_Identifier";
					temp2[74] = "F_Client_Identifier_Other";
					temp2[75] = "F_Client_Identifier_Number";
					temp2[76] = "F_Client_Account_Number";
					temp2[77] = "G_Full_Name";
					temp2[78] = "G_Surname";
					temp2[79] = "G_Given_Name";
					temp2[80] = "G_Name_Initial";
					temp2[81] = "G_Street";
					temp2[82] = "G_City";
					temp2[83] = "G_Country";
					temp2[84] = "G_Proviance";
					temp2[85] = "G_Zip";
					temp2[86] = "G_Person_Date_Of_Birth";
					temp2[87] = "G_Client_Occupation";
					temp2[88] = "G_Client_Identifier";
					temp2[89] = "G_Client_Identifier_Other";
					temp2[90] = "G_Client_Identifier_Number";

					reportData.add(temp2);
				}
				String bookingDate = temp[3].split(" ")[0];
				String bookingTime = temp[3].split(" ")[1];
				String updatedDatetz = temp[52].split(" ")[0];
				String updatedTime = temp[52].split(" ")[1];
				
				String ocpCodeReme = "",ocpCodeBene = "";
				
				String profCodeReme = temp[17] == null ? "" : temp[17];
				
				String profCodeBene = temp[32] == null ? "" : temp[32];
				
				if("01".equals(profCodeReme))
					ocpCodeReme = "Salaried"; //"008";
				else if("02".equals(profCodeReme))
					ocpCodeReme = "Unemployed"; //"008";
				else if("03".equals(profCodeReme))
					ocpCodeReme = "Self-Employed";//"006";
				
				if("01".equals(profCodeBene) || "02".equals(profCodeBene))
					ocpCodeBene = "Aerospace Engineers"; //"008";
				else
					ocpCodeBene = "Admiral - Navy";//"006";
				
				String client_identifier = "";
				
				if(null != (temp[18]) && !"".equals(temp[18]) && !"P0006R".equals(temp[18]))
				{
					if("P0001R".equals(temp[18]))
						client_identifier = "A";
					else if("P0005R".equals(temp[18]))
						client_identifier = "B";
					else if("P0009R".equals(temp[18]))
						client_identifier = "C";
					else if("P0002R".equals(temp[18]))
						client_identifier = "D";
					else if("P0004R".equals(temp[18]))
						client_identifier = "F";
					else
						client_identifier = "E";
				}
				else if(null != (temp[39]) && !"".equals(temp[39]))
				{
					if("P0001R".equals(temp[39]))
						client_identifier = "A";
					else if("P0005R".equals(temp[39]))
						client_identifier = "B";
					else if("P0009R".equals(temp[39]))
						client_identifier = "C";
					else if("P0002R".equals(temp[39]))
						client_identifier = "D";
					else if("P0004R".equals(temp[39]))
						client_identifier = "F";
					else
						client_identifier = "E";
				}
				
				BigDecimal exRate = new BigDecimal("" + temp[34]).setScale(exchnageRateDecimals,exRateRoundingOption);
				
				String bClientOccupation ="",company ="",designation ="";
				
				designation = temp[46] == null ? "" : temp[46];
				company 	= temp[47] == null ? "" : temp[47];
				
				if((!"".equals(company) && null != company) && (!"".equals(designation) && null != designation))
				{
					bClientOccupation = (company == null ? "" : company)+"-"+(designation == null ? "" : designation);
				}
				else if((!"".equals(company) && null != company) && ("".equals(designation) || null == designation))
				{
				   bClientOccupation = (company == null ? "" : company);
				}
				else if(("".equals(company) || null == company) && (!"".equals(designation) && null != designation))
				{
				   bClientOccupation = (designation == null ? "" : designation);
				}
				
				String senderMobileNo = "",recvMobileNo = "",senderMobileCountryCode = "",recvMobileCountryCode = "";
				
				senderMobileNo = temp[15] == null ? "" : temp[15];
				recvMobileNo = temp[28] == null ? "" : temp[28];
				
				try
				{
					if(senderMobileNo.indexOf("-") > -1)
					{	
						senderMobileCountryCode = senderMobileNo.split("-")[0];
						senderMobileNo = senderMobileNo.split("-")[1];
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in senderMobileNo : " + senderMobileNo, "FintrackDailyMISDaemon.jsp", "FintrackDailyMISDaemon", t, Logger.CRITICAL);
				}
				
				try
				{
					if(recvMobileNo.indexOf("-") > -1)
					{	
						recvMobileCountryCode = recvMobileNo.split("-")[0];
						recvMobileNo = recvMobileNo.split("-")[1];
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in recvMobileNo : " + recvMobileNo, "FintrackDailyMISDaemon.jsp", "FintrackDailyMISDaemon", t, Logger.CRITICAL);
				}

				temp1[0] = ""+(x+1);
				temp1[1] = temp[0] == null ? "" : temp[0];
				temp1[2] = temp[1] == null ? "" : temp[1];
				temp1[3] = temp[2] == null ? "" : temp[2];
				if("ICA".equals(groupId))
				{
					temp1[4] = updatedTime;
					temp1[5] = updatedDatetz;
				}
				else
				{
					temp1[4] = bookingTime;
					temp1[5] = bookingDate;
				}
				temp1[6] = temp[4] == null ? "" : temp[4];
				temp1[7] = temp[35] == null ? "" : temp[35];
				temp1[8] = "";
				temp1[9] = temp[6] == null ? "" : temp[6];
				temp1[10]= ""+exRate;
				temp1[11]= temp[8]+" "+temp[9];
				temp1[12]= temp[9] == null ? "" : temp[9];
				temp1[13]= temp[8];
				temp1[14]= "";
				temp1[15]= temp[10] == null ? "" : temp[10];
				temp1[16]= temp[11] == null ? "" : temp[11];
				temp1[17]= temp[12] == null ? "" : temp[12];
				temp1[18]= temp[13] == null ? "" : temp[13];
				temp1[19]= temp[14] == null ? "" : temp[14];
				temp1[20]= senderMobileNo == null ? "" : senderMobileNo;
				temp1[21]= temp[16] == null ? "" : temp[16];
				//temp1[22]= ocpCodeReme == null ? "" : ocpCodeReme;
				temp1[22]= bClientOccupation == null ? "" : bClientOccupation;
				temp1[23]= client_identifier == null ? "" : client_identifier;
				
				if("E".equals(client_identifier))
				{
					if(null != (temp[30]) && !"".equals(temp[30]) && !"P0006R".equals(temp[18]))
					{
						temp1[24]= temp[30] == null ? "" : (temp[30].length() == 9) ? "" : temp[30];
					}
					else if(null != (temp[40]) && !"".equals(temp[40]))
					{
						temp1[24]= temp[40] == null ? "" : (temp[40].length() == 9) ? "" : temp[40];						
					}	
				}
				else
					temp1[24]= "";
				if(!"".equals(client_identifier))
				{
					if(null != (temp[30]) && !"".equals(temp[30]) && !"P0006R".equals(temp[18]))
					{
						temp1[25]= temp[30] == null ? "" : temp[30];
					}
					else if(null != (temp[40]) && !"".equals(temp[40]))
					{
						temp1[25]= temp[40] == null ? "" : temp[40];						
					}
					else
						temp1[25] = "";
				}
				
				temp1[26]= temp[19] == null ? "" : temp[19];
				temp1[27]= "";
				temp1[28]= "ICICI Bank Canada";
				temp1[29]= "";
				temp1[30]= "";
				temp1[31]= "";
				temp1[32]= "366 Bay Street";
				temp1[33]= "Toronto";
				temp1[34]= "CA";
				temp1[35]= "ON";
				temp1[36]= "M5H 4B2";
				temp1[37]= "";
				temp1[38]= "";
				temp1[39]= "";
				temp1[40]= "";
				temp1[41]= "";
				temp1[42]= "";
				temp1[43]= "";
				temp1[44]= "";
				temp1[45]= "";
				temp1[46]= "";
				temp1[47]= "";
				temp1[48]= "";
				temp1[49]= "";
				temp1[50]= "";
				temp1[51]= "";
				temp1[52]= "ICICI Bank Limited, India";
				temp1[53]= "";
				temp1[54]= "";
				temp1[55]= "";
				temp1[56]= "EMPIRE HOUSE 414, S B MARG";
				temp1[57]= "MUMBAI";
				temp1[58]= "IN";
				temp1[59]= "MH";
				temp1[60]= "400013";
				temp1[61]= temp[20] +" "+ temp[21];
				temp1[62]= temp[21] == null ? "" : temp[21];
				temp1[63]= temp[20] == null ? "" : temp[20];
				temp1[64]= "";
				
			/*	if("SELF".equals(temp[45]))
				{	
					temp1[65]= (temp[10] == null ? "" : temp[10]) +" "+(temp[50] == null ? "" : temp[50]);
					temp1[66]= temp[11] == null ? "" : temp[11];
					temp1[67]= temp[13] == null ? "" : temp[13];
					temp1[68]= temp[12] == null ? "" : temp[12];
					temp1[69]= temp[14] == null ? "" : temp[14];
					temp1[70]= senderMobileNo == null ? "" : senderMobileNo;
					temp1[71]= temp[16] == null ? "" : temp[16];
					//temp1[72]= ocpCodeReme == null ? "" : ocpCodeReme;
					temp1[72]= bClientOccupation == null ? "" : bClientOccupation;
					
					temp1[73]= client_identifier == null ? "" : client_identifier;
					
					if("E".equals(client_identifier))
					{
						if(null != (temp[30]) && !"".equals(temp[30]) && !"P0006R".equals(temp[18]))
						{
							temp1[74]= temp[30] == null ? "" : (temp[30].length() == 9) ? "" : temp[30];
						}
						else if(null != (temp[40]) && !"".equals(temp[40]))
						{
							temp1[74]= temp[40] == null ? "" : (temp[40].length() == 9) ? "" : temp[40];						
						}	
					}
					else
						temp1[74]= "";
						if(!"".equals(client_identifier))
						{
							if(null != (temp[30]) && !"".equals(temp[30]) && !"P0006R".equals(temp[18]))
							{
								temp1[75]= temp[30] == null ? "" : temp[30];
							}
							else if(null != (temp[40]) && !"".equals(temp[40]))
							{
								temp1[75]= temp[40] == null ? "" : temp[40];						
							}
							else
								temp1[75] = "";
						}
				}
				else*/
				{
					temp1[65]= (temp[23] == null ? "" : temp[23]) +" "+(temp[51] == null ? "" : temp[51]);
					temp1[66]= temp[24] == null ? "" : temp[24];
					temp1[67]= temp[25] == null ? "" : temp[25];
					temp1[68]= temp[26] == null ? "" : temp[26];
					temp1[69]= temp[27] == null ? "" : temp[27];
					temp1[70]= recvMobileNo == null ? "" : recvMobileNo;
					temp1[71]= temp[41] == null ? "" : temp[41];
					temp1[72]= temp[42] == null ? "" : temp[42];//ocpCodeBene == null ? "" : ocpCodeBene;
					temp1[73]= "E";
					temp1[74]= temp[44] == null ? "" : temp[44];
					temp1[75]= temp[44] == null ? "" : temp[44];
				}
				temp1[76]= temp[33] == null ? "" : temp[33];
				temp1[77]= "";
				temp1[78]= "";
				temp1[79]= "";
				temp1[80]= "";
				temp1[81]= "";
				temp1[82]= "";
				temp1[83]= "";
				temp1[84]= "";
				temp1[85]= "";
				temp1[86]= "";
				temp1[87]= "";
				temp1[88]= "";
				temp1[89]= "";
				temp1[90]= "";
				
				reportData.add(temp1);
			}					
		
			HSSFWorkbook hwb1 = new HSSFWorkbook();
			String outputNameWithPath = "",mailSubject ="";
			
			try 
			{
				hwb1 = writeToFileExcel(reportData);
			} 
			catch (Throwable e1)
			{
				Logger.log(e1.getMessage(), "FintrackDailyMISDaemon.java", "FintrackDailyMISDaemon", e1, Logger.CRITICAL,groupId);
			}
			
			try 
			{
				String path = EnvProperties.getValue("KYCDOCPATH") + "FintrackDownload/";
				SimpleDateFormat dft = new SimpleDateFormat("yyyy-MM-dd");
				Calendar calendar = Calendar.getInstance();
				calendar.add(Calendar.DATE, -1);  // Subtract 1 day (T-1)
				Date tMinusOneDate = calendar.getTime();
				mailSubject = "FINTRAC REPORT ORP "+dft.format(tMinusOneDate);
				SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
				outputNameWithPath = path + "FINTRAC_Report_"+format.format(tMinusOneDate)+"_1.xls";
				
				
				Logger.log("outputNameWithPath :" +outputNameWithPath, "FintrackDailyMISDaemon.java","FintrackDailyMISDaemon", null, Logger.INFO,groupId);
				
				FileOutputStream out1 = new FileOutputStream(new File(outputNameWithPath));
				hwb1.write(out1);
				out1.close();
			} 
			catch (IOException e)
			{
				Logger.log(e.getMessage(), "FintrackDailyMISDaemon.java", "FintrackDailyMISDaemon", e, Logger.CRITICAL,groupId);
			}
			
			try
			{
				EventHandler eh = new EventHandler();
				eh.setGroupId(groupId);	
				eh.setEventName("FINTRACK_MIS_MAIL");
				eh.setAttachmentFilePath(outputNameWithPath);
				eh.setSubject(mailSubject);
				int mailSent = eh.raiseEvent();
				
				Logger.log("mailSent :" +mailSent, "FintrackDailyMISDaemon.java","FintrackDailyMISDaemon", null, Logger.INFO,groupId);
			}
			catch (Throwable e)
			{
				Logger.log(e.getMessage(), "FintrackDailyMISDaemon.java", "FintrackDailyMISDaemon", e, Logger.CRITICAL,groupId);
			}
		}
	}

	public ArrayList getFintrackReportDetails(String groupId,String updatedDate)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append(" SELECT							");  
			selectQry.append(" 	 a.txnRefNo,					");//0
			selectQry.append(" 	 c.cif,							");//1
			selectQry.append(" 	 'Debit',						");//2
			selectQry.append(" 	 a.bookingDate_tz,				");//3
			selectQry.append(" 	 a.recvAmount,					");//4
			selectQry.append(" 	 a.sendAmount,					");//5
			selectQry.append(" 	 a.recvCurrencyCode,			");//6
			selectQry.append(" 	 a.conversionRate,				");//7
			selectQry.append(" 	 b.firstName,					");//8
			selectQry.append(" 	 b.lastName,					");//9
			selectQry.append(" 	 b.address1,					");//10
			selectQry.append(" 	 b.city,						");//11
			selectQry.append(" 	 b.countryCode,					");//12
			selectQry.append(" 	 s.statecode1,					");//13
			selectQry.append(" 	 b.zip,							");//14
			selectQry.append(" 	 b.mobile,						");//15
			selectQry.append(" 	 c.dob,							");//16
			selectQry.append(" 	 pr.professionCode,				");//17
			selectQry.append(" 	 b.primaryIdCode,				");//18
			selectQry.append(" 	 e.accountNo,					");//19
			selectQry.append(" 	 a.recvFirstName,				");//20
			selectQry.append(" 	 a.recvLastName,				");//21
			selectQry.append(" 	 a.recvNickName,				");//22
			selectQry.append(" 	 a.recvAddress,					");//23
			selectQry.append(" 	 a.recvCity,					");//24
			selectQry.append(" 	  (SELECT top 1 s1.statecode1 FROM State s1 WHERE (a.recvstate = s1.state OR a.recvstate = s1.stateCode OR a.recvstate = s1.statecode1)) AS statecode1 , ");//25
			selectQry.append(" 	(SELECT top 1 countryCode FROM State s1 WHERE (a.recvstate = s1.state OR a.recvstate = s1.stateCode OR a.recvstate = s1.statecode1)) AS recvCountryCode,				");//26
			//selectQry.append(" 	 r.recvCountryCode,				");//26
			selectQry.append(" 	 a.recvPinCode,					");//27
			selectQry.append(" 	 a.recvMobileNo,				");//28
			selectQry.append(" 	 '',							");//29
			selectQry.append(" 	 b.primaryIdNo	,				");//30 //for canada,tu and shuftipro document number
			selectQry.append(" 	 '',							");//31
			selectQry.append(" 	 '', 							");//32
			selectQry.append(" 	 a.recvAccNumber ,				");//33
			selectQry.append(" 	 a.NETRATEAPPLIED ,				");//34
			selectQry.append(" 	 a.convSendAmount ,				");//35
			selectQry.append(" 	 b.passportIdCode	,			");//36 
			selectQry.append(" 	 b.passportNo,					");//37 
			selectQry.append(" 	 b.countryCode	,				");//38 
			selectQry.append(" 	 b.secIdCode	,				");//39
			selectQry.append(" 	 b.secIdNo	,					");//40
			selectQry.append(" 	 r.dob		,					");//41
			selectQry.append(" 	 oc.occupationName	,			");//42
			selectQry.append(" 	 r.uniqueIdentifierType,		");//43
			selectQry.append(" 	 r.uniqueIdentifierValue,		");//44
			selectQry.append(" 	 a.receiverType	,				");//45
			selectQry.append(" 	 dg.desgName,					");//46
			selectQry.append(" 	 b.companyName,					");//47
			selectQry.append(" 	 r.address1,					");//48
			selectQry.append(" 	 r.address2,					");//49
			selectQry.append(" 	 b.address2,					");//50
			selectQry.append(" 	 a.recvAddress2,				");//51
			selectQry.append("	 d.updatedDate AT TIME ZONE 'India Standard Time'  AT TIME ZONE (Select top 1 timeZone_tz from country cnt where cnt.countryCode = a.sendCountryCode ) as updatedDate_tz ");//52
			selectQry.append(" FROM								");  
			selectQry.append("		Transactions a LEFT JOIN TxnAchDtls e on a.rgtn = e.rgtn LEFT JOIN Receiver r on  a.recvNickName = r.nickName and a.sendUserId = r.userId and a.sendGroupId = r.groupId  LEFT JOIN Occupation oc ON r.occupation = oc.occId  ,	");			
			selectQry.append("		Sender b LEFT JOIN 	Profession 	pr ON b.profession = pr.prfId  LEFT JOIN Designation dg ON b.designation = dg.desgId LEFT JOIN state s ON b.state = s.state AND b.countryCode = s.countryCode,			");			
			selectQry.append("		UserMaster c ,				");			
			selectQry.append("		TransactionStatusDetails d	");			
			selectQry.append(" WHERE a.sendGroupId = b.groupId	");		
			selectQry.append(" AND  a.sendUserId   = b.userId	");	
			selectQry.append(" AND  b.groupId	   = c.groupId	");
			selectQry.append(" AND  b.userId 	   = c.userId	");	
			selectQry.append(" AND  a.rgtn 		   = d.rgtn");	
			selectQry.append(" AND  d.recordStatus = 'A'	");	
			selectQry.append(" AND  d.statusCode in (109,203,204,205,208,209,210,216,218,307)	");	
			selectQry.append(" AND	a.sendgroupId  = ?			");
			selectQry.append(" AND CAST(d.updatedDate AT TIME ZONE 'India Standard Time'  AT TIME ZONE (Select top 1 timeZone_tz from country cnt where cnt.countryCode = a.sendCountryCode ) AS datetime) BETWEEN CONVERT(datetime, ? + ' 00:00',104) AND CONVERT(datetime, ? + ' 23:59',104)");
			selectQry.append("	ORDER BY CAST(d.updatedDate AT TIME ZONE 'India Standard Time'  AT TIME ZONE (Select top 1 timeZone_tz from country cnt where cnt.countryCode = a.sendCountryCode ) AS datetime)  desc						     "); 
			 
			params.add(groupId);
			paramTypes.add(0);
			params.add(updatedDate);
			paramTypes.add(0);
			params.add(updatedDate);
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);

				Logger.log("result :"+result.size()+": \n selectQry :"+selectQry+": \n params :"+params, "FintrackDailyMISDaemon.java", "FintrackDailyMISDaemon", null, Logger.INFO);	
				
				RGUtil.decryptRowData(result, 8,9,10,15,16,19,20,21,23,28,31,33,41,48,49,50,51);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getFintrackReportDetails() ineer ", "FintrackDailyMISDaemon.java", "FintrackDailyMISDaemon", t, Logger.CRITICAL);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getFintrackReportDetails() outer", "FintrackDailyMISDaemon.java", "FintrackDailyMISDaemon", t, Logger.CRITICAL);
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}

		return result;
	}
	
	public HSSFWorkbook writeToFileExcel(ArrayList data)
	{	
		HSSFWorkbook hwb = new HSSFWorkbook();

		try
		{	
			HSSFSheet sheet =  hwb.createSheet("FINTRAC_Report");
			//set 1st row 1st column selected
			sheet.showInPane((short)0, (short)0);
			int d=0, columnCount=0;
			if(data != null && data.size() > 1)
			{
				for(int x =0; x < data.size(); x++)
				{
					String[] temp = (String[])data.get(x);
					
					HSSFRow rowhead3 = sheet.createRow(d++);

					columnCount = temp.length;
					
					for (int i=0; i<columnCount; i++)
					{
						Cell cell03 = rowhead3.createCell(i);
						
						if(d==1)
						{
							HSSFCellStyle cellStyle = hwb.createCellStyle();
							HSSFFont font = hwb.createFont();
							font.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
							cellStyle.setFont(font);
							cell03.setCellStyle(cellStyle);
							cell03.setCellStyle(cellStyle);
						}
						
						cell03.setCellValue(temp[i]);
					}
				}
				for(short col=0; col<columnCount; col++)	//for auto size columns
					sheet.autoSizeColumn(col);			
				sheet.setSelected(true);
			}
		}
		catch ( Exception ex )
		{ 
			Logger.log("Error in creating FileExcel :: ", "FintrackDailyMISDaemon.jsp", "FintrackDailyMISDaemon", ex, Logger.CRITICAL);
		} 
		return hwb;
	}
	
	public String getCurrentDate() {
		String currentDate = "";

		try {
			Calendar calendar = Calendar.getInstance(); // Get the current date and time
			calendar.add(Calendar.DATE, -1); // Subtract 1 day using the calendar

			Date d = calendar.getTime(); // Get the updated date

			SimpleDateFormat sdf1 = new SimpleDateFormat("dd-MM-yyyy"); // Set your date format
			currentDate = sdf1.format(d); // Format the date to string
		} catch (Throwable t) {
			Logger.log("Error in getCurrentDate()", "FintrackDailyMISDaemon.java", "FintrackDailyMISDaemon", t, Logger.CRITICAL);
		}
		return currentDate;
	}
}
