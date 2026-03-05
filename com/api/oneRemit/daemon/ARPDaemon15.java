package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.ARPRateDaemon;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.ARPStatusUpdateDaemon;


public class ARPDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:ARPRateDaemon Daemon started at " + (new Date()), "ARPDaemon15.java", "ARPDaemon15", null, Logger.INFO);

		try
		{
			ARPRateDaemon daemonRate08 = new ARPRateDaemon();
			daemonRate08.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "ARPDaemon15.java", "ARPDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("1:ARPRateDaemon ended at " + (new Date()), "ARPDaemon15.java", "ARPDaemon15", null, Logger.INFO);
		
		
		Logger.log("2:ARPStatusUpdateDaemon Daemon started at " + (new Date()), "ARPDaemon15.java", "ARPDaemon15", null, Logger.INFO);

		try
		{
			ARPStatusUpdateDaemon daemonRate08 = new ARPStatusUpdateDaemon();
			daemonRate08.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "ARPDaemon15.java", "ARPDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("2:ARPStatusUpdateDaemon ended at " + (new Date()), "ARPDaemon15.java", "ARPDaemon15", null, Logger.INFO);
		
	}
}
