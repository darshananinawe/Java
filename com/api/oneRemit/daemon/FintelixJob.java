package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Logger;

public class FintelixJob implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:Fintelix Daemon started at " + (new Date()), "FintelixJob.java", "FintelixJob", null, Logger.INFO);

		new RReturnDaemon().process();
		Logger.log("1:Fintelix ended at " + (new Date()), "FintelixJob.java", "FintelixJob", null, Logger.INFO);
		
	}
	
}

