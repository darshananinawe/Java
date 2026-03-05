package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.domain.EODDaemon;
import com.api.remitGuru.component.util.Logger;

public class EODJob implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:EOD Daemon started at " + (new Date()), "EODJob.java", "EODJob", null, Logger.INFO);

		EODDaemon eod = new EODDaemon();
		
		eod.proccessEOD();
		
		Logger.log("1:EODJob ended at " + (new Date()), "EODJob.java", "EODJob", null, Logger.INFO);

	}

}
