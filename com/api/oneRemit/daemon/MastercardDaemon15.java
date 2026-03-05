package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.AccessAfricaStatusUpdateDaemon;
import com.api.remitGuru.component.util.DtbRecvStatusUpdateDaemon;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransfastRecvTxnStatusUpdateDaemon;

public class MastercardDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:TransfastSendStatusUpdateDaemon Daemon started at " + (new Date()), "MastercardDaemon15.java", "MastercardDaemon15", null, Logger.INFO);
		//Start daemon
		try
		{
			TransfastSendStatusUpdateDaemon daemonStatus15 = new TransfastSendStatusUpdateDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastSendStatusUpdateDaemon", "MastercardDaemon15.java", "MastercardDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("1:TransfastSendStatusUpdateDaemon ended at " + (new Date()), "MastercardDaemon15.java", "MastercardDaemon15", null, Logger.INFO);
		
		Logger.log("3:AccessAfricaStatusUpdateDaemon Daemon started at " + (new Date()), "MastercardDaemon15.java", "MastercardDaemon15", null, Logger.INFO);

		//Start daemon
		try
		{
			AccessAfricaStatusUpdateDaemon daemonStatus15 = new AccessAfricaStatusUpdateDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling AccessAfricaStatusUpdateDaemon", "MastercardDaemon15.java", "MastercardDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("3:AccessAfricaStatusUpdateDaemon ended at " + (new Date()), "MastercardDaemon15.java", "MastercardDaemon15", null, Logger.INFO);
		
		
		//Start daemon-DTBK
		try
		{
			DtbRecvStatusUpdateDaemon daemonStatus15 = new DtbRecvStatusUpdateDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DtbRecvStatusUpdateDaemon", "MastercardDaemon15.java", "MastercardDaemon15", t, Logger.CRITICAL);
		}
				
		Logger.log("3:DtbRecvStatusUpdateDaemon ended at " + (new Date()), "MastercardDaemon15.java", "MastercardDaemon15", null, Logger.INFO);
				
		
		Logger.log("4:TransfastRecvTxnStatusUpdateDaemon Daemon started at " + (new Date()), "AccessAfricaMCDaemon15.java", "AccessAfricaMCDaemon15", null, Logger.INFO);
		
		//Start daemon
		try
		{
			TransfastRecvTxnStatusUpdateDaemon daemonStatus15 = new TransfastRecvTxnStatusUpdateDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastRecvTxnStatusUpdateDaemon", "AccessAfricaMCDaemon15.java", "AccessAfricaMCDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("4:TransfastRecvTxnStatusUpdateDaemon ended at " + (new Date()), "AccessAfricaMCDaemon15.java", "AccessAfricaMCDaemon15", null, Logger.INFO);
	}
}
