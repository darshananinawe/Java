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

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;

public class DailySFTPUploadMonthTxnReportDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	public ArrayList getTxnProcessReportDetails(ArrayList txnProReportData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		RGUtil rgUtil = new RGUtil();
		int  timeDiffwithUTC = Integer.parseInt(EnvProperties.getPropertyValue("TIME_DIFF_WITH_UTC") == null ? "3" : EnvProperties.getPropertyValue("TIME_DIFF_WITH_UTC"));

		try
		{			
		   selectQry.append(" SELECT 				  ");
	       selectQry.append(" a.txnRefNo, 			  ");//0
		   selectQry.append(" COALESCE(b.tfPin,m.terrapayTxnRefNo,mg.mgTxnNo,hb.hblRefNo,us.usiRefNo,hp.helloPaisaRefNo,sw.swiftxRefNo) as 'refno',				  ");//1
		   selectQry.append(" a.sendUserId, 		  ");//2
		   selectQry.append(" u.loginId, 		 	  ");//3
		   selectQry.append(" c.firstName, 			  ");//4
		   selectQry.append(" c.middleName, 		  ");//5
		   selectQry.append(" c.lastName, 			  ");//6
		   selectQry.append(" h.country,			  ");//7
		   selectQry.append(" DATEADD(HOUR,"+timeDiffwithUTC+",a.bookingDate), 		  ");//8
		   selectQry.append(" a.sendModeCode,		  ");//9
		   selectQry.append(" a.programCode,		  ");//10
		   selectQry.append(" a.sendAmount, 		  ");//11
		   selectQry.append(" d.statusCode, 		  ");//12
		   selectQry.append(" g.description, 		  ");//13
		   selectQry.append(" a.recvFirstName, 			  ");//14
		   selectQry.append(" a.recvMiddleName, 		  ");//15
		   selectQry.append(" a.recvLastName, 			  ");//16
		   selectQry.append(" a.recvNickName,		  ");//17
		   selectQry.append(" i.receiveModeDesc, 	  ");//18
		   selectQry.append(" a.recvCurrencyCode,	  ");//19
		   selectQry.append(" a.recvAmount, 		  ");//20
		   selectQry.append(" a.recvState, 			  ");//21
		   selectQry.append(" a.recvCity,		 	  ");//22
		   selectQry.append(" a.conversionRate,		  ");//23
		   selectQry.append(" a.totalspread,		  ");//24
		   selectQry.append(" a.custTxnFee,			  ");//25
		   selectQry.append(" a.groupTxnFee,		  ");//26
		   selectQry.append(" a.feeTax, 		      ");//27
		   selectQry.append(" a.purposeDesc,		  ");//28
		   selectQry.append(" f.ipAddress, 			  ");//29
		   selectQry.append(" f.channelId, 			  ");//30
		   selectQry.append(" j.nationality, 		  ");//31
		   selectQry.append(" a.recvAccNumber, 		  ");//32
		   selectQry.append(" c.address1,			  ");//33
		   selectQry.append(" c.address2, 			  ");//34
		   selectQry.append(" c.address3, 			  ");//35
		   selectQry.append(" c.address4,			  ");//36
		   selectQry.append(" c.address5,			  ");//37
		   selectQry.append(" l.relationship, 		  ");//38
	       selectQry.append(" a.recvMobileNo, 		  		");//39
		   selectQry.append(" a.recvUniqueIdentifierValue,	");//40
		   selectQry.append(" k.purpose,          	  		");//41
		   selectQry.append(" a.totalFee,        	  		");//42
		   selectQry.append(" d.subStatusCode,         		");//43
		   selectQry.append(" a.NETRATEAPPLIED,        		");//44
		   selectQry.append(" a.convSendAmount,        		");//45
		   selectQry.append(" a.PROCESSINGPARTNER,       	");//46
		   selectQry.append(" a.recvCountryCode		 ,   	");//47 recvCountryCode
		   selectQry.append(" d.updatedDate		  		  	");//48 status UPdated Date
		   selectQry.append(" FROM Transactions a	  ");
		   selectQry.append(" LEFT JOIN TransfastTransactionDetails b ON a.rgtn = b.rgtn  					");
		   selectQry.append(" LEFT JOIN TerrapayTransactionDetails m ON a.rgtn = m.rgtn  					");
		   selectQry.append(" LEFT JOIN MoneygramTransactionDetails mg ON a.rgtn = mg.rgtn  				");
		   selectQry.append(" LEFT JOIN HblTransactionDetails hb ON a.rgtn = hb.rgtn  						");
		   selectQry.append(" LEFT JOIN UsiMoneyTransactionDetails us ON a.rgtn = us.rgtn  					");
		   selectQry.append(" LEFT JOIN HelloPaisaTransactionDetails hp ON a.rgtn = hp.rgtn                  ");
		   selectQry.append(" LEFT JOIN SwiftXTransactionDetails sw ON a.rgtn = sw.rgtn 				      ");
		   selectQry.append(" LEFT JOIN Sender c ON a.sendGroupId = c.groupId AND a.sendUserId = c.userId     ");
		   selectQry.append(" LEFT JOIN UserMaster u ON a.sendGroupId = u.groupId AND a.sendUserId = u.userId ");
		   selectQry.append(" LEFT JOIN country j ON c.nationality = j.countryCode     						  ");
		   selectQry.append(" LEFT JOIN Receiver e ON a.sendUserId = e.userId AND a.recvNickName = e.nickName ");
		   selectQry.append(" LEFT JOIN TransactionTechnicalDetails f ON a.rgtn = f.rgtn 					  ");
		   selectQry.append(" LEFT JOIN country h ON a.sendCountryCode = h.countryCode                        ");
		   selectQry.append(" LEFT JOIN ReceiveMode i on a.receiveModeCode = i.receiveModeCode                ");
		   selectQry.append(" LEFT JOIN GroupPurpose k on a.sendGroupId = k.groupId and a.fircPurpose = k.purposeId        ");
		   selectQry.append(" LEFT JOIN Relationship l on a.recvRelationship = l.relationshipValue   and a.sendgroupId = l.groupId  ,         ");
		   selectQry.append(" TransactionStatusDetails d LEFT JOIN Status g ON d.statusCode = g.statusCode          ");
		   selectQry.append(" Where a.rgtn = d.rgtn 				  ");
		   selectQry.append(" AND d.recordStatus='A' 				  ");
		   selectQry.append(" AND a.sendGroupId in ("+(String)txnProReportData.get(8)+")  AND 		  ");
		   
		   if(!"".equals((String)txnProReportData.get(1))){
			   
		   		selectQry.append("   a.sendCountryCode = ? AND ");
		   		params.add((String)txnProReportData.get(1));
		 	    paramTypes.add(0);
		 	    
		   }
		   
		   if(!"".equals((String)txnProReportData.get(2))){
			   
		   		selectQry.append("   a.recvCountryCode = ? AND ");
		   		params.add((String)txnProReportData.get(2));
		 	    paramTypes.add(0);
		 	    
		   }
		   
		   if(!"".equals((String)txnProReportData.get(3))){
			   
		   		selectQry.append("   d.statusCode      = ? AND ");
		   		params.add((String)txnProReportData.get(3));
		 	    paramTypes.add(0);
		 	    
		   }
		   
		   if(!"".equals((String)txnProReportData.get(4))){
			   
		   		selectQry.append("   a.receiveModeCode = ? AND ");
		   		params.add((String)txnProReportData.get(4));
		 	    paramTypes.add(0);
		 	    
		   }
		   
		   String sendMode = "" , programCode = "" ;
			
			if(((String)txnProReportData.get(5)) != null )
			{
				String sendModeArr [] = ((String)txnProReportData.get(5)).split("-");
					
				if(sendModeArr.length >= 2)
				{
					sendMode = sendModeArr[0];	
					programCode = sendModeArr[1];	
					
					selectQry.append("   a.sendModeCode  = ? AND ");
			  		params.add(sendMode);
			 	    paramTypes.add(0);
			 	    
			 	    selectQry.append("   a.programCode  = ? AND ");
			  		params.add(programCode);
			 	    paramTypes.add(0);
				}
			}
			selectQry.append(" DATEADD(HOUR,"+timeDiffwithUTC+",a.bookingDate) BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104)");
			
			selectQry.append(" order by DATEADD(HOUR,"+timeDiffwithUTC+",a.bookingDate) desc");
			
			params.add((String)txnProReportData.get(6));
			paramTypes.add(0);
			params.add((String)txnProReportData.get(7));
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)txnProReportData.get(0));
				
				Logger.log("selectQry:"+selectQry+" params: "+params, "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", null, Logger.INFO);	
				
				rgUtil.decryptRowData(result, 4, 5, 6, 14, 15, 16, 32, 33, 34, 35, 36, 37, 39);
							
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getTransactionReportDetails ", "DailySFTPUploadMonthTxnReportDaemon.java", "DailySFTPUploadMonthTxnReportDaemon", t, Logger.CRITICAL);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionReportDetails ", "DailySFTPUploadMonthTxnReportDaemon.java", "DailySFTPUploadMonthTxnReportDaemon", t, Logger.CRITICAL);			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}

		return result;
	}

	public void callTransactionProcessReportDaemon(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "MONTH_TXN_REPORT_SFTP_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("DailySFTPUploadMonthTxnReportDaemon >> Exception in checking Daemon Status groupId : "+groupId, "DailySFTPUploadMonthTxnReportDaemon.java", "DailySFTPUploadMonthTxnReportDaemon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("DailySFTPUploadMonthTxnReportDaemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "DailySFTPUploadMonthTxnReportDaemon.java", "DailySFTPUploadMonthTxnReportDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			String msg = "", json = "";
			//json = request.getParameter("msg") == null ? "" : request.getParameter("msg");
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();

			ArrayList transactionDetails  = new ArrayList();
			ArrayList<String[]> reportData = new ArrayList<>();
			SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
			
			//first Day of month
			Calendar firstDayOfCurrentMonth = Calendar.getInstance(); // Gets today's date
			firstDayOfCurrentMonth.set(Calendar.DAY_OF_MONTH, 1);  
			
			Date firstDate = firstDayOfCurrentMonth.getTime();
			String formattedFirstDate = sdf.format(firstDate);
			
			//last Day
			Calendar yesterday = Calendar.getInstance();
		    yesterday.add(Calendar.DATE, -1); // Go to previous day
		    Date previousDate = yesterday.getTime();
		    String formattedLastDate = sdf.format(previousDate);
			
			String selectedGroupId		= groupId;
			String dateFrom				= formattedFirstDate;	
			String dateTo				= formattedLastDate;
			String statusCode			= "";
			String sendCountryCode      = "";
			String receivingCountry     = "";
			String receiveMode          = "";
			String selectedSendModeCode	= "";

			Logger.log("log 1 : ", "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", null, Logger.INFO);
			
			ArrayList sendCountryData = new ArrayList();

			try
			{
				sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", t, Logger.CRITICAL);
			}

			if(sendCountryData != null &&  sendCountryData.size() > 0)
			{
				String [] temp		= (String [])sendCountryData.get(0);
				try
				{
					sendCountryCode		= temp[2] == null ? "" : temp[2];
				}
				catch(Throwable t)
				{
					Logger.log("ERROR: error in getting  sendCountryData temp  : ", "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", t, Logger.CRITICAL);
				}
			}
			
			Logger.log("log 1 :Active sendCountryCode "+sendCountryCode, "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", null, Logger.INFO);
			

			ArrayList txnProReportData =new ArrayList();
					
			txnProReportData.add(selectedGroupId);
			txnProReportData.add(sendCountryCode);
			txnProReportData.add(receivingCountry);
			txnProReportData.add(statusCode);
			txnProReportData.add(receiveMode);
			txnProReportData.add(selectedSendModeCode);
			txnProReportData.add(dateFrom);
			txnProReportData.add(dateTo);
			txnProReportData.add("'BT','BPI','SDD','MBME'");

			Logger.log("selectedSendModeCode ::"+selectedSendModeCode+"\n GroupId : " + selectedGroupId + "\n SendCountryCode : " + sendCountryCode + "\n ReceivingCountry : " + receivingCountry + 
					"\n statusCode : " + statusCode + "\n receiveMode : " + receiveMode + 
					"\n dateFrom: "+dateFrom+"\n dateTo: "+dateTo, "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", null, Logger.WARNING);

			try
			{
				transactionDetails = getTxnProcessReportDetails(txnProReportData);
			}
			catch (Throwable t)
			{
				Logger.log(	"Error in getTransactionReportDetails", "DailySFTPUploadMonthTxnReportDaemon.jsp","DailySFTPUploadMonthTxnReportDaemon", t, Logger.CRITICAL);
			}

			Logger.log("transactionDetails  size: "+transactionDetails.size(), "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", null, Logger.INFO);


			if(transactionDetails != null && transactionDetails.size() > 0)
			{
				for(int x = 0; x < transactionDetails.size(); x++)
				{
					String [] temp	= (String [])transactionDetails.get(x);
					String [] temp1 = new String[39];
					String [] temp2 = new String[39];
					double totalFee = 0,fee = 0;
					String senderFullName = temp[4]+" "+temp[5]+" "+temp[6];
					String recvFullName   = temp[14]+" "+temp[15]+" "+temp[16];
					
					String recvAmount = new BigDecimal(temp[20] == null ? "0.0" : temp[20]).setScale(2, 2).toString();
					String convRate = new BigDecimal(temp[23] == null ? "0.0" : temp[23]).setScale(2, 2).toString();
					String convRateApplied = new BigDecimal(temp[44] == null ? "0.0" : temp[44]).setScale(2, 2).toString();
					String spread = new BigDecimal(temp[24] == null ? "0.0" : temp[24]).setScale(2, 2).toString();
					String vat = new BigDecimal(temp[27] == null ? "0.0" : temp[27]).setScale(2, 2).toString();
					
					BigDecimal margin =  new BigDecimal("0.000");
					
					BigDecimal convSendAmount =  new BigDecimal(temp[45] == null ? "0.0" : temp[45]).setScale(2, 3);
					BigDecimal actualConvRate =  new BigDecimal(temp[23] == null ? "0.0" : temp[23]).setScale(2, 3);
					BigDecimal rateApplied =  new BigDecimal(temp[44] == null ? "0.0" : temp[44]).setScale(2, 3);
					
					try
					{
						margin = actualConvRate.subtract(rateApplied);
						margin = margin.multiply(convSendAmount);
					
						margin = margin.divide(actualConvRate,2,3);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calcualtion margin", "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", t, Logger.CRITICAL);
					}
					
					String finalMargin = margin.setScale(2,3).toString();
					
					try
					{
						totalFee = (Double.parseDouble(temp[42]));
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing", "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", t, Logger.CRITICAL);
					}
					
					try
					{
						fee =  totalFee  - (Double.parseDouble(vat));
					}
					catch(Throwable t)
					{
						Logger.log("Error while parsing", "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", t, Logger.CRITICAL);
					}
					
					String senderAddress = (temp[33] +" "+ temp[34] +" "+temp[35]+" "+temp[36]+" "+temp[37]).trim();
					
					if(null != senderAddress && !"".equals(senderAddress))
					{
						senderAddress = senderAddress.replaceAll("[^a-zA-Z0-9-,. ]", "").trim();
					}
					
					if(x == 0)
					{
						int theCounter = 0;

						temp1[0] = selectedGroupId +"TN";
						temp1[1] = "Partner Ref No";  
						temp1[2] = "UserId";  
						temp1[3] = "Send Login Id"; 
						temp1[4] = "Sender Full Name";
						temp1[5] = "Send Country";  
						temp1[6] = "Booking Date"; 
						temp1[7] = "Send Mode Code";   										
						temp1[8] = "Program Code";
						temp1[9] = "Send Amount"; 
						temp1[10] = "Status"; 						
						temp1[11] = "Sub Status";										  
						temp1[12] = "Receiver Full Name";
						temp1[13] = "Receiver Nick Name";
						temp1[14] = "Receiver Mode Code"; 
						temp1[15] = "Receiver Currency Code"; 
						temp1[16] = "Receiver Amount";  
						temp1[17] = "Receiver State"; 
						temp1[18] = "Receiver City";
						temp1[19] = "Conversion Rate";
						temp1[20] = "Spread"; 
						temp1[21] = "Conversion Rate Applied";   
						temp1[22] = "Margin (income)"; 						
						temp1[23] = "Fee";	
						temp1[24] = "VAT"; 						
						temp1[25] = "Total Fee";
						temp1[26] = "Firc Purpose"; 
						temp1[27] = "IP Address"; 
						temp1[28] = "Channel Id";
						temp1[29] = "Nationality"; 
						temp1[30] = "Bene Account Number";
						temp1[31] = "Bene Wallet Name";
						temp1[32] = "Address";
						temp1[33] = "Relationship";
						temp1[34] = "Receiver Mobile Number";
						temp1[35] = "Purpose Code";
						temp1[36] = "Processing Partner";
						temp1[37] = "Receiver Country Code";
						temp1[38] = "Last Updated Date";
						
						reportData.add(temp1);
					}
							
					String txnStatus = "";

					if("101".equals(temp[12]))
					{
						txnStatus = "Booked";
					}
					else if("152".equals(temp[12]))
					{
						txnStatus = "In process";
					}
					else if("203".equals(temp[12]))
					{
						txnStatus = "Delivered";
					}
					else if("301".equals(temp[12]))
					{
						txnStatus = "Closed";
					}
					
					String txnSubStatus = "";
					
					if("30101".equals(temp[43]))
					{
						txnSubStatus = "30101 - Closed";
					}
					else if("30102".equals(temp[43]))
					{
						txnSubStatus = "30102 - Refunded";
					}

					temp2[0] = temp[0] == null ? "" :temp[0];
					temp2[1] = temp[1] == null ? "" :temp[1];
					temp2[2] = temp[2] == null ? "" :temp[2];
					temp2[3] = temp[3] == null ? "" :temp[3];
					temp2[4] = senderFullName == null ? "" :senderFullName;
					temp2[5] = temp[7] == null ? "" :temp[7];
					temp2[6] = temp[8] == null ? "" :temp[8];
					temp2[7] = temp[9] == null ? "" :temp[9];
					temp2[8] = temp[10] == null ? "" :temp[10];
					temp2[9] = temp[11] == null ? "" :temp[11];
					temp2[10] = temp[12]+"-"+txnStatus;
					temp2[11] = txnSubStatus;
					temp2[12] = recvFullName == null ? "" :recvFullName;
					temp2[13] = temp[17] == null ? "" :temp[17];
					temp2[14] = temp[18] == null ? "" :temp[18];
					temp2[15] = temp[19] == null ? "" :temp[19];
					temp2[16] = recvAmount;
					temp2[17] = temp[21] == null ? "" :temp[21];
					temp2[18] = temp[22] == null ? "" :temp[22];
					temp2[19] = convRate;
					temp2[20] = spread;
					temp2[21] = ""+convRateApplied;
					temp2[22] = ""+margin;
					temp2[23] = ""+fee;
					temp2[24] = vat;
					temp2[25] = ""+totalFee;
					temp2[26] = temp[28] == null ? "" :temp[28];
					temp2[27] = temp[29] == null ? "" :temp[29];
					temp2[28] = temp[30] == null ? "" :temp[30];
					temp2[29] = temp[31] == null ? "" :temp[31];
					temp2[30] = temp[32] == null ? "" :temp[32];
					temp2[31] = temp[40] == null ? "" :temp[40];//Bene wallet Name						
					temp2[32] = senderAddress;
					temp2[33] = temp[38] == null ? "" :temp[38];
					temp2[34] = temp[39] == null ? "" :temp[39];
					temp2[35] = temp[41] == null ? "" :temp[41];//purpose Code
					temp2[36] = temp[46] == null ? "" :temp[46];//processing partner
					temp2[37] = temp[47] == null ? "" :temp[47];//receiver country code
					temp2[38] = temp[48] == null ? "" :temp[48];//last Updated Date
					
					reportData.add(temp2);	
				}	
			}
			
			String fileData ="";
			
			try {
				fileData = writeToFile(reportData);
			} catch (Throwable e1) {
				Logger.log(e1.getMessage(), "DailySFTPUploadMonthTxnReportDaemon.java", "DailySFTPUploadMonthTxnReportDaemon", e1, Logger.CRITICAL);
			}
			
			
			String FileName = "MonthlyTransactionReport_"+formattedLastDate+".csv";
			
			File xlsxFile = new File(EnvProperties.getValue("BATELCO_ADMIN_FTP_UPLOAD_PATH")+"/"+FileName);
			//FileWriter fileWriter = new FileWriter(xlsxFile);

			//System.setProperty("javax.xml.transform.TransformerFactory", "com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
			//HSSFWorkbook hwb1=new HSSFWorkbook();
			//hwb1 = downloadFileExcel(reportData);

			try 
			{
				FileOutputStream out1 = new FileOutputStream(xlsxFile);
				out1.write(fileData.getBytes());
				out1.flush();
				out1.close();
				
			} 
			catch (IOException e) 
			{
				Logger.log(e.getMessage(), "DailySFTPUploadMonthTxnReportDaemon.java", "DailySFTPUploadMonthTxnReportDaemon", e, Logger.CRITICAL);
			}
			
			Logger.log("INFO:log 4 : ", "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", null, Logger.INFO);

			//upload file on ftp server.
			FTPUtil sftp = new FTPUtil();
			
			String fileUploadStatus = "";
			try
			{
				fileUploadStatus = sftp.uploadFTP(FileName,selectedGroupId,"BH-BHD","BATELCO_MONTH_REPORT","T");
			}
			catch(Exception e)
			{
				Logger.log("ERROR: uploadFTP Exception"+FileName , "DailySFTPUploadMonthTxnReportDaemon.java", "DailySFTPUploadMonthTxnReportDaemon", e, Logger.CRITICAL, groupId);
			}
			
			Logger.log("INFO:log 5 : fileUploadStatus :"+ fileUploadStatus, "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", null, Logger.INFO);

			/*EventHandler eh = new EventHandler();
			eh.setGroupId(selectedGroupId);
			eh.setEventName("TRANSACTION_REPORT_INSTANT_MAIL");
			eh.setAttachmentFilePath(EnvProperties.getValue("MAILATTACHPATH")+"/"+FileName);
			eh.raiseEvent();*/
			
		}
		else
		{
			Logger.log("DailySFTPUploadMonthTxnReportDaemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "DailySFTPUploadMonthTxnReportDaemon.java", "DailySFTPUploadMonthTxnReportDaemon", null, Logger.INFO, groupId);
		}
	}
	
	
	public String writeToFile(ArrayList data)throws Throwable
	{
		String fileData = "";
		
		for(int i = 0; i < data.size(); i++)
		{
			
			String [] recordData = (String[])data.get(i);
			
			for(int j = 0;j < recordData.length ;j++ )
			{
				fileData += recordData[j];

				if(j != recordData.length - 1)
				{	
					fileData += "|";
				}
				else
				{
					if(i != data.size() - 1)
					{	
						fileData += "\r\n";
					}
				}
			}
		}

		return fileData.trim();
	}
	
	public HSSFWorkbook downloadFileExcel(ArrayList data)
	{
		HSSFWorkbook hwbDwnld=new HSSFWorkbook();
	
		try
		{
			if (data!= null && data.size()>0)
			{
				hwbDwnld = writeToFileExcel(data);
			}
			else
			{
				Logger.log("No Record Found for data : " + data, "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", null, Logger.CRITICAL);
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFileExcel :: process resultData", "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", t, Logger.CRITICAL);
		}

		data = null;
		return hwbDwnld;
	}

	public HSSFWorkbook writeToFileExcel(ArrayList data)
	{	
		HSSFWorkbook hwb=new HSSFWorkbook();

		try
		{	
			HSSFSheet sheet =  hwb.createSheet("txnReport");
			//set 1st row 1st column selected
			sheet.showInPane((short)0, (short)0);
			int d=0, columnCount=0;
			if(data != null && data.size() > 1)
			{
				//Logger.log("log 2 : ", "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon", null, Logger.INFO);

				for(int x =0; x < data.size(); x++)
				{
					//ArrayList temp = new ArrayList();
					
					String[] temp = (String[])data.get(x);
					
					/*Object o = data.get(x);
					
					if(o instanceof ArrayList)
					{
						temp = (ArrayList)data.get(x);
					}*/
					
					HSSFRow rowhead3 =   sheet.createRow(d++);

					columnCount = temp.length;
					for (int i=0; i<columnCount; i++)
					{
						Cell cell03 = rowhead3.createCell(i);
						if(d==1)
						{
							HSSFCellStyle style = hwb.createCellStyle();
							

							HSSFCellStyle cellStyle = hwb.createCellStyle();
							HSSFFont font = hwb.createFont();
							font.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
							cellStyle.setFont(font);
							cell03.setCellStyle(cellStyle);
							cell03.setCellStyle(cellStyle);
						}
						//cell03.setCellValue((String)temp.get(i));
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
		  Logger.log("Error in creating FileExcel :: ", "DailySFTPUploadMonthTxnReportDaemon.jsp", "DailySFTPUploadMonthTxnReportDaemon.jsp", ex, Logger.CRITICAL);
		} 
		return hwb;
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
			Logger.log("Error in checkDaemonStatus", "DailySFTPUploadMonthTxnReportDaemon.java", "DailySFTPUploadMonthTxnReportDaemon", t, Logger.CRITICAL, groupId);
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
		DailySFTPUploadMonthTxnReportDaemon daemon = new DailySFTPUploadMonthTxnReportDaemon();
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
					if("BT".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "DailySFTPUploadMonthTxnReportDaemon.java","DailySFTPUploadMonthTxnReportDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						DailySFTPUploadMonthTxnReportDaemon reportDaemon = new DailySFTPUploadMonthTxnReportDaemon();
					
						reportDaemon.callTransactionProcessReportDaemon((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "DailySFTPUploadMonthTxnReportDaemon.java","DailySFTPUploadMonthTxnReportDaemon", t, Logger.CRITICAL);
		}
	}
}
