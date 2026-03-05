package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.domain.StartOfDayDaemon;
import com.api.remitGuru.component.util.Logger;

public class SODJob implements Job 
{

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException 
	{
		Logger.log("1:SODJob started at " + (new Date()), "SODJob.java", "SODJob", null, Logger.INFO);
		
		StartOfDayDaemon startOfDayDaemon = new StartOfDayDaemon();
		startOfDayDaemon.proccessSOD();
		
		Logger.log("1:SODJob ended at " + (new Date()), "SODJob.java", "SODJob", null, Logger.INFO);
	}
	
}
