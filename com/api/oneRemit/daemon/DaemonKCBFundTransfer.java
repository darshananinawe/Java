package com.api.oneRemit.daemon;


import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.KCBFundTransfer;

public class DaemonKCBFundTransfer implements Job {
	
	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:DaemonKCBFundTransfer Daemon started at " + (new Date()), "DaemonKCBFundTransfer.java", "DaemonKCBFundTransfer", null, Logger.INFO);

		//Start daemon
		try
		{
			KCBFundTransfer kcbFundTransfer = new KCBFundTransfer();
			kcbFundTransfer.processKcbFundTransferDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DaemonKCBFundTransfer", "DaemonKCBFundTransfer.java", "DaemonKCBFundTransfer", t, Logger.CRITICAL);
		}
		
		Logger.log("1:DaemonKCBFundTransfer ended at " + (new Date()), "DaemonKCBFundTransfer.java", "DaemonKCBFundTransfer", null, Logger.INFO);
		
	}

}
