package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;

public class TransfastCitiesDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callGetTransfastCity(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "GET_TRANSFAST_CITIES");
		}
		catch(Exception e)
		{
			Logger.log("GET_TRANSFAST_CITIES() >> Exception in checking Daemon Status groupId : "+groupId, "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("TRANSACTION_MAILER Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			TransFastIntegrations tfIntegrations = new TransFastIntegrations();
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			
			HashMap<String, String> resMap = new HashMap<String, String>();

			String sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvCurrencyCode = "";
			String resultUrl ="", error = "", status = "",errorText = "";
			String cityId = "",cityName = "",stateId="",stateName="",jsonData="";

			sendCountryCode = "AE";
			sendCurrencyCode = "AED";
			recvCountryCode = "IN";
			recvCurrencyCode = "INR";
				
			ArrayList sendCountryData = new ArrayList();

			try
			{
				sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
			}

			if(sendCountryData != null &&  sendCountryData.size() > 0)
			{
				String [] temp		= (String [])sendCountryData.get(0);
				try
				{
					sendCountryCode		= temp[2] == null ? "" : temp[2];
					sendCurrencyCode	= temp[4] == null ? "" : temp[4];
				}
				catch(Throwable t)
				{
					Logger.log("ERROR: error in getting  sendCountryData temp  : ", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
				}
			}
			
			ArrayList receivingCounrtyData = new ArrayList();
			try
			{
				receivingCounrtyData  = cntCntrl.getActiveGroupRecvCountryCurrency(groupId,sendCountryCode);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getActiveGroupRecvCountryCurrency() : ", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
			}
			
			Logger.log("receivingCounrtyData: "+receivingCounrtyData.size(), "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO);
			
			String ACCESS_BANK_COUNTRY_LISTS = com.api.remitGuru.component.util.EnvProperties.getPropertyValue("ACCESS_BANK_COUNTRY_LISTS") == null ? "" : com.api.remitGuru.component.util.EnvProperties.getPropertyValue("ACCESS_BANK_COUNTRY_LISTS");
			
			
			if ("FOL".equalsIgnoreCase(groupId))
			{
				if(ACCESS_BANK_COUNTRY_LISTS != null && !"".equals(ACCESS_BANK_COUNTRY_LISTS))
				{
					String [] recvList =  ACCESS_BANK_COUNTRY_LISTS.split(",");
				
					for(int x = 0; x < recvList.length; x++)
					{
						recvCountryCode = recvList[x].split("-")[0];
						recvCurrencyCode = recvList[x].split("-")[1];
				
						try
						{
							//jsonData = transfastStateIntegration(groupId,recvCountryCode);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling transfastStateIntegration : " , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
						}

						ArrayList stateData = new ArrayList();
						try
						{
							stateData  = getStateId(groupId,recvCountryCode);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR: Could Not Get Records By getBankBranchId() : ", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
						}
						
						if(stateData != null && stateData.size() > 0)
						{
							for(int y = 0; y < stateData.size(); y++)
							{
								String [] temp1		= (String [])stateData.get(y);
								
								try
								{
									stateId	= temp1[0]  == null ? "" : temp1[0];
									stateName = temp1[1]  == null ? "" : temp1[1];
								}
								catch(Throwable t)
								{
									Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
								}
					
								try
								{
									//jsonData = tfIntegrations.transfastBankBranchIntegration(groupId,recvCountryCode);
									jsonData = transfastCitiesIntegration(groupId,recvCountryCode,stateId);
								}
								catch(Throwable t)
								{
									Logger.log("ERROR  in calling transfastCitiesIntegration : " , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
								}

								Logger.log(" transfastCitiesIntegration  response  :" + jsonData , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO);

								JSONObject obj =null;
								JSONArray ary =null;
								int result =-1;
								
								String  cityList = "";
								
								try
								{	
									obj = new JSONObject(jsonData);
									ary = obj.getJSONArray("Cities");

									ArrayList transCityData = new ArrayList();
									
									for (int i = 0; i < ary.length(); i++) 
									{
										int id = ary.getJSONObject(i).getInt("Id");
										cityId = String.valueOf(id);
										cityName = ary.getJSONObject(i).getString("Name");

										
										if(cityName.contains("NOT APPLICABLE"))
											continue;	

										if(i == ary.length() - 1)
										{
											cityList  = cityList + "'"+ cityId + "'";	
										}
										else
										{
											cityList  = cityList + "'"+ cityId + "',";
										}	
								
										transCityData = new ArrayList();
										
										transCityData.add(groupId);
										transCityData.add(recvCountryCode);//1
										transCityData.add(stateName.trim());//2
										transCityData.add(cityName.trim());// city 3
										transCityData.add(cityName.trim());//cityCode 4
										transCityData.add("");//cityCode1 5
										transCityData.add(cityId.trim());//cityCode2 6
										transCityData.add("");//cityCode3 7
										transCityData.add("");//cityCode4 8
										transCityData.add("");//cityCode5 9
										
										Logger.log(" read JSONData response stateId :" + stateId +" cityName :"+ cityName +" cityId :" + cityId , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO);
										
										if(null != cityId && !"".equals(cityId))
										{
											try
											{
												result = addCityData(transCityData); 
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR  in calling addTransfastBanksDtls : " , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
											}
										}
										
										Logger.log(" updateResult for Id:"+ stateId +"::"+ i +" result :"+result, "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO);
										
										Logger.log("\n updateResult for Id :"+ stateId +"::"+ i +" result :"+result, "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO);
									}
									
									Logger.log("\n cityList  :"+ cityList +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO);
							
									if(null != cityList && !"".equals(cityList))
									{
										int inactiveResult		        = -1;
							
										try
										{
											inactiveResult = updateCityListStatus(groupId, recvCountryCode, recvCurrencyCode,stateName, cityList);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling updateStateListStatus : " , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
										}

										Logger.log("\n inactiveResult  :"+ inactiveResult +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastCitiesDaemon.java","TransfastCitiesDaemon", null, Logger.INFO);
									}

								}
								catch(Throwable t)
								{
									Logger.log("Error in reading JSONData response :", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
								}
							}
						}
					}
				}
			}
			else
			{
				for(int x = 0; x < receivingCounrtyData.size(); x++)
				{
					String [] temp		= (String [])receivingCounrtyData.get(x);
					
					recvCountryCode = temp[2] == null ? "" : temp[2];
					recvCurrencyCode =temp[4] == null ? "" : temp[4];
			
					try
					{
						//jsonData = transfastStateIntegration(groupId,recvCountryCode);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling transfastStateIntegration : " , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
					}

					ArrayList stateData = new ArrayList();
					try
					{
						stateData  = getStateId(groupId,recvCountryCode);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR: Could Not Get Records By getBankBranchId() : ", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
					}
					
					if(stateData != null && stateData.size() > 0)
					{
						for(int y = 0; y < stateData.size(); y++)
						{
							String [] temp1		= (String [])stateData.get(y);
							
							try
							{
								stateId	= temp1[0]  == null ? "" : temp1[0];
								stateName = temp1[1]  == null ? "" : temp1[1];
							}
							catch(Throwable t)
							{
								Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
							}
				
							try
							{
								//jsonData = tfIntegrations.transfastBankBranchIntegration(groupId,recvCountryCode);
								jsonData = transfastCitiesIntegration(groupId,recvCountryCode,stateId);
							}
							catch(Throwable t)
							{
								Logger.log("ERROR  in calling transfastCitiesIntegration : " , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
							}

							Logger.log(" transfastCitiesIntegration  response  :" + jsonData , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO);

							JSONObject obj =null;
							JSONArray ary =null;
							int result =-1;
							
							String  cityList = "";
							
							try
							{	
								obj = new JSONObject(jsonData);
								ary = obj.getJSONArray("Cities");

								ArrayList transCityData = new ArrayList();
								
								for (int i = 0; i < ary.length(); i++) 
								{
									int id = ary.getJSONObject(i).getInt("Id");
									cityId = String.valueOf(id);
									cityName = ary.getJSONObject(i).getString("Name");

									
									if(cityName.contains("NOT APPLICABLE"))
										continue;	

									if(i == ary.length() - 1)
									{
										cityList  = cityList + "'"+ cityId + "'";	
									}
									else
									{
										cityList  = cityList + "'"+ cityId + "',";
									}	
							
									transCityData = new ArrayList();
									
									transCityData.add(groupId);
									transCityData.add(recvCountryCode);//1
									transCityData.add(stateName.trim());//2
									transCityData.add(cityName.trim());// city 3
									transCityData.add(cityName.trim());//cityCode 4
									transCityData.add("");//cityCode1 5
									transCityData.add(cityId.trim());//cityCode2 6
									transCityData.add("");//cityCode3 7
									transCityData.add("");//cityCode4 8
									transCityData.add("");//cityCode5 9
									
									Logger.log(" read JSONData response stateId :" + stateId +" cityName :"+ cityName +" cityId :" + cityId , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO);
									
									if(null != cityId && !"".equals(cityId))
									{
										try
										{
											result = addCityData(transCityData); 
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling addTransfastBanksDtls : " , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
										}
									}
									
									Logger.log(" updateResult for Id:"+ stateId +"::"+ i +" result :"+result, "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO);
									
									Logger.log("\n updateResult for Id :"+ stateId +"::"+ i +" result :"+result, "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO);
								}
								
								Logger.log("\n cityList  :"+ cityList +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO);
						
								if(null != cityList && !"".equals(cityList))
								{
									int inactiveResult		        = -1;
						
									try
									{
										inactiveResult = updateCityListStatus(groupId, recvCountryCode, recvCurrencyCode,stateName,cityList);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateStateListStatus : " , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
									}

									Logger.log("\n inactiveResult  :"+ inactiveResult +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastCitiesDaemon.java","TransfastCitiesDaemon", null, Logger.INFO);
								}

							}
							catch(Throwable t)
							{
								Logger.log("Error in reading JSONData response :", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
							}
						}
					}
				}
			}
			
			
		}
		else
		{
			Logger.log("Check FircoDeamon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO, groupId);
		}
	}
	
	public int addCityData(ArrayList insData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		ArrayList isExistBlackListedData	= new ArrayList();
		StringBuffer insQry		        	= new StringBuffer();
		int insertResult					= -1;

		try
		{
			int result = checkIfCityDataExists(insData);
			
			if(result != -9)
			{
				
				insQry.append(" INSERT INTO City (			");
				insQry.append("		countryCode  ,					");
				insQry.append("		state ,							");
				insQry.append("		stateCode ,						");
				insQry.append("		city ,							");
				insQry.append("		cityCode ,						");
				insQry.append("		cityCode1 ,						");
				insQry.append("		cityCode2 ,						");
				insQry.append("		cityCode3 ,						");
				insQry.append("		cityCode4 ,						");
				insQry.append("		cityCode5 ,						");
				insQry.append("		isActive ,						");
				insQry.append("		CreatedDate 					");
				insQry.append("		) VALUES (						");
				insQry.append("		? , 							");
				insQry.append("		? , 							");
				insQry.append("		? , 							");
				insQry.append("		? , 							");
				insQry.append("		? ,								");
				insQry.append("		? ,								");
				insQry.append("		? ,								");
				insQry.append("		? ,								");
				insQry.append("		? ,								");
				insQry.append("		? ,								");
				insQry.append("		'Y' ,							");
				insQry.append("		GETDATE())						");
				
				
				params.add((String)insData.get(1));
				paramTypes.add(0);
				params.add((String)insData.get(2));
				paramTypes.add(0);
				params.add((String)insData.get(2));
				paramTypes.add(0);
				params.add((String)insData.get(3));
				paramTypes.add(0);
				params.add((String)insData.get(4));
				paramTypes.add(0);
				params.add((String)insData.get(5));
				paramTypes.add(0);
				params.add((String)insData.get(6));
				paramTypes.add(0);
				params.add((String)insData.get(7));
				paramTypes.add(0);
				params.add((String)insData.get(8));
				paramTypes.add(0);
				params.add((String)insData.get(9));
				paramTypes.add(0);
				
				try
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)insData.get(0));
				
					Logger.log(" addCityData	insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult, "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addCityData inner ", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addCityData outer", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		return insertResult;
	}

	public int checkIfCityDataExists(ArrayList insData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer(" SELECT city , cityCode  FROM City WHERE countryCode = ? AND state =  ? AND city = ? ");

		params.add((String)insData.get(1));
		paramTypes.add(0);
		params.add((String)insData.get(2));
		paramTypes.add(0);
		params.add((String)insData.get(3));
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)insData.get(0));

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
			Logger.log("checkIfCityDataExists selectRecordQry : " + selectRecordQry.toString()+  "\n params : " + params +"\n result:"+ result +"\n recordData : " + recordData.size(), "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIfCityDataExists", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
		}

		return result;
	}

	public ArrayList getStateId(String groupId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT 						");
		query.append("		stateCode2,				");
		query.append("		state					");
		query.append("	FROM						");
		query.append("		State 					");
		query.append("	WHERE						");
		query.append("		countryCode	= ?			");
		//query.append("	order by createdDate desc ");
		
		params.add(countryCode);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStateId", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}

	public String transfastCitiesIntegration(String groupId,String recvCountryCode ,String stateId)
	{
		String propApiName = "TransFast_Integrations";

		String apiName	= "TRANSFAST_CITY_INTEGRATION";
		
		String statusName = "", statusId ="",res="";
		
		APIHandler api = new APIHandler(groupId, apiName);
		api.getIntegrationDetails(api.getGroupId(), api.getApiName());

		if("Y".equals(api.getIntgCallFlag()))
		{
			api.setReqMethod("GET");
			
			api.setPostQueryParamFlag(true);
			
			TransFastIntegrationsController transIntCntrl = new TransFastIntegrationsController();

			HashMap<String,String> propMap = new HashMap<String,String>();

			String readTimeOut = "", connectionTimeOut = "", authToken="";
			
			try
			{
				propMap = transIntCntrl.getApiPropDetails(api.getGroupId(),api.getApiName());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in TRANSFAST_CITY_INTEGRATION getApiPropDetails()  ", "TransfastCitiesDaemon.java","TransfastCitiesDaemon", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_CITY_INTEGRATION  Api  properties not found  for userId  :", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_CITY_INTEGRATION :", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "BETELCO ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(recvCountryCode);
			reqValueList.add(stateId);
			
			api.setReqValueList(reqValueList);
			
			res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_CITY_INTEGRATION getURl() :" + api.getApiUrl()+":", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO,groupId);
				
			int insertResult	= -1;
			
			ArrayList<String> catalogReqData = new ArrayList<String>(); 
			
			catalogReqData.add(groupId);//0			
			catalogReqData.add("-7");	//1
			catalogReqData.add("CITY");//2
			catalogReqData.add(api.getRequestBody());//3
			catalogReqData.add("F");	//4
			catalogReqData.add(api.getReqMethod());//5
			catalogReqData.add(api.getApiUrl());//6
			catalogReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //7
						
			try
			{
				insertResult = transIntCntrl.insertTransfastCatalog(catalogReqData);
			}
			catch(Throwable t)
			{
				Logger.log(apiName+ "Error in calling insertTransfastCatalog()", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL, groupId);
			}
			
			if("N".equals(api.getStopFlag()))
			{
				res = api.executeApi();
				
				int updateResult = -1;
				
				if (null!=res && !"".equalsIgnoreCase(res))
				{
					catalogReqData = new ArrayList<String>(); 
					
					catalogReqData.add(groupId);//0			
					catalogReqData.add("-7");	//1
					catalogReqData.add(res);	//2
					catalogReqData.add("S");	//3
					catalogReqData.add(""+insertResult);//4
					catalogReqData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //5
								
					try
					{
						updateResult = transIntCntrl.updateTransfastCatalog(catalogReqData);
					}
					catch(Throwable t)
					{
						Logger.log(apiName+ "Error in calling updateTransfastCatalog()", "TransfastIntegration.java", "TRANSFAST_GET_SOURCE_OF_FUNDS", t, Logger.CRITICAL, groupId);
					}
				}
			}
			else
			{
				Logger.log("Daemon is stopped : " + api.toString() , "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO,groupId);	
			}
			
			Logger.log("res :" + res, "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO,groupId);
		}
		return res;
	}

	public int updateCityListStatus(String groupId, String countryCode, String currencyCode, String stateName, String cityList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("update  City set isActive = 'N' WHERE upper(countryCode) = upper( ? ) and state= ? and cityCode2 not in ("+cityList+") ");

		//params.add(groupId);
		//paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(stateName);
		paramTypes.add(0);
		
		try
		{
			//recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		
			result = repository.executeQuery(selectRecordQry, params, paramTypes,groupId);

			/*
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}*/
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateStateListStatus", "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}

		return result;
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
			Logger.log("Error in checkDaemonStatus",  "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public static void main(String[] args) 
	{
		TransfastCitiesDaemon daemon = new TransfastCitiesDaemon();	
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
					if("FOL".equals((String)grpArr[i]) || "BT".equals((String)grpArr[i])|| "DTBK".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TransfastCitiesDaemon mgDeamon = new TransfastCitiesDaemon();
					
						mgDeamon.callGetTransfastCity((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "TransfastCitiesDaemon.java", "TransfastCitiesDaemon", t, Logger.CRITICAL);
		}
	}
}
