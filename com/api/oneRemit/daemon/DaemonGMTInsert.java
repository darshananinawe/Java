package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.GMTInsertTransaction;

public class DaemonGMTInsert implements Job {
	
	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:DaemonGMTInsert Daemon started at " + (new Date()), "DaemonGMTInsert.java", "DaemonGMTInsert", null, Logger.INFO);

		//Start daemon
		try
		{
			GMTInsertTransaction gmtInsertTransaction = new GMTInsertTransaction();
			gmtInsertTransaction.processInsertDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DaemonGMTInsert", "DaemonGMTInsert.java", "DaemonGMTInsert", t, Logger.CRITICAL);
		}
		
		Logger.log("1:DaemonGMTInsert ended at " + (new Date()), "DaemonGMTInsert.java", "DaemonGMTInsert", null, Logger.INFO);
		
	}

}
