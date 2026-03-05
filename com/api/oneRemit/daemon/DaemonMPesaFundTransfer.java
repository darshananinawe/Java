package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.MPesaFundTransfer;

public class DaemonMPesaFundTransfer implements Job {
	
	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:DaemonMPesaFundTransfer Daemon started at " + (new Date()), "DaemonMPesaFundTransfer.java", "DaemonMPesaFundTransfer", null, Logger.INFO);

		//Start daemon
		try
		{
			MPesaFundTransfer mpesaFundTransfer = new MPesaFundTransfer();
			mpesaFundTransfer.processMpesaFundTransferDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DaemonMPesaFundTransfer", "DaemonMPesaFundTransfer.java", "DaemonMPesaFundTransfer", t, Logger.CRITICAL);
		}
		
		Logger.log("1:DaemonMPesaFundTransfer ended at " + (new Date()), "DaemonMPesaFundTransfer.java", "DaemonMPesaFundTransfer", null, Logger.INFO);
		
	}

}
