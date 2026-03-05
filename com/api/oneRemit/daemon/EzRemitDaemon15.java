package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.EzRemitIndicativeRateDaemon;
import com.api.remitGuru.component.util.EzRemitStatusUpdateDaemon;
import com.api.remitGuru.component.util.Logger;

public class EzRemitDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		
		Logger.log("1:EzRemitStatusUpdateDaemon Daemon started at " + (new Date()), "EzRemitDaemon15.java", "EzRemitDaemon15", null, Logger.INFO);

		try
		{
			EzRemitStatusUpdateDaemon daemonRate08 = new EzRemitStatusUpdateDaemon();
			daemonRate08.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "EzRemitDaemon15.java", "EzRemitDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("1:EzRemitStatusUpdateDaemon ended at " + (new Date()), "EzRemitDaemon15.java", "EzRemitDaemon15", null, Logger.INFO);
		
		Logger.log("2:EzRemitIndicativeRateDaemon Daemon started at " + (new Date()), "EzRemitDaemon15.java", "EzRemitDaemon15", null, Logger.INFO);

		try
		{
			EzRemitIndicativeRateDaemon daemonRate08 = new EzRemitIndicativeRateDaemon();
			daemonRate08.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "EzRemitDaemon15.java", "EzRemitDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("2:EzRemitIndicativeRateDaemon ended at " + (new Date()), "EzRemitDaemon15.java", "EzRemitDaemon15", null, Logger.INFO);
		
	}
}
