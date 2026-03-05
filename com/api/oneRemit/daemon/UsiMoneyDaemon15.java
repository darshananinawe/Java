package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.UsiMoneyRateDaemon;
import com.api.remitGuru.component.util.UsiMoneyStatusUpdateDaemon;

public class UsiMoneyDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:UsiMoneyRateDaemon Daemon started at " + (new Date()), "UsiMoneyDaemon15.java", "UsiMoneyDaemon15", null, Logger.INFO);

		try
		{
			UsiMoneyRateDaemon daemonRate08 = new UsiMoneyRateDaemon();
			daemonRate08.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "UsiMoneyDaemon15.java", "UsiMoneyDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("1:UsiMoneyRateDaemon ended at " + (new Date()), "UsiMoneyDaemon15.java", "UsiMoneyDaemon15", null, Logger.INFO);
		
		
		Logger.log("2:UsiMoneyStatusUpdateDaemon Daemon started at " + (new Date()), "UsiMoneyDaemon15.java", "UsiMoneyDaemon15", null, Logger.INFO);

		try
		{
			UsiMoneyStatusUpdateDaemon daemonRate08 = new UsiMoneyStatusUpdateDaemon();
			daemonRate08.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "UsiMoneyDaemon15.java", "UsiMoneyDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("2:UsiMoneyStatusUpdateDaemon ended at " + (new Date()), "UsiMoneyDaemon15.java", "UsiMoneyDaemon15", null, Logger.INFO);
		
	}
}
