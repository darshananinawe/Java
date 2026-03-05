package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;

public class Daemon5PMJobs {

	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	StringBuffer logger = new StringBuffer("");
	
	public void processDaemon()
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		Daemon5PMJobs daemon5 = new Daemon5PMJobs();
		
		daemon5.logger.append("\nSummary --> Start time : " + datetime);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "Daemon5PMJobs.java", "Daemon5PMJobs", null, Logger.INFO, ((String)grpArr[i]));
					
					if("IUK".equals((String)grpArr[i]) || "ICA".equals((String)grpArr[i]))
					{
						daemon = "1";
						
						try 
						{
							IFSCJobDaemon ifscDaemon = new IFSCJobDaemon();
							ifscDaemon.callIFSCJob((String)grpArr[i]);
						} 
						catch(Throwable t) 
						{
							Logger.log("Error while calling IFSCJobDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon5PMJobs.java", "Daemon5PMJobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						Logger.log("IFSCJobDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon5PMJobs.java", "Daemon5PMJobs", null, Logger.INFO, ((String)grpArr[i]));
						
					}
					
					Logger.log("GroupID : "+((String)grpArr[i])+"\n "+daemon5.logger.toString(), "Daemon5PMJobs.java", "Daemon5PMJobs", null, Logger.INFO, (String)grpArr[i]);
					
					Logger.log("Daemon for groupId : "+((String)grpArr[i])+" stop at : " + datetime, "Daemon5PMJobs.java", "Daemon5PMJobs", null, Logger.INFO, (String)grpArr[i]);
				}
			}
			else
			{
				Logger.log("No active groupId found", "Daemon15Jobs.java", "Daemon15Jobs", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL);
		}
	}
	
}
