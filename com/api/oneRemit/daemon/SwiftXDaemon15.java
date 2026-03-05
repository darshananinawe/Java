package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.SwiftXRateDaemon;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.SwiftXStatusUpdateDaemon;


public class SwiftXDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:SwiftXRateDaemon Daemon started at " + (new Date()), "SwiftXDaemon15.java", "SwiftXDaemon15", null, Logger.INFO);

		try
		{
			SwiftXRateDaemon daemonRate08 = new SwiftXRateDaemon();
			daemonRate08.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "HelloPaisaDaemon15.java", "HelloPaisaDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("1:SwiftXRateDaemon ended at " + (new Date()), "SwiftXDaemon15.java", "SwiftXDaemon15", null, Logger.INFO);
		
		
		Logger.log("2:SwiftXStatusUpdateDaemon Daemon started at " + (new Date()), "SwiftXDaemon15.java", "SwiftXDaemon15", null, Logger.INFO);

		try
		{
			SwiftXStatusUpdateDaemon daemonRate08 = new SwiftXStatusUpdateDaemon();
			daemonRate08.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "SwiftXDaemon15.java", "SwiftXDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("2:SwiftXStatusUpdateDaemon ended at " + (new Date()), "SwiftXDaemon15.java", "SwiftXDaemon15", null, Logger.INFO);
		
	}
}
