package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.domain.EODDaemon;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;


public class PrefundDealLowBalanceTriggerDeamonJob implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
	
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		Logger.log("1:PrefundDealLowBalanceTriggerDeamonJob Daemon started at " + (new Date()), "PrefundDealLowBalanceTriggerDeamonJob.java", "PrefundDealLowBalanceTriggerDeamonJob", null, Logger.INFO);

		String daemon="";
		
		//Start daemon
		try
		{
			
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + (new Date())+" for groupId : "+((String)grpArr[i]), "PrefundDealLowBalanceTriggerDeamonJob.java", "PrefundDealLowBalanceTriggerDeamonJob", null, Logger.INFO, ((String)grpArr[i]));
					
					if("ALN".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "1";
							
							EODDaemon eod1 = new EODDaemon();
							eod1.agentLowBalAlertEmail(((String)grpArr[i]));

							Logger.log("prefund deal for groupId : "+((String)grpArr[i]), "PrefundDealLowBalanceTriggerDeamonJob.java", "PrefundDealLowBalanceTriggerDeamonJob", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting PrefundDealLowBalanceTriggerDeamonJob Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "PrefundDealLowBalanceTriggerDeamonJob.java", "PrefundDealLowBalanceTriggerDeamonJob", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
				}
			}
		
		}
		catch(Throwable t)
		{
			Logger.log("Error while PrefundDealLowBalanceTriggerDeamonJob ", "PrefundDealLowBalanceTriggerDeamonJob.java", "PrefundDealLowBalanceTriggerDeamonJob", t, Logger.CRITICAL);
		}
		
		Logger.log("1:PrefundDealLowBalanceTriggerDeamonJob ended at " + (new Date()), "PrefundDealLowBalanceTriggerDeamonJob.java", "PrefundDealLowBalanceTriggerDeamonJob", null, Logger.INFO);
	}
}
