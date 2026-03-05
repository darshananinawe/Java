package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Daemon5Jobs;
import com.api.remitGuru.component.util.DailyRateAlertDaemon;
import com.api.remitGuru.component.util.Logger;

public class Daemon5 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:Daemon5 Daemon started at " + (new Date()), "Daemon5Job.java", "Daemon5Job", null, Logger.INFO);

		Daemon5Jobs daemon_5 = new Daemon5Jobs();
		daemon_5.processDaemon();
		
		Logger.log("1:Daemon5 ended at " + (new Date()), "Daemon5Job.java", "Daemon5Job", null, Logger.INFO);

		Logger.log("2:Daemon5 Daemon started at " + (new Date()), "Daemon5Job.java", "Daemon5Job", null, Logger.INFO);

		DailyRateAlertDaemon dailyAlertDaemon = new DailyRateAlertDaemon();
		
		dailyAlertDaemon.proccessEOD();
		
		Logger.log("2:Daemon5 Daemon started at " + (new Date()), "Daemon5Job.java", "Daemon5Job", null, Logger.INFO);		
	}

}
