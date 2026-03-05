package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.domain.EODDaemonIST;
import com.api.remitGuru.component.util.Logger;

public class EODISTJob implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:EODISTJob Daemon started at " + (new Date()), "EODISTJob.java", "EODISTJob", null, Logger.INFO);

		EODDaemonIST eod = new EODDaemonIST();
		
		eod.proccessEOD();
		
		Logger.log("1:EODISTJob ended at " + (new Date()), "EODISTJob.java", "EODISTJob", null, Logger.INFO);

	}
}
