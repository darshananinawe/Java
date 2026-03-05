package com.api.oneRemit.daemon;

import java.util.Date;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.api.remitGuru.component.util.DTBRateDaemon;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransfastRateDaemon;
import com.api.remitGuru.component.util.TransfastStatusUpdateDaemon;
import com.api.remitGuru.component.util.complianceReleaseTxnDeamon;
import com.api.remitGuru.component.util.complianceStatusUpdateDeamon;

public class TransfastDaemon15 implements Job {

	@Override
	public void execute(JobExecutionContext arg0) throws JobExecutionException {
		
		Logger.log("1:Daemon15 Daemon started at " + (new Date()), "TransfastDaemon15.java", "TransfastDaemon15", null, Logger.INFO);

		try
		{
			TransfastRateDaemon daemonRate08 = new TransfastRateDaemon();
			daemonRate08.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "TransfastDaemon15.java", "TransfastDaemon15", t, Logger.CRITICAL);
		}
		
		Logger.log("1:Daemon15 ended at " + (new Date()), "TransfastDaemon15.java", "TransfastDaemon15", null, Logger.INFO);
		
		
		//Start daemon
		try
		{
			DTBRateDaemon daemonStatus15 = new DTBRateDaemon();
			daemonStatus15.processDaemon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
				
		Logger.log("1:DTBRateDaemon Daemon15 ended at " + (new Date()), "complianceStatusUpdateDeamon15.java", "complianceStatusUpdateDeamon15", null, Logger.INFO);
				
		//Start daemon
		try
		{
			TransfastStatusUpdateDaemon daemonStatus15 = new TransfastStatusUpdateDaemon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling Daemon_15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
		
		Logger.log("1:Daemon15 ended at " + (new Date()), "complianceStatusUpdateDeamon15.java", "complianceStatusUpdateDeamon15", null, Logger.INFO);
		
		//Start daemon
		try
		{
			complianceStatusUpdateDeamon daemonStatus15 = new complianceStatusUpdateDeamon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling complianceStatusUpdateDeamon15", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
		
		Logger.log("1:Daemon15 ended at " + (new Date()), "TransfastDaemon15.java", "TransfastDaemon15", null, Logger.INFO);
		
		
		//Start daemon-DTB ONLY
		/*
		try
		{
			DtbIFTChargeDaemon daemonStatus16 = new DtbIFTChargeDaemon();
			daemonStatus16.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DtbIFTChargeDaemon", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
						
		Logger.log("1:DtbIFTChargeDaemon Daemon15 ended at " + (new Date()), "TransfastDaemon15.java", "TransfastDaemon15", null, Logger.INFO);
		
		
		try
		{
			DtbNTBCustomerWorldCheckDaemon daemonStatus17 = new DtbNTBCustomerWorldCheckDaemon();
			daemonStatus17.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling DtbNTBCustomerWorldCheckDaemon", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
						
		Logger.log("1:DtbNTBCustomerWorldCheckDaemon Daemon15 ended at " + (new Date()), "TransfastDaemon15.java", "TransfastDaemon15", null, Logger.INFO);
		*/
		//Start daemon -DTB ONLY 
		try
		{
			complianceReleaseTxnDeamon daemonStatus15 = new complianceReleaseTxnDeamon();
			daemonStatus15.processDeamon();
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling complianceReleaseTxnDeamon", "Daemon15Job.java", "Daemon15Job", t, Logger.CRITICAL);
		}
				
		Logger.log("1:complianceReleaseTxnDeamon Daemon15 ended at " + (new Date()), "TransfastDaemon15.java", "TransfastDaemon15", null, Logger.INFO);
				
	}
}