package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.CalculateAvgRecvCurrRateForProcPartnerDaemon;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;

public class CalculateAvgRecvCurrRateForProcPartnerDaemonJob implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
	
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		Logger.log("1:CalculateAvgRecvCurrRateForProcPartnerDaemonJob Daemon started at " + (new Date()), "CalculateAvgRecvCurrRateForProcPartnerDaemonJob.java", "CalculateAvgRecvCurrRateForProcPartnerDaemonJob", null, Logger.INFO);

		String daemon="";
		
		//Start daemon
		try
		{
			
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + (new Date())+" for groupId : "+((String)grpArr[i]), "CalculateAvgRecvCurrRateForProcPartnerDaemonJob.java", "CalculateAvgRecvCurrRateForProcPartnerDaemonJob", null, Logger.INFO, ((String)grpArr[i]));
					
					if("ALN".equals(((String)grpArr[i])))
					{
						try
						{
							daemon = "1";
							
							CalculateAvgRecvCurrRateForProcPartnerDaemon calculateAvgRecvCurrRateForProcPartner = new CalculateAvgRecvCurrRateForProcPartnerDaemon();
							calculateAvgRecvCurrRateForProcPartner.callRateAgentAvgRateDaemon(((String)grpArr[i]),"-7","","");
							
							Logger.log("CalculateAvgRecvCurrRateForProcPartnerDaemon groupId : "+((String)grpArr[i]), "CalculateAvgRecvCurrRateForProcPartnerDaemonJob.java", "CalculateAvgRecvCurrRateForProcPartnerDaemonJob", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting CalculateAvgRecvCurrRateForProcPartnerDaemonJob Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "CalculateAvgRecvCurrRateForProcPartnerDaemonJob.java", "CalculateAvgRecvCurrRateForProcPartnerDaemonJob", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
				}
			}
		
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling ", "CalculateAvgRecvCurrRateForProcPartnerDaemonJob.java", "CalculateAvgRecvCurrRateForProcPartnerDaemonJob", t, Logger.CRITICAL);
		}
		
		Logger.log("1:CalculateAvgRecvCurrRateForProcPartnerDaemonJob ended at " + (new Date()), "CalculateAvgRecvCurrRateForProcPartnerDaemonJob.java", "CalculateAvgRecvCurrRateForProcPartnerDaemonJob", null, Logger.INFO);
	}
}
