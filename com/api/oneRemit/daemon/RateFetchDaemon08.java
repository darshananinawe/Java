package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RateFetchDaemon;

public class RateFetchDaemon08 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:RateFetchDaemon08 Daemon started at " + (new Date()), "RateFetchDaemon08.java", "RateFetchDaemon08", null, Logger.INFO);

		//Start daemon
		try
		{
			RateFetchDaemon daemon08 = new RateFetchDaemon();
			daemon08.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_08", "Daemon1RateFetchDaemon085Job.java", "RateFetchDaemon08", t, Logger.CRITICAL);
		}
		
		Logger.log("1:RateFetchDaemon08 ended at " + (new Date()), "RateFetchDaemon08.java", "RateFetchDaemon08", null, Logger.INFO);
	}
}

	
	
	
	

