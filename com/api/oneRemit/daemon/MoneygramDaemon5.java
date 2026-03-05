package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.MoneygramUpdateHoldTransactionDaemon;

public class MoneygramDaemon5 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:Daemon5 MoneygramUpdateHoldTransactionDaemon started at " + (new Date()), "MoneygramDaemon5.java", "MoneygramDaemon5", null, Logger.INFO);
		try
		{
			MoneygramUpdateHoldTransactionDaemon daemonStatus15 = new MoneygramUpdateHoldTransactionDaemon();
			daemonStatus15.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling  MoneygramStatusUpdateDaemon Daemon_5", "Daemon5Job.java", "Daemon5Job", t, Logger.CRITICAL);
		}	
	
		Logger.log("1:Daemon5 MoneygramUpdateHoldTransactionDaemon ended at " + (new Date()), "MoneygramDaemon5.java", "MoneygramDaemon5", null, Logger.INFO);
		
	}
}
