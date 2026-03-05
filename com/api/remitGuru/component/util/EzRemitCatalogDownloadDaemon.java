package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class EzRemitCatalogDownloadDaemon {
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();

	public static void main(String[] args) {
		EzRemitCatalogDownloadDaemon daemon = new EzRemitCatalogDownloadDaemon();	
		daemon.processDeamon();

	}
	public void processDeamon()
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{	
					if("BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals(((String)grpArr[i])) || "MCPP".equals((String)grpArr[i]) || "MAPP".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO,((String)grpArr[i]));
					
						EzRemitCatalogDownloadDaemon mgDeamon = new EzRemitCatalogDownloadDaemon();
					
						mgDeamon.callEzRemitStatusUpdate((String)grpArr[i]);
					}
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL);
		}
	}
	
	public void callEzRemitStatusUpdate(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "EZREMIT_DOWNLOAD_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("EZREMIT_DOWNLOAD_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", e, Logger.CRITICAL, groupId);
		}

		if(daemonResult != null && daemonResult.size() > 0)
		{
			for(int i=0; i < daemonResult.size(); i++)
			{
				String temp[] = (String [])daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}
		Logger.log("EZREMIT_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			com.api.remitGuru.component.util.EzRemitIntegration ezInt= new 
			com.api.remitGuru.component.util.EzRemitIntegration();

			ArrayList<String> tpData1 = new ArrayList<String>();
			String sendCurrencyCode="AED";
			String userId="-7";
			String modeList = "CP,MW,DC";
				
			String [] recvList =  modeList.split(",");

			for(int x = 0; x < recvList.length; x++)
			{
				String recvMode=recvList[x];
				
				HashMap<String, String> recvCountryListMap = new HashMap<>();
				
				tpData1.add(groupId);
				tpData1.add(userId);
				tpData1.add(sendCurrencyCode);
				tpData1.add(recvMode);
				
				try
				{
					recvCountryListMap = ezInt.EzRemitRecvCountryList(tpData1);
				}
				catch(Throwable t)
				{
					Logger.log("EzRemitRecvCountryList- Error while calling EzRemitRecvCountryList: " + tpData1, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
				}
				
				if(null != recvCountryListMap && recvCountryListMap.size() > 0)
				{
					String recvConListRes 	= recvCountryListMap.get("response") == null ? ""  : recvCountryListMap.get("response");
					String recvConListStatus= recvCountryListMap.get("apiStatus") == null ? ""  : recvCountryListMap.get("apiStatus");
					
					try 
					{
						JSONArray ary = new JSONArray(recvConListRes);
													
						for (int i = 0; i < ary.length(); i++) 
						{
							JSONObject jsonobject = ary.getJSONObject(i);
								
							ArrayList<String> reqData = new ArrayList<String>();
							
							reqData.add(jsonobject.toString());
							
							com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
				
							Map<String,String> resultHM = trjsonp.readJSONRequestData(reqData);	
										
							String countryCode = resultHM.get("countryCode")== null ? "" : resultHM.get("countryCode");
							String countryName = resultHM.get("countryName") == null ? "" : resultHM.get("countryName").trim();
							
							Logger.log("countryCode : " + countryCode, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO,groupId);
							
							if (null != countryCode && !"".equals (countryCode))
							{
								//recvcurrencyIntegration
							
								ArrayList<String> tpData2 = new ArrayList<String>();
								HashMap<String, String> recvCurrencyListMap = new HashMap<>();
								tpData2.add(groupId);
								tpData2.add(userId);
								tpData2.add(sendCurrencyCode);
								tpData2.add(recvMode);
								tpData2.add(countryCode);
								
								try
								{
									recvCurrencyListMap = ezInt.EzRemitRecvCurrencyList(tpData2);
								}
								catch(Throwable t)
								{
									Logger.log("EzRemitRecvCurrencyList- Error while calling EzRemitRecvCountryList: " + tpData2, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
								}
								
								if(null != recvCurrencyListMap && recvCurrencyListMap.size() > 0)
								{
									String recvCurListRes 	= recvCurrencyListMap.get("response") == null ? ""  : recvCurrencyListMap.get("response");
									String recvCurListStatus= recvCurrencyListMap.get("apiStatus") == null ? ""  : recvCurrencyListMap.get("apiStatus");
									
									try 
									{
										JSONArray ary1 = new JSONArray(recvCurListRes);
																	
										for (int j = 0; j < ary1.length(); j++) 
										{
											JSONObject jsonobject1 = ary1.getJSONObject(j);
												
											ArrayList<String> reqData1 = new ArrayList<String>();
											
											reqData1.add(jsonobject1.toString());
											
														
											Map<String,String> resultHM1 = trjsonp.readJSONRequestData(reqData1);	
														
											//Logger.log("parsed map : " + resultHM, "EzRemitCatalog.java", "EzRemitCatalog", null, Logger.INFO,groupId);
															
											String CurCode = resultHM1.get("CurCode")== null ? "" : resultHM1.get("CurCode");
											String CurName = resultHM1.get("CurName") == null ? "" : resultHM1.get("CurName").trim();
											
											Logger.log("CurCode : " + CurCode, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO,groupId);
											
											// RecvMode DC & MW
											if (("DC".equals(recvMode) || "MW".equals(recvMode)) && !"".equals(CurCode))
											{
												ArrayList<String> tpData3 = new ArrayList<String>();
												HashMap<String, String> recvBankListMap = new HashMap<>();
												tpData3.add(groupId);
												tpData3.add(userId);
												tpData3.add(sendCurrencyCode);
												tpData3.add(recvMode);
												tpData3.add(countryCode);
												tpData3.add(CurCode);
												
												try
												{
													recvBankListMap = ezInt.EzRemitPartnerBankList(tpData3);
												}
												catch(Throwable t)
												{
													Logger.log("EzRemitPartnerBankList- Error while calling EzRemitPartnerBankList: " + tpData3, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
												}
												
												if(null != recvBankListMap && recvBankListMap.size() > 0)
												{
													String bankListRes 	= recvBankListMap.get("response") == null ? ""  : recvBankListMap.get("response");
													String bankListStatus= recvBankListMap.get("apiStatus") == null ? ""  : recvBankListMap.get("apiStatus");
													
													try 
													{
														JSONArray ary2 = new JSONArray(bankListRes);
																					
														for (int l = 0; l < ary2.length(); l++) 
														{
															JSONObject jsonobject2 = ary2.getJSONObject(l);
																
															ArrayList<String> reqData2 = new ArrayList<String>();
															
															reqData2.add(jsonobject2.toString());
																														
															Map<String,String> resultHM2 = trjsonp.readJSONRequestData(reqData2);	
																		
															//Logger.log("parsed map : " + resultHM, "EzRemitCatalog.java", "EzRemitCatalog", null, Logger.INFO,groupId);
																			
															String partnerIdentifier = resultHM2.get("partnerIdentifier")== null ? "" : resultHM2.get("partnerIdentifier");
															String partnerName = resultHM2.get("partnerName") == null ? "" : resultHM2.get("partnerName").trim();
															
															Logger.log("partnerName : " + partnerName, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO,groupId);
															
															//	branch Details
															if (null != partnerIdentifier && !"".equals (partnerIdentifier))
															{
																ArrayList<String> tpData4 = new ArrayList<String>();
																HashMap<String, String> recvBranchListMap = new HashMap<>();
																tpData4.add(groupId);
																tpData4.add(userId);
																tpData4.add(sendCurrencyCode);
																tpData4.add(recvMode);
																tpData4.add(countryCode);
																tpData4.add(CurCode);
																tpData4.add(partnerIdentifier);
																
																try
																{
																	recvBranchListMap = ezInt.EzRemitPartnerBranchList(tpData4);
																}
																catch(Throwable t)
																{
																	Logger.log("EzRemitPartnerBankList- Error while calling EzRemitPartnerBankList: " + tpData4, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
																}
																
																if(null != recvBranchListMap && recvBranchListMap.size() > 0)
																{
																	String branchListRes 	= recvBranchListMap.get("response") == null ? ""  : recvBranchListMap.get("response");
																	String branchListStatus= recvBranchListMap.get("apiStatus") == null ? ""  : recvBranchListMap.get("apiStatus");
																	
																	try 
																	{
																		JSONArray ary3 = new JSONArray(branchListRes);
																									
																		for (int k = 0; k < ary3.length(); k++) 
																		{
																			JSONObject jsonobject3 = ary3.getJSONObject(k);
																				
																			ArrayList<String> reqData3 = new ArrayList<String>();
																			
																			reqData3.add(jsonobject3.toString());
																																		
																			Map<String,String> resultHM3 = trjsonp.readJSONRequestData(reqData3);	
																						
																			Logger.log("parsed map : " + resultHM, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO,groupId);
																							
																			String branchName = resultHM3.get("branchName")== null ? "" : resultHM3.get("branchName");
																			String branchCode = resultHM3.get("branchCode") == null ? "" : resultHM3.get("branchCode").trim();
																			
																			Logger.log("branchName : " + branchName, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO,groupId);
																		

																			// insert into table 
											
																			ArrayList<String> exrateData = new ArrayList<String>();
											
																			exrateData.add(groupId);//0			
																			exrateData.add(userId);	//1
																			exrateData.add(recvMode);//2
																			exrateData.add(sendCurrencyCode);//3					
																			exrateData.add(countryCode);	//4
																			exrateData.add(CurCode);	//5
																			exrateData.add(partnerName);	//6	
																			exrateData.add(partnerIdentifier);	//7	
																			exrateData.add(branchName);	//8
																			exrateData.add(branchCode);	//9	
																			exrateData.add("N");	//10
																			exrateData.add("11111"); //11
																			
																						
																			int insertResult	= -1;
																			
																			try
																			{
																				insertResult = insertEzRemitCatalogData(exrateData);
																			}
																			catch(Throwable t)
																			{
																				Logger.log("insertEzRemitCatalogData- Error in calling insertEzRemitCatalogData()", "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
																			}
																			
																			Logger.log("insertEzRemitCatalogData-"+partnerIdentifier+",insertResult:"+insertResult, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO, groupId);
																					
																		}
																	} 
																	catch (Throwable t) 
																	{
																		Logger.log("Error while calling parse ", "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
																	}
																}
															}
															
														}
													} 
													catch (Throwable t) 
													{
														Logger.log("Error while calling parse ", "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
													}
												}
											}
											
											//RecvMOde -CP
											else if ("CP".equals(recvMode))
											{
												ArrayList<String> tpData3 = new ArrayList<String>();
												HashMap<String, String> recvBankListMap = new HashMap<>();
												tpData3.add(groupId);
												tpData3.add(userId);
												tpData3.add(sendCurrencyCode);
												tpData3.add(recvMode);
												tpData3.add(countryCode);
												tpData3.add(CurCode);
												
												try
												{
													recvBankListMap = ezInt.EzRemitPayoutAgentList(tpData3);
												}
												catch(Throwable t)
												{
													Logger.log("EzRemitPayoutAgentList- Error while calling EzRemitPayoutAgentList: " + tpData3, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
												}
												
												if(null != recvBankListMap && recvBankListMap.size() > 0)
												{
													String bankListRes 	= recvBankListMap.get("response") == null ? ""  : recvBankListMap.get("response");
													String bankListStatus= recvBankListMap.get("apiStatus") == null ? ""  : recvBankListMap.get("apiStatus");
													
													try 
													{
														JSONArray ary2 = new JSONArray(bankListRes);
																					
														for (int l = 0; l < ary2.length(); l++) 
														{
															JSONObject jsonobject2 = ary2.getJSONObject(l);
																
															ArrayList<String> reqData2 = new ArrayList<String>();
															
															reqData2.add(jsonobject2.toString());
																														
															Map<String,String> resultHM2 = trjsonp.readJSONRequestData(reqData2);	
																		
															//Logger.log("parsed map : " + resultHM, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO,groupId);
																			
															String partnerIdentifier = resultHM2.get("agentIdentifier")== null ? "" : resultHM2.get("agentIdentifier");
															String partnerName = resultHM2.get("agentName") == null ? "" : resultHM2.get("agentName").trim();
															String isPool = resultHM2.get("isPool") == null ? "" : resultHM2.get("isPool").trim();

															Logger.log("partnerName : " + partnerName, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO,groupId);
															
															//	branch Details
															if (null != partnerIdentifier && !"".equals (partnerIdentifier) && !"Y".equals(isPool))
															{
																ArrayList<String> tpData4 = new ArrayList<String>();
																HashMap<String, String> recvBranchListMap = new HashMap<>();
																tpData4.add(groupId);
																tpData4.add(userId);
																tpData4.add(sendCurrencyCode);
																tpData4.add(recvMode);
																tpData4.add(countryCode);
																tpData4.add(CurCode);
																tpData4.add(partnerIdentifier);
																
																try
																{
																	recvBranchListMap = ezInt.EzRemitPayoutAgentBranchList(tpData4);
																}
																catch(Throwable t)
																{
																	Logger.log("EzRemitPayoutAgentBranchList- Error while calling EzRemitPayoutAgentBranchList: " + tpData4, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
																}
																
																if(null != recvBranchListMap && recvBranchListMap.size() > 0)
																{
																	String branchListRes 	= recvBranchListMap.get("response") == null ? ""  : recvBranchListMap.get("response");
																	String branchListStatus= recvBranchListMap.get("apiStatus") == null ? ""  : recvBranchListMap.get("apiStatus");
																													
																	try 
																	{
																		JSONArray ary3 = new JSONArray(branchListRes);
																									
																		for (int k = 0; k < ary3.length(); k++) 
																		{
																			
																			JSONObject jsonobject3 = ary3.getJSONObject(k);
																				
																			ArrayList<String> reqData3 = new ArrayList<String>();
																			
																			reqData3.add(jsonobject3.toString());
																																		
																			Map<String,String> resultHM3 = trjsonp.readJSONRequestData(reqData3);	
																						
																			Logger.log("parsed map : " + resultHM, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO,groupId);
																							
																			String branchName = resultHM3.get("branchName")== null ? "" : resultHM3.get("branchName");
																			String branchCode = resultHM3.get("branchIdentifier") == null ? "" : resultHM3.get("branchIdentifier").trim();
																			
																			Logger.log("branchName : " + branchName, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO,groupId);
																		
																			// insert into table 
											
																			ArrayList<String> exrateData = new ArrayList<String>();
											
																			exrateData.add(groupId);//0			
																			exrateData.add(userId);	//1
																			exrateData.add(recvMode);//2
																			exrateData.add(sendCurrencyCode);//3					
																			exrateData.add(countryCode);	//4
																			exrateData.add(CurCode);	//5
																			exrateData.add(partnerName);	//6	
																			exrateData.add(partnerIdentifier);	//7	
																			exrateData.add(branchName);	//8
																			exrateData.add(branchCode);	//9	
																			exrateData.add(isPool);	//10
																			exrateData.add("11111"); //11
																			
																						
																			int insertResult	= -1;
																			
																			try
																			{
																				insertResult = insertEzRemitCatalogData(exrateData);
																			}
																			catch(Throwable t)
																			{
																				Logger.log("insertEzRemitCatalogData- Error in calling insertEzRemitCatalogData()", "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
																			}
																			
																			Logger.log("insertEzRemitCatalogData-"+partnerIdentifier+",insertResult:"+insertResult, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO, groupId);
				
																		}
																	
																	} 
																	catch (Throwable t) 
																	{
																		Logger.log("Error while calling parse ", "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
																	}
																}
															}
															else if ("Y".equals(isPool))
															{
																// insert into table 
											
																ArrayList<String> exrateData = new ArrayList<String>();
											
																exrateData.add(groupId);//0			
																exrateData.add(userId);	//1
																exrateData.add(recvMode);//2
																exrateData.add(sendCurrencyCode);//3					
																exrateData.add(countryCode);	//4
																exrateData.add(CurCode);	//5
																exrateData.add(partnerName);	//6	
																exrateData.add(partnerIdentifier);	//7	
																exrateData.add("");	//8
																exrateData.add("");	//9	
																exrateData.add(isPool);	//10
																exrateData.add("11111"); //11
																
																			
																int insertResult	= -1;
																
																try
																{
																	insertResult = insertEzRemitCatalogData(exrateData);
																}
																catch(Throwable t)
																{
																	Logger.log("insertEzRemitCatalogData- Error in calling insertEzRemitCatalogData()", "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
																}
																
																Logger.log("insertEzRemitCatalogData-"+partnerIdentifier+",insertResult:"+insertResult, "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO, groupId);
															}
															
														}
													} 
													catch (Throwable t) 
													{
														Logger.log("Error while calling parse ", "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
													}
												}
											}
											
										}
									} 
									catch (Throwable t) 
									{
										Logger.log("Error while calling parse ", "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
									}
								}
							}		
						}
					} 
					catch (Throwable t) 
					{
						Logger.log("Error while calling parse ", "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
					}
				}
			}
		}
		else
		{
			Logger.log("EzRemitStatusUpdateDaemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", null, Logger.INFO, groupId);
		}
	}
	
	public int insertEzRemitCatalogData(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO EzRemitCatalogData(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			recvModeCode,					");//2
			insQry.append("			sendCurrencyCode,				");//3
			insQry.append("			recvCountryCode,				");//4
			insQry.append("			recvCurrencyCode,				");//5
			insQry.append("			bankName,						");//6
			insQry.append("			bankCode,						");//7
			insQry.append("			branchName,						");//8
			insQry.append("			branchCode,						");//9
			insQry.append("			isPool,							");//10
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");//11
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,							");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,			    			");//7
			insQry.append("		      ?,			    			");//8
			insQry.append("		      ?,							");//9
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");//11
			
			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);
			params.add((String)exRateData.get(7));
			paramTypes.add(0);
			params.add((String)exRateData.get(8));
			paramTypes.add(0);
			params.add((String)exRateData.get(9));
			paramTypes.add(0);
			params.add((String)exRateData.get(10));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(11));
			paramTypes.add(0);
		
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertEzRemitCatalogDetails inner catch", "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertEzRemitCatalogDetails", "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, (String)exRateData.get(0));
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return insertResult;
	}
	public ArrayList checkDaemonStatus(String groupId, String daemonName)
	{
		ArrayList daemonResult   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");
		
		if(!"ORACLE".equals(repository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");
		
		query.append(" WHERE				");
		query.append(" 		groupId = ?		");
		query.append(" 	AND	daemonName = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(daemonName);
		paramTypes.add(0);

		try
		{
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus",  "EzRemitCatalogDownloadDaemon.java", "EzRemitCatalog", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
}
