package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Daemon15Jobs;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.MCBCardRatePullDaemon;
import com.api.remitGuru.component.util.MCBPaymentStatusAPIDaemon;
import com.api.remitGuru.component.util.TerrapayRateDaemon;
import com.api.remitGuru.component.util.ViamericaRateDaemon;
import com.api.remitGuru.component.util.WiseRateDaemon;

public class Daemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:Daemon15 Daemon started at " + (new Date()), "Daemon15Job.java", "Daemon15Job", null, Logger.INFO);

		//Start daemon
		try
		{
			Daemon15Jobs daemon15 = new Daemon15Jobs();
			daemon15.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
		
		Logger.log("1:Daemon15 ended at " + (new Date()), "Daemon15Job.java", "Daemon15Job", null, Logger.INFO);
		
		Logger.log("2:Daemon15 started at " + (new Date()), "Daemon15Job.java", "Daemon15Job", null, Logger.INFO);
		
		//Start daemon for Viamerica rate update
		try
		{
			ViamericaRateDaemon daemonStatus15 = new ViamericaRateDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling ViamericaRateDaemon Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
		
		Logger.log("2:Daemon15 ended at " + (new Date()), "Daemon15Job.java", "Daemon15Job", null, Logger.INFO);
		
		Logger.log("3:Daemon15 started at " + (new Date()), "Daemon15Job.java", "Daemon15Job", null, Logger.INFO);
		
		//Start daemon for Wise rate update
		try
		{
			WiseRateDaemon daemonStatus15 = new WiseRateDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling WiseRateDaemon Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
		
		Logger.log("3:Daemon15 ended at " + (new Date()), "Daemon15Job.java", "Daemon15Job", null, Logger.INFO);		
		
		//Start daemon for MasterCard Card Rate Pull Rate update
		try
		{
			MCBCardRatePullDaemon daemonMcbCardRate15 = new MCBCardRatePullDaemon();
			daemonMcbCardRate15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling MCBCardRatePullDaemon Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
		
		Logger.log("4:Daemon15 ended at " + (new Date()), "Daemon15Job.java", "Daemon15Job", null, Logger.INFO);
		
		//Start daemon for MasterCard Payment Status update
		try
		{
			MCBPaymentStatusAPIDaemon daemonMcbPaymentStatus15 = new MCBPaymentStatusAPIDaemon();
			daemonMcbPaymentStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling MCBCardRatePullDaemon Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
		
		Logger.log("5:Daemon15 ended at " + (new Date()), "Daemon15Job.java", "Daemon15Job", null, Logger.INFO);
		
		//Start daemon
		
		Logger.log("6:Daemon15 ended at " + (new Date()), "Daemon15Job.java", "Daemon15Job", null, Logger.INFO);
		try
		{
			TerrapayRateDaemon daemonStatus15 = new TerrapayRateDaemon();
			daemonStatus15.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling  TerrapayRateDaemon Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
		Logger.log("6:Daemon15 ended at " + (new Date()), "Daemon15Job.java", "Daemon15Job", null, Logger.INFO);
	}
}
