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

public class TransfastBankDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callGetTransfastBanks(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "GET_TRANSFAST_BANK");
		}
		catch(Exception e)
		{
			Logger.log("GET_TRANSFAST_BANK() >> Exception in checking Daemon Status groupId : "+groupId, "TransfastBankDaemon.java", "TransfastBankDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("TRANSACTION_MAILER Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			HashMap<String, String> resMap = new HashMap<String, String>();

			String sendCountryCode = "",sendCurrencyCode = "",recvCountryCode = "",recvCurrencyCode = "";
			String resultUrl ="", error = "", status = "",errorText = "";
			String bankId = "",bankName = "",jsonData="";

			sendCountryCode = "AE";
			sendCurrencyCode = "AED";
			recvCountryCode = "AD";
			recvCurrencyCode = "EUR";
				
			ArrayList sendCountryData = new ArrayList();

			try
			{
				sendCountryData  = cntCntrl.getActiveGroupCountryCurrency(groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveGroupCountryCurrency  : ", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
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
					Logger.log("ERROR: error in getting  sendCountryData temp  : ", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
				}
			}
						
			ArrayList receivingCounrtyData = new ArrayList();
			try
			{
				receivingCounrtyData  = cntCntrl.getActiveGroupRecvCountryCurrency(groupId,sendCountryCode);
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR: Could Not Get Records By getActiveGroupRecvCountryCurrency() : ", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
			}
			//String recvCountryList = "GH";
			
			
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
						
						try
						{
							//jsonData = tfIntegrations.transfastBankIntegration(groupId,recvCountryCode);
							jsonData = transfastBankIntegration(groupId,recvCountryCode);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling transfastBankIntegration : " , "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
						}
						
						
						Logger.log(" transfastBankIntegration  response  :" + jsonData , "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);		
						
						JSONObject obj =null;
						JSONArray ary =null;
						int result = -1;
						int insResult = -1;
						
						String bankList = "";
						try
						{	
							obj = new JSONObject(jsonData);
							ary = obj.getJSONArray("Banks");
							
							ArrayList transBankData = new ArrayList();
							ArrayList grpBankData = new ArrayList();
							
							transBankData.add(groupId);
							transBankData.add(recvCountryCode);
							transBankData.add("1234567890");//bankMICR 2
							transBankData.add("Banking");//bankcontactName 3
							transBankData.add("Tester");//designation 4
							transBankData.add("test@test.com");//emailOfficial 5
							transBankData.add("testing@test.com");//emailPersonal 6
							transBankData.add("");//bankAddress 7
							transBankData.add("1234567890");//telNo 8
							transBankData.add("1234567890");//mobile 9
							transBankData.add("1234567890");//fax 10
							transBankData.add("1");//minAccNumberLength 11
							transBankData.add("50");//maxAccNumberLength 12
							transBankData.add("");//branchCodeStartChar 13
							transBankData.add("");//swiftCodeStartChar 14
							transBankData.add("");//accNoType 15
							
							grpBankData.add(groupId);//0
							grpBankData.add(recvCountryCode);//1
							grpBankData.add(recvCurrencyCode);//2
							grpBankData.add("");//bankId 3
							grpBankData.add("D");//bankType 4
							grpBankData.add("N");//isSponserBank 5
							grpBankData.add("DC");//receiveModeCode 6
							grpBankData.add("N");//isSameBank 7
							grpBankData.add("NA");//bankcontactName 8
							grpBankData.add("NA");//designation 9
							grpBankData.add("NA");//emailOfficial 10
							grpBankData.add("test@test.com");//emailPersonal 11
							grpBankData.add("");//bankAddress 12
							grpBankData.add("1234567890");//telNo 13
							grpBankData.add("1234567890");//mobile 14
							grpBankData.add("1234567890");//fax 15
							grpBankData.add("Noname");//accountHolder 16
							grpBankData.add("999999919");//routing number 17
							grpBankData.add("1234567890");//accountNo 18
							grpBankData.add("C");//accountType 19
							grpBankData.add("Y");//isActive 20
							grpBankData.add("");//uniqueFieldId1 21
							grpBankData.add("");//uniqueFieldId2 22
							grpBankData.add("");//uniqueFieldId3 23
							grpBankData.add("Y");//isIMPSReady 24
							grpBankData.add("1");//minAccNumberLength 25
							grpBankData.add("50");//maxAccNumberLength 26
							grpBankData.add("");//branchCodeStartChar 27
							grpBankData.add("");//swiftCodeStartChar 28
							grpBankData.add("");//accNoType 29
							
							for (int i = 0; i < ary.length(); i++) 
							{
								bankId = ary.getJSONObject(i).getString("Id");
								bankName = ary.getJSONObject(i).getString("Name");
								
								
								if(i == ary.length() - 1)
								{
									bankList  = bankList + "'"+ bankId + "'";	
								}
								else
								{
									bankList  = bankList + "'"+ bankId + "',";
								}				
							
								transBankData = new ArrayList();
								
								transBankData.add(groupId);
								transBankData.add(recvCountryCode);
								transBankData.add("1234567890");//bankMICR 2
								transBankData.add("Banking");//bankcontactName 3
								transBankData.add("Tester");//designation 4
								transBankData.add("test@test.com");//emailOfficial 5
								transBankData.add("testing@test.com");//emailPersonal 6
								transBankData.add("");//bankAddress 7
								transBankData.add("1234567890");//telNo 8
								transBankData.add("1234567890");//mobile 9
								transBankData.add("1234567890");//fax 10
								transBankData.add("1");//minAccNumberLength 11
								transBankData.add("50");//maxAccNumberLength 12
								transBankData.add("");//branchCodeStartChar 13
								transBankData.add("");//swiftCodeStartChar 14
								transBankData.add("");//accNoType 15
								transBankData.add(bankId.trim());//16
								transBankData.add(bankName.trim());//17

								grpBankData = new ArrayList();
								
								grpBankData.add(groupId);//0
								grpBankData.add(recvCountryCode);//1
								grpBankData.add(recvCurrencyCode);//2
								grpBankData.add(bankId);//bankId 3
								grpBankData.add("D");//bankType 4
								grpBankData.add("N");//isSponserBank 5
								grpBankData.add("DC");//receiveModeCode 6
								grpBankData.add("N");//isSameBank 7
								grpBankData.add("NA");//bankcontactName 8
								grpBankData.add("NA");//designation 9
								grpBankData.add("NA");//emailOfficial 10
								grpBankData.add("test@test.com");//emailPersonal 11
								grpBankData.add("");//bankAddress 12
								grpBankData.add("1234567890");//telNo 13
								grpBankData.add("1234567890");//mobile 14
								grpBankData.add("1234567890");//fax 15
								grpBankData.add("Noname");//accountHolder 16
								grpBankData.add("999999919");//routing number 17
								grpBankData.add("1234567890");//accountNo 18
								grpBankData.add("C");//accountType 19
								grpBankData.add("Y");//isActive 20
								grpBankData.add("");//uniqueFieldId1 21
								grpBankData.add("");//uniqueFieldId2 22
								grpBankData.add("");//uniqueFieldId3 23
								grpBankData.add("Y");//isIMPSReady 24
								grpBankData.add("1");//minAccNumberLength 25
								grpBankData.add("50");//maxAccNumberLength 26
								grpBankData.add("");//branchCodeStartChar 27
								grpBankData.add("");//swiftCodeStartChar 28
								grpBankData.add("");//accNoType 29
								
								Logger.log(" read JSONData response bankId :" + bankId +" bankName :"+bankName, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
								
								try
								{					
									result = addTransfastBanksDtls(transBankData); 
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling addTransfastBanksDtls : " , "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
								}
								if(result > 0)
								{
									try
									{
										insResult = addgroupBank(grpBankData); 
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling addgroupBank : " , "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
									}
								}
								
								Logger.log(" updateResult for Id:"+ bankId +"::"+ i +" result :"+result, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
								
								Logger.log("\n updateResult for Id :"+ bankId +"::"+ i +" result :"+result+" groupbank result :"+insResult, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
							}
							
							Logger.log("\n bank list  :"+ bankList +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
							
							if(null != bankList && !"".equals(bankList))
							{
								int inactiveResult		        = -1;
					
								try
								{
									inactiveResult = updateBankListStatus(groupId, recvCountryCode, recvCurrencyCode,bankList);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateBankListStatus : " , "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
								}

								Logger.log("\n inactiveResult  :"+ inactiveResult +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
							
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in reading JSONData response :", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
						}
					}
				}
			}
			else //other groupids
			{
				for(int x = 0; x < receivingCounrtyData.size(); x++)
				{
					String [] temp		= (String [])receivingCounrtyData.get(x);
					
					recvCountryCode = temp[2] == null ? "" : temp[2];
					recvCurrencyCode =temp[4] == null ? "" : temp[4];
					
					try
					{
						//jsonData = tfIntegrations.transfastBankIntegration(groupId,recvCountryCode);
						jsonData = transfastBankIntegration(groupId,recvCountryCode);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling transfastBankIntegration : " , "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
					}
					
					
					Logger.log(" transfastBankIntegration  response  :" + jsonData , "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);		
					
					JSONObject obj =null;
					JSONArray ary =null;
					int result = -1;
					int insResult = -1;
					
					String bankList = "";
					try
					{	
						obj = new JSONObject(jsonData);
						ary = obj.getJSONArray("Banks");
						
						ArrayList transBankData = new ArrayList();
						ArrayList grpBankData = new ArrayList();
						
						transBankData.add(groupId);
						transBankData.add(recvCountryCode);
						transBankData.add("1234567890");//bankMICR 2
						transBankData.add("Banking");//bankcontactName 3
						transBankData.add("Tester");//designation 4
						transBankData.add("test@test.com");//emailOfficial 5
						transBankData.add("testing@test.com");//emailPersonal 6
						transBankData.add("");//bankAddress 7
						transBankData.add("1234567890");//telNo 8
						transBankData.add("1234567890");//mobile 9
						transBankData.add("1234567890");//fax 10
						transBankData.add("1");//minAccNumberLength 11
						transBankData.add("50");//maxAccNumberLength 12
						transBankData.add("");//branchCodeStartChar 13
						transBankData.add("");//swiftCodeStartChar 14
						transBankData.add("");//accNoType 15
						
						grpBankData.add(groupId);//0
						grpBankData.add(recvCountryCode);//1
						grpBankData.add(recvCurrencyCode);//2
						grpBankData.add("");//bankId 3
						grpBankData.add("D");//bankType 4
						grpBankData.add("N");//isSponserBank 5
						grpBankData.add("DC");//receiveModeCode 6
						grpBankData.add("N");//isSameBank 7
						grpBankData.add("NA");//bankcontactName 8
						grpBankData.add("NA");//designation 9
						grpBankData.add("NA");//emailOfficial 10
						grpBankData.add("test@test.com");//emailPersonal 11
						grpBankData.add("");//bankAddress 12
						grpBankData.add("1234567890");//telNo 13
						grpBankData.add("1234567890");//mobile 14
						grpBankData.add("1234567890");//fax 15
						grpBankData.add("Noname");//accountHolder 16
						grpBankData.add("999999919");//routing number 17
						grpBankData.add("1234567890");//accountNo 18
						grpBankData.add("C");//accountType 19
						grpBankData.add("Y");//isActive 20
						grpBankData.add("");//uniqueFieldId1 21
						grpBankData.add("");//uniqueFieldId2 22
						grpBankData.add("");//uniqueFieldId3 23
						grpBankData.add("Y");//isIMPSReady 24
						grpBankData.add("1");//minAccNumberLength 25
						grpBankData.add("50");//maxAccNumberLength 26
						grpBankData.add("");//branchCodeStartChar 27
						grpBankData.add("");//swiftCodeStartChar 28
						grpBankData.add("");//accNoType 29
						
						for (int i = 0; i < ary.length(); i++) 
						{
							bankId = ary.getJSONObject(i).getString("Id");
							bankName = ary.getJSONObject(i).getString("Name");
							
							
							if(i == ary.length() - 1)
							{
								bankList  = bankList + "'"+ bankId + "'";	
							}
							else
							{
								bankList  = bankList + "'"+ bankId + "',";
							}				
						
							transBankData = new ArrayList();
							
							transBankData.add(groupId);
							transBankData.add(recvCountryCode);
							transBankData.add("1234567890");//bankMICR 2
							transBankData.add("Banking");//bankcontactName 3
							transBankData.add("Tester");//designation 4
							transBankData.add("test@test.com");//emailOfficial 5
							transBankData.add("testing@test.com");//emailPersonal 6
							transBankData.add("");//bankAddress 7
							transBankData.add("1234567890");//telNo 8
							transBankData.add("1234567890");//mobile 9
							transBankData.add("1234567890");//fax 10
							transBankData.add("1");//minAccNumberLength 11
							transBankData.add("50");//maxAccNumberLength 12
							transBankData.add("");//branchCodeStartChar 13
							transBankData.add("");//swiftCodeStartChar 14
							transBankData.add("");//accNoType 15
							transBankData.add(bankId.trim());//16
							transBankData.add(bankName.trim());//17

							grpBankData = new ArrayList();
							
							grpBankData.add(groupId);//0
							grpBankData.add(recvCountryCode);//1
							grpBankData.add(recvCurrencyCode);//2
							grpBankData.add(bankId);//bankId 3
							grpBankData.add("D");//bankType 4
							grpBankData.add("N");//isSponserBank 5
							grpBankData.add("DC");//receiveModeCode 6
							grpBankData.add("N");//isSameBank 7
							grpBankData.add("NA");//bankcontactName 8
							grpBankData.add("NA");//designation 9
							grpBankData.add("NA");//emailOfficial 10
							grpBankData.add("test@test.com");//emailPersonal 11
							grpBankData.add("");//bankAddress 12
							grpBankData.add("1234567890");//telNo 13
							grpBankData.add("1234567890");//mobile 14
							grpBankData.add("1234567890");//fax 15
							grpBankData.add("Noname");//accountHolder 16
							grpBankData.add("999999919");//routing number 17
							grpBankData.add("1234567890");//accountNo 18
							grpBankData.add("C");//accountType 19
							grpBankData.add("Y");//isActive 20
							grpBankData.add("");//uniqueFieldId1 21
							grpBankData.add("");//uniqueFieldId2 22
							grpBankData.add("");//uniqueFieldId3 23
							grpBankData.add("Y");//isIMPSReady 24
							grpBankData.add("1");//minAccNumberLength 25
							grpBankData.add("50");//maxAccNumberLength 26
							grpBankData.add("");//branchCodeStartChar 27
							grpBankData.add("");//swiftCodeStartChar 28
							grpBankData.add("");//accNoType 29
							
							Logger.log(" read JSONData response bankId :" + bankId +" bankName :"+bankName, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
							
							try
							{					
								result = addTransfastBanksDtls(transBankData); 
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling addTransfastBanksDtls : " , "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
							}
							if(result > 0)
							{
								try
								{
									insResult = addgroupBank(grpBankData); 
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling addgroupBank : " , "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
								}
							}
							
							Logger.log(" updateResult for Id:"+ bankId +"::"+ i +" result :"+result, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
							
							Logger.log("\n updateResult for Id :"+ bankId +"::"+ i +" result :"+result+" groupbank result :"+insResult, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
						}
						
						Logger.log("\n bank list  :"+ bankList +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
						
						if(null != bankList && !"".equals(bankList))
						{
							int inactiveResult		        = -1;
				
							try
							{
								inactiveResult = updateBankListStatus(groupId, recvCountryCode, recvCurrencyCode,bankList);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling updateBankListStatus : " , "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
							}

							Logger.log("\n inactiveResult  :"+ inactiveResult +" groupId :"+groupId+" recvCountryCode:"+recvCountryCode, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
						
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in reading JSONData response :", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
					}
				}
			}
		}
		else
		{
			Logger.log("Check FircoDeamon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO, groupId);
		}
	}
	
	public int addTransfastBanksDtls(ArrayList bankData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		ArrayList isExistBlackListedData	= new ArrayList();
		StringBuffer insQry		        	= new StringBuffer();
		int insertResult		            = -1;

		try
		{
			int result = checkIfBankDataExists(bankData);
			
			if(result != -9)
			{			
				insQry.append(" INSERT INTO	Bank (				");
				insQry.append("		bankMICR,							");  
				insQry.append("		registrationDate,					");  
				insQry.append("		bankcontactName,					");  
				insQry.append("		designation,						");  
				insQry.append("		emailOfficial,						");  
				insQry.append("		emailPersonal,						"); 
				insQry.append("		bankAddress,						");  
				insQry.append("		telNo,								");                      
				insQry.append("		mobile,								"); 
				insQry.append("		fax,								"); 
				insQry.append("		minAccNumberLength,					"); 
				insQry.append("		maxAccNumberLength,					"); 
				insQry.append("		branchCodeStartChar,				"); 
				insQry.append("		swiftCodeStartChar,					"); 
				insQry.append("		accNoType, 							");
				insQry.append("		bankId,								");  
				insQry.append("		bankName,							");  
				insQry.append("		branchName ) VALUES (				");
				
				insQry.append("		 ?," + Constants.currentdatetime + ",?, ?, ?, ?, ?, ?,?,?,?,?,?,?,?,?,?,?)");								     

				params.add((String)bankData.get(2));
				paramTypes.add(0);
				params.add((String)bankData.get(3));
				paramTypes.add(0);
				params.add((String)bankData.get(4));
				paramTypes.add(0);
				params.add((String)bankData.get(5));
				paramTypes.add(0);
				params.add((String)bankData.get(6));
				paramTypes.add(0);
				params.add((String)bankData.get(7));
				paramTypes.add(0);
				params.add((String)bankData.get(8));
				paramTypes.add(0);
				params.add((String)bankData.get(9));
				paramTypes.add(0);
				params.add((String)bankData.get(10));
				paramTypes.add(0);
				params.add((String)bankData.get(11));
				paramTypes.add(0);
				params.add((String)bankData.get(12));
				paramTypes.add(0);
				params.add((String)bankData.get(13));
				paramTypes.add(0);
				params.add((String)bankData.get(14));
				paramTypes.add(0);
				params.add((String)bankData.get(15));
				paramTypes.add(0);
				params.add((String)bankData.get(16));
				paramTypes.add(0);
				params.add((String)bankData.get(17));
				paramTypes.add(0);
				params.add((String)bankData.get(17));
				paramTypes.add(0);
				
				try
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)bankData.get(0));
				
					Logger.log(" addTransfastBanksDtls	insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addTransfastBanksDtls inner ", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
					insertResult = -1;
				}
			}
			else
			{
				
				insQry.append(" UPDATE	Bank  SET		");
				insQry.append("		branchName		= ?,	");  
				insQry.append("		bankMICR		= ?,	");	 
				insQry.append("		bankcontactName	= ?,	"); 
				insQry.append("		designation		= ?,	"); 
				insQry.append("		emailOfficial	= ?,	"); 
				insQry.append("		emailPersonal	= ?,	"); 
				insQry.append("		bankAddress		= ?,	"); 
				insQry.append("		telNo			= ?,	");
				insQry.append("		mobile			= ?,	"); 
				insQry.append("		fax				= ?,	"); 
				insQry.append("		minAccNumberLength	= ?,"); 
				insQry.append("		maxAccNumberLength	= ?,"); 
				insQry.append("		branchCodeStartChar	= ?,"); 
				insQry.append("		swiftCodeStartChar	= ?,"); 
				insQry.append("		accNoType		= ?		"); 
				insQry.append(" WHERE	bankId		= ?		"); 
				
				params.add((String)bankData.get(17));
				paramTypes.add(0);
				params.add((String)bankData.get(2));
				paramTypes.add(0);
				params.add((String)bankData.get(3));
				paramTypes.add(0);
				params.add((String)bankData.get(4));
				paramTypes.add(0);
				params.add((String)bankData.get(5));
				paramTypes.add(0);
				params.add((String)bankData.get(6));
				paramTypes.add(0);
				params.add((String)bankData.get(7));
				paramTypes.add(0);
				params.add((String)bankData.get(8));
				paramTypes.add(0);
				params.add((String)bankData.get(9));
				paramTypes.add(0);
				params.add((String)bankData.get(10));
				paramTypes.add(0);
				params.add((String)bankData.get(11));
				paramTypes.add(0);
				params.add((String)bankData.get(12));
				paramTypes.add(0);
				params.add((String)bankData.get(13));
				paramTypes.add(0);
				params.add((String)bankData.get(14));
				paramTypes.add(0);
				params.add((String)bankData.get(15));
				paramTypes.add(0);
				params.add((String)bankData.get(16));
				paramTypes.add(0);
				try
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)bankData.get(0));
				
					Logger.log(" addTransfastBanksDtls update Qry : " + insQry + "\n params : " + params + "\n updateResult : " + insertResult, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addTransfastBanksDtls inner ", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
					insertResult = -1;
				}
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in addTransfastBanksDtls outer", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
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

	public int checkIfBankDataExists(ArrayList bankData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT bankId FROM Bank WHERE upper(bankId) = upper( ? )");

		params.add((String)bankData.get(16));
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)bankData.get(0));

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
			Logger.log("checkIfBankDataExists selectRecordQry : " + selectRecordQry.toString()+  "\n params : " + params +"\n result:"+ result +"\n recordData : " + recordData.size(), "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIfBankDataExists", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
		}

		return result;
	}

	public String transfastBankIntegration(String groupId,String recvCountryCode) 
	{
		String propApiName = "TransFast_Integrations";

		String apiName	= "TRANSFAST_BANK_INTEGRATION";
		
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
				Logger.log( "4003 Error in TRANSFAST_BANK_INTEGRATION getApiPropDetails()  ", "TransfastBankDaemon.java","TransfastBankDaemon", t, Logger.CRITICAL, api.getGroupId());
			}
			
			Logger.log("Inside propMap not null : " + propMap , "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.DEBUG,groupId);
		
			if(null != propMap && propMap.size() > 0)
			{
				readTimeOut 	  = propMap.get("readTimeOut") == null ? "" : propMap.get("readTimeOut");
				connectionTimeOut = propMap.get("connectionTimeOut") == null ? "" : propMap.get("connectionTimeOut");
			}
			else
			{
				Logger.log("TRANSFAST_BANK_INTEGRATION  Api  properties not found  for userId  :", "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.DEBUG, groupId);
			}
			
			api.setConnectionTimeOut(Integer.parseInt("".equals(connectionTimeOut) ? "5000" : connectionTimeOut));
			api.setReadTimeOut(Integer.parseInt("".equals(readTimeOut) ? "5000" : readTimeOut));

			try 
			{
				authToken = transIntCntrl.getAuthDetails(api.getGroupId(),propApiName);
			} 
			catch (Throwable t)
			{
				Logger.log("Erro while getting authtoken for TRANSFAST_BANK_INTEGRATION :", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL, groupId);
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
			
			Logger.log("TransFast_ExchangeRate getURl() :" + api.getApiUrl()+":", "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.CONF,groupId);

			Logger.log("getIntegrationDetails() :" + api.toString()+":", "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO,groupId);
				
			int insertResult	= -1;
			
			ArrayList<String> catalogReqData = new ArrayList<String>(); 
			
			catalogReqData.add(groupId);//0			
			catalogReqData.add("-7");	//1
			catalogReqData.add("BANK");//2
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
				Logger.log(apiName+ "Error in calling insertTransfastCatalog()", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL, groupId);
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
				Logger.log("Daemon is stopped : " + api.toString() , "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO,groupId);	
			}
			
			Logger.log("res :" + res, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO,groupId);
		}			
		return res;
	}

	public int addgroupBank(ArrayList groupBankData)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		
		try
		{
			int result = checkGroupCountryCurrencyExists((String)groupBankData.get(0), (String)groupBankData.get(1), (String)groupBankData.get(2),(String)groupBankData.get(3));

			if (result != -9)
			{
		
				insQry.append(" INSERT INTO GroupBanks  (				");
				insQry.append("		groupId,								");//1 groupId
				insQry.append("		countryCode,							"); //2 countryCode
				insQry.append("		currencyCode,							");//3 currencyCode
				insQry.append("		bankId,									");//4 bankId 
				insQry.append("		bankCode,								");//5 bankCode
				insQry.append("		bankType,								");//6 bankType
				insQry.append("		isSponserBank,							");//7 isSponserBank
				insQry.append("		receiveModeCode,						");//8 receiveModeCode
				insQry.append("		isSameBank,								");//9 isSameBank
				insQry.append("		bankcontactName,						"); //10 bankcontactName
				insQry.append("		designation,					        ");//11 designation
				insQry.append("		emailOfficial,						    ");//12 emailOfficial
				insQry.append("		emailPersonal,							");//13 emailPersonal
				insQry.append("		bankAddress,							");//14 bankAddress
				insQry.append("		telNo,									");//15 telNo
				insQry.append("		mobile,									");//16 mobile
				insQry.append("		fax,									");//17 fax
				insQry.append("		accountHolder,							");//18 accountHolder
				insQry.append("		routingNumber,							");//19 routingNumber
				insQry.append("		accountNo,								");//20 accountNo
				insQry.append("		accountType,							");//21 accountType
				insQry.append("		isActive,								");//22 isACtive
				insQry.append("		createdBy,								");//23 createdBy        
				insQry.append("		createdDate,							");//24 createdDate
				insQry.append("		uniqueFieldId1,							");//25 uniqueFieldId1
				insQry.append("		uniqueFieldId2,							");//26 uniqueFieldId2
				insQry.append("		uniqueFieldId3,							");//27 uniqueFieldId2
				insQry.append("		isIMPSReady,							");//28 isIMPSReady
				insQry.append("		minAccNumberLength,						");//29 minAccNumberLength
				insQry.append("		maxAccNumberLength,						");//30 maxAccNumberLength
				insQry.append("		branchCodeStartChar,					");//31 branchCodeStartChar
				insQry.append("		swiftCodeStartChar,						");//32 swiftCodeStartChar
				insQry.append("		accNoType,								");//33 accNoType
				insQry.append("		ISSETTLEMENTACCOUNT,					");//34 ISSETTLEMENTACCOUNT
				insQry.append("		LOWBALANCENOTIFICATIONAPPL)				");//35 LOWBALANCENOTIFICATIONAPPL
				insQry.append("	     VALUES ( ?, ?, ? , ?, ?,	?, ?, ?, ?, ?,	?,");
				insQry.append("		?, ?, ?, ?, ?,   ?, ?, ?, ?, ?,   ?, ?, " + Constants.currentdatetime + ",?, ?, ?, ?, ?, ? ,? ,? ,?,'N','N')");

				params.add((String)groupBankData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)groupBankData.get(1));//countryCode
				paramTypes.add(0);
				params.add((String)groupBankData.get(2));//CurrencyCode
				paramTypes.add(0);
				params.add((String)groupBankData.get(3));//bankId
				paramTypes.add(0);
				params.add((String)groupBankData.get(3));//bankCode
				paramTypes.add(0);
				params.add((String)groupBankData.get(4));//bankType
				paramTypes.add(0);
				params.add((String)groupBankData.get(5));//isSponserBank
				paramTypes.add(0);
				params.add((String)groupBankData.get(6));//receiveModeCode
				paramTypes.add(0);
				params.add((String)groupBankData.get(7));//isSameBank
				paramTypes.add(0);
				params.add((String)groupBankData.get(8));//bankcontactName
				paramTypes.add(0);
				params.add((String)groupBankData.get(9));//designation
				paramTypes.add(0);
				params.add((String)groupBankData.get(10));//emailOfficial
				paramTypes.add(0);
				params.add((String)groupBankData.get(11));//emailPersonal
				paramTypes.add(0);
				params.add((String)groupBankData.get(12));//bankAddress
				paramTypes.add(0);
				params.add((String)groupBankData.get(13));//telNo
				paramTypes.add(0);
				params.add((String)groupBankData.get(14));//mobile
				paramTypes.add(0);
				params.add((String)groupBankData.get(15));//fax
				paramTypes.add(0);
				params.add((String)groupBankData.get(16));//accountHolder
				paramTypes.add(0);
				params.add((String)groupBankData.get(17));//routingNumber
				paramTypes.add(0);
				params.add((String)groupBankData.get(18));//accountNo
				paramTypes.add(0);
				params.add((String)groupBankData.get(19));//accountType
				paramTypes.add(0);
				params.add((String)groupBankData.get(20));//21 isActive
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
				paramTypes.add(0);
				params.add((String)groupBankData.get(21));//uniqueFieldId1
				paramTypes.add(0);
				params.add((String)groupBankData.get(22));//uniqueFieldId2
				paramTypes.add(0);
				params.add((String)groupBankData.get(23));//uniqueFieldId3
				paramTypes.add(0);
				params.add((String)groupBankData.get(24));//isIMPSReady
				paramTypes.add(0);
				params.add((String)groupBankData.get(25));//minAccNumberLength
				paramTypes.add(0);
				params.add((String)groupBankData.get(26));//maxAccNumberLength
				paramTypes.add(0);
				params.add((String)groupBankData.get(27));//branchCodeStart
				paramTypes.add(0);
				params.add((String)groupBankData.get(28));//swiftCodeStart
				paramTypes.add(0);
				params.add((String)groupBankData.get(29));//accountType
				paramTypes.add(0);
				
				try 
				{				
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)groupBankData.get(0));
					Logger.log(" addgroupBank	insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult, "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addgroupBank", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL, (String)groupBankData.get(1));
					insertResult = -1;
				}
			}
			else
			{
				insertResult=result;
			}	/*
			else
			{
					insQry.append(" UPDATE	GroupBanks  SET					");
					insQry.append("			bankType					= ? ,		");//4							
					insQry.append("			isSponserBank				= ? ,		");//5
					insQry.append("			receiveModeCode				= ? ,		");//6
					insQry.append("			isSameBank					= ? ,		");//7
					insQry.append("			bankcontactName				= ? ,		");//8
					insQry.append("			designation					= ? ,		");//9
					insQry.append("			emailOfficial				= ? ,		");//10
					insQry.append("			emailPersonal				= ? ,		");//11
					insQry.append("			bankAddress					= ? ,		");//12
					insQry.append("			telNo						= ? ,		");//13
					insQry.append("			mobile						= ? ,		");//14
					insQry.append("			fax							= ? ,		");//15
					insQry.append("			accountHolder				= ? ,		");//16
					insQry.append("			routingNumber				= ? ,		");//17
					insQry.append("			accountNo					= ? ,		");//18
					insQry.append("			accountType					= ? ,		");//19
					insQry.append("			isActive					= ?, 		");//20
					insQry.append("			uniqueFieldId1			    = ?, 		");//21
					insQry.append("			uniqueFieldId2			    = ?, 		");//22
					insQry.append("			uniqueFieldId3			    = ?, 		");//23
					insQry.append("			isIMPSReady				    = ?,		");//24
					insQry.append("			minAccNumberLength			= ?, 		");//25
					insQry.append("			maxAccNumberLength			= ?, 		");//26
					insQry.append("			branchCodeStartChar			= ?,		");//27
					insQry.append("			swiftCodeStartChar			= ?,		");//28
					insQry.append("			accNoType			   		= ?, 		");//29
					insQry.append("			ISSETTLEMENTACCOUNT			= 'N',		");//29
					insQry.append("			LOWBALANCENOTIFICATIONAPPL  = 'N' 		");//29
			
					insQry.append(" WHERE	groupId						= ? 		");//0
					insQry.append(" AND	bankId							= ? 		");//1
					insQry.append(" AND	countryCode						= ? 		");//2

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					params.add((String)groupBankData.get(4));
					paramTypes.add(0);
					params.add((String)groupBankData.get(5));
					paramTypes.add(0);
					params.add((String)groupBankData.get(6));
					paramTypes.add(0);
					params.add((String)groupBankData.get(7));
					paramTypes.add(0);
					params.add((String)groupBankData.get(8));
					paramTypes.add(0);
					params.add((String)groupBankData.get(9));
					paramTypes.add(0);
					params.add((String)groupBankData.get(10));
					paramTypes.add(0);
					params.add((String)groupBankData.get(11));
					paramTypes.add(0);
					params.add((String)groupBankData.get(12));
					paramTypes.add(0);
					params.add((String)groupBankData.get(13));
					paramTypes.add(0);
					params.add((String)groupBankData.get(14));
					paramTypes.add(0);
					params.add((String)groupBankData.get(15));
					paramTypes.add(0);
					params.add((String)groupBankData.get(16));
					paramTypes.add(0);
					params.add((String)groupBankData.get(17));
					paramTypes.add(0);
					params.add((String)groupBankData.get(18));
					paramTypes.add(0);
					params.add((String)groupBankData.get(19));
					paramTypes.add(0);
					params.add((String)groupBankData.get(20));
					paramTypes.add(0);
					params.add((String)groupBankData.get(21));
					paramTypes.add(0);
					params.add((String)groupBankData.get(22));
					paramTypes.add(0);
					params.add((String)groupBankData.get(23));
					paramTypes.add(0);
					params.add((String)groupBankData.get(24));
					paramTypes.add(0);
					params.add((String)groupBankData.get(25));
					paramTypes.add(0);
					params.add((String)groupBankData.get(26));
					paramTypes.add(0);
					params.add((String)groupBankData.get(27));
					paramTypes.add(0);
					params.add((String)groupBankData.get(28));
					paramTypes.add(0);
					params.add((String)groupBankData.get(29));
					paramTypes.add(0);
					params.add((String)groupBankData.get(0));
					paramTypes.add(0);
					params.add((String)groupBankData.get(3));
					paramTypes.add(0);
					params.add((String)groupBankData.get(1));
					paramTypes.add(0);

					try 
					{
						insertResult = repository.executeQuery(insQry, params, paramTypes,(String)groupBankData.get(1));
					}
					catch (Throwable t) 
					{
						Logger.log("Error in addGroup", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL, (String)groupBankData.get(1));
						insertResult = -1;
					}		
			}*/	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addgroupBank", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL, (String)groupBankData.get(1));
			insertResult = -1;
		}

		finally
		{
			insQry       = null;
			params       = null;
			paramTypes   = null;			
		}	

		return insertResult;
	} 

	public int checkGroupCountryCurrencyExists(String groupId, String countryCode, String currencyCode, String bankId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT groupId FROM GroupBanks WHERE upper(groupId) = upper( ? ) and upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? ) and upper(bankId) = upper( ? )  and isActive = 'Y'");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		params.add(bankId);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupBanksExists", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}

		return result;
	}


	public int updateBankListStatus(String groupId, String countryCode, String currencyCode, String bankList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= 1;

		StringBuffer selectRecordQry = new StringBuffer("update  GroupBanks set isActive = 'N' WHERE upper(groupId) = upper( ? ) and upper(countryCode) = upper( ? ) and upper(currencyCode) = upper( ? ) and bankId not in ("+bankList+") ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
		
		try
		{
			//recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);	
			result = repository.executeQuery(selectRecordQry, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkGroupBanksExists", "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL, groupId);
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
			Logger.log("Error in checkDaemonStatus",  "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL, groupId);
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
		TransfastBankDaemon daemon = new TransfastBankDaemon();	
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
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "TransfastBankDaemon.java", "TransfastBankDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TransfastBankDaemon mgDeamon = new TransfastBankDaemon();
					
						mgDeamon.callGetTransfastBanks((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "TransfastBankDaemon.java", "TransfastBankDaemon", t, Logger.CRITICAL);
		}
	}
}
