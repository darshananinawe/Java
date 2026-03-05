/*
 * @(#)Logger.java	01-Jan-2019
 *
 * Copyright 2012. All Rights Reserved.
 *
 * This software is the proprietary information of Avenues*******.
 * Use is subject to license terms.
 *
 */

package com.api.remitGuru.component.util;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Properties;

import javax.mail.Message;
import javax.mail.SendFailedException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.naming.InitialContext;
import javax.sql.DataSource;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
 * @author  *******
 */
public class Logger {
	public Logger() {
	}
    /**
     * These fields denote the level/severity of message
     * Depending on these levels these logs can be turned off 
     */
    
    public final static String INFO      = "INFO";
    public final static String SQL   	 = "SQL";
    public final static String DEBUG     = "DEBUG";
    public final static String WARNING   = "WARNING";
    public final static String ERROR     = "ERROR";
    public final static String CRITICAL  = "CRITICAL";
    public final static String CONF  	 = "CONF";
    
    public static String logGroupId 	= "";
    
    //protected static String filename;
    protected static PrintWriter write;
    //protected static String path = EnvProperties.getValue("LOGPATH");
    protected static double fileSizeLimit = EnvProperties.getValue("LOGFILESIZELIMIT") == null ? 0 : Double.parseDouble(EnvProperties.getValue("LOGFILESIZELIMIT"));
    
    protected static HashMap<String,String>groupLogMap = new HashMap<String, String>();
        
    static 
    {
    	try {
	    	System.out.println("inside Logger static initilzer");
	    	groupLogMap.put("Default", EnvProperties.getValue("LOGPATH"));
	    	System.out.println("Default Log Path Loaded : " + EnvProperties.getValue("LOGPATH"));
    	
	    	String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
	    	System.out.println("\nactiveGroupIds : " + activeGroupIds);
	    	if(!activeGroupIds.equals(""))
	    	{
	    		String [] activeGroupIdsArr = activeGroupIds.split(",");	    		
	    		
				for(int i=1 ; i < activeGroupIdsArr.length; i++)
				{
					try {
						String grpId = (String)activeGroupIdsArr[i];
						String lpath = EnvProperties.getValue("LOGPATH",(String)activeGroupIdsArr[i]);
						groupLogMap.put(grpId, lpath);
						System.out.println("Logger Path Defined for GroupId : "+grpId+" :path: "+lpath);
					}
					catch(Exception e) {
						System.out.println("Error in Loading Logger Path for GroupId : "+ (String)activeGroupIdsArr[i]);
					}
				}
				System.out.println("************ Logger Path Loaded SUCCESSFULL ************\n\n");				
	    	}
	    	else
	    	{
	    		System.out.println("Logger Path Defined : No active groupId found");
	    	}
    	}
		catch (Exception e) {
			System.out.println("******************Error In Loading Logger Path**************" + e.getMessage());
		}
    }
    
	public static synchronized void checkFileSize(String filename, String path)
	{
		String strFileNameWithoutExtn = null;
		String strExistingFileName = null;		
		File logFile = new File(path+filename);

		try
		{
			if(logFile.exists() || logFile.isFile())
			{
				double fileSize = logFile.length();	            
				double dataFileSizeInMB = fileSize / 1048576L;

				if(dataFileSizeInMB > fileSizeLimit)
				{
					strFileNameWithoutExtn = filename.substring(0,filename.length()-4); 
					
					for(int i=1;i < 1000;i++)
					{
						strExistingFileName = strFileNameWithoutExtn+"_"+i+".txt";
						File existingFileCheck = new File(path+strExistingFileName);
						if (!existingFileCheck.exists() || !existingFileCheck.isFile())
						{
							logFile.renameTo(new File(path+strExistingFileName));							
							break;
						}	            			
					}				
				}
			}
		}
		catch(Exception ex)
		{
			System.out.println("Error in Logger:checkFileSize " + ex);
		}
		finally
		{
			strFileNameWithoutExtn = null;
			strExistingFileName = null;		
			logFile = null;
		}
	}
	
    public static synchronized void open(String filename, String grpId) {
        try {
        	String path = "";
        	
        	if(grpId != null  && !grpId.equals(""))
        		path = groupLogMap.get(grpId) == null ? groupLogMap.get("Default") : groupLogMap.get(grpId);
        	else
        		path = groupLogMap.get("Default");
        			
        	File theDir = new File(path);
	    	if (!theDir.exists()){
	    	    theDir.mkdirs();
	    	}
	    	
            Calendar calendar = new GregorianCalendar();
            filename = filename + calendar.get(Calendar.DATE) + "-" + (calendar.get(Calendar.MONTH)+1) +"-" + (calendar.get(Calendar.YEAR))+".txt";
            
            if(fileSizeLimit > 0)
				checkFileSize(filename, path);
            
            write = new PrintWriter(new FileWriter(path+filename,true));
            calendar = null;
        }
        catch(Exception ioe){
        	System.out.println("Error in Logger:open method " + ioe);
        }
    }
    
    public static synchronized void log(String text, String callerFileName, String logFileName, Throwable t, String msgLevel, String groupId) {
    	
    	String requestGroupID = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
    	
    	if(null == requestGroupID  || requestGroupID.equals(""))
		{
			//System.out.println("[LOGGER] >> " + callerFileName + " >> " + logFileName + " >> " + groupId + " >> " + text);
			CurrentThreadRequest.set(attributes -> {
				attributes.put(RequestAttributeTypes.GROUPID, groupId);
			});
		}
    	
    	//logGroupId = groupId;
    	log(text, callerFileName, logFileName, t, msgLevel);
    }
    
    public static synchronized void log(String text, String callerFileName, String logFileName, Throwable t, String msgLevel) 
    {
		if((Constants.enabledLogs).indexOf("ALL") != -1 || (Constants.enabledLogs).indexOf(msgLevel) != -1){
			
			String requestULID = CurrentThreadRequest.get().get(RequestAttributeTypes.ULID);
			String requestUserID = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);
			String requestGroupID = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
			String webName = CurrentThreadRequest.get().get(RequestAttributeTypes.WEBNAME);
					
			requestULID = requestULID.contentEquals("") ? "0" : requestULID;
			requestUserID = requestUserID.contentEquals("") ? "0" : requestUserID;
			
			//String logText = msgLevel + " [" + new java.util.Date() + " # " + new java.util.Date().getTime() + "] Occured at: " + callerFileName + " gId: " + requestGroupID + " uId: " + requestUserID + " sId: " + requestULID + "\n";
			java.text.DateFormat dateFormat = new SimpleDateFormat("dd MMM yy HH:mm:ss:SSSS");
			java.util.Date date = new java.util.Date();
			
			try {
				/*if(text.toLowerCase().contains("password") || text.toLowerCase().contains("firstname") || text.toLowerCase().contains("middlename") || text.toLowerCase().contains("lastname")
						|| text.toLowerCase().contains("emailid") || text.toLowerCase().contains("mobile") || text.toLowerCase().contains("dob") || text.toLowerCase().contains("ssn")
						|| text.toLowerCase().contains("nin") || text.toLowerCase().contains("sin") || text.toLowerCase().contains("passportno") || text.toLowerCase().contains("address")
						|| text.toLowerCase().contains("accholdername") || text.toLowerCase().contains("accnumber") || text.toLowerCase().contains("accountno") || text.toLowerCase().contains("mpin"))
					text = "CONFIDENTIAL " + text.replaceAll("(\\w{1})(\\w{1})", "$1*");*/
				
				if(text.length()>5000 && (!(logFileName.startsWith("xssError") || logFileName.startsWith("pageErrorTracker") || logFileName.startsWith("EODDaemon") )))
				{
					if(!(msgLevel.equals(ERROR) || msgLevel.equals(CRITICAL)))
						text=text.substring(0,4999) + "...";
				}
				
				if(!(logFileName.startsWith("xssError") || logFileName.startsWith("pageErrorTracker")))
				{
					// MASK pii INFO IN LOGS
					text = PiiMasker.maskPiiInLog(text);
				}
				
			}catch(Exception e) {
				System.out.println("ERROR in masking logs : " + e);
			}
			
			
			//-------------------
			String logLineNo = "";
			StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
		    // Index 0 is getStackTrace(), index 1 is logWithLineNumber(), index 2 is the caller
			
			for (StackTraceElement element : stackTraceElements) {
				if(!(element.toString().contains("java.lang.Thread.getStackTrace") || element.toString().contains("util.Logger")))
				{
					logLineNo = "[" + element.getFileName() +":" +  element.getLineNumber()+ "] ";
					break;
				}
	        }
			
		    //if (stackTraceElements.length > 3) {
		    //	StackTraceElement caller = stackTraceElements[3];
		    //	logLineNo = "[" + caller.getFileName() +":" +  caller.getLineNumber()+ "] ";
		    //}     
			//-------------------
			
			String logText = dateFormat.format(date) + " " + msgLevel + " (" + requestGroupID + "-" + requestUserID + "-"+ requestULID + "-" + (Thread.currentThread().getName() +"-"+ Thread.currentThread().getId()).replace("default task-", "") + "-" + webName + ") [" + callerFileName + "] " + logLineNo + text.replaceAll("\n", "\n\t\t");  
			String jsonText = "{\"dt\":\""+ dateFormat.format(date) +" # " + new java.util.Date().getTime() +"\"," + "\"type\":\"" +msgLevel+"\"," + "\"gid:\":\""+requestGroupID+"\"," +  "\"token\":\"\"," + "\"sid\":\""+requestULID+"\"," +  "\"ip\":\"\"," + "\"uid\":\""+requestUserID+"\"," +  "\"tid\":\"" + (Thread.currentThread().getName() +"-"+ Thread.currentThread().getId()).replace("default task-", "") + "\"," + "\"fid\":\""+logFileName+"\","  + "\"src\":\""+callerFileName+"\","  + "\"webname\":\"" + webName + "\"," + "\"dtl\":\""+text.replaceAll("\n", "          ").replaceAll("\"", "&quot;")+"\"" + "}";

			
			//TODO  REMOVE before Live
        	String commonLogFlag = EnvProperties.getPropertyValue("COMMON_LOG");
    		String commonLogFile = EnvProperties.getPropertyValue("COMMON_LOG_FILE") == null ? ",TEXT," : EnvProperties.getPropertyValue("COMMON_LOG_FILE") ;
    		
    		if(null != commonLogFile && commonLogFile.indexOf(",SEPARATE_OFF,") == -1)
			{
	        	try
	            {
		            Logger.open(logFileName, requestGroupID);
		            write.println(logText);
		            //System.out.println(logText);
		            //write.println(text);
		            if(msgLevel.equals(ERROR) || msgLevel.equals(CRITICAL)) {
		                write.println("\t\t The Exception is \t" +  t);
		            } 
		            //write.println("=============================================================================");
		            write.flush();
	            }
	            finally
	            {
	                Logger.close();
	            }
			}
        	
        	if(null != commonLogFlag && commonLogFlag.equals("TRUE"))
	        {
        		//String commonLogFile = EnvProperties.getPropertyValue("COMMON_LOG_FILE") == null ? ",TEXT," : EnvProperties.getPropertyValue("COMMON_LOG_FILE") ;
        		
        		if(null != commonLogFile && commonLogFile.indexOf(",TEXT,") > -1)
        		{
		        	try
		            {
		            	Logger.open("common_log", requestGroupID);            	
						write.println(logText);
						
						//write.println(text);
						if(msgLevel.equals(ERROR) || msgLevel.equals(CRITICAL)) {
							write.println("\t\t The Exception is \t" +  t);
							//System.out.println(logText.replaceAll("\n", "\t")  + "\t\t The Exception is \t" +  t); //Uncomment for syslog
			            }
						else
						{
							//System.out.println(logText.replaceAll("\n", "\t"));  //Uncomment for syslog
						}
						
						//write.println("=============================================================================");
						write.flush();
		            }
		            finally
		            {
						Logger.close();            	
		            }
        		}
	        	
        		if(null != commonLogFile && commonLogFile.indexOf(",JSON,") > -1)
        		{
		        	try
		            {
		            	Logger.open("common_json", requestGroupID);
		            	
		            	if(msgLevel.equals(ERROR) || msgLevel.equals(CRITICAL)) {
		            		
		            		jsonText = jsonText.substring(0, jsonText.length()-1);
		            		jsonText = jsonText +  ", \"ex\":\""+t+"\"" + "}"; 
		            		
		            		write.println(jsonText);
		            	}
		            	else
		            		write.println(jsonText);
		            	
		            	//System.out.println(jsonText); //commented 01-2023
		            	
		            	//write.println("{\"dt\":\""+new java.util.Date() +" # " + new java.util.Date().getTime() +"\"," + "\"type\":\"" +msgLevel+"\"," + "\"gid:\":\""+requestGroupID+"\"," +  "\"token\":\"\"," + "\"sid\":\""+requestULID+"\"," +  "\"ip\":\"\"," + "\"uid\":\""+requestUserID+"\"," +  "\"tid\":\"\"," + "\"src\":\""+callerFileName+"\"," +  "\"ex\":\""+t+"\"," + "\"dtl\":\""+text+"\"" + "}");
						write.flush();
		            }
		        	catch(Throwable t1)
		        	{
		        		System.out.println("ERROR in Logging : " + t1);
		        	}
		            finally
		            {
						Logger.close();            	
		            }
        		}
        		
        		if(null != commonLogFile && commonLogFile.indexOf(",SYSOUT_TEXT,") > -1)
        		{
		        	try
		            {
		            	System.out.println(logText);
		            }
		        	catch(Throwable t1)
		        	{
		        		System.out.println("ERROR in Logging : " + t1);
		        	}
		            finally
		            {
						Logger.close();            	
		            }
        		}
        		
        		if(null != commonLogFile && commonLogFile.indexOf(",SYSOUT_JSON,") > -1)
        		{
		        	try
		            {
		            	if(msgLevel.equals(ERROR) || msgLevel.equals(CRITICAL)) {
		            		
		            		jsonText = jsonText.substring(0, jsonText.length()-1);
		            		jsonText = jsonText +  ", \"ex\":\""+t+"\"" + "}"; 
		            	}
		            	
		            	System.out.println(jsonText);
		            	
		            	//write.println("{\"dt\":\""+new java.util.Date() +" # " + new java.util.Date().getTime() +"\"," + "\"type\":\"" +msgLevel+"\"," + "\"gid:\":\""+requestGroupID+"\"," +  "\"token\":\"\"," + "\"sid\":\""+requestULID+"\"," +  "\"ip\":\"\"," + "\"uid\":\""+requestUserID+"\"," +  "\"tid\":\"\"," + "\"src\":\""+callerFileName+"\"," +  "\"ex\":\""+t+"\"," + "\"dtl\":\""+text+"\"" + "}");
						
		            }
		        	catch(Throwable t1)
		        	{
		        		System.out.println("ERROR in Logging : " + t1);
		        	}
		            finally
		            {
						Logger.close();            	
		            }
        		}
	        }
        	//TODO
            
            if(msgLevel.equals(ERROR) || msgLevel.equals(CRITICAL)) {
            	try
	            {
	            	if(logFileName.endsWith("_Scan"))
	            		Logger.open("error_Scan", requestGroupID);
	            	else
	            		Logger.open("error", requestGroupID);
	            	
					write.println(logText);
					//write.println(text);
					write.println("\t\t The Exception is \t" +  t);
					//write.println("=============================================================================");
					write.flush();
	            }
	            finally
	            {
					Logger.close();            	
	            }         	
            	
			}
            
            //===
            if(msgLevel.equals(ERROR) || msgLevel.equals(CRITICAL)) {
            	String detailedLogFlag = EnvProperties.getPropertyValue("DETAILED_LOG") == null ? "" : EnvProperties.getPropertyValue("DETAILED_LOG");
			
				if(detailedLogFlag.equals("TRUE"))
				{
					try
		            {
						Logger.open("error_detailed", requestGroupID);
						write.println(logText);
						//write.println(text);
						write.println("\t\t The Exception is \t" +  t);					
						
						if(t != null)
						{
							StringWriter sw = new StringWriter();
							PrintWriter pw = new PrintWriter(sw);
							t.printStackTrace(pw);
							
							write.println("\n\t\t Stack Trace \t" +  sw);
						
							try {
								sw.close();
							} catch (IOException e) {
								System.out.println("Error in writing Log file " + e.getMessage());
							}
							pw.close();					
						}
						
						//write.println("=============================================================================");
						write.flush();
		            }
					finally
		            {
						Logger.close();            	
		            }
				}		
            }
			
            if(msgLevel.equals(ERROR) || msgLevel.equals(CRITICAL)) {
            	String logMailFlag = EnvProperties.getPropertyValue("LOG_MAIL") == null ? "" : EnvProperties.getPropertyValue("LOG_MAIL");
            	String logDBFlag = EnvProperties.getPropertyValue("LOG_DB") == null ? "" : EnvProperties.getPropertyValue("LOG_DB");
            	
				if(logMailFlag.equals("TRUE") || logDBFlag.equals("TRUE"))
				{
					String emailBody = "";
					emailBody = (logText);
					emailBody = emailBody + (text);
					emailBody = emailBody + (" The Exception is \t" +  t);
					
					if(t != null)
					{
						StringWriter sw = new StringWriter();
						PrintWriter pw = new PrintWriter(sw);
						t.printStackTrace(pw);	
						emailBody = emailBody + ("\n Stack Trace \t" +  sw);
						try {
							sw.close();
						} catch (IOException e) {
							System.out.println("Error in writing log file " + e.getMessage());
						}
						pw.close();
					}
					
					emailBody = emailBody + ("=============================================================================");
					
					try {
						if(logMailFlag.equals("TRUE"))
							errorMailSend("alert@remit.in", "alert@remit.in", "", "", "Error - Syetem Error", "System Error : \n\n" + emailBody + "\n\n", "", "RG");
						if(logDBFlag.equals("TRUE"))
							logErrorInDB(""+ t, "System Error : \n\n" + emailBody + "\n\n");
					} catch (Exception e) {
						System.out.println("Error in loading file " + e.getMessage());
					}
				}
			}
			//==================
        }
    }

    public static synchronized void close(){
    	if(write != null)
    		write.close();
    	
        write=null;
    }
    
    public static void logErrorInDB(String logType, String logText)
    {
    	Connection connLog	= null;
    	PreparedStatement pstmtLog = null;
    	int rs 				= -1;
    	
    	RGUtil	 ru = new RGUtil();
    	SQLRepository repository = ru.getLogErrorInDBObject();
    	
    	if(repository != null)
    	{
    		try 
	    	{
    			rs = repository.logErrorInDB(logType, logText, "RG");
	    	}
	    	catch(Throwable sqle)
	    	{
	    		System.out.println("Error in ResultSet :" + sqle);
	    		rs = -1;
	    	}
    	}
    	else
	    {
	    	try 
	    	{
	    		
	    		InitialContext ictx = null;
				java.util.Hashtable props = new java.util.Hashtable();

				String strConnectionFactory		= EnvProperties.getValue("EJBCONTEXTFACTORY"); //"org.jnp.interfaces.NamingContextFactory"; //
				props.put("java.naming.factory.initial", strConnectionFactory);
				String strProviderUrl			= EnvProperties.getValue("EJBPROVIDERURL"); //"jnp://{IP}:1099"; //
				props.put("java.naming.provider.url", strProviderUrl);					
				String strDs					= EnvProperties.getValue("DATASOURCE"); //"remitGuruDS"; //

				//ictx 		= new InitialContext(props);
				ictx 		= new InitialContext();
				DataSource dataSource 	= (DataSource) ictx.lookup(strDs);
				
				
				
	    		/*InitialContext ictx 		= null;
	    		java.util.Hashtable props 	= new java.util.Hashtable();
	    		ictx 						= new InitialContext(props);
	    		DataSource dataSource 		= (DataSource) ictx.lookup(EnvProperties.getValue("DATASOURCE"));*/
	    		connLog 					= dataSource.getConnection();
	    		
	    		//System.out.println("Got jdbc conn...."+connLog);
	    		
	    		pstmtLog 		= connLog.prepareStatement("INSERT INTO ErrorLog (logType, logText, server) values(? , ?, ?)");
	    		pstmtLog.setString(1, logType);
	    		pstmtLog.setString(2, logText);  
	    		pstmtLog.setString(3, "APP");  
	    		
	    		try
	    		{	
	    			rs	 = pstmtLog.executeUpdate();
	    			System.out.println("ResultSet :" + rs);
	    		}
	    		catch(Throwable t)
	    		{
	    			System.out.println("Error in ResultSet :" + t);
	    		}
	    	}
	    	catch(Throwable sqle)
	    	{
	    		rs = -1;
	    	}
	    	finally
			{
				try 
				{
					if(pstmtLog != null) pstmtLog.close();
					if(connLog != null) connLog.close();		
				}
				catch (Throwable sqle) 
				{
					System.out.println("Error in setRepositoryConnection :" + sqle);
				}
			}
	    }
    	
    	System.out.println("Final ResultSet :" + rs);  
    }
    
    public static void errorMailSend(String to, String from, String reply, String cc, String subject, String matter, String mailId, String groupId)
    {
    	System.out.println("inside simpleMailSend()");
    	    	
    	String resultMail = "false";
    	
    	if((to != null) && !(to.equals("")))
    	{
			System.out.println("Without Authentication resultMail : "+resultMail + " mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc);

			String host = EnvProperties.getValue("MAILERHOST");
			String port = EnvProperties.getValue("MAILERPORT");
			System.out.println("inside errorMailSend() host : " +host+" port : "+port);
			
			try
			{
				Properties properties = System.getProperties();
				properties.put("mail.smtp.host",host);
				properties.put("mail.smtp.port",port);
				properties.put("mail.smtp.auth","false"); 
				Session s = Session.getInstance(properties,null);
				MimeMessage message = new MimeMessage(s);
				InternetAddress[] toAddresses, ccAddress;
				message.setFrom(new InternetAddress(from));
				toAddresses = InternetAddress.parse(to);

				if(reply != null && !reply.equals(""))
					message.setReplyTo(new InternetAddress[]{new InternetAddress(reply)});
				
				message.setRecipients(Message.RecipientType.TO, toAddresses);
				
				String username = "" ,param1 = "",param2 = "";
				try
				{
					String MAIL_AUTHENTICATIONS =  EnvProperties.getValue("MAIL_AUTHENTICATIONS",groupId); ; //  user~passwd
					
					String mailFromName =  EnvProperties.getValue("MAIL_FROM_NAME",groupId) == null ?  "" :  EnvProperties.getValue("MAIL_FROM_NAME",groupId); //  user~passwd
		
					if(MAIL_AUTHENTICATIONS != null && !MAIL_AUTHENTICATIONS.equals(""))
					{
						String mailAuthArr [] = MAIL_AUTHENTICATIONS.split("\\|");
						
						if( mailAuthArr.length > 0 )
						{
							for(String temp : mailAuthArr)
							{
								String tempArr [] = temp.split("~"); 
		
								if(tempArr != null && tempArr.length > 0 )
								{
									username = tempArr[0];
		
									if(from.equalsIgnoreCase(username) && tempArr.length > 1)
									{
										param1 = tempArr[1];
										param2 = tempArr[2];	
										break;
									}
								}
							}
						}
					}
				}
				catch(Exception e)
				{
					param2 = "";
					username = "";
					param1 = "";
					Logger.log("Error in retrieving email id or password", "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
				}
				
				Transport tr = s.getTransport("smtp");
				tr.connect(host, param1, param2);
				
				if(cc != null && !cc.equals(""))
				{
					ccAddress = InternetAddress.parse(cc);
					message.addRecipients(Message.RecipientType.CC, ccAddress);
				}
				
				message.setSubject(subject);
				message.setText(matter);
				message.saveChanges() ;
				Transport.send(message);
				resultMail = "true";
			}
			catch (SendFailedException e)
			{
				resultMail="false";
				System.out.println("errorMailSend SendFailedException ==== "+e+ " SendFailedException to : " + to + " from : "+from + " cc : "+cc);
			}
			catch (Exception e)
			{
				resultMail = "false";
				System.out.println("errorMailSend Exception === "+e+ " to : " + to + " from : "+from + " cc : "+cc);
			}
			catch(Throwable t)
			{
				resultMail = "false";
				System.out.println("errorMailSend Throwable === "+t+ " to : " + to + " from : "+from + " cc : "+cc);
			}
    	}
    	else
    	{
    		resultMail = "false";
    	}

    }
    
    public static String getLogGroupId() {
		return logGroupId;
	}

	public static void setLogGroupId(String logGroupId) {
		Logger.logGroupId = logGroupId;
	}	
	
	public static int logEvent(String groupId, String userId, String nickName, String rgtn, String uniqueId, String eventType, String eventRemark)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult = -1;
		String reqULID = CurrentThreadRequest.get().get(RequestAttributeTypes.ULID);
		String reqUserID = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);
		String reqGroupID = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
		
		reqULID = reqULID.contentEquals("") ? "0" : reqULID;
		reqUserID = reqUserID.contentEquals("") ? "0" : reqUserID;
		
		try
		{
			SQLRepository repository = new RGUtil().getRepositoryObject();
			
			insQry.append(" INSERT INTO ActivityTracker (		");
			insQry.append("		groupId,						");
			insQry.append("		userId,							");
			insQry.append("		nickName,						");
			insQry.append("		rgtn,							");
			insQry.append("		eventType,						");
			insQry.append("		eventRemark,					");
			insQry.append("		threadId,						");
			insQry.append("		uniqueId,						");
			insQry.append("		createdBy,						");
			insQry.append("		createdUlid,					");
			insQry.append("		eventDate_tz ) VALUES (			");
			insQry.append("	 ? , ? , ? , ? , ? ,?, ?, ?, ?, ?,	");
			
			if("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
				insQry.append(" GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? ) 	");
			} else {
				insQry.append(SQLRepository.getCurrentDatetime(groupId) + " )");
			}
			
			
			params.add(groupId.toUpperCase());//groupId
			paramTypes.add(0);
			params.add(userId);//userId
			paramTypes.add(0);
			params.add(nickName.toUpperCase());//nickName
			paramTypes.add(0);
			params.add(rgtn);//rgtn
			paramTypes.add(0);
			params.add(eventType);//eventType
			paramTypes.add(0);
			params.add(eventRemark);//eventRemark
			paramTypes.add(0);
			params.add(reqGroupID + "-" + reqUserID + "-"+ reqULID + "-" + (Thread.currentThread().getName() +"-"+ Thread.currentThread().getId()).replace("default task-", ""));//threadId
			paramTypes.add(0);
			params.add(uniqueId);//uniqueId
			paramTypes.add(0);
			params.add(reqUserID);//createdBy
			paramTypes.add(0);
			params.add(reqULID);//createdUlid
			paramTypes.add(0);
			
			if("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
				String timeZone_tz = "India Standard Time";
				if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
					timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
				
				params.add(timeZone_tz);
				paramTypes.add(0);
			}
			
			insertResult = repository.executeQuery(insQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in logEvent", "Logger.java", "Logger", t, Logger.CRITICAL, reqGroupID);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		
		return insertResult;
	}
	
    //public static void main(String[] args) {  }
	
}
