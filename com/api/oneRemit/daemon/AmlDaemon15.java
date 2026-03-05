package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.EastnetStatusUpdateDaemon;
import com.api.remitGuru.component.util.Logger;

public class AmlDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:AmlDaemon15 started at " + (new Date()), "AmlDaemon15.java", "AmlDaemon15", null, Logger.INFO);
		
		Logger.log("1: EastnetStatusUpdateDaemon Daemon started at " + (new Date()), "AmlDaemon15.java", "AmlDaemon15", null, Logger.INFO);

		//Start daemon
		try
		{
			EastnetStatusUpdateDaemon Status15 = new EastnetStatusUpdateDaemon();
			Status15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "AmlDaemon15.java", "AmlDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("1:EastnetStatusUpdateDaemon ended at " + (new Date()), "AmlDaemon15.java", "AmlDaemon15", null, Logger.INFO);
		
	}
}
