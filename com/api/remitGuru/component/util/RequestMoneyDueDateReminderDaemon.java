package com.api.remitGuru.component.util;

import java.util.ArrayList;
import com.api.remitGuru.component.util.dao.SQLRepository;


public class RequestMoneyDueDateReminderDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getPendingDueDateList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT							");					
		query.append("		senderuserid,				");//0
		query.append("		senderLoginid,				");//1
		query.append("		rmId						");//2
		query.append(" FROM								");  
		query.append("		RequestMoney 				");  
		query.append(" WHERE							");		
		query.append("	 	dueDate  BETWEEN GETDATE()-2 AND GETDATE()-1 ");
		query.append(" AND	status not in ('T','N')		");
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			Logger.log("getPendingDueDate query : "+query + ": params : "+params+": result :"+result, "RequestMoneyDueDateReminderDaemon.java","RequestMoneyDueDateReminderDaemon", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPendingDueDate", "RequestMoneyDueDateReminderDaemon.java","RequestMoneyDueDateReminderDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public void callDaemon(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "REQMONEY_DUEDATE_REMINDER_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("REQMONEY_DUEDATE_REMINDER_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId, "RequestMoneyDueDateReminderDaemon.java", "RequestMoneyDueDateReminderDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("REQMONEY_DUEDATE_REMINDER_DAEMON() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "RequestMoneyDueDateReminderDaemon.java", "RequestMoneyDueDateReminderDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList result = new ArrayList();
			
			try
			{
				result  = getPendingDueDateList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log("4003 Error in getPendingDueDateList()  ", "RequestMoneyDueDateReminderDaemon.java","RequestMoneyDueDateReminderDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("getPendingDueDateList result size : "+result.size() +" for groupid :"+ groupId, "RequestMoneyDueDateReminderDaemon.java","RequestMoneyDueDateReminderDaemon", null, Logger.INFO, groupId);
			
			if(result != null && result.size() > 0)
			{	
				try
				{
					for(int i=0; i<result.size(); i++)
					{
						String [] temp	= (String [])result.get(i);
						
						String senderLoginid = temp[1] == null ? "" : temp[1];
						String rmId = temp[2] == null ? "" : temp[2];
						
						int mailResult = 0;
						EventHandler eh = new EventHandler();
						eh.setGroupId(groupId);
						eh.setLoginId(senderLoginid);
						eh.setRpId(rmId);
						eh.setEventName("AUTO_DUE_DATE_REMINDER_MAIL");
						mailResult = eh.raiseEvent();
						
						Logger.log("mailResult  :"+mailResult +" for senderLoginid :"+senderLoginid, "RequestMoneyDueDateReminderDaemon.java","RequestMoneyDueDateReminderDaemon", null, Logger.INFO, groupId);
					}
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getPendingDueDateList()  ", "RequestMoneyDueDateReminderDaemon.java","RequestMoneyDueDateReminderDaemon", t, Logger.CRITICAL, groupId);
				}
			}
			
			Logger.log("End Of Deamon  : "+result.size(), "RequestMoneyDueDateReminderDaemon.java","RequestMoneyDueDateReminderDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check REQMONEY_DUEDATE_REMINDER_DAEMON Daemon Status :" + daemonStatus+": Active :" + daemonIsActive, "RequestMoneyDueDateReminderDaemon.java","RequestMoneyDueDateReminderDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "RequestMoneyDueDateReminderDaemon.java","RequestMoneyDueDateReminderDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
}
