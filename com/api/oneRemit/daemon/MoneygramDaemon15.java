package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.HblStatusUpdateDaemon;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.MoneygramCommitDaemon;
import com.api.remitGuru.component.util.MoneygramRateDaemon;
import com.api.remitGuru.component.util.MoneygramStatusUpdateDaemon;

public class MoneygramDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:Daemon15 MoneygramRateDaemon started at " + (new Date()), "MoneygramDaemon15.java", "MoneygramDaemon15", null, Logger.INFO);
		
		//Start daemon
		try
		{
			MoneygramRateDaemon daemonStatus15 = new MoneygramRateDaemon();
			daemonStatus15.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling  MoneygramRateDaemon Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}	
	
		Logger.log("1:Daemon15 MoneygramRateDaemon ended at " + (new Date()), "MoneygramDaemon15.java", "MoneygramDaemon15", null, Logger.INFO);
			
		
		Logger.log("2:Daemon15 MoneygramCommitDaemon started at " + (new Date()), "MoneygramDaemon15.java", "MoneygramDaemon15", null, Logger.INFO);
		//Start daemon
		try
		{
			MoneygramCommitDaemon daemonStatus15 = new MoneygramCommitDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling  MoneygramCommitDaemon Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}	
	
		Logger.log("2: Daemon15 MoneygramCommitDaemon ended at " + (new Date()), "MoneygramDaemon15.java", "MoneygramDaemon15", null, Logger.INFO);
		
		
		Logger.log("3:Daemon15 MoneygramStatusUpdateDaemon started at " + (new Date()), "MoneygramDaemon15.java", "MoneygramDaemon15", null, Logger.INFO);
		try
		{
			MoneygramStatusUpdateDaemon daemonStatus15 = new MoneygramStatusUpdateDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling  MoneygramStatusUpdateDaemon Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}	
	
		Logger.log("3:Daemon15 MoneygramStatusUpdateDaemon ended at " + (new Date()), "MoneygramDaemon15.java", "MoneygramDaemon15", null, Logger.INFO);
	
		/*
		Logger.log("5:Daemon15 MoneygramUploadHoldTxnDtls started at " + (new Date()), "MoneygramDaemon15.java", "MoneygramDaemon15", null, Logger.INFO);
		try
		{
			MoneygramUploadHoldTxnDtls daemonStatus15 = new MoneygramUploadHoldTxnDtls();
			daemonStatus15.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling  MoneygramUploadHoldTxnDtls Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}	
	
		Logger.log("5:Daemon15 MoneygramUploadHoldTxnDtls ended at " + (new Date()), "MoneygramDaemon15.java", "MoneygramDaemon15", null, Logger.INFO);
		 */
		
		Logger.log("5:Daemon15 HblStatusUpdateDaemon started at " + (new Date()), "MoneygramDaemon15.java", "HBLDaemon15", null, Logger.INFO);
		try
		{
			HblStatusUpdateDaemon daemonStatus15 = new HblStatusUpdateDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling  HblStatusUpdateDaemon Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}	
	
		Logger.log("5:Daemon15 HblStatusUpdateDaemon ended at " + (new Date()), "MoneygramDaemon15.java", "HBLDaemon15", null, Logger.INFO);

	}
}
