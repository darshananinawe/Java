package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.HelloPaisaRateDaemon;
import com.api.remitGuru.component.util.HelloPaisaRateV4Daemon;
import com.api.remitGuru.component.util.HelloPaisaStatusUpdateDaemon;
import com.api.remitGuru.component.util.Logger;

public class HelloPaisaDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:HelloPaisaRateDaemon Daemon started at " + (new Date()), "HelloPaisaDaemon15.java", "HelloPaisaDaemon15", null, Logger.INFO);

		try
		{
			HelloPaisaRateDaemon daemonRate08 = new HelloPaisaRateDaemon();
			daemonRate08.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "HelloPaisaDaemon15.java", "HelloPaisaDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("1:HelloPaisaRateDaemon ended at " + (new Date()), "HelloPaisaDaemon15.java", "HelloPaisaDaemon15", null, Logger.INFO);
		
		Logger.log("2:HelloPaisaRateV4Daemon Daemon started at " + (new Date()), "HelloPaisaDaemon15.java", "HelloPaisaDaemon15", null, Logger.INFO);

		try
		{
			HelloPaisaRateV4Daemon daemonRate08 = new HelloPaisaRateV4Daemon();
			daemonRate08.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "HelloPaisaDaemon15.java", "HelloPaisaDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("2:HelloPaisaRateV4Daemon ended at " + (new Date()), "HelloPaisaDaemon15.java", "HelloPaisaDaemon15", null, Logger.INFO);
		
		
		Logger.log("3:HelloPaisaStatusUpdateDaemon Daemon started at " + (new Date()), "HelloPaisaDaemon15.java", "HelloPaisaDaemon15", null, Logger.INFO);

		try
		{
			HelloPaisaStatusUpdateDaemon daemonRate08 = new HelloPaisaStatusUpdateDaemon();
			daemonRate08.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "HelloPaisaDaemon15.java", "HelloPaisaDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("3:HelloPaisaStatusUpdateDaemon ended at " + (new Date()), "HelloPaisaDaemon15.java", "HelloPaisaDaemon15", null, Logger.INFO);
		
	}
}
