package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Daemon5PMGMTJobs;
import com.api.remitGuru.component.util.Logger;

public class Daemon5PMGMT implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:Daemon5PMGMT Daemon started at " + (new Date()), "Daemon5PMGMT.java", "Daemon5PMGMT", null, Logger.INFO);

		//Start daemon
		try
		{
			Daemon5PMGMTJobs daemon5PM = new Daemon5PMGMTJobs();
			daemon5PM.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon5PMGMT", "Daemon5PMGMT.java", "Daemon5PMJobs", t, Logger.CRITICAL);
		}
		
		Logger.log("1:Daemon5PMGMT ended at " + (new Date()), "Daemon5PMGMT.java", "Daemon5PMGMT", null, Logger.INFO);
		
	}

}
