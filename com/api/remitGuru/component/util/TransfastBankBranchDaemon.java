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

public class TransfastBankBranchDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callGetTransfastBankBranches(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "GET_TRANSFAST_BANKBRANCH");
		}
		catch(Exception e)
		{
			Logger.log("GET_TRANSFAST_BANKBRANCH() >> Exception in checking Daemon Status groupId : "+groupId, "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("GET_TRANSFAST_BANKBRANCH Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			String sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvCurrencyCode = "";
			String resultUrl ="", error = "", status = "",errorText = "";
			String bankId = "",bankName = "",jsonData="";

			sendCountryCode = "BH";
			sendCurrencyCode = "BHD";
			recvCountryCode = "GH";
			recvCurrencyCode = "GHS";
				
			ArrayList sendCountryData = new ArrayList();

			try
			{
				sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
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
					Logger.log("ERROR: error in getting  sendCountryData temp  : ", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
				}
			}
						
			ArrayList receivingCounrtyData = new ArrayList();
			try
			{
				receivingCounrtyData  = cntCntrl.getActiveGroupRecvCountryCurrency(groupId,sendCountryCode);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getActiveGroupRecvCountryCurrency() : ", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
			}
			
			if ("FOL".equalsIgnoreCase(groupId))
			{
				String ACCESS_BANK_COUNTRY_LISTS = com.api.remitGuru.component.util.EnvProperties.getPropertyValue("ACCESS_BANK_COUNTRY_LISTS") == null ? "" : com.api.remitGuru.component.util.EnvProperties.getPropertyValue("ACCESS_BANK_COUNTRY_LISTS");

				if(ACCESS_BANK_COUNTRY_LISTS != null && !"".equals(ACCESS_BANK_COUNTRY_LISTS))
				{
					String [] recvList =  ACCESS_BANK_COUNTRY_LISTS.split(",");
				
					for(int x = 0; x < recvList.length; x++)
					{
						recvCountryCode = recvList[x].split("-")[0];
						recvCurrencyCode = recvList[x].split("-")[1];
							
						ArrayList bankBranchData = new ArrayList();
						try
						{
							bankBranchData  = getBankBranchId(groupId,recvCountryCode);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR: Could Not Get Records By getBankBranchId() : ", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
						}
						
						if(bankBranchData != null && bankBranchData.size() > 0)
						{
							for(int y = 0; y < bankBranchData.size(); y++)
							{
								String [] temp1		= (String [])bankBranchData.get(y);
								
								try
								{
									 bankId	= temp1[0]  == null ? "" : temp1[0];
									 bankName	= temp1[1]  == null ? "" : temp1[1];
								}
								catch(Throwable t)
								{
									Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
								}
					
								try
								{
									//jsonData = tfIntegrations.transfastBankBranchIntegration(groupId,recvCountryCode);
									jsonData = transfastBankBranchIntegration(groupId,bankId);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling transfastBankIntegration : " , "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
								}
								
										
								Logger.log(" transfastBankIntegration  response  :" + jsonData , "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO);		
								
								JSONObject obj =null;
								JSONArray ary =null;
								int result =-1;
								
								try
								{	
									obj = new JSONObject(jsonData);
									ary = obj.getJSONArray("GetBankBranchResultBo");
								
									ArrayList transBankBranchData = new ArrayList();
									
									for (int i = 0; i < ary.length(); i++) 
									{
										String strBankId 	= ary.getJSONObject(i).getString("BankID");
										String bankBranchName = ary.getJSONObject(i).getString("BankBranchName");//bankBranchName
										String bankBranchId = ary.getJSONObject(i).getString("BankBranchID");//BankBranchID
										String countryName	= ary.getJSONObject(i).getString("CountryName");//CountryName
										String countryId	= ary.getJSONObject(i).getString("CountryId");//CountryId
										String stateName	= ary.getJSONObject(i).getString("StateName");//StateName
										String stateId		= ary.getJSONObject(i).getString("StateId");//StateId
										String cityName	= ary.getJSONObject(i).getString("CityName");//CityName
										String cityId	= ary.getJSONObject(i).getString("CityId");//CityId
										
										if(stateName == null || "".equals(stateName))
										{
											stateName = "NA";
										}
										if(stateId == null || "".equals(stateId))
										{
											stateId = "NA";
										}
										if(cityName == null || "".equals(cityName))
										{
											cityName = "NA";
										}
										if(cityId == null || "".equals(cityId))
										{
											cityId = "NA";
										}
										
										if(bankBranchName.contains("NOT LISTED"))
										{
											bankBranchName = "MAIN BRANCH";
											bankBranchId = strBankId;
										}
										
										transBankBranchData = new ArrayList();
										
										transBankBranchData.add(groupId);
										transBankBranchData.add(strBankId.trim());//1
										transBankBranchData.add(bankName.trim());
										transBankBranchData.add(bankBranchId.trim());
										transBankBranchData.add(bankBranchName.trim());
										transBankBranchData.add(recvCountryCode);	//countryCode
										//transBankBranchData.add(countryName);
										transBankBranchData.add(stateId.trim());
										transBankBranchData.add(stateName.trim());
										transBankBranchData.add(cityId.trim());
										transBankBranchData.add(cityName.trim());
										transBankBranchData.add("NA");
										transBankBranchData.add("NA");
										transBankBranchData.add("NA");
										
										Logger.log(" read JSONData response bankId :" + strBankId  +" bankBranchId :"+bankBranchId +" bankBranchName :" + bankBranchName +" countryName :"+countryName  +" stateId :"+stateId +" stateName :"+stateName  +" cityId :"+cityId  +" cityName :"+cityName, "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO);
										
										if(null != bankBranchId && !"".equals(bankBranchId))
										{
											try
											{					
												result = addTransfastBankBranchDtls(transBankBranchData); 
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR  in calling addTransfastBanksDtls : " , "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
											}
										}
										
										Logger.log(" updateResult for Id:"+ strBankId +"::"+ i +" result :"+result, "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO);
										
										Logger.log("\n updateResult for Id :"+ strBankId +"::"+ i +" result :"+result, "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO);
									}
								}
								catch(Throwable t)
								{
									Logger.log("Error in reading JSONData response :", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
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
						
					ArrayList bankBranchData = new ArrayList();
					try
					{
						bankBranchData  = getBankBranchId(groupId,recvCountryCode);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR: Could Not Get Records By getBankBranchId() : ", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
					}
					
					if(bankBranchData != null && bankBranchData.size() > 0)
					{
						for(int y = 0; y < bankBranchData.size(); y++)
						{
							String [] temp1		= (String [])bankBranchData.get(y);
							
							try
							{
								 bankId	= temp1[0]  == null ? "" : temp1[0];
								 bankName	= temp1[1]  == null ? "" : temp1[1];
							}
							catch(Throwable t)
							{
								Logger.log("ERROR: error in getting  receivingCounrtyData temp  : ", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
							}
				
							try
							{
								//jsonData = tfIntegrations.transfastBankBranchIntegration(groupId,recvCountryCode);
								jsonData = transfastBankBranchIntegration(groupId,bankId);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling transfastBankIntegration : " , "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
							}
							
									
							Logger.log(" transfastBankIntegration  response  :" + jsonData , "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO);		
							
							JSONObject obj =null;
							JSONArray ary =null;
							int result =-1;
							
							try
							{	
								obj = new JSONObject(jsonData);
								ary = obj.getJSONArray("GetBankBranchResultBo");
							
								ArrayList transBankBranchData = new ArrayList();
								
								for (int i = 0; i < ary.length(); i++) 
								{
									String strBankId 	= ary.getJSONObject(i).getString("BankID");
									String bankBranchName = ary.getJSONObject(i).getString("BankBranchName");//bankBranchName
									String bankBranchId = ary.getJSONObject(i).getString("BankBranchID");//BankBranchID
									String countryName	= ary.getJSONObject(i).getString("CountryName");//CountryName
									String countryId	= ary.getJSONObject(i).getString("CountryId");//CountryId
									String stateName	= ary.getJSONObject(i).getString("StateName");//StateName
									String stateId		= ary.getJSONObject(i).getString("StateId");//StateId
									String cityName	= ary.getJSONObject(i).getString("CityName");//CityName
									String cityId	= ary.getJSONObject(i).getString("CityId");//CityId
									
									if(stateName == null || "".equals(stateName))
									{
										stateName = "NA";
									}
									if(stateId == null || "".equals(stateId))
									{
										stateId = "NA";
									}
									if(cityName == null || "".equals(cityName))
									{
										cityName = "NA";
									}
									if(cityId == null || "".equals(cityId))
									{
										cityId = "NA";
									}
									
									if(bankBranchName.contains("NOT LISTED"))
									{
										bankBranchName = "MAIN BRANCH";
										bankBranchId = strBankId;
									}
									
									transBankBranchData = new ArrayList();
									
									transBankBranchData.add(groupId);
									transBankBranchData.add(strBankId.trim());//1
									transBankBranchData.add(bankName.trim());
									transBankBranchData.add(bankBranchId.trim());
									transBankBranchData.add(bankBranchName.trim());
									transBankBranchData.add(recvCountryCode);	//countryCode
									//transBankBranchData.add(countryName);
									transBankBranchData.add(stateId.trim());
									transBankBranchData.add(stateName.trim());
									transBankBranchData.add(cityId.trim());
									transBankBranchData.add(cityName.trim());
									transBankBranchData.add("NA");
									transBankBranchData.add("NA");
									transBankBranchData.add("NA");
									
									Logger.log(" read JSONData response bankId :" + strBankId  +" bankBranchId :"+bankBranchId +" bankBranchName :" + bankBranchName +" countryName :"+countryName  +" stateId :"+stateId +" stateName :"+stateName  +" cityId :"+cityId  +" cityName :"+cityName, "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO);
									
									if(null != bankBranchId && !"".equals(bankBranchId))
									{
										try
										{					
											result = addTransfastBankBranchDtls(transBankBranchData); 
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling addTransfastBanksDtls : " , "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
										}
									}
									
									Logger.log(" updateResult for Id:"+ strBankId +"::"+ i +" result :"+result, "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO);
									
									Logger.log("\n updateResult for Id :"+ strBankId +"::"+ i +" result :"+result, "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO);
								}
							}
							catch(Throwable t)
							{
								Logger.log("Error in reading JSONData response :", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
							}
						}
					}	
				}
			}
			
			
		}
		else
		{
			Logger.log("Check addTransfastBankBranches Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO, groupId);
		}
	}
	
	public int addTransfastBankBranchDtls(ArrayList bankData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		ArrayList isExistBlackListedData	= new ArrayList();
		StringBuffer insQry		        	= new StringBuffer();
		int insertResult		            = -1;

		try
		{
			int result = checkIfIFSCExists((String)bankData.get(5),(String)bankData.get(3),(String)bankData.get(0));
			
			if(result != -9)
			{			
				
				insQry.append("INSERT INTO	BankBranch (		");		
				insQry.append("		bankId,							");	  
				insQry.append("		bankName,						");	  
				insQry.append("		ifscCode,						");	  
				insQry.append("		micrCode,						");	  
				insQry.append("		branchName,						");	  
				insQry.append("		countryCode,					");			  
				insQry.append("		stateCode,						");		 
				insQry.append("		state,							");		  
				insQry.append("		cityCode,						");				                      
				insQry.append("		city,							");					 
				insQry.append("		branchAddress,					");	 
				insQry.append("		district,						");	 
				insQry.append("		contact,						");	 
				insQry.append("		bankCode1,						");	 
				insQry.append("		Createdate ) 					");			
				insQry.append("	    VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?," + Constants.currentdatetime + ")" );		
																		  
				params.add((String)bankData.get(1));//bankId
				paramTypes.add(0);
				params.add((String)bankData.get(2));//bankName
				paramTypes.add(0);
				params.add((String)bankData.get(3));//ifscCode
				paramTypes.add(0);
				params.add((String)bankData.get(3));//micrCode
				paramTypes.add(0);
				params.add((String)bankData.get(4));//bankBranchName
				paramTypes.add(0);
				params.add((String)bankData.get(5));//countryCode
				paramTypes.add(0);
				//params.add((String)bankData.get(6));//countryName
				//paramTypes.add(0);
				params.add((String)bankData.get(6));//stateCode
				paramTypes.add(0);
				params.add((String)bankData.get(7));//stateName
				paramTypes.add(0);
				params.add((String)bankData.get(8));//cityCode
				paramTypes.add(0);
				params.add((String)bankData.get(9));//cityName
				paramTypes.add(0);
				params.add((String)bankData.get(10));//branchAddress
				paramTypes.add(0);
				params.add((String)bankData.get(11));//district
				paramTypes.add(0);
				params.add((String)bankData.get(12));//contact
				paramTypes.add(0);
				params.add((String)bankData.get(1));//bankId
				paramTypes.add(0);
				try
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)bankData.get(0));
				
					Logger.log(" addTransfastBankBranchDtls	insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult, "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addTransfastBankBranchDtls inner ", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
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
			Logger.log("Error in addTransfastBankBranchDtls outer", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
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

	public ArrayList getBankBranchId(String groupId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT 						");		             
		query.append("		a.bankId,				");                          
		query.append("		b.bankName				");                          
		query.append("	FROM						"); 			
		query.append("		GroupBanks a,	");
		query.append("		Bank 	 b 			");
		query.append("	WHERE						"); 
		query.append("		a.bankId = b.bankId		"); 
		query.append("	AND	a.groupId = ?			"); 
		query.append("	AND	a.countryCode	= ?		"); 
		query.append("	AND	a.isActive	= 'Y'		"); 
		query.append("	order by a.createdDate desc ");

		params.add(groupId);
		paramTypes.add(0);
		
		params.add(countryCode);
		paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankBranchId", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	public int checkIfIFSCExists(String countryCode,String ifscCode,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		int result 						= 1;

		//StringBuffer selectRecordQry = new StringBuffer("SELECT ifscCode  FROM BankBranch WHERE ifscCode = ? AND countryCode = ? "); //bankBranchId
		
		StringBuffer selectRecordQry = new StringBuffer("SELECT ifscCode  FROM BankBranch WHERE ifscCode = ? AND countryCode = ? ");
		
		params.add(ifscCode);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);	
			//Logger.log("checkCityExists : "+selectRecordQry.toString(), "City.java", "City", null, Logger.INFO);
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIfIFSCExists", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL,groupId);
			recordData = null;
		}

		if(recordData != null && recordData.size() > 0)
		{	
			result = -9;
		}

		return result;
	} 

	public String transfastBankBranchIntegration(String groupId,String bankId) 
	{
		String propApiName = "TransFast_Integrations";

		String apiName	= "TRANSFAST_BANK_BRANCH_INTEGRATION";
		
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
				Logger.log( "4003 Error in TRANSFAST_BANK_BRANCH_INTEGRATION getApiPropDetails()  ", "TransfastBankBranchDaemon.java","TransfastBankBranchDaemon", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_BANK_BRANCH_INTEGRATION  Api  properties not found  for userId  :", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_BANK_BRANCH_INTEGRATION :", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL, groupId);
			}
			
			HashMap<String,String> reqPropertyMap = new HashMap<String, String>();
			reqPropertyMap.put("Accept", "application/json");
			reqPropertyMap.put("Content-Type", "application/json");
			//reqPropertyMap.put("User-Agent", "ICICI ORP/v1.0");
			reqPropertyMap.put("Authorization", "Credentials "+ authToken);
			
			api.setReqPropertyMap(reqPropertyMap);	
			
			ArrayList<String> reqValueList = new ArrayList<String>();	
			
			reqValueList.add(bankId);	
			
			api.setReqValueList(reqValueList);			
			
			res = "";
			
			api.setRequestBodyData();
			
			Logger.log("TransFast_ExchangeRate getURl() :" + api.getApiUrl()+":", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO,groupId);
				
			int insertResult	= -1;
			
			ArrayList<String> catalogReqData = new ArrayList<String>(); 
			
			catalogReqData.add(groupId);//0			
			catalogReqData.add("-7");	//1
			catalogReqData.add("BANK_BRANCH");//2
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
				Logger.log(apiName+ "Error in calling insertTransfastCatalog()", "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL, groupId);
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
				Logger.log("Daemon is stopped : " + api.toString() , "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO,groupId);	
			}
			
			Logger.log("res :" + res, "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO,groupId);
		}			
		return res;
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
			Logger.log("Error in checkDaemonStatus TransfastBankBranchDaemon",  "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL, groupId);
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
		TransfastBankBranchDaemon daemon = new TransfastBankBranchDaemon();	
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
					if("FOL".equals((String)grpArr[i]) || "BT".equals((String)grpArr[i]) || "DTBK".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TransfastBankBranchDaemon mgDeamon = new TransfastBankBranchDaemon();
					
						mgDeamon.callGetTransfastBankBranches((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "TransfastBankBranchDaemon.java", "TransfastBankBranchDaemon", t, Logger.CRITICAL);
		}
	}
}
