package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.KCBCurrencyExRate;

public class DaemonKCBCurrencyExRate implements Job {
	
	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:DaemonKCBCurrencyExRate Daemon started at " + (new Date()), "DaemonKCBCurrencyExRate.java", "DaemonKCBCurrencyExRate", null, Logger.INFO);

		//Start daemon
		try
		{
			KCBCurrencyExRate kcbCurrencyExRate = new KCBCurrencyExRate();
			kcbCurrencyExRate.processGetCurrencryExRateDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DaemonKCBCurrencyExRate", "DaemonKCBCurrencyExRate.java", "DaemonKCBCurrencyExRate", t, Logger.CRITICAL);
		}
		
		Logger.log("1:DaemonKCBCurrencyExRate ended at " + (new Date()), "DaemonKCBCurrencyExRate.java", "DaemonKCBCurrencyExRate", null, Logger.INFO);
		
	}

}
