package com.api.oneRemit.daemon;

import java.util.Date;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransfastBankBranchDaemon;
import com.api.remitGuru.component.util.TransfastBankDaemon;
import com.api.remitGuru.component.util.TransfastCitiesDaemon;
import com.api.remitGuru.component.util.TransfastOccupationDaemon;
import com.api.remitGuru.component.util.TransfastPurposeDaemon;
import com.api.remitGuru.component.util.TransfastStateDaemon;



public class MastercardCatalogDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		
		Logger.log("MastercardCatalogDaemon15 Daemon started at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);

		// TransfastStateDaemon
		Logger.log("1: TransfastStateDaemon Started at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);
		try
		{
			TransfastStateDaemon daemonObj = new TransfastStateDaemon();
			daemonObj.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastStateDaemon", "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", t, Logger.CRITICAL);
		}
		Logger.log("1: TransfastStateDaemon ended at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);

		
		// TransfastCitiesDaemon
		Logger.log("2: TransfastCitiesDaemon Started at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);
		try
		{
			TransfastCitiesDaemon daemonObj = new TransfastCitiesDaemon();
			daemonObj.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastCitiesDaemon", "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", t, Logger.CRITICAL);
		}
		Logger.log("2: TransfastCitiesDaemon ended at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);

		
		// TransfastOccupationDaemon
		Logger.log("3: TransfastOccupationDaemon Started at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);
		try
		{
			TransfastOccupationDaemon daemonObj = new TransfastOccupationDaemon();
			daemonObj.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastOccupationDaemon", "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", t, Logger.CRITICAL);
		}
		Logger.log("3: TransfastOccupationDaemon ended at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);

		
		// TransfastPurposeDaemon
		Logger.log("4: TransfastPurposeDaemon Started at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);
		try
		{
			TransfastPurposeDaemon daemonObj = new TransfastPurposeDaemon();
			daemonObj.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastPurposeDaemon", "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", t, Logger.CRITICAL);
		}
		Logger.log("4: TransfastPurposeDaemon ended at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);

		
		// TransfastBankDaemon
		Logger.log("5: TransfastBankDaemon Started at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);
		try
		{
			TransfastBankDaemon daemonObj = new TransfastBankDaemon();
			daemonObj.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastBankDaemon", "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", t, Logger.CRITICAL);
		}
		Logger.log("5: TransfastBankDaemon ended at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);

		
		// TransfastBankBranchDaemon
		Logger.log("6: TransfastBankBranchDaemon Started at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);
		try
		{
			TransfastBankBranchDaemon daemonObj = new TransfastBankBranchDaemon();
			daemonObj.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling TransfastBankBranchDaemon", "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", t, Logger.CRITICAL);
		}
		Logger.log("6: TransfastBankBranchDaemon ended at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);

		Logger.log("MastercardCatalogDaemon15 Daemon Ended at " + (new Date()), "MastercardCatalogDaemon15.java", "MastercardCatalogDaemon15", null, Logger.INFO);
	}
}
