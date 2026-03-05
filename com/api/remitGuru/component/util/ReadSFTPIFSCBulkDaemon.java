package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.Vector;
import java.util.zip.CRC32;
import java.util.zip.Checksum;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;

public class ReadSFTPIFSCBulkDaemon
{
	//Navin
	//Step 1: Add new columns in IFSCMaster
	//Step 2: Add new tables IFSCMASTER_INTERMEDIATE
	//Step 3: Add new tables IFSCMASTER_SOFTDEL_INTERM
	//Step 5: alter table IFSCMASTER_MAINT add CHECKSUM NUMBER(20,0) DEFAULT 0;
	
	SQLRepository			repository						= null;
	boolean							isSFTPENABLE					= false;
	String							threadName						= "";
	String							groupId							= "";
	String							daemonId						= "";
	String							daemonStartTime					= "";
	String							hostMailId						= "";
	String							lsDefaultBank					= "";
	String							gsTimeDiff						= "";

	PreparedStatement				psInsert						= null;
	PreparedStatement				psIntermediateInsert			= null;
	PreparedStatement				psSoftDelIntermediateInsert		= null;
	Statement						stmt							= null;
	int								failRecords						= 0;
	int								insertCounter					= 0;
	int								updateCounter					= 0;
	int								totalCounter					= 0;
	HashMap<String, String>			ifscCodes						= null;
	HashMap<String, String>			newIfscCodes					= null;
	HashMap<String, String>			ifscCodesFromFile				= null;
	HashMap<String, String>			bankIMPSFlagData				= null;
	HashMap<String, String>			bankActiveFlagData				= null;
	HashMap<String, String>			bankImpsModifiedInfo			= null;
	ArrayList<ArrayList<String>>	errorData						= null;

	String							fileName						= null;
	String							upload_type						= "SFTP";
	String							status							= "A";
	String							addedBy							= "SFTP";
	String							tableName						= "BANKBRANCH";
	String							insertSql						= null;
	String							insertIntermediateSql			= null;
	String							insertIntermediateSoftDelSql	= null;
	String							ldDeleteIntermediateSql			= null;
	String							ldDeleteIntermediateSoftDelSql	= null;
	String							lsUpdatesql						= null;
	String							updateTableQuery				= null;
	String							updateQuryToRemoveSoftDelete	= null;
	boolean							isFileValid						= true;
	MailPool 							sendEmail						= null;

	public ReadSFTPIFSCBulkDaemon()
	{
		daemonStartTime 	= 	getISTTime();
		repository 			= 	new SQLRepository();
		groupId 			= 	"HDFC";
		daemonId			= 	"";
		isSFTPENABLE 		= 	Boolean.parseBoolean(EnvProperties.getPropertyValue("IS_HDFC_IFSC_SFTP_ENABLED") == null ? "false" :EnvProperties.getPropertyValue("IS_HDFC_IFSC_SFTP_ENABLED"));
		hostMailId 			= 	EnvProperties.getPropertyValue("MAILERID") == null ? "" : EnvProperties.getPropertyValue("MAILERID");
		lsDefaultBank 		= 	EnvProperties.getPropertyValue("DEFAULT_BANK")== null ? "HDFC" : EnvProperties.getPropertyValue("DEFAULT_BANK");
		gsTimeDiff 			= 	EnvProperties.getPropertyValue("PROCESS_TIME_DIFF") == null ? "-45" : EnvProperties.getPropertyValue("PROCESS_TIME_DIFF");
		sendEmail			= 	new MailPool();
	}

	private int updateLoadBalDaemonId(String groupId, String daemonId, String daemonName)
	{
		ArrayList<Object> updtParams = new ArrayList<Object>();
		ArrayList<Integer> updtParamTypes = new ArrayList<Integer>();
		StringBuffer updtQry = new StringBuffer();
		int updtResult = -1;

		try
		{
			updtQry.append(" UPDATE 								");
			updtQry.append(" 	LoadBalancerDaemon					");
			updtQry.append(" SET  									");
			updtQry.append(" 	daemonId = ?, 						");
			updtQry.append(" 	updatedBy = 'SYSTEM',				");
			updtQry.append(" 	updatedDate =LOCALTIMESTAMP			");
			updtQry.append(" WHERE 									");
			updtQry.append(" 	UploadType IN 						");
			updtQry.append(" 	( 									");
			updtQry.append(" 		SELECT 							");
			updtQry.append(" 	 		UploadType		 			");
			updtQry.append(" 		FROM							");
			updtQry.append(" 			LoadBalancerDaemon 			");
			updtQry.append(" 		WHERE 							");
			updtQry.append(" 			UploadType = ? 				");
			updtQry.append(" 		AND								");
			updtQry.append(" 			(							");
			updtQry.append(" 					(daemonId is null OR daemonId = '') ");
			updtQry.append(" 				OR  (daemonId <> ? and  updatedDate < CURRENT_TIMESTAMP + interval '" + gsTimeDiff + "' minute) ");
			updtQry.append(" 				OR  (daemonId = ? )		");
			updtQry.append(" 			)							");
			updtQry.append(" 	)							 		");

			updtParams.add(daemonId);
			updtParamTypes.add(0);
			updtParams.add(daemonName);
			updtParamTypes.add(0);
			updtParams.add(daemonId);
			updtParamTypes.add(0);
			updtParams.add(daemonId);
			updtParamTypes.add(0);

			updtResult = repository.executeQuery(updtQry, updtParams, updtParamTypes, groupId);
			Logger.log("updateLoadBalDaemonId : updtQuery :  " + updtQry.toString() + "\n params:  " + updtParams + "\n updtResult = " + updtResult, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

		}
		catch (Throwable t)
		{
			Logger.log("Error in RxmTxnBulkTxtFileDaemon -> updateLoadBalDaemonId .. ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			updtQry = null;
			updtParams = null;
			updtParamTypes = null;
		}

		return updtResult;
	}

	private ArrayList getUpdatedLBDaemon(String groupId, String daemonId, String daemonName)
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selQry = new StringBuffer();
		ArrayList result = new ArrayList();

		try
		{
			selQry.append("	SELECT 						");
			selQry.append("		UploadType		 		");
			selQry.append("	FROM						");
			selQry.append(" 	LoadBalancerDaemon 		");
			selQry.append(" WHERE 						");
			selQry.append(" 	UploadType = ? 			");
			selQry.append(" AND							");
			selQry.append(" 	daemonId = ? 			");

			params.add(daemonName);
			paramTypes.add(0);
			params.add(daemonId);
			paramTypes.add(0);

			Logger.log("getUpdatedLBDaemon selQRy: " + selQry + "\n params: " + params, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

			try
			{
				result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
				Logger.log("getUpdatedLBDaemon REsult for query : " + result.size(), "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getUpdatedLBDaemon while getting data ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in getUpdatedLBDaemon ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selQry = null;
		}
		return result;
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
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus",  "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}

	public void executeReadSFTPIFSCBulkDaemon()
	{
		String SFTPFileID = "";

		try
		{
			Logger.log("RxmTxnBulkTxtFile Daemon Started " + new java.util.Date(), "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

			//int updtResult = updateLoadBalDaemonId(groupId, daemonId, "READSFTPIFSCBULKDAEMONDAEMON");
			int updtResult = 1;

			if (updtResult > 0)
			{
				//ArrayList selResult = getUpdatedLBDaemon(groupId, daemonId, "READSFTPIFSCBULKDAEMONDAEMON");

				//if (selResult.size() > 0)
				//{
					ArrayList daemonResult = new ArrayList();
					String daemonStatus = "0", daemonIsActive = "N";
					try
					{
						daemonResult = checkDaemonStatus(groupId, "READSFTPIFSCBULKDAEMONDAEMON");
					}
					catch (Exception e)
					{
						Logger.log("checkDaemonStatus groupId : " + groupId, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, groupId);
					}

					if (daemonResult != null && daemonResult.size() > 0)
					{
						for (int i = 0; i < daemonResult.size(); i++)
						{
							String temp[] = (String[]) daemonResult.get(i);
							daemonStatus = temp[1];
							daemonIsActive = temp[2];
						}
					}
					if (daemonIsActive.equals("Y") && "1".equals(daemonStatus))
					{
						try
						{
							String lsLocalPath = Constants.configFilePath + "AnyFileUpload/IFSCBULK/SFTP/";

							try
							{
								synchronized (ReadSFTPIFSCBulkDaemon.class)
								{
									/*String lsSftpHostAddress 	= EnvProperties.getEnvironmentPropertyWithDefault("IFSC_SFTP_HOST_ADDRESS", "");
									String lsSftpusername 		= EnvProperties.getEnvironmentPropertyWithDefault("IFSC_SFTP_USER_NAME", "");
									String lsSftpPassword 		= EnvProperties.getEnvironmentPropertyWithDefault("IFSC_SFTP_PASSWORD", "");
									String lsSftpKEYPATH 		= EnvProperties.getEnvironmentPropertyWithDefault("IFSC_SFTP_KEY_PATH", "");
									String sftpStartTime 		= EnvProperties.getEnvironmentPropertyWithDefault("IFSC_SFTP_START_TIME", "");
									String sftpIntervals 		= EnvProperties.getEnvironmentPropertyWithDefault("IFSC_SFTP_INTERVAL", "");
									String sftpLimitPerDay 		= EnvProperties.getEnvironmentPropertyWithDefault("IFSC_SFTP_DAILY_LIMIT", "");
									String sftpFileName 		= EnvProperties.getEnvironmentPropertyWithDefault("IFSC_SFTP_FILE_NAME", "");
									String sftpFilePath 		= EnvProperties.getEnvironmentPropertyWithDefault("IFSC_SFTP_FILE_PATH", "");*/
									
									String lsSftpHostAddress 	= EnvProperties.getPropertyValue("IFSC_SFTP_HOST_ADDRESS");
									String lsSftpusername 		= EnvProperties.getPropertyValue("IFSC_SFTP_USER_NAME");
									String lsSftpPassword 		= EnvProperties.getPropertyValue("IFSC_SFTP_PASSWORD");
									String lsSftpKEYPATH 		= EnvProperties.getPropertyValue("IFSC_SFTP_KEY_PATH");
									String sftpStartTime 		= EnvProperties.getPropertyValue("IFSC_SFTP_START_TIME");
									String sftpIntervals 		= EnvProperties.getPropertyValue("IFSC_SFTP_INTERVAL");
									String sftpLimitPerDay 		= EnvProperties.getPropertyValue("IFSC_SFTP_DAILY_LIMIT");
									String sftpFileName 		= EnvProperties.getPropertyValue("IFSC_SFTP_FILE_NAME");
									String sftpFilePath 		= EnvProperties.getPropertyValue("IFSC_SFTP_FILE_PATH");
									
									Logger.log("isSFTPENABLE " + isSFTPENABLE + "\n lsSftpHostAddress : " + lsSftpHostAddress + "\n lsSftpusername : " + lsSftpusername + "\n lsSftpPassword :" + lsSftpPassword + "\n lsSftpKEYPATH :" + lsSftpKEYPATH + "\n sftpFilePath :" + sftpFilePath + "\n sftpFileName :" + sftpFileName, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);


									if (isSFTPENABLE && !lsSftpHostAddress.equals("") && !lsSftpusername.equals("") && !lsSftpKEYPATH.equals("") && !sftpFileName.equals("") && !sftpFilePath.equals(""))
									{
										SFTPFileID = copyFileAndInsertDetails(lsSftpHostAddress, lsSftpPassword, lsSftpusername, sftpFilePath, lsSftpKEYPATH, lsLocalPath, sftpFileName, daemonId, groupId);
									}
									Logger.log("SFTPFileID " + SFTPFileID, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

									//Thread.sleep(CommonUtility.getWaitingTime("SELECT"));

									boolean isDuplicate = isDuplicateFile(SFTPFileID);

									if (SFTPFileID != null && !SFTPFileID.equals("") && !isDuplicate)
									{
										String errorData = "Fail";
										if (sftpFileName.toLowerCase().contains(".csv"))
										{
											ArrayList<String> fileDtls = new ArrayList<String>();
											fileDtls.add(lsLocalPath);
											fileDtls.add(sftpFileName);
											fileDtls.add("SYSTEM-DAEMON");

											try
											{
												errorData = insertIFSCData(fileDtls, SFTPFileID, "SFTP");

												try
												{
													//ArrayList emailData = getEmailList(groupId);
													
													ArrayList emailData = new ArrayList();
													emailData.add("yashashree.guram@fablefintech.com");
													emailData.add("manushree.das@fablefintech.com");
													
													if (emailData != null && emailData.size() > 0)
													{
														String mailContent = "Dear Team,<br><br>Kindly note that the IFSC list with File Name " + sftpFileName + " is uploaded through SFTP & Status is : " + errorData + "<br>For More Information Check File Details On IndiaLink 2.0 UI.";
														//mailContent = mailContent + CommonUtility.getEmailSMSContent("EMAIL_HTML_FOOTER");
														
														for (int i = 0; i < emailData.size(); i++)
														{
															String[] emails = (String[]) emailData.get(i);
															String lsEmail = emails[0] == null ? "" : emails[0];
															try
															{
																String isEmailSent = "";

																if (!lsEmail.equals(""))
																{
																	isEmailSent = sendEmail.simpleMailSend(lsEmail, hostMailId, "", "", "HDFC-LastMile IFSC SFTP Update Notification", mailContent, lsEmail, groupId);
																}

																Logger.log("Email Sent For " + lsEmail + "Sent Status is : " + isEmailSent, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
															}
															catch (Exception t)
															{
																Logger.log("Error in sending Email To " + lsEmail + "Error is :" + t, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
															}
														}
													}

												}
												catch (Exception e)
												{
													Logger.log("Error in getting emailData", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.INFO, groupId);
												}

												Logger.log("Error Data " + errorData, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
											}
											catch (Throwable t)
											{
												Logger.log("Error in inserIFSCData", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
											}
										}
										else
										{
											Logger.log("Invalid File File Format...." + sftpFileName, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
										}
									}
									else
									{
										Logger.log("Data not posted for ReadSFTPIFSCBulkDaemon daemon File Not Found / Duplicate File " + isDuplicate, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
									}
								}
							}
							catch (Exception t)
							{
								Logger.log("Error in  synchronized block ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
							}
						}
						catch (Exception e)
						{
							Logger.log("ReadSFTPIFSCBulkDaemon exception ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, groupId);
						}
					}
					else
					{
						Logger.log("ReadSFTPIFSCBulkDaemon Daemon Active ....................:: " + daemonIsActive, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
					}
				//}
			}
			Logger.log("RxmTxnBulkTxtFile Daemon Stopped " + new java.util.Date(), "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
		}
		catch (Exception e)
		{
			Logger.log("Error in main ReadSFTPIFSCBulkDaemon", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, groupId);
		}
	}

	public ArrayList getEmailList(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT				");
		query.append("		Email_Id,		");
		query.append("		Type			");
		query.append(" FROM					");
		query.append("		MST_Email_DET	");

		try
		{
			Logger.log("Thread " + threadName + " : " + "getEmailData : " + query + "\nparams :" + params, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch (Throwable t)
		{
			Logger.log("Thread " + threadName + " : " + "Error in getEmailData", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}

	private String copyFileAndInsertDetails(String arhostAddress, String arPassword, String arUserName, String arPath, String arKeyPath, String arlocalDirectory, String sftpFileName, String arDaemonId, String groupId)
	{
		String lsSFTPFileID = "";
		try
		{
			JSch jsch = new JSch();
			jsch.addIdentity(arKeyPath);
			Session sftpSession = null;
			Channel channel = null;
			ChannelSftp sftpChannel = null;

			Logger.log("In copyFileAndInsertDetails.. Trying SFTP Connection", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
			try
			{
				sftpSession = jsch.getSession(arUserName, arhostAddress, 22);
				sftpSession.setConfig("StrictHostKeyChecking", "no");
				sftpSession.setPassword(arPassword);
				sftpSession.connect();

				Logger.log("SFTP Session Connected....", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

				channel = sftpSession.openChannel("sftp");
				channel.connect();
				Logger.log("Log 4... ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

				sftpChannel = (ChannelSftp) channel;
				File localFile = new File(arlocalDirectory);
				
				Logger.log("localFile :"+localFile+ ":: sftpFileName : "+sftpFileName, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
				
				if (localFile.isDirectory())
				{
					Vector<ChannelSftp.LsEntry> fileList = sftpChannel.ls(arPath);
					for (ChannelSftp.LsEntry file : fileList)
					{
						if (file.getFilename().equalsIgnoreCase(sftpFileName))
						{

							sftpChannel.get(arPath + "/" + file.getFilename(), arlocalDirectory);
							lsSFTPFileID = file.getFilename().toUpperCase();

							Logger.log("File Copy Success, id is: " + lsSFTPFileID, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

							try
							{
								sftpChannel.rm(arPath + "/" + file.getFilename());
								Logger.log("File Removed From SFTP: " + file.getFilename(), "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
							}
							catch (Exception e)
							{
								Logger.log("Error While File Remove From SFTP: " + file.getFilename(), "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, groupId);
							}

							try
							{
								lsSFTPFileID = getFileID(file.getFilename()) + String.valueOf(file.getAttrs().getMTime() * 1000L);
								
								Logger.log("lsSFTPFileID : " + lsSFTPFileID, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
							}
							catch (Exception e)
							{
								Logger.log("Error in getting File Id... ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, groupId);
							}
							break;
						}
					}
				}
				else
				{
					Logger.log("local folder :: " + localFile.getAbsolutePath() + " does not exist ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
				}

				sftpChannel.exit();
				sftpSession.disconnect();
				Logger.log("Log 7... ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
			}
			catch (JSchException e)
			{
				Logger.log("JSchException Exception.........  ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, "RGEX");
			}
			catch (Exception e)
			{
				Logger.log("Error in copyFileAndInsertDetails1()  ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, "RGEX");
			}
			finally
			{
				if (!sftpChannel.isClosed())
				{
					sftpChannel.disconnect();
					sftpChannel = null;
				}

				if (!channel.isClosed())
				{
					channel.disconnect();
					channel = null;
				}

				if (!sftpSession.isConnected())
				{
					sftpSession.disconnect();
					sftpSession = null;
				}
				else
				{
					sftpSession = null;
				}

			}
		}
		catch (Exception t)
		{
			Logger.log("Error in copyFileAndInsertDetails()  ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, "RGEX");
		}

		Logger.log("Log 8... " + lsSFTPFileID, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
		return lsSFTPFileID;
	}

	private int executeIFSCBulkData(ArrayList<String> values, String groupId)
	{
		int result = -1;
		try
		{
			result = repository.executeBatch(values, groupId);
			Logger.log("executeIFSCBulkData...." + result, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

		}
		catch (Throwable t)
		{
			Logger.log("Error in executeIFSCBulkData....", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.INFO, groupId);
		}

		return result;
	}

	public String getISTTime()
	{
		String lsTime = "";
		try
		{
			Date date = new Date();
			DateFormat formatter = new SimpleDateFormat("dd MMM yyyy HH:mm:ss z");
			formatter.setTimeZone(TimeZone.getTimeZone("IST"));
			lsTime = formatter.format(date).toString();
		}
		catch (Exception e)
		{
			Logger.log("Error in getTime....", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.INFO, groupId);
		}

		return lsTime;
	}

	public String getFileID(String arName)
	{
		return arName.replaceAll("\\.", "").replaceAll("\\s", "");
	}

	public boolean isDuplicateFile(String asFileName)
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selQry = new StringBuffer();
		ArrayList result = new ArrayList();
		boolean isFileExist = false;

		try
		{
			selQry.append("	SELECT 						");
			selQry.append("		File_ID	 				"); // 0
			selQry.append("	FROM						");
			selQry.append(" 	IFSC_BULK_DET 			");
			selQry.append(" WHERE 						");
			selQry.append(" 	upper(File_ID) = ? 		");

			params.add(asFileName.toUpperCase());
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
				if (result != null && result.size() > 0)
				{
					isFileExist = true;
				}
			}
			catch (Throwable t)
			{
				Logger.log("Error in isDuplicateFile ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
			}
		}
		catch (Exception t)
		{
			Logger.log("Error in get isDuplicateFile( ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selQry = null;
		}

		return isFileExist;

	}

	public int addReportData(ArrayList<String> reportData, String fileId)
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;

		try
		{
			insQry.append(" INSERT INTO IFSC_BULK_DET	  (");
			insQry.append("		FILE_ID,					");
			insQry.append("		UPLOAD_TYPE,				");
			insQry.append("		FILE_NAME,					");
			insQry.append("		STATUS,						");
			insQry.append("		PROCESSSTARTTIME,			");
			insQry.append("		CREATEDBY,					");
			insQry.append("		CREATEDDATE	) VALUES (		");
			insQry.append("		?, 		 					");
			insQry.append("		?, 		 					");
			insQry.append("		?, 		 					");
			insQry.append("		?, 		 					");
			insQry.append("		?, 		 					");
			insQry.append("		?, 		 					");
			insQry.append("		CURRENT_TIMESTAMP) 		 	");

			params.add(fileId.toUpperCase());
			paramTypes.add(0);
			params.add(reportData.get(3));
			paramTypes.add(0);
			params.add(reportData.get(1));
			paramTypes.add(0);
			params.add("PROCESSING");
			paramTypes.add(0);
			params.add(daemonStartTime);
			paramTypes.add(0);
			params.add(reportData.get(2));
			paramTypes.add(0);

			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, groupId);
				Logger.log("addReportData : " + insQry.toString() + "insertResult : " + insertResult, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in addReportData ...", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
				insertResult = -1;
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in addReportData ....", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		}
		finally
		{
			params = null;
			paramTypes = null;
			insQry = null;
		}
		return insertResult;
	}

	public int updateReportData(ArrayList<String> reportData, String fileId)
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int updateResult = -1;
		String remarks = reportData.get(5);

		remarks = remarks.replace("[", "");
		remarks = remarks.replace("]", "");
		remarks = remarks.replace(",", "~");

		try
		{
			insQry.append(" UPDATE 							");
			insQry.append("		IFSC_BULK_DET SET			");
			insQry.append("		STATUS = ?,					");
			insQry.append("		REMARK = ?,					");
			insQry.append("		PROCESSENDTIME = ?			");
			insQry.append("	WHERE upper(FILE_ID) = ?		");

			params.add(reportData.get(4));
			paramTypes.add(0);
			params.add(remarks);
			paramTypes.add(0);
			params.add(getISTTime());
			paramTypes.add(0);
			params.add(fileId.toUpperCase());
			paramTypes.add(0);

			try
			{
				Logger.log("updateReportData : " + insQry.toString(), "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
				updateResult = repository.executeQuery(insQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateReportData ...", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in updateReportData ....", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			params = null;
			paramTypes = null;
			insQry = null;
		}
		return updateResult;
	}
	
	/*public int updateImpsFlagData()
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int updateResult = -1;
		
		try
		{
			insQry.append(" UPDATE IFSCMASTER set IMPSFLAG = 'Y' where IMPSFLAG = 'N' AND bankname IN (Select DISTINCT BankName from IFSCMASTER WHERE IMPSFLAG = 'Y') 	");

			try
			{
				Logger.log("updateImpsFlagData : " + insQry.toString(), "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
				updateResult = repository.executeQuery(insQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateImpsFlagData ...", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		}
		catch (Exception t)
		{
			Logger.log("Error in updateImpsFlagData ....", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			params = null;
			paramTypes = null;
			insQry = null;
		}
		return updateResult;
	}*/

	public String insertIFSCData(ArrayList<String> fileDtls, String fileId, String type)
	{
		fileDtls.add(type);// 3
		// ArrayList<String> valiDateData = new ArrayList<String>();
		ArrayList<String> IFSCCODES = new ArrayList<String>();
		Map<String, String> tmpQueries = new HashMap<String, String>();
		ArrayList<String> errorDtls = new ArrayList<String>();
		ArrayList<String> finalInsQry = new ArrayList<String>();

		if (type.equalsIgnoreCase("SFTP"))
		{
			status = "A";
			tableName = "BANKBRANCH";
		}
		else
		{
			status = "U";
			tableName = "BANKBRANCH_MAINT";
		}

		String filepath = fileDtls.get(0) == null ? "" : fileDtls.get(0);
		String fileName = fileDtls.get(1) == null ? "" : fileDtls.get(1);
		String loginId = fileDtls.get(2) == null ? "" : fileDtls.get(2);
		String completePath = filepath + "/" + fileName;

		File upFile = new File(completePath);

		if (!type.equalsIgnoreCase("SFTP"))
			fileId = getFileID(fileName) + upFile.lastModified();

		Logger.log("completePath..." + completePath + "\n type :" + type + "upFile.exists().." + upFile.exists() + " \n FieId : " + fileId, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

		if (fileName.toLowerCase().contains(".csv") && upFile.exists())
		{
			try
			{
				addReportData(fileDtls, fileId);
			}
			catch (Exception e)
			{
				Logger.log("Error in Update insertFileData", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
			}

			try
			{
				execute(completePath);

				try
				{
					int updateReportData = -1;

					ArrayList<String> result = new ArrayList<String>();
					if ((insertCounter > 0 || updateCounter > 0) && failRecords == 0)
					{
						status = "SUCCESS";
						result.add("Out of total " + totalCounter + " records: " + insertCounter+" added, " + updateCounter + " updated, " + failRecords + " failed");
						errorData.add(result);
					}
					else if ((insertCounter > 0 || updateCounter > 0) && failRecords != 0)
					{
						status = "PARTIALY PROCESSED";
						result.add("Out of total " + totalCounter + " records: " + insertCounter+" added, " + updateCounter + " updated, " + failRecords + " failed");
						errorData.add(result);
					}
					else
						status = "FAIL";

					fileDtls.add(status);
					fileDtls.add(errorData.toString());

					updateReportData = updateReportData(fileDtls, fileId);
					
					//int impflagUpdated = updateImpsFlagData();
					
					renameFile(filepath,fileName);

					//Logger.log("Inside updateReportData .." + updateReportData + "\n status :" + status+"\n ImpsFlag result >>"+impflagUpdated, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
				}
				catch (Exception t)
				{
					Logger.log("Error in addReportData", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
				}

			}
			catch (Exception e)
			{
				Logger.log("Error in allinsQry...", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, groupId);
			}
		}

		return status;
	}

	public void execute(String fileName) throws Exception
	{
		setQueriesForPreparedStatement();

		Connection con = repository.setRepositoryConnection(groupId);

		psInsert = con.prepareStatement(insertSql);
		psIntermediateInsert = con.prepareStatement(insertIntermediateSql);
		psSoftDelIntermediateInsert = con.prepareStatement(insertIntermediateSoftDelSql);
		stmt = con.createStatement();
		errorData = new ArrayList<ArrayList<String>>();

		ifscCodes = getIFSCCodes(tableName);
		Logger.log("Existing codes fetched from " + tableName + " --> No of records:" + ifscCodes.size(), "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
		newIfscCodes = (HashMap<String, String>) ifscCodes.clone();

		ArrayList<ArrayList<String>> fileData = getIFSCDataFromFile(fileName);
		Logger.log("File read and data loaded in lists", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

		if (isFileValid)
		{
			//int markSoftDelete = markSoftDeleted();
			//Logger.log("No of records marked as soft deleted: " + markSoftDelete, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

			updateTable(fileData);

			if (insertCounter > 0)
			{
				psInsert.executeBatch();
				psInsert.clearBatch();
			}
			if (updateCounter > 0)
			{
				psIntermediateInsert.executeBatch();
				psIntermediateInsert.clearBatch();
			}
			Logger.log("New records inserted", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

			stmt.executeUpdate(lsUpdatesql);
			Logger.log("Existing records updated", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

			int removeSoftDelete = removeSoftDeleted();
			Logger.log("No of records for which soft delete flag removed: " + removeSoftDelete, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

			stmt.executeUpdate(ldDeleteIntermediateSql);
			Logger.log("Intermediate tables cleaned", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

			Logger.log("Total count: " + totalCounter +"\nInsert count: " + insertCounter+"\nUpdate count: " + updateCounter+"\nFailed count: " + failRecords, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

		}
		else
			Logger.log("Invalid File!!!", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);

		stmt.close();
		psInsert.close();
		psIntermediateInsert.close();
		psSoftDelIntermediateInsert.close();

		try{
			repository.closeRepositoryConnection(con);
		}
		catch(Throwable t)
		{
		}
	}

	public void setQueriesForPreparedStatement()
	{
		insertIntermediateSoftDelSql = "INSERT INTO BANKBRANCH_SOFTDEL_INTERM (IFSCCODE) VALUES (?)";
		ldDeleteIntermediateSql = "truncate table BANKBRANCH_INTERMEDIATE";
		ldDeleteIntermediateSoftDelSql = "truncate table BANKBRANCH_SOFTDEL_INTERM";

		updateTableQuery = "UPDATE " + tableName + " SET ISSOFTDLT = 'Y' WHERE IFSCCODE IN (SELECT M.IFSCCODE FROM BANKBRANCH_SOFTDEL_INTERM M)";
		
		updateQuryToRemoveSoftDelete = "UPDATE " + tableName + " SET ISSOFTDLT = 'N' WHERE ISSOFTDLT = 'Y' AND IFSCCODE IN (SELECT M.IFSCCODE FROM BANKBRANCH_SOFTDEL_INTERM M)";

		if(tableName.equalsIgnoreCase("BANKBRANCH"))
		{
			insertSql = "" +
				"INSERT INTO " + tableName + " (BANKID,IFSCCODE,BANKNAME,BRANCHNAME,BRANCHCODE,CITY,CITYCODE,BRANCHADDRESS,CREATEDBY,CREATEDDATE,ISACTIVE,STATE,STATECODE,COUNTRYCODE) " +
				"VALUES (?,?,?,?,?,?,?,?,?,CURRENT_TIMESTAMP,'Y',?,?,'IN') ";
			
			
			lsUpdatesql = "UPDATE " + tableName + " " +
					" SET (BANKID,IFSCCODE,BANKNAME,BRANCHNAME,BRANCHCODE,CITY,BRANCHADDRESS,updatedby,UPDATEDDATE,ISACTIVE,STATE) =  " +
					" (select d.INTER_BANKID,d.INTER_IFSCCODE,d.INTER_BANKNAME,d.INTER_BRANCHNAME,d.INTER_BRANCHCODE,d.INTER_CITY,d.INTER_BRANCHADDRESS,d.INTER_CREATEDBY,CURRENT_TIMESTAMP,d.INTER_ISACTIVE,d.INTER_STATE FROM BANKBRANCH_intermediate d WHERE IFSCCODE = d.INTER_IFSCCODE) " +
					" where exists(select inter_ifsccode FROM BANKBRANCH_intermediate d WHERE IFSCCODE = INTER_IFSCCODE) ";
		}
		else
		{
			/*insertSql = "" +
					"INSERT INTO " + tableName + " (BANKID,IFSCCODE,BANKNAME,BRANCH_NM,BRANCH_CD,CITY,ADDRESS,UPLOAD_TYPE,FILE_NAME,STATUS,CREATEDBY,CREATEDDATE,ISSOFTDLT,ISSAMEBANK,ISACTIVE,IMPSFLAG,CHECKSUM,IS_BANK_ACTIVE,IS_IMPS_FLAG_MODIFIED) " +
					"VALUES (?,?,?,?,?,?,?,?,?,?,?,CURRENT_TIMESTAMP,'N',?,'Y',?,?,?,?) ";
				
				
				lsUpdatesql = "UPDATE " + tableName + " " +
						" SET (BANKID, BANKNAME, BRANCH_NM, BRANCH_CD, CITY, ADDRESS, UPLOAD_TYPE, FILE_NAME, STATUS, ISSOFTDLT, UPDATEDBY, UPDATEDDATE, ISSAMEBANK, ISMODIFIED, CHECKSUM, IS_BANK_ACTIVE) =  " +
						" (select d.INTER_BANKID, d.INTER_BANKNAME, d.INTER_BANKBRANCH, d.INTER_BRANCH_CD, d.INTER_CITY, d.INTER_ADDRESS, d.INTER_UPLOAD_TYPE, d.INTER_FILE_NAME, " +
						" d.INTER_STATUS, d.INTER_ISSOFTDLT, 'SFTP', CURRENT_TIMESTAMP, d.INTER_ISSAMEBANK, 'Y', d.INTER_CHECKSUM, d.INTER_IS_BANK_ACTIVE, d.INTER_IS_IMPS_FLAG_MODIFIED FROM BANKBRANCH_intermediate d WHERE IFSCCODE = d.INTER_IFSCCODE AND CHECKSUM <> d.INTER_CHECKSUM) " +
						" where exists(select inter_ifsccode FROM BANKBRANCH_intermediate d WHERE IFSCCODE = INTER_IFSCCODE AND CHECKSUM <> d.INTER_CHECKSUM) ";*/
		}

		/*insertIntermediateSql = "" +
		"INSERT INTO " + tableName + " (INTER_BANKID,INTER_IFSCCODE,INTER_BANKNAME,INTER_BRANCHNAME,INTER_BRANCHCODE,INTER_CITY,INTER_CITYCODE,INTER_BRANCHADDRESS,INTER_CREATEDBY,INTER_CREATEDDATE,INTER_ISACTIVE,INTER_STATE,INTER_STATECODE) " +
				"VALUES (?,?,?,?,?,?,?,?,?,CURRENT_TIMESTAMP,'Y',?,?) ";*/

		insertIntermediateSql = "" +
		"INSERT INTO " + tableName + "_INTERMEDIATE (INTER_BANKID,INTER_IFSCCODE,INTER_BANKNAME,INTER_BRANCHNAME,INTER_BRANCHCODE,INTER_CITY,INTER_CITYCODE,INTER_BRANCHADDRESS,INTER_CREATEDBY,INTER_CREATEDDATE,INTER_ISACTIVE,INTER_STATE,INTER_STATECODE,INTER_COUNTRYCODE) " +
				"VALUES (?,?,?,?,?,?,?,?,?,CURRENT_TIMESTAMP,'Y',?,?,'IN') ";
	}

	public HashMap<String, String> getIFSCCodes(String tableName)
	{
		HashMap<String, String> IFSCData = new HashMap<String, String>();
		try
		{
			String selectRecordQry = "SELECT UPPER(IFSCCODE), ISSOFTDLT FROM " + tableName.toUpperCase();
			ResultSet rs = stmt.executeQuery(selectRecordQry);
			while (rs.next())
			{
				String lsIfsc = rs.getString(1);
				IFSCData.put(lsIfsc.trim(), rs.getString(2));
			}
			rs.close();
		}
		catch (Exception t)
		{
			Logger.log("Error in getIFSCCodes >> ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, groupId);
		}
		return IFSCData;
	}

	public ArrayList<ArrayList<String>> getIFSCDataFromFile(String filePath)
	{
		ArrayList<ArrayList<String>> records = new ArrayList<ArrayList<String>>();
		int rowCnt = 1;
		String line = "";
		boolean isValidFile = true;
		fileName = (new File(filePath)).getName();
		ifscCodesFromFile = new HashMap<String, String>();

		try (BufferedReader br = new BufferedReader(new FileReader(filePath)))
		{
			while ((line = br.readLine()) != null)
			{
				line = line.trim();
				if(line.length() <= 5)
					continue;
				
				String[] IFSCData = line.split("\\|", -1);
				String idi_IFSC_Code = "", idi_Bank_Code = "", idi_Rsvrd_Char = "", idi_Branch_Code = "", idi_Lng_Code = "", idi_State = "",
						idi_Trng_Flg = "", idi_Bank_Name = "", idi_Branch_name = "", idi_City_Name = "", idi_Addrs = "", isRowValid = "N";

				for(int i=0;i<IFSCData.length;i++)
				{
					IFSCData[i] = removeAllJunkCharacters(IFSCData[i]);
				}
				
				if (IFSCData.length >= 10)
				{
					idi_IFSC_Code = IFSCData[0] == null ? "" : IFSCData[0].trim().replaceAll("\"", "").replaceAll("'", "''").replaceAll(",", " ").toUpperCase();
					idi_Bank_Code = IFSCData[1] == null ? "" : IFSCData[1].trim().replaceAll("\"", "").replaceAll("'", "''").replaceAll(",", " ").toUpperCase();
					idi_Rsvrd_Char = IFSCData[2] == null ? "" : IFSCData[2].trim().replaceAll("\"", "").replaceAll("'", "''").replaceAll(",", " ");
					idi_Branch_Code = IFSCData[3] == null ? "" : IFSCData[3].trim().replaceAll("\"", "").replaceAll("'", "''").replaceAll(",", " ").toUpperCase();
					idi_Lng_Code = IFSCData[4] == null ? "" : IFSCData[4].trim().replaceAll("\"", "").replaceAll("'", "''").replaceAll(",", " ");
					idi_Trng_Flg = IFSCData[5] == null ? "" : IFSCData[5].trim().replaceAll("\"", "").replaceAll("'", "''").replaceAll(",", " ");
					idi_Bank_Name = IFSCData[6] == null ? "" : IFSCData[6].trim().replaceAll("\"", "").replaceAll("'", "''").replaceAll(",", " ");
					idi_Branch_name = IFSCData[7] == null ? "" : IFSCData[7].trim().replaceAll("\"", "").replaceAll("'", "''").replaceAll(",", " ");
					idi_City_Name = IFSCData[8] == null ? "" : IFSCData[8].trim().replaceAll("\"", "").replaceAll("'", "''").replaceAll(",", " ");
					idi_Addrs = IFSCData[9] == null ? "" : IFSCData[9].trim().replaceAll("\"", "").replaceAll("'", "''").replaceAll(",", " ");
					idi_State = IFSCData[14] == null ? "" : IFSCData[14].trim().replaceAll("\"", "").replaceAll("'", "''").replaceAll(",", " ");

					isRowValid = "Y";
				}
				
				if (rowCnt == 1)
				{
					if (!idi_IFSC_Code.equalsIgnoreCase("IDI_IFSC_CODE"))
						isValidFile = false;
					if (!idi_Bank_Code.equalsIgnoreCase("IDI_BANK_CODE"))
						isValidFile = false;
					if (!idi_Rsvrd_Char.equalsIgnoreCase("IDI_RSVRD_CHAR"))
						isValidFile = false;
					if (!idi_Branch_Code.equalsIgnoreCase("IDI_BRANCH_CODE"))
						isValidFile = false;
					if (!idi_Lng_Code.equalsIgnoreCase("IDI_LNG_CODE"))
						isValidFile = false;
					if (!idi_Trng_Flg.equalsIgnoreCase("IDI_TRNG_FLG"))
						isValidFile = false;
					if (!idi_Bank_Name.equalsIgnoreCase("IDI_BANK_NAME"))
						isValidFile = false;
					if (!idi_Branch_name.equalsIgnoreCase("IDI_BRANCH_NAME"))
						isValidFile = false;
					if (!idi_City_Name.equalsIgnoreCase("IDI_CITY_NAME"))
						isValidFile = false;
					if (!idi_Addrs.equalsIgnoreCase("IDI_ADDRS"))
						isValidFile = false;					
					if (!idi_State.equalsIgnoreCase("IDI_STATE"))
						isValidFile = false;

					if (isValidFile == false)
					{
						isFileValid = false;
						break;
					}
				}
				else
				{
					totalCounter++;
					
					ArrayList<String> ifscData = new ArrayList<String>();
					ifscData.add(idi_IFSC_Code);//0
					ifscData.add(idi_Bank_Code);//1
					ifscData.add(idi_Rsvrd_Char);//2
					ifscData.add(idi_Branch_Code);//3
					ifscData.add(idi_Lng_Code);//4
					ifscData.add(idi_Trng_Flg);//5
					ifscData.add(idi_Bank_Name);//6
					ifscData.add(idi_Branch_name);//7
					ifscData.add(idi_City_Name);//8
					ifscData.add(idi_Addrs);//9
					ifscData.add(String.valueOf(rowCnt));//10
					ifscData.add(isRowValid);//11
					ifscData.add(idi_State);//12
					
					/*ArrayList<String> ifscData = new ArrayList<String>();
					ifscData.add(idi_IFSC_Code);
					ifscData.add(idi_Bank_Code);
					ifscData.add(idi_Rsvrd_Char);
					ifscData.add(idi_Branch_Code);
					ifscData.add(idi_Lng_Code);
					ifscData.add(idi_Trng_Flg);
					ifscData.add(idi_Bank_Name);
					ifscData.add(idi_Branch_name);
					ifscData.add(idi_City_Name);
					ifscData.add(idi_Addrs);
					ifscData.add(String.valueOf(rowCnt));
					ifscData.add(isRowValid);*/

					ArrayList<String> errorDtls = checkAllIFSCValidations(ifscData);
					if (errorDtls != null && errorDtls.size() > 0)
					{
						errorData.add(errorDtls);
						failRecords++;
					}
					else
					{
						newIfscCodes.remove(idi_IFSC_Code);
						ifscCodesFromFile.put(idi_IFSC_Code, idi_IFSC_Code);
						records.add(ifscData);
					}
				}
				rowCnt++;
			}

		}
		catch (Exception e)
		{
			Logger.log("Error in Reading File!!!", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, groupId);
		}

		return records;
	}

	public int markSoftDeleted()
	{
		int count = 0;
		try
		{
			if (newIfscCodes.size() == 0)
				return count;

			stmt.executeUpdate(ldDeleteIntermediateSoftDelSql);

			Set<String> ifscCodes = newIfscCodes.keySet();

			boolean execute = true;
			for (String ifscCode : ifscCodes)
			{
				psSoftDelIntermediateInsert.setString(1, ifscCode);
				psSoftDelIntermediateInsert.addBatch();
				execute = true;

				if (count > 0 && count % 1000 == 0)
				{
					execute = false;
					psSoftDelIntermediateInsert.executeBatch();
					psSoftDelIntermediateInsert.clearBatch();
				}
				count++;
			}
			if (execute)
			{
				psSoftDelIntermediateInsert.executeBatch();
				psSoftDelIntermediateInsert.clearBatch();
			}

			stmt.executeUpdate(updateTableQuery);
			stmt.executeUpdate(ldDeleteIntermediateSoftDelSql);
		}
		catch (Exception e)
		{
			Logger.log("Error in markSoftDeleted() >> ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, groupId);
		}
		return count;
	}

	public int removeSoftDeleted()
	{
		int count = 0;
		try
		{
			if (ifscCodes.size() == 0)
				return count;
			stmt.executeUpdate(ldDeleteIntermediateSoftDelSql);

			Set<String> ifscCodesSet = ifscCodesFromFile.keySet();

			boolean execute = true;
			for (String ifscCode : ifscCodesSet)
			{
				psSoftDelIntermediateInsert.setString(1, ifscCode);
				psSoftDelIntermediateInsert.addBatch();
				execute = true;

				if (count > 0 && count % 1000 == 0)
				{
					execute = false;
					psSoftDelIntermediateInsert.executeBatch();
					psSoftDelIntermediateInsert.clearBatch();
				}
				count++;
			}
			if (execute)
			{
				psSoftDelIntermediateInsert.executeBatch();
				psSoftDelIntermediateInsert.clearBatch();
			}

			stmt.executeUpdate(updateQuryToRemoveSoftDelete);
			stmt.executeUpdate(ldDeleteIntermediateSoftDelSql);
		}
		catch (Exception e)
		{
			Logger.log("Error in removeSoftDeleted() >> ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, groupId);
		}
		return count;
	}

	/*public void updateTable(ArrayList<ArrayList<String>> fileData)
	{
		try
		{
			bankIMPSFlagData 		= new HashMap<String,String>();
			bankActiveFlagData 		= new HashMap<String,String>();
			bankImpsModifiedInfo 	= new HashMap<String,String>();
			
			stmt.executeUpdate(ldDeleteIntermediateSql);

			for (ArrayList<String> record : fileData)
			{
				String idi_IFSC_Code = "", idi_Bank_Code = "", idi_Rsvrd_Char = "", idi_Branch_Code = "", idi_Lng_Code = "",
						idi_Trng_Flg = "", idi_Bank_Name = "", idi_Branch_name = "", idi_City_Name = "", idi_Addrs = "", isRowValid = "N";
				int rowCnt = 0;
				String impsFlag = "N", isBankActive = "Y", isImpsFlagModified = "N";

				idi_IFSC_Code 	= record.get(0);
				idi_Bank_Code 	= record.get(1);
				idi_Rsvrd_Char 	= record.get(2);
				idi_Branch_Code = record.get(3);
				idi_Lng_Code 	= record.get(4);
				idi_Trng_Flg 	= record.get(5);
				idi_Bank_Name 	= record.get(6);
				idi_Branch_name = record.get(7);
				idi_City_Name 	= record.get(8);
				idi_Addrs 		= record.get(9);
				rowCnt 			= Integer.parseInt(record.get(10));
				isRowValid 		= record.get(11);
				
				try
				{
					if(bankIMPSFlagData.containsKey(idi_Bank_Name))
						impsFlag = bankIMPSFlagData.get(idi_Bank_Name);
					else
						impsFlag = checkBankIMPSFlag(idi_Bank_Name);
					
					bankIMPSFlagData.put(idi_Bank_Name, impsFlag);
				}
				catch (Exception e) 
				{
					impsFlag = "N";
				}
				
				try
				{
					if(bankActiveFlagData.containsKey(idi_Bank_Name))
						isBankActive = bankActiveFlagData.get(idi_Bank_Name);
					else
						isBankActive = checkBankActiveFlag(idi_Bank_Name);
					
					bankActiveFlagData.put(idi_Bank_Name, isBankActive);
				}
				catch (Exception e) 
				{
					isBankActive = "Y";
				}
				
				try
				{
					if(bankImpsModifiedInfo.containsKey(idi_Bank_Name))
						isImpsFlagModified = bankImpsModifiedInfo.get(idi_Bank_Name);
					else
						isImpsFlagModified = checkBankImpsFlagModified(idi_Bank_Name);
					
					bankImpsModifiedInfo.put(idi_Bank_Name, isImpsFlagModified);
				}
				catch (Exception e) 
				{
					isImpsFlagModified = "N";
				}

				String isSameBank = "N";

				if (idi_IFSC_Code.toUpperCase().startsWith("HDFC"))
					isSameBank = "Y";

				if (ifscCodes.get(idi_IFSC_Code) == null)
				{
					psInsert.setString(1, idi_Bank_Code);
					psInsert.setString(2, idi_IFSC_Code);
					psInsert.setString(3, idi_Bank_Name);
					psInsert.setString(4, idi_Branch_name);
					psInsert.setString(5, idi_Branch_Code);
					psInsert.setString(6, idi_City_Name);
					psInsert.setString(7, idi_Addrs);
					psInsert.setString(8, upload_type);
					psInsert.setString(9, fileName);
					psInsert.setString(10, status);
					psInsert.setString(11, addedBy);
					psInsert.setString(12, isSameBank);
					psInsert.setString(13, impsFlag);
					long checkSum = getCRC32Checksum((idi_Bank_Code + idi_Bank_Name + idi_Branch_name + idi_Branch_Code + idi_City_Name + idi_Addrs).getBytes());
					psInsert.setString(14, String.valueOf(checkSum));
					psInsert.setString(15, isBankActive);
					psInsert.setString(16, isImpsFlagModified);
					psInsert.addBatch();

					if (insertCounter > 0 && insertCounter % 1000 == 0)
					{
						psInsert.executeBatch();
						psInsert.clearBatch();
					}
					insertCounter++;
				}
				else
				{
					psIntermediateInsert.setString(1, idi_Bank_Code);
					psIntermediateInsert.setString(2, idi_IFSC_Code);
					psIntermediateInsert.setString(3, idi_Bank_Name);
					psIntermediateInsert.setString(4, idi_Branch_name);
					psIntermediateInsert.setString(5, idi_Branch_Code);
					psIntermediateInsert.setString(6, idi_City_Name);
					psIntermediateInsert.setString(7, idi_Addrs);
					psIntermediateInsert.setString(8, upload_type);
					psIntermediateInsert.setString(9, fileName);
					psIntermediateInsert.setString(10, status);
					psIntermediateInsert.setString(11, addedBy);
					psIntermediateInsert.setString(12, isSameBank);
					psIntermediateInsert.setString(13, impsFlag);
					long checkSum = getCRC32Checksum((idi_Bank_Code + idi_Bank_Name + idi_Branch_name + idi_Branch_Code + idi_City_Name + idi_Addrs).getBytes());
					psIntermediateInsert.setString(14, String.valueOf(checkSum));
					psIntermediateInsert.setString(15, isBankActive);
					psIntermediateInsert.setString(16, isImpsFlagModified);
					psIntermediateInsert.addBatch();

					if (updateCounter % 1000 == 0)
					{
						psIntermediateInsert.executeBatch();
						psIntermediateInsert.clearBatch();
					}
					updateCounter++;
				}
			}

		}
		catch (Exception e)
		{
			Logger.log("Error in updateTable() >> ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, groupId);
		}
	}*/
	
	public void updateTable(ArrayList<ArrayList<String>> fileData)
	{
		Logger.log("iN updateTable() >> fileData : "+fileData.size(), "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

		try
		{
			bankIMPSFlagData 		= new HashMap<String,String>();
			bankActiveFlagData 		= new HashMap<String,String>();
			bankImpsModifiedInfo 	= new HashMap<String,String>();
			int cnt = 0;
			
			stmt.executeUpdate(ldDeleteIntermediateSql);

			Logger.log("iN updateTable() after ldDeleteIntermediateSql>> :"+ldDeleteIntermediateSql, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

			for (ArrayList<String> record : fileData)
			{
				String idi_IFSC_Code = "", idi_Bank_Code = "", idi_Rsvrd_Char = "", idi_Branch_Code = "", idi_Lng_Code = "",
						idi_Trng_Flg = "", idi_Bank_Name = "", idi_Branch_name = "", idi_City_Name = "", idi_Addrs = "", isRowValid = "N", idi_stateCode = "";
				int rowCnt = 0;
				cnt++;
				String impsFlag = "N", isBankActive = "Y", isImpsFlagModified = "N";

				Logger.log("iN updateTable() in  lo0p cnt:"+cnt+" :: record :"+record, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

				idi_IFSC_Code 	= record.get(0);
				idi_Bank_Code 	= record.get(1);
				idi_Rsvrd_Char 	= record.get(2);
				idi_Branch_Code = record.get(3);
				idi_Lng_Code 	= record.get(4);
				idi_Trng_Flg 	= record.get(5);
				idi_Bank_Name 	= record.get(6);
				idi_Branch_name = record.get(7);
				idi_City_Name 	= record.get(8);
				idi_Addrs 		= record.get(9);
				rowCnt 			= Integer.parseInt(record.get(10));
				isRowValid 		= record.get(11);
				idi_stateCode	= record.get(12);

				Logger.log("iN updateTable() idi_stateCode : "+idi_stateCode, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");
				
				try
				{
					/*if(bankIMPSFlagData.containsKey(idi_Bank_Name))
						impsFlag = bankIMPSFlagData.get(idi_Bank_Name);
					else
						impsFlag = checkBankIMPSFlag(idi_Bank_Name);*/

						impsFlag = "N";
					
					bankIMPSFlagData.put(idi_Bank_Name, impsFlag);
				}
				catch (Exception e) 
				{
					impsFlag = "N";
				}
				Logger.log("iN updateTable() after imps check", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

				try
				{
					if(bankActiveFlagData.containsKey(idi_Bank_Name))
						isBankActive = bankActiveFlagData.get(idi_Bank_Name);
					else
						isBankActive = checkBankActiveFlag(idi_Bank_Name);
					
					bankActiveFlagData.put(idi_Bank_Name, isBankActive);
				}
				catch (Exception e) 
				{
					isBankActive = "Y";
				}
				
				try
				{
					/*if(bankImpsModifiedInfo.containsKey(idi_Bank_Name))
						isImpsFlagModified = bankImpsModifiedInfo.get(idi_Bank_Name);
					else
						isImpsFlagModified = checkBankImpsFlagModified(idi_Bank_Name);*/

					isImpsFlagModified = "N";
					
					bankImpsModifiedInfo.put(idi_Bank_Name, isImpsFlagModified);
				}
				catch (Exception e) 
				{
					isImpsFlagModified = "N";
				}

				String isSameBank = "N";

				if (idi_IFSC_Code.toUpperCase().startsWith("HDFC"))
					isSameBank = "Y";

				Logger.log("iN updateTable() for idi_IFSC_Code :"+idi_IFSC_Code +" ifscCodes.get(idi_IFSC_Code) : "+ifscCodes.get(idi_IFSC_Code), "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

				//Logger.log(" ifscCodes :"+ifscCodes, "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

				if (ifscCodes.get(idi_IFSC_Code) == null)
				{
					Logger.log("iN updateTable() in if", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

					psInsert.setString(1, idi_Bank_Code);
					psInsert.setString(2, idi_IFSC_Code);

					Logger.log("iN updateTable() in if 00 ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

					psInsert.setString(3, idi_Bank_Name);
					psInsert.setString(4, idi_Branch_name);

					Logger.log("iN updateTable() in if11", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

					psInsert.setString(5, idi_Branch_Code);
					psInsert.setString(6, idi_City_Name);

					Logger.log("iN updateTable() in if22", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

					psInsert.setString(7, idi_City_Name);
					psInsert.setString(8, idi_Addrs);

					Logger.log("iN updateTable() in if33", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

					psInsert.setString(9, addedBy);
					//psInsert.setString(10, status);

					Logger.log("iN updateTable() in if44", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

					psInsert.setString(10, idi_stateCode);
					psInsert.setString(11, idi_stateCode);

					Logger.log("iN updateTable() in if55", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

					//psInsert.setString(13, "IN");

					Logger.log("iN updateTable() in if66", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

					psInsert.addBatch();

					if (insertCounter > 0 && insertCounter % 1000 == 0)
					{
						psInsert.executeBatch();
						psInsert.clearBatch();
					}
					insertCounter++;
				}
				else
				{
					Logger.log("iN updateTable() in else", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, "HDFC");

					psIntermediateInsert.setString(1, idi_Bank_Code);
					psIntermediateInsert.setString(2, idi_IFSC_Code);
					psIntermediateInsert.setString(3, idi_Bank_Name);
					psIntermediateInsert.setString(4, idi_Branch_name);
					psIntermediateInsert.setString(5, idi_Branch_Code);
					psIntermediateInsert.setString(6, idi_City_Name);
					psIntermediateInsert.setString(7, idi_City_Name);
					psIntermediateInsert.setString(8, idi_Addrs);
					psIntermediateInsert.setString(9, addedBy);
					//psIntermediateInsert.setString(10, status);
					psIntermediateInsert.setString(10, idi_stateCode);
					psIntermediateInsert.setString(11, idi_stateCode);
					//psIntermediateInsert.setString(14, "IN");

					psIntermediateInsert.addBatch();

					if (updateCounter % 1000 == 0)
					{
						psIntermediateInsert.executeBatch();
						psIntermediateInsert.clearBatch();
					}
					updateCounter++;
				}
			}

		}
		catch (Exception e)
		{
			Logger.log("Error in updateTable() >> ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, "HDFC");
		}
	}

	 public ArrayList<String> checkAllIFSCValidations(ArrayList<String> ifscData)
		{
			ArrayList<String> errorData = new ArrayList<String>();

			if (ifscData.size() > 10)
			{
				if (!validateAlphaNumericWithoutSpace(ifscData.get(0), 11) || !validateIfsc(ifscData.get(0)))
					errorData.add("Invalid IFSC Code at Row Number : " + ifscData.get(10));

				if (!validateAlphaNumericWithoutSpace(ifscData.get(1), 4))
					errorData.add("Invalid Bank Code at Row Number : " + ifscData.get(10));

				if (!validateAlphaNumericWithoutSpace(ifscData.get(3), 20))
					errorData.add("Invalid Branch Code at Row Number : " + ifscData.get(10));

				if (!validateAlphaNumericWithoutSpace(ifscData.get(7), 100))
					errorData.add("Invalid Branch Name at Row Number : " + ifscData.get(10));

				if (!validateAlphaNumericWithoutSpace(ifscData.get(8), 100))
					errorData.add("Invalid City at Row Number : " + ifscData.get(10));

				if (!validateAlphaNumericWithoutSpace(ifscData.get(9), 300))
					errorData.add("Invalid Address at Row Number : " + ifscData.get(10));

				if (!validateAlphaNumericWithoutSpace(ifscData.get(6), 300))
					errorData.add("Invalid Bank Name at Row Number : " + ifscData.get(10));
			}

			return errorData;
		}
	
	 	public boolean validateAlphaNumericWithoutSpace(String value, int maxSize)
		{
			value = checkInputValue(value);
			value = value.trim();
			if (value.length() > maxSize)
			{
				return false;
			}
			if (value.equals(""))
			{
				return false;
			}
			return true;
		}

 	private static String checkInputValue(String value)
	{
		if (value == null || value.equals("null"))
			value = "";
		
		return value;
	}
 	
 	public static String removeAllJunkCharacters(String str)
	{
 		//str = str.replaceAll("'","''");
 		//str = str.replaceAll("[()?:!.,;/\\{}]+", " ");
 		str = str == null ? "" : str.trim();
 		str = str.replaceAll("[^\\-\\da-zA-Z0-9_ \\.,]", "");
		return str.trim();		
	}
 	
	public boolean validateAlphaWithSpace(String value, int maxSize)
	{
		value = value.trim();
		if (value.length() > maxSize)
		{
			return false;
		}
		if (value.equals(""))
		{
			return false;
		}
		String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.,- _";
		int strLen = value.length();
		char charArray[] = value.toCharArray();
		for (int i = 0; i < strLen; i++)
		{
			if ((validStr.indexOf(charArray[i])) == -1)
			{
				return false;
			}
		}
		validStr = null;
		return true;
	}

	public boolean validateAddress(String value, int maxSize)
	{
		value = value.trim();
		if (value.length() > maxSize)
		{
			return false;
		}
		if (value.equals(""))
		{
			return false;
		}
		String validStr = " 0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ.,- _";
		int strLen = value.length();
		char charArray[] = value.toCharArray();
		for (int i = 0; i < strLen; i++)
		{
			if ((validStr.indexOf(charArray[i])) == -1)
			{
				return false;
			}
		}
		validStr = null;
		return true;
	}

	public boolean validateIfsc(String value)
	{
		return value.matches("[A-Z|a-z]{4}[0][a-zA-Z0-9]{6}$");
	}

	public static long getCRC32Checksum(byte[] bytes)
	{
		Checksum crc32 = new CRC32();
		crc32.update(bytes, 0, bytes.length);
		long cksSum = crc32.getValue();
		return cksSum;
	}
	//for ui through File Upload
	public void insertFileUploadIFSCData(ArrayList<String> fileDtls, String fileId, String type)
	{
		insertIFSCData(fileDtls, fileId, type);
	}
	
	public void renameFile(String path,String fileName)
	{
		try
		{
			File file = new File(path+"/"+fileName);
			File rename = new File(path+"/"+fileName+"_Done");
			boolean renameFlag = file.renameTo(rename);
			
			if(renameFlag)
				Logger.log("File Rename Done on server >> ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", null, Logger.INFO, groupId);
				
		}
		catch (Exception e) 
		{
			Logger.log("Error in renameFile >> ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, groupId);
		}
	}
	
	
	public String checkBankActiveFlag(String bankName)
	{
		try
		{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			ArrayList<String[]> resultData  = new ArrayList<String[]>();

			StringBuffer selectRecordQry = new StringBuffer("SELECT ISACTIVE FROM bank WHERE upper(BankName) = ?");

			params.add(bankName.toUpperCase());
			paramTypes.add(0);
			
			try
			{
				resultData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);	
				
				if(resultData != null && resultData.size() > 0)
				{	
					return "N";
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in checkBankActiveFlag ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", t, Logger.CRITICAL, "HDFC");
				resultData = null;
			}
			finally
			{
				params          = null;
				paramTypes      = null;
				resultData      = null;
				selectRecordQry = null;
			}
		}
		catch (Exception e) 
		{
			Logger.log("Error in checkBankActiveFlag ", "ReadSFTPIFSCBulkDaemon.java", "ReadSFTPIFSCBulkDaemon", e, Logger.CRITICAL, "HDFC");
		}
		
		return "Y";
	}
	
}
