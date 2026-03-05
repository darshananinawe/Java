package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;

public class Daemon10AMGMTJobs {

	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	StringBuffer logger = new StringBuffer("");
	
	public void processDaemon()
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		Daemon5PMGMTJobs daemon5 = new Daemon5PMGMTJobs();
		
		daemon5.logger.append("\nSummary --> Start time : " + datetime);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
					
					if("IUK".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "1";
							
							Logger.log("ReKYC90DayDaemon call start for groupId : "+((String)grpArr[i]),"Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
							
							try 
							{
								ReKYC90DayDaemon reKYCDaemon = new ReKYC90DayDaemon();
								reKYCDaemon.callDaemon((String)grpArr[i]);
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling ReKYC90DayDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							   
							Logger.log("ReKYC90DayDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting ReKYC90DayDaemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					if("ICA".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "2";
							
							Logger.log("EFTRDailyMISDaemon call start for groupId : "+((String)grpArr[i]),"Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
							
							try 
							{
								EFTRDailyMISDaemon eftrReport = new EFTRDailyMISDaemon();
								eftrReport.callDaemon((String)grpArr[i]);
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling EFTRDailyMISDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							   
							Logger.log("EFTRDailyMISDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting EFTRDailyMISDaemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "3";
							
							Logger.log("FintrackDailyMISDaemon call start for groupId : "+((String)grpArr[i]),"Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
							
							try 
							{
								FintrackDailyMISDaemon fintrackDaemon = new FintrackDailyMISDaemon();
								fintrackDaemon.callDaemon((String)grpArr[i]);
							} 
							catch(Throwable t) 
							{
								Logger.log("Error while calling FintrackDailyMISDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
							}
							   
							Logger.log("FintrackDailyMISDaemon call ended for groupId : "+((String)grpArr[i]), "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting FintrackDailyMISDaemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					Logger.log("GroupID : "+((String)grpArr[i])+"\n "+daemon5.logger.toString(), "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO, (String)grpArr[i]);
					
					Logger.log("Daemon for groupId : "+((String)grpArr[i])+" stop at : " + datetime, "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO, (String)grpArr[i]);
				}
			}
			else
			{
				Logger.log("No active groupId found", "Daemon10AMGMTJobs.java", "Daemon10AMGMTJobs", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "Daemon5PMGMTJobs.java", "Daemon5PMGMTJobs", t, Logger.CRITICAL);
		}
	}

}
