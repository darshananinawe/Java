package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Daemon5PMJobs;
import com.api.remitGuru.component.util.Logger;

public class Daemon5PM implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:Daemon5PM Daemon started at " + (new Date()), "Daemon5PM.java", "Daemon5PM", null, Logger.INFO);

		//Start daemon
		try
		{
			Daemon5PMJobs daemon5PM = new Daemon5PMJobs();
			daemon5PM.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon5PMJobs", "Daemon5PM.java", "Daemon5PM", t, Logger.CRITICAL);
		}
		
		Logger.log("1:Daemon5PMJobs ended at " + (new Date()), "Daemon5PM.java", "Daemon5PM", null, Logger.INFO);
		
	}

}
