package com.api.remitGuru.component.util;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.api.remitGuru.component.domain.RGUser;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser;
import java.util.List;
public class KiaIntegrations {

	SQLRepository repository;

	RGUtil rgUtil = new RGUtil();

	private final String logFileName = "KiaIntegration";
	private final String callerFileName = "KiaIntegration";

	/**
	 * Default no parameter constructor
	 */

	public KiaIntegrations() {
		repository = new SQLRepository();
	}

	public HashMap<String, String> getApiPropDetails(String groupId, String apiName) {
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		HashMap<String, String> propMap = new HashMap<>();

		try {
			query.append(" SELECT                        			");
			query.append("		b.propName,			 				");// 0
			query.append("		b.propVal,			 				");// 1
			query.append("		b.isConnProperty,		         	");// 2
			query.append("		b.isConstant	         			");// 3
			query.append(" FROM							 			");
			query.append("		Integrations a, IntegrationPropDtls b	");
			query.append(" WHERE					     			");
			query.append("		a.groupId = ?	         			");
			query.append("	AND	a.apiName = ?	         			");
			query.append("	AND	a.intgId = b.intgId		         	");
			query.append("	AND	a.isActive = 'Y'	         		");
			query.append("	AND	b.isActive = 'Y'	         		");

			params.add(groupId);
			paramTypes.add(0);
			params.add(apiName.toUpperCase());
			paramTypes.add(0);

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getApiPropDetails", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		} finally {
			params = null;
			paramTypes = null;
			query = null;
		}

		RGUtil.decryptRowData(result, 1);

		if (null != result && result.size() > 0) {
			for (int i = 0; i < result.size(); i++) {
				String temp[] = (String[]) result.get(i);
				String propName = "", propValue = "";
				propName = (temp[0] == null ? "" : temp[0]);
				propValue = (temp[1] == null ? "" : temp[1]);

				propMap.put(propName, propValue);
			}
		}

		return propMap;
	}
	
	private String mapToString(Map<String,String> map) {
		if(null == map) return "";
		
		String mapAsString = map.entrySet()
                .stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining(", "));
		return mapAsString;
	}
	
	public ArrayList getKiaRequestConfig(ArrayList<String> reqList) {
		
		Map<String,String> combinationMap;
		ArrayList result = new ArrayList();
		String groupId= reqList.get(0);
		String event=reqList.get(1);
		String[] screenField;
			
		switch(event) {
		
		case "SEND_REG" :
			combinationMap=new HashMap<>();
			combinationMap.put("groupId", reqList.get(0));
			combinationMap.put("screenField", reqList.get(2));
			combinationMap.put("sendAgencyId", reqList.get(3));
			combinationMap.put("sendCountry", reqList.get(4));

			Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);

			result = getKiaConfigForMultipleCombination(combinationMap); //1. global +SENDER_NAME + send country + send agent

			Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);

			if (null != result && result.size()<= 0) {
				
				combinationMap.remove("sendCountry");
				combinationMap.put("sendAgencyId", reqList.get(3));
				Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);

				result = getKiaConfigForMultipleCombination(combinationMap);// 3. global +SENDER_NAME + send agent

				Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);

				if (null != result && result.size()<= 0) {
					combinationMap.remove("sendAgencyId");
					combinationMap.put("sendCountry", reqList.get(4));

					Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);

					result = getKiaConfigForMultipleCombination(combinationMap); //2. global +SENDER_NAME + send country


					Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
					if (null != result && result.size()<= 0) {
						combinationMap.remove("sendCountry");
						combinationMap.put("global", "global");
						Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);

						result = getKiaConfigForMultipleCombination(combinationMap);// 4. global +SENDER_NAME

						Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
					}
				}
				
			}
			break;
		case "RECV_REG" :
			
			combinationMap=new HashMap<>();
			//screenField=reqList.get(2).contains("|")? reqList.get(2).split("\\|") : new String[] {reqList.get(2)};
			 Logger.log("screenField : "+reqList.get(2), callerFileName, logFileName, null, Logger.INFO, groupId);

			//for(int i=0;i<screenField.length;i++) {
				combinationMap=new HashMap<>();

				combinationMap.put("groupId", reqList.get(0));
				combinationMap.put("screenField", reqList.get(2));
				//combinationMap.put("sendAgencyId", reqList.get(3));
				//combinationMap.put("sendCountry", reqList.get(4));
				combinationMap.put("recvCountry", reqList.get(6));
				
				Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
	
				result = getKiaConfigForMultipleCombination(combinationMap); //screenfield - BANK_NAME + recvcountry
				Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
				
				if (null != result && result.size()<= 0) { 
					combinationMap.remove("recvCountry");
					
					/*Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
					
					result = getKiaConfigForMultipleCombination(combinationMap); //screenfield - BANK_NAME + sendagent + sendcouontry 
					Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);

					if(null != result && result.size()<= 0) {
						combinationMap.remove("sendAgencyId");
						
						Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
						
						result = getKiaConfigForMultipleCombination(combinationMap); //screenfield - BANK_NAME + sendCountry 
						Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
						
						if(null != result && result.size()<= 0) {
							combinationMap.remove("sendCountry");
							combinationMap.put("sendAgencyId", reqList.get(3));

							Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
							
							result = getKiaConfigForMultipleCombination(combinationMap); //screenfield - BANK_NAME + sendagent 
							Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
							
							if(null != result && result.size()<= 0) {
								combinationMap.remove("sendAgencyId");
					*/
					combinationMap.put("global", "global");
					Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
					
					result = getKiaConfigForMultipleCombination(combinationMap); //screenfield - BANK_NAME + Global 
					Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
					
					if(result.size()>0) {
						break; //is result found then no need to check for next screen field
					}
				}
				else
					break;
				
						/*}
						else
							break;
					}
					else
						break;
				}
				else
					break;
				*/
				
			//}
			break;
		case "TXN_SEND" :
			
			combinationMap=new HashMap<>();
			combinationMap.put("groupId", reqList.get(0));
			combinationMap.put("screenField", reqList.get(2));
			combinationMap.put("sendAgencyId", reqList.get(3));
			combinationMap.put("sendCountry", reqList.get(4));
			combinationMap.put("recvAgencyId", reqList.get(5));
			combinationMap.put("recvCountry", reqList.get(6));
			
			Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);

			result = getKiaConfigForMultipleCombination(combinationMap); //SENDER_NAME + sendagent + sendcouontry + recvagent + recvcountry
			Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);

			if (null != result && result.size()<= 0) {
				combinationMap.remove("recvCountry");

				Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);

				result = getKiaConfigForMultipleCombination(combinationMap);//SENDER_NAME + sendagent + sendcouontry + recvagent
				Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
				
				if (null != result && result.size()<= 0) {
					combinationMap.put("sendAgencyId", reqList.get(3));
					combinationMap.put("sendCountry", reqList.get(4));
					combinationMap.put("recvAgencyId", reqList.get(5));
					combinationMap.put("recvCountry", reqList.get(6));
					combinationMap.remove("recvAgencyId");

					Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);

					result = getKiaConfigForMultipleCombination(combinationMap);//SENDER_NAME + sendagent + sendcouontry + recvcountry
					
					Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);

					if (null != result && result.size()<= 0) {
						combinationMap.put("sendAgencyId", reqList.get(3));
						combinationMap.put("sendCountry", reqList.get(4));
						combinationMap.put("recvAgencyId", reqList.get(5));
						combinationMap.put("recvCountry", reqList.get(6));
						combinationMap.remove("recvAgencyId");
						combinationMap.remove("recvCountry");
						Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
	
						result = getKiaConfigForMultipleCombination(combinationMap);//SENDER_NAME + sendagent + sendcouontry
						Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
						// : v3 ->
						if (null != result && result.size()<= 0) {
							combinationMap.put("sendAgencyId", reqList.get(3));
							combinationMap.put("sendCountry", reqList.get(4));
							combinationMap.put("recvAgencyId", reqList.get(5));
							combinationMap.put("recvCountry", reqList.get(6));
							
							combinationMap.remove("sendCountry");

							Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
	
							result = getKiaConfigForMultipleCombination(combinationMap);//SENDER_NAME +Sending agent+Receiving country +Receive agent
							Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);						
						
							if (null != result && result.size()<= 0) {
								combinationMap.put("sendAgencyId", reqList.get(3));
								combinationMap.put("sendCountry", reqList.get(4));
								combinationMap.put("recvAgencyId", reqList.get(5));
								combinationMap.put("recvCountry", reqList.get(6));
								
								combinationMap.remove("recvCountry");
								combinationMap.remove("sendCountry");
								
								Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
		
								result = getKiaConfigForMultipleCombination(combinationMap);//SENDER_NAME +Sending agent+Receive agent
								Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);						
							
								if (null != result && result.size()<= 0) {
									combinationMap.put("sendAgencyId", reqList.get(3));
									combinationMap.put("sendCountry", reqList.get(4));
									combinationMap.put("recvAgencyId", reqList.get(5));
									combinationMap.put("recvCountry", reqList.get(6));
									
									combinationMap.remove("sendCountry");
									combinationMap.remove("recvAgencyId");
									
									Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
			
									result = getKiaConfigForMultipleCombination(combinationMap);//SENDER_NAME +Sending agent+receiving country
									Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);	
									
									if (null != result && result.size()<= 0) {
										combinationMap.put("sendAgencyId", reqList.get(3));
										combinationMap.put("sendCountry", reqList.get(4));
										combinationMap.put("recvAgencyId", reqList.get(5));
										combinationMap.put("recvCountry", reqList.get(6));
										
										combinationMap.remove("sendAgencyId");
									

										Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
				
										result = getKiaConfigForMultipleCombination(combinationMap);//SENDER_NAME +Sending country +Receiving County+Receive agent
										Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
										
										if (null != result && result.size()<= 0) {
											combinationMap.put("sendAgencyId", reqList.get(3));
											combinationMap.put("sendCountry", reqList.get(4));
											combinationMap.put("recvAgencyId", reqList.get(5));
											combinationMap.put("recvCountry", reqList.get(6));
											
											combinationMap.remove("sendAgencyId");
											combinationMap.remove("recvCountry");

											Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
					
											result = getKiaConfigForMultipleCombination(combinationMap);//SENDER_NAME +Sending Country +Receive Agent
											Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
											
											if (null != result && result.size()<= 0) {
												combinationMap.put("sendAgencyId", reqList.get(3));
												combinationMap.put("sendCountry", reqList.get(4));
												combinationMap.put("recvAgencyId", reqList.get(5));
												combinationMap.put("recvCountry", reqList.get(6));
												
												combinationMap.remove("recvAgencyId");
												combinationMap.remove("sendAgencyId");
												

												Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
						
												result = getKiaConfigForMultipleCombination(combinationMap);//SENDER_NAME +Sending Country+Receiving Country
												Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
												
												if (null != result && result.size()<= 0) {
													combinationMap.put("sendAgencyId", reqList.get(3));
													combinationMap.put("sendCountry", reqList.get(4));
													combinationMap.put("recvAgencyId", reqList.get(5));
													combinationMap.put("recvCountry", reqList.get(6));
													
													combinationMap.remove("sendCountry");
													combinationMap.remove("recvCountry");
													combinationMap.remove("recvAgencyId");
													
					
													Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
							
													result = getKiaConfigForMultipleCombination(combinationMap);//SENDER_NAME + sendagent
													Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
													
													
									
													if (null != result && result.size()<= 0) {
														combinationMap.put("sendAgencyId", reqList.get(3));
														combinationMap.put("sendCountry", reqList.get(4));
														combinationMap.put("recvAgencyId", reqList.get(5));
														combinationMap.put("recvCountry", reqList.get(6));
														
														combinationMap.remove("sendAgencyId");
														combinationMap.remove("recvCountry");
														combinationMap.remove("recvAgencyId");
														Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
								
														result = getKiaConfigForMultipleCombination(combinationMap);//SENDER_NAME + sendCountry
														Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
														
								
									
														if (null != result && result.size()<= 0) {
															combinationMap.put("sendAgencyId", reqList.get(3));
															combinationMap.put("sendCountry", reqList.get(4));
															combinationMap.put("recvAgencyId", reqList.get(5));
															combinationMap.put("recvCountry", reqList.get(6));
															
															combinationMap.remove("sendAgencyId");
															combinationMap.remove("recvCountry");
															combinationMap.remove("recvAgencyId");
															combinationMap.remove("sendCountry");
															
															combinationMap.put("global", "global");
								
															Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
								
															result = getKiaConfigForMultipleCombination(combinationMap);//SENDER_NAME + GLOBAL
															Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
															
														}
													}
												}
											}
										}
									}
								}
								
							}
						}
					}
				}
				
			}
			
			break;
		case "TXN_RECV" :
			
			combinationMap=new HashMap<>();
			screenField=reqList.get(2).contains("|")? reqList.get(2).split("\\|") : new String[] {reqList.get(2)};
			Logger.log("screenField : "+screenField, callerFileName, logFileName, null, Logger.INFO, groupId);

			for(int i=0;i<screenField.length;i++) {
				combinationMap=new HashMap<>();
				combinationMap.put("groupId", reqList.get(0));
				combinationMap.put("screenField", screenField[i]);
				combinationMap.put("sendAgencyId", reqList.get(3));
				combinationMap.put("sendCountry", reqList.get(4));
				combinationMap.put("recvAgencyId", reqList.get(5));
				combinationMap.put("recvCountry", reqList.get(6));
				
				Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
	
				result = getKiaConfigForMultipleCombination(combinationMap); //BANK_NAME + sendagent + sendcouontry + recvagent + recvcountry
				Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
				
				if (null != result && result.size()<= 0) {
					combinationMap.put("sendAgencyId", reqList.get(3));
					combinationMap.put("sendCountry", reqList.get(4));
					combinationMap.put("recvAgencyId", reqList.get(5));
					combinationMap.put("recvCountry", reqList.get(6)); 
					combinationMap.remove("sendCountry");
					
					Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
					
					result = getKiaConfigForMultipleCombination(combinationMap); //Global+Bank Name+ Receiving country+Receive agent + Send Agent
					Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
					if (null != result && result.size()<= 0) { 
						combinationMap.put("sendAgencyId", reqList.get(3));
						combinationMap.put("sendCountry", reqList.get(4));
						combinationMap.put("recvAgencyId", reqList.get(5));
						combinationMap.put("recvCountry", reqList.get(6)); 
						combinationMap.remove("sendAgencyId");
						Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
						
						result = getKiaConfigForMultipleCombination(combinationMap); //Global+Bank Name+ Receiving country+Receive agent + Send Country
						Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);

						if (null != result && result.size()<= 0) { 
							combinationMap.put("sendAgencyId", reqList.get(3));
							combinationMap.put("sendCountry", reqList.get(4));
							combinationMap.put("recvAgencyId", reqList.get(5));
							combinationMap.put("recvCountry", reqList.get(6)); 
							combinationMap.remove("sendAgencyId");
							combinationMap.remove("sendCountry");
							Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
							
							result = getKiaConfigForMultipleCombination(combinationMap); //Global + Bank Name + Receive Country + Receive Agent
							Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
							
							if (null != result && result.size()<= 0) { 
								combinationMap.put("sendAgencyId", reqList.get(3));
								combinationMap.put("sendCountry", reqList.get(4));
								combinationMap.put("recvAgencyId", reqList.get(5));
								combinationMap.put("recvCountry", reqList.get(6)); 
								combinationMap.remove("recvCountry");
								Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
								
								result = getKiaConfigForMultipleCombination(combinationMap); //Global+Bank Name+ Receive agent + Send Country + Send Agent
								Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
								
								if (null != result && result.size()<= 0) { 
									combinationMap.put("sendAgencyId", reqList.get(3));
									combinationMap.put("sendCountry", reqList.get(4));
									combinationMap.put("recvAgencyId", reqList.get(5));
									combinationMap.put("recvCountry", reqList.get(6)); 
									combinationMap.remove("sendCountry");
									combinationMap.remove("recvCountry");
									Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
									
									result = getKiaConfigForMultipleCombination(combinationMap); //Global+Bank Name+ Receive agent + Send Agent
									Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
									
									if (null != result && result.size()<= 0) { 
										combinationMap.put("sendAgencyId", reqList.get(3));
										combinationMap.put("sendCountry", reqList.get(4));
										combinationMap.put("recvAgencyId", reqList.get(5));
										combinationMap.put("recvCountry", reqList.get(6)); 
										combinationMap.remove("sendAgencyId");
										combinationMap.remove("recvCountry");
										Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
										
										result = getKiaConfigForMultipleCombination(combinationMap); //Global+Bank Name+ Receive agent + Send Country
										Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
										
										if (null != result && result.size()<= 0) { 
											combinationMap.put("sendAgencyId", reqList.get(3));
											combinationMap.put("sendCountry", reqList.get(4));
											combinationMap.put("recvAgencyId", reqList.get(5));
											combinationMap.put("recvCountry", reqList.get(6)); 
											combinationMap.remove("recvAgencyId");
											Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
											
											result = getKiaConfigForMultipleCombination(combinationMap); //Global + Bank Name + Receive Country + Send Country + Send Agent
											Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
											
											if (null != result && result.size()<= 0) { 
												combinationMap.put("sendAgencyId", reqList.get(3));
												combinationMap.put("sendCountry", reqList.get(4));
												combinationMap.put("recvAgencyId", reqList.get(5));
												combinationMap.put("recvCountry", reqList.get(6)); 
												combinationMap.remove("recvAgencyId");
												combinationMap.remove("sendCountry");
												Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
												
												result = getKiaConfigForMultipleCombination(combinationMap); //Global + Bank Name + Receive Country + Send Agent
												Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
												
												if (null != result && result.size()<= 0) { 
													combinationMap.put("sendAgencyId", reqList.get(3));
													combinationMap.put("sendCountry", reqList.get(4));
													combinationMap.put("recvAgencyId", reqList.get(5));
													combinationMap.put("recvCountry", reqList.get(6)); 
													combinationMap.remove("recvAgencyId");
													combinationMap.remove("sendAgencyId");
													Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
													
													result = getKiaConfigForMultipleCombination(combinationMap); //Global + Bank Name + Receive Country + Send Country
													Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
													
													if (null != result && result.size()<= 0) { 
														combinationMap.put("sendAgencyId", reqList.get(3));
														combinationMap.put("sendCountry", reqList.get(4));
														combinationMap.put("recvAgencyId", reqList.get(5));
														combinationMap.put("recvCountry", reqList.get(6)); 
														combinationMap.remove("sendCountry");
														combinationMap.remove("recvCountry");
														combinationMap.remove("sendAgencyId");
														Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
														
														result = getKiaConfigForMultipleCombination(combinationMap); //Global + Bank Name + Receive Agent
														Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
														
														if (null != result && result.size()<= 0) { 
															combinationMap.put("sendAgencyId", reqList.get(3));
															combinationMap.put("sendCountry", reqList.get(4));
															combinationMap.put("recvAgencyId", reqList.get(5));
															combinationMap.put("recvCountry", reqList.get(6)); 
															combinationMap.remove("sendCountry");
															combinationMap.remove("recvAgencyId");
															combinationMap.remove("sendAgencyId");
															Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
															
															result = getKiaConfigForMultipleCombination(combinationMap); //Global + Bank Name + Receive Country
															Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
															
															if(null != result && result.size()<= 0) {
																
																combinationMap.remove("recvCountry");
																combinationMap.put("global", "global");
																
																Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
																
																result = getKiaConfigForMultipleCombination(combinationMap); //BANK_NAME  
																Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
																
																if(result.size()>0) {
																	
																	break; //is result found then no need to check for next screen field
																}
																
															}
															else
																break;
														}
														else
															break;
													}
													else
														break;
												}
												else
													break;
											}
											else
												break;
										}
										else
											break;
									}
									else
										break;
									
									
								}
								else
									break;
							}
							else
								break;
						}
						else
							break;
					}
					else
						break;
				}
				else
					break;
				
				
			}//for
			
			break;
			
			case "AGN_OWNER_SEND" :

				combinationMap=new HashMap<>();
				combinationMap.put("groupId", reqList.get(0));
				combinationMap.put("screenField", reqList.get(2));
				combinationMap.put("sendAgencyId", reqList.get(3));
				combinationMap.put("sendCountry", reqList.get(4));
				
				Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
	
				result = getKiaConfigForMultipleCombination(combinationMap); //SCREEN_FIELD + sendagent + sendcouontry 
				Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
				
				if (null != result && result.size()<= 0) { 
					combinationMap.remove("sendAgencyId");
					
					Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
					
					result = getKiaConfigForMultipleCombination(combinationMap); //SCREEN_FIELD + sendCountry 
					Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
					
					if (null != result && result.size()<= 0) { 
						combinationMap.remove("sendCountry");
						combinationMap.put("sendAgencyId", reqList.get(3));

						Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
						
						result = getKiaConfigForMultipleCombination(combinationMap); //SCREEN_FIELD + sendAgent 
						Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
						
						if(null != result && result.size()<= 0) {
							
							combinationMap.remove("sendAgencyId");
							combinationMap.put("global", "global");
							
							Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
							
							result = getKiaConfigForMultipleCombination(combinationMap); ////SCREEN_FIELD + global 
							Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
							
							
							
						}
						
					}
					
				}
				
				break;
				
			case "AGN_OWNER_RECV" :

				combinationMap=new HashMap<>();
				combinationMap.put("groupId", reqList.get(0));
				combinationMap.put("screenField", reqList.get(2));
				combinationMap.put("recvAgencyId", reqList.get(5));
				combinationMap.put("recvCountry", reqList.get(6));
				
				Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
	
				result = getKiaConfigForMultipleCombination(combinationMap); //SCREEN_FIELD+recvagent + recvcountry
				Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
				
				if (null != result && result.size()<= 0) { 
					combinationMap.remove("recvAgencyId");
					
					Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
					
					result = getKiaConfigForMultipleCombination(combinationMap); //SCREEN_FIELD  + recvcountry
					Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
					
					if (null != result && result.size()<= 0) { 
						combinationMap.remove("recvCountry");
						combinationMap.put("recvAgencyId", reqList.get(5));

						Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
						
						result = getKiaConfigForMultipleCombination(combinationMap); //SCREEN_FIELD  + recvAgent
						Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
						
						if(null != result && result.size()<= 0) {
							
							combinationMap.remove("recvAgencyId");
							combinationMap.put("global", "global");
							
							Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
							
							result = getKiaConfigForMultipleCombination(combinationMap); ////SCREEN_FIELD + global 
							Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
							
							
							
						}
						
					}
				}
				
				break;
				
			case "AGN_OWNER_BOTH" :
				
				combinationMap=new HashMap<>();
				screenField=reqList.get(2).contains("|")? reqList.get(2).split("\\|") : new String[] {reqList.get(2)};
				Logger.log("screenField : "+screenField, callerFileName, logFileName, null, Logger.INFO, groupId);

				for(int i=0;i<screenField.length;i++) {
					combinationMap=new HashMap<>();
					combinationMap.put("groupId", reqList.get(0));
					combinationMap.put("screenField", screenField[i]);
					
					

					if(screenField[i].equals("SENDER_NAME")) {
						combinationMap.put("sendAgencyId", reqList.get(3));
						combinationMap.put("sendCountry", reqList.get(4));
						
						Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
			
						result = getKiaConfigForMultipleCombination(combinationMap); //SCREEN_FIELD+ sendAgencyId+sendCountry
						Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
						
						if (null != result && result.size()<= 0) { 
							combinationMap.remove("sendAgencyId");
							
							Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
							
							result = getKiaConfigForMultipleCombination(combinationMap); //SCREEN_FIELD  + sendCountry
							Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
							
							if (null != result && result.size()<= 0) { 
								combinationMap.remove("sendCountry");
								combinationMap.put("sendAgencyId", reqList.get(3));
		
								Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
								
								result = getKiaConfigForMultipleCombination(combinationMap); //SCREEN_FIELD  + sendAgencyId
								Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
								if(null != result && result.size()<= 0) {
									
									combinationMap.remove("sendAgencyId");
									combinationMap.put("global", "global");
									
									Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
									
									result = getKiaConfigForMultipleCombination(combinationMap); //BANK_NAME  
									Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
									
									if(result.size()>0) {
										
										break; //is result found then no need to check for next screen field
									}
									
								}
								else
									break;
							}
							else
								break;
						}
						else 
							break;
					}
					else if(screenField[i].equals("BENEFICIARY_NAME")) {
						combinationMap.put("recvAgencyId", reqList.get(5));
						combinationMap.put("recvCountry", reqList.get(6));
						
						Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
						
						result = getKiaConfigForMultipleCombination(combinationMap); //SCREEN_FIELD+ recvAgencyId+recvCountry
						Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
						
						if (null != result && result.size()<= 0) { 
							combinationMap.remove("recvAgencyId");
							
							Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
							
							result = getKiaConfigForMultipleCombination(combinationMap); //SCREEN_FIELD  + sendCountry
							Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
							
							if (null != result && result.size()<= 0) { 
								combinationMap.remove("recvCountry");
								combinationMap.put("recvAgencyId", reqList.get(5));
		
								Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
								
								result = getKiaConfigForMultipleCombination(combinationMap); //SCREEN_FIELD  + recvAgencyId
								Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
								if(null != result && result.size()<= 0) {
									
									combinationMap.remove("recvAgencyId");
									combinationMap.put("global", "global");
									
									Logger.log("getting for combinamtion : "+mapToString(combinationMap), callerFileName, logFileName, null, Logger.INFO, groupId);
									
									result = getKiaConfigForMultipleCombination(combinationMap); //BANK_NAME  +global
									Logger.log("result : "+result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
									
									if(result.size()>0) {
										
										break; //is result found then no need to check for next screen field
									}
									
								}
								else
									break;
							}
							else
								break;
						}
						else 
							break;
					}
				}//for
				
				break;

		}//switch
		
		

		return result;
	}
	
	public ArrayList getKiaConfigForMultipleCombination(Map<String,String> combinationMap) {
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		HashMap<String, String> propMap = new HashMap<>();
		
		String groupId=combinationMap.get("groupId");

		try {
			query.append(" SELECT									");
			query.append(" 		 [id]								");//0
			query.append(" 		,[groupId]							");//1 
			query.append(" 		,[identifier]						");//2 
			query.append(" 		,[agencyId]							");//3 
			query.append("		,[countryCode]						");//4
			query.append("		,[nameMatchPer]						");//5
			query.append("		,[overallMatchPer]					");//6
			query.append(" 		,[screeningListName]				");//7 
			query.append(" 		,[screenFields]						");//8 
			query.append(" 		,[keywords]							");//9
			query.append(" 		,[categories]						");//10
			query.append(" 		,[pepCountries]						");//11 
			query.append(" 		,[pepScreenFields]					");//12
			query.append(" 		,[isActive]							");
			query.append(" 		,[Recordstatus]						");
			query.append(" 		,[CREATEDBY]						");  //15
			query.append(" 		,[CREATEDDATE]						"); 
			query.append(" 		,[UPDATEDBY]						"); 
			query.append(" 		,[UPDATEDDATE]						"); 
			query.append(" 		,[makerRemark]						"); 
			query.append(" 		,[checkerRemark]					");//20
			query.append(" 		,[authorizedBy]						");
			query.append(" 		,[authorizedDate]					");
			
			
			query.append(" FROM							 			");
			query.append("		KiyaRequestConfiguration			");
			query.append(" WHERE					     			");
			query.append("		groupId = ?	         				");
			query.append("	AND	screenFields = ?	         		");
			
			if(combinationMap.containsKey("sendAgencyId") && null!=combinationMap.get("sendAgencyId"))
				query.append("	AND	agencyId = ?		         	");
			else
				query.append("	AND	agencyId IS NULL		         ");

			if(combinationMap.containsKey("sendCountry") && null!=combinationMap.get("sendCountry"))
				query.append("	AND	countryCode = ?		         	");
			else
				query.append("	AND	countryCode IS NULL		         ");

			if(combinationMap.containsKey("recvAgencyId") && null!=combinationMap.get("recvAgencyId"))
				query.append("	AND	recvAgencyId = ?		         	");
			else
				query.append("	AND	recvAgencyId IS NULL		         ");
			
			if(combinationMap.containsKey("recvCountry") && null!=combinationMap.get("recvCountry"))
				query.append("	AND	recvCountryCode = ?		         	");
			else
				query.append("	AND	recvCountryCode IS NULL		         ");
			
			if(combinationMap.containsKey("global") && null!=combinationMap.get("global"))
				query.append("	AND	identifier = 'Global'		     ");
			
			query.append("	AND	isActive = 'Y'	         		");
			query.append("	AND	Recordstatus = 'A'	         		");

			params.add(groupId);
			paramTypes.add(0);
			params.add(combinationMap.get("screenField"));
			paramTypes.add(0);
			
			if(combinationMap.containsKey("sendAgencyId") && null!=combinationMap.get("sendAgencyId")) {
				params.add(combinationMap.get("sendAgencyId"));
				paramTypes.add(0);
			}
			
			if(combinationMap.containsKey("sendCountry") && null!=combinationMap.get("sendCountry")) {
				params.add(combinationMap.get("sendCountry"));
				paramTypes.add(0);
			}
			
			if(combinationMap.containsKey("recvAgencyId") && null!=combinationMap.get("recvAgencyId")) {
				params.add(combinationMap.get("recvAgencyId"));
				paramTypes.add(0);
			}
			
			if(combinationMap.containsKey("recvCountry") && null!=combinationMap.get("recvCountry")) {
				params.add(combinationMap.get("recvCountry"));
				paramTypes.add(0);
			}
			
			Logger.log("query : "+query+"\n params :"+params, callerFileName, logFileName, null, Logger.INFO, groupId);

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
		} catch (Throwable t) {
			Logger.log("Error in getApiPropDetails", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		} finally {
			params = null;
			paramTypes = null;
			query = null;
		}
		
		return result;
	}
	
	public ArrayList getKiaRequestConfigByAgency(String groupId, String agencyId) {
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		HashMap<String, String> propMap = new HashMap<>();

		try {
			query.append(" SELECT									");
			query.append(" 		 [id]								");//0
			query.append(" 		,[groupId]							");//1 
			query.append(" 		,[identifier]						");//2 
			query.append(" 		,[agencyId]							");//3 
			query.append("		,[countryCode]						");//4
			query.append("		,[nameMatchPer]						");//5
			query.append("		,[overallMatchPer]					");//6
			query.append(" 		,[screeningListName]				");//7 
			query.append(" 		,[screenFields]						");//8 
			query.append(" 		,[keywords]							");//9
			query.append(" 		,[categories]						");//10
			query.append(" 		,[pepCountries]						");//11 
			query.append(" 		,[pepScreenFields]					");//12
			query.append(" 		,[isActive]							");
			query.append(" 		,[Recordstatus]						");
			query.append(" 		,[CREATEDBY]						");  //15
			query.append(" 		,[CREATEDDATE]						"); 
			query.append(" 		,[UPDATEDBY]						"); 
			query.append(" 		,[UPDATEDDATE]						"); 
			query.append(" 		,[makerRemark]						"); 
			query.append(" 		,[checkerRemark]					");//20
			query.append(" 		,[authorizedBy]						");
			query.append(" 		,[authorizedDate]					");
			
			
			query.append(" FROM							 			");
			query.append("		KiyaRequestConfiguration			");
			query.append(" WHERE					     			");
			query.append("		groupId = ?	         				");
			query.append("	AND	agencyId = ?	         			");
			query.append("	AND	isActive = 'Y'	         		");
			query.append("	AND	Recordstatus = 'A'	         		");

			params.add(groupId);
			paramTypes.add(0);
			params.add(agencyId);
			paramTypes.add(0);
			

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getApiPropDetails", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		} finally {
			params = null;
			paramTypes = null;
			query = null;
		}

		

		

		return result;
	}
	
	public ArrayList getKiaRequestConfigForGlobal(String groupId) {
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		HashMap<String, String> propMap = new HashMap<>();

		try {
			query.append(" SELECT									");
			query.append(" 		 [id]								");//0
			query.append(" 		,[groupId]							");//1 
			query.append(" 		,[identifier]						");//2 
			query.append(" 		,[agencyId]							");//3 
			query.append("		,[countryCode]						");//4
			query.append("		,[nameMatchPer]						");//5
			query.append("		,[overallMatchPer]					");//6
			query.append(" 		,[screeningListName]				");//7 
			query.append(" 		,[screenFields]						");//8 
			query.append(" 		,[keywords]							");//9
			query.append(" 		,[categories]						");//10
			query.append(" 		,[pepCountries]						");//11 
			query.append(" 		,[pepScreenFields]					");//12
			query.append(" 		,[isActive]							");
			query.append(" 		,[Recordstatus]						");
			query.append(" 		,[CREATEDBY]						");  //15
			query.append(" 		,[CREATEDDATE]						"); 
			query.append(" 		,[UPDATEDBY]						"); 
			query.append(" 		,[UPDATEDDATE]						"); 
			query.append(" 		,[makerRemark]						"); 
			query.append(" 		,[checkerRemark]					");//20
			query.append(" 		,[authorizedBy]						");
			query.append(" 		,[authorizedDate]					");
			
			
			query.append(" FROM							 			");
			query.append("		KiyaRequestConfiguration			");
			query.append(" WHERE					     			");
			query.append("		groupId = ?	         				");
			query.append("	AND	identifier = 'Global'	         			");
			query.append("	AND	isActive = 'Y'	         		");
			query.append("	AND	Recordstatus = 'A'	         		");

			params.add(groupId);
			paramTypes.add(0);
			
			

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getApiPropDetails", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		} finally {
			params = null;
			paramTypes = null;
			query = null;
		}

		

		

		return result;
	}

	public int insertKiaData(ArrayList data) {
		
		Logger.log("In insertKiaData \n data :: " + data, callerFileName, "DoKiaAndFraudCheck", null, Logger.INFO);
		
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);
		String recvNickname = "", agencyid ="", agentownerid ="";
		
		Logger.log("before query formation", callerFileName, "DoKiaAndFraudCheck", null, Logger.INFO);
		
		if(data.size() > 8)
			recvNickname = (String) data.get(8);
		
		if(data.size() > 9)
		{
			agencyid = (String) data.get(9);
			agentownerid = (String) data.get(10);
		}
		

		try {
			insQry.append(" INSERT INTO KiaReqResDtls (		");
			insQry.append("			groupId,						");// 0
			insQry.append("			userId,							");// 1
			insQry.append("			systemTraceAuditNumber,			");// 2
			insQry.append("			apiRequest,						");// 3
			insQry.append("			status,							");// 4
			insQry.append("			operation,						");// 5
			insQry.append("			createdBy,						");// 6
			insQry.append("			createdUlId,					");// 7
			insQry.append("			createdDate,					");// 8
			insQry.append("			recvNickName,					");// 9
			insQry.append("			agencyid,						");//10
			insQry.append("			agencyownerid)	VALUES	(		");
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,			    			");// 1
			insQry.append("		      ?,			    			");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		      ?,							");// 6
			insQry.append("		      ?,							");// 7
			insQry.append("		 " + Constants.currentdatetime + ",	");// createdDate
			insQry.append("		      ?,							");// 8 recvNickName
			insQry.append("		      ?,							");// 9 agencyid
			insQry.append("		      ?)							");// 10 ownerinfoid

			params.add(data.get(0)); // groupId
			paramTypes.add(0);
			params.add(data.get(1)); // userId
			paramTypes.add(0);
			params.add(data.get(2)); // systemTraceAuditNumber
			paramTypes.add(0);
			params.add(data.get(3)); // apiRequest
			paramTypes.add(0);
			params.add(data.get(4)); // status
			paramTypes.add(0);
			params.add(data.get(5)); // operation
			paramTypes.add(0);
			params.add(data.get(6)); // createdBy
			paramTypes.add(0);
			params.add(data.get(7)); // createdUlId
			paramTypes.add(0);
			
			params.add(recvNickname); // recvNickName
			paramTypes.add(0);
			
			params.add(agencyid); // agencyid
			paramTypes.add(0);
			
			params.add(agentownerid); // agentownerid
			paramTypes.add(0);
			
			Logger.log("In insertKiaData \n insQry :: " + insQry+"\n params :"+params, callerFileName, "DoKiaAndFraudCheck", null, Logger.INFO);

			try {
				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "ID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
				
				Logger.log("\n\n 137 insertKiaData \n insQry :: " + insQry +"\n params :: "+ params +"\n groupId :: "+ groupId +"\n insertResult :: "+insertResult, callerFileName, "DoKiaAndFraudCheck", null, Logger.INFO);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertKiaData inner catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertKiaData outer catch", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	public int updateKiaData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) data.get(0);

		try {
			updQry.append(" UPDATE	KiaReqResDtls SET			");
			updQry.append("			apiResponse			= ? ,		");// 3
			updQry.append("			status				= ? ,		");// 4
			updQry.append("			updatedBy			= ? ,		");// 5
			updQry.append("			updatedUlId			= ?	,		");// 6
			updQry.append("			updatedDate			=" + Constants.currentdatetime);
			if(data.size() > 8) {
			updQry.append("			,EVENT				= ?			");// 7
			updQry.append("			,RGTN				= ?			");// 8
			updQry.append("			,RESULT				= ?			");// 9
			}
			updQry.append(" WHERE	groupId				= ? 		");// 0
			updQry.append(" 	AND	userId				= ? 	    ");// 1
			updQry.append(" 	AND	id					= ? 	    ");// 2

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(data.get(3));// apiResponse
			paramTypes.add(0);
			params.add(data.get(4));// status
			paramTypes.add(0);
			params.add(data.get(5));// updatedBy
			paramTypes.add(0);
			params.add(data.get(6));// updatedUlId
			paramTypes.add(0);
			if(data.size() > 8) {
				params.add(data.get(7));// EVENT
				paramTypes.add(0);
				params.add(data.get(8));// RGTN
				paramTypes.add(0);
				params.add(data.get(9));// fraudCheckResult
				paramTypes.add(0);				
			}
			params.add(data.get(0));// groupId
			paramTypes.add(0);
			params.add(data.get(1));// userId
			paramTypes.add(0);
			params.add(data.get(2));// table id
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				Logger.log("\n\n 204 updQry :: " + updQry +"\n params :: "+ params +"\n groupId :: "+ groupId +"\n updateResult :: "+ updateResult, callerFileName, "DoKiaAndFraudCheck", null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in updateKiaData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateKiaData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}

	public Map<String, Object> getAccessToken(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "";

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);

		String apiName = "KIA_GET_ACCESS_TOKEN";
		String methodName = "getAccessToken";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if ("Y".equals(api.getIntgCallFlag())) {
			String loginId = "", password = "", readTimeOut = "", connectionTimeOut = "";

			HashMap<String, String> propMap = new HashMap<>();
			try {
				propMap = getApiPropDetails(groupId, apiName);
			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {

				loginId = propMap.get("loginId") == null ? "" : propMap.get("loginId");
				password = propMap.get("password") == null ? "" : propMap.get("password");

				readTimeOut = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
//			reqPropertyMap.put("Accept", "application/json");
//			reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
//			reqPropertyMap.put("apiKey", loginId);
//			reqPropertyMap.put("apiKeyID", password);
			api.setReqPropertyMap(reqPropertyMap);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(loginId);
			reqValueList.add(password);
			api.setReqValueList(reqValueList);
			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyData();
			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 12);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId
			reqRespData.add(userId); // userId
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber
			reqRespData.add(api.getRequestBodyEncrypted()); // apiRequest
			reqRespData.add("P"); // status
			reqRespData.add(apiName); // operation
			reqRespData.add(userId); // createdBy
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			int insertResult = -1;
			try {
				insertResult = insertKiaData(reqRespData);
				api.setReqId("" + insertResult);
			} catch (Throwable t) {
				Logger.log("Error while calling insertKiaData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					apiResp = api.executeApi();
					//TODO : Remove hardcoded
					//apiResp="{\"token\":\"E/ZpZ7/j/ylTqk3R8GpAjg==\",\"validTill\":\"02 Aug 2024 03:25:46\"}";
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("executeApi response : " + apiResp, callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response

				HashMap<String, String> parsedResponse = new HashMap<>();

				if (null != apiResp && !"".equals(apiResp)) {
					try {
						ArrayList<String> responseData = new ArrayList<>();
						responseData.add(apiResp);
						parsedResponse = new TransferRequestJSONParser().readJSONRequestData(responseData);

					} catch (Throwable t) {
						Logger.log("Error while parsing response", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
					}
				}

				Logger.log("parsedResponse : " + parsedResponse + " length :" + parsedResponse.size(), callerFileName, logFileName, null, Logger.INFO, groupId);

				String token = "", validTill = "";
				String error = "", error_description = "";

				if (null != parsedResponse && parsedResponse.size() > 0) {
					token = parsedResponse.get("token") == null ? "" : parsedResponse.get("token").trim();
					validTill = parsedResponse.get("validTill") == null ? "" : parsedResponse.get("validTill").trim();

//					error = parsedResponse.get("error") == null ? "" : parsedResponse.get("error").trim();
//					error_description = parsedResponse.get("error_description") == null ? "" : parsedResponse.get("error_description").trim();
				}

				//TODO : Remove hardcoded
				//token="E/ZpZ7/j/ylTqk3R8GpAjg==";
				Logger.log("parsedResponse :" + parsedResponse + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

				if (null != apiResp && !"".equals(apiResp)) {
					if (token != null && !token.isEmpty()) {
						apiRespMsg = "SUCCESS";
						apiStatus = "S";
					} else {
						apiRespMsg = "FAIL";
						apiStatus = "F";
					}

					apiRespMap.put("token", token);
					apiRespMap.put("validTill", validTill);

					apiRespMap.put("error", error);
					apiRespMap.put("error_description", error_description);
				} else {
					apiStatus = "F";
					apiRespMsg = "FAIL";
				}

				reqRespData = new ArrayList();

				reqRespData.add(groupId); // groupId
				reqRespData.add(userId); // userId
				reqRespData.add("" + insertResult); // table id
				reqRespData.add(apiResp); // response
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

				int updateResult = -1;
				try {
					updateResult = updateKiaData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateKiaData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Kia Integration data end
				Logger.log("updateKiaData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		} else {
			Logger.log("Integartion stopped due to issues " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
//		apiRespMap.put("apiRespMsg", apiRespMsg);
//		apiRespMap.put("apiResp", apiResp);

		return apiRespMap;
	}

	@SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public Map<String, Object> scanIndividual(ArrayList<String> requestData) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "", customerType="";
		String kiaResult = "", recvnickname ="", agencyId = "", ownerid = "", sendCountry="",event="",screenFields="",recvAgencyId="",recvCountry="", recvBankName="";
		StringBuffer sb_apiResp = new StringBuffer();

		groupId = requestData.get(0) == null ? "" : requestData.get(0);
		userId = requestData.get(1) == null ? "" : requestData.get(1);
		
		Logger.log("In scanIndividual  :" + requestData + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
		
		if(requestData.size()>10)
			recvnickname = requestData.get(10) == null ? "" : requestData.get(10);
		
		if(requestData.size()>11)
		{
			agencyId = requestData.get(11) == null ? "" : requestData.get(11);
			ownerid = requestData.get(12) == null ? "" : requestData.get(12);
		}
		//Added by RL on 01Aug2024
		
		if(requestData.size()>=14) {
			
			agencyId 		=	requestData.get(13) == null ? "" : requestData.get(13);
			sendCountry		=	requestData.get(14) == null ? "" : requestData.get(14);
			event			=	requestData.get(15) == null ? "" : requestData.get(15);
			screenFields	=	requestData.get(16) == null ? "" : requestData.get(16);
			recvAgencyId	=	requestData.get(17) == null ? "" : requestData.get(17);
			recvCountry		=	requestData.get(18) == null ? "" : requestData.get(18);
			if(requestData.size()>19) { 
				recvBankName	=	requestData.get(19) == null ? "" : requestData.get(19);
				customerType	=	requestData.get(20) == null ? "" : requestData.get(20);

			}
			else {
				Logger.log("!!!event : "+event+" && still recvBankName not added in requestData " + agencyId, callerFileName, logFileName, null, Logger.INFO, groupId);
				Logger.log("!!!event : "+event+" && customerType is not passed in param  " + customerType, callerFileName, logFileName, null, Logger.INFO, groupId);
			}

		}
		

		String apiName = "KIA_SCAN_INDIVIDUAL";
		String methodName = "scanIndividualOrCorporate";
		String jsonShareHolders="",jsonForAuthorizedSignatories="",jsonOutputForDirector="";

		Map<String, Object> apiRespMap = new HashMap<>();

		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());
		
		

		if ("Y".equals(api.getIntgCallFlag())) {
			String listName = "", sourceSystem = "", readTimeOut = "", connectionTimeOut = "", nameMatchPercent = "", overallMatchPercent = "", topRecordCount = "",
					keywords="",categories="",pepCountries="",pepScreenFields="";

			HashMap<String, String> propMap = new HashMap<>();
			HashMap<String, String> configMap = new HashMap<>();
			ArrayList result=new ArrayList();
			try {
				propMap = getApiPropDetails(groupId, apiName);
				//Added by RL on 01Aug2024
				ArrayList<String> reqList=new ArrayList<>();
				reqList.add(groupId);			//0
				reqList.add(event);				//1
				reqList.add(screenFields);		//2
				reqList.add(agencyId);			//3
				reqList.add(sendCountry);		//4
				reqList.add(recvAgencyId);		//5
				reqList.add(recvCountry);		//6
				
				result=getKiaRequestConfig(reqList);
				
				Logger.log("result size  :" + result.size() , callerFileName, logFileName, null, Logger.INFO, groupId);

			} catch (Throwable t) {
				Logger.log("4003 Error in " + methodName, callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			if (null != propMap && propMap.size() > 0) {

				listName 			= propMap.get("listName") == null ? "" : propMap.get("listName");
				sourceSystem 		= propMap.get("sourceSystem") == null ? "" : propMap.get("sourceSystem");

				nameMatchPercent 	= propMap.get("nameMatchPercent") == null ? "" : propMap.get("nameMatchPercent");
				overallMatchPercent = propMap.get("overallMatchPercent") == null ? "" : propMap.get("overallMatchPercent");
				topRecordCount 		= propMap.get("topRecordCount") == null ? "" : propMap.get("topRecordCount");

				readTimeOut 		= propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut 	= propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			} else {
				Logger.log("Api properties not found for  :" + propMap + ":", callerFileName, logFileName, null, Logger.INFO, groupId);
			}
			//added by Pradeep Nishad 04-10-2024
			//for Director
			try {
				  jsonOutputForDirector = generateDirectorJson(groupId, userId,event);
		        
			} catch (Exception e) {
				Logger.log("1540 Error in jsonOutputForDirector" , callerFileName, logFileName, e, Logger.CRITICAL, groupId);
			}
			//for authorizedSignatories
			try {
				 jsonForAuthorizedSignatories = generateAuthorizedSignatoriesJson(groupId, userId,event);
		        
			} catch (Exception e) {
				Logger.log("1547 Error in jsonOutputForDirector" , callerFileName, logFileName, e, Logger.CRITICAL, groupId);
			}
			//for shareHolders
			try {
				  jsonShareHolders = generateShareHoldersJson(groupId, userId,event);
		        
			} catch (Exception e) {
				Logger.log("1554 Error in jsonOutputForDirector" , callerFileName, logFileName, e, Logger.CRITICAL, groupId);
			}
			
			Logger.log("after Json GenerateForCorp \n jsonOutputForDirector:" + jsonOutputForDirector
					+"\n  jsonForAuthorizedSignatories :"+jsonForAuthorizedSignatories
					+"\n jsonShareHolders :"+jsonShareHolders 					
					, callerFileName, logFileName, null, Logger.INFO, groupId);
			
			
			//Added by RL on 01Aug2024

			if(null!=result && result.size()>0) {
				String[] temp=(String[])result.get(0);
				
				nameMatchPercent 		= temp[5] == null ? "" : temp[5];
				overallMatchPercent 	= temp[6] == null ? "" : temp[6];	
				listName 				= temp[7] == null ? "" : temp[7];
				screenFields			= temp[8] == null ? "" : temp[8];
				keywords				= temp[9] == null ? "" : temp[9];
				categories				= temp[10] == null ? "" : temp[10];
				pepCountries			= temp[11] == null ? "" : temp[11];
				pepScreenFields			= temp[12] == null ? "" : temp[12];
			
				
				
				nameMatchPercent		= nameMatchPercent.contains("|")?nameMatchPercent.replace("|", ","):nameMatchPercent;
				overallMatchPercent		= overallMatchPercent.contains("|")?overallMatchPercent.replace("|", ","):overallMatchPercent;
				listName				= listName.contains("|")?listName.replace("|", ","):listName;
				screenFields			= screenFields.contains("|")?screenFields.replace("|", ","):screenFields;
				keywords				= keywords.contains("|")?keywords.replace("|", ","):keywords;
				categories				= categories.contains("|")?categories.replace("|", ","):categories;
				pepCountries			= pepCountries.contains("|")?pepCountries.replace("|", ","):pepCountries;
				pepScreenFields			= pepScreenFields.contains("|")?pepScreenFields.replace("|", ","):pepScreenFields;

				Logger.log("after nameMatchPercent :" + nameMatchPercent
						+"overallMatchPercent :"+overallMatchPercent
						+"listName :"+listName
						+"screenFields :"+screenFields
						+"keywords :"+keywords
						+"categories :"+categories
						+"pepCountries :"+pepCountries
						+"pepScreenFields :"+pepScreenFields
						
						, callerFileName, logFileName, null, Logger.INFO, groupId);

			//}
				if("Yes".equalsIgnoreCase(requestData.get(21)))
				{
					pepScreenFields="PEP";
				}else {
					pepScreenFields="NONPEP";
				}

			api.setReqMethod("POST");
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "10000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "10000" : readTimeOut));

			HashMap<String, String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Content-Type", "application/json");
//			reqPropertyMap.put("Accept", "application/json");
//			reqPropertyMap.put("Accept-Encoding", "gzip, deflate, br");
//			reqPropertyMap.put("apiKey", listName);
//			reqPropertyMap.put("apiKeyID", sourceSystem);
			api.setReqPropertyMap(reqPropertyMap);
			if(customerType.equals("INDIVIDUAL"))
			{
				api.setRequestType("I");
			}else {
				api.setRequestType("C");
			}
			RGUser rgUser = new RGUser();
			Logger.log("DOB :" + requestData.get(5), callerFileName, logFileName, null, Logger.INFO, groupId);
			// for nationalIdOrRegistrationNumber
			 //ArrayList<String[]> nationalIdOrRegistrationNumber = rgUser.getCustNationalId(groupId, userId,customerType);
			 //String[] nationalIdNos = (String[]) nationalIdOrRegistrationNumber.get(0);
			
			String systemTraceAuditNumber = RGUtil.checkMaxLength((UUID.randomUUID()).toString().replaceAll("-", ""), 35);

			int unqRefNo = new SecureRandom().nextInt(10000000);

			ArrayList<String> reqValueList = new ArrayList<>();
			reqValueList.add(requestData.get(3)); // Token 0
			
			if(event.equals("TXN_RECV") || event.equals("RECV_REG") ) {
				if(screenFields.equals("Bank_Name")) {
					reqValueList.add(recvBankName);// name); 			1 
					reqValueList.add("");// dateOfBirth); 				2
				}
				else {
					reqValueList.add(requestData.get(4));// name); 			1 
					reqValueList.add(requestData.get(5));// dateOfBirth); 	2
				}
			}
			else {
				reqValueList.add(requestData.get(4));// name);			 	1 
				reqValueList.add(requestData.get(5));// dateOfBirth); 		2
			}	
			
			reqValueList.add(requestData.get(6));// country); 3
			reqValueList.add(requestData.get(7));// nationalId); 4
			// taking below properties from properties and not from request
			reqValueList.add(listName); //5
			reqValueList.add(sourceSystem);//6
			reqValueList.add(nameMatchPercent);//7
			reqValueList.add(overallMatchPercent);//8
			reqValueList.add(topRecordCount);//9
			
			//newly added -
			reqValueList.add(keywords);//10
			reqValueList.add(categories);//11
			reqValueList.add(pepScreenFields);//12
			reqValueList.add(pepCountries);//13
			reqValueList.add(customerType);//14
			
			reqValueList.add(jsonOutputForDirector);//15
			reqValueList.add(jsonForAuthorizedSignatories);//16
			reqValueList.add(jsonShareHolders);//17
			reqValueList.add(unqRefNo+"");//18

			api.setReqValueList(reqValueList);

			Logger.log(methodName + " " + api.toString() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			api.setRequestBodyDataWithType() ;// plain request body

			Logger.log(methodName + " requestBody :" + api.getRequestBody() + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId); // groupId-0
			reqRespData.add(userId); // userId-1
			reqRespData.add(systemTraceAuditNumber); // systemTraceAuditNumber-2
			reqRespData.add(api.getRequestBody()); // apiRequest-3
			reqRespData.add("P"); // status-4
			reqRespData.add(apiName); // operation-5
			reqRespData.add(userId); // createdBy-6
			reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId-7
			reqRespData.add(recvnickname);//recvNickName-8
			reqRespData.add(agencyId);//agencyid-9
			reqRespData.add(ownerid);//ownerid-10
			
			//START - Added by Yashashree
			
			Logger.log("event : "+event+" jsonShareHolders : "+jsonShareHolders+" : jsonOutputForDirector :"+jsonOutputForDirector+" : jsonForAuthorizedSignatories :"+jsonForAuthorizedSignatories, "kia_integrations_corp", "kia_integrations_corp", null, Logger.INFO, groupId);							 
			
			
			try {
				if(jsonShareHolders == null || "".equals(jsonShareHolders))
				{
					String requestBody = "";
					JSONObject jsonObject;
					try {
						jsonObject = new JSONObject(api.getRequestBody());
						
						jsonObject.remove("shareHolders");

						requestBody =jsonObject.toString();

						api.setRequestBody(requestBody);
						
					} catch (org.json.JSONException e) {
						  Logger.log("Error in setRequestBodyDataWithType shareHolders Json ", "DisbursementPartnerAPIIntegration", "DisbursementPartnerAPIIntegration", e, Logger.CRITICAL, groupId);							 
					}
				}
				
				if(jsonOutputForDirector == null || "".equals(jsonOutputForDirector))
				{
					String requestBody = "";
					JSONObject jsonObject;
					try {
						jsonObject = new JSONObject(api.getRequestBody());
						
						jsonObject.remove("directors");

						requestBody =jsonObject.toString();

						api.setRequestBody(requestBody);
						
					} catch (org.json.JSONException e) {
						  Logger.log("Error in setRequestBodyDataWithType  directors Json ", "DisbursementPartnerAPIIntegration", "DisbursementPartnerAPIIntegration", e, Logger.CRITICAL, groupId);							 
					}
				}				

				if(jsonForAuthorizedSignatories == null || "".equals(jsonForAuthorizedSignatories))
				{
					String requestBody = "";
					JSONObject jsonObject;
					try {
						jsonObject = new JSONObject(api.getRequestBody());
						
						jsonObject.remove("authorizedSignatories");

						requestBody =jsonObject.toString();

						api.setRequestBody(requestBody);
						
					} catch (org.json.JSONException e) {
						  Logger.log("Error in setRequestBodyDataWithType  authorizedSignatories Json ", "DisbursementPartnerAPIIntegration", "DisbursementPartnerAPIIntegration", e, Logger.CRITICAL, groupId);							 
					}
				}			
			}
			catch(Exception e)
			{
				Logger.log("Error while removing - corporate : " + reqRespData, callerFileName, logFileName, null, Logger.INFO, groupId);				
			}
			
			//END - Added by Yashashree
			
			Logger.log("Before insertKiaData : " + reqRespData, callerFileName, logFileName, null, Logger.INFO, groupId);

			int insertResult = -1;
			try {
				insertResult = insertKiaData(reqRespData);
				api.setReqId("" + insertResult);
			} catch (Throwable t) {
				Logger.log("Error while calling insertKiaData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			}

			Logger.log("insertResult : " + insertResult, callerFileName, logFileName, null, Logger.INFO, groupId);

			if (insertResult > 0) {
				if ("N".equals(api.getStopFlag())) {
					//apiResp = api.executeApiDetails();
					sb_apiResp = api.executeApiDetails();
				} else {
					Logger.log("Daemon is stopped : " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
				}

				Logger.log("\n 550 executeApi response : " + sb_apiResp.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);

				Logger.log("\n 552 resposne  requestBody :" + api.getRequestBody()  , callerFileName, logFileName, null, Logger.INFO, groupId);

				// parse the response
				JSONArray parsedResponse = null, jsonArray = null; 
				JSONArray dataJArry = null;
				JSONObject object = null;
				boolean isKiaResultCheck = false;
				sb_apiResp.insert(0, "[");
				if (null != sb_apiResp && !"".equals(sb_apiResp)) {
					try {
						 	
						//sb_apiResp.append(sb_apiResp.toString()); 	
						sb_apiResp.append("]"); 
						
						Logger.log("\n 566 executeApi response : " + sb_apiResp.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
						
						parsedResponse = new JSONArray(sb_apiResp.toString());
						if (null != parsedResponse && parsedResponse.length() > 0) {
							
							JSONObject jsonObject = null;
							for (int i = 0; i < parsedResponse.length(); i++) {
										jsonObject = parsedResponse.getJSONObject(i);

										//jsonArray = (JSONArray) jsonObject.get("scanResponseList");
										jsonArray = jsonObject.optJSONArray("scanResponseList");
										 //if sender ispep is Yes then kiaResult marks as HIGH_RISK
										if("Yes".equalsIgnoreCase(requestData.get(21)))
										{
											kiaResult = "HIGH_RISK";
										}else {
											if(jsonArray != null && jsonArray.length() > 0)
											{
												isKiaResultCheck = true;
												object = jsonArray.getJSONObject(0);
												//dataJArry = (JSONArray) object.get("scanResult");
												dataJArry = object.optJSONArray("scanResult");
											}
											else
											{
												kiaResult = "LOW_RISK";
											}
										}
										
										
							}
							apiRespMsg = "SUCCESS";
							apiStatus = "S";							
							
							if(isKiaResultCheck)
								kiaResult = getKiaResult(dataJArry);
						} else {
							apiStatus = "F";
							apiRespMsg = "FAIL";
							kiaResult = "NOT_FOUND";
						}
					} catch (Throwable t) {
						Logger.log("Error while parsing response", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
						apiStatus = "F";
						apiRespMsg = "FAIL";
					}
				} else {
					apiStatus = "F";
					apiRespMsg = "FAIL";
				}
				Logger.log("parsedResponse :" + parsedResponse + ":", callerFileName, logFileName, null, Logger.INFO, groupId);

				reqRespData = new ArrayList();
				reqRespData.add(groupId); // groupId
				reqRespData.add(userId); // userId
				reqRespData.add("" + insertResult); // table id
				reqRespData.add(sb_apiResp.toString()); // response apiResp
				reqRespData.add(apiStatus);
				reqRespData.add(userId); // updatedBy
				reqRespData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId
				if(requestData.size() > 8) {
				reqRespData.add(requestData.get(8)+"-"+screenFields); // EVENT
				reqRespData.add(requestData.get(9)); // RGTN
				reqRespData.add(kiaResult); 		// kiaResult
				}
				int updateResult = -1;
				try {
					updateResult = updateKiaData(reqRespData);
				} catch (Throwable t) {
					Logger.log("Error while calling updateKiaData", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
				}

				// update Kia Integration data end
				Logger.log("updateKiaData updateResult :" + updateResult + " responseType :" + api.getResponseType(), callerFileName, logFileName, null, Logger.INFO, groupId);
			}
		}//end of kia config data check
			else {
				Logger.log("No Kia config found!!!", callerFileName, logFileName, null, Logger.INFO, groupId);
				Logger.log("requestData : " + requestData , callerFileName, logFileName, null, Logger.INFO, groupId);

				apiStatus="F";
				apiRespMsg="No Kia Config Data Found";
				sb_apiResp.append("No Kia Config Data Found");
				kiaResult="HIGH_RISK";
			}
			
		} else {
			Logger.log("Integartion stopped due to issues " + api.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
		}

		Logger.log("final response :" + api.getIntgCallFlag() + "~" + apiStatus, callerFileName, logFileName, null, Logger.INFO, groupId);

		apiRespMap.put("intgCallFlag", api.getIntgCallFlag());
		apiRespMap.put("apiStatus", apiStatus);
		apiRespMap.put("apiRespMsg", apiRespMsg);
		apiRespMap.put("apiResp", sb_apiResp.toString());
		apiRespMap.put("kiaResult", kiaResult);

		return apiRespMap;
	}

	private static String getKiaResult(JSONArray parsedResponse) throws JSONException {
		// Computation logic for the entry to be on Compliance Hold would be for the nameMatchPercent & overallMatchPercent to be above 85%
		boolean foundHighRisk = false;
		boolean foundMediumRisk = false;
		boolean foundLowRisk = false;
	
		String overallMatchPer = EnvProperties.getPropertyValue("ALN_KIA_OVERALLMATCH_PERCENT")==null ? "0" : EnvProperties.getPropertyValue("ALN_KIA_OVERALLMATCH_PERCENT");
		String nameMatchPer = EnvProperties.getPropertyValue("ALN_KIA_NAMEMATCH_PERCENT") == null ? "0" : EnvProperties.getPropertyValue("ALN_KIA_NAMEMATCH_PERCENT");

		double nameMatchPer_def = Double.parseDouble(nameMatchPer);
		double overallMatchPer_def = Double.parseDouble(overallMatchPer);

		Logger.log("In getKiaResult :nameMatchPer_def : " + nameMatchPer_def + " :: overallMatchPer_def :" + overallMatchPer_def, "KiaIntegrations", "KiaIntegrations_response", null, Logger.INFO, "ALN");

		for (int i = 0; i < parsedResponse.length(); i++) {
			JSONObject object = parsedResponse.getJSONObject(i);
			double nameMatchPercent = object.getDouble("nameMatchPercent");
			double overallMatchPercent = object.getDouble("overallMatchPercent");


			// 85% above High | 40 - 84% - Medium | <40% low
			//For Production need to enable this check
			/*if (overallMatchPercent >= 85 && nameMatchPercent >= 85) {
				foundHighRisk = true;
				break;
			} else if (overallMatchPercent >= 40 && nameMatchPercent >= 40) {
				foundMediumRisk = true;
			} else {
				foundLowRisk = true;
			} */
			//Check for UAT

			Logger.log("In getKiaResult in loop :overallMatchPercent : " + overallMatchPercent + " :: nameMatchPercent :" + nameMatchPercent, "KiaIntegrations", "KiaIntegrations_response", null, Logger.INFO, "ALN");

			if (overallMatchPercent >= overallMatchPer_def && nameMatchPercent >= nameMatchPer_def) {
				foundHighRisk = true;
				break;
			}  else {
				foundLowRisk = true;
			}
		}
		
		Logger.log("final log foundLowRisk : "+foundLowRisk+" :: foundHighRisk : "+foundHighRisk, "KiaIntegrations", "KiaIntegrations_response", null, Logger.INFO, "ALN");


		if (foundHighRisk) {
			return "HIGH_RISK";
		} else if (foundMediumRisk) {
			return "MEDIUM_RISK";
		} else if (foundLowRisk) {
			return "LOW_RISK";
		} else {
			return "NOT_FOUND";
		}
	}
	
	// Method to generate JSON from owner details
    public static String generateDirectorJson(String groupId, String userID ,String event) {
 		RGUser rgUser = new RGUser();
        List<Map<String, String>> directors = new ArrayList<>();

        String name, dateOfBirth, country, nationalId;

        try {
		    ArrayList<String[]> ownerData = rgUser.getCorpUserJson(groupId, userID,"CORP_OWNER");
			Logger.log("generateDirectorJson Data  : "+ownerData.size(), "KiaIntegrations", "KiaIntegrations_response", null, Logger.INFO, "ALN");
		    if (!"RECV_REG".equals(event) && ownerData != null && !ownerData.isEmpty()) {		  
                for (String[] temp : ownerData) {
                	name = (temp[0] == null ? "" : temp[0]) + (temp[1] == null ? "" : " " + temp[1]) + (temp[2] == null ? "" : " " + temp[2]);                    
                    dateOfBirth = temp[3]== null ? "" : temp[3];
                    country = temp[5]== null ? "" : temp[5];
                    nationalId = temp[6]== null ? "" : temp[6];

                    Map<String, String> director = new HashMap<>();
                    director.put("name", name);
                    director.put("dateOfBirth", dateOfBirth);
                    director.put("country", country);
                    director.put("nationalId", nationalId);

                    // Add the director map to the list
                    directors.add(director);
                }
            }/*else {
            	  Map<String, String> director = new HashMap<>();
                  director.put("name", "");
                  director.put("dateOfBirth", "01-Jan-1900");
                  director.put("country", "");
                  director.put("nationalId", "");

                  directors.add(director);
            }*/
		    

        } catch (Throwable t) { 
           Logger.log("1891 ERROR: generateDirectorJson ", "KiaIntegration.java", "KiaIntegration", t, Logger.CRITICAL, "ALN");
        }
      
        StringBuilder jsonBuilder = new StringBuilder();
        
        if(directors.size() > 0)
        {         
	        for (int i = 0; i < directors.size(); i++) {
	            JSONObject jsonObject = new JSONObject(directors.get(i));
	            try {
					jsonBuilder.append(jsonObject.toString(4));
	
				} catch (JSONException e) {
					 
			          Logger.log("1894 ERROR: generateDirectorJson jsonBuilder ", "KiaIntegration.java", "KiaIntegration", e, Logger.CRITICAL, "ALN");
			 
				}  
	            // Add a comma if it's not the last object
	            if (i < directors.size() - 1) {
	                jsonBuilder.append(",\n"); 
	            }
	        }
	        Logger.log("generateDirectorJson Json Final  : "+jsonBuilder.toString(), "KiaIntegrations", "KiaIntegrations_response", null, Logger.INFO, "ALN");

	        return jsonBuilder.toString();
        }
        else
        	return "";
		
    }
     public static String generateAuthorizedSignatoriesJson(String groupId, String userID,String event) {
 		RGUser rgUser = new RGUser();
        List<Map<String, String>> authorizedSignatories = new ArrayList<>();

        String name, dateOfBirth, country, nationalId;

        try {
		    ArrayList<String[]> authorizedSignatoriesData = rgUser.getCorpUserJson(groupId, userID,"CORP_AUTHORIZE");
			Logger.log("authorizedSignatoriesData Data  : "+authorizedSignatoriesData.size(), "KiaIntegrations", "KiaIntegrations_response", null, Logger.INFO, "ALN");

		    if (!"RECV_REG".equals(event) && authorizedSignatoriesData != null && !authorizedSignatoriesData.isEmpty()) {
                for (String[] temp : authorizedSignatoriesData) {
                	name = (temp[0] == null ? "" : temp[0]) + (temp[1] == null ? "" : " " + temp[1]) + (temp[2] == null ? "" : " " + temp[2]);                    
                     dateOfBirth = temp[3]== null ? "" : temp[3];
                     country = temp[5]== null ? "" : temp[5];
                     nationalId = temp[6]== null ? "" : temp[6];

                    Map<String, String> authData = new HashMap<>();
                    authData.put("name", name);
                    authData.put("dateOfBirth", dateOfBirth);
                    authData.put("country", country);
                    authData.put("nationalId", nationalId);

                    // Add the director map to the list
                    authorizedSignatories.add(authData);
                }
            }/*else {
            	Map<String, String> authData = new HashMap<>();
            	authData.put("name", "");
            	authData.put("dateOfBirth", "01-Jan-1900");
            	authData.put("country", "");
          		authData.put("nationalId", "");

              authorizedSignatories.add(authData);
            }*/

        } catch (Throwable t) { 
           Logger.log("1891 ERROR: generateAuthorizedSignatoriesJson ", "KiaIntegration.java", "KiaIntegration", t, Logger.CRITICAL, "ALN");
        }
      
        StringBuilder jsonBuilder = new StringBuilder();
        
        if(authorizedSignatories.size() > 0)
        {         
	        for (int i = 0; i < authorizedSignatories.size(); i++) {
	            JSONObject jsonObject = new JSONObject(authorizedSignatories.get(i));
	            try {
					jsonBuilder.append(jsonObject.toString(4));
				} catch (JSONException e) {
					 
			          Logger.log("1944 ERROR: generateAuthorizedSignatoriesJson jsonBuilder ", "KiaIntegration.java", "KiaIntegration", e, Logger.CRITICAL, "ALN");
			 
				}  
	            // Add a comma if it's not the last object
	            if (i < authorizedSignatories.size() - 1) {
	                jsonBuilder.append(",\n"); 
	            }
	        }

			Logger.log("generateAuthorizedSignatoriesJson Json Final  : "+jsonBuilder.toString(), "KiaIntegrations", "KiaIntegrations_response", null, Logger.INFO, "ALN");

	        return jsonBuilder.toString();
        }
        else
        	return "";

    }
     
     
     public static String generateShareHoldersJson(String groupId, String userID,String event) {
  		RGUser rgUser = new RGUser();
         List<Map<String, String>> shareHolders = new ArrayList<>();

         String name, dateOfBirth, country, nationalId;

         try {
 		    ArrayList<String[]> shareHoldersData = rgUser.getCorpUserJson(groupId, userID,"CORP_REPRESENTATIVE");
			Logger.log("shareHoldersData Data  : "+shareHoldersData.size(), "KiaIntegrations", "KiaIntegrations_response", null, Logger.INFO, "ALN");

 		    if (!"RECV_REG".equals(event) && shareHoldersData != null && !shareHoldersData.isEmpty()) {
                 for (String[] temp : shareHoldersData) {
                	 name = (temp[0] == null ? "" : temp[0]) + (temp[1] == null ? "" : " " + temp[1]) + (temp[2] == null ? "" : " " + temp[2]);                    
                	 dateOfBirth = temp[3]== null ? "" : temp[3];
                     country = temp[5]== null ? "" : temp[5];
                     nationalId = temp[6]== null ? "" : temp[6];
                     
                     

                     Map<String, String> shareHoldersDetails = new HashMap<>();
                     shareHoldersDetails.put("shareHolderType", "CORPORATE");
                     shareHoldersDetails.put("individualOrCorporateName", name);
                     shareHoldersDetails.put("dateOfBirthOrIncorporation", dateOfBirth);
                     shareHoldersDetails.put("countryOrCountryOfRegistration", country);
                     shareHoldersDetails.put("nationalIdOrRegistrationNumber", nationalId);

                     // Add the director map to the list
                     shareHolders.add(shareHoldersDetails);
                 }
             }/*else {
             	Map<String, String> shareHoldersDetails = new HashMap<>();
             	 shareHoldersDetails.put("shareHolderType", "");
                 shareHoldersDetails.put("individualOrCorporateName", "");
                 shareHoldersDetails.put("dateOfBirthOrIncorporation", "01-Jan-1900");
                 shareHoldersDetails.put("countryOrCountryOfRegistration", "");
                 shareHoldersDetails.put("nationalIdOrRegistrationNumber", "");
             	shareHolders.add(shareHoldersDetails);
             }*/

         } catch (Throwable t) { 
            Logger.log("1988 ERROR: generateShareHoldersJson ", "KiaIntegration.java", "KiaIntegration", t, Logger.CRITICAL, "ALN");
         }
       
         StringBuilder jsonBuilder = new StringBuilder();
         
         if(shareHolders.size() > 0)
         {          
	         for (int i = 0; i < shareHolders.size(); i++) {
	             JSONObject jsonObject = new JSONObject(shareHolders.get(i));
	             try {
	 				jsonBuilder.append(jsonObject.toString(4));
	 			} catch (JSONException e) {
	 				 
	 		          Logger.log("1999 ERROR: generateShareHoldersJson jsonBuilder ", "KiaIntegration.java", "KiaIntegration", e, Logger.CRITICAL, "ALN");
	 		 
	 			}  
	             // Add a comma if it's not the last object
	             if (i < shareHolders.size() - 1) {
	                 jsonBuilder.append(",\n"); 
	             }
	         }

        	 Logger.log("generateShareHoldersJson Json Final  : "+jsonBuilder.toString(), "KiaIntegrations", "KiaIntegrations_response", null, Logger.INFO, "ALN");

        	 return jsonBuilder.toString();
         }
         else
         {
        	 return "";
         }
     }
}
