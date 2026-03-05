/**
 * 
 */
package com.api.remitGuru.component.domain;

import java.text.SimpleDateFormat;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
 * @author mansi.gandhi
 *
 */
public class StartOfDayDaemon {
	
	/**
	 * This represents a reference of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public StartOfDayDaemon(){

		repository = new SQLRepository();
	}
	
	public void sendTxnCountMail(String groupId)
	{
		EventHandler eh = new EventHandler();
		String mailBody = "";
		TransactionQueries txnQueries = new TransactionQueries();
		long startTime		= System.currentTimeMillis();

		if(groupId != null)
		{
			Logger.log("**********************************START OF TXN COUNT " + groupId + "********************************** ","StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO, groupId);
						
			try
			{
				mailBody = txnQueries.getTxnCountMailContent(groupId,1);
			}
			catch(Throwable t)
			{
				Logger.log("Error in sendTxnCountMail groupId : " + groupId, "StartOfDayDaemon.java", "StartOfDayDaemon", t, Logger.CRITICAL, groupId);
			}
			
			if(mailBody != null && !mailBody.equals(""))
			{
				eh.setGroupId(groupId);
				eh.setEventName("SEND_TXN_COUNT_MAIL");
				eh.setMailBody(mailBody);
				eh.raiseEvent();
				
				Logger.log("Sending mail for groupId : " + groupId,"StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO, groupId);
			}
			else
			{
				Logger.log("sendTxnCountMail Transaction Count is 0	" + groupId,"StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO, groupId);
			}
			
			Logger.log("sendTxnCountMail	::" + (System.currentTimeMillis() - startTime)+" ms " + groupId,"StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO, groupId);
			
			Logger.log("**********************************END OF TXN COUNT " + groupId + "********************************* ","StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Please pass group id as argument!", "StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO, groupId);
		}
			
	}
	
	
	/**
	 * @param args
	 */
	public static void main(String[] args) {

		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		Logger.log("Daemon started at : " + datetime, "StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
				
		try
		{
			StartOfDayDaemon sodDaemon = new StartOfDayDaemon();
			
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{
					daemon = "" + i;
					Logger.log(daemon + " : Group Id : " + (String)grpArr[i] + " Started", "StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO, (String)grpArr[i]);					
					
					sodDaemon.sendTxnCountMail((String)grpArr[i]);					
					
					datetime = bartDateFormat.format(currdt);
					
					Logger.log(daemon + " : Group Id : " + (String)grpArr[i] + " Stop at : " + datetime, "StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO, (String)grpArr[i]);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in starting StartOfDayDaemon Daemon at Daemon : " + daemon, "StartOfDayDaemon.java", "StartOfDayDaemon", t, Logger.CRITICAL);
		}
		
		Logger.log("Daemon stop at : " + datetime, "StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO);
	}
	
	public void proccessSOD()
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		Logger.log("Daemon started at : " + datetime, "StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
				
		try
		{
			StartOfDayDaemon sodDaemon = new StartOfDayDaemon();
			
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{
					daemon = "" + i;
					Logger.log(daemon + " : Group Id : " + (String)grpArr[i] + " Started", "StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO, (String)grpArr[i]);					
					
					sodDaemon.sendTxnCountMail((String)grpArr[i]);					
					
					datetime = bartDateFormat.format(currdt);
					
					Logger.log(daemon + " : Group Id : " + (String)grpArr[i] + " Stop at : " + datetime, "StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO, (String)grpArr[i]);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in starting StartOfDayDaemon Daemon at Daemon : " + daemon, "StartOfDayDaemon.java", "StartOfDayDaemon", t, Logger.CRITICAL);
		}
		
		Logger.log("Daemon stop at : " + datetime, "StartOfDayDaemon.java", "StartOfDayDaemon", null, Logger.INFO);
	}

}


