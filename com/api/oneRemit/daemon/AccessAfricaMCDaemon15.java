
package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.DownloadReceiveTransactionDaemon;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransfastProcessReceiveTransactionDaemon;
import com.api.remitGuru.component.util.TransfastProcessReceiveTransactionDaemonDTB;


public class AccessAfricaMCDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:DownloadReceiveTransactionDaemon Daemon started at " + (new Date()), "AccessAfricaMCDaemon15.java", "AccessAfricaMCDaemon15", null, Logger.INFO);

		try
		{
			DownloadReceiveTransactionDaemon daemonRate08 = new DownloadReceiveTransactionDaemon();
			daemonRate08.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DownloadReceiveTransactionDaemon", "AccessAfricaMCDaemon15.java", "AccessAfricaMCDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("1:DownloadReceiveTransactionDaemon ended at " + (new Date()), "AccessAfricaMCDaemon15.java", "AccessAfricaMCDaemon15", null, Logger.INFO);
		
		
		Logger.log("2:TransfastProcessReceiveTransactionDaemon Daemon started at " + (new Date()), "AccessAfricaMCDaemon15.java", "AccessAfricaMCDaemon15", null, Logger.INFO);
		
		
		//Start daemon
		try
		{
			TransfastProcessReceiveTransactionDaemon daemonStatus15 = new TransfastProcessReceiveTransactionDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastProcessReceiveTransactionDaemon", "AccessAfricaMCDaemon15.java", "AccessAfricaMCDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("2:TransfastProcessReceiveTransactionDaemon ended at " + (new Date()), "AccessAfricaMCDaemon15.java", "AccessAfricaMCDaemon15", null, Logger.INFO);
	
		//Start daemon
		try
		{
			TransfastProcessReceiveTransactionDaemonDTB daemonStatus15 = new TransfastProcessReceiveTransactionDaemonDTB();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastProcessReceiveTransactionDaemonDTB", "AccessAfricaMCDaemon15.java", "AccessAfricaMCDaemon15", t, Logger.CRITICAL);
		}
				
		Logger.log("2:TransfastProcessReceiveTransactionDaemonDTB ended at " + (new Date()), "AccessAfricaMCDaemon15.java", "AccessAfricaMCDaemon15", null, Logger.INFO);
			
	}
}