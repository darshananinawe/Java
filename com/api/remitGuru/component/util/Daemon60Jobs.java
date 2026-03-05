package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;

import com.api.remitGuru.web.controller.AlfanowDaemonsController;

public class Daemon60Jobs 
{	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	
	StringBuffer logger = new StringBuffer("");
	
	public void processDaemon() 
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		Daemon60Jobs daemon60 = new Daemon60Jobs();
		
		daemon60.logger.append("\nSummary --> Start time : " + datetime);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		String ACTIVE_VIAMERICAS = EnvProperties.getPropertyValue("ACTIVE_VIAMERICAS") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_VIAMERICAS");
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				
				for(int i=1 ; i < grpArr.length; i++)
				{			
					Logger.log("Daemon started at : " + datetime +" for groupId : " + ((String)grpArr[i]), "Daemon60Jobs.java", "Daemon60Jobs", null, Logger.INFO, ((String)grpArr[i]));
					
					if(null != ((String)grpArr[i]) && null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+((String)grpArr[i]).toUpperCase()+",") > -1)
					{
						try
						{
							daemon = "1";
							ViAmericaDeamon viAmericaDeamon =  new ViAmericaDeamon();
													
							if("C2R".equals(((String)grpArr[i])))
							{
								Logger.log("C2R Daemon started at : " + datetime +" for groupId : " + ((String)grpArr[i]), "Daemon60Jobs.java", "Daemon60Jobs", null, Logger.INFO, ((String)grpArr[i]));
								
								viAmericaDeamon.callViaStatusAPI1(((String)grpArr[i]),"101"); // This daemone for get book transaction status from Via and update
								
								Logger.log("C2R Daemon ends at : " + datetime +" for groupId : " + ((String)grpArr[i]), "Daemon60Jobs.java", "Daemon60Jobs", null, Logger.INFO, ((String)grpArr[i]));
							}
							else if("ALN".equals(((String)grpArr[i]))){
								AlfanowDaemonsController alfanowDaemon =  new AlfanowDaemonsController();
								alfanowDaemon.callGetTxnHistoryCount(((String)grpArr[i]), 120);
							}
							else 
							{
								Logger.log("VIA Daemon started at : " + datetime +" for groupId : " + ((String)grpArr[i]), "Daemon60Jobs.java", "Daemon60Jobs", null, Logger.INFO, ((String)grpArr[i]));
								
								viAmericaDeamon.callViaStatusAPI(((String)grpArr[i]),"101"); // This daemone for get book transaction status from Via and update
								
								Logger.log("VIA Daemon ends at : " + datetime +" for groupId : " + ((String)grpArr[i]), "Daemon60Jobs.java", "Daemon60Jobs", null, Logger.INFO, ((String)grpArr[i]));
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon60Jobs.java", "Daemon60Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					try
					{	
						ViAmericaDeamon viAmericaDeamon =  new ViAmericaDeamon();
						
						Logger.log("SINGX Daemon started at : " + datetime +" for groupId : " + ((String)grpArr[i]), "Daemon60Jobs.java", "Daemon60Jobs", null, Logger.INFO, ((String)grpArr[i]));
						viAmericaDeamon.callSingxStatusAPI(((String)grpArr[i]),"152");
						
						viAmericaDeamon.callSingxStatusAPI(((String)grpArr[i]),"101");
						
						viAmericaDeamon.callSingxStatusAPI(((String)grpArr[i]),"202");

						Logger.log("SINGX Daemon ends at : " + datetime +" for groupId : " + ((String)grpArr[i]), "Daemon60Jobs.java", "Daemon60Jobs", null, Logger.INFO, ((String)grpArr[i]));
					}
					catch(Throwable t)
					{
						Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon60Jobs.java", "Daemon60Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
					}
					
					Logger.log("Daemon ends at : " + datetime +" for groupId : " + ((String)grpArr[i]), "Daemon60Jobs.java", "Daemon60Jobs", null, Logger.INFO, ((String)grpArr[i]));
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "Daemon60Jobs.java", "Daemon60Jobs", t, Logger.CRITICAL);
		}
	}
}
