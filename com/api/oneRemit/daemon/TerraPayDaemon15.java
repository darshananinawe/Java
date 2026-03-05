package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TerrapayRateDaemon;
import com.api.remitGuru.component.util.TerrapayStatusUpdateDaemon;

public class TerraPayDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:Daemon15 TerrapayRateDaemon started at " + (new Date()), "TerraPayDaemon15.java", "TerraPayDaemon15", null, Logger.INFO);
		
		//Start daemon
		try
		{
			TerrapayRateDaemon daemonStatus15 = new TerrapayRateDaemon();
			daemonStatus15.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling  TerrapayRateDaemon Daemon_15", "TerraPayDaemon15.java", "TerraPayDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("1:Daemon15 TerrapayRateDaemon ended at " + (new Date()), "TerraPayDaemon15.java", "TerraPayDaemon15", null, Logger.INFO);
		
		Logger.log("2:Daemon15 TerrapayStatusUpdateDaemon started at " + (new Date()), "TerraPayDaemon15.java", "TerraPayDaemon15", null, Logger.INFO);
		
		//Start daemon
		try
		{
			TerrapayStatusUpdateDaemon daemonStatus15 = new TerrapayStatusUpdateDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling  TerrapayStatusUpdateDaemon Daemon_15", "TerraPayDaemon15.java", "TerraPayDaemon15", t, Logger.CRITICAL);
		}	
	
		Logger.log("2:Daemon15 TerrapayStatusUpdateDaemon ended at " + (new Date()), "TerraPayDaemon15.java", "TerraPayDaemon15", null, Logger.INFO);
		
	}

}
