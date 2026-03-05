package com.api.remitGuru.component.domain;

import java.text.SimpleDateFormat;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.IcoreCifCreationDaemon;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class EODDaemon1230PMIST {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	StringBuffer logger = new StringBuffer("");

	RGUtil rgUtil = new RGUtil();

	/**
	 * Default no parameter constructor
	 */

	public EODDaemon1230PMIST() {

		repository = new SQLRepository();
	}

	public void proccessEOD()
	{
		String daemon = "0";

		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();

		String datetime = bartDateFormat.format(currdt);

		EODDaemon1230PMIST eodDaemon = new EODDaemon1230PMIST();

		eodDaemon.logger.append("\nSummary --> Start time : " + datetime);

		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? ""
				: EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");// ",RG,ONECARD,YR,AR,RXM,";

		try {
			if (!activeGroupIds.equals(""))
			{
				String[] grpArr = activeGroupIds.split(",");
				for (int i = 1; i < grpArr.length; i++)
				{
					Logger.log("Daemon started at : " + datetime + " for groupId : " + ((String) grpArr[i]),
							"EODDaemon1230PMIST.java", "EODDaemon1230PMIST", null, Logger.INFO, ((String) grpArr[i]));

					try 
					{
						if ("ICA".equals((String) grpArr[i])) 
						{
							try 
							{
								daemon = "1";
								Logger.log("icoreCifCreationDaemon call start for groupId : " + ((String) grpArr[i]),
										"EODDaemon1230PMIST.java", "EODDaemon1230PMIST", null, Logger.INFO,
										((String) grpArr[i]));

								IcoreCifCreationDaemon icoreCifCreationDaemon = new IcoreCifCreationDaemon();

								icoreCifCreationDaemon.callCIFCreationIntegration((String) grpArr[i]);
							} 
							catch (Throwable t) 
							{
								Logger.log(
										"Error while calling callCiffCreationIntegration for groupId :"
												+ ((String) grpArr[i]) + " at Daemon : " + daemon,
										"EODDaemon1230PMIST.java", "EODDaemon1230PMIST", t, Logger.CRITICAL,
										(String) grpArr[i]);
							}
						}

					} 
					catch (Throwable t) 
					{
						Logger.log(
								"Error in starting EODDaemon1230PMIST Daemon for groupId :" + ((String) grpArr[i])
										+ " at Daemon : " + daemon,
								"EODDaemon1230PMIST.java", "EODDaemon1230PMIST", t, Logger.CRITICAL,
								(String) grpArr[i]);
					}

					eodDaemon.logger.append("\n\n\nEnd Time : " + datetime);

					Logger.log("GroupID : " + ((String) grpArr[i]) + "\n " + eodDaemon.logger.toString(),
							"EODDaemon1230PMIST.java", "EODDaemon1230PMIST", null, Logger.INFO, (String) grpArr[i]);
				}
			}
			else 
			{
				Logger.log("No active groupId found", "EODDaemon1230PMIST.java", "EODDaemon1230PMIST", null,
						Logger.INFO);
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "EODDaemon1230PMIST.java",
					"EODDaemon1230PMIST", t, Logger.CRITICAL);
		}
	}
}