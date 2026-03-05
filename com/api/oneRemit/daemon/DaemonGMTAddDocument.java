package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.GMTAddDocument;

public class DaemonGMTAddDocument implements Job {
	
	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:GMTAddDocument Daemon started at " + (new Date()), "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO);

		//Start daemon
		try
		{
			GMTAddDocument gmtAddDocument = new GMTAddDocument();
			gmtAddDocument.processAddDocumentDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling GMTAddDocument", "GMTAddDocument.java", "GMTAddDocument", t, Logger.CRITICAL);
		}
		
		Logger.log("1:GMTAddDocument ended at " + (new Date()), "GMTAddDocument.java", "GMTAddDocument", null, Logger.INFO);
		
	}

}
