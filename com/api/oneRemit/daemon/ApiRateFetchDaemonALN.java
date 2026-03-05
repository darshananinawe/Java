package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.ApiRateFetchForDisbPartners;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;

public class ApiRateFetchDaemonALN implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
	
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		Logger.log("1:apiRateFetchDaemonALN Daemon started at " + (new Date()), "apiRateFetchDaemonALN.java", "apiRateFetchDaemonALN", null, Logger.INFO);

		String daemon="";
		
		//Start daemon
		try
		{
			
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + (new Date())+" for groupId : "+((String)grpArr[i]), "apiRateFetchDaemonALN.java", "apiRateFetchDaemonALN", null, Logger.INFO, ((String)grpArr[i]));
					
					if("ALN".equals(((String)grpArr[i])))
					{
						try  
						{
							daemon = "1";
							ApiRateFetchForDisbPartners callApiRateFetchForDisbPartners= new ApiRateFetchForDisbPartners();
  							callApiRateFetchForDisbPartners.callApiRateFetchForDisbPartners(((String)grpArr[i]),"-7","","");
							
							Logger.log("apiRateFetchDaemonALN groupId : "+((String)grpArr[i]), "apiRateFetchDaemonALN.java", "apiRateFetchDaemonALN", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting apiRateFetchDaemonALN Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "apiRateFetchDaemonALN.java", "apiRateFetchDaemonALN", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
				}
			} 
		
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling ", "apiRateFetchDaemonALN.java", "apiRateFetchDaemonALN", t, Logger.CRITICAL);
		}
		
		Logger.log("1:apiRateFetchDaemonALN ended at " + (new Date()), "apiRateFetchDaemonALN.java", "apiRateFetchDaemonALN", null, Logger.INFO);
	}
}
