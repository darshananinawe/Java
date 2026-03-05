package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.domain.EODDaemonICA;
import com.api.remitGuru.component.util.Logger;

public class EODICAJob implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:EODICAJob Daemon started at " + (new Date()), "EODICAJob.java", "EODICAJob", null, Logger.INFO);

		EODDaemonICA eod = new EODDaemonICA();
		
		eod.proccessEOD();
		
		Logger.log("1:EODICAJob ended at " + (new Date()), "EODICAJob.java", "EODICAJob", null, Logger.INFO);

	}

}
