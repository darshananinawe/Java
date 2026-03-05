package com.api.remitGuru.component.util;


import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;


public class KYCThirtyMinPendingMailSendDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callMailer(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "KYC_THIRTY_MIN_PENDING");
		}
		catch(Exception e)
		{
			Logger.log("KYC_THIRTY_MIN_PENDING >> Exception in checking Daemon Status groupId : "+groupId, "KYCThirtyMinPendingMailSendDaemon.java", "KYCThirtyMinPendingMailSendDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("KYC_THIRTY_MIN_PENDING Daemon() >> Status " + daemonStatus + "Daemon Active " + daemonIsActive, "KYCThirtyMinPendingMailSendDaemon.java", "KYCThirtyMinPendingMailSendDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList userData = new ArrayList();
			
			try
			{
				userData  = getRegistrationdateList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getRegistrationdateList()  ", "KYCThirtyMinPendingMailSendDaemon.java","KYCThirtyMinPendingMailSendDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log( " getRegistrationdateList userData size : "+userData.size() +" for groupid :"+ groupId, "KYCThirtyMinPendingMailSendDaemon.java","KYCThirtyMinPendingMailSendDaemon", null, Logger.INFO, groupId);
			
			if(userData != null && userData.size() > 0)
			{	
				try
				{
					for(int i=0; i<userData.size(); i++)
					{
						String [] temp	= (String [])userData.get(i);
						
						String userId 	 = temp[0] == null ? "" : temp[0];
						
						int smsResult = 0,mailResult = 0;
						EventHandler eh = new EventHandler();
						eh.setGroupId(groupId); //groupId
						eh.setUserId(userId); //userId
						eh.setEventName("KYC_30MIN_PENDING_SMS");
						smsResult = eh.raiseEvent();
						
						eh.setEventName("KYC_30MIN_PENDING_MAIL");
						mailResult = eh.raiseEvent();
						
						Logger.log("mailResult  :"+mailResult, "KYCThirtyMinPendingMailSendDaemon.java","KYCThirtyMinPendingMailSendDaemon", null, Logger.INFO, groupId);
						
						if(mailResult == 1)
						{
							ArrayList<Object> params		= new ArrayList<Object>();
							ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
							StringBuffer insQry		        = new StringBuffer();
							int insertResult		        = -1;
							
							try
							{
								insQry.append(" INSERT INTO MailerNotification( ");
								insQry.append("		 groupId,     				");	//0      
								insQry.append("		 userId,      				");	//1      
								insQry.append("		 thirtyMinKYCMailSend)  ");	//2
								insQry.append("		values(						");
								insQry.append("		?,							");//0  
								insQry.append("		?,							");//1  
								insQry.append("		?)							");//2
								
								params.add(groupId);
								paramTypes.add(0);
								params.add(userId);
								paramTypes.add(0);
								params.add("Y");
								paramTypes.add(0);
								
								try 
								{				
									insertResult = repository.executeQuery(insQry, params, paramTypes,groupId);
								}
								catch (Throwable t) 
								{
									Logger.log("Error in MailerNotification inner", "KYCThirtyMinPendingMailSendDaemon.java", "KYCThirtyMinPendingMailSendDaemon", t, Logger.CRITICAL, groupId);
									insertResult = -1;
								}	
							}
							catch(Throwable t)
							{
								Logger.log("Error in MailerNotification", "KYCThirtyMinPendingMailSendDaemon.java", "KYCThirtyMinPendingMailSendDaemon", t, Logger.CRITICAL, groupId);
								insertResult = -1;
							}

							finally
							{
								params       = null;
								paramTypes   = null;
								insQry       = null;
							}	
						
							Logger.log("insertResult  : "+insertResult, "KYCThirtyMinPendingMailSendDaemon.java","KYCThirtyMinPendingMailSendDaemon", null, Logger.INFO, groupId);
						}
					}
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getPendingTXNList()  ", "KYCThirtyMinPendingMailSendDaemon.java","KYCThirtyMinPendingMailSendDaemon", t, Logger.CRITICAL, groupId);
				}
			}
			
			Logger.log("End Of Deamon  : "+userData.size(), "KYCThirtyMinPendingMailSendDaemon.java","KYCThirtyMinPendingMailSendDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check KYCThirtyMinPendingMailSendDaemon Daemon Status :" + daemonStatus+": Active :" + daemonIsActive, "KYCThirtyMinPendingMailSendDaemon.java","KYCThirtyMinPendingMailSendDaemon", null, Logger.INFO, groupId);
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
		
		if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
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
			Logger.log("Error in checkDaemonStatus", "KYCThirtyMinPendingMailSendDaemon.java","KYCThirtyMinPendingMailSendDaemon", t, Logger.CRITICAL, groupId);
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
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "KYCThirtyMinPendingMailSendDaemon.java","KYCThirtyMinPendingMailSendDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					KYCThirtyMinPendingMailSendDaemon mailerDaemon = new KYCThirtyMinPendingMailSendDaemon();
					
					mailerDaemon.callMailer((String)grpArr[i]);
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "KYCThirtyMinPendingMailSendDaemon.java","KYCThirtyMinPendingMailSendDaemon", t, Logger.CRITICAL);
		}
	}
	
	public ArrayList getRegistrationdateList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" Select * from (					");					
		query.append(" SELECT		DISTINCT			");					
		query.append("		a.userId,					");//0
		query.append("		c.thirtyMinKYCMailSend		");//1
		query.append(" FROM								");  
		query.append("		Sender a LEFT JOIN MailerNotification c on a.userId = c.userId, 	");  
		query.append("		SenderKYCDetails b 			");  
		query.append(" WHERE							");	
		query.append("	 (b.ShuftiProStatus not in ('SUCCESS') OR b.ShuftiProStatus is null or b.tuStatus not in ('SUCCESS') OR b.tuStatus IS NULL)  ");
		query.append("	AND a.userId = b.userId			");
		query.append("	AND a.groupId = b.groupId		");
		query.append("	AND a.groupId = ?				");
		query.append("	AND	a.registrationDate BETWEEN DateADD(minute,-45, CONVERT(datetime, GETDATE() ,104)) AND DateADD(minute,-30, CONVERT(datetime, GETDATE() ,104)))A ");
		query.append("	where thirtyMinKYCMailSend = '' and userId not in(Select distinct userId from MailerNotification where thirtyMinKYCMailSend ='Y' )");
		
		params.add(groupId); 
		paramTypes.add(0);

		try
		{
			Logger.log("getRegistrationdateList query : "+query + "\n params : "+params, "KYCThirtyMinPendingMailSendDaemon.java","KYCThirtyMinPendingMailSendDaemon", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRegistrationdateList", "KYCThirtyMinPendingMailSendDaemon.java","KYCThirtyMinPendingMailSendDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

}
