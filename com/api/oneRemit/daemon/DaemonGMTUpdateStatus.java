package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.GMTUpdateTransactionStatus;

public class DaemonGMTUpdateStatus implements Job {
	
	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:DaemonGMTUpdateStatus Daemon started at " + (new Date()), "DaemonGMTUpdateStatus.java", "DaemonGMTUpdateStatus", null, Logger.INFO);

		//Start daemon
		try
		{
			GMTUpdateTransactionStatus gmtUpdateTransactionStatus = new GMTUpdateTransactionStatus();
			gmtUpdateTransactionStatus.processUpdateTransactionStatusDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DaemonGMTUpdateStatus", "DaemonGMTUpdateStatus.java", "DaemonGMTUpdateStatus", t, Logger.CRITICAL);
		}
		
		Logger.log("1:DaemonGMTUpdateStatus ended at " + (new Date()), "DaemonGMTUpdateStatus.java", "DaemonGMTUpdateStatus", null, Logger.INFO);
		
	}

}
