package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Method;
import java.util.ArrayList;

import org.apache.commons.io.FileUtils;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class EventHandler {
	
	private  String eventName = null;
	private  String groupId = null;
	private  String userId = null;
	private  String loginId = null;
	private  String rgtn = null;
	private  String sendAccountId = null;
	private  String recvNickName = null;
	private  String sendPass = null;
	private  String referralId = null;
	private  String subject = null;
	private  String error = null;	
	private  String rpId = null;	
	private  String strId = null;	
	private  String mailBody = null;
	private  String mailBody2 = null;
	private  String eOTP_Result = null;
	private  String attachmentFilePath = null;
	ArrayList<String[]> mailerData = new ArrayList<String[]>();
	private String msgText = null;
	private String mailFlag = "N";
	private String smsFlag = "N";
	
	public int raiseEvent() {
		Logger.log(" eventNme : " + eventName + "\n groupId : " + groupId+ "\n userId : " + userId+ "\n loginId : " + loginId+ "\n rgtn : " + rgtn+ "\n sendAccountId : " + sendAccountId+ "\n recvNickNme : " + recvNickName+ "\n subject : " + subject + "\n referralId : " + referralId + "\n rpId : " + rpId + "\n strId : " + strId + "\n mailBody : " + mailBody +   "\n mailBody2 : "  +  mailBody2, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);

		msgText = null;
		//subject = null;
		error = null;	
		
		if(eventName.equals(""))
		{
			Logger.log("Error in raiseEvent eventNme is EMPTY", "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
			error = "Empty Event Name";
			clearEvent();
			return -1;
		}

		if(groupId.equals(""))
		{
			Logger.log("Error in raiseEvent groupId is EMPTY", "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
			error = "Empty Group Name";
			clearEvent();
			return -1;
		}
		
		ArrayList<String[]> eventDtls = new ArrayList<String[]>();
		ArrayList<String> eventData = new ArrayList<String>();
		ArrayList<String[]> eventArryList = new ArrayList<String[]>();
		String className = "EventData", methodName = "";

		try
		{
			eventDtls = getGroupEventDetails(groupId, eventName);
		}
		catch(Throwable t)
		{
			eventDtls = null;
		}

		if(eventDtls != null && eventDtls.size() > 0)	//Check if event or trigger is asign to that partner or not
		{
			methodName	= ((String[])eventDtls.get(0))[9];	//Getting methodName for a particular trigger
			
			mailFlag	= ((String[])eventDtls.get(0))[14];
			smsFlag 	= ((String[])eventDtls.get(0))[15]; 
			
			Logger.log(" methodNme : " + methodName, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);

			if(methodName != null && !methodName.equals(""))
			{
				try
				{
					eventData.add(groupId);
					eventData.add(userId);
					eventData.add(loginId);
					eventData.add(rgtn);
					eventData.add(sendAccountId);
					eventData.add(recvNickName);
					eventData.add(sendPass);
					eventData.add(referralId);
					eventData.add(rpId);
					eventData.add(strId);
					eventData.add(mailBody);
					eventData.add(mailBody2);
					eventData.add(attachmentFilePath);
					eventData.add(eventName);	
					
					if(methodName.indexOf(".") > -1)
					{
						className = methodName.split(".")[0];
						methodName= methodName.split(".")[0];
					}

					//Logger.log(" classNme : " + className + " methodNme : " + methodName, "EventHandler.java", "EventHandler", null, Logger.INFO);
					//Code to Call trigger methods starts here
					
					if(methodName.equals("getMailerData"))
					{
						eventArryList = mailerData;
					}
					else
					{
						// Method argument list
						Class params[] = new Class[1];
						params[0] = ArrayList.class;
	
						// Method argument values
						Object paramsObj[] = new Object[1];
						paramsObj[0] = eventData; //Assigned the ArrayList passed to the method to the Specified Method called
	
						// Get an instance of a class
						EventData event = new EventData();
						
						Logger.log(" classNme : " + className + " methodNme : " + methodName + "  params : " + params, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
						// Get the method
						Method thisMethod = (EventData.class).getDeclaredMethod(methodName, params);
	
						// Call the method
						Object returnObj = thisMethod.invoke(event, paramsObj);
	
						eventArryList = (ArrayList)returnObj;		//Getting the SMSContentDetails
					}
					
					if(eventArryList != null &&  eventArryList.size() > 0)
					{
						String mailContent = "", to = "", attachmentContent = "", attachmentFileName = "";
						String [] data = (String[]) eventArryList.get(0);
						String eventType = "", eventRaiseTo = "", eventId = "";
						String contentPath = "", escallationIds = "";
						
						//------------------------------------------------------
						String encEmailId = (data[1] == null ? "" : data[1]);
						
						String decEmailId = "";
						try
						{
							EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
							decEmailId = encDec.decryptString(encEmailId.trim());
						}
						catch(Throwable t)
						{
							decEmailId = encEmailId;
							Logger.log("Error while decrypting data : "+encEmailId, "EventHandler.java", "EventHandler", t, Logger.CRITICAL, groupId);
						}
						data[1] = decEmailId;
						Logger.log("data[1] after : "+data[1], "EventHandler.java", "EventHandler", null, Logger.CONF, groupId);
						//------------------------------------------------------
						//------------------------------------------------------
						String encMobileNo = (data[2] == null ? "" : data[2]);
						
						String decMobileNo = "";
						try
						{
							EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
							decMobileNo = encDec.decryptString(encMobileNo.trim());
						}
						catch(Throwable t)
						{
							decMobileNo = encMobileNo;
							Logger.log("Error while decrypting data : "+encMobileNo, "EventHandler.java", "EventHandler", t, Logger.CRITICAL, groupId);
						}
						data[2] = decMobileNo;
						
						eventId = ((String[])eventDtls.get(0))[0];
						eventType = ((String[])eventDtls.get(0))[3];
						eventRaiseTo = ((String[])eventDtls.get(0))[4];
						escallationIds = ((String[])eventDtls.get(0))[5];

						if(((String[])eventDtls.get(0))[6].equals("T")) //contentType
						{
							String contentFileName = ((String[])eventDtls.get(0))[7];
							
							if(eventType.indexOf("MAIL") > -1)
								contentPath = EnvProperties.getValue("MAILPATH");
							else
								contentPath = EnvProperties.getValue("SMSPATH");

							contentFileName = contentPath + groupId + "_" + contentFileName;
							
							Logger.log(" contentFileNme : " + contentFileName, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);

							File f = new File(contentFileName); 

							StringBuffer inBuf = new StringBuffer();
							String inLine = null;

							try{
								FileReader fr = new FileReader(f);
								BufferedReader bin = new BufferedReader(fr);
				
								while( (inLine = bin.readLine())!= null){
									inBuf.append(inLine);
									inBuf.append("\n");
								}

								mailContent = inBuf.toString();
								
								if("Y".equals(((String[])eventDtls.get(0))[11]))
								{
									attachmentContent = ((String[])eventDtls.get(0))[12];
									attachmentFileName = ((String[])eventDtls.get(0))[13];							
								}
							}
							catch (Exception e) {
								Logger.log("**************** No Text File Found *********************" + "\n Error in raiseEvent  No Text File Found for Group Id : " + groupId + "   Event Nme : " + eventName + "  contentFileName : " + contentFileName, "EventHandler.java", "EventHandler", e, Logger.CRITICAL, groupId);
								error = "No Text File Found for Group Id : " + groupId + "   Event Nme : " + eventName + "  contentFileNme : " + contentFileName;
								clearEvent();
								return -1;
							}							
						}
						else if(((String[])eventDtls.get(0))[6].equals("D")) //Get the data from database
						{
							mailContent = ((String[])eventDtls.get(0))[8];
							
							if("Y".equals(((String[])eventDtls.get(0))[11]))
							{
								attachmentContent = ((String[])eventDtls.get(0))[12];
								attachmentFileName = ((String[])eventDtls.get(0))[13];							
							}
						}

						if(mailContent != null)
						{
							mailContent = TemplateFormatter.format(mailContent, data);
							
							Logger.log(" mailContent after format : " + mailContent.replaceAll("([0-9]{6})", "XXXXXX"), "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
							
							if(attachmentContent != null && !"".equals(attachmentContent))
							{
								attachmentContent = TemplateFormatter.format(attachmentContent, data); 
								Logger.log(" attachmentContent after format : " + attachmentContent, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
							}							
							
							if(eventRaiseTo.equals("E"))
							{
								to = escallationIds;
								data[1] = escallationIds;
							}

							int res = -1;

							if((eventType.equals("MAIL") || eventType.equals("MAIL HTML")) && "Y".equals(mailFlag))
							{
								if(subject == null || subject.equals("")){
									subject = ((String[])eventDtls.get(0))[10];
								}
								
								subject = TemplateFormatter.format(subject, data);
								
								if(data[1] == null || data[1].equals(""))
								{
									Logger.log("Blank EMail ID : subject : " + subject + " for eventData : " + eventData, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
								}
								else
								{
									RGMailer rgMailer = new RGMailer();
									res = rgMailer.sendMail(to, subject, mailContent, data, eventId, ((String[])eventDtls.get(0))[11], attachmentContent, attachmentFileName, attachmentFilePath);
								}
							}
							else if((eventType.equals("INSTANT MAIL") || eventType.equals("INSTANT MAIL HTML") || eventType.equals("EOTP MAIL")) && "Y".equals(mailFlag))
							{
								String resultMail = "false";
								if(subject == null || subject.equals("")){
									subject = ((String[])eventDtls.get(0))[10];
								}
								
								subject = TemplateFormatter.format(subject, data);
								
								Logger.log(" subject after fromat : " + subject.replaceAll("([0-9]{6})", "XXXXXX"), "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
								
								MailPool mp = new MailPool();
								String mailFrom 	= EnvProperties.getValue(groupId+"_MAIL_FROM", groupId) == null ? "" : EnvProperties.getValue(groupId+"_MAIL_FROM", groupId);
								String mailReply	= EnvProperties.getValue(groupId+"_MAIL_REPLY", groupId) == null ? "" : EnvProperties.getValue(groupId+"_MAIL_REPLY", groupId);

								if(mailFrom.equals(""))
									Logger.log("In raiseEvent(): Value not found in "+groupId+"remit.xml for "+ groupId+"_MAIL_FROM", "EventHandler.java", "MissingKeys", null, Logger.INFO, groupId);
								
								if(mailReply.equals(""))
									Logger.log("In raiseEvent(): Value not found in "+groupId+"remit.xml for "+ groupId+"_MAIL_REPLY", "EventHandler.java", "MissingKeys", null, Logger.INFO, groupId);
								
								if(data[1] != null) //mailTo
								{
									RGMailer rgMailer = new RGMailer();
									int mailId = rgMailer.addMailRequest(data[1],  mailFrom, mailReply, "", subject, mailContent, data, eventId, ((String[])eventDtls.get(0))[11], attachmentContent, attachmentFileName, attachmentFilePath, "I");
									
									
									if("Y".equals(((String[])eventDtls.get(0))[11])) // mail with attachment
									{
										String [] fileName = new String[1];		
										String pdfFilePath = "";
										
										if(attachmentFilePath != null && !"".equals(attachmentFilePath))
										{
											if(attachmentFilePath.contains("/"))
												fileName[0] = attachmentFilePath.substring(attachmentFilePath.lastIndexOf("/")+1, attachmentFilePath.length());
											else
												fileName[0] = "Statement.pdf";
											
											pdfFilePath = attachmentFilePath;
											Logger.log("PDFFilePath from DB ->  " + pdfFilePath, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
										}
										else
										{
											fileName[0] = ((String[])eventDtls.get(0))[13];
											
											pdfFilePath = mp.convertToPDF(attachmentContent, ((String[])eventDtls.get(0))[13], groupId);
											
											Logger.log("PDFFilePath ->  " + pdfFilePath, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
										}
										
										Logger.log("Activating InstantMailThread with attachment 1....","InstantMailThread.java","InstantMailThread",null,Logger.INFO, groupId);
										InstantMailThread imt = new InstantMailThread(eventType, data[1], mailFrom, mailReply, "", subject, mailContent, ""+mailId, eventId, pdfFilePath, fileName, (((String[])eventDtls.get(0))[11]), groupId);
										imt.start();
										
										/*if(eventType.equals("INSTANT MAIL HTML"))
										{
											resultMail = mp.simpleHTMLMailSendWithAttachment(data[1],mailFrom,mailReply,"",subject,mailContent,""+mailId,pdfFilePath,fileName,groupId);
										}
										else if (eventType.equals("EOTP MAIL") && "HDFC".equals(groupId))
										{
											resultMail = mp.sendMailViaAxiom(data[1], mailFrom, mailReply, "", subject, mailContent, ""+mailId, eventId, groupId);
										}
										else
										{							
											resultMail = mp.simpleMailSendWithAttachment(data[1],mailFrom,mailReply,"",subject,mailContent,""+mailId,pdfFilePath,fileName,groupId);
										}
										
										try
										{
											FileUtils.deleteQuietly(new File(pdfFilePath));
										}
										catch(Exception e)
										{
											Logger.log("PDFFilePath Deletion of temp file", "EventHandler.java", "EventHandler", e, Logger.CRITICAL, groupId);
										} */
									}
									else
									{
										String pdfFilePath = "";
										String [] fileName = new String[1];
										Logger.log("Activating InstantMailThread 1....","InstantMailThread.java","InstantMailThread",null,Logger.INFO, groupId);
										InstantMailThread imt = new InstantMailThread(eventType, data[1], mailFrom, mailReply, "", subject, mailContent, ""+mailId, eventId, pdfFilePath, fileName, (((String[])eventDtls.get(0))[11]), groupId);
										imt.start();
										
										/*if(eventType.equals("INSTANT MAIL HTML"))
										{
											resultMail = mp.simpleHTMLMailSend(data[1], mailFrom, mailReply, "", subject, mailContent, "", groupId);
										}
										else if (eventType.equals("EOTP MAIL") && "HDFC".equals(groupId))
										{
											resultMail = mp.sendMailViaAxiom(data[1], mailFrom, mailReply, "", subject, mailContent, ""+mailId, eventId, groupId);
										}
										else
										{
											resultMail = mp.simpleMailSend(data[1], mailFrom, mailReply, "", subject, mailContent, "", groupId);
										}*/
									}
									
									res = 1;
									
									/*if(resultMail.equals("true"))
										res = 1;
										
									if(mailId > 0)
									{
										int output = 0 ;
										
										try
										{	
											output = rgMailer.updateMailPool(""+mailId,(resultMail.equalsIgnoreCase("true") ? "Y" : "F"),groupId);
										}
										catch(Throwable t)
										{
											output = -1;
											Logger.log("MailPool.java  -->  generateMail()  : unable Update the send flags to " +(resultMail.equalsIgnoreCase("true") ? "Y" : "F") + ": mailId : " + mailId, "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
										}	
									
									}*/
								}
								else
									Logger.log("Blank EMail ID in INSTANT MAIL : subject : " + subject + " for eventData : " + eventData + " groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
									
							}
							else if(eventType.equals("SMS") && "Y".equals(smsFlag))
							{								
								RGSMS rgSMS = new RGSMS();
								
								if(eventRaiseTo.equals("E"))
								{
									String [] smsTo  = escallationIds.split(",");

									for(int iLoop = 0; iLoop < smsTo.length; iLoop++)
									{
										data[2] = smsTo[iLoop].trim();
										res = rgSMS.sendSMS(to, mailContent, data, eventId);
									}
								}
								else
								{
									if(data[4].indexOf(((String[])eventDtls.get(0))[4]) > -1)
									{
										res = rgSMS.sendSMS(to, mailContent, data, eventId);
									}
									else
									{
										Logger.log("SMS Allowed to : " + data[4] + " only not for : "+ ((String[])eventDtls.get(0))[4] + " for eventData : " + eventData, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
									}
								}
							}
							else if(eventType.equals("INSTANT SMS") && "Y".equals(smsFlag))
							{
								//RGSMS rgSMS = new RGSMS();
								//res = rgSMS.sendSMS(to, null, mailContent, data, eventId);								
								
								String sendFlag = "F";
								
								if(eventRaiseTo.equals("E"))
								{
									String [] smsTo  = escallationIds.split(",");

									for(int iLoop = 0; iLoop < smsTo.length; iLoop++)
									{
										data[2] = smsTo[iLoop].trim();

										SMSPool sp = new SMSPool();
										RGSMS rgSMS = new RGSMS();
										ArrayList smsProvider = new ArrayList();
		
										try
										{
											smsProvider = rgSMS.getSmsProvider(data[2], groupId);
										}
										catch(Throwable t)
										{
											Logger.log("Error in getting sms providerin Escallation Event Handler", "EventHandler.java", "EventHandler", t, Logger.CRITICAL, groupId);
										}
										
										if(smsProvider != null && smsProvider.size() > 0)
										{
											String strSmsProvider = ((String[])smsProvider.get(0))[0];
											String strSmsFrom = ((String[])smsProvider.get(0))[1];
											
											if(data[2] != null) //smsTo
											{
												String onlyNumber = "";
												if(data[2].contains("-"))
												{
													onlyNumber = data[2].split("-")[1];
												}
												
												if(userId != null && !("".equals(userId)))
												{
													sendFlag = sp.sendInstantSms(rpId, data[2], strSmsFrom, mailContent, strSmsProvider,"", groupId, userId, eventId);
												}
												else
												{
													sendFlag = sp.sendInstantSms(rpId, data[2], strSmsFrom, mailContent, strSmsProvider,"", groupId, onlyNumber, eventId);
												}
											}
											else
												Logger.log("Blank Mobile No in Escallation INSTANT SMS : for eventData : " + eventData + " groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);										
										}
										else
											Logger.log("No Service Provider found in Escallation INSTANT SMS : mobile : " + data[2] + " for eventData : " + eventData + " groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
									}									
								}
								else
								{
									SMSPool sp = new SMSPool();
									RGSMS rgSMS = new RGSMS();
									ArrayList smsProvider = new ArrayList();
	
									try
									{
										smsProvider = rgSMS.getSmsProvider(data[2], groupId);
									}
									catch(Throwable t)
									{
										Logger.log("Error in getting sms providerin Event Handler", "EventHandler.java", "EventHandler", t, Logger.CRITICAL, groupId);
									}
									
									if(smsProvider != null && smsProvider.size() > 0)
									{
										String strSmsProvider = ((String[])smsProvider.get(0))[0];
										String strSmsFrom = ((String[])smsProvider.get(0))[1];
										
										if(data[2] != null) //smsTo
										{
											String onlyNumber = "";
											if(data[2].contains("-"))
											{
												onlyNumber = data[2].split("-")[1];
											}
											
											if(userId != null && !("".equals(userId)))
											{
												sendFlag = sp.sendInstantSms(rpId, data[2], strSmsFrom, mailContent, strSmsProvider,"", groupId, userId, eventId);
											}
											else
											{
												sendFlag = sp.sendInstantSms(rpId, data[2], strSmsFrom, mailContent, strSmsProvider,"", groupId, onlyNumber, eventId);
											}
										}
										else
											Logger.log("Blank Mobile No in INSTANT SMS : for eventData : " + eventData + " groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);										
									}
									else
										Logger.log("No Service Provider found in INSTANT SMS : mobile : " + data[2] + " for eventData : " + eventData + " groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
								}
								
								if(sendFlag.equals("Y"))
									res = 1;
							}
							else if(eventType.equals("EOTP_SMS") && "Y".equals(smsFlag))
							{
								SMSPool sp = new SMSPool();	
								
								if(subject == null || subject.equals("")){
									subject = ((String[])eventDtls.get(0))[10];
								}
								
								if(eventName.contains("_PRE_")) //For Pre logins otps
								{
									eOTP_Result = sp.sendInstantEOTP(rpId, data[2], data[1], mailContent, subject,  groupId, eventId, rpId,data[6],data[2],"EOTP_SMS",data[5]);
									
									Logger.log("eTP_Result SMS PRE event :  " + eOTP_Result +"subject :"+subject+" groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
									
									if(eOTP_Result != null && !("".equals(eOTP_Result)))
										res = 1;
									else
										Logger.log("Blank Mobile No in EOTP SMS for eventData : " + eventData + " groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
								}
								else
								{
									eOTP_Result = sp.sendInstantEOTP(rpId, data[2], data[1], mailContent, subject,  groupId, eventId, rpId,data[6],data[10],"EOTP_SMS",data[5]);
									
									Logger.log("eTP_Result SMS :  " + eOTP_Result +"data[2] :"+data[2]+" data[1] :"+data[1]+"data[6] :"+data[6]+"data[10] :"+data[10] +"data[5]"+data[5]+" subject :"+subject+" groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
									
									if(eOTP_Result != null && !("".equals(eOTP_Result)) && !("-1".equals(eOTP_Result)))
									{
										res = 1;
									}
									else
										Logger.log("Blank Mobile No in EOTP SMS : for eventData : " + eventData + " groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);										
								}
							}
							else if(eventType.equals("EOTP_SMS_MAIL") && "Y".equals(smsFlag) && "Y".equals(mailFlag))
							{
								Logger.log(" INSIDE BLOCK OF eventType>> : " + eventType + " smsFlag : " + smsFlag + " mailFlag : " + mailFlag, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
								
								SMSPool sp = new SMSPool();	
								
								if(subject == null || subject.equals("")){
									subject = ((String[])eventDtls.get(0))[10];
								}
								
								Logger.log("data[2]>>>: " + data[2].toString()+ "\n data[1]>>> : "+data[1] + "\n data[10]>>> : "+data[10]+" \n subject : " + subject +"\n eventName above if>>"+eventName , "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
								
								if(eventName.startsWith("PRE_")) //this is for IVR only
								{
									Logger.log(" INSIDE PRE BLOCK :>>> eventName: " + eventName +" subject : " + subject , "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
									
									if((data[2] != null && !"".equals(data[2]) && (subject.contains("IVR_MOBILE"))) )//smsTo
									{
										Logger.log("data[2]>>> newww : " + data[2].toString() +"\n data[1]>>> newww : " + data[1].toString() +"\n data[6]>>> newww : " + data[6].toString() +"\n mailContent  " + mailContent+"\n :>>> eventName: " + eventName +" subject : " + subject , "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
										
										eOTP_Result = sp.sendInstantEOTP(rpId, data[2], data[1], mailContent, subject,  groupId, eventId, rpId,data[6],"","EOTP_SMS_MAIL",data[5]);
										
										if(eOTP_Result != null && !("".equals(eOTP_Result)))
											res = 1;
									}
									else if((data[2] != null && !"".equals(data[2]) && subject.contains("IVR_PHONE"))) //smsTo
									{
										Logger.log("data[2]>>> newww : " + data[2].toString() +"\n data[1]>>> newww : " + data[1].toString() +"\n data[6]>>> newww : " + data[6].toString() +"\n mailContent  " + mailContent+"\n :>>> eventName: " + eventName +" subject : " + subject , "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
										
										eOTP_Result = sp.sendInstantEOTP(rpId, data[2], data[1], mailContent, subject,  groupId, eventId, rpId,data[6],data[2],"EOTP_SMS_MAIL",data[5]);
										
										if(eOTP_Result != null && !("".equals(eOTP_Result)))
											res = 1;
									}
									else
										Logger.log("Blank Mobile No in EOTP SMS : for eventData : " + eventData + " groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
								}
								else
								{
									if((data[2] != null && !"".equals(data[2]) && (subject.contains("SMS") || subject.contains("IVR_MOBILE"))) || (data[1] != null && subject.contains("MAIL"))) //smsTo
									{
										Logger.log(" data[2]>>> : " + data[2].toString() + "\n data[1]>>> : " + data[1].toString() +" \n subject : " + subject , "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
										
										eOTP_Result = sp.sendInstantEOTP(rpId, data[2], data[1], mailContent, subject,  groupId, eventId, rpId,data[6],data[10],"EOTP_SMS_MAIL",data[5]);
										
										Logger.log("e_Result SMS_MAIL:  " + eOTP_Result +" groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
										if(eOTP_Result != null && !("".equals(eOTP_Result)) && !("-1".equals(eOTP_Result)))
										{
											res = 1;
										}
									}
									else if((data[10] != null  && !"".equals(data[10]) && (subject.contains("SMS") || subject.contains("IVR_PHONE"))) || (data[1] != null && subject.contains("MAIL"))) //smsTo
									{
										
										Logger.log("data[10]>>> : " + data[10].toString() + "\n data[1]>>> : " + data[1].toString() +"\n subject : " + subject , "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
										
										eOTP_Result = sp.sendInstantEOTP(rpId, data[2], data[1], mailContent, subject,  groupId, eventId, rpId,data[6],data[10],"EOTP_SMS_MAIL",data[5]);
										
										Logger.log("eOTP_Result PHONE_SMS_MAIL:  " + eOTP_Result +" groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
										
										if(eOTP_Result != null && !("".equals(eOTP_Result)) && !("-1".equals(eOTP_Result)))
										{
											res = 1;
										}
									}
									else
										Logger.log("Blank Mobile No in EOTP SMS : for eventData : " + eventData + " groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);										
								}
							}
							else if(eventType.equals("NOTIFICATION ALERT"))
							{
								if(subject == null || subject.equals("")){
									subject = ((String[])eventDtls.get(0))[10];
								}
								
								subject = TemplateFormatter.format(subject, data);
								
								Logger.log("NOTIFICATION ALERT : for eventData : " + eventData + " groupId : " + groupId+": mailContent :"+mailContent+": subject :" + subject, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
															
								msgText = mailContent;
								res = 1;
							}
							else if(eventType.equals("WHATSAPP"))
							{		
								Logger.log("WHATSAPP eventType Event:"+eventName, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
								
								/*RGWhatsApp rgWhatsApp = new RGWhatsApp();
								
								if(eventRaiseTo.equals("E"))
								{
									rgWhatsApp.sendMessage(escallationIds, mailContent, data, eventId);// Check for , in to and send Bulk Message
								}
								else
								{
									if(data[4].indexOf(((String[])eventDtls.get(0))[4]) > -1)// Check if register / subscribe for Whats App message
									{
										rgWhatsApp.sendMessage(to, mailContent, data, eventId);
									}
									else
									{
										Logger.log("Not Subscribe for WhatsApp Message. Flag : " + data[4] + " for : "+ ((String[])eventDtls.get(0))[4] + " for eventData : " + eventData, "EventHandler.java", "EventHandler", null, Logger.INFO);
									}
								}*/
								
								RGWhatsApp rgWhatsApp = new RGWhatsApp();
								
								if(eventRaiseTo.equals("E"))
								{
									String [] smsTo  = escallationIds.split(",");

									for(int iLoop = 0; iLoop < smsTo.length; iLoop++)
									{
										data[2] = smsTo[iLoop].trim();
										res = rgWhatsApp.sendWhatsApp(to, mailContent, data, eventId);
									}	
								}
								else
								{
									if(data[4].indexOf(((String[])eventDtls.get(0))[4]) > -1)// Check if register / subscribe for Whats App message
									{
										res = rgWhatsApp.sendWhatsApp(to, mailContent, data, eventId);
									}
									else
									{
										Logger.log("Not Subscribe for WhatsApp Message. Flag : " + data[4] + " for : "+ ((String[])eventDtls.get(0))[4] + " for eventData : " + eventData, "EventHandler.java", "EventHandler", null, Logger.INFO);
									}
								}
								
								/*try {
									WhatsAppService whatsAppService = new WhatsAppService();
									ResponseEntity resEnt = null;
									String countryCode= "",mobile="",errors="", status="success";
									String from = EnvProperties.getPropertyValue("WA_FROM") == null ? "" : EnvProperties.getPropertyValue("WA_FROM");
									//boolean isError= true;
									to =  data[2] == null ? "" : data[2];
									if(to.contains("-")) {
										/*countryCode = to.split("-")[0];
										mobile = to.split("-")[1];/*
										to = to.replaceAll("-", "");
									}
									
									//if(eventName.indexOf("TEMPLATE") > -1) {
										Logger.log("WhatsApp Template Event:"+eventName, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
										resEnt=	whatsAppService.sendTemplateMsg(from, to, "%p%P%t%d%2%3%4%5%6%7", mailContent);
										//resEnt=	whatsAppService.sendTemplateMsg(from, ("91"+"9029219201"), "%p%P%t%d%2%3%4%5%6%7", mailContent);
									/*}else {
										Logger.log("WhatsApp Template Event:"+eventName, "EventHandler.java", "EventHandler", null, Logger.INFO);
										resEnt = whatsAppService.sendTextMsg(from, to, mailContent, "%p%P%t%d%2%3%4%5%6%7");
										//resEnt = whatsAppService.sendTextMsg(from, ("91"+"9029219201"), mailContent, "%p%P%t%d%2%3%4%5%6%7");
									}/*
	
									if(resEnt != null) {
										if(resEnt.getMessageBack().getErr() != null) {
											//isError = true;
											errors= resEnt.getMessageBack().getErr().getCode() +" - " + resEnt.getMessageBack().getErr().getDesc();
											status = "failed";
											Logger.log("WhatsApp Error Response"+resEnt.getMessageBack().getErr().getCode()
													+"\t Err Desc: "+resEnt.getMessageBack().getErr().getDesc(),
													"EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
										}
										if(resEnt.getMessageBack().getGuid().getError() != null) {
											//isError = true;
											errors = resEnt.getMessageBack().getGuid().getError().getCode();
											status = "failed";
											Logger.log("WhatsApp Error Response"+resEnt.getMessageBack().getGuid().getError().getCode(),
														"EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
										}
										//if(!isError) {
											String fullRequest = resEnt.getFullRequest();
											String fullResponse = resEnt.getFullResponse();
											String guid = resEnt.getMessageBack().getGuid().getGuid();
											int result = saveWhatsAppMsgReqRes(fullRequest, fullResponse, groupId, loginId, eventId,status,errors,eventName,guid);
											if(result == 1) {
												Logger.log("Data Stored Succesfully !!", "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
											}else {
												Logger.log("Error while storing in DB", "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
											}
									//	}
									}else {
										Logger.log("Not able to get response for WhatsApp Event!!!", "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
									}
								}catch(Exception e) {
									Logger.log("Error in WhatsAppEvent Handling", "EventHandler.java", "EventHandler", e, Logger.CRITICAL, groupId);
								}*/
							}
							else if(eventType.equals("INSTANT WHATSAPP"))
							{
								WAPool wap = new WAPool();
								RGWhatsApp rgWA = new RGWhatsApp();
								ArrayList<String[]> waProvider = new ArrayList<String[]>();
								String sendFlag = "F";
								
								try
								{
									waProvider = rgWA.getWAProvider(data[2], groupId);
								}
								catch(Throwable t)
								{
									Logger.log("Error in getting WA providerin Event Handler", "EventHandler.java", "EventHandler", t, Logger.CRITICAL, groupId);
								}
								
								if(waProvider != null && waProvider.size() > 0)
								{
									String strWAProvider = ((String[])waProvider.get(0))[0];
									String strWAFrom = ((String[])waProvider.get(0))[1];
									
									if(data[2] != null) //waTo
									{
										String onlyNumber = "";
										if(data[2].contains("-"))
										{
											onlyNumber = data[2].split("-")[1];
										}
										
										if(userId != null && !("".equals(userId)))
										{
											sendFlag = wap.sendInstantWA(userId, data[2], strWAFrom, mailContent, strWAProvider,"", groupId, userId, eventId);
										}
										else
										{
											sendFlag = wap.sendInstantWA(onlyNumber, data[2], strWAFrom, mailContent, strWAProvider,"", groupId, onlyNumber, eventId);
										}
									}
									else
										Logger.log("Blank Mobile No in INSTANT WA : for eventData : " + eventData + " groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);										
								}
								else
									Logger.log("No Service Provider found in INSTANT WA : mobile : " + data[2] + " for eventData : " + eventData + " groupId : " + groupId, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
								
								if(sendFlag.equals("Y"))
									res = 1;
							}
							else if(eventType.equals("MOBILENOTIFICATION"))
							{								
								RGMobileNotification rgMobileNotification = new RGMobileNotification();
								String  waResult = "";
								
								if(eventRaiseTo.equals("E"))
								{
									waResult = rgMobileNotification.sendNotification(escallationIds, mailContent, data, eventId, eventName);// Check for , in to and send Bulk Message
								}
								else
								{
									if(data[4].indexOf(((String[])eventDtls.get(0))[4]) > -1)// Check if register / subscribe for Whats App message
									{
										waResult = rgMobileNotification.sendNotification(to, mailContent, data, eventId, eventName);
									}
									else
									{
										Logger.log("Not Subscribe for Mobile Notification Message. Flag : " + data[4] + " for : "+ ((String[])eventDtls.get(0))[4] + " for eventData : " + eventData, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
									}
								}
								
								if(waResult.equals("success"))
									res = 1;
							}
							else
							{
								Logger.log("eventType : " + eventType + " not implemented mailFlag : " + mailFlag + " smsFlag : " + smsFlag , "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
							}							
										
							Logger.log("res : " + res, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
							Logger.log("**************** Success *********************", "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
							//success = this.setMailTemplateData(this.subject, mailContent, data);
						}
						else
						{
							Logger.log("**************** No Content Found *********************" + "\n Error in raiseEvent  No Content Found for Group Id : " + groupId + "   Event Nme : " + eventName, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
							error = "No Content Found for Group Id : " + groupId + "   Event Nme : " + eventName;
							clearEvent();
							return -1;
						}

						//Code to Call trigger methods ends here 
					}
					else
					{
						Logger.log("**************** No Data Found *********************" + "\n Error in raiseEvent  No Data Found for Group Id : " + groupId + "   Event Nme : " + eventName, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
						error = "No Data Found for Group Id : " + groupId + "   Event Nme : " + eventName;
						clearEvent();
						return -1;
					}
				}
				catch (Exception e)
				{
					eventArryList = null;
					Logger.log(e + "EventHandler.java raiseEvent() Exception while getting details from method: " + methodName , "EventHandler.java", "EventHandler", e, Logger.CRITICAL, groupId);
					clearEvent();
					return -1;
				}
			}
			else
			{
				Logger.log("**************** No Method Found *********************" + "\n Error in raiseEvent  No Method Found for Group Id : " + groupId + "   Event Nme : " + eventName, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
				error = "No Method Found for Group Id : " + groupId + "   Event Nme : " + eventName;
				clearEvent();
				return -1;
			}
		}
		else
		{
			Logger.log("**************** No Such Event mapped to this Group *********************" + "\n Error in raiseEvent  No Such Active Event is found for Group Id : " + groupId + "   Event Nme : " + eventName, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
			error = "No Such Active Event is found for Group Id : " + groupId + "   Event Nme : " + eventName;
			clearEvent();
			return -1;
		}
		
		clearEvent();
		return 1;
	}

	/*********************************************************************************************************************
	*  Method Description:	This method is responsible fetching  data for event details for a particular group & event
	*  List of JSPs associated with this class:
	*  Updated Date	:	3/19/2012
	*  Author		:	
	*  Version		:	1.00
	*  Related File :
	**********************************************************************************************************************/
	public ArrayList getGroupEventDetails(String groupId, String eventName)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList<String[]> result = new ArrayList<String[]>();
		
		RGUtil rgutil = new RGUtil();
		SQLRepository repository = (SQLRepository)(rgutil.getRepositoryObject());

		query.append(" SELECT						");
		query.append(" 		a.eventId,				");	//0	
		query.append(" 		a.eventName,			");	//1
		query.append(" 		a.description,			");	//2
		query.append(" 		a.eventType,			");	//3
		query.append(" 		a.eventRaiseTo,			");	//4
		query.append(" 		b.escallationIds,		");	//5
		query.append(" 		a.contentType,			");	//6
		query.append(" 		a.contentFileName,		");	//7
		query.append(" 		b.content,				");	//8
		query.append(" 		b.methodName,			");	//9
		query.append(" 		b.subject,				");	//10		
		query.append(" 		b.attachmentFlag,		"); //11	
		query.append(" 		b.attachmentContent,	");	//12
		query.append(" 		b.attachmentFileName,	");	//13	
		query.append(" 		c.mailFlag,				");	//14
		query.append(" 		c.smsFlag				");	//15
		query.append(" FROM							");
		query.append(" 		EventMaster a,			");
		query.append(" 		GroupEventMap b,		");
		query.append(" 		GroupServices c			");
		query.append(" WHERE						");
		query.append("		a.eventId = b.eventId	");
		query.append(" AND	b.groupId = c.groupId	");
		query.append(" AND	b.groupId	= ?			");
		query.append(" AND	a.eventName = ?			");
		query.append(" AND	b.isActive	= 'Y'		");
		query.append(" AND	a.isActive	= 'Y'		");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(eventName);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getGroupEventDetails query : " + query, "EventHandler.java", "EventHandler", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			query = null;	
			repository = null;
		}

		return result;
	}
	
	private int saveWhatsAppMsgReqRes(String fullRequest, String fullResponse, String groupId, String loginId, String eventId, String status, String errors, String eventName, String guid) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		int insertResult = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		RGUtil rgutil = new RGUtil();
		SQLRepository repository = (SQLRepository)(rgutil.getRepositoryObject());

		query.append(" insert into whatsAppReqRes (CreatedBy, CreatedDate, UpdatedBy, UpdatedDate, fullRequest, fullResponse, eventId, groupId, loginId,[status],error,eventName,clientGuid)			");
		query.append(" 		values(?," + currentdatetime + ",?," + currentdatetime + ",?,?,?,?,?,?,?,?,?)				");	

		params.add(loginId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(fullRequest);
		paramTypes.add(0);
		params.add(fullResponse);
		paramTypes.add(0);
		params.add(eventId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(status);
		paramTypes.add(0);
		params.add(errors);
		paramTypes.add(0);
		params.add(eventName);
		paramTypes.add(0);
		params.add(guid);
		paramTypes.add(0);

		try
		{
			insertResult = repository.executeQuery(query, params, paramTypes,groupId);
			Logger.log("saveWhatsAppMsgReqRes insrtQry : " + query + "\n params" + params, "EventHandler.java", "EventHandler", null, Logger.INFO, groupId);
		}
		catch (Throwable t)
		{
			insertResult = -1;
			Logger.log("Error in saveWhatsAppMsgReqRes query : " + query, "EventHandler.java", "EventHandler", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			query = null;	
			repository = null;
		}

		return insertResult;
	}

	/**
	 * @param groupId the groupId to set
	 */
	public  void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	/**
	 * @return the groupId
	 */
	public  String getGroupId() {
		return groupId;
	}

	/**
	 * @param eventName the eventName to set
	 */
	public  void setEventName(String eventName) {
		this.eventName = eventName;
	}

	/**
	 * @return the eventName
	 */
	public  String getEventName() {
		return eventName;
	}

	/**
	 * @param userId the userId to set
	 */
	public  void setUserId(String userId) {
		this.userId = userId;
	}

	/**
	 * @return the userId
	 */
	public  String getUserId() {
		return userId;
	}

	/**
	 * @param loginId the loginId to set
	 */
	public  void setLoginId(String loginId) {
		this.loginId = loginId;
	}

	/**
	 * @return the loginId
	 */
	public  String getLoginId() {
		return loginId;
	}

	/**
	 * @param sendAccountId the sendAccountId to set
	 */
	public  void setSendAccountId(String sendAccountId) {
		this.sendAccountId = sendAccountId;
	}

	/**
	 * @return the sendAccountId
	 */
	public  String getSendAccountId() {
		return sendAccountId;
	}

	/**
	 * @param rgtn the rgtn to set
	 */
	public  void setRgtn(String rgtn) {
		this.rgtn = rgtn;
	}

	/**
	 * @return the rgtn
	 */
	public  String getRgtn() {
		return rgtn;
	}

	/**
	 * @param recvNickName the recvNickName to set
	 */
	public  void setRecvNickName(String recvNickName) {
		this.recvNickName = recvNickName;
	}

	/**
	 * @return the recvNickName
	 */
	public  String getRecvNickName() {
		return recvNickName;
	}

	/**
	 * @param subject the subject to set
	 */
	public  void setSubject(String subject) {
		this.subject = subject;
	}

	/**
	 * @return the subject
	 */
	public  String getSubject() {
		return subject;
	}	
	
	/**
	 * @param error the error to set
	 */
	public  void setError(String error) {
		this.error = error;
	}

	/**
	 * @return the recvNickName
	 */
	public  String getError() {
		return error;
	}

	/**
	 * @param sendPass the sendPass to set
	 */
	public void setSendPass(String sendPass) {
		this.sendPass = sendPass;
	}

	/**
	 * @return the sendPass
	 */
	public String getSendPass() {
		return sendPass;
	}

	/**
	 * @return the referralId
	 */
	public String getReferralId() {
		return referralId;
	}

	/**
	 * @param referralId the referralId to set
	 */
	public void setReferralId(String referralId) {
		this.referralId = referralId;
	}

	/**
	 * @return the rpId
	 */
	public String getRpId() {
		return rpId;
	}

	/**
	 * @param rpId the rpId to set
	 */
	public void setRpId(String rpId) {
		this.rpId = rpId;
	}
	
	public String geteOTP_Result() {
		return eOTP_Result;
	}

	public void seteOTP_Result(String eOTP_Result) {
		this.eOTP_Result = eOTP_Result;
	}

	/**
	 * @return the strId
	 */
	public String getStrId() {
		return strId;
	}

	/**
	 * @param strId the strId to set
	 */
	public void setStrId(String strId) {
		this.strId = strId;
	}
	
	/**
	 * @return the mailBody
	 */
	public String getMailBody() {
		return mailBody;
	}

	/**
	 * @param mailBody the mailBody to set
	 */
	public void setMailBody(String mailBody) {
		this.mailBody = mailBody;
	}
	
	
	/**
	 * @return the mailBody2
	 */
	public String getMailBody2() {
		return mailBody2;
	}

	/**
	 * @param mailBody2 the mailBody2 to set
	 */
	public void setMailBody2(String mailBody2) {
		this.mailBody2 = mailBody2;
	}
	
	public String getAttachmentFilePath() {
		return attachmentFilePath;
	}

	public void setAttachmentFilePath(String attachmentFilePath) {
		this.attachmentFilePath = attachmentFilePath;
	}

	/**
	 * @return the mailerData
	 */
	public ArrayList<String[]> getMailerData() {
		return mailerData;
	}

	/**
	 * @param mailerData the mailerData to set
	 */
	public void setMailerData(ArrayList<String[]> mailerData) {
		this.mailerData = mailerData;
	}
	
	public String getMsgText() {
		return msgText;
	}

	public void setMsgText(String msgText) {
		this.msgText = msgText;
	}

	public void clearEvent(){
		
		//subject = null;   -->  commented for  msgText implementation
		//error = null;	
	}
	
	class InstantMailThread extends Thread{
		
		private String resultMail = "false", eventType = "", mailTo = "", mailFrom = "", mailReply = "", mailCc = "", subject = "", mailContent = "", mailId = "", eventId = "", pdfFilePath = "", attachmentFlag ="", groupId = "";
		String [] fileName = new String[1];
		
		public InstantMailThread(String eventType, String mailTo, String mailFrom, String mailReply, String mailCc, String subject, String mailContent, String mailId, String eventId, String pdfFilePath, String [] fileName, String attachmentFlag, String groupId)
        {
			this.eventType = eventType;
			this.mailTo = mailTo;
			this.mailFrom = mailFrom;
			this.mailReply = mailReply;
			this.mailCc = mailCc;
			this.subject = subject;
			this.mailContent = mailContent;
			this.mailId = mailId;
			this.eventId = eventId;
			this.pdfFilePath = pdfFilePath;
			this.fileName = fileName;
			this.attachmentFlag = attachmentFlag;
			this.groupId = groupId;
        }	
			
		
		@Override
		public void run() {
			MailPool instantMailPool = new MailPool();
			Logger.log("Activating InstantMailThread","InstantMailThread.java","InstantMailThread",null,Logger.INFO, groupId);
			
			if("Y".equals(attachmentFlag))
			{				
				if("AU".equals(groupId) || "IAU".equals(groupId)) 
				{
					try 
					{
						com.api.remitGuru.component.util.AUBankIntegration auBankIntegration = new com.api.remitGuru.component.util.AUBankIntegration();
						
						ArrayList<String> reqData = new ArrayList<String>();
						reqData.add(groupId);
						reqData.add(mailTo);
						reqData.add(subject);
						reqData.add(mailContent);
						
						String responseMail = auBankIntegration.sendMail(reqData);
						
						if("Success".equalsIgnoreCase(responseMail))
							resultMail = "true";
						
						Logger.log("final responseMail : " + responseMail + "\n result : " + resultMail + "\n mailTo : " + mailTo, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
					}
					catch(Throwable t)
					{
						Logger.log("Error in getting emailSmsNotification.sendMail() ", "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
					}
				}
				else if(eventType.equals("INSTANT MAIL HTML"))
				{
					resultMail = instantMailPool.simpleHTMLMailSendWithAttachment(mailTo,mailFrom,mailReply,"",subject,mailContent,""+mailId,pdfFilePath,fileName,groupId);
				} 
				else if (eventType.equals("EOTP MAIL") && "HDFC".equals(groupId))
				{
					resultMail = instantMailPool.sendMailViaAxiom(mailTo, mailFrom, mailReply, "", subject, mailContent, ""+mailId, eventId, groupId);
				}
				else
				{
					resultMail = instantMailPool.simpleMailSendWithAttachment(mailTo,mailFrom,mailReply,"",subject,mailContent,""+mailId,pdfFilePath,fileName,groupId);
				}
				
				try
				{
					FileUtils.deleteQuietly(new File(pdfFilePath));
				}
				catch(Exception e)
				{
					Logger.log("PDFFilePath Deletion of temp file", "EventHandler.java", "EventHandler", e, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				if("AU".equals(groupId) || "IAU".equals(groupId)) 
				{
					try 
					{
						com.api.remitGuru.component.util.AUBankIntegration auBankIntegration = new com.api.remitGuru.component.util.AUBankIntegration();
						
						ArrayList<String> reqData = new ArrayList<String>();
						reqData.add(groupId);
						reqData.add(mailTo);
						reqData.add(subject);
						reqData.add(mailContent);
						
						String responseMail = auBankIntegration.sendMail(reqData);
						
						if("Success".equalsIgnoreCase(responseMail))
							resultMail = "true";
						
						Logger.log("final responseMail : " + responseMail + "\n result : " + resultMail + "\n mailTo : " + mailTo, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
					}
					catch(Throwable t)
					{
						Logger.log("Error in getting emailSmsNotification.sendMail() ", "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
					}
				}
				else if(eventType.equals("INSTANT MAIL HTML"))
				{
					resultMail = instantMailPool.simpleHTMLMailSend(mailTo, mailFrom, mailReply, "", subject, mailContent, "", groupId);
				}
				else if (eventType.equals("EOTP MAIL") && "HDFC".equals(groupId))
				{
					resultMail = instantMailPool.sendMailViaAxiom(mailTo, mailFrom, mailReply, "", subject, mailContent, ""+mailId, eventId, groupId);
				}
				else
				{
					resultMail = instantMailPool.simpleMailSend(mailTo, mailFrom, mailReply, "", subject, mailContent, "", groupId);
				}
			}
			
			int output = 0 ;
			
			if(Integer.parseInt(""+mailId) > 0)
			{
				try
				{
					RGMailer rgMailer1 = new RGMailer();
					output = rgMailer1.updateMailPool(""+mailId,(resultMail.equalsIgnoreCase("true") ? "Y" : "F"),groupId);
				}
				catch(Throwable t)
				{
					output = -1;
					Logger.log("InstantMailThread MailPool.java  -->  generateMail()  : unable Update the send flags to " +(resultMail.equalsIgnoreCase("true") ? "Y" : "F") + ": mailId : " + mailId, "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
				}	
			}
			
			Logger.log("Done InstantMailThread : " + resultMail + " mailTo : "+ mailTo+ " mailFrom : " + mailFrom + " subject : "+ subject + " mailId  : "+ mailId + " eventId : "+ eventId + " groupId : " + groupId + " output : " + output,"InstantMailThread.java","InstantMailThread",null,Logger.INFO, groupId);
		}
		
	}
}