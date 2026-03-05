package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Daemon10AMGMTJobs;
import com.api.remitGuru.component.util.Logger;

public class Daemon10AMGMT implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:Daemon10AMGMT Daemon started at " + (new Date()), "Daemon10AMGMT.java", "Daemon10AMGMT", null, Logger.INFO);

		//Start daemon
		try
		{
			Daemon10AMGMTJobs daemon10AM = new Daemon10AMGMTJobs();
			daemon10AM.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon10AMGMT", "Daemon10AMGMT.java", "Daemon10AMGMT", t, Logger.CRITICAL);
		}
		
		Logger.log("1:Daemon10AMGMT ended at " + (new Date()), "Daemon10AMGMT.java", "Daemon10AMGMT", null, Logger.INFO);
		
	}

}
