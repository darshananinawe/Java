package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.domain.EODDaemon1230PMIST;
import com.api.remitGuru.component.util.Logger;

public class EODJob1230PMIST implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		// TODO Auto-generated method stub
		Logger.log("1:EODJobIcore Daemon started at " + (new Date()), "EODDaemon1230PMIST.java", "EODDaemon1230PMIST", null, Logger.INFO);

		//Start daemon
		try
		{
			EODDaemon1230PMIST eODDaemon1230PMIST = new EODDaemon1230PMIST();
			eODDaemon1230PMIST.proccessEOD();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling EODJobIcore", "EODDaemon1230PMIST.java", "EODDaemon1230PMIST", t, Logger.CRITICAL);
		}
		
		Logger.log("1:EODJobIcore ended at " + (new Date()), "EODDaemon1230PMIST.java", "EODDaemon1230PMIST", null, Logger.INFO);
		
	}

}
