package com.api.remitGuru.component.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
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

public class EFTRDailyMISDaemon {
	
	private com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	
	public void callDaemon(String groupId)
	{
		ArrayList txnData  = new ArrayList();
		ArrayList<String[]> reportData = new ArrayList<>();
		
		String updatedDate = getCurrentDate(); // Use the current date for updatedDate
		
		try
		{
			txnData = getEFTRReportDetails(groupId,updatedDate);
		}
		catch (Throwable t)
		{
			Logger.log(	"Error in getEFTRReportDetails()", "EFTRDailyMISDaemon.java","EFTRDailyMISDaemon", t, Logger.CRITICAL,groupId);
		}
		
		Logger.log("txnData.size() :" +txnData.size(), "EFTRDailyMISDaemon.java","EFTRDailyMISDaemon", null, Logger.INFO,groupId);
		
		if(txnData != null && txnData.size() > 0)
		{
			for(int x = 0; x < txnData.size(); x++)
			{
				String [] temp	= (String [])txnData.get(x);
				String [] temp2 = new String[49];
				String [] temp1 = new String[49];

				String currentdatetime = RGUtil.getStringDateFormatterFromTo((temp[6] == null ? "" : temp[6]), "yyyy-MM-dd HH:mm:ss.SSS z", "yyyy-MM-dd 'T'HH:mm:ss.SSS");
				
				currentdatetime = currentdatetime.replace(" -04:00", "");

				String bookingDate = RGUtil.getStringDateFormatterFromTo((temp[1] == null ? "" : temp[1]), "yyyy-MM-dd' 'HH:mm:ss.SSS", "yyyy-MM-dd");
				String updatedDatetz = RGUtil.getStringDateFormatterFromTo((temp[40] == null ? "" : temp[40]), "yyyy-MM-dd' 'HH:mm:ss.SSS", "yyyy-MM-dd");
				String No = "",Self = "", Person = "", Personal = "" ;
				
				if(x == 0)
				{
					temp2[0] ="Reference Number "; 
					temp2[1] ="Date of transaction";  
					temp2[2] ="Type of device used";  
					temp2[3] ="Username";  
					temp2[4] ="Device identifier number";  
					temp2[5] ="Internet protocol address"; 
					temp2[6] ="Online time stamp"; 
					temp2[7] ="Source of Fund";  
					temp2[8] ="SOF_full name";
					temp2[9] ="SOF_surname";
					temp2[10] ="SOF_given name"; 
					temp2[11] ="SOF_initial";
					temp2[12] ="SOF_AC Number"; 
					temp2[13] ="SOF_Policy Num";
					temp2[14] ="SOF_Identifier Num";
					temp2[15] ="Account holder Diff";
					temp2[16] ="Requestor CIF";
					temp2[17] ="Relation to Requestor";
					temp2[18] ="Third party indicator_Req";
					temp2[19] ="TP_Reqs_CIF";
					temp2[20] ="Disposition";
					temp2[21] ="Disp_Name of Entity";
					temp2[22] ="Disp_Surname";
					temp2[23] ="Disp_Given_Name";
					temp2[24] ="Disp_Initial";
					temp2[25] ="Disp_AC Number";
					temp2[26] ="Disp_Policy Num";
					temp2[27] ="Disp_Identifier Num";
					temp2[28] ="Bene_type";
					temp2[29] ="Bene_AC_type";
					temp2[30] ="Bene_Name of Entity";
					temp2[31] ="Bene_surname";
					temp2[32] ="Bene_given name";
					temp2[33] ="Bene_initial";
					temp2[34] ="Bene_Street address";
					temp2[35] ="Bene_City";
					temp2[36] ="Bene_Country";
					temp2[37] ="Bene_Province";
					temp2[38] ="Bene_Postal Code";
					temp2[39] ="Bene_Telephone";
					temp2[40] ="Bene_Email";
					temp2[41] ="Bene_DOB";
					temp2[42] ="Bene_Country of Residence";
					temp2[43] ="Bene_Occupation";
					temp2[44] ="Bene_Nature of Business";
					temp2[45] ="Bene_Identifier Type";
					temp2[46] ="Bene_Identifier Num";
					temp2[47] ="Bene_Incorporation Num";
					temp2[48] ="Bene_Registration Num";
					
					reportData.add(temp2);
				}

				temp1[0]=	temp[0] == null ? "" : temp[0];
				if("ICA".equals(groupId))
				{
					temp1[1]=	updatedDatetz;
				}
				else{
					temp1[1]=	bookingDate;
					}
				temp1[2]=	temp[2] == null ? "" : temp[2];
				temp1[3]=	temp[3] == null ? "" : temp[3];
				temp1[4]=	temp[4] == null ? "" : temp[4];
				temp1[5]=	temp[5] == null ? "" : temp[5];
				temp1[6] =  currentdatetime == null ? "" : currentdatetime;
				temp1[7]=	temp[7] == null ? "" : temp[7];
				temp1[8]=	temp[8] == null ? "" : temp[8];
				temp1[9]=	temp[9] == null ? "" : temp[9];
				temp1[10]=	temp[10] == null ? "" : temp[10];	
				temp1[11]=	temp[11] == null ? "" : temp[11];
				temp1[12]=	temp[12] == null ? "" : temp[12];
				temp1[13]=	temp[13] == null ? "" : temp[13];
				temp1[14]=	temp[14] == null ? "" : temp[14];
				temp1[15]=	"No";
				temp1[16]=	temp[15] == null ? "" : temp[15];
				temp1[17]=	"Self";
				temp1[18]=	"No";
				temp1[19]=	"";
				temp1[20]=	temp[16] == null ? "" : temp[16];
				temp1[21]=	temp[17] == null ? "" : temp[17];
				temp1[22]=	temp[18] == null ? "" : temp[18];
				temp1[23]=	temp[19] == null ? "" : temp[19];
				temp1[24]=	temp[20] == null ? "" : temp[20];
				temp1[25]=	temp[21] == null ? "" : temp[21];
				temp1[26]=	temp[22] == null ? "" : temp[22];
				temp1[27]=	temp[23] == null ? "" : temp[23];
				temp1[28]=	"Person";
				temp1[29]=	"Personal";
				temp1[30]= 	"";
				temp1[31]=	temp[26] == null ? "" : temp[26]; 
				temp1[32]=	temp[24] == null ? "" : temp[24]; 
				temp1[33]=	temp[25] == null ? "" : temp[25]; 
				temp1[34]=	(temp[27] == null ? "" : temp[27]) +" "+ (temp[28] == null ? "" : temp[28]);
				temp1[35]=	temp[29] == null ? "" : temp[29];
				temp1[36]=	temp[30] == null ? "" : temp[30];
				temp1[37]=	temp[31] == null ? "" : temp[31];
				temp1[38]=	temp[32] == null ? "" : temp[32];
				temp1[39]=	("+")+(temp[33] == null ? "" : temp[33]);
				temp1[40]=	temp[34] == null ? "" : temp[34];
				temp1[41]=	temp[35] == null ? "" : temp[35];
				temp1[42]=	temp[36] == null ? "" : temp[36];
				temp1[43]=	temp[37] == null ? "" : temp[37];
				temp1[44]=	"";
				temp1[45]=	temp[38] == null ? "" : temp[38];
				temp1[46]=	temp[39] == null ? "" : temp[39];
				temp1[47]=	"";
				temp1[48]=	"";
				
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
				Logger.log(e1.getMessage(), "EFTRDailyMISDaemon.java", "EFTRDailyMISDaemon", e1, Logger.CRITICAL,groupId);
			}
			
			try 
			{
				String path = EnvProperties.getValue("KYCDOCPATH") + "EFTRDownload/";
				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
				Calendar calendar = Calendar.getInstance();
				calendar.add(Calendar.DATE, -1);  // Subtract 1 day (T-1)
				Date tMinusOneDate = calendar.getTime();
				mailSubject = "EFTR REPORT ORP "+format.format(tMinusOneDate);
				outputNameWithPath = path +"FINTRAC_TRdtl_"+format.format(tMinusOneDate)+"_ORP.xls";
				
				Logger.log("outputNameWithPath :" +outputNameWithPath, "EFTRDailyMISDaemon.java","EFTRDailyMISDaemon", null, Logger.INFO,groupId);
				
				FileOutputStream out1 = new FileOutputStream(new File(outputNameWithPath));
				hwb1.write(out1);
				out1.close();
			} 
			catch (IOException e)
			{
				Logger.log(e.getMessage(), "EFTRDailyMISDaemon.java", "EFTRDailyMISDaemon", e, Logger.CRITICAL,groupId);
			}
			
			try
			{
				EventHandler eh = new EventHandler();
				eh.setGroupId(groupId);	
				eh.setEventName("EFTR_MIS_MAIL");
				eh.setAttachmentFilePath(outputNameWithPath);
				eh.setSubject(mailSubject);
				int mailSent = eh.raiseEvent();
				
				Logger.log("mailSent :" +mailSent, "EFTRDailyMISDaemon.java","EFTRDailyMISDaemon", null, Logger.INFO,groupId);
			}
			catch (Throwable e)
			{
				Logger.log(e.getMessage(), "EFTRDailyMISDaemon.java", "EFTRDailyMISDaemon", e, Logger.CRITICAL,groupId);
			}
		}
	}

	public ArrayList getEFTRReportDetails(String groupId , String updatedDate)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			selectQry.append("SELECT a.txnRefNo,					");//0
			selectQry.append(" a.bookingDate_tz,                    ");//1
			selectQry.append(" t.deviceModel,					    ");//2
			selectQry.append(" c.loginId,                           ");//3
			selectQry.append(" t.deviceDetails,				        ");//4
			selectQry.append(" c.ipAddress,                         ");//5
			selectQry.append(" (select GETDATE()-1 AT TIME ZONE 'India Standard Time' AT TIME ZONE 'Eastern Standard Time') as currentdatetime,        ");//6
			selectQry.append(" gs.displayName as souceOfFund,       ");//7     
			selectQry.append(" d.sofFullName,              			");//8     
			selectQry.append(" d.sofLastName,              			");//9     
			selectQry.append(" d.sofFirstName,              		");//10 	
			selectQry.append(" d.sofMiddleName,						");//11	
			selectQry.append(" d.sofaccountNo,              		");//12	
			selectQry.append(" d.policyNo,              			");//13
			selectQry.append(" d.sofIdentifNo,              		");//14 
			selectQry.append(" c.cif,                               ");//15
			selectQry.append(" p.purpose,							");//16        
			selectQry.append(" d.purposeFullName,					");//17	
			selectQry.append(" d.purposeLastName,					");//18       
			selectQry.append(" d.purposeFirstName,					");//19    
			selectQry.append(" d.purposeMiddleName,					");//20       
			selectQry.append(" d.purposeaccountNo,					");//21     
			selectQry.append(" d.purposepolicyNo,					");//22    
			selectQry.append(" d.purposeIdentifNo,					");//23
			selectQry.append(" a.recvFirstName,                     ");//24
			selectQry.append(" a.recvmiddlename,                    ");//25
			selectQry.append(" a.recvLastName,                      ");//26
			selectQry.append(" a.recvAddress,                       ");//27
			selectQry.append(" a.recvAddress2,                      ");//28
			selectQry.append(" a.recvcity,                    		");//29
			selectQry.append(" (SELECT top 1 c.country FROM State s1, Country c WHERE c.countrycode = s1.countryCode and (a.recvstate = s1.state OR a.recvstate = s1.stateCode OR a.recvstate = s1.statecode1) and c.isActive = 'Y') AS recvCountry,	");//30
			selectQry.append(" (SELECT top 1 s1.state FROM State s1 WHERE (a.recvstate = s1.state OR a.recvstate = s1.stateCode OR a.recvstate = s1.stateCode1)) AS state,		 ");//31
			selectQry.append(" a.recvPinCode,                   	");//32
			selectQry.append(" a.recvMobileNo,                  	");//33
			selectQry.append(" a.recvEmailId,                       ");//34
			selectQry.append(" a.recvDob,                       	");//35
			selectQry.append(" rc.country,                      	");//36
			selectQry.append(" oc.occupationName,               	");//37
			selectQry.append(" a.recvUniqueIdentifierType,          ");//38
			selectQry.append(" a.recvuniqueIdentifierValue,         ");//39
			selectQry.append(" s.updatedDate AT TIME ZONE 'India Standard Time'  AT TIME ZONE (Select top 1 timeZone_tz from country cnt where cnt.countryCode = a.sendCountryCode ) as updatedDate_tz        ");//40
			selectQry.append("FROM Transactions a                   ");
			selectQry.append("LEFT JOIN TxnAdditionalDtls d ON a.rgtn = d.rgtn 	   		");
			selectQry.append("LEFT JOIN TransactionTechnicalDetails t ON a.rgtn = t.rgtn ");
			selectQry.append("LEFT JOIN Receiver r ON a.recvNickName = r.nickName AND r.userid = a.sendUserId 		 ");
			selectQry.append("LEFT JOIN TxnKycDtls k LEFT JOIN (SELECT sofid,displayName,sourceOfFund,groupId FROM GroupSourceOfFund) gs ON gs.sourceOfFund = k.sourceOFFunds AND k.groupId = gs.groupId ON a.rgtn = k.rgtn ");
			selectQry.append("LEFT JOIN GroupPurpose p ON a.fircPurpose = p.purposeId 	 ");
			selectQry.append("LEFT JOIN Country cc ON cc.countryCode = a.recvCountry 	 ");
			selectQry.append("LEFT JOIN Country rc on r.corrBankCountry = rc.countryCode ");
			selectQry.append("LEFT JOIN Occupation oc ON r.occupation = oc.occId,   	 ");
			selectQry.append("    UserMaster c	,										 ");
			selectQry.append("	  TransactionStatusDetails s							 ");
			selectQry.append("	WHERE a.sendGroupId = c.groupId 						 ");
			selectQry.append("  AND a.sendUserId = c.userId 							 ");
			selectQry.append("  AND a.sendgroupId = t.groupId 							 ");
			selectQry.append(" 	AND a.rgtn	= s.rgtn		");	
			selectQry.append(" 	AND s.recordStatus = 'A'	");	
			selectQry.append(" 	AND s.statusCode in (109,203,204,205,208,209,210,216,218,307)");
			selectQry.append("  AND a.sendgroupId = ?		");
			selectQry.append(" 	AND CAST (s.updatedDate AT TIME ZONE 'India Standard Time'  AT TIME ZONE (Select top 1 timeZone_tz from country cnt where cnt.countryCode = a.sendCountryCode ) AS datetime) BETWEEN CONVERT(datetime, ? + ' 00:00', 104) AND CONVERT(datetime, ? +' 23:59', 104)");
			selectQry.append("	ORDER BY CAST ( s.updatedDate AT TIME ZONE 'India Standard Time'  AT TIME ZONE (Select top 1 timeZone_tz from country cnt where cnt.countryCode = a.sendCountryCode ) AS datetime) DESC						     "); 
			 
			params.add(groupId);
			paramTypes.add(0);
			params.add(updatedDate);
			paramTypes.add(0);
			params.add(updatedDate);
			paramTypes.add(0);
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				
				Logger.log("result :"+result.size()+": \n selectQry :"+selectQry+": \n params :"+params, "EFTRDailyMISDaemon.java", "EFTRDailyMISDaemon", null, Logger.INFO);	
					
				RGUtil.decryptRowData(result, 24,25,26,27,28,32,33,34,35);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getEFTRReportDetails ", "EFTRDailyMISDaemon.java", "EFTRDailyMISDaemon", t, Logger.CRITICAL);				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEFTRReportDetails ", "EFTRDailyMISDaemon.java", "EFTRDailyMISDaemon", t, Logger.CRITICAL);			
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
			HSSFSheet sheet =  hwb.createSheet("EFTRReport");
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
			Logger.log("Error in creating FileExcel :: ", "EFTRDailyMISDaemon.java", "EFTRDailyMISDaemon", ex, Logger.CRITICAL);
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
			Logger.log("Error in getCurrentDate()", "EFTRDailyMISDaemon.java", "EFTRDailyMISDaemon", t, Logger.CRITICAL);
		}
		return currentDate;
	}

}
