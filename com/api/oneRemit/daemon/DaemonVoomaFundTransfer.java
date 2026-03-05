package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.VoomaFundTransfer;

public class DaemonVoomaFundTransfer implements Job {
	
	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:DaemonVoomaFundTransfer Daemon started at " + (new Date()), "DaemonVoomaFundTransfer.java", "DaemonVoomaFundTransfer", null, Logger.INFO);

		//Start daemon
		try
		{
			VoomaFundTransfer voomaFundTransfer = new VoomaFundTransfer();
			voomaFundTransfer.processVoomaFundTransferDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DaemonVoomaFundTransfer", "DaemonVoomaFundTransfer.java", "DaemonVoomaFundTransfer", t, Logger.CRITICAL);
		}
		
		Logger.log("1:DaemonVoomaFundTransfer ended at " + (new Date()), "DaemonVoomaFundTransfer.java", "DaemonVoomaFundTransfer", null, Logger.INFO);
		
	}

}
