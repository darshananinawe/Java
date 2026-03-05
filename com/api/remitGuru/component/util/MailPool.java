/*
 * @(#)MailPool.java	24-APR-2012
 *
 * Copyright 2012. All Rights Reserved.
 *
 * This software is the proprietary information of Avenues*******.
 * Use is subject to license terms.
 *
 */
package com.api.remitGuru.component.util;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.SendFailedException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

import org.apache.commons.io.FileUtils;

import com.api.remitGuru.web.controller.EventController;
import com.api.remitGuru.web.controller.RGUserController;

public class MailPool {

	String authToken="";
		
	/**
	 *	Default no parameter constructor
	 */
	public MailPool(){
		
	}
	
	
	/**
	 * This method is generate and send a mail in specified format
	 *
	 */
	
	public int generateMail(String groupId)
	{
		String mailTo = "", mailFrom = "", mailReply = "", mailCC = "", mailSubject = "", mailMatter = "", mailId = "",mailType="", eventId = "";
		String result = "";
		int output = 0 ;
		
		
	
		RGUserController rgUser = new RGUserController();

		ArrayList mailVec = null;
		try
		{
			mailVec = rgUser.getMailData(groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMailData() ", "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
		}
		
		try
		{
			if("KCB".equals(groupId)) {
				EmailSmsNotification emailSmsNotification=new EmailSmsNotification();
				authToken=emailSmsNotification.getAuthToken(groupId);
			}
				
			if(mailVec != null && mailVec.size() > 0)
			{
				Logger.log("MailPool.java :  generateMail() ->  ", "MailPool.java", "MailPool", null, Logger.INFO, groupId);

				for(int i=0; i<mailVec.size(); i++)
				{
					mailId = ((String [])mailVec.get(i))[0];
					mailTo = ((String [])mailVec.get(i))[1];
					mailFrom = ((String [])mailVec.get(i))[2];
					mailReply = ((String [])mailVec.get(i))[3];
					mailCC = ((String [])mailVec.get(i))[4];	
					mailSubject=((String [])mailVec.get(i))[5];
					mailMatter = ((String [])mailVec.get(i))[6];
					mailType = ((String [])mailVec.get(i))[7];
					eventId = ((String [])mailVec.get(i))[13]; 
					
					if("AU".equals(groupId) || "IAU".equals(groupId)) 
					{
						try 
						{
							com.api.remitGuru.component.util.AUBankIntegration auBankIntegration = new com.api.remitGuru.component.util.AUBankIntegration();
							
							ArrayList<String> reqData = new ArrayList<String>();
							reqData.add(groupId);
							reqData.add(mailTo);
							reqData.add(mailSubject);
							reqData.add(mailMatter);
							
							String responseMail = auBankIntegration.sendMail(reqData);
							
							if("Success".equalsIgnoreCase(responseMail))
								result = "true";
							
							Logger.log("final responseMail : " + responseMail + "\n result : " + result + "\n mailTo : " + mailTo, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
						}
						catch(Throwable t)
						{
							Logger.log("Error in getting emailSmsNotification.sendMail() ", "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
						}
					}
					else if("HDFC".equals(groupId) && mailType.equalsIgnoreCase("EOTP MAIL")) 
					{					
						result = sendMailViaAxiom(mailTo, mailFrom, mailReply, mailCC, mailSubject, mailMatter, mailId, eventId, groupId);
						//responseArr = sendMailViaAxiom(groupId, smsId, smsTo, smsText, smsProviderName, smsUserId, smsUserPassword, smsPostingURL, smsResponseURL, eventId);
					}
					else if("Y".equals(((String[])mailVec.get(i))[9])) // mail with attachment
					{
						String [] fileName = new String[1];
						String pdfFilePath =  "";
						
						if((((String[])mailVec.get(i))[12]) != null && !"".equals(((String[])mailVec.get(i))[12]))
						{
							pdfFilePath =((String[])mailVec.get(i))[12];
							
							if(pdfFilePath.contains("/"))
								fileName[0] = pdfFilePath.substring(pdfFilePath.lastIndexOf("/")+1, pdfFilePath.length());
							else
								fileName[0] = "Statement.pdf";
							
							Logger.log("PDFFilePath fron DB ->  " + pdfFilePath, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
						}
						else
						{
							fileName[0] = ((String[])mailVec.get(i))[11];
							pdfFilePath = convertToPDF(((String[])mailVec.get(i))[10], ((String[])mailVec.get(i))[11],groupId);
							Logger.log("PDFFilePath ->  " + pdfFilePath, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
						}
						
						if(mailType.equalsIgnoreCase("MAIL HTML"))
						{
							result = simpleHTMLMailSendWithAttachment(mailTo,mailFrom,mailReply,mailCC,mailSubject,mailMatter,mailId,pdfFilePath,fileName,groupId);
						}
						else
						{							
							result = simpleMailSendWithAttachment(mailTo,mailFrom,mailReply,mailCC,mailSubject,mailMatter,mailId,pdfFilePath,fileName,groupId);
						}
						
						try
						{
							FileUtils.deleteQuietly(new File(pdfFilePath));
						}
						catch(Exception e)
						{
							Logger.log("PDFFilePath Deletion of temp file", "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
						} 
					}				
					else
					{						
						if(mailType.equalsIgnoreCase("MAIL HTML"))
						{
							result = simpleHTMLMailSend(mailTo,mailFrom,mailReply,mailCC,mailSubject,mailMatter,mailId,groupId);
						}
						else
						{
							result = simpleMailSend(mailTo,mailFrom,mailReply,mailCC,mailSubject,mailMatter,mailId,groupId);
						}
					}
					
					Logger.log("MailPool.java :  generateMail() ->  Query : result  : "+ result  +  "   mailId :  " + mailId + "  mailType : " + mailType, "MailPool.java", "MailPool", null, Logger.INFO, groupId);

					if(result.equalsIgnoreCase("true"))
					{
						try
						{	
							output = rgUser.updateMailPool(mailId,"Y",groupId);
						}
						catch(Throwable t)
						{
							output = -1;
							Logger.log("MailPool.java  -->  generateMail()  : unable Update the send flags to Y: mailId : " + mailId, "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
						}	
					}
					else
					{
						
						try
						{	
							output = rgUser.updateMailPool(mailId,"F",groupId);
						}
						catch(Throwable t)
						{
							output = -1;
							Logger.log("MailPool.java  -->  generateMail()  : unable Update the send flags to F : mailId : " + mailId, "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
						}							
						
					}
				}
			}
		}
		catch(Throwable t1)
		{
			Logger.log("MailPool.java  -->  Error in generateMail()  :  ", "MailPool.java", "MailPool", t1, Logger.CRITICAL, groupId);
		}

		Logger.log("MailPool.java ****** END OF generateMail() *******", "MailPool.java", "MailPool", null, Logger.INFO, groupId);
		return output;
	}
	
	public String simpleMailSend(String to, String from, String reply, String cc, String subject, String matter, String mailId, String groupId)
	{
		//Logger.log("indide simpleMailSend()", "MailPool.java", "MailPool", null, Logger.INFO);
		String resultMail = "false" , password = "" , username = "" ,userId = "",host = "", port ="25", ssl="";

		String mailFromName = "";
		
		if(groupId.equals("KCB")) {
			String responseStrArray[] = new String[3];
			EmailSmsNotification emailSmsNotification=new EmailSmsNotification();
			responseStrArray=emailSmsNotification.sendEMAIL(to, subject, matter,authToken);
			
			resultMail =responseStrArray[2].equalsIgnoreCase("Success")? "true":"false";
		}
		else {
			
			try
			{
				String usernamePassword =  EnvProperties.getValue("MAIL_AUTHENTICATIONS","RG"); ; //  user~passwd
				
				mailFromName =  EnvProperties.getValue("MAIL_FROM_NAME",groupId) == null ?  "" :  EnvProperties.getValue("MAIL_FROM_NAME",groupId); //  user~passwd
	
				if(usernamePassword != null && !usernamePassword.equals(""))
				{
					String usernamePasswordArr [] = usernamePassword.split("\\|");
					
					if( usernamePasswordArr.length > 0 )
					{
						for(String temp : usernamePasswordArr)
						{
							String tempArr [] = temp.split("~"); 
	
							if(tempArr != null && tempArr.length > 0 )
							{
								username = tempArr[0];
	
								if(from.equalsIgnoreCase(username) && tempArr.length > 1)
								{
									userId = tempArr[1];
									password = tempArr[2];	
									break;
								}
							}
						}
					}
				}
			}
			catch(Exception e)
			{
				password = "";
				username = "";
				userId = "";
				Logger.log("Error in retrieving email id or password", "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
			}
			
			Logger.log("Login cred from : "+from+" username : "+username+" userId : "+userId + " : ", "MailPool.java", "MailPool", null, Logger.CONF, groupId);
	
			if((to != null) && !(to.equals("")))
			{
				if(password != null && !password.equals("") && userId != null && !userId.equals(""))
				{
					try
					{
						resultMail = simpleMailSendAuthenticated(to, from, reply, cc, subject, matter, mailId, password, userId, groupId);
					}
					catch(Exception e)
					{	
						Logger.log("Error in  simpleMailSendAuthenticated mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+ cc , "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
						resultMail = "false";
					}
				}
	
				if(password == null || password.equals("") ||  resultMail.equals("false"))
				{
					Logger.log("Without Authentication resultMail : "+resultMail + " mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc + " groupId :" + groupId , "MailPool.java", "MailPool", null, Logger.INFO, groupId);
	
					if(!groupId.equals(""))
					{
						host = EnvProperties.getValue("MAILERHOST", groupId); //"smtp.******.com";
						port = EnvProperties.getValue("MAILERPORT", groupId); //"smtp.******.com";
						ssl = EnvProperties.getValue("MAILERSSL", groupId);
					}
					else
					{
						host = EnvProperties.getValue("MAILERHOST");
						port = EnvProperties.getValue("MAILERPORT");
						ssl = EnvProperties.getValue("MAILERSSL");					
					}
						
					Logger.log("indide simpleMailSend() host : " +host + " groupId : "+ groupId, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
	
					try
					{
						System.clearProperty("mail.smtp.socketFactory.port");
						System.clearProperty("mail.smtp.socketFactory.class");
						
						Properties properties = null;
						if("CGPN".equals(groupId))
							properties = new Properties();
						else
							properties = System.getProperties();
						
						properties.put("mail.smtp.host",host);
						if(ssl.equals("1"))
						{
							properties.put("mail.smtp.socketFactory.port", port);
							properties.put("mail.smtp.socketFactory.class","javax.net.ssl.SSLSocketFactory");
						}					
						
						properties.put("mail.smtp.port",port);
						
						Session s = null;
						
						if ("OEQ".equals(groupId) || "DTBK".equals(groupId) || "DTBT".equals(groupId) || "DTBU".equals(groupId)) {
						    properties.put("mail.smtp.auth", "true");
				            properties.put("mail.smtp.starttls.enable", "true");  
				            properties.put("mail.smtp.ssl.trust", host);
				            properties.put("mail.smtp.starttls.required", "true");	
						    
						    s = Session.getInstance(properties, new javax.mail.Authenticator() {
						        protected PasswordAuthentication getPasswordAuthentication() {
						            return new PasswordAuthentication(from,"");// password);
						        }
						    });
						} else {
							properties.put("mail.smtp.auth", "false");
						    s = Session.getInstance(properties, null);
						}
						
						//Session s = Session.getInstance(properties,null);
						
						MimeMessage message = new MimeMessage(s);
						InternetAddress[] toAddresses, ccAddress;
						
						if(null != mailFromName && !"".equals(mailFromName) && !"NA".equalsIgnoreCase(mailFromName))
						{
							message.setFrom(new InternetAddress(from,mailFromName));
						}
						else
						{
							message.setFrom(new InternetAddress(from));
						}
						
						toAddresses = InternetAddress.parse(to);
	
						if(reply != null && !reply.equals(""))
							message.setReplyTo(new InternetAddress[]{new InternetAddress(reply)});
						
						message.setRecipients(Message.RecipientType.TO, toAddresses);
	
						if(cc != null && !cc.equals(""))
						{
							if("XR".equals(groupId))
							{
								ccAddress 	= InternetAddress.parse(cc);
								message.addRecipients(Message.RecipientType.BCC, ccAddress);
							}
							else
							{
								ccAddress = InternetAddress.parse(cc);
								message.addRecipients(Message.RecipientType.CC, ccAddress);
							}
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
						Logger.log("MailPool.java  simpleMailSend () SendFailedException mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc, "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
					}
					catch (Exception e)
					{
						resultMail = "false";
						Logger.log("MailPool.java  simpleMailSend () SendFailedException mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc, "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
					}
					catch(Throwable t)
					{
						resultMail = "false";
						Logger.log("MailPool.java  simpleMailSend () SendFailedException mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc, "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
					}
				}
			}
			else
			{
				resultMail = "false";
			}
		}
		return resultMail;
	}
	
	public String simpleHTMLMailSend(String to, String from, String reply, String cc, String subject, String matter, String mailId, String groupId)
	{
		//Logger.log("indide simpleMailSend()", "MailPool.java", "MailPool", null, Logger.INFO);
		String resultMail = "false" , password = "" , username = "" , userId =  "", host = "", port = "25", ssl = "";
		
		String mailFromName = "";
		
		if(groupId.equals("KCB")) {
			String responseStrArray[] = new String[3];
			EmailSmsNotification emailSmsNotification=new EmailSmsNotification();
			responseStrArray=emailSmsNotification.sendEMAIL(to, subject, matter,authToken);
			
			resultMail =responseStrArray[2].equalsIgnoreCase("Success")? "true":"false";
		}
		else {
			
			try
			{
				String usernamePassword =  EnvProperties.getValue("MAIL_AUTHENTICATIONS","RG"); ; //  user~passwd
				
				mailFromName =  EnvProperties.getValue("MAIL_FROM_NAME",groupId) == null ?  "" :  EnvProperties.getValue("MAIL_FROM_NAME",groupId); //  user~passwd
	
				if(usernamePassword != null && !usernamePassword.equals(""))
				{
					String usernamePasswordArr [] = usernamePassword.split("\\|");
					
					if(usernamePasswordArr.length > 0)
					{
						for(String temp : usernamePasswordArr)
						{
							String tempArr [] = temp.split("~"); 
	
							if(tempArr != null && tempArr.length > 0 )
							{
								username = tempArr[0];
	
								if(from.equalsIgnoreCase(username) && tempArr.length > 1)
								{
									userId = tempArr[1];
									password = tempArr[2];	
									break;
								}
							}
						}
					}
				}
			}
			catch(Exception e)
			{
				password = "";
				username = "";
				userId = "" ;
				Logger.log("Error in retrieving email id or password", "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
			}
			
			if((to != null) && !(to.equals("")))
			{
				if(password != null && !password.equals("") && userId != null && !userId.equals(""))
				{
					try
					{
						resultMail = simpleHTMLMailSendAuthenticated(to, from, reply, cc, subject, matter, mailId, password, userId, groupId);
					}
					catch(Exception e)
					{	
						Logger.log("Error in  simpleHTMLMailSendAuthenticated mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+ cc , "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
						resultMail = "false";
					}
				}
	
				if(password == null || password.equals("") ||  resultMail.equals("false"))
				{
					Logger.log("Without Authentication resultMail : "+resultMail + " mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc + " groupId : "+ groupId , "MailPool.java", "MailPool", null, Logger.INFO, groupId);
	
					if(!groupId.equals(""))
					{
						host = EnvProperties.getValue("MAILERHOST", groupId); //"smtp.******.com";
						port = EnvProperties.getValue("MAILERPORT", groupId); //"smtp.******.com";
						ssl = EnvProperties.getValue("MAILERSSL", groupId);
					}
					else
					{
						host = EnvProperties.getValue("MAILERHOST"); //"smtp.******.com";
						port = EnvProperties.getValue("MAILERPORT");
						ssl = EnvProperties.getValue("MAILERSSL");
					}
					
					Logger.log("indide simpleMailSend() host : " +host + " port " + port + " ssl: " + ssl + "  groupId : "+ groupId, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
	
					try
					{
						System.clearProperty("mail.smtp.socketFactory.port");
						System.clearProperty("mail.smtp.socketFactory.class");
						
						Properties properties = null;
						if("CGPN".equals(groupId))
							properties = new Properties();
						else
							properties = System.getProperties();
						
						properties.put("mail.smtp.host",host);
						if(ssl.equals("1"))
						{
							properties.put("mail.smtp.socketFactory.port", port);
							properties.put("mail.smtp.socketFactory.class","javax.net.ssl.SSLSocketFactory");
						}
						properties.put("mail.smtp.auth", "false"); 
						properties.put("mail.smtp.port",port);
						Session s = Session.getInstance(properties,null);
						MimeMessage message = new MimeMessage(s);
						InternetAddress[] toAddresses, ccAddress;
						
						if(null != mailFromName && !"".equals(mailFromName) && !"NA".equalsIgnoreCase(mailFromName))
						{
							message.setFrom(new InternetAddress(from,mailFromName));
						}
						else
						{
							message.setFrom(new InternetAddress(from));
						}
						toAddresses = InternetAddress.parse(to);
						message.setRecipients(Message.RecipientType.TO, toAddresses);
						
						if(cc != null && !cc.equals(""))
						{
							if("XR".equals(groupId))
							{
								ccAddress 	= InternetAddress.parse(cc);
								message.addRecipients(Message.RecipientType.BCC, ccAddress);
							}
							else
							{
								ccAddress 	= InternetAddress.parse(cc);
								message.addRecipients(Message.RecipientType.CC, ccAddress);
							}
						}
						
						if(reply != null && !reply.equals(""))
							message.setReplyTo(new InternetAddress[]{new InternetAddress(reply)});
						
						message.setSubject(subject);
						MimeBodyPart mbp1 = new MimeBodyPart();
						mbp1.setText(matter) ;
						mbp1.setContent(matter, "text/HTML") ;
						message.setText(matter) ;
						Multipart mp = new MimeMultipart();
						mp.addBodyPart(mbp1);
						message.setContent(mp);
						message.saveChanges() ;
						Transport.send(message);
	
						resultMail = "true";
					}
					catch (SendFailedException e)
					{
						resultMail="false";
						Logger.log("SendFailedException MailPool.java  simpleHTMLMailSend () SendFailedException mailId : " + mailId + " to : " + to, "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
					}
					catch (Exception e)
					{
						resultMail = "false";
						Logger.log("Exception MailPool.java  simpleHTMLMailSend () SendFailedException mailId : " + mailId + " to : " + to, "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
					}
					catch(Throwable t)
					{
						resultMail = "false";
						Logger.log("Throwable MailPool.java  simpleHTMLMailSend () SendFailedException mailId : " + mailId + " to : " + to, "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
					}
				}
			}
			else
			{
				resultMail = "false";
			}
		}
		return resultMail;
	}
	
	public String simpleMailSendAuthenticated(String to, String from, String reply, String cc, String subject, String matter, String mailId , String password, String userId, String groupId)
	{	
		String resultMail = "true",host = "", port = "25", ssl = "";
		Logger.log("indide simpleMailSendAuthenticated() resultMail : "+resultMail + " mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc + " groupId :" + groupId , "MailPool.java", "MailPool", null, Logger.INFO, groupId);
		
		String mailFromName =  EnvProperties.getValue("MAIL_FROM_NAME",groupId) == null ?  "" :  EnvProperties.getValue("MAIL_FROM_NAME",groupId); //  user~passwd

		if(!groupId.equals(""))
		{
			host = EnvProperties.getValue("MAILERHOST", groupId); //"smtp.******.com";
			port = EnvProperties.getValue("MAILERPORT", groupId); //"smtp.******.com";
			ssl = EnvProperties.getValue("MAILERSSL", groupId);
		}
		else
		{
			host = EnvProperties.getValue("MAILERHOST"); //"smtp.******.com";
			port = EnvProperties.getValue("MAILERPORT");
			ssl = EnvProperties.getValue("MAILERSSL");
		}
		
		Logger.log("indide simpleMailSendAuthenticated() host : " +host + " port : " + port + " ssl : " + ssl + " groupId : "+ groupId, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
		
		if((to != null) && !(to.equals("")))
		{
			try
			{
				System.clearProperty("mail.smtp.socketFactory.port");
				System.clearProperty("mail.smtp.socketFactory.class");
				
				Properties properties = null;
				if("CGPN".equals(groupId))
					properties = new Properties();
				else
					properties = System.getProperties();
				
				if("CGPN".equals(groupId))
					ssl = "0";
				
				properties.put("mail.smtp.host",host);
				if(ssl.equals("1"))
				{
					properties.put("mail.smtp.socketFactory.port", port);
					properties.put("mail.smtp.socketFactory.class","javax.net.ssl.SSLSocketFactory");
				}
				properties.put("mail.smtp.auth", "true");
				properties.put("mail.smtp.port",port);
				Session s = null;
				
				if(groupId!=null && ("XR".equals(groupId) || "ALN".equals(groupId) || "CGPN".equals(groupId) || "DTBK".equals(groupId)) || "OEQ".equals(groupId))
				{
					if(!"CGPN".equals(groupId))
						properties.put("mail.smtp.starttls.enable", "true");
					
					s = Session.getInstance(properties, new javax.mail.Authenticator(){
			            protected PasswordAuthentication getPasswordAuthentication() {
			                return new PasswordAuthentication(
			                    from, password);// Specify the Username and the PassWord
			            }
			        });
				}
				else
				{
					s = Session.getInstance(properties,null);
				}
				
				MimeMessage message = new MimeMessage(s);
				InternetAddress[] toAddresses, ccAddress;
				
				if(null != mailFromName && !"".equals(mailFromName) && !"NA".equalsIgnoreCase(mailFromName))
				{
					message.setFrom(new InternetAddress(from,mailFromName));
				}
				else
				{
					message.setFrom(new InternetAddress(from));
				}
				
				toAddresses = InternetAddress.parse(to);

				Transport tr = s.getTransport("smtp");
				
				try
				{
					Logger.log("indide simpleMailSendAuthenticated() host : " +host + " userId : " + userId + " groupId : "+ groupId, "MailPool.java", "MailPool", null, Logger.CONF, groupId);
					
					tr.connect(host, userId, password);
				}
				catch(Exception e )
				{
					Logger.log("connection error mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc, "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
					resultMail="false";
				}
				
				if(reply != null && !reply.equals(""))
					message.setReplyTo(new InternetAddress[]{new InternetAddress(reply)});
				
				message.setRecipients(Message.RecipientType.TO, toAddresses);

				if(cc != null && !cc.equals(""))
				{
					if("XR".equals(groupId))
					{
						ccAddress 	= InternetAddress.parse(cc);
						message.addRecipients(Message.RecipientType.BCC, ccAddress);
					}
					else
					{
						ccAddress = InternetAddress.parse(cc);
						message.addRecipients(Message.RecipientType.CC, ccAddress);
					}
				}
				
				message.setSubject(subject);
				message.setText(matter);
				message.saveChanges() ;
				
				tr.sendMessage(message, message.getAllRecipients());
				
				resultMail = "true";
			
			}
			catch (SendFailedException e)
			{
				resultMail="false";
				Logger.log("SendFailedException MailPool.java  simpleMailSendAuthenticated () SendFailedException mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc, "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
			}
			catch (Exception e)
			{
				resultMail = "false";
				Logger.log("Exception MailPool.java  simpleMailSendAuthenticated () SendFailedException mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc, "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
			}
			catch(Throwable t)
			{
				resultMail = "false";
				Logger.log("Throwable MailPool.java  simpleMailSendAuthenticated () SendFailedException mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc, "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
			}
		}
		else
		{
			resultMail = "false"; 	
		}

		return resultMail;
	}
	
	public String simpleHTMLMailSendAuthenticated(String to, String from, String reply, String cc, String subject, String matter, String mailId , String password, String userId, String groupId)
	{	
		String resultMail = "true",host = "", port = "25", ssl = "";
		Logger.log("inside simpleHTMLMailSendAuthenticated() resultMail : "+resultMail + " mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc + " groupId :" + groupId , "MailPool.java", "MailPool", null, Logger.INFO, groupId);
	
		String mailFromName =  EnvProperties.getValue("MAIL_FROM_NAME",groupId) == null ?  "" :  EnvProperties.getValue("MAIL_FROM_NAME",groupId); 
		
		if(!groupId.equals(""))
		{
			host = EnvProperties.getValue("MAILERHOST", groupId); //"smtp.******.com";
			port = EnvProperties.getValue("MAILERPORT", groupId); //"smtp.******.com";
			ssl = EnvProperties.getValue("MAILERSSL", groupId);
		}
		else
		{
			host = EnvProperties.getValue("MAILERHOST"); //"smtp.******.com";
			port = EnvProperties.getValue("MAILERPORT");
			ssl = EnvProperties.getValue("MAILERSSL");
		}
			
		Logger.log("indide simpleMailSendAuthenticated() host : " +host + " groupId : " + groupId, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
		
		if((to != null) && !(to.equals("")))
		{
			try
			{
				System.clearProperty("mail.smtp.socketFactory.port");
				System.clearProperty("mail.smtp.socketFactory.class");
				
				Properties properties = null;
				if("CGPN".equals(groupId))
					properties = new Properties();
				else
					properties = System.getProperties();
				
				if("CGPN".equals(groupId))
					ssl = "0";
				
				properties.put("mail.smtp.host",host);
				if(ssl.equals("1"))
				{
					properties.put("mail.smtp.socketFactory.port", port);
					properties.put("mail.smtp.socketFactory.class","javax.net.ssl.SSLSocketFactory");
				}
				properties.put("mail.smtp.auth", "true"); 
				properties.put("mail.smtp.port",port);
				
				Session s = null;
				
				if(groupId!=null && ("XR".equals(groupId) || "ALN".equals(groupId) || "CGPN".equals(groupId) || "DTBK".equals(groupId) || "OEQ".equals(groupId)))
				{
					if(!"CGPN".equals(groupId))
						properties.put("mail.smtp.starttls.enable", "true");
						
					s = Session.getInstance(properties, new javax.mail.Authenticator(){
			            protected PasswordAuthentication getPasswordAuthentication() {
			                return new PasswordAuthentication(
			                    from, password);// Specify the Username and the PassWord
			            }
			        });
				}
				else
				{
					s = Session.getInstance(properties,null);
				}
				
				MimeMessage message = new MimeMessage(s);
				InternetAddress[] toAddresses, ccAddress;
				
				if(null != mailFromName && !"".equals(mailFromName) && !"NA".equalsIgnoreCase(mailFromName))
				{
					message.setFrom(new InternetAddress(from,mailFromName));
				}
				else
				{
					message.setFrom(new InternetAddress(from));
				}
				
				toAddresses = InternetAddress.parse(to);

				Transport tr = s.getTransport("smtp");
				
				try
				{
					tr.connect(host, userId, password);
				}
				catch(Exception e )
				{
					Logger.log("connection error mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
					resultMail="false";
				}
				
				if(reply != null && !reply.equals(""))
					message.setReplyTo(new InternetAddress[]{new InternetAddress(reply)});
				
				message.setRecipients(Message.RecipientType.TO, toAddresses);

				if(cc != null && !cc.equals(""))
				{
					if("XR".equals(groupId))
					{
						ccAddress 	= InternetAddress.parse(cc);
						message.addRecipients(Message.RecipientType.BCC, ccAddress);
					}
					else
					{
						ccAddress = InternetAddress.parse(cc);
						message.addRecipients(Message.RecipientType.CC, ccAddress);
					}
				}
				
				message.setSubject(subject);
				MimeBodyPart mbp1 = new MimeBodyPart();
				mbp1.setText(matter) ;
				mbp1.setContent(matter, "text/HTML") ;
				message.setText(matter) ;
				Multipart mp = new MimeMultipart();
				mp.addBodyPart(mbp1);
				message.setContent(mp);
				message.saveChanges() ;
				
				tr.sendMessage(message, message.getAllRecipients());
				
				resultMail = "true";
			
			}
			catch (SendFailedException e)
			{
				resultMail="false";
				Logger.log("MailPool.java  simpleHTMLMailSendAuthenticated () SendFailedException mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc, "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
			}
			catch (Exception e)
			{
				resultMail = "false";
				Logger.log("MailPool.java  simpleHTMLMailSendAuthenticated () SendFailedException mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc, "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
			}
			catch(Throwable t)
			{
				resultMail = "false";
				Logger.log("MailPool.java  simpleHTMLMailSendAuthenticated () SendFailedException mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc, "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
			}
		}
		else
		{
			resultMail = "false"; 	
		}

		return resultMail;
	}

	/**
	 * This main method is to start the daemon
	 *
	 */
	public static void main(String [] args)
	{
		while(true) 
		{
			try
			{
				SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
				java.util.Date currdt = new java.util.Date();

				String datetime = bartDateFormat.format(currdt);
				
				Logger.log("Daemon started from main at : " + datetime, "MailPool.java", "MailPool", null, Logger.INFO);

				MailPool mail = new MailPool();		
				
				String argument = "";

				if(args != null && args.length > 0)
				{
					Logger.log("args [] : " + args, "MailPool.java", "MailPool", null, Logger.INFO);

					try
					{
						argument = args[0];
					}
					catch(Throwable t)
					{
						Logger.log("Some error occured while creating input param : "+t, "MailPool.java", "MailPool", t, Logger.CRITICAL);
					}
				}
				//GroupController group = new GroupController();
				//ArrayList groupList = group.getActiveGroupList(args[0]);
				//if(groupList != null && groupList.size() > 0)
				//{
					//for(int i=0; i<groupList.size(); i++)
					//{
						//String[] grpArr = (String[])groupList.get(i);
						
				String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
				
				if(null != argument && !"".equals(argument))
				{
					activeGroupIds = argument;
				}
				
				if(!activeGroupIds.equals(""))
				{
					String [] grpArr = activeGroupIds.split(",");
					for(int i=1 ; i < grpArr.length; i++)
					{
						Logger.log(i + " : Daemon Started for Group Id : " + (String)grpArr[i], "MailPool.java", "MailPool", null, Logger.INFO);
						mail.generateMail((String)grpArr[i]);
						Logger.log(i + " : Daemon End for Group Id : " + (String)grpArr[i], "MailPool.java", "MailPool", null, Logger.INFO);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in starting Mail Daemon ", "MailPool.java", "MailPool", t, Logger.CRITICAL);
			}
			
			//code for delay
			try
			{
				Logger.log("inside delay code()", "MailPool.java", "MailPool", null, Logger.INFO);
				int interval = Integer.parseInt(EnvProperties.getValue("MAIL_DELAY"));
				Logger.log("inside delay code() interval : " + interval, "MailPool.java", "MailPool", null, Logger.INFO);
				Logger.log("Thread Sleep", "MailPool.java", "MailPool", null, Logger.INFO);

				Thread.sleep(1000*interval);
				Logger.log("Thread Activated", "MailPool.java", "MailPool", null, Logger.INFO);
			}
			catch(Exception e)
			{
				Logger.log("MailPool.java :  main() : Error Exception : ", "MailPool.java", "MailPool", e, Logger.CRITICAL);
			}
			//end code for delay		
		}// end of while

	}
	
	public String simpleMailSendWithAttachment(String to, String from, String reply, String cc, String subject, String matter, String mailId, String path, String [] fileName,String groupId)
	{
		Logger.log("inside simpleMailSendWithAttachment()", "MailPool.java", "MailPool", null, Logger.INFO, groupId);
		String resultMail = "false", password = "" , username = "" ,userId = "";
		String mailFromName = "";
				
		try
		{
			String usernamePassword =  EnvProperties.getValue("MAIL_AUTHENTICATIONS","RG"); ; //  user~passwd
			
			mailFromName = EnvProperties.getValue("MAIL_FROM_NAME",groupId) == null ?  "" :  EnvProperties.getValue("MAIL_FROM_NAME",groupId); //  user~passwd
			
			if(usernamePassword != null && !usernamePassword.equals(""))
			{
				String usernamePasswordArr [] = usernamePassword.split("\\|");
				
				if( usernamePasswordArr.length > 0 )
				{
					for(String temp : usernamePasswordArr)
					{
						String tempArr [] = temp.split("~"); 

						if(tempArr != null && tempArr.length > 0 )
						{
							username = tempArr[0];

							if(from.equalsIgnoreCase(username) && tempArr.length > 1)	
							{
								userId = tempArr[1];
								password = tempArr[2];	
								break;
							}
						}
					}
				}
			}
		}
		catch(Exception e)
		{
			password = "";
			username = "";
			userId = "";
			Logger.log("Error in retrieving email id or password", "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
		}
			
		if((to != null) && !(to.equals("")))
		{
			Logger.log("Without Authentication resultMail : " + resultMail + " mailId : " + mailId + " to : " + to + " from : " + from + " cc : " + cc , "MailPool.java", "MailPool", null, Logger.INFO, groupId);
			Logger.log("Attchment path : " + path , "MailPool.java", "MailPool", null, Logger.INFO, groupId);
			
			String host = "", port = "25", ssl = "";
			
			if(!groupId.equals(""))
			{
				host = EnvProperties.getValue("MAILERHOST", groupId); //"smtp.******.com";
				port = EnvProperties.getValue("MAILERPORT", groupId); //"smtp.******.com";
				ssl = EnvProperties.getValue("MAILERSSL", groupId);
			}
			else
			{
				host = EnvProperties.getValue("MAILERHOST"); //"smtp.******.com";
				port = EnvProperties.getValue("MAILERPORT");
				ssl = EnvProperties.getValue("MAILERSSL");
			}
			
			Logger.log("mail sent : " +host+" port : "+port, "MailPool.java", "MailPool", null, Logger.INFO, groupId);

			try
			{
				System.clearProperty("mail.smtp.socketFactory.port");
				System.clearProperty("mail.smtp.socketFactory.class");
				
				Properties properties = null;
				if("CGPN".equals(groupId))
					properties = new Properties();
				else
					properties = System.getProperties();
				
				if("CGPN".equals(groupId))
					ssl = "0";
				
				properties.put("mail.smtp.host",host);
				
				if(ssl.equals("1"))
				{
					properties.put("mail.smtp.socketFactory.port", port);
					properties.put("mail.smtp.socketFactory.class","javax.net.ssl.SSLSocketFactory");
				}
				
				properties.put("mail.smtp.port",port);
				
				if(password != null && !password.equals("") && userId != null && !userId.equals(""))
					properties.put("mail.smtp.auth","true");
				else
					properties.put("mail.smtp.auth","false");
					
				Session s = null;
				String pass=password;
				if(groupId!=null && ("XR".equals(groupId) || "ALN".equals(groupId) || "CGPN".equals(groupId) || "DTBK".equals(groupId) || "OEQ".equals(groupId)) && password != null && !password.equals("") && userId != null && !userId.equals(""))
				{
					if(!"CGPN".equals(groupId))
						properties.put("mail.smtp.starttls.enable", "true");
					
					s = Session.getInstance(properties, new javax.mail.Authenticator(){
			            protected PasswordAuthentication getPasswordAuthentication() {
			                return new PasswordAuthentication(
			                    from, pass);// Specify the Username and the PassWord
			            }
			        });
				}
				else
				{
					s = Session.getInstance(properties,null);
				}
				
				MimeMessage message = new MimeMessage(s);
				InternetAddress[] toAddresses, ccAddress;
				
				if(null != mailFromName && !"".equals(mailFromName) && !"NA".equalsIgnoreCase(mailFromName))
				{
					message.setFrom(new InternetAddress(from,mailFromName));
				}
				else
				{
					message.setFrom(new InternetAddress(from));
				}
				
				toAddresses = InternetAddress.parse(to);
				
				Transport tr = s.getTransport("smtp");
				
				if(password != null && !password.equals("") && userId != null && !userId.equals(""))
				{
					try
					{
						Logger.log("indide simpleMailSendAuthenticated() host : " +host + " userId : " + userId + " groupId : "+ groupId, "MailPool.java", "MailPool", null, Logger.CONF, groupId);
						
						tr.connect(host, userId, password);
					}
					catch(Exception e )
					{
						Logger.log("connection error mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc, "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
						resultMail="false";
					}
				}

				if(reply != null && !reply.equals(""))
					message.setReplyTo(new InternetAddress[]{new InternetAddress(reply)});

				message.setRecipients(Message.RecipientType.TO, toAddresses);

				if(cc != null && !cc.equals(""))
				{
					if("XR".equals(groupId))
					{
						ccAddress 	= InternetAddress.parse(cc);
						message.addRecipients(Message.RecipientType.BCC, ccAddress);
					}
					else
					{
						ccAddress = InternetAddress.parse(cc);
						message.addRecipients(Message.RecipientType.CC, ccAddress);
					}
				}

				//Create Multipart for attachment
				Multipart multipart = new MimeMultipart();
				BodyPart messageBodyPart = new MimeBodyPart();

				// Now set the actual message
				messageBodyPart.setText(matter);

				
				
				// Create a multipar message
				//Multipart multipart = new MimeMultipart();
				multipart.addBodyPart(messageBodyPart);

				// Part two is attachment
				
				for(int i = 0; i < fileName.length; i++)
				{	
					messageBodyPart = new MimeBodyPart();
					DataSource source = new FileDataSource(path); // + fileName[i]);
					messageBodyPart.setDataHandler(new DataHandler(source));
					messageBodyPart.setFileName(fileName[i]);
					multipart.addBodyPart(messageBodyPart);
				}
				
				message.setSubject(subject);
				message.setContent(multipart);
				//message.setText(matter);
				message.saveChanges() ;
				Logger.log("....................before ", "MailPool.java", "MailPool", null, Logger.INFO, groupId);
				
				if(password != null && !password.equals("") && userId != null && !userId.equals(""))
					tr.sendMessage(message, message.getAllRecipients());
				else
					Transport.send(message);

				Logger.log("....................after ", "MailPool.java", "MailPool", null, Logger.INFO, groupId);
				resultMail = "true";
			}
			catch (SendFailedException se)
			{
				resultMail="false";
				Logger.log("Email.java  Email () SendFailedException mailId : " + mailId + " to : " + to + " from : "+ from + " cc : "+ cc, "MailPool.java", "MailPool", se, Logger.CRITICAL, groupId);
			}
			catch (Exception e)
			{
				resultMail = "false";
				Logger.log("Email.java  Email () SendFailedException mailId : " + mailId + " to : " + to + " from : "+ from + " cc : "+ cc, "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
			}
			catch(Throwable t)
			{
				resultMail = "false";
				Logger.log("Email.java  Email () SendFailedException mailId : " + mailId + " to : " + to + " from : "+ from + " cc : "+ cc, "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
			}
		}
		else
		{
			resultMail = "false";
		}

		return resultMail;
	}
	
	public String simpleHTMLMailSendWithAttachment(String to, String from, String reply, String cc, String subject, String matter, String mailId, String path, String [] fileName,String groupId)
	{
		Logger.log("inside simpleHTMLMailSendWithAttachment()", "MailPool.java", "MailPool", null, Logger.INFO, groupId);
		String resultMail = "false", password = "" , username = "" ,userId = "";

		String mailFromName ="";
		try
		{
			String usernamePassword =  EnvProperties.getValue("MAIL_AUTHENTICATIONS","RG") ; //  user~passwd
			
			mailFromName =  EnvProperties.getValue("MAIL_FROM_NAME",groupId) == null ?  "" :  EnvProperties.getValue("MAIL_FROM_NAME",groupId); //  user~passwd
			
			if(usernamePassword != null && !usernamePassword.equals(""))
			{
				String usernamePasswordArr [] = usernamePassword.split("\\|");
				
				if( usernamePasswordArr.length > 0 )
				{
					for(String temp : usernamePasswordArr)
					{
						String tempArr [] = temp.split("~"); 

						if(tempArr != null && tempArr.length > 0 )
						{
							username = tempArr[0];

							if(from.equalsIgnoreCase(username) && tempArr.length > 1)
							{
								userId = tempArr[1];
								password = tempArr[2];	
								break;
							}
						}
					}
				}
			}
		}
		catch(Exception e)
		{
			password = "";
			username = "";
			userId = "";
			Logger.log("Error in retrieving email id or password", "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
		}
			
		if((to != null) && !(to.equals("")))
		{
			Logger.log("Without Authentication resultMail : " + resultMail + " mailId : " + mailId + " to : " + to + " from : " + from + " cc : " + cc , "MailPool.java", "MailPool", null, Logger.INFO, groupId);
			Logger.log("Attchment  path : " + path , "MailPool.java", "MailPool", null, Logger.INFO, groupId);

			String host = "", port = "25", ssl = "";
			
			if(!groupId.equals(""))
			{
				host = EnvProperties.getValue("MAILERHOST", groupId); //"smtp.******.com";
				port = EnvProperties.getValue("MAILERPORT", groupId); //"smtp.******.com";
				ssl = EnvProperties.getValue("MAILERSSL", groupId);
			}
			else
			{
				host = EnvProperties.getValue("MAILERHOST"); //"smtp.******.com";
				port = EnvProperties.getValue("MAILERPORT");
				ssl = EnvProperties.getValue("MAILERSSL");
			}
			Logger.log("mail sent : " +host+" port : "+port + " ssl : " + ssl, "MailPool.java", "MailPool", null, Logger.INFO,groupId);

			try
			{
				System.clearProperty("mail.smtp.socketFactory.port");
				System.clearProperty("mail.smtp.socketFactory.class");
				
				Properties properties = null;
				if("CGPN".equals(groupId))
					properties = new Properties();
				else
					properties = System.getProperties();
				
				if("CGPN".equals(groupId))
					ssl = "0";
				
				properties.put("mail.smtp.host",host);
				if(ssl.equals("1"))
				{
					properties.put("mail.smtp.socketFactory.port", port);
					properties.put("mail.smtp.socketFactory.class","javax.net.ssl.SSLSocketFactory");
				}
				properties.put("mail.smtp.port",port);
				
				if(password != null && !password.equals("") && userId != null && !userId.equals(""))
					properties.put("mail.smtp.auth","true");
				else
					properties.put("mail.smtp.auth","false");
					
				Session s = null;
				
				String pass=password;
				
				if(groupId!=null && ("XR".equals(groupId) || "ALN".equals(groupId) || "CGPN".equals(groupId) || "DTBK".equals(groupId) || "OEQ".equals(groupId)) && password != null && !password.equals("") && userId != null && !userId.equals(""))
				{
					if(!"CGPN".equals(groupId))
						properties.put("mail.smtp.starttls.enable", "true");
					
					s = Session.getInstance(properties, new javax.mail.Authenticator(){
			            protected PasswordAuthentication getPasswordAuthentication() {
			                return new PasswordAuthentication(
			                    from, pass);// Specify the Username and the PassWord
			            }
			        });
				}
				else
				{
					s = Session.getInstance(properties,null);
				}
				
				MimeMessage message = new MimeMessage(s);
				InternetAddress[] toAddresses, ccAddress;
				
				if(null != mailFromName && !"".equals(mailFromName) && !"NA".equalsIgnoreCase(mailFromName))
				{
					message.setFrom(new InternetAddress(from,mailFromName));
				}
				else
				{
					message.setFrom(new InternetAddress(from));
				}
				
				toAddresses = InternetAddress.parse(to);
				
				Transport tr = s.getTransport("smtp");
				
				if(password != null && !password.equals("") && userId != null && !userId.equals(""))
				{
					try
					{
						Logger.log("indide simpleMailSendAuthenticated() host : " +host + " userId : " + userId + " groupId : "+ groupId, "MailPool.java", "MailPool", null, Logger.CONF, groupId);
						
						tr.connect(host, userId, password);
					}
					catch(Exception e )
					{
						Logger.log("connection error mailId : " + mailId + " to : " + to + " from : "+from + " cc : "+cc, "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
						resultMail="false";
					}
				}
				
				if(reply != null && !reply.equals(""))
					message.setReplyTo(new InternetAddress[]{new InternetAddress(reply)});

				message.setRecipients(Message.RecipientType.TO, toAddresses);

				if(cc != null && !cc.equals(""))
				{
					if("XR".equals(groupId))
					{
						ccAddress 	= InternetAddress.parse(cc);
						message.addRecipients(Message.RecipientType.BCC, ccAddress);
					}
					else
					{
						ccAddress = InternetAddress.parse(cc);
						message.addRecipients(Message.RecipientType.CC, ccAddress);
					}
				}

				//Create Multipart for attachment
				Multipart multipart = new MimeMultipart();
				BodyPart messageBodyPart = new MimeBodyPart();

				// Now set the actual message
				////messageBodyPart.setText(matter);
				messageBodyPart.setContent(matter, "text/HTML"); //for HTML mail

				
				
				// Create a multipar message
				//Multipart multipart = new MimeMultipart();
				multipart.addBodyPart(messageBodyPart);

				// Part two is attachment
				
				for(int i = 0; i < fileName.length; i++)
				{	
					messageBodyPart = new MimeBodyPart();
					DataSource source = new FileDataSource(path);// + fileName[i]);
					messageBodyPart.setDataHandler(new DataHandler(source));
					messageBodyPart.setFileName(fileName[i]);
					multipart.addBodyPart(messageBodyPart);
				}
				
				message.setSubject(subject);
				
				MimeBodyPart mbp1 = new MimeBodyPart();
				mbp1.setText(matter) ;
				mbp1.setContent(matter, "text/HTML") ;
				
				message.setText(matter) ;
				
				Multipart mp = new MimeMultipart();
				mp.addBodyPart(mbp1);
				message.setContent(mp);
				
				message.setContent(multipart);
				//message.setText(matter);
				message.saveChanges() ;
				Logger.log("....................before ", "MailPool.java", "MailPool", null, Logger.INFO, groupId);
				
				if(password != null && !password.equals("") && userId != null && !userId.equals(""))
					tr.sendMessage(message, message.getAllRecipients());
				else
					Transport.send(message);

				Logger.log("....................after ", "MailPool.java", "MailPool", null, Logger.INFO, groupId);
				resultMail = "true";
			}
			catch (SendFailedException se)
			{
				resultMail="false";
				Logger.log("Email.java  Email () SendFailedException mailId : " + mailId + " to : " + to + " from : "+ from + " cc : "+ cc, "MailPool.java", "MailPool", se, Logger.CRITICAL, groupId);
			}
			catch (Exception e)
			{
				resultMail = "false";
				Logger.log("Email.java  Email () SendFailedException mailId : " + mailId + " to : " + to + " from : "+ from + " cc : "+ cc, "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
			}
			catch(Throwable t)
			{
				resultMail = "false";
				Logger.log("Email.java  Email () SendFailedException mailId : " + mailId + " to : " + to + " from : "+ from + " cc : "+ cc, "MailPool.java", "MailPool", t, Logger.CRITICAL, groupId);
			}
		}
		else
		{
			resultMail = "false";
		}

		return resultMail;
	}
	
	public String convertToPDF(String attachmentContent, String attachmentFileName,String groupId)
	{
		Logger.log("convertToPDF", "MailPool.java", "MailPool", null, Logger.INFO, groupId);
		String path   =  EnvProperties.getPropertyValue("MAIL_ATTACH_PATH") == null ? "" : EnvProperties.getPropertyValue("MAIL_ATTACH_PATH");
		String htmlContent = "", cssContent = "";
		
		String lsDestPDFDir = path;
		if(!new File(lsDestPDFDir).exists())
			new File(lsDestPDFDir).mkdir();
		
		String FileNameWithPath = path + attachmentFileName+".pdf";

		cssContent = ".nobordertable{" + 
					"border: none;" + 
					"}" + 
					".centertabledata{" + 
					"text-align: center;" + 
					"font-size: 14px;" + 
					"}";
							
		htmlContent = "<html>" + 
							"<head>" + 
							"	<title>" + attachmentFileName + "</title>" +
							"	<style>" + cssContent + "</style>" + 
							"</head>" +
							"<body>" + 
							"	<table style=\"width:100%\" class=\"nobordertable\">\r\n" + 
							"		<tr>" + 
							"			<td class=\"nobordertable\">"+attachmentContent+"</td>\r\n" + 
							"		</tr>" + 
							"	</table>" + 
							"</body>" + 
							"</html>";

		//String outputNameWithPath	= path + attachmentFileName+".pdf";
		boolean isReport 			= false;
		boolean isEncryptedPdf 		= false;
		String pdfPassword			= "";
		String fontFileWithPath		= path+"cour.ttf";
		String fontFamily			= "";
		avenues.utility.HtmlToPdf htmlPdf	=	new avenues.utility.HtmlToPdf();
		boolean data 				= htmlPdf.htmlToPdf(htmlContent,FileNameWithPath,isReport,isEncryptedPdf,pdfPassword,fontFileWithPath,fontFamily);

		Logger.log("FileNameWithPath : " + FileNameWithPath + "\n data : " + data, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
			
		return FileNameWithPath;
	}
	
	public String convertToPDF_1(String attachmentContent, String attachmentFileName,String groupId)
	{
		String FileNameWithPath = "";
		/*Logger.log("convertToPDF", "MailPool.java", "MailPool", null, Logger.INFO, groupId);
		String path   =  EnvProperties.getPropertyValue("MAIL_ATTACH_PATH") == null ? "" : EnvProperties.getPropertyValue("MAIL_ATTACH_PATH");
		
		String lsDestPDFDir = path;
		if(!new File(lsDestPDFDir).exists())
			new File(lsDestPDFDir).mkdir();
		
		String FileNameWithPath = path + attachmentFileName;
		
		try
		{
			String lsDestDir = path + "Temp/";
			if(!new File(lsDestDir).exists())
				new File(lsDestDir).mkdir();
			
			String lsDestFile = lsDestDir + UUID.randomUUID() + System.currentTimeMillis() +  ".html";
			FileWriter fw = new FileWriter(lsDestFile);
			PrintWriter pw = new PrintWriter(fw);
			pw.print(attachmentContent);
			pw.close();
			fw.close();
			
			Logger.log("convertToPDF inside try", "MailPool.java", "MailPool", null, Logger.INFO, groupId);
			String cssContent = 
	       		 "  .details { border-collapse: collapse;   padding:2} .detailsamt{border: 1px solid black;}"
	       		+ " table { font-size:12px; border-collapse: collapse; height: 400px; } "
	       		+ " table tr td {  padding: 0; white-space: -o-pre-wrap;   word-wrap: break-word;   white-space: pre-wrap;   white-space: -moz-pre-wrap;   white-space: -pre-wrap;  } "
	       		+ " .label { font-weight:bold; text-decoration:underline; text-align: center; } .aa{ text-align: center; } .bb{ text-align: left; } .marginTest { margin-left:20px;}" ;

			Document document = new Document();
	        // step 2
	        PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(FileNameWithPath));
	        // step 3
	        document.open();
	        // step 4

	        // CSS
	        CSSResolver cssResolver =
	                XMLWorkerHelper.getInstance().getDefaultCssResolver(false);
	       // FileRetrieve retrieve = new FileRetrieveImpl();
	        cssResolver.addCss(cssContent, true);


	        // HTML
	        HtmlPipelineContext htmlContext = new HtmlPipelineContext();
	        htmlContext.setTagFactory(Tags.getHtmlTagProcessorFactory());
	       

	        // Pipelines
	        PdfWriterPipeline pdf = new PdfWriterPipeline(document, writer);
	        HtmlPipeline html = new HtmlPipeline(htmlContext, pdf);
	        CssResolverPipeline css = new CssResolverPipeline(cssResolver, html);
	        
	        Logger.log("convertToPDF inside html : " + lsDestFile, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
	        Logger.log("convertToPDF inside pdf : " + FileNameWithPath, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
	        
	        // XML Worker
	        XMLWorker worker = new XMLWorker(css, true);
	        XMLParser p = new XMLParser(worker);
	        p.parse(new FileInputStream(lsDestFile));

	        // step 5
	        document.close();
	        
	        try
			{
				FileUtils.deleteQuietly(new File(lsDestFile));
			}
			catch(Exception e)
			{
				Logger.log("Error in convertToPDF inside Deletion of temp file", "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
			}  
		}
		catch(Exception e)
		{
			Logger.log("Error in convertToPDF inside catch", "MailPool.java", "MailPool", e, Logger.CRITICAL, groupId);
		}*/
		return FileNameWithPath;
	}
	
	//temp methods 
	public String simpleMailSend(String to, String from, String reply, String cc, String subject, String matter, String mailId)
	{
		return simpleMailSend(to, from, reply, cc, subject, matter, mailId, "");
	}

	public String simpleHTMLMailSend(String to, String from, String reply, String cc, String subject, String matter, String mailId)
	{
		return simpleHTMLMailSend(to, from, reply, cc, subject, matter, mailId, "");
	}

	public String simpleMailSendAuthenticated(String to, String from, String reply, String cc, String subject, String matter, String mailId , String password, String userId)
	{
		return simpleMailSendAuthenticated(to, from, reply, cc, subject, matter, mailId , password, userId, "");
	}

	public String simpleHTMLMailSendAuthenticated(String to, String from, String reply, String cc, String subject, String matter, String mailId , String password, String userId)
	{
		return simpleHTMLMailSendAuthenticated(to, from, reply, cc, subject, matter, mailId , password, userId, "");
	}
	
	public String sendMailViaAxiom(String mailTo, String mailFrom, String mailReply, String mailCC, String mailSubject, String mailMatter, String mailId, String eventId, String groupId)
	{
		Integrations integrations = new Integrations();
		String response = new String();
		
		ArrayList<String> reqData = new ArrayList<>();
		reqData.add(groupId);
		reqData.add(mailId);
		reqData.add(mailTo);
		reqData.add(mailMatter);
		reqData.add(mailSubject); //smsProviderName);
		reqData.add(mailFrom); //smsUserId);
		reqData.add(mailReply); //smsUserPassword);
		reqData.add(mailCC); //smsPostingURL); // SMS_URL
		reqData.add(""); //smsResponseURL); // SMS_DEPT_CODE
		
		Logger.log("mailTo :"+ mailTo + " reqData : "+reqData, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
			
		if(mailTo != null && !mailTo.isEmpty() && mailMatter != null && !mailMatter.isEmpty())
		{			
			// get event names, check if event id ends with _OTP_MAIL 
			boolean isMailForOTP = false;
			
			if (eventId != null && !eventId.isEmpty()) {
				Logger.log("Event ID found while sending OTP via AXIOM", "MailPool.java", "MailPool", null, Logger.INFO, groupId);
				EventController eventController = new EventController();
				try {
					ArrayList<String[]> eventMasterDetails = eventController.getEventMasterDetails(eventId, groupId);
					if (eventMasterDetails != null && !eventMasterDetails.isEmpty()) {
						// String[] temp = eventMasterDetails.get(0);
						String eventName = eventMasterDetails.get(0)[1];
						if (eventName.endsWith("_OTP_MAIL")) {
							isMailForOTP = true;
						}
					}
				} catch (Throwable e) {
					Logger.log("Error occurred while getting EventMasterDetails", "MailPool.java", "MailPool", e, Logger.INFO, groupId);
				}
			} else {
				Logger.log("Event ID not found while sending OTP via AXIOM", "MailPool.java", "MailPool", null, Logger.INFO, groupId);
			}
			
			HashMap<String, String> responseMap = integrations.sentMailViaAxiom(reqData, isMailForOTP);		
			Logger.log("Response of send OTP via AXIOM : "+ responseMap, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
			
			if(responseMap != null && !responseMap.isEmpty() && responseMap.containsKey("responsecode")) {
				 String responsecode =	responseMap.get("responsecode");
				 
				 Logger.log("Response of responsecode : "+ responsecode, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
				 //String message =	responseMap.get("message"); 
				 if(responsecode.equals("00") || responsecode.equals("0")) {
					 response = "true";
				 } else {
					 response = "false";
				 }
			} else {
				response = "false";
			}
		} else {
			response = "false";
			Logger.log("Failed to send Mail via AXIOM ", "MailPool.java", "MailPool", null, Logger.INFO, groupId);
		}
		
		Logger.log("Response of response : "+ response, "MailPool.java", "MailPool", null, Logger.INFO, groupId);
			
		return response; 
	}
	
	/**
	 * Start mail pool
	 */
	public void run() {
		while(true) 
		{			
			Logger.log("Daemon started with Sleep", "MailPool.java", "MailPool", null, Logger.INFO);
			
			//code for delay
			try
			{
				Logger.log("inside delay run code()", "MailPool.java", "MailPool", null, Logger.INFO);
				int interval = Integer.parseInt(EnvProperties.getValue("MAIL_DELAY"));
				Logger.log("inside delay run code() interval : " + interval, "MailPool.java", "MailPool", null, Logger.INFO);
				Logger.log("Thread Sleep run", "MailPool.java", "MailPool", null, Logger.INFO);

				Thread.sleep(1000*interval);
				Logger.log("Thread Activated run", "MailPool.java", "MailPool", null, Logger.INFO);
			}
			catch(Exception e)
			{
				Logger.log("MailPool.java :  run() : Error Exception : ", "MailPool.java", "MailPool", e, Logger.CRITICAL);
			}
			//end code for delay
			
			try
			{
				SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
				java.util.Date currdt = new java.util.Date();

				String datetime = bartDateFormat.format(currdt);
				
				Logger.log("Daemon started from run at : " + datetime, "MailPool.java", "MailPool", null, Logger.INFO);

				MailPool mail = new MailPool();				
				//GroupController group = new GroupController();
				//ArrayList groupList = group.getActiveGroupList(args[0]);
				//if(groupList != null && groupList.size() > 0)
				//{
					//for(int i=0; i<groupList.size(); i++)
					//{
						//String[] grpArr = (String[])groupList.get(i);
						
				String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
				
				if(!activeGroupIds.equals(""))
				{
					String [] grpArr = activeGroupIds.split(",");
					for(int i=1 ; i < grpArr.length; i++)
					{
						Logger.log(i + " : Daemon Started for run Group Id : " + (String)grpArr[i], "MailPool.java", "MailPool", null, Logger.INFO);
						mail.generateMail((String)grpArr[i]);
						Logger.log(i + " : Daemon End for run Group Id : " + (String)grpArr[i], "MailPool.java", "MailPool", null, Logger.INFO);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in starting Mail Daemon run", "MailPool.java", "MailPool", t, Logger.CRITICAL);
			}
			
					
		}// end of while
	}

}
