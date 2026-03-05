package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;


public class Daemon4HourJobs {

	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	StringBuffer logger = new StringBuffer("");
	
	public void processDaemon()
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		Daemon4HourJobs daemon4hr = new Daemon4HourJobs();
		
		daemon4hr.logger.append("\nSummary --> Start time : " + datetime);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "Daemon4HourJobs.java", "Daemon4HourJobs", null, Logger.INFO, ((String)grpArr[i]));

					if("IUK".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "1";
							GenesysKYCIncomplete4HourDaemon genesysDaemon = new GenesysKYCIncomplete4HourDaemon();
							genesysDaemon.callGenesysEncDecInsert((String)grpArr[i]);
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting GenesysKYCIncomplete4HourDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon4HourJobs.java", "Daemon4HourJobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "2";
							GenesysBeneNotAdded4HourDaemon genesysDaemon = new GenesysBeneNotAdded4HourDaemon();
							genesysDaemon.callGenesysEncDecInsert((String)grpArr[i]);
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting GenesysBeneNotAdded4HourDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon4HourJobs.java", "Daemon4HourJobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "3";
							GenesysTxnNotInitiated4HourDaemon genesysDaemon = new GenesysTxnNotInitiated4HourDaemon();
							genesysDaemon.callGenesysEncDecInsert((String)grpArr[i]);
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting GenesysTxnNotInitiated4HourDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon4HourJobs.java", "Daemon4HourJobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
					}
					
					Logger.log("GroupID : "+((String)grpArr[i])+"\n "+daemon4hr.logger.toString(), "Daemon4HourJobs.java", "Daemon4HourJobs", null, Logger.INFO, (String)grpArr[i]);
					
					Logger.log("Daemon for groupId : "+((String)grpArr[i])+" stop at : " + datetime, "Daemon4HourJobs.java", "Daemon4HourJobs", null, Logger.INFO, (String)grpArr[i]);
				}
			}
			else
			{
				Logger.log("No active groupId found", "Daemon4HourJobs.java", "Daemon4HourJobs", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "Daemon4HourJobs.java", "Daemon4HourJobs", t, Logger.CRITICAL);
		}
	}
	
}
