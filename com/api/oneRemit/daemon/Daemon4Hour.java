package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Daemon4HourJobs;
import com.api.remitGuru.component.util.Logger;

public class Daemon4Hour implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:Daemon4Hour Daemon started at " + (new Date()), "Daemon4Hour.java", "Daemon4Hour", null, Logger.INFO);

		//Start daemon
		try
		{
			Daemon4HourJobs daemon4hr = new Daemon4HourJobs();
			daemon4hr.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon4Hour", "Daemon4Hour.java", "Daemon4Hour", t, Logger.CRITICAL);
		}
		
		Logger.log("1:Daemon4Hour ended at " + (new Date()), "Daemon4Hour.java", "Daemon4Hour", null, Logger.INFO);
		
	}
}
