package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.FDBSFTPDaemon;
import com.api.remitGuru.component.util.Logger;

public class FDBDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:FDBDaemon15 Daemon started at " + (new Date()), "FDBDaemon15.java", "FDBDaemon15", null, Logger.INFO);

		//Start daemon
		try
		{
			FDBSFTPDaemon daemon15 = new FDBSFTPDaemon();
			daemon15.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling FDBDaemon15", "FDBDaemon15.java", "FDBDaemon15", t, Logger.CRITICAL);
		}

		Logger.log("6:FDBDaemon15 ended at " + (new Date()), "FDBDaemon15.java", "FDBDaemon15", null, Logger.INFO);
	}

}
