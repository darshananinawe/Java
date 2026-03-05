package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Daemon60Jobs;
import com.api.remitGuru.component.util.Logger;

public class Daemon60 implements Job
{
	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException 
	{
		Logger.log("1:Daemon60 Daemon started at " + (new Date()), "Daemon60.java", "Daemon60", null, Logger.INFO);

		//Start daemon
		try
		{
			Daemon60Jobs daemon60 = new Daemon60Jobs();
			daemon60.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon60Jobs", "Daemon60.java", "Daemon60", t, Logger.CRITICAL);
		}
		
		Logger.log("1:Daemon60 ended at " + (new Date()), "Daemon60.java", "Daemon60", null, Logger.INFO);		
	}
}
