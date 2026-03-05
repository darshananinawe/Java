package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransfastBankBranchDaemon;
import com.api.remitGuru.component.util.TransfastBankDaemon;
import com.api.remitGuru.component.util.TransfastCitiesDaemon;
import com.api.remitGuru.component.util.TransfastStateDaemon;

public class TransfastMasterDataDaemon30 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:TransfastStateDaemon Daemon started at " + (new Date()), "TransfastMasterDataDaemon30.java", "TransfastMasterDataDaemon30", null, Logger.INFO);

		try
		{
			TransfastStateDaemon daemonRate08 = new TransfastStateDaemon();
			daemonRate08.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastStateDaemon", "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
		}
		
		Logger.log("1:TransfastStateDaemon ended at " + (new Date()), "TransfastMasterDataDaemon30.java", "TransfastMasterDataDaemon30", null, Logger.INFO);
		
		Logger.log("2:TransfastCitiesDaemon Daemon started at " + (new Date()), "TransfastMasterDataDaemon30.java", "TransfastMasterDataDaemon30", null, Logger.INFO);

		//Start daemon
		try
		{
			TransfastCitiesDaemon daemonStatus15 = new TransfastCitiesDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastCitiesDaemon", "TransfastMasterDataDaemon30.java", "TransfastMasterDataDaemon30", t, Logger.CRITICAL);
		}
		
		Logger.log("2:TransfastCitiesDaemon ended at " + (new Date()), "TransfastMasterDataDaemon30.java", "TransfastMasterDataDaemon30", null, Logger.INFO);
		
		Logger.log("3:TransfastBankDaemon Daemon started at " + (new Date()), "TransfastMasterDataDaemon30.java", "TransfastMasterDataDaemon30", null, Logger.INFO);

		//Start daemon
		try
		{
			TransfastBankDaemon daemonStatus15 = new TransfastBankDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastBankDaemon", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
		}
		
		Logger.log("3:TransfastBankDaemon ended at " + (new Date()), "TransfastMasterDataDaemon30.java", "TransfastMasterDataDaemon30", null, Logger.INFO);
		
		Logger.log("4:TransfastBankBranchDaemon Daemon started at " + (new Date()), "TransfastMasterDataDaemon30.java", "TransfastMasterDataDaemon30", null, Logger.INFO);

		//Start daemon
		try
		{
			TransfastBankBranchDaemon daemonStatus15 = new TransfastBankBranchDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastBankBranchDaemon", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
		}
		
		Logger.log("3:TransfastBankBranchDaemon ended at " + (new Date()), "TransfastMasterDataDaemon30.java", "TransfastMasterDataDaemon30", null, Logger.INFO);
	}
}