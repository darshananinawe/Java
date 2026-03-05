package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class JumioKYCFourHourPendingDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callMailer(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "JUMIO_FOURHOUR_PENDING");
		}
		catch(Exception e)
		{
			Logger.log("JUMIO_FOURHOUR_PENDING() >> Exception in checking Daemon Status groupId : "+groupId, "JumioKYCFourHourPendingDaemon.java", "JumioKYCFourHourPendingDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("JUMIO_FOURHOUR_PENDING Daemon() >> Status " + daemonStatus + "Daemon Active " + daemonIsActive, "JumioKYCFourHourPendingDaemon.java", "JumioKYCFourHourPendingDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList userData = new ArrayList();
			
			String todaysDate = "";
			try
			{
				java.text.DateFormat dateFormat = new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm");
				java.util.Date date1 = new java.util.Date();
				todaysDate = dateFormat.format(date1);
			}
			catch(Throwable t) 
			{
				Logger.log("Error in getting dateFrom", "JumioKYCFourHourPendingDaemon.java", "JumioKYCFourHourPendingDaemon", t, Logger.CRITICAL);
			}
			
			try
			{
				userData  = getPendingKYCList(groupId,todaysDate);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getPendingKYCList()  ", "JumioKYCFourHourPendingDaemon.java","JumioKYCFourHourPendingDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log( " getPendingKYCList userData size : "+userData.size() +" for groupid :"+ groupId, "JumioKYCFourHourPendingDaemon.java","JumioKYCFourHourPendingDaemon", null, Logger.INFO, groupId);
			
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
						eh.setEventName("JUMIO_KYC_PENDING4H_SMS");
						smsResult = eh.raiseEvent();
						
						//Send sms
						eh.setEventName("JUMIO_KYC_PENDING4H_MAIL");
						mailResult = eh.raiseEvent();
						
						Logger.log("smsResult  :"+smsResult+": mailResult  :"+mailResult, "JumioKYCFourHourPendingDaemon.java","JumioKYCFourHourPendingDaemon", null, Logger.INFO, groupId);
						
						if(smsResult == 1 || mailResult == 1)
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
								insQry.append("		 jumioFourHrMailSend)  ");	//2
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
									Logger.log("Error in feedBackForm() inner", "JumioKYCFourHourPendingDaemon.java", "JumioKYCFourHourPendingDaemon", t, Logger.CRITICAL, groupId);
									insertResult = -1;
								}	
							}
							catch(Throwable t)
							{
								Logger.log("Error in feedBackForm()", "JumioKYCFourHourPendingDaemon.java", "JumioKYCFourHourPendingDaemon", t, Logger.CRITICAL, groupId);
								insertResult = -1;
							}

							finally
							{
								params       = null;
								paramTypes   = null;
								insQry       = null;
							}	
						
							Logger.log("insertResult  : "+insertResult, "JumioKYCFourHourPendingDaemon.java","JumioKYCFourHourPendingDaemon", null, Logger.INFO, groupId);
						}
					}
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getPendingTXNList()  ", "JumioKYCFourHourPendingDaemon.java","JumioKYCFourHourPendingDaemon", t, Logger.CRITICAL, groupId);
				}
			}
			
			Logger.log("End Of Deamon  : "+userData.size(), "JumioKYCFourHourPendingDaemon.java","JumioKYCFourHourPendingDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check JUMIO_KYC_PENDING4H_MAIL Daemon Status :" + daemonStatus+": Active :" + daemonIsActive, "JumioKYCFourHourPendingDaemon.java","JumioKYCFourHourPendingDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "JumioKYCFourHourPendingDaemon.java","JumioKYCFourHourPendingDaemon", t, Logger.CRITICAL, groupId);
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
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "JumioKYCFourHourPendingDaemon.java","JumioKYCFourHourPendingDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					JumioKYCFourHourPendingDaemon mailerDaemon = new JumioKYCFourHourPendingDaemon();
					
					mailerDaemon.callMailer((String)grpArr[i]);
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "JumioKYCFourHourPendingDaemon.java","JumioKYCFourHourPendingDaemon", t, Logger.CRITICAL);
		}
	}
	
	public ArrayList getPendingKYCList(String groupId, String today)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" Select * from (					");					
		query.append(" SELECT		DISTINCT			");					
		query.append("		a.userId,					");//0
		query.append("		c.jumioFourHrMailSend		");//1
		query.append(" FROM								");  
		query.append("		Sender a LEFT JOIN MailerNotification c on a.userId = c.userId, 	");  
		query.append("		SenderKYCDetails b 			");  
		query.append(" WHERE							");		
		query.append("	 	b.experianStatus ='Fail'	");
		query.append("	AND (b.jumioStatus not in ('SUCCESS','FAIL','PENDING') OR b.jumioStatus is null)  ");
		query.append("	AND a.userId = b.userId			");
		query.append("	AND a.groupId = b.groupId		");
		query.append("	AND	b.experianUpdatedDate BETWEEN DateADD(hour,-5, CONVERT(datetime, ? ,104)) AND DateADD(hour,-4, CONVERT(datetime, ? ,104))) A ");
		query.append("	where (A.jumioFourHrMailSend not in( 'Y') or A.jumioFourHrMailSend is null) ");

		params.add(today); 
		paramTypes.add(0);
		params.add(today); 
		paramTypes.add(0); 
		
		try
		{
			Logger.log("getPendingKYCList query : "+query + "\n params : "+params, "JumioKYCFourHourPendingDaemon.java","JumioKYCFourHourPendingDaemon", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPendingKYCList", "JumioKYCFourHourPendingDaemon.java","JumioKYCFourHourPendingDaemon", t, Logger.CRITICAL,groupId);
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
