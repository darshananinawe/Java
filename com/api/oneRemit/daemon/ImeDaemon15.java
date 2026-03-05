package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.ImeRateDaemon;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.ImeStatusUpdateDaemon;


public class ImeDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:IMERateDaemon Daemon started at " + (new Date()), "ImeDaemon15.java", "ImeDaemon15", null, Logger.INFO);

		try
		{
			ImeRateDaemon daemonRate08 = new ImeRateDaemon();
			daemonRate08.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "ImeDaemon15.java", "ImeDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("1:IMERateDaemon ended at " + (new Date()), "ImeDaemon15.java", "ImeDaemon15", null, Logger.INFO);
		
		
		Logger.log("2:ImeStatusUpdateDaemon Daemon started at " + (new Date()), "ImeDaemon15.java", "ImeDaemon15", null, Logger.INFO);

		try
		{
			ImeStatusUpdateDaemon daemonRate08 = new ImeStatusUpdateDaemon();
			daemonRate08.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "ImeDaemon15.java", "ImeDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("2:ImeStatusUpdateDaemon ended at " + (new Date()), "ImeDaemon15.java", "ImeDaemon15", null, Logger.INFO);
		
	}
}
