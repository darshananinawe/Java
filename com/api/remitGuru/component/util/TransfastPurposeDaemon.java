package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;

public class TransfastPurposeDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callGetTransfastCity(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "GET_TRANSFAST_PURPOSE");
		}
		catch(Exception e)
		{
			Logger.log("GET_TRANSFAST_PURPOSE() >> Exception in checking Daemon Status groupId : "+groupId, "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("GET_TRANSFAST_PURPOSE Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			HashMap<String, String> resMap = new HashMap<String, String>();

			String sendCountryCode = "", sendCurrencyCode = "",recvCountryCode = "",recvCurrencyCode = "";
			//String resultUrl ="", error = "", status = "",errorText = "";
			String purposeId = "",purpose = "",purposeCode ="",jsonData="";
			/*
			groupId = "FOL";
			sendCountryCode = "AE";
			sendCurrencyCode = "AED";
			recvCountryCode = "IN";
			recvCurrencyCode = "INR";
			*/
			ArrayList sendCountryData = new ArrayList();

			try
			{
				sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", t, Logger.CRITICAL);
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
					Logger.log("ERROR: error in getting  sendCountryData temp  : ","TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", t, Logger.CRITICAL);
				}
			}

			ArrayList receivingCounrtyData = new ArrayList();
			try
			{
				receivingCounrtyData  = cntCntrl.getActiveGroupRecvCountryCurrency(groupId,sendCountryCode);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getActiveGroupRecvCountryCurrency() : ", "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", t, Logger.CRITICAL);
			}
			
			if ("BT".equalsIgnoreCase(groupId) || "DTBK".equalsIgnoreCase(groupId) || "DTBU".equalsIgnoreCase(groupId)|| "DTBT".equalsIgnoreCase(groupId))
			{
				if (null != receivingCounrtyData && receivingCounrtyData.size()>0)
				{
					for(int j = 0; j < receivingCounrtyData.size(); j++)
					{
						String [] recvTemp		= (String [])receivingCounrtyData.get(j);
						
						recvCountryCode 	= recvTemp[2] == null ? "" : recvTemp[2];
						recvCurrencyCode	= recvTemp[4] == null ? "" : recvTemp[4];
						
						Logger.log("\n recvCountryCode  :"+ recvCountryCode +" groupId :"+groupId+" recvCurrencyCode:"+recvCurrencyCode, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
						
						try
						{
							jsonData = transfastPurposeIntegration(groupId,recvCountryCode);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling transfastPurposeIntegration : " , "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", t, Logger.CRITICAL);
						}
						
						Logger.log(" transfastPurposeIntegration  response  :" + jsonData , "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
						
						if (null != jsonData  && !"".equalsIgnoreCase(jsonData))
						{
							JSONObject obj =null;
							JSONArray ary =null;
							//int result = -1;

							try
							{
								obj = new JSONObject(jsonData);
								ary = obj.getJSONArray("RemittancePurposes");
								
								ArrayList transPurposeData = new ArrayList();

								String purposeList = "";
								for (int i = 0; i < ary.length(); i++) 
								{
									int result = -1;
									int Id = ary.getJSONObject(i).getInt("Id");
									purposeId = String.valueOf(Id);
									purpose = ary.getJSONObject(i).getString("Name");

									if(purposeId.length() == 1)
									{
										purposeCode ="0000"+purposeId;
									}	
									else if(purposeId.length() == 2)
									{
										purposeCode ="000"+purposeId;
									}
									else if(purposeId.length() == 3)
									{
										purposeCode ="00"+purposeId;
									}
									else if(purposeId.length() == 4)
									{
										purposeCode ="0"+purposeId;
									}
									else
									{
										purposeCode = purposeId;
									}

									if(i == ary.length() - 1)
									{
										purposeList = purposeList + "'"+ purposeCode+ "'";		
									}
									else
									{
										purposeList = purposeList + "'"+ purposeCode+ "',";	
									}				
									
									transPurposeData = new ArrayList();
									
									transPurposeData.add(groupId);//0
									transPurposeData.add(recvCountryCode);//1
									transPurposeData.add(purposeCode.trim()); //purposeCode
									transPurposeData.add(purpose.trim()); //purpose
									transPurposeData.add(purpose.trim()); //purposeDesc
									transPurposeData.add(purpose.trim()); //displayName
									transPurposeData.add("Y");// isSubPurposeDefine 
									transPurposeData.add("Y");// isActive

									
									Logger.log(" read JSONData response purposeCode :" + purposeCode +" purpose :"+purpose, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
									
									try
									{
										result = addGroupPurpose(transPurposeData); 
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling addGroupPurpose : " , "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", t, Logger.CRITICAL);
									}
									
									
									Logger.log(" updateResult for Id:"+ purposeCode +"::"+ i +" result :"+result, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
									
									Logger.log("\n updateResult for Id :"+ purposeCode +"::"+ i +" result :"+result, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
									
								}
								
								Logger.log("\n purposeList  :"+ purposeList +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
								
								if(null != purposeList && !"".equals(purposeList))
								{
									int inactiveResult		        = -1;
						
									try
									{
										inactiveResult = updatePurposeListStatus(groupId, recvCountryCode, recvCurrencyCode,purposeList);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updatePurposeListStatus : " , "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", t, Logger.CRITICAL);
									}

									Logger.log("\n inactiveResult  :"+ inactiveResult +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
								}
							}
							catch(Throwable t)
							{
								Logger.log("Error in reading JSONData response :", "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", t, Logger.CRITICAL);
							}
						}
					}
				}
				else
				{
					Logger.log("\n active Recv Country Response Blank:"+" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
				}
			}
			else
			{
				String ACCESS_BANK_COUNTRY_LISTS = com.api.remitGuru.component.util.EnvProperties.getPropertyValue("ACCESS_BANK_COUNTRY_LISTS") == null ? "" : com.api.remitGuru.component.util.EnvProperties.getPropertyValue("ACCESS_BANK_COUNTRY_LISTS");
				
				Logger.log("\n ACCESS_BANK_COUNTRY_LISTS  :"+ ACCESS_BANK_COUNTRY_LISTS +" groupId :"+groupId, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
				
				if(ACCESS_BANK_COUNTRY_LISTS != null && !"".equals(ACCESS_BANK_COUNTRY_LISTS))
				{
					String [] recvList =  ACCESS_BANK_COUNTRY_LISTS.split(",");
				
					for(int x = 0; x < recvList.length; x++)
					{
						recvCountryCode = recvList[x].split("-")[0];
						recvCurrencyCode = recvList[x].split("-")[1];
						
						Logger.log("\n recvCountryCode  :"+ recvCountryCode +" groupId :"+groupId+" recvCurrencyCode:"+recvCurrencyCode, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
						
						//Logger.log("update groupbanks set currencyCode ='"+ recvCurrencyCode+"' where groupid = 'FOL' and countryCode ='"+recvCountryCode+"'<br></br>");
							
						try
						{
							jsonData = transfastPurposeIntegration(groupId,recvCountryCode);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling transfastStateIntegration : " , "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", t, Logger.CRITICAL);
						}
						
						Logger.log(" transfastStateIntegration  response  :" + jsonData , "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
						
						JSONObject obj =null;
						JSONArray ary =null;
						int result = -1;

						try
						{
							obj = new JSONObject(jsonData);
							ary = obj.getJSONArray("RemittancePurposes");
							
							ArrayList transPurposeData = new ArrayList();

							String purposeList = "";
							for (int i = 0; i < ary.length(); i++) 
							{
								int Id = ary.getJSONObject(i).getInt("Id");
								purposeId = String.valueOf(Id);
								purpose = ary.getJSONObject(i).getString("Name");

								if(purposeId.length() == 1)
								{
									purposeCode ="0000"+purposeId;
								}	
								else if(purposeId.length() == 2)
								{
									purposeCode ="000"+purposeId;
								}
								else if(purposeId.length() == 3)
								{
									purposeCode ="00"+purposeId;
								}
								else if(purposeId.length() == 4)
								{
									purposeCode ="0"+purposeId;
								}
								else
								{
									purposeCode = purposeId;
								}

								if(i == ary.length() - 1)
								{
									purposeList = purposeList + "'"+ purposeCode+ "'";		
								}
								else
								{
									purposeList = purposeList + "'"+ purposeCode+ "',";	
								}				
								
								transPurposeData = new ArrayList();
								
								transPurposeData.add(groupId);//0
								transPurposeData.add(recvCountryCode);//1
								transPurposeData.add(purposeCode.trim()); //purposeCode
								transPurposeData.add(purpose.trim()); //purpose
								transPurposeData.add(purpose.trim()); //purposeDesc
								transPurposeData.add(purpose.trim()); //displayName
								transPurposeData.add("Y");// isSubPurposeDefine 
								transPurposeData.add("Y");// isActive

								
								Logger.log(" read JSONData response purposeCode :" + purposeCode +" purpose :"+purpose, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
								
								try
								{
									//result = addGroupPurpose(transPurposeData); 
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling addGroupPurpose : " , "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", t, Logger.CRITICAL);
								}
								
								
								Logger.log(" updateResult for Id:"+ purposeCode +"::"+ i +" result :"+result, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
								
								Logger.log("\n updateResult for Id :"+ purposeCode +"::"+ i +" result :"+result, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
								
							}
							
							Logger.log("\n purposeList  :"+ purposeList +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
							
							if(null != purposeList && !"".equals(purposeList))
							{
								int inactiveResult		        = -1;
					
								try
								{
								//	inactiveResult = updatePurposeListStatus(groupId, recvCountryCode, recvCurrencyCode,purposeList);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updatePurposeListStatus : " , "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", t, Logger.CRITICAL);
								}

								Logger.log("\n inactiveResult  :"+ inactiveResult +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastPurposeDaemon.jsp", "TransfastPurposeDaemon", null, Logger.INFO);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in reading JSONData response :", "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", t, Logger.CRITICAL);
						}
					}	
				}
			}
		}
		else
		{
			Logger.log("Check TransfastPurposeDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", null, Logger.INFO, groupId);
		}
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
		
		if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "FircosoftContinuityWrite.java", "FircosoftContinuityWrite", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	

	public int addGroupPurpose(ArrayList purposeData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	
	
		try
		{
			int result = checkPurposeExists(purposeData);
	
			if (result != -9)
			{
				insQry.append(" INSERT INTO GroupPurpose ( ");
				insQry.append("		groupId,					");
				insQry.append("		countryCode,				");
				insQry.append("		purposeCode,				");
				insQry.append("		purpose,					");
				insQry.append("		purposeDescription,			");
				insQry.append("		displayName,				");
				insQry.append("		isSubPurposeDefine,			");
				insQry.append("		isActive,					");
				insQry.append("		createdBy,					");
				insQry.append("		createdDate ) VALUES (		");
				insQry.append("		?, ?, ? , ? , ? , ? , ? ,?,'-7'," + Constants.currentdatetime + " )");
	
				params.add((String)purposeData.get(0));
				paramTypes.add(0);
				params.add((String)purposeData.get(1));
				paramTypes.add(0);
				params.add((String)purposeData.get(2));
				paramTypes.add(0);
				params.add((String)purposeData.get(3));
				paramTypes.add(0);
				params.add((String)purposeData.get(4));
				paramTypes.add(0);
				params.add((String)purposeData.get(5));
				paramTypes.add(0);
				params.add((String)purposeData.get(6));
				paramTypes.add(0);
				params.add((String)purposeData.get(7));
				paramTypes.add(0);
	
				try 
				{
	
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)purposeData.get(0));
	
					Logger.log("addGroupPurpose : "+ insQry.toString() + "\n params :" + params, "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in inner addGroupPurpose", "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", t, Logger.CRITICAL);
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
			Logger.log("Error in addGroupPurpose", "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", t, Logger.CRITICAL);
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
	public int checkPurposeExists(ArrayList purposeInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;
	
		StringBuffer selectRecordQry = new StringBuffer("SELECT purposeCode , purpose FROM GroupPurpose WHERE groupId = ? AND countryCode =? AND purposeCode = ? ");//OR purpose = ? 
	
		params.add((String)purposeInfo.get(0));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(1));
		paramTypes.add(0);
		params.add((String)purposeInfo.get(2));
		paramTypes.add(0);
		//params.add((String)purposeInfo.get(3));
		//paramTypes.add(0);
	
		try
		{
	
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,(String)purposeInfo.get(0));
	
			if(recordData != null && recordData.size() > 0)
			{
				result = -9;
			}
	
			Logger.log("checkPurposeExists : "+selectRecordQry.toString() + "\n recordData :" + recordData.size() + "\n result : " + result + "\n params : " + params, "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkPurposeExists", "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params 				= null;
			paramTypes 			= null;	
			recordData 			= null;
			selectRecordQry 	= null;
		}
	
		return result;
	}

	public int updatePurposeListStatus(String groupId, String countryCode, String currencyCode, String purposeList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;
	
		StringBuffer selectRecordQry = new StringBuffer("update  GroupPurpose set isActive = 'N' WHERE upper(groupId) = upper( ? ) and upper(countryCode) = upper( ? ) and purposeCode not in ("+purposeList+") ");
	
		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		
		try
		{
			//recordData = repository.executeQuery(selectRecordQry,params, paramTypes,groupId);	
			result = repository.executeQuery(selectRecordQry, params, paramTypes,groupId);
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updatePurposeListStatus", "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}
	
		return result;
	}

	public String transfastPurposeIntegration(String groupId,String recvCountryCode) 
	{
		String propApiName = "TransFast_Integrations";
	
		String apiName	= "TRANSFAST_PURPOSE_INTEGRATION";
		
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
				Logger.log( "4003 Error in TRANSFAST_PURPOSE_INTEGRATION getApiPropDetails()  ", "TransfastPurposeDaemon.java","TransfastPurposeDaemon", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_PURPOSE_INTEGRATION  Api  properties not found  for userId  :", "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));
	
			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_PURPOSE_INTEGRATION :", "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			reqPropertyMap.put("User-Agent", "BETELCO ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);
			
			ArrayList<String> reqValueList = new ArrayList<String>();
			
			reqValueList.add(recvCountryCode);
			
			api.setReqValueList(reqValueList);
			
			res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TRANSFAST_PURPOSE_INTEGRATION getURl() :" + api.getApiUrl()+":", "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", null, Logger.CONF,groupId);
	
			Logger.log("getIntegrationDetails() :" + api.toString()+":", "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", null, Logger.INFO,groupId);
	
			int insertResult	= -1;
			
			ArrayList<String> catalogReqData = new ArrayList<String>(); 
			
			catalogReqData.add(groupId);//0			
			catalogReqData.add("-7");	//1
			catalogReqData.add("PURPOSE");//2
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
				Logger.log(apiName+ "Error in calling insertTransfastCatalog()", "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", t, Logger.CRITICAL, groupId);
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
				Logger.log("Daemon is stopped : " + api.toString() , "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", null, Logger.INFO,groupId);
			}
			
			Logger.log("res :" + res, "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", null, Logger.INFO,groupId);
		}
		return res;
	}
	
	public static void main(String[] args) 
	{
		TransfastPurposeDaemon daemon = new TransfastPurposeDaemon();	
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
					if("BT".equals((String)grpArr[i])|| "DTBT".equals((String)grpArr[i]) || "DTBU".equals((String)grpArr[i]) || "DTBK".equals((String)grpArr[i]) || "FOL".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TransfastPurposeDaemon transDeamon = new TransfastPurposeDaemon();
					
						transDeamon.callGetTransfastCity((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "TransfastPurposeDaemon.java", "TransfastPurposeDaemon", t, Logger.CRITICAL);
		}
	}
}
