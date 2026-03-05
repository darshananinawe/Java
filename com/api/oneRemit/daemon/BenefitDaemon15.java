package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.BenefitPayStatusUpdateDaemon;
import com.api.remitGuru.component.util.CancelPendingTxnDaemon;
import com.api.remitGuru.component.util.Logger;

public class BenefitDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:Daemon15 BenefitDaemon15 started at " + (new Date()), "BenefitDaemon15.java", "TerrapayStatusUpdateDaemon15", null, Logger.INFO);
		
		Logger.log("1:Daemon15 Daemon started at " + (new Date()), "BenefitDaemon15.java", "BenefitDaemon15", null, Logger.INFO);

		//Start daemon
		try
		{
			BenefitPayStatusUpdateDaemon benefitdaemonStatus15 = new BenefitPayStatusUpdateDaemon();
			benefitdaemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
		
		Logger.log("1:Daemon15 ended at " + (new Date()), "BenefitDaemon15.java", "BenefitDaemon15", null, Logger.INFO);
		
		Logger.log("1:Daemon15 Daemon started at " + (new Date()), "BenefitDaemon15.java", "BenefitDaemon15", null, Logger.INFO);

		
		Logger.log("1:Daemon15  CancelPendingTxnDaemonDaemon started at " + (new Date()), "BenefitDaemon15.java", "BenefitDaemon15", null, Logger.INFO);

		//Start daemon
		try
		{
			CancelPendingTxnDaemon daemonStatus15 = new CancelPendingTxnDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling  CancelPendingTxnDaemon Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
		
		Logger.log("1:Daemon15  CancelPendingTxnDaemonDaemon ended at " + (new Date()), "BenefitDaemon15.java", "BenefitDaemon15", null, Logger.INFO);
		
	}
}
