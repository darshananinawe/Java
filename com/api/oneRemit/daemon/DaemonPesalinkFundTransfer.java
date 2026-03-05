package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.PesalinkFundTransfer;

public class DaemonPesalinkFundTransfer implements Job {
	
	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:DaemonPesalinkFundTransfer Daemon started at " + (new Date()), "DaemonPesalinkFundTransfer.java", "DaemonPesalinkFundTransfer", null, Logger.INFO);

		//Start daemon
		try
		{
			PesalinkFundTransfer pesalinkFundTransfer = new PesalinkFundTransfer();
			pesalinkFundTransfer.processPesalinkFundTransferDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DaemonPesalinkFundTransfer", "DaemonPesalinkFundTransfer.java", "DaemonPesalinkFundTransfer", t, Logger.CRITICAL);
		}
		
		Logger.log("1:DaemonPesalinkFundTransfer ended at " + (new Date()), "DaemonPesalinkFundTransfer.java", "DaemonPesalinkFundTransfer", null, Logger.INFO);
		
	}

}
