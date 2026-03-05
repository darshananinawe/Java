package com.api.remitGuru.component.util;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.commons.io.FilenameUtils;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;

import com.api.remitGuru.component.util.dao.SQLRepository;

import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.CompressionLevel;
import net.lingala.zip4j.model.enums.EncryptionMethod;

public class MoneygramUploadHoldTxnDtls {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	private static void zipFile(String filePath) 
	{
        try 
        {
            File file = new File(filePath);
            String zipFileName = file.getName().concat(".zip");
 
            FileOutputStream fos = new FileOutputStream(zipFileName);
            ZipOutputStream zos = new ZipOutputStream(fos);
 
            zos.putNextEntry(new ZipEntry(file.getName()));
 
            byte[] bytes = Files.readAllBytes(Paths.get(filePath));
            zos.write(bytes, 0, bytes.length);
            zos.closeEntry();
            zos.close();
 
        } 
        catch (FileNotFoundException t) 
        {
			Logger.log("Error in FileNotFoundException ", "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL);				

        } 
        catch (IOException t) 
        {
			Logger.log("Error in FileNotFoundException ", "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL);				
        }
    }
	
	
	public int updateHoldTxnUploadflag(String groupId, String rgtns)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	MoneygramTransactionDetails SET			");
			updQry.append("			isTxnHoldDataUploaded		= 'Y',		");
			updQry.append("			updatedDate					= GETDATE()	");
			updQry.append(" WHERE	groupId						= ? 		");
			updQry.append(" 	AND	rgtn IN ("+rgtns+")  				    ");
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add(groupId);
			paramTypes.add(0);			
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in updateMoneygramViewTxnStatus"+updateResult, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL, groupId);
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateMoneygramViewTxnStatus"+updateResult, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL, groupId);
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
	
	public int updateSenderHoldTxnUploadflag(String groupId, String rgtn)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	MoneygramTransactionDetails SET			");
			updQry.append("			isSenderHoldDataUpload		= 'Y',		");
			updQry.append("			updatedDate					= GETDATE()	");
			updQry.append(" WHERE	groupId						= ? 		");
			updQry.append(" 	AND	rgtn = ?			  				    ");
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in updateSenderHoldTxnUploadflag"+updateResult, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL, groupId);
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateSenderHoldTxnUploadflag"+updateResult, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL, groupId);
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
	
	public ArrayList getMoneygramHoldTxnList(ArrayList txnProReportData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		RGUtil rgUtil = new RGUtil();

		try
		{			
			selectQry.append(" select 						");
			selectQry.append(" a.groupid,      				");
			selectQry.append(" a.userId,       				");
			selectQry.append(" a.rgtn,       				");
			selectQry.append(" a.mgTxnNo	      			");
			selectQry.append(" from 						");
			selectQry.append(" moneygramHoldTransactionSubmitDtls a ,	");
			selectQry.append(" MoneygramTransactionDetails b ,			");
			selectQry.append(" TransactionStatusDetails c				");
			selectQry.append(" where 									");
			selectQry.append(" a.groupId= ? 							");
			selectQry.append("AND a.groupId=b.groupId 					");
			selectQry.append("AND a.rgtn=b.rgtn 						");
			selectQry.append("AND a.rgtn=c.rgtn							");
			selectQry.append("AND b.rgtn=c.rgtn 						");
			selectQry.append("AND a.senderDataHold ='Y' OR a.receiverDataHold='Y') 	");
			selectQry.append("AND b.isTxnHold='Y'									");
			selectQry.append("AND b.isTxnHoldDataSubmitted = 'Y'					");
			selectQry.append("AND c.statusCode='152'								");
			
			params.add((String)txnProReportData.get(0));
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)txnProReportData.get(0));
				
				Logger.log("selectQry:"+selectQry+" params: "+params, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);	
							
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getTransactionReportDetails ", "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionReportDetails ", "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL);			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}

		return result;
	}
	
	public ArrayList getMoneygramHoldTxnDtls(ArrayList txnProReportData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		RGUtil rgUtil = new RGUtil();

		try
		{			
			selectQry.append(" select 						");
			selectQry.append(" a.groupid,      				");
			selectQry.append(" a.userId,       				");
			selectQry.append(" a.rgtn,       				");
			selectQry.append(" a.mgTxnNo,       			");
			selectQry.append(" a.mgiSessionId,      		");
			selectQry.append(" a.senderFirstName,       	");
			selectQry.append(" a.senderLastName,      	 	");
			selectQry.append(" a.senderFatherName,       	");
			selectQry.append(" a.senderGrandFatherName,     ");
			selectQry.append(" a.senderDateOfBirth,     	");
			selectQry.append(" a.senderCountryOfBirth,      ");
			selectQry.append(" a.senderCitizenshipCountry,	");
			selectQry.append(" a.senderPhoneNumber,       	");
			selectQry.append(" a.generalReasonForUsingMG ,  ");
			selectQry.append(" a.purpose,       			");
			selectQry.append(" a.relationship,       		");
			selectQry.append(" a.sourceofFunds,       		");
			selectQry.append(" a.senderOccupation,       	");
			selectQry.append(" a.receiverFirstName,       	");
			selectQry.append(" a.receiverLastName,       	");
			selectQry.append(" a.receiverFatherName,      	");
			selectQry.append(" a.receiverGrandFatherName,   ");
			selectQry.append(" a.receiverDateOfBirth,       ");
			selectQry.append(" a.receiverCountryOfBirth,    ");
			selectQry.append(" a.receiverCitizenshipCountry,");
			selectQry.append(" a.receiverPhoneNumber,       ");
			selectQry.append(" a.senderDataHold,       		");
			selectQry.append(" a.receiverDataHold 			");
			selectQry.append(" from 						");
			selectQry.append(" moneygramHoldTransactionSubmitDtls a ,	");
			selectQry.append(" MoneygramTransactionDetails b ,			");
			selectQry.append(" TransactionStatusDetails c,				");
			selectQry.append(" Transactions d							");
			selectQry.append(" where 									");
			selectQry.append(" a.groupId= ? 							");
			selectQry.append("AND a.groupId=b.groupId 					");
			selectQry.append("AND a.groupId=d.sendGroupId 				");
			selectQry.append("AND b.groupId=d.sendGroupId 				");
			selectQry.append("AND a.rgtn=b.rgtn 						");
			selectQry.append("AND a.rgtn=c.rgtn							");
			selectQry.append("AND b.rgtn=c.rgtn 						");
			selectQry.append("AND a.rgtn=d.rgtn							");
			selectQry.append("AND b.rgtn=d.rgtn 						");
			selectQry.append("AND c.rgtn=d.rgtn							");
			selectQry.append("AND ((a.senderDataHold ='Y' AND b.isSenderHoldDataUpload='N') OR (a.receiverDataHold='Y' AND b.isTxnHoldDataUploaded='N')) ");
			selectQry.append("AND b.isTxnHold='Y'									");
			selectQry.append("AND b.isTxnHoldDataSubmitted = 'Y'					");
			selectQry.append("AND c.statusCode='152'								");
			selectQry.append("AND c.recordStatus='A'								");
			//selectQry.append("AND b.userId 	= ? 								");
			//selectQry.append("AND b.rgtn 	= ? 									");
			
			params.add((String)txnProReportData.get(0));
			paramTypes.add(0);
			//params.add((String)txnProReportData.get(1));
			//paramTypes.add(0);
			//params.add((String)txnProReportData.get(2));
			//paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)txnProReportData.get(0));
				
				Logger.log("selectQry:"+selectQry+" params: "+params, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);	
				
				//rgUtil.decryptRowData(result, 4, 5, 6, 14, 15, 16, 32, 33, 34, 35, 36, 37, 39);
							
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getTransactionReportDetails ", "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL);				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionReportDetails ", "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL);			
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
			daemonResult = checkDaemonStatus(groupId, "MG_HOLD_TXN_UPLOAD_SFTP_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("MoneygramUploadHoldTxnDtlsDeamon >> Exception in checking Daemon Status groupId : "+groupId, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("MoneygramUploadHoldTxnDtlsDeamon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			String msg = "", json = "";
			//json = request.getParameter("msg") == null ? "" : request.getParameter("msg");

			ArrayList transactionDetails  = new ArrayList();
			ArrayList<String[]> reportData = new ArrayList<>();

			SimpleDateFormat format1 = new SimpleDateFormat("dd-MM-yyyy");
			
			Date date = new Date();
			Calendar c = Calendar.getInstance(); 
	    	c.setTime(date); 
	    	c.add(Calendar.DATE, 0);
	    	date = c.getTime();
	

			String selectedGroupId		= groupId;

			Logger.log("log 1 : ", "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);


			ArrayList txnProReportData =new ArrayList();
					
			txnProReportData.add(selectedGroupId);

			Logger.log("selectedSendModeCode ::"+ selectedGroupId , "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.WARNING);

			try
			{
				transactionDetails = getMoneygramHoldTxnDtls(txnProReportData);
			}
			catch (Throwable t)
			{
				Logger.log(	"Error in getTransactionReportDetails", "MoneygramUploadHoldTxnDtlsDeamon.java","MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL);
			}

			Logger.log("transactionDetails  size: "+transactionDetails.size(), "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);


			if(transactionDetails != null && transactionDetails.size() > 0)
			{
				String rgtnsFlag= "";
				for(int x = 0; x < transactionDetails.size(); x++)
				{
					
					String [] temp	= (String [])transactionDetails.get(x);
					String [] temp2 = new String[10];
					String [] temp3 = new String[10];
					
					String userId 			= temp [1] == null ?"" :  temp [1];
					String rgtn 			= temp [2] == null ?"" :  temp [2];
					
					String mgRefNumber 				=temp [3] == null ?"" :  temp [3];
					String mgiSessionId				=temp [4] == null ?"" :  temp [4];
					String senderFirstName			=temp [5] == null ?"" :  temp [5];
					String senderLastName			=temp [6] == null ?"" :  temp [6];
					String senderFatherName			=temp [7] == null ?"" :  temp [7];
					String senderGrandFatherName	=temp [8] == null ?"" :  temp [8];
					String senderDateOfBirth		=temp [9] == null ?"" :  temp [9];
					String senderCountryOfBirth		=temp [10] == null ?"" :  temp [10];
					String senderCitizenshipCountry	=temp [11] == null ?"" :  temp [11];
					String senderPhoneNumber		=temp [12] == null ?"" :  temp [12];
					String generalReasonForUsingMG	=temp [13] == null ?"" :  temp [13];
					String purpose					=temp [14] == null ?"" :  temp [14];
					String relationship				=temp [15] == null ?"" :  temp [15];
					String sourceofFunds			=temp [16] == null ?"" :  temp [16];
					String senderOccupation			=temp [17] == null ?"" :  temp [17];
					String receiverFirstName		=temp [18] == null ?"" :  temp [18];
					String receiverLastName			=temp [19] == null ?"" :  temp [19];
					String receiverFatherName		=temp [20] == null ?"" :  temp [20];
					String receiverGrandFatherName	=temp [21] == null ?"" :  temp [21];
					String receiverDateOfBirth		=temp [22] == null ?"" :  temp [22];
					String receiverCountryOfBirth	=temp [23] == null ?"" :  temp [23];
					String receiverCitizenshipCountry=temp [24] == null ?"" :  temp [24];
					String receiverPhoneNumber		=temp [25] == null ?"" :  temp [25];
					String senderDataHold			=temp [26] == null ?"" :  temp [26];
					String receiverDataHold			=temp [27] == null ?"" :  temp [27];
							
					if(receiverDataHold.equalsIgnoreCase("Y"))
					{
						if (x==0)
						{
							temp2[0] = "TransactionReferenceNumber";
							temp2[1] = "ReceiverFirstName";
							temp2[2] = "ReceiverLastName";
							temp2[3] = "ReceiverFatherName";
							temp2[4] = "ReceiverGrandfatherName";
							temp2[5] = "ReceiverDateofBirth";
							temp2[6] = "ReceiverCountryofbirth";
							temp2[7] = "ReceiverCitizenshipcountry";
							temp2[8] = "ReceiverPhonenumber";
							temp2[9] = "SessionID";
							
							reportData.add(temp2);
						}
						
						temp3[0] = mgRefNumber;
						temp3[1] = receiverFirstName;
						temp3[2] = receiverLastName;
						temp3[3] = receiverFatherName;
						temp3[4] = receiverGrandFatherName;
						temp3[5] = receiverDateOfBirth;
						temp3[6] = receiverCountryOfBirth;
						temp3[7] = receiverCitizenshipCountry;
						temp3[8] = receiverPhoneNumber;
						temp3[9] = mgiSessionId;
						
						if ("".equals(rgtnsFlag))
						{
							rgtnsFlag = rgtn;
						}
						else
						{
							rgtnsFlag = rgtnsFlag +","+ rgtn;
						}
						
						reportData.add(temp3);
					}	
					else if (senderDataHold.equalsIgnoreCase("Y"))
					{
						EventHandler eh = new EventHandler();
						int emailStatus=-1;
						eh.setGroupId(groupId);
						eh.setUserId(userId);
						eh.setRgtn(rgtn);
						eh.setSubject("Transaction Reference Number-"+mgRefNumber);
						eh.setEventName("MONEYGRAM_SENDER_HOLD");
						emailStatus=eh.raiseEvent();
						
						if (emailStatus>0)
						{
							int senderDataUploadFlag=-1;
							try
							{
								senderDataUploadFlag = updateSenderHoldTxnUploadflag(groupId,rgtn);
							}
							catch(Exception e)
							{
								Logger.log("ERROR: uploadFTP Exception"+senderDataUploadFlag , "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", e, Logger.CRITICAL, groupId);
							}
							
							Logger.log("INFO:SENDER HOLD : updateSenderHoldTxnUploadflag  :"+ senderDataUploadFlag, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);
						}
					}
				}	
				
				//file uploading (only for receiver data hold case)
				if (reportData  != null && reportData.size()>0)
				{
					// Step - file write 
					String fileData ="";
					
					try 
					{
						fileData = writeToFile(reportData);
					} 
					catch (Throwable e1) 
					{
						Logger.log(e1.getMessage(), "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", e1, Logger.CRITICAL);
					}

					SimpleDateFormat formatter = new SimpleDateFormat("dd_MM_yyyy");
					String strDate= formatter.format(date);
					
					SimpleDateFormat timeFormatter = new SimpleDateFormat("HH_mm_ss");
					String strTime= timeFormatter.format(date);
					
					String FileName = "BEYONMONEY_RCVR_SCRN_"+strDate+"_"+strTime+".csv";
					String xlsxFileFullName = EnvProperties.getValue("MONEYGRAM_ADMIN_FTP_UPLOAD_PATH")+"/"+FileName;
					
					File xlsxFile = new File(xlsxFileFullName);
					
					//FileWriter fileWriter = new FileWriter(xlsxFile);
					//System.setProperty("javax.xml.transform.TransformerFactory", "com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl");
					//HSSFWorkbook hwb1=new HSSFWorkbook();
					//hwb1 = downloadFileExcel(reportData);

					try 
					{
						FileOutputStream out1 = new FileOutputStream(xlsxFile);
						//hwb1.write(out1); //excel only 
						out1.write(fileData.getBytes());
						out1.flush();
						out1.close();
					} 
					catch (IOException e) 
					{
						Logger.log(e.getMessage(), "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", e, Logger.CRITICAL);
					}
								
					Logger.log("INFO:log 4.1 : xlsxFileFullName :"+ xlsxFileFullName, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);

					//zip file - 2
					String zipFilePath="";
					try
					{
						zipFilePath = createPasswordProtectedZip(xlsxFileFullName);
					}
					catch(Exception e)
					{
						Logger.log("ERROR: createPasswordProtectedZip "+xlsxFileFullName , "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", e, Logger.CRITICAL, groupId);
					}
					
					Logger.log("INFO:log 5 : createPasswordProtectedZip Response :"+ zipFilePath, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);

					
					//upload file on ftp server.
					FTPUtil sftp = new FTPUtil();
					
					String fileUploadStatus = "";
					try
					{
						fileUploadStatus = sftp.uploadFTP(zipFilePath,groupId,"BH-BHD","MONEYGRAM","T");
					}
					catch(Exception e)
					{
						Logger.log("ERROR: uploadFTP Exception"+FileName , "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", e, Logger.CRITICAL, groupId);
					}
					
					Logger.log("INFO:log 5 : fileUploadStatus :"+ fileUploadStatus, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);

					/*EventHandler eh = new EventHandler();
					eh.setGroupId(selectedGroupId);
					eh.setEventName("TRANSACTION_REPORT_INSTANT_MAIL");
					eh.setAttachmentFilePath(EnvProperties.getValue("MAILATTACHPATH")+"/"+FileName);
					eh.raiseEvent();*/	
					
					int updateUploadFlag=-1;
					if (null != fileUploadStatus && !"".equals(fileUploadStatus))
					{
						try
						{
							updateUploadFlag = updateHoldTxnUploadflag(groupId,rgtnsFlag);
						}
						catch(Exception e)
						{
							Logger.log("ERROR: uploadFTP Exception"+FileName , "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", e, Logger.CRITICAL, groupId);
						}
					}
					Logger.log("INFO:log 6 : updateUploadFlag :"+ rgtnsFlag+",-updateUploadFlag:"+updateUploadFlag, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);
				}
					
			}
		}
		else
		{
			Logger.log("MoneygramUploadHoldTxnDtlsDeamon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO, groupId);
		}
	}
	
	
	public String createPasswordProtectedZip(String filePath) throws IOException
    {
		String baseFileName 			= FilenameUtils.getBaseName(filePath);

		Logger.log("INFO:log 4.2 : Inside createPasswordProtectedZip - filePath :"+ filePath, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);
		Logger.log("INFO:log 4.3 : Inside createPasswordProtectedZip - baseFileName :"+ baseFileName, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);

		String destinationZipFilePath	= EnvProperties.getValue("MONEYGRAM_ADMIN_FTP_UPLOAD_PATH")+"/"+baseFileName + "." + "zip";
		ZipParameters zipParameters = new ZipParameters();
		
		try
		{
			zipParameters.setEncryptFiles(true);
			zipParameters.setCompressionLevel(CompressionLevel.HIGHER);
			zipParameters.setEncryptionMethod(EncryptionMethod.AES);
			net.lingala.zip4j.ZipFile zipFile = new net.lingala.zip4j.ZipFile(destinationZipFilePath, EnvProperties.getValue("MONEYGRAM_ZIP_PASSWORD").toCharArray());
			zipFile.addFile(new File(filePath), zipParameters);
		}
		catch (Throwable t)
		{
			Logger.log(	"Error in createZipFile", "MoneygramUploadHoldTxnDtlsDeamon.java","MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL);
		}

		Logger.log("INFO:log 4.4 : Inside createPasswordProtectedZip - destinationZipFilePath :"+ destinationZipFilePath +EnvProperties.getValue("MONEYGRAM_ZIP_PASSWORD"), "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);
		Logger.log("INFO:log 4.5 : Inside createPasswordProtectedZip - ZipFileName :"+ baseFileName + "." + "zip", "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);

		//return destinationZipFilePath;
		return baseFileName + "." + "zip";
    }
	
	public ArrayList uploadMgHoldTxnDtls(String groupId, String userId, String rgtn)
	{
		
		ArrayList mgHoldTxnDtls =new ArrayList();
		ArrayList mgHoldTxnDtlsRes =new ArrayList();
		ArrayList<String[]> reportData = new ArrayList<>();
		
		mgHoldTxnDtls.add(groupId);
		mgHoldTxnDtls.add(userId);
		mgHoldTxnDtls.add(rgtn);

		Logger.log("uploadMgHoldTxnDtls ::"+ groupId +","+userId+","+rgtn , "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.WARNING);

		try
		{
			mgHoldTxnDtlsRes = getMoneygramHoldTxnDtls(mgHoldTxnDtls);
		}
		catch (Throwable t)
		{
			Logger.log(	"Error in getMoneygramHoldTxnDtls", "MoneygramUploadHoldTxnDtlsDeamon.java","MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL);
		}

		Logger.log("mgHoldTxnDtlsRes  size: "+mgHoldTxnDtlsRes.size(), "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);

		if(mgHoldTxnDtlsRes != null && mgHoldTxnDtlsRes.size() > 0)
		{
			SimpleDateFormat format1 = new SimpleDateFormat("dd-MM-yyyy");
			
			Date date = new Date();
			Calendar c = Calendar.getInstance(); 
	    	c.setTime(date); 
	    	c.add(Calendar.DATE, -1);
	    	date = c.getTime();
			
			
			for(int x = 0; x < mgHoldTxnDtlsRes.size(); x++)
			{
				String [] temp1	= (String []) mgHoldTxnDtlsRes.get(x);
				String [] temp2 = new String[10];
				String [] temp3 = new String[10];
				
				String mgRefNumber 				=temp1 [3] == null ?"" :  temp1 [3];
				String mgiSessionId				=temp1 [4] == null ?"" :  temp1 [4];
				String senderFirstName			=temp1 [5] == null ?"" :  temp1 [5];
				String senderLastName			=temp1 [6] == null ?"" :  temp1 [6];
				String senderFatherName			=temp1 [7] == null ?"" :  temp1 [7];
				String senderGrandFatherName	=temp1 [8] == null ?"" :  temp1 [8];
				String senderDateOfBirth		=temp1 [9] == null ?"" :  temp1 [9];
				String senderCountryOfBirth		=temp1 [10] == null ?"" :  temp1 [10];
				String senderCitizenshipCountry	=temp1 [11] == null ?"" :  temp1 [11];
				String senderPhoneNumber		=temp1 [12] == null ?"" :  temp1 [12];
				String generalReasonForUsingMG	=temp1 [13] == null ?"" :  temp1 [13];
				String purpose					=temp1 [14] == null ?"" :  temp1 [14];
				String relationship				=temp1 [15] == null ?"" :  temp1 [15];
				String sourceofFunds			=temp1 [16] == null ?"" :  temp1 [16];
				String senderOccupation			=temp1 [17] == null ?"" :  temp1 [17];
				String receiverFirstName		=temp1 [18] == null ?"" :  temp1 [18];
				String receiverLastName			=temp1 [19] == null ?"" :  temp1 [19];
				String receiverFatherName		=temp1 [20] == null ?"" :  temp1 [20];
				String receiverGrandFatherName	=temp1 [21] == null ?"" :  temp1 [21];
				String receiverDateOfBirth		=temp1 [22] == null ?"" :  temp1 [22];
				String receiverCountryOfBirth	=temp1 [23] == null ?"" :  temp1 [23];
				String receiverCitizenshipCountry=temp1 [24] == null ?"" : temp1 [24];
				String receiverPhoneNumber		=temp1 [25] == null ?"" :  temp1 [25];
				String senderDataHold			=temp1 [26] == null ?"" :  temp1 [26];
				String receiverDataHold			=temp1 [27] == null ?"" :  temp1 [27];
				
				if(receiverDataHold.equalsIgnoreCase("Y"))
				{
					if (x==0)
					{
						int theCounter = 0;
				
						temp2[0] = "TransactionReferenceNumber";
						temp2[1] = "ReceiverFirstName";
						temp2[2] = "ReceiverLastName";
						temp2[3] = "ReceiverFatherName";
						temp2[4] = "ReceiverGrandfatherName";
						temp2[5] = "ReceiverDateofBirth";
						temp2[6] = "ReceiverCountryofbirth";
						temp2[7] = "ReceiverCitizenshipcountry";
						temp2[8] = "ReceiverPhonenumber";
						temp2[9] = "SessionID";
						
						reportData.add(temp2);
					}
					
					temp3[0] = mgRefNumber;
					temp3[1] = receiverFirstName;
					temp3[2] = receiverLastName;
					temp3[3] = receiverFatherName;
					temp3[4] = receiverGrandFatherName;
					temp3[5] = receiverDateOfBirth;
					temp3[6] = receiverCountryOfBirth;
					temp3[7] = receiverCitizenshipCountry;
					temp3[8] = receiverPhoneNumber;
					temp3[9] = mgiSessionId;
					
					reportData.add(temp3);
				}
				
			}
			
		}
		
		return reportData;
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
					fileData += ",";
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
				Logger.log("No Record Found for data : " + data, "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.CRITICAL);
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in downloadFileExcel :: process resultData", "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL);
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
				//Logger.log("log 2 : ", "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO);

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
		  Logger.log("Error in creating FileExcel :: ", "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", ex, Logger.CRITICAL);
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
			Logger.log("Error in checkDaemonStatus", "MoneygramUploadHoldTxnDtlsDeamon.java", "MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL, groupId);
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
		MoneygramUploadHoldTxnDtls daemon = new MoneygramUploadHoldTxnDtls();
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
					if("BT".equals(((String)grpArr[i])) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals((String)grpArr[i]) )
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "MoneygramUploadHoldTxnDtlsDeamon.java","MoneygramUploadHoldTxnDtlsDeamon", null, Logger.INFO,((String)grpArr[i]));
					
						MoneygramUploadHoldTxnDtls reportDaemon = new MoneygramUploadHoldTxnDtls();
					
						reportDaemon.callTransactionProcessReportDaemon((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "MoneygramUploadHoldTxnDtlsDeamon.java","MoneygramUploadHoldTxnDtlsDeamon", t, Logger.CRITICAL);
		}
	}
}
