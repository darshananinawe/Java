package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;

public class TransfastStateDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callGetTransfastState(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "GET_TRANSFAST_STATE");
		}
		catch(Exception e)
		{
			Logger.log("GET_TRANSFAST_STATE() >> Exception in checking Daemon Status groupId : "+groupId, "TransfastStateDaemon.java", "TransfastStateDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("TRANSACTION_MAILER Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			TransFastIntegrations tfIntegrations = new TransFastIntegrations();
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			
			HashMap<String, String> resMap = new HashMap<String, String>();

			String sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvCurrencyCode = "";
			String resultUrl ="", error = "", status = "",errorText = "";
			String stateId = "",stateName = "",timeZone ="",timeZonetz="",jsonData="";

			sendCountryCode = "KE";
			sendCurrencyCode = "USD";
			recvCountryCode = "IN";
			recvCurrencyCode = "INR";
				
			ArrayList sendCountryData = new ArrayList();

			try
			{
				sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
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
					Logger.log("ERROR: error in getting  sendCountryData temp  : ","TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
				}
			}

			ArrayList receivingCounrtyData = new ArrayList();
			try
			{
				receivingCounrtyData  = cntCntrl.getActiveGroupRecvCountryCurrency(groupId,sendCountryCode);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getActiveGroupRecvCountryCurrency() : ", "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
			}
			
			//NOT APPLICABLE --- FOL works exisiting code else 
			
			String ACCESS_BANK_COUNTRY_LISTS = com.api.remitGuru.component.util.EnvProperties.getPropertyValue("ACCESS_BANK_COUNTRY_LISTS") == null ? "" : com.api.remitGuru.component.util.EnvProperties.getPropertyValue("ACCESS_BANK_COUNTRY_LISTS");

			if ("FOL".equalsIgnoreCase(groupId))
			{
				//exisitng code
				if(ACCESS_BANK_COUNTRY_LISTS != null && !"".equals(ACCESS_BANK_COUNTRY_LISTS))
				{
					String [] recvList =  ACCESS_BANK_COUNTRY_LISTS.split(",");
				
					for(int x = 0; x < recvList.length; x++)
					{
						recvCountryCode = recvList[x].split("-")[0];
						recvCurrencyCode = recvList[x].split("-")[1];
				
						try
						{
							jsonData = transfastStateIntegration(groupId,recvCountryCode);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling transfastStateIntegration : " , "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
						}
						
						
						Logger.log(" transfastStateIntegration  response  :" + jsonData , "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
						
						JSONObject obj =null;
						JSONArray ary =null;
						int result = -1;
						
						String stateList = "";

						try
						{
							obj = new JSONObject(jsonData);
							ary = obj.getJSONArray("States");
							
							ArrayList transStateData = new ArrayList();

							for (int i = 0; i < ary.length(); i++) 
							{
								stateId = ary.getJSONObject(i).getString("Id");
								stateName = ary.getJSONObject(i).getString("Name");
								
								if(stateName.contains("NOT APPLICABLE"))
									continue;	

								if(i == ary.length() - 1)
								{
									stateList  = stateList + "'"+ stateId + "'";	
								}
								else
								{
									stateList  = stateList + "'"+ stateId + "',";
								}					
					
								transStateData = new ArrayList();
								
								transStateData.add(groupId);//0
								transStateData.add(recvCountryCode);//1
								transStateData.add(stateName.trim());//2
								transStateData.add(stateName.trim());//stateCode 3
								transStateData.add("");// stateCode1 4
								transStateData.add(stateId.trim());//5
								transStateData.add("");// stateCode3 6
								transStateData.add("");// stateCode4 7
								transStateData.add("");//stateCode5 8
								transStateData.add(timeZone.trim());//9
								transStateData.add(timeZonetz.trim());//10

								
								Logger.log(" read JSONData response stateId :" + stateId +" stateName :"+stateName, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
								
								try
								{
									result = addStateData(transStateData); 
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling addStateData : " , "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
								}
								Logger.log(" updateResult for Id:"+ stateId +"::"+ i +" result :"+result, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
								
								Logger.log("\n updateResult for Id :"+ stateId +"::"+ i +" result :"+result, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
							}
							
							Logger.log("\n stateList  :"+ stateList +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
							
							if(null != stateList && !"".equals(stateList))
							{
								int inactiveResult		        = -1;
					
								try
								{
									inactiveResult = updateStateListStatus(groupId, recvCountryCode, recvCurrencyCode,stateList);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateStateListStatus : " , "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
								}

								Logger.log("\n inactiveResult  :"+ inactiveResult +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in reading JSONData response :", "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
						}
					}
				}
			}
			else
			{
				//other group ids
				for(int x = 0; x < receivingCounrtyData.size(); x++)
				{
					
					String [] temp		= (String [])receivingCounrtyData.get(x);
					
					recvCountryCode = temp[2] == null ? "" : temp[2];
					recvCurrencyCode =temp[4] == null ? "" : temp[4];
			
					try
					{
						jsonData = transfastStateIntegration(groupId,recvCountryCode);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling transfastStateIntegration : " , "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
					}
					
					
					Logger.log(" transfastStateIntegration  response  :" + jsonData , "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
					
					JSONObject obj =null;
					JSONArray ary =null;
					int result = -1;
					
					String stateList = "";

					try
					{
						obj = new JSONObject(jsonData);
						ary = obj.getJSONArray("States");
						
						ArrayList transStateData = new ArrayList();

						for (int i = 0; i < ary.length(); i++) 
						{
							stateId = ary.getJSONObject(i).getString("Id");
							stateName = ary.getJSONObject(i).getString("Name");
							
							if(stateName.contains("NOT APPLICABLE"))
								continue;	

							if(i == ary.length() - 1)
							{
								stateList  = stateList + "'"+ stateId + "'";	
							}
							else
							{
								stateList  = stateList + "'"+ stateId + "',";
							}					
				
							transStateData = new ArrayList();
							
							transStateData.add(groupId);//0
							transStateData.add(recvCountryCode);//1
							transStateData.add(stateName.trim());//2
							transStateData.add(stateName.trim());//stateCode 3
							transStateData.add("");// stateCode1 4
							transStateData.add(stateId.trim());//5
							transStateData.add("");// stateCode3 6
							transStateData.add("");// stateCode4 7
							transStateData.add("");//stateCode5 8
							transStateData.add(timeZone.trim());//9
							transStateData.add(timeZonetz.trim());//10

							
							Logger.log(" read JSONData response stateId :" + stateId +" stateName :"+stateName, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
							
							try
							{
								result = addStateData(transStateData); 
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling addStateData : " , "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
							}
							Logger.log(" updateResult for Id:"+ stateId +"::"+ i +" result :"+result, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
							
							Logger.log("\n updateResult for Id :"+ stateId +"::"+ i +" result :"+result, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
						}
						
						Logger.log("\n stateList  :"+ stateList +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
						
						if(null != stateList && !"".equals(stateList))
						{
							int inactiveResult		        = -1;
				
							try
							{
								inactiveResult = updateStateListStatus(groupId, recvCountryCode, recvCurrencyCode,stateList);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling updateStateListStatus : " , "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
							}

							Logger.log("\n inactiveResult  :"+ inactiveResult +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in reading JSONData response :", "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
					}
				}
			}
		}
		else
		{
			Logger.log("Check addTransfastStates Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO, groupId);
		}
	}
	
	public int addStateData(ArrayList insData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		ArrayList isExistBlackListedData	= new ArrayList();
		StringBuffer insQry					= new StringBuffer();
		int insertResult					= -1;
		ArrayList checkExistResult 		= new ArrayList();

		try
		{
			checkExistResult = checkIfStateDataExists(insData);
			
			if(checkExistResult == null || checkExistResult.size() == 0)
			{
				
				insQry.append(" INSERT INTO State (			");
				insQry.append("		countryCode  ,					");
				insQry.append("		state ,							");
				insQry.append("		stateCode ,						");
				insQry.append("		stateCode1 ,					");
				insQry.append("		stateCode2 ,					");
				insQry.append("		stateCode3 ,					");
				insQry.append("		stateCode4 ,					");
				insQry.append("		stateCode5 ,					");
				insQry.append("		timeZone ,						");
				insQry.append("		timeZone_tz ,					");
				insQry.append("		isActive ,						");
				insQry.append("		CreatedDate 						");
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
				insQry.append("		'Y' ,								");
				insQry.append("		GETDATE())						");


				params.add((String)insData.get(1));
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
				params.add((String)insData.get(10));
				paramTypes.add(0);
			}
			
			
			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)insData.get(0));
				
				Logger.log(" addStateData	insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addStateData inner ", "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addStateData outer", "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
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

	public ArrayList checkIfStateDataExists(ArrayList insData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();

		StringBuffer selectRecordQry = new StringBuffer(" SELECT State , stateCode  FROM State WHERE countryCode = ? AND stateCode =  ? ");

		params.add((String)insData.get(1));
		paramTypes.add(0);
		params.add((String)insData.get(3));
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)insData.get(0));

			Logger.log("checkIfStateDataExists selectRecordQry : " + selectRecordQry.toString()+  "\n params : " + params + "\n recordData : " + recordData.size(), "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIfStateDataExists", "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
		}

		return recordData;
	}

	public String transfastStateIntegration(String groupId,String recvCountryCode) 
	{
		String propApiName = "TransFast_Integrations";

		String apiName	= "TRANSFAST_STATE_INTEGRATION";
		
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
				Logger.log( "4003 Error in TRANSFAST_STATE_INTEGRATION getApiPropDetails()  ", "TransfastStateDaemon.java","TransfastStateDaemon", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_STATE_INTEGRATION  Api  properties not found  for userId  :", "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_STATE_INTEGRATION :", "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL, groupId);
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
			
			Logger.log("TRANSFAST_STATE_INTEGRATION getURl() :" + api.getApiUrl()+":", "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO,groupId);

			int insertResult	= -1;
			
			ArrayList<String> catalogReqData = new ArrayList<String>(); 
			
			catalogReqData.add(groupId);//0			
			catalogReqData.add("-7");	//1
			catalogReqData.add("STATE");//2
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
				Logger.log(apiName+ "Error in calling insertTransfastCatalog()", "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL, groupId);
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
				Logger.log("Daemon is stopped : " + api.toString() , "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO,groupId);
			}
			
			Logger.log("res :" + res, "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO,groupId);
		}
		return res;
	}

	public int updateStateListStatus(String groupId, String countryCode, String currencyCode, String stateList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("update  State set isActive = 'N' WHERE upper(countryCode) = upper( ? ) and stateCode2 not in ("+stateList+") ");

		//params.add(groupId);
		//paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		
		try
		{
			//recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);	
			result = repository.executeQuery(selectRecordQry, params, paramTypes,groupId);
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateStateListStatus", "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL, groupId);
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
			Logger.log("Error in checkDaemonStatus",  "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL, groupId);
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
		TransfastStateDaemon daemon = new TransfastStateDaemon();	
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
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "TransfastStateDaemon.java", "TransfastStateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TransfastStateDaemon mgDeamon = new TransfastStateDaemon();
					
						mgDeamon.callGetTransfastState((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "TransfastStateDaemon.java", "TransfastStateDaemon", t, Logger.CRITICAL);
		}
	}
	
}
