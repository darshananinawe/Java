package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.AlfaNowDealValueDateDeamon;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.staleTransactionDaemon;


public class AlfaNowDealValueDateDeamonJob implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
	
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		Logger.log("1:AlfaNowDealValueDateDeamonJob Daemon started at " + (new Date()), "AlfaNowDealValueDateDeamonJob.java", "AlfaNowDealValueDateDeamonJob", null, Logger.INFO);

		String daemon="";
		
		//Start daemon
		try
		{
			
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + (new Date())+" for groupId : "+((String)grpArr[i]), "AlfaNowDealValueDateDeamonJob.java", "AlfaNowDealValueDateDeamonJob", null, Logger.INFO, ((String)grpArr[i]));
					
					if("ALN".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "1";
							
							AlfaNowDealValueDateDeamon alfaNowDealValueDateDeamon = new AlfaNowDealValueDateDeamon();
							alfaNowDealValueDateDeamon.updateDealData(((String)grpArr[i]));
							
							Logger.log("AlfaNowDealValueDateDeamon for groupId : "+((String)grpArr[i]), "AlfaNowDealValueDateDeamonJob.java", "AlfaNowDealValueDateDeamonJob", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting AlfaNowDealValueDateDeamonJob Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "AlfaNowDealValueDateDeamonJob.java", "AlfaNowDealValueDateDeamonJob", t, Logger.CRITICAL, (String)grpArr[i]);
						}
						
						try
						{
							daemon = "2";
							
							staleTransactionDaemon callStaleDaemon = new staleTransactionDaemon();
							callStaleDaemon.callStaleTxnDaemon((String) grpArr[i]);
							
							Logger.log("\n 60 AlfaNowDealValueDateDeamon staleTransactionDaemon for groupId : "+((String)grpArr[i]), "AlfaNowDealValueDateDeamonJob.java", "AlfaNowDealValueDateDeamonJob", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting AlfaNowDealValueDateDeamonJob Daemon staleTransactionDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "AlfaNowDealValueDateDeamonJob.java", "AlfaNowDealValueDateDeamonJob", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
				}
			}
		
		}
		catch(Throwable t)
		{
			Logger.log("Error while AlfaNowDealValueDateDeamonJob ", "AlfaNowDealValueDateDeamonJob.java", "AlfaNowDealValueDateDeamonJob", t, Logger.CRITICAL);
		}
		
		Logger.log("1:AlfaNowDealValueDateDeamonJob ended at " + (new Date()), "AlfaNowDealValueDateDeamonJob.java", "AlfaNowDealValueDateDeamonJob", null, Logger.INFO);
	}
}
