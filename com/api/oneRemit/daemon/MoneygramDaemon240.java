package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.MoneygramUploadHoldTxnDtls;

public class MoneygramDaemon240 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		
		Logger.log("1:Daemon240 MoneygramUploadHoldTxnDtls started at " + (new Date()), "MoneygramDaemon240.java", "MoneygramDaemon240", null, Logger.INFO);
		try
		{
			MoneygramUploadHoldTxnDtls daemonStatus15 = new MoneygramUploadHoldTxnDtls();
			daemonStatus15.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling  MoneygramUploadHoldTxnDtls Daemon_15", "MoneygramDaemon240.java", "MoneygramDaemon240", t, Logger.CRITICAL);
		}	
	
		Logger.log("1:Daemon240 MoneygramUploadHoldTxnDtls ended at " + (new Date()), "MoneygramDaemon240.java", "MoneygramDaemon240", null, Logger.INFO);
				
	}
}
