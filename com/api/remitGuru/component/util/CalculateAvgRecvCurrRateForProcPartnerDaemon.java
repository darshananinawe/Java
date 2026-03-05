package com.api.remitGuru.component.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class CalculateAvgRecvCurrRateForProcPartnerDaemon {

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	public CalculateAvgRecvCurrRateForProcPartnerDaemon() {
		repository = new SQLRepository();
	}

	public void callRateAgentAvgRateDaemon(String groupId,String userId,String recvCuntCode,String recvCurrCode) {
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try {
			daemonResult = checkDaemonStatus(groupId, "RECV_AGENT_RATE_FETCH_DAEMON");
		} catch (Exception e) {
			Logger.log("RECV_AGENT_RATE_FETCH_DAEMON () >> Exception in checking Daemon Status groupId : " + groupId, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && daemonResult.size() > 0) {
			for (int i = 0; i < daemonResult.size(); i++) {
				String temp[] = (String[]) daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("RECV_AGENT_RATE_FETCH_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO, groupId);

		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) {
			
			/****** Code for MANUAL START HERE *****/

			try {
						ArrayList recvCurrList = new ArrayList();
						ArrayList recvCurrList1 = new ArrayList();
						

						try
						{
							recvCurrList1 = getRecvCurrencyForManualRate("ALN","MANUAL");
							Logger.log("recvCurrList size : " + recvCurrList1.size(), "callGetRateDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in recvCurrList()  ", "callGetRateDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
						}
						
						//recvCurrList1 6
						
						if(recvCurrList1 != null && recvCurrList1.size() > 0)
						{
							String recvCurrencyCode = "", processingPartner = "",interimRecvconvRate="", recvCountryCode = "",cntName=""; 

							for(int y=0;y<recvCurrList1.size();y++){
								
								String[] tmp = (String[])recvCurrList1.get(y);
								
								recvCountryCode  		= (tmp[1] == null ? "" : tmp[1]);
								recvCurrencyCode 		= (tmp[2] == null ? "" : tmp[2]);
						
								try
								{
									recvCurrList = getRecvCurrencyForRate(groupId,recvCountryCode,recvCurrencyCode);
									Logger.log("recvCurrList 2 : " + recvCurrList.size(), "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
								}
								catch(Throwable t)
								{	
									Logger.log( "4003 Error in recvCurrList()  ", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
								}
								if(recvCurrList != null && recvCurrList.size() > 0)
								{
									for(int x=0;x<recvCurrList.size();x++){
									
										String[] temp = (String[])recvCurrList.get(x);
										
										recvCountryCode  		= (temp[0] == null ? "" : temp[0]);
										recvCurrencyCode 		= (temp[1] == null ? "" : temp[1]);
										cntName 				= (temp[2] == null ? "" : temp[2]);
										Logger.log("recvCountryCode : " + recvCountryCode+"\n recvCurrencyCode:"+recvCurrencyCode, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
										try
										{
											int updtResult = -1;
		
											ArrayList resultAvgRate = new ArrayList();
											
											resultAvgRate = getAverageRateForRecvCurrency(groupId,recvCountryCode,recvCurrencyCode); //calculate average rate from GroupInterimRate //select AVG(currencyRate) from GroupInterimRate where groupid='ALN' and countryCode='AE' AND currencyCode='AED' and recordstatus='A'
											
											Logger.log("resultAvgRate.size() : " +resultAvgRate.size(), "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
											
											if(resultAvgRate.size()>0)
											{
												for(int y1=0; y1<resultAvgRate.size(); y1++){
													String[] temp1 = (String[])resultAvgRate.get(y1);
													String avgRate = (temp1[0] == null ? "" : temp1[0]);
													String receiveModeCode = (temp1[3] == null ? "" : temp1[3]);
													Logger.log("avgRate 2 : " +avgRate+":receiveModeCode::"+receiveModeCode+" :: recvCountryCode :"+recvCountryCode+" recvCurrencyCode :"+recvCurrencyCode, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon_new", null, Logger.INFO,groupId);
		
													if(avgRate != null && !avgRate.equalsIgnoreCase("null"))
													{
														updtResult = -1;
														updtResult = updateAvgRateAsCurrentRate(groupId,recvCountryCode,recvCurrencyCode,avgRate,receiveModeCode,userId);
		
														//Update this rate in currentRate field of groupCurrencyRate for the groupid,recvCountryCode,recvCurrencyCode and processingPartner i.e. agencyid's rateFetchingType is set as API or MANUAL.
													
														Logger.log("updtResult 2 : " +updtResult, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
														
														
														try{
																ArrayList agentList = new ArrayList();
																
																if(updtResult!=-1)
																	agentList = getRecvAgentForRecvCurrency(groupId,recvCountryCode,recvCurrencyCode,receiveModeCode);
																Logger.log("for Start : "+agentList.size() , "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.DEBUG,groupId);
																for(int z=0;z<agentList.size();z++){
																	String[] temp2 = (String[])agentList.get(z);
																	String agencyId =  (temp2[0] == null ? "" : temp2[0]);
																	Logger.log("agencyId: "+agencyId+"cnt:"+recvCountryCode+"recvCurr:"+recvCurrencyCode+"recvM:"+receiveModeCode , "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.DEBUG,groupId);
																		String  mailContent="", eventName=""; 
																		eventName = "ALN_RATE_AGENT_RATE_UPDATE";
																		mailContent = "ALN_RATE_AGENT_RATE_UPDATE "+avgRate;
																		//Logger.log("email Start : " , "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.DEBUG,groupId);
																		EventHandler eh = new EventHandler();
																		eh.setGroupId(groupId);
																		eh.setUserId(agencyId);
																		eh.setEventName(eventName);
																		//eh.setSubject("Urgent Alert - Rate Change Notification for "+cntName+"("+recvCurrencyCode+")");
																		eh.setSubject("Urgent Alert - Rate Change Notification for "+recvCurrencyCode);
																		eh.setMailBody(mailContent.toString());
																		eh.raiseEvent();
																		//Logger.log("email end : " , "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.DEBUG,groupId);
																}
																//Logger.log("for Start : " , "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.DEBUG,groupId);
																
															}
															catch(Throwable t)
															{
																Logger.log( "4003 Error in agentList mail sent", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
															}
														
													}
												}
											}
		
		
											//Step 4	Deduct Margin that is set in the Fx Rate Set up Tool from the Average Fx Rate calculated in Step 3. E.g. Margin is 1.5 Flat
											//Step 5	Get the Fx Sending currency to USD Rate from Treasury (usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvcurrencycode='AED')
											//Step 6	Step 4 * Step 5 to Derive Sending to Receivng currency Fx Rate
											//Step 7	Transaction booking on Derived Customer Rate in Step 6
		
										}
										catch(Throwable t)
										{	
											Logger.log( "4003 Error in updateUsdEqvRecvCurrAvgRate", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
										}
									}		
								}						

						}
					}
				} catch (Throwable t) {
				Logger.log("4003 Error in calling MANUAL RECV_AGENT_RATE_FETCH_DAEMON()  ", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL, groupId);
			}
			
			/****** Code for MANUAL ENDS HERE *****/
			
			
			/****** Code for API STARTS HERE *****/
			
			try
			{
				ArrayList recvCurrList1 = new ArrayList();
				int result	= -1;
				ArrayList bulkDataNew = new ArrayList();
				String rateFetchType = "", rateDtls = "",dest_country="",currTo="",processingPartner="", dest_country_name = "", send_country_code = "",recvModeCode = ""; 
				ArrayList bulkData = new ArrayList();

				try
				{
					recvCurrList1 = getRecvCurrencyForRate(groupId,"API");
					Logger.log("recvCurrList size : " + recvCurrList1.size(), "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in recvCurrList()  ", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
				}

				if(null != recvCurrList1 && recvCurrList1.size() > 0 )
				{
					//ArrayList alData = new ArrayList();
					boolean isPrevRateDiffert = false;
					
					for(int x = 0; x < recvCurrList1.size(); x++)
					{
						String [] temp			= (String [])recvCurrList1.get(x);	
						processingPartner		= temp[0];
						currTo					= temp[2];
						send_country_code		= temp[3];
						dest_country			= temp[1];
						dest_country_name		= temp[5];
						recvModeCode			= temp[7];
						
						//recvCountryCode			= temp[5];
						rateDtls = "";

						//distinct    b.agencyid,             	        a.recvCountryCode,a.recvCurrencyCode ,a.sendCountryCode,a.sendCurrencyCode,
						

						Logger.log("processingPartner : " + processingPartner+" :: currTo :"+currTo+" :: dest_country :"+dest_country+" :: recvModeCode :"+recvModeCode, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);

						String proceedForRateFetchResult = "Yes", proceedForRateFetchResultId = "", defRateUpdationFrequency = "", defRecvMode;
						int rtrModifyRslt = -1;
						ArrayList proceedForRateFetchResultLst = new ArrayList();
						
						proceedForRateFetchResultLst = GetGrpBankRateFetchScheduleConfigStatus(groupId, processingPartner, dest_country, currTo, recvModeCode);
						
						Logger.log("\n 227 processingPartner :" + processingPartner + " proceedForRateFetchResultLst : " + proceedForRateFetchResultLst, "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", null, Logger.INFO);
						
						try {
							if (proceedForRateFetchResultLst != null && !proceedForRateFetchResultLst.isEmpty()) {
							    proceedForRateFetchResult = getSafeString(proceedForRateFetchResultLst, 0);
							    proceedForRateFetchResultId = getSafeString(proceedForRateFetchResultLst, 1);
							    
							    if (proceedForRateFetchResultLst.size() > 2) {
							        defRateUpdationFrequency = getSafeString(proceedForRateFetchResultLst, 2);
							        defRecvMode = getSafeString(proceedForRateFetchResultLst, 3);
							    }
							}
						}
						catch(Throwable t)
						{	
							Logger.log("238238 Error inproceedForRateFetchResult parts.  ", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
						}

						Logger.log("Before calling processingPartner :" + processingPartner + " dest_country : " + dest_country + " currTo : " + currTo 
								+ " recvModeCode: " + recvModeCode  + " proceedForRateFetchResult: " + proceedForRateFetchResult+" defRateUpdationFrequency :"+defRateUpdationFrequency , "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", null, Logger.INFO,groupId);
						
						if("Yes".equalsIgnoreCase(proceedForRateFetchResult)) {
						
							rateDtls = getProcessingPartnerRateFetchDtls(groupId,processingPartner,currTo,dest_country, dest_country_name, send_country_code,recvModeCode);
						
						}
						
						Logger.log("After calling rateDtls :"+rateDtls, "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", null, Logger.INFO,groupId);
						
						if("No".equalsIgnoreCase(proceedForRateFetchResult) && "Once".equalsIgnoreCase(defRateUpdationFrequency)) 
						{
							rateDtls = getGroupDisbPartRecvCntryRate(groupId, dest_country, currTo, processingPartner, recvModeCode);

						}
						
						Logger.log("\n 250250  XXX : " + x + " + processingPartner :" + processingPartner + " dest_country : " + dest_country + " currTo : " + currTo 
								+ " recvModeCode: " + recvModeCode + " rateDtls: " + rateDtls + " proceedForRateFetchResult: " + proceedForRateFetchResult+" defRateUpdationFrequency :"+defRateUpdationFrequency , "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", null, Logger.INFO);
						 
						if("Yes".equals(proceedForRateFetchResult) && !"000".equals(proceedForRateFetchResultId)){
							rtrModifyRslt = updateRateFetchConfig("ALN", proceedForRateFetchResultId);
							Logger.log("\n 190 rtrModifyRslt : " + rtrModifyRslt, "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", null, Logger.INFO);
						}
						
						//getProcessingPartnerRateFetchDtls(String groupId, String processingPartner,String currTo,String dest_country, String dest_country_name, String send_country_code)

						
						Logger.log("In rateDtls:"+rateDtls, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO);
						double dRate = 0;

						if(rateDtls != null && !"".equals(rateDtls))
						{
							 dRate = Double.parseDouble(rateDtls);
						}
						
						ArrayList bulkData1 = new ArrayList();
						
						bulkData1.add("");//0
						bulkData1.add("");//1
						bulkData1.add(groupId);//2
						bulkData1.add("");//3
						bulkData1.add("");//4
						bulkData1.add(dest_country);//5
						bulkData1.add(currTo);//6
						bulkData1.add(processingPartner);//7
						bulkData1.add("");//8
						bulkData1.add(recvModeCode);//9
						bulkData1.add(defRateUpdationFrequency);//10
												
						String strRate = checkRateExist(bulkData1,"");
						
						Logger.log("After checkRateExist strRate : "+strRate + " :: dRate ::"+dRate, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);

						try
						{
							if(strRate == null || "".equals(strRate))
							{
								strRate = "0";
							}
							
							BigDecimal bd_rate1 = new BigDecimal(strRate);
							BigDecimal bd_rate2 = new BigDecimal(dRate);
							DecimalFormat dfAmt = new DecimalFormat("0.00000000##");
        							
							String dbRate = dfAmt.format(bd_rate1);
							String newRate = dfAmt.format(bd_rate2);
							
							if(dbRate.equals(newRate))
								isPrevRateDiffert = false;
							else
								isPrevRateDiffert = true;							
						
							Logger.log("dbRate :"+dbRate+" :: newRate :"+newRate+" :: isPrevRateDiffert :"+isPrevRateDiffert, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
						}
						catch (Exception e)
						{
							isPrevRateDiffert = false;
							Logger.log("Error in checking rate diff strRate : "+strRate + " :: dRate ::"+dRate, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", e, Logger.CRITICAL,groupId);
						}
						
						
						if("Yes".equalsIgnoreCase(proceedForRateFetchResult) && 
								((rateDtls != null && !"".equals(rateDtls)) || "Once".equalsIgnoreCase(defRateUpdationFrequency)))
						{						
							try
							{
								//Update last api call date in rate table - Yashashree
								int res = updateLastAPICallDate(bulkData1);	
							}
							catch(Exception e)
							{
								Logger.log("Error in checking CVBN ", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", e, Logger.CRITICAL,groupId);
							}
						}

						if(rateDtls != null && !"".equals(rateDtls) && dRate > 0 && isPrevRateDiffert)
						{						

						bulkData = new ArrayList();	 
						
						bulkData.add(rateDtls);					//0
						bulkData.add("-7");   //1
						bulkData.add("ALN");   //2
						bulkData.add(temp[3]);		        	//3
						bulkData.add(temp[4]);           	 	 //4 sndCrncyCode
						bulkData.add(dest_country);		        //5 recCntryCode
						bulkData.add(currTo);             		//6 recCrncyCode
						bulkData.add(processingPartner);         //7
						bulkData.add("API");        	        //8
						bulkData.add(recvModeCode);        	        //9
						

						 //bulkDataNew.add(bulkData); 
						
						try
						{			 
							result = groupCurrencyBulkModifyMaker(bulkData,"ALN"); 

							groupId = "ALN";

							if(result == 1)
							{
								try
								{
									/******************************* START Of data calculation *********************************/

									ArrayList recvCurrList = new ArrayList();
										
										/*try
										{
											//recvCurrList = calAvgRate.getRecvCurrencyForRate(groupId,dest_country,currTo);
											recvCurrList = getRecvCurrencyForRate(groupId,dest_country,currTo);
											Logger.log("recv agent list for the corridor currTo : "+currTo+" :: "+ recvCurrList.size(), "callGetRateDaemon.java", "callGetRateDaemon", null, Logger.INFO,groupId);
										}
										catch(Throwable t)
										{	
											Logger.log( "4003 Error in recvCurrList()  ", "callGetRateDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
										}*/

										//String recvCurrencyCode = "", interimRecvconvRate="", recvCountryCode = "",cntName=""; 

										/*if(recvCurrList != null && recvCurrList.size() > 0)
										{
											for(int x1=0;x1<recvCurrList.size();x1++){
											
												String[] temp1 = (String[])recvCurrList.get(x1);
												
												recvCountryCode  		= (temp1[0] == null ? "" : temp1[0]);
												recvCurrencyCode 		= (temp1[1] == null ? "" : temp1[1]);
												cntName 				= (temp1[2] == null ? "" : temp1[2]);
												
												Logger.log("recvCountryCode : " + recvCountryCode+" :: recvCurrencyCode:"+recvCurrencyCode, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);*/
												try
												{
													
													int updtResult = -1;

													ArrayList resultAvgRate = new ArrayList();
													
													resultAvgRate = getAverageRateForRecvCurrency(groupId,dest_country,currTo); //calculate average rate from GroupInterimRate //select AVG(currencyRate) from GroupInterimRate where groupid='ALN' and countryCode='AE' AND currencyCode='AED' and recordstatus='A'
													
													Logger.log("resultAvgRate.size() : " +resultAvgRate.size(), "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
													
													if(resultAvgRate.size()>0)
													{
														//String userId = "-7";

														for(int y=0;y<resultAvgRate.size();y++){
															String[] temp1 = (String[])resultAvgRate.get(y);
															String avgRate = (temp1[0] == null ? "" : temp1[0]);
															String receiveModeCode = (temp1[3] == null ? "" : temp1[3]);
															Logger.log("before calling updateAvgRateAsCurrentRate() y = "+y+" for avgRate :"+avgRate+" :: receiveModeCode :" +receiveModeCode+" : recvcountry : "+dest_country+" recvcurrency : "+currTo, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);

															if(avgRate != null && !avgRate.equalsIgnoreCase("null"))
															{
																updtResult = -1;
																updtResult = 
																	updateAvgRateAsCurrentRate(groupId,dest_country,currTo,avgRate,receiveModeCode,userId);

																//Update this rate in currentRate field of groupCurrencyRate for the groupid,dest_country,currTo and processingPartner i.e. agencyid's rateFetchingType is set as API or MANUAL.
															
																Logger.log("updtResult 2 : " +updtResult, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
																
																
																try{
																		ArrayList agentList = new ArrayList();
																		
																		if(updtResult!=-1)
																			agentList = getRecvAgentForRecvCurrency(groupId,dest_country,currTo,receiveModeCode);
																		Logger.log("for Start : "+agentList.size() , "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.DEBUG,groupId);
																		for(int z=0;z<agentList.size();z++){
																			String[] temp2 = (String[])agentList.get(z);
																			String agencyId =  (temp2[0] == null ? "" : temp2[0]);
																			Logger.log("agencyId: "+agencyId+"cnt:"+dest_country+"recvCurr:"+currTo+"recvM:"+receiveModeCode , "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.DEBUG,groupId);
																				String  mailContent="", eventName=""; 
																				eventName = "ALN_RATE_AGENT_RATE_UPDATE";
																				mailContent = "ALN_RATE_AGENT_RATE_UPDATE "+avgRate;
																				//Logger.log("email Start : " , "callGetRateDaemon.jsp","callGetRateDaemon", null, Logger.DEBUG,groupId);
																				/*EventHandler eh = new EventHandler();
																				eh.setGroupId(groupId);
																				eh.setUserId(agencyId);
																				eh.setEventName(eventName);
																				//eh.setSubject("Urgent Alert - Rate Change Notification for "+cntName+"("+currTo+")");
																				eh.setSubject("Urgent Alert - Rate Change Notification for "+currTo);
																				eh.setMailBody(mailContent.toString());
																				eh.raiseEvent();
																				//Logger.log("email end : " , "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.DEBUG,groupId);*/
																		}
																		//Logger.log("for Start : " , "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.DEBUG,groupId);
																		
																	}
																	catch(Throwable t)
																	{
																		Logger.log( "4003 Error in agentList mail sent", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
																	}
																
															}
														}
													}

													


													//Step 4	Deduct Margin that is set in the Fx Rate Set up Tool from the Average Fx Rate calculated in Step 3. E.g. Margin is 1.5 Flat
													//Step 5	Get the Fx Sending currency to USD Rate from Treasury (usd_recvcurr_transfer_rate from TreasuraryRateMaster where currTo='AED')
													//Step 6	Step 4 * Step 5 to Derive Sending to Receivng currency Fx Rate
													//Step 7	Transaction booking on Derived Customer Rate in Step 6

												}
												catch(Throwable t)
												{	
													Logger.log( "4003 Error in updateUsdEqvRecvCurrAvgRate", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java","CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
												}
											/*}		
										}*/

									/******************************* END Of data calculation ***********************************/
								}
								catch(Exception e)
								{
								}
							}
							
						}
						catch(Throwable t)
						{
							//msg = "Error: Record Not Added. " + t;
						}
					}
					}
				}
				
			}
			catch(Exception e)
			{

				Logger.log("Error in API  rate calling e :" + e, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", e, Logger.CRITICAL, groupId);
			
			}
			
			
			
			/****** Code for API ENDS HERE *****/

		} else {
			Logger.log("RECV_AGENT_RATE_FETCH_DAEMON Daemon Status :" + daemonStatus + ": Payment Daemon Active :" + daemonIsActive, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO, groupId);
		}
	}

	public ArrayList checkDaemonStatus(String groupId, String daemonName) {
		ArrayList daemonResult = new ArrayList();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");

		if (!"ORACLE".equals(repository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");

		query.append(" WHERE				");
		query.append(" 		groupId = ?		");
		query.append(" 	AND	daemonName = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(daemonName);
		paramTypes.add(0);

		try {
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in checkDaemonStatus", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}
	
	public ArrayList getRecvCurrencyForRate(String groupId,String recvCountryCode,String recvCurrencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT	distinct								");//
		query.append(" 		a.recvCountryCode,a.recvCurrencyCode,		");//0,1
		query.append(" 		(select country from country c where c.countryCode=a.recvCountryCode) as cntName		");//2
		query.append("   FROM 									    ");
		query.append(" 		GroupCurrencyRate a, AgencyMaster b 					");
		query.append(" WHERE  										");
		query.append(" 		a.groupId = ? 					 		");
		query.append(" 	AND	a.recordStatus = 'A' 					");
		query.append(" 	AND	a.PROCESSINGPARTNER = CAST(b.AGENCYID as varchar)  and b.remitType in('BOTH','RECV-RECEIVER')					");
		query.append(" 	AND b.rateFetchingType in ('API','MANUAL')															");
		query.append(" 	AND b.funding_type ='RATE_AGENT'															");
		
		params.add(groupId);
		paramTypes.add(0);
		
		if(!"".equals(recvCountryCode)) {
			query.append(" 	AND a.recvCountryCode = ? 															");
			params.add(recvCountryCode);
			paramTypes.add(0);
		}
		
		if(!"".equals(recvCurrencyCode)) {
			query.append(" 	AND a.recvCurrencyCode = ? 															");
			params.add(recvCurrencyCode);
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			//Logger.log("getRecvCurrencyForRate query : " + query + "\n params : " + params + "\n result Data : " + result.size(), "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvCurrencyForRate", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public ArrayList getAverageRateForRecvCurrency(String groupId,String recvCountryCode,String recvCurrencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		String weightAvgSkipPart = EnvProperties.getValue("ALN_WEIGHTED_AVG_RATE_CALCULATION_SKIP_PARTNER", groupId) == null ? "" : EnvProperties.getValue("ALN_WEIGHTED_AVG_RATE_CALCULATION_SKIP_PARTNER", groupId);
		
		/*query.append(" SELECT										");
		query.append("	 	AVG(a.currencyRate)						");
		query.append(" FROM 									    ");
		query.append(" 		GroupInterimRate a 						");
		query.append(" WHERE  										");
		query.append(" 		a.groupId = ? 					 		");
		query.append(" 	AND	a.countryCode = ? 						");
		query.append(" 	AND	a.currencyCode = ? 						");
		query.append(" 	AND	a.recordStatus = 'A' 					");*/
		
		
		query.append("	 	SELECT										");	
		//query.append("	  	AVG(a.currencyRate)	,                       ");
		query.append("   CAST(AVG(CAST(a.currencyRate AS DECIMAL(22, 9))) AS DECIMAL(22, 8)) AS AvgRounded, ");
		query.append("	 	a.currencyCode,                             ");
		query.append("	 	a.countryCode,                              ");
		query.append("	 	b.receiveModeCode                           ");
		query.append("	 FROM 					                        ");
		query.append("	 		GroupInterimRate a ,AgentRecvMode b	    ");
		query.append("	 		, AGENCYMASTER am,	GroupAgencyRecvCountryCurrency c 		");
		query.append("	 WHERE  					                    ");
		query.append("	 		a.groupId=b.groupId                     ");
		query.append("	and a.processingPartner=cast(b.agencyid as varchar)         ");
		query.append("	and a.countryCode=b.countryCode         		");
		query.append("	and a.currencyCode = b.currencyCode     		");
		query.append("	and a.receiveModeCode = b.receiveModeCode  		");
		query.append(" 	AND	a.groupId = ? 					 			");
		query.append(" 	AND	a.countryCode = ? 							");
		query.append(" 	AND	a.currencyCode = ? 							");
		query.append("	AND	a.recordStatus = 'A'               			");
		query.append("	AND am.funding_type ='RATE_AGENT'               			");
		query.append("	AND am.AGENCYID = b.agencyId and am.ISACTIVE = 'Y' and b.isActive = 'Y' 	");
		query.append("	and b.agencyId = c.agencyId and a.countryCode = c.countryCode 	");
		query.append("	and a.currencyCode = c.currencyCode and c.ISACTIVE='Y' and c.Recordstatus='A' 	");
		
		if(!"".equals(weightAvgSkipPart))
		{
			query.append("	AND am.agencyId not in ("+weightAvgSkipPart+")						");
		}
		query.append("	 	group by                                    ");
		query.append("	 		a.currencyCode,                         ");
		query.append("	 		a.countryCode,                          ");
		query.append("	 		b.receiveModeCode                       ");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		
		/*if(!"".equals(weightAvgSkipPart))
		{		
			params.add(weightAvgSkipPart);
			paramTypes.add(0);
		}*/		

		try
		{
			Logger.log("getAverageRateForRecvCurrency query : " + query + "\n params : " + params, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			///Logger.log("result Data : " + result.size(), "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAverageRateForRecvCurrency"+t, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public ArrayList getRecvAgentForRecvCurrency(String groupId,String recvCountryCode,String recvCurrencyCode,String receiveModeCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" select distinct A.agencyid from AGENCYMASTER A, GroupInterimRate B,AgentRecvMode C WHERE A.remitType in('BOTH','RECV-RECEIVER')");
		query.append(" and A.rateFetchingType in('API','MANUAL')");
		query.append(" AND A.GROUPID = B.GROUPID");
		query.append(" AND A.GROUPID = ?		");
		query.append(" AND CAST(A.AGENCYID as varchar) = B.processingPartner");
		query.append(" AND B.countryCode = C.countryCode");
		query.append(" AND B.currencyCode = C.currencyCode");
		query.append(" and B.countryCode=? AND B.currencyCode=? and C.receiveModeCode=? ");
		query.append(" AND A.ISACTIVE='Y' And C.IsActive = 'Y'	");
		query.append(" AND A.recordStatus='A'						");
		query.append(" AND B.recordstatus = 'A'					");
		query.append(" AND A.funding_type ='RATE_AGENT'					");

		params.add(groupId);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(receiveModeCode);
		paramTypes.add(0);

		try
		{
			Logger.log(" params : " + params, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("procPartner list: " + result.size(), "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvAgentForRecvCurrency"+t, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
			

	public int updateAvgRateAsCurrentRate(String groupId,String recvCountryCode,String recvCurrencyCode,String rate,String receiveModeCode,String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		int result                = -1;

		Logger.log("In method *** updateAvgRateAsCurrentRate() groupId :" + groupId + "\n receiveModeCode : " + receiveModeCode+" :: recvCountryCode : "+recvCountryCode+" :: recvCurrencyCode :"+recvCurrencyCode+" : rate :"+rate, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon_new", null, Logger.INFO,groupId);
		
		query.append(" UPDATE GroupCurrencyRate SET   ");
		//query.append("		conversionRate = (? - totalConvSpread) * interimSendconvRate		");
		//query.append("		WHEN (interimSendconvRate IS NOT NULL)		  THEN (? - totalConvSpread) * interimSendconvRate	");
		
		query.append("		authorizedBy = '" + userId + "',					");
		query.append("		authorizedDate = GETDATE() ,			");
		
		query.append("		interimRecvconvRate = ?, conversionRate = (		");
		query.append("		CASE WHEN (interimSendconvRate IS NULL)  THEN 0		");
		
		//query.append("		WHEN (interimSendconvRate IS NOT NULL)		  THEN (? - totalspread) * interimSendconvRate	");
		query.append("		WHEN (interimSendconvRate IS NOT NULL)		  THEN cast( ((? - (case when flatPercFlag = 'F' then totalspread else ( ? * totalspread) end )) * interimSendconvRate)	as numeric(22,8) )");
		query.append("		END )									");
		query.append(" WHERE groupid=?	 							 ");
		query.append(" AND recvCountryCode=? 						 ");
		query.append(" AND recvCurrencyCode=?						 ");
		query.append(" AND RECVMODE=?								 ");
		query.append(" and recordstatus='A'							");
		query.append(" AND PROCESSINGPARTNER in (select A.agencyid from AGENCYMASTER A, GroupInterimRate B,AgentRecvMode C WHERE A.remitType in('BOTH','RECV-RECEIVER')");
		query.append(" and A.FUNDING_TYPE ='RATE_AGENT'				");
		query.append(" and A.rateFetchingType in('API','MANUAL')");
		query.append(" AND A.GROUPID = B.GROUPID");
		query.append(" AND A.GROUPID = ?		");
		query.append(" AND CAST(A.AGENCYID as varchar) = B.processingPartner");
		query.append(" AND B.countryCode = C.countryCode");
		query.append(" AND B.currencyCode = C.currencyCode");
		query.append(" and B.countryCode=? AND B.currencyCode=? and C.receiveModeCode=? ");
		query.append(" AND A.ISACTIVE='Y' AND C.isActive = 'Y' 		");
		query.append(" AND A.recordStatus='A'						");
		query.append(" AND B.recordstatus = 'A')					");

		params.add(rate);
		paramTypes.add(0);
		params.add(rate);
		paramTypes.add(0);
		params.add(rate);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(receiveModeCode);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(receiveModeCode);
		paramTypes.add(0);

		try
		{
			Logger.log("before executing the update : " + query + "\n params : " + params, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
			result = repository.executeQuery(query, params, paramTypes,groupId);
			Logger.log("after executing query result: " + result, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);


			//Update this rate in AgencyCurrencyRate & BranchCurrencyRate tables as well.

			/**** START : Update in AgencyCurrencyRate ***/
			if(result != -1)
			{
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				query       = new StringBuffer();
				result		= -1;

				query.append(" UPDATE AGENTCURRENCYRATE						");
				//query.append(" SET CONVERSIONRATE = ((B.interimRecvconvRate - totalspread) * B.interimSendconvRate),		");
				
				query.append("	SET	conversionRate= case when flatPercFlag = 'F' then cast( ( (B.interimRecvconvRate - totalspread) * B.interimSendconvRate ) as numeric(22,8))		");//added by sandeep
				query.append("			else																																"); //added by sandeep
				query.append("	 	cast( ((B.interimRecvconvRate - (B.interimRecvconvRate * totalspread) ) * B.interimSendconvRate)  as numeric(22,8)) end,								"); //added by sandeep
				
				//query.append(" UPDATEDBY='" + userId + "',								");
				//query.append(" UPDATEDDATE=GETDATE(),						");
				query.append("	authorizedBy = '" + userId + "',						");
				query.append("	authorizedDate = GETDATE() 				");
				query.append(" FROM AGENTCURRENCYRATE A,					");
				query.append(" (SELECT a.AGENCYID,g.PROCESSINGPARTNER,C.receiveModeCode,SLABID,G.conversionRate,G.GROUPID,G.interimSendconvRate,G.interimRecvconvRate FROM GROUPCURRENCYRATE G, AGENCYMASTER A, GroupInterimRate B,AgentRecvMode C				");
				query.append("  WHERE g.groupid= ?							");
				query.append("  AND g.recvCountryCode= ?					");
				query.append("  AND g.recvCurrencyCode= ?					");
				query.append("  and g.recordstatus='A'						");
				query.append("  AND g.PROCESSINGPARTNER = CAST(A.agencyid as varchar)		");
				query.append("  and A.rateFetchingType in('API','MANUAL')	");
				query.append("  and A.FUNDING_TYPE ='RATE_AGENT'			");
				query.append("  AND CAST(A.AGENCYID as varchar) = B.processingPartner		");
				query.append("  AND A.GROUPID = B.GROUPID					");
				query.append("  and B.countryCode= ?  AND B.currencyCode= ?	");
				query.append("  AND A.remitType in('BOTH','RECV-RECEIVER')	");
				query.append("  AND B.countryCode = C.countryCode			");
				query.append("  AND B.currencyCode = C.currencyCode			");
				query.append("  and g.PROCESSINGPARTNER=CAST(c.AGENCYID as varchar) 		");//  -- Mayur
				query.append("  and C.countryCode=? AND C.currencyCode=? and C.receiveModeCode=? ");
				query.append("  AND A.ISACTIVE='Y' AND C.isActive = 'Y'							");
				query.append("  AND A.recordStatus='A'						");
				query.append("  AND B.recordstatus = 'A') B					");
				query.append("  WHERE A.SLABID = B.SLABID					");
				query.append("  AND A.GROUPID = B.groupId					");
				query.append("  and a.AGENCYID=b.AGENCYID  					");
				query.append("  and a.PROCESSINGPARTNER=b.PROCESSINGPARTNER ");
				query.append("  and a.RECVMODE=b.receiveModeCode 			");

				params.add(groupId);
				paramTypes.add(0);
				params.add(recvCountryCode);
				paramTypes.add(0);
				params.add(recvCurrencyCode);
				paramTypes.add(0);
				params.add(recvCountryCode);
				paramTypes.add(0);
				params.add(recvCurrencyCode);
				paramTypes.add(0);
				params.add(recvCountryCode);
				paramTypes.add(0);
				params.add(recvCurrencyCode);
				paramTypes.add(0);
				params.add(receiveModeCode);
				paramTypes.add(0);

				try
				{
					//Logger.log("In AGentCurrencyRate Update " + query + "\n params : " + params, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
					
					result = repository.executeQuery(query, params, paramTypes,groupId);

					if(result != -1)
					{
						/**** START : Update in BranchCurrencyRate ***/
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						query       = new StringBuffer();
						result		= -1;

						query.append("  UPDATE BRANCHCURRENCYRATE							"); 
						//query.append("  SET CONVERSIONRATE = ((T.interimRecvconvRate - totalspread) * T.interimSendconvRate),				");
						
						query.append("	SET	conversionRate= case when flatPercFlag = 'F' then cast( ( (T.interimRecvconvRate - totalspread) * T.interimSendconvRate )  as numeric(22,8))			");//added by sandeep
						query.append("			else																													"); //added by sandeep
						query.append("	 	cast( ((T.interimRecvconvRate - (T.interimRecvconvRate * totalspread) ) * T.interimSendconvRate)  as numeric(22,8)) end,								"); //added by sandeep
				
						//query.append("  UPDATEDBY='" + userId + "',										");
						//query.append("  UPDATEDDATE=GETDATE(),								");
						query.append("	authorizedBy = '" + userId + "',						");
						query.append("	authorizedDate = GETDATE() 				");
						query.append("  FROM BRANCHCURRENCYRATE A,							");
						query.append("  (select c.AGENCYID,c.SLABID,c.CONVERSIONRATE,G.GROUPID,G.interimSendconvRate,G.interimRecvconvRate,g.PROCESSINGPARTNER,g.RECVMODE FROM GROUPCURRENCYRATE G, AGENCYMASTER A, GroupInterimRate B, AGENTCURRENCYRATE c,AgentRecvMode d	");
						query.append("  WHERE g.groupid=?								");
						query.append("  AND g.recvCountryCode=?							");
						query.append("  AND g.recvCurrencyCode=?						");
						query.append("  and g.recordstatus='A'								");
						query.append("  AND g.PROCESSINGPARTNER = CAST(A.AGENCYID as varchar)				");
						query.append("  and A.rateFetchingType in('API','MANUAL')			");
						query.append("  AND CAST(A.AGENCYID as varchar) = B.processingPartner				");
						query.append("  AND A.GROUPID = B.GROUPID							");
						query.append("  and B.countryCode=? AND B.currencyCode=?			");
						query.append("  and A.FUNDING_TYPE ='RATE_AGENT'					");
						query.append("  AND A.remitType in('BOTH','RECV-RECEIVER')			");
						query.append("  AND B.countryCode = d.countryCode			");
						query.append("  AND B.currencyCode = d.currencyCode			");
						query.append("  and d.countryCode=? AND d.currencyCode=? and d.receiveModeCode=? ");
						query.append("  AND A.ISACTIVE='Y' AND d.isActive = 'Y'				");
						query.append("  AND A.recordStatus='A'								");
						query.append("  AND B.recordstatus = 'A'							");
						query.append("  AND G.SLABID = c.SLABID								");
						query.append("  AND g.PROCESSINGPARTNER=CAST(d.AGENCYID as varchar) ");
						query.append("  AND G.GROUPID = c.groupId) T						");
						query.append("  WHERE A.SLABID = T.SLABID							");						
						query.append("  AND A.GROUPID = T.groupId							");	
						query.append("  and a.AGENCYID=t.AGENCYID							");
						query.append("  and a.PROCESSINGPARTNER=t.PROCESSINGPARTNER							");
						query.append("  and a.RECVMODE=t.RECVMODE							");

						params.add(groupId);
						paramTypes.add(0);
						params.add(recvCountryCode);
						paramTypes.add(0);
						params.add(recvCurrencyCode);
						paramTypes.add(0);
						params.add(recvCountryCode);
						paramTypes.add(0);
						params.add(recvCurrencyCode);
						paramTypes.add(0);
						params.add(recvCountryCode);
						paramTypes.add(0);
						params.add(recvCurrencyCode);
						paramTypes.add(0);
						params.add(receiveModeCode);
						paramTypes.add(0);

						try
						{
							//Logger.log("In BranchCurrencyRate Update " + query + "\n params : " + params, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
							
							result = repository.executeQuery(query, params, paramTypes,groupId);

							Logger.log("After data update In BranchCurrencyRate result " + result, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
							

						}
						catch(Exception e)
						{
							Logger.log("Error in BranchCurrencyRate", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", e, Logger.CRITICAL, groupId);
						}
						/**** END : Update in BranchCurrencyRate ***/
					}
				}
				catch(Exception e)
				{
					Logger.log("Error in AGentCurrencyRate", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", e, Logger.CRITICAL, groupId);
				}
			}
			/**** END : Update in AgencyCurrencyRate ***/
		}
		catch(Throwable t)
		{
			Logger.log("Error in GroupCurrencyRate updateAvgRateAsCurrentRate", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getRecvCurrencyForRate(String groupId, String rateType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT    distinct    b.agencyid,             	");//0
		query.append("         a.recvCountryCode,a.recvCurrencyCode ,a.sendCountryCode,a.sendCurrencyCode,	");//1,2
		query.append(" 		(select country from country c where c.countryCode=a.recvCountryCode) as countryName,b.rateFetchingType,		");//5
		query.append(" a.RECVMODE             	");//6
		query.append("   FROM                                        	");
		query.append("         GroupCurrencyRate a, AgencyMaster b ,GroupDisbPartIntegrationDtls c     ");
		query.append(" WHERE                                            ");
		query.append("         a.groupId = ? 							");
		query.append("     AND    a.recordStatus = 'A' 					");
		query.append("and a.PROCESSINGPARTNER=c.payoutProcessingPartner ");
		query.append("  and c.apiType='RATE_FETCH_QUERY' ");
		query.append("     AND    a.PROCESSINGPARTNER = CAST(b.AGENCYID as varchar)  and b.remitType in('BOTH','RECV-RECEIVER') ");
		//query.append("     AND b.rateFetchingType in ('API','MANUAL') ");
		query.append("     AND b.rateFetchingType in (?) ");

		params.add(groupId);
		paramTypes.add(0); 
		
		params.add(rateType);
		paramTypes.add(0); 

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			 Logger.log("getRecvCurrencyForRate query : " + query + "\n params : " + params + "\n result Data : " + result.size(), "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvCurrencyForRate", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public ArrayList getRecvCurrencyForManualRate(String groupId, String rateType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT    distinct    b.agencyid,             	");//0
		query.append("         a.recvCountryCode,a.recvCurrencyCode ,	");//1,2
		//query.append("         a.recvCountryCode,a.recvCurrencyCode ,a.sendCountryCode,a.sendCurrencyCode,	");//1,2
		query.append(" 		(select country from country c where c.countryCode=a.recvCountryCode) as countryName,b.rateFetchingType		");//5
		query.append("   FROM                                        	");
		query.append("         GroupCurrencyRate a, AgencyMaster b      ");
		query.append(" WHERE                                            ");
		query.append("         a.groupId = ? 							");
		query.append("     AND    a.recordStatus = 'A' 					");
		//query.append("and a.PROCESSINGPARTNER=c.payoutProcessingPartner ");
		//query.append("  and c.apiType='RATE_FETCH_QUERY' ");
		query.append("     AND    a.PROCESSINGPARTNER = CAST(b.AGENCYID as varchar)  and b.remitType in('BOTH','RECV-RECEIVER') ");
		//query.append("     AND b.rateFetchingType in ('API','MANUAL') ");
		query.append("     AND b.rateFetchingType in (?) ");
		query.append("     AND b.funding_type ='RATE_AGENT'");

		params.add(groupId);
		paramTypes.add(0); 
		
		params.add(rateType);
		paramTypes.add(0); 

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			 Logger.log("getRecvCurrencyForManualRate query : " + query + "\n params : " + params + "\n result Data : " + result.size(), "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvCurrencyForRate", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	
	
	public String getProcessingPartnerRateFetchDtls(String groupId, String processingPartner,String currTo,String dest_country, String dest_country_name, String send_country_code, String recvModeCode)
	{
		
		//processingPartner = strBankId;
		
		//Logger.log("getProcessingPartnerRateFetchDtls currTo: " + currTo + "\n processingPartner : " + processingPartner+"GROUPID:-"+groupId, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO);
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		ArrayList<String> txnDataRequestList = new ArrayList<String>() ;	
		String rate = "";
		query.append(" SELECT									    	");
		query.append("	 		g.utilityClass,						    ");//0
		query.append("	 		g.utilityMethod,					    ");//1
		query.append("	 		g.successCode,						    ");//2
		query.append("	 		g.successAllowedMsgs,				    ");//3
		query.append("	 		g.retryAllowedErrorCodes,			    ");//4
		query.append("	 		g.retryAllowedErrorMsgs,			    ");//5
		query.append("	 		g.retryDeniedErrorCodes,			    ");//6
		query.append("	 		g.cancelledErrMsgs					    ");//7
		query.append(" FROM 									    	");
		query.append("		 	GroupDisbPartIntegrationDtls g         ");
		query.append("	WHERE 									    	");
		query.append("		  g.groupId = ?                        ");
		query.append("  AND   g.payoutProcessingPartner = ?           ");
		query.append("  AND   g.isActive = 'Y'                         ");
		query.append("  AND   g.apiType = 'RATE_FETCH_QUERY'           ");

		params.add(groupId); //
		paramTypes.add(0);

		params.add(processingPartner); //
		paramTypes.add(0);

		//if(!"".equals(strBankId)){	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, "ALN");
			Logger.log(" ******************** getProcessingPartnerList selQry: " + query + "\n params : " + params + "\n result : " + result, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in 00 getProcessingPartnerList", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		if(result != null && result.size() > 0)
		{
			String utilityClass = "", utilityMethod = "",successCode="",successAllowedMsgs="",retryAllowedErrorCodes="";
			String retryAllowedErrorMsgs="",retryDeniedErrorCodes ="" , cancelledErrMsgs = "";
			ArrayList<String> alMthdResp = new ArrayList<String>();
					try 
					{	
						String [] temp	= (String [])result.get(0);

						Logger.log("hashash ..... temp :" + temp, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null,Logger.INFO,groupId);
						
						utilityClass 	= temp[0] == null ? "" : temp[0];
						utilityMethod 	= temp[1] == null ? "" : temp[1];
						/*successCode 		= temp[2] == null ? "" : temp[2];
						successAllowedMsgs 		= temp[3] == null ? "" : temp[3];
						retryAllowedErrorCodes 	= temp[4] == null ? "" : temp[4];
						retryAllowedErrorMsgs 		= temp[6] == null ? "" : temp[6];
						retryDeniedErrorCodes 		= temp[7] == null ? "" : temp[7];*/
						//cancelledErrMsgs 			= temp[8] == null ? "" : temp[8];

						//Logger.log("1111111 utilityClass :" + utilityClass+ " :: utilityMethod :"+utilityMethod, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null,
						//			Logger.INFO,groupId);
									
						txnDataRequestList.add(groupId); // 0. Groupid
						txnDataRequestList.add(currTo);	 // 1. dest_currency  
						txnDataRequestList.add("USD"); 	// 2. send_currency
						txnDataRequestList.add(dest_country); 	// 3 dest_country
						txnDataRequestList.add(dest_country_name); 	// 4 
						txnDataRequestList.add(send_country_code);	//5 send_country
						txnDataRequestList.add(recvModeCode);		//6 delivery_mode
						txnDataRequestList.add(dest_country);	//7 recv country code
						txnDataRequestList.add(processingPartner); //8 processingPartner
						txnDataRequestList.add(""); //9 RGTN
	    				txnDataRequestList.add(""); //10 payoutprocessingPartner
	    				txnDataRequestList.add("DAEMON"); //11 Identifier
	    				
	    		
						
						Logger.log("txnDataRequestList :" + txnDataRequestList+ " : for utilityMethod :"+utilityMethod, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, 	Logger.INFO,groupId);
						
						//Logger.log("22222 txnDataRequestList :" + txnDataRequestList, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null,
						//			Logger.INFO,groupId);

						try {
	
							Object callClsObj = Class.forName(utilityClass).newInstance();
	
							//Logger.log("callClsObj :" + callClsObj, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null,
								//	Logger.INFO,groupId);
	
							Method methodObj = callClsObj.getClass().getDeclaredMethod(utilityMethod, ArrayList.class);
	
							//Logger.log("methodObj :" + methodObj, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null,
							//		Logger.INFO,groupId);
	
							alMthdResp = (ArrayList<String>) methodObj.invoke(callClsObj, txnDataRequestList);
	
							//Logger.log("alMthdResp :" + alMthdResp, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null,
							//		Logger.INFO,groupId);
							
							//alMthdResp = getRatesKori(txnDataRequestList);
									
						}
						catch (ClassNotFoundException e1) {
							Logger.log("In ClassNotFoundException Exception :" + e1, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java",
									"CalculateAvgRecvCurrRateForProcPartnerDaemon", e1, Logger.CRITICAL,groupId);
						} catch (NoSuchMethodException e1) {
							Logger.log("In NoSuchMethodException Exception :" + e1, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java",
									"CalculateAvgRecvCurrRateForProcPartnerDaemon", e1, Logger.CRITICAL,groupId);
						} catch (SecurityException e1) {
							Logger.log("In SecurityException Exception :" + e1, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java",
									"CalculateAvgRecvCurrRateForProcPartnerDaemon", e1, Logger.CRITICAL,groupId);
						} catch (IllegalAccessException e1) {
							Logger.log("In IllegalAccessException Exception :" + e1, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java",
									"CalculateAvgRecvCurrRateForProcPartnerDaemon", e1, Logger.CRITICAL,groupId);
						} catch (IllegalArgumentException e1) {
							Logger.log("In IllegalArgumentException Exception :" + e1, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java",
									"CalculateAvgRecvCurrRateForProcPartnerDaemon", e1, Logger.CRITICAL,groupId);
						} catch (InvocationTargetException e1) {
							Logger.log("In InvocationTargetException Exception :" + e1, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java",
									"CalculateAvgRecvCurrRateForProcPartnerDaemon", e1, Logger.CRITICAL,groupId);
						} catch (InstantiationException e1) {
							Logger.log("In InstantiationException Exception :" + e1, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java",
									"CalculateAvgRecvCurrRateForProcPartnerDaemon", e1, Logger.CRITICAL,groupId);
						}
						catch(Exception t)
						{
							Logger.log("Error in 11 dsfsdfds", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
						}
					} 
					catch(Throwable t)
					{
						Logger.log("Error in 11 getProcessingPartnerList", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
					}

				if(alMthdResp != null && alMthdResp.size() > 0)
				{
					rate = alMthdResp.get(2) == null ? "" : alMthdResp.get(2).toString() ;
				}

				
				if("911".equals(processingPartner) && "SN".equals(dest_country) && "CNY".equals(currTo))
				{
					rate = "7.34";
				}
		}
		return rate;
	}
	

	public int groupCurrencyBulkModifyMaker(ArrayList bulkData,String groupId)
	{    
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList			= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList	= new ArrayList<ArrayList<Integer>>();		
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		StringBuffer insQry								= new StringBuffer();
		StringBuffer updQry 							= new StringBuffer();
		int insertResult    							= -1;
		String strRate									= "";

		try
		{
			 
				updQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				//ArrayList bulkData		= new ArrayList();
				
				//bulkData = (ArrayList)bulkDataRes.get(x);

				strRate = checkRateExist(bulkData,"RANGE_EXIST");
				String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)bulkData.get(2));
				
				if(strRate != null && !"".equals(strRate)){

					updQry.append(" UPDATE GroupInterimRate			");
					updQry.append("	SET	currencyRate	= ?,		");
					updQry.append("		rateSource		= ?,		");
	 				updQry.append("		 updatedBy		 = ?,			");
					updQry.append("		updatedDate = getdate()		");
					updQry.append("		,recordStatus = 'A'		");
					
					updQry.append(" WHERE							");
					updQry.append("		groupId = ?					");
					updQry.append("		and processingPartner = ?	");
					updQry.append("		and countryCode = ?			");
					updQry.append("		and currencyCode = ?		");
					updQry.append("		and receiveModeCode		= ?		");
	 				
					params.add((String)bulkData.get(0));//newConvRate
					paramTypes.add(0);
					
					params.add((String)bulkData.get(8));//rateSource
					paramTypes.add(0);	
					//params.add((String)bulkData.get(1));//userId
					//paramTypes.add(0);
					params.add("-7");//userId
					paramTypes.add(0);
					
					params.add((String)bulkData.get(2));//grpId
					paramTypes.add(0);
					params.add((String)bulkData.get(7));//processingPartner
					paramTypes.add(0);
					params.add((String)bulkData.get(5));//recCountryCode
					paramTypes.add(0);
					params.add((String)bulkData.get(6));//recCurrCode
					paramTypes.add(0);
					
					params.add((String)bulkData.get(9));//receiveModeCode
					paramTypes.add(0);	
	
					quries.add(updQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				
				} 
				else
				{

					insQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					insQry.append(" INSERT INTO  GroupInterimRate 			");
					insQry.append("		      (groupId,						");//0
					insQry.append("		      countryCode		,			");//1
					insQry.append("		      currencyCode		,			");//2
					insQry.append("		      processingPartner	,			");//3
					insQry.append("		      currencyRate		,			");//4
					insQry.append("		      rateSource		,			");//5
					insQry.append("		      createdBy,					");//6
					insQry.append("		      createdDate,					");//7
					insQry.append("		      updatedBy,					");//8
					insQry.append("		      updatedDate,					");//9
					insQry.append("		      recordStatus,					");//10
					insQry.append("		      receiveModeCode				");//11
					insQry.append("			  )	values						");
					insQry.append("		    (								");
					insQry.append("		      ?,					");//0 
					insQry.append("		      ?,					");//1 
					insQry.append("		      ?,					");//2 
					insQry.append("		      ?,					");//3 
					insQry.append("		      ?,					");//4 
					insQry.append("		      ?,					");//5 
 					
					//insQry.append("		     (case when (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and receiveModeCode = '" + (String)bulkData.get(9) + "' and	recordStatus='A') is not null then (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and	recordStatus='A') else '-7' end ),					");//6
					
					//insQry.append("		     (case when (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and	recordStatus='A') is not null then (SELECT createdDate FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and	recordStatus='A') else "+currentdatetime+" end ),					");//7
					
 					
					//insQry.append("		     (case when (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and	recordStatus='A') is not null then (?) else '' end ),					");//8
 					
					//insQry.append("		     (case when (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and	recordStatus='A') is not null then (" + currentdatetime + ") else '' end ),					");//9
					insQry.append("		     (case when (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and receiveModeCode = '" + (String)bulkData.get(9) + "' and	recordStatus='A') is not null then (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and receiveModeCode = '" + (String)bulkData.get(9) + "' and	recordStatus='A') else '-7' end ),					");//6

					insQry.append("		     (case when (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and receiveModeCode = '" + (String)bulkData.get(9) + "' and	recordStatus='A') is not null then (SELECT createdDate FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and receiveModeCode = '" + (String)bulkData.get(9) + "' and	recordStatus='A') else "+currentdatetime+" end ),					");//7

					insQry.append("		     (case when (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and receiveModeCode = '" + (String)bulkData.get(9) + "' and	recordStatus='A') is not null then (?) else '' end ),					");//8

					insQry.append("		     (case when (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and receiveModeCode = '" + (String)bulkData.get(9) + "' and	recordStatus='A') is not null then (" + currentdatetime + ") else '' end ),					");//9

					insQry.append("		      'A',					");//10
 					insQry.append("		       ?					");//11
					insQry.append("		     )						");
		
					params.add((String)bulkData.get(2));//grpId
					paramTypes.add(0);
					
					params.add((String)bulkData.get(5));//recCountryCode
					paramTypes.add(0);
					params.add((String)bulkData.get(6));//recCurrCode
					paramTypes.add(0);
					params.add((String)bulkData.get(7));//processingPartner
					paramTypes.add(0);
					params.add((String)bulkData.get(0));//newConvRate
					paramTypes.add(0);
					params.add((String)bulkData.get(8));//rateSource
					paramTypes.add(0);	
					params.add("-7");//userId
					paramTypes.add(0);
					params.add((String)bulkData.get(9)); // receiveModeCode
					paramTypes.add(0);
					 
					
					quries.add(insQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
			 
			
			try 
			{
				
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);

				//Logger.log("groupCurrencyBulkModifyMaker : " + quries + " Params : " + paramsList, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);

				Logger.log("rate : "+(String)bulkData.get(0)+" :: recv country : "+(String)bulkData.get(6)+" :: insertResult : " + insertResult+"\n Recv_Mode_Code:"+(String)bulkData.get(9), "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in groupCurrencyBulkModifyMaker", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in groupCurrencyBulkModifyMaker", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,groupId);
			insertResult = -1;
		}
		finally
		{
			paramsList      = null;
			paramTypesList  = null;
			quries      = null;
			params      = null;
			paramTypes  = null;
			updQry      = null;
			insQry      = null;
		}
		return insertResult;
	}	

	public String checkRateExist(ArrayList bulkData, String source)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		int resResult = -1;
		String strRate = "";
		
		try
		{
			query.append(" SELECT currencyRate FROM GroupInterimRate WHERE groupId = ? and processingPartner = ? and countryCode = ? and currencyCode = ? and receiveModeCode = ? ");
			
			if("RANGE_EXIST".equals(source))
				query.append(" and	recordStatus='A'");
				
			params.add((String)bulkData.get(2));//grpId
			paramTypes.add(0);
			params.add((String)bulkData.get(7));//processingPartner
			paramTypes.add(0);
			params.add((String)bulkData.get(5));//recCountryCode
			paramTypes.add(0);
			params.add((String)bulkData.get(6));//recCurrCode
			paramTypes.add(0);
			params.add((String)bulkData.get(9));//recvModeCode
			paramTypes.add(0);
		
			result = repository.getRepositoryItems(query, params, paramTypes,(String)bulkData.get(2));
			Logger.log("checkRateExist query : " + query + "\n params : " + params + "\n result Data : " + result.size(), "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO);

			if(null != result && result.size() >0)
			{
				//resResult = -9;
				String tmpRes[] = (String[])result.get(0);
				
				strRate = tmpRes[0] ==null ? "0" : tmpRes[0];
			}
			 //Logger.log("checkRateExist query : " + query + "\n params : " + params + "\n result Data : " + resResult, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getRangeStatus", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,(String)bulkData.get(2));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return strRate;
	}
	
	public int updateLastAPICallDate(ArrayList bulkData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		int resResult = -1;
		String defRateUpdationFrequency = "";
		
		if(bulkData.size() > 9)
			defRateUpdationFrequency = (String)bulkData.get(10);
			
		try
		{			
			query.append(" select id,gtl.lastAPICall from GroupInterimRate gir 	");
			query.append(" left join GropDisbPartRateAPICallDtls gtl on gtl.groupIntrmRateId  =gir.id 	");
			query.append(" where  groupId = ? and processingPartner = ? 	");
			
			if(!"Once".equalsIgnoreCase(defRateUpdationFrequency))
				query.append(" and countryCode = ? and currencyCode = ?  and receiveModeCode = ?	");
			
			query.append(" and	recordStatus='A' 	");
			query.append(" and rateSource='API' 	");
			
			params.add((String)bulkData.get(2));//grpId
			paramTypes.add(0);
			params.add((String)bulkData.get(7));//processingPartner
			paramTypes.add(0);
			
			if(!"Once".equalsIgnoreCase(defRateUpdationFrequency)) {
				params.add((String)bulkData.get(5)); paramTypes.add(0); //recCountryCode
				params.add((String)bulkData.get(6)); paramTypes.add(0); //recCurrCode
				params.add((String)bulkData.get(9)); paramTypes.add(0); //recvModeCode
			}
			
			
			
			
			try
			{
				result = repository.getRepositoryItems(query, params, paramTypes,(String)bulkData.get(2));
				
			if(null != result && result.size() > 0)
			{
					
				for(int y = 0; y < result.size(); y++) {
					
					String [] temp = (String [])result.get(y);
					
					int strId = temp[0] == null ? 0 : (Integer.parseInt(temp[0]));
					String lastAPICall = temp[1] == null ? "" : temp[1];
					
					Logger.log("In updateLastAPICallDate bulkData : " + bulkData + "\n strId : " + strId + "\n lastAPICall: " + lastAPICall, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,(String)bulkData.get(2));
					
					query	   = null;
					params     = null;
					paramTypes = null;
					
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					query       = new StringBuffer();
					
					if(lastAPICall != null && !"".equals(lastAPICall))
					{
						//Update existing data
						
						query.append(" UPDATE GropDisbPartRateAPICallDtls SET lastAPICall = GETDATE() ");
						query.append(" WHERE groupIntrmRateId in(select id from GroupInterimRate ");
						query.append(" WHERE groupId = ? and processingPartner = ?			");
						
						if(!"Once".equalsIgnoreCase(defRateUpdationFrequency)) 
							query.append(" and countryCode = ? and currencyCode = ?	 and receiveModeCode = ?	 ");
						
						query.append(" and recordStatus = 'A'									");
						query.append(" and rateSource = 'API')									");
							
						params.add((String)bulkData.get(2));//grpId
						paramTypes.add(0);
						params.add((String)bulkData.get(7));//processingPartner
						paramTypes.add(0);
						
						if(!"Once".equalsIgnoreCase(defRateUpdationFrequency)) {
							params.add((String)bulkData.get(5)); paramTypes.add(0); //recCountryCode
							params.add((String)bulkData.get(6)); paramTypes.add(0); //recCurrCode
							params.add((String)bulkData.get(9)); paramTypes.add(0);//recvModeCode
						}
					
						try 
						{
							resResult = repository.executeQuery(query, params, paramTypes, (String)bulkData.get(2));
							Logger.log("1562 Update GropDisbPartRateAPICallDtls query : " + query + "\n params : " + params + " : resResult :"+resResult, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,(String)bulkData.get(2));
							
						}
						catch (Throwable t) 
						{
							Logger.log("Error in updateLastAPICallDate()", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)bulkData.get(2));
							resResult = -1;
						}
					}
					else
					{
						//Insert in table
						query.append(" INSERT INTO GropDisbPartRateAPICallDtls (groupIntrmRateId,lastAPICall) VALUES (?, GETDATE())");
							
						params.add(strId);//id
						paramTypes.add(1);
												
						try 
						{
							resResult = repository.executeQuery(query, params, paramTypes, (String)bulkData.get(2));
							Logger.log("1583 Insert GropDisbPartRateAPICallDtls query : " + query + "\n params : " + params + " : resResult :"+resResult, "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", null, Logger.INFO,(String)bulkData.get(2));
							
						}
						catch (Throwable t) 
						{
							Logger.log("Error in updateLastAPICallDate()", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL, (String)bulkData.get(2));
							resResult = -1;
						}
					}
				}
			
			}	
		}
			catch(Throwable t)
			{
				Logger.log("Error in updateLastAPICallDate", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,(String)bulkData.get(2));
			}
			finally
			{	
				query	   = null;
				params     = null;
				paramTypes = null;
			}
		}
		catch(Throwable t)
		{			 
			Logger.log("Error in getRangeStatus", "CalculateAvgRecvCurrRateForProcPartnerDaemon.java", "CalculateAvgRecvCurrRateForProcPartnerDaemon", t, Logger.CRITICAL,(String)bulkData.get(2));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return resResult;
	}
	
	public ArrayList GetGrpBankRateFetchScheduleConfigStatus(String groupId , String processingPartner, String recvCountry, String recvCurrency, String recvMode)
	{
		ArrayList result			 	= new ArrayList();
		ArrayList proceedForRateFetch = new ArrayList(); //"No";
		Logger.log("\n 1573 processingPartner :" + processingPartner + " recvCountry: " + recvCountry + " recvCurrency : "+ recvCurrency + " recvMode: "+ recvMode , "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", null, Logger.INFO);
		try{
			result = getGrpBankRateConfig(groupId , processingPartner, recvCountry, recvCurrency, recvMode);
			Logger.log("\n 12 getGrpBankRateConfig in result :" + result.size(), "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("\n 16Error in getGrpBankRateConfig", "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", t, Logger.CRITICAL);
		}
		
		try{
			
	        if (result == null || result.isEmpty()) { // 1 If no configuration exists, proceed with default execution
	            proceedForRateFetch.add("Yes");	//0
	            proceedForRateFetch.add("000");	//1
	            return proceedForRateFetch;
	        }
			
	        String rateUpdationFrequency = "";
	        for (Object obj : result) { 		// 2 If configuration exists, validate based on frequency type
				String[] row = (String[]) obj; 
				
						rateUpdationFrequency = getSafe(row, 4); 
	            String isCurrentTimeBtwStartEndTime = getSafe(row, 10);
	            String lastExecutionDurationMinutesPassed = getSafe(row, 11);
	            String isCallHappen = getSafe(row, 9);
	            String id = getSafe(row, 12);
	            String callCountStr = getSafe(row, 13);
				int callCount = callCountStr.isEmpty() ? 0 : Integer.parseInt(callCountStr);
	            
				Logger.log("\n 50 Schedule ID: " + id + " | Frequency: " + rateUpdationFrequency + " | isCallHappen: " + isCallHappen + " | isCurrentTimeBtwStartEndTime: " + isCurrentTimeBtwStartEndTime + " | lastExecutionDurationMinutesPassed: " + lastExecutionDurationMinutesPassed, "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", null, Logger.INFO);
	            
				if ("Y".equals(isCallHappen) && "ONCE".equals(rateUpdationFrequency)) { // If (isCallHappen = Y && rateUpdationFrequency is ONCE ) Then no 
					proceedForRateFetch.add("No");	//0
		            proceedForRateFetch.add("000");	//1
					//return proceedForRateFetch;
				}
			
				if ("MULTIPLE".equals(rateUpdationFrequency)) { 								// Condition 2.a -> MULTIPLE frequency
	                if ("Yes".equals(isCurrentTimeBtwStartEndTime) && "Yes".equals(lastExecutionDurationMinutesPassed)) {
	                    proceedForRateFetch.add("Yes");	//0
	    	            proceedForRateFetch.add(id);	//1
	                }
	            }
	            else if ("ONCE".equals(rateUpdationFrequency) && "N".equals(isCallHappen)) { 	// Condition 2.b -> ONCE frequency
	                if ("Yes".equals(isCurrentTimeBtwStartEndTime)) {
	                    proceedForRateFetch.add("Yes");	//0
	    	            proceedForRateFetch.add(id);	//1
	                }
	            }
	            else if ("TWICE".equals(rateUpdationFrequency)  && (callCount < 2)) { 			// Condition 2.c -> TWICE frequency  && callCount < 2
	                if ("Yes".equals(isCurrentTimeBtwStartEndTime) && "Yes".equals(lastExecutionDurationMinutesPassed)) {
	                    proceedForRateFetch.add("Yes");	//0
	    	            proceedForRateFetch.add(id);	//1
	                }
	            }
	        }
	        
	        if(proceedForRateFetch == null || proceedForRateFetch.isEmpty()) {
	        	proceedForRateFetch.add("No");	//0
	            proceedForRateFetch.add("000");	//1	        	
	        }
	        
	        proceedForRateFetch.add(rateUpdationFrequency);	//2
	        proceedForRateFetch.add(recvMode);	//3
	        proceedForRateFetch.add(recvCountry);	//4 recvCountry
	        proceedForRateFetch.add(recvCurrency);	//5 recvCurrency
	        
		}
		catch(Throwable t)
		{
			Logger.log("Error in GrpBankRateFetchScheduleConfig", "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", t, Logger.CRITICAL);
		}
		
		Logger.log("\n 100 Final return proceedForRateFetch : " + proceedForRateFetch, "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", null, Logger.INFO);

		return proceedForRateFetch;
	}

	public ArrayList getGrpBankRateConfig(String groupId , String processingPartner, String recvCountry, String recvCurrency, String recvMode)
	{
		StringBuffer querySelectPart 	= new StringBuffer();
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object>  params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		querySelectPart.append(" SELECT TOP 1										");
		querySelectPart.append("		 processingPartner						"); //0
		querySelectPart.append("		, recvCountryCode						"); //1
		querySelectPart.append("		, recvCurrencyCode						"); //2
		querySelectPart.append("		, RECVMODE								"); //3
		querySelectPart.append("		, rateUpdationFrequency					"); //4
		querySelectPart.append("		, startTime								"); //5
		querySelectPart.append("		, endTime								"); //6
		querySelectPart.append("		, durationInMins						"); //7
		querySelectPart.append("		, lastExecutionDtTime					"); //8
		querySelectPart.append("		, isCallHappen							"); //9
		
		querySelectPart.append("		, CASE WHEN CONVERT(TIME, GETDATE()) BETWEEN startTime AND endTime THEN 'Yes'  		");
		//querySelectPart.append("		 WHEN (durationInMins IS NOT NULL AND durationInMins != '') THEN 'Yes' 				");
		querySelectPart.append("		 ELSE 'No'  END as 'isCurrentTimeBtwStartEndTime' 									"); //10
		
		querySelectPart.append("		, CASE  																				"); 
		querySelectPart.append("		 WHEN lastExecutionDtTime IS NULL OR LTRIM(RTRIM(lastExecutionDtTime)) = '' THEN 'Yes'	"); 
		querySelectPart.append("		 WHEN DATEDIFF(MINUTE, lastExecutionDtTime, GETDATE()) > CAST(COALESCE(NULLIF(durationInMins, ''), '0') AS INT) THEN 'Yes'	"); 
		querySelectPart.append("		 ELSE 'No' END as 'lastExecutionDurationMinutesPassed'									"); //11
		querySelectPart.append("		, id 									"); //12
		querySelectPart.append("		, callCount								"); //13
		querySelectPart.append(" FROM											");
		querySelectPart.append("		GrpBankRateFetchScheduleConfig			");
		
		query.append(querySelectPart);
		
		query.append(" WHERE			 							");
		query.append("		    isActive = 'Y' 						");
		// query.append("		AND isCallHappen = 'N' 				");
		query.append("		AND groupId = ? 						");
		
		params.add(groupId);
		paramTypes.add(0);
		
			query.append("		AND processingPartner = ? 		");
			params.add(processingPartner); paramTypes.add(0);
			
			query.append(" AND (																					");
			query.append("     (recvCountryCode = ? AND recvCurrencyCode = ? AND recvMode = ? 		) OR            ");
			query.append("     (recvCountryCode = ? AND recvCurrencyCode = ? AND recvMode = 'ALL'	) OR            ");
			query.append("     (recvCountryCode = '' AND recvCurrencyCode = '' AND recvMode = 'ALL' )               ");
			query.append("   )                                                                                      ");
			query.append(" ORDER BY                                                                                 ");
			query.append("   CASE                                                                                   ");
			query.append("     WHEN recvCountryCode = ? AND recvCurrencyCode = ? AND recvMode = ? 		 THEN 1     ");
			query.append("     WHEN recvCountryCode = ? AND recvCurrencyCode = ? AND recvMode = 'ALL'	 THEN 2     ");
			query.append("     WHEN recvCountryCode = '' AND recvCurrencyCode = '' AND recvMode = 'ALL' THEN 3      ");
			query.append("   END                                                                                    ");

		
			params.add(recvCountry); 	paramTypes.add(0);
			params.add(recvCurrency); 	paramTypes.add(0);
			params.add(recvMode); 		paramTypes.add(0);
			params.add(recvCountry); 	paramTypes.add(0);
			params.add(recvCurrency); 	paramTypes.add(0);
			
			params.add(recvCountry); 	paramTypes.add(0);
			params.add(recvCurrency); 	paramTypes.add(0);
			params.add(recvMode); 		paramTypes.add(0);
			params.add(recvCountry); 	paramTypes.add(0);
			params.add(recvCurrency); 	paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			Logger.log("\n 80 GrpBankRateFetchScheduleConfig \n query :"+query + "\n params :" +params+ "\n result :" +result.size(), "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("85 Error in GrpBankRateFetchScheduleConfig", "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}
		
		Logger.log("\n 1820 result :" + result.size() , "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", null, Logger.INFO);
		
		return result;
	}

	private String getSafe(String[] arr, int index) {
	    if (arr == null || index >= arr.length || arr[index] == null) return "";
	    return arr[index].trim();
	}
	
	private String getSafeString(List<?> list, int index) {
	    return (list != null && list.size() > index && list.get(index) != null)  ? list.get(index).toString()  : null;
	}

	public int updateRateFetchConfig(String groupId, String id) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		
		updQry.append("UPDATE GrpBankRateFetchScheduleConfig  	");
		updQry.append(" SET 									");
		updQry.append(" isCallHappen = 'Y' 						");
		updQry.append(" , lastExecutionDtTime = getDate() 		");
		updQry.append(" , UPDATEDBY = '-7' 						");
		updQry.append(" , UPDATEDDATE = getDate() 				");
		updQry.append(" , callCount = callCount + 1 			");
		
		updQry.append("WHERE groupId = ? 						");
		updQry.append("AND id = ? 								");
			
		params.add(groupId); // groupId
		paramTypes.add(0);
		params.add(id); // id
		paramTypes.add(0);
				

		try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				Logger.log("\n 149 Updated updateRateFetchConfig \n query: " + updQry + " params: " + params + " result: " + updateResult, "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("Error updateRateFetchConfig", "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", t, Logger.CRITICAL);
			updateResult = -1;
		}
		return updateResult;
	}
	
	public String getGroupDisbPartRecvCntryRate(String groupId, String countryCode, String currencyCode, String processingPartner, String recvMode) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		String returnCurrencyRate = "";
		
		query.append(" SELECT	TOP 1				    								");
		query.append("			g.currencyRate					    					");//0
		query.append(" FROM 									    					");
		query.append("		 	GroupDisbPartRecvCntryRate g							");
		query.append("	WHERE 									    					");
		query.append("  	 g.groupId 		= ?                        					");
		query.append("  AND	g.countryCode	= ?                   						");
		query.append("  AND	g.currencyCode		= ?                   					");
		query.append("  AND	g.processingPartner		= ?                   				");
		query.append("  AND g.recvMode IN (? , '')                   					");
		query.append("  ORDER BY 														");
		query.append("  CASE                 											");
		query.append("  	WHEN g.recvMode = ?  THEN 1                 				");
		query.append("  	WHEN g.recvMode = '' THEN 2                 				");
		query.append("  END                 											");

		params.add(groupId);  paramTypes.add(0);
		params.add(countryCode);  paramTypes.add(0);
		params.add(currencyCode); paramTypes.add(0);
		params.add(processingPartner);  paramTypes.add(0);
		params.add(recvMode); paramTypes.add(0);
		params.add(recvMode); paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log(" getGroupDisbPartRecvCntryRate selQry: " + query + "\n params : " + params + "\n result : " + result.size(), "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", null, Logger.INFO);

			if (result != null && result.size() > 0) {
				for (int x = 0; x < result.size(); x++) {
					String[] temp = (String[]) result.get(x);
					returnCurrencyRate = temp[0] == null ? "" : temp[0];
				}
			}
		
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupDisbPartRecvCntryRate", "bankRateFetchScheduler.jsp", "bankRateFetchScheduler", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return returnCurrencyRate;
	}
	

	public static void main(String[] args) {
		CalculateAvgRecvCurrRateForProcPartnerDaemon daemon = new CalculateAvgRecvCurrRateForProcPartnerDaemon();
		daemon.callRateAgentAvgRateDaemon("ALN","SYSTEM","","");
	}

	public void processDaemon() {
		String daemon = "0";

		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();

		String datetime = bartDateFormat.format(currdt);
	}

}
