package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.dao.SQLRepository;



public class AlfaNowDealValueDateDeamon {

	SQLRepository repository;
	String logName="AlfaNowDealValueDateDeamon";
	RGUtil rgUtil = new RGUtil();
	
	public AlfaNowDealValueDateDeamon() {
		repository = new SQLRepository();
	}

	public static String setDynamicDecimalValue(String inputValue,int decimalPlaces)
	{
		String decimalLimit = "0";
		String outputVal = "";

		if(decimalPlaces == 1)
			 decimalLimit = "0.0";
		else if(decimalPlaces == 2)
			 decimalLimit = "0.00";
		else if(decimalPlaces == 3)
			 decimalLimit = "0.000";
		else if(decimalPlaces == 4)
			 decimalLimit = "0.0000";
		else if(decimalPlaces == 5)
			 decimalLimit = "0.00000";
		else if(decimalPlaces == 6)
			 decimalLimit = "0.000000";
		else if(decimalPlaces == 7)
			 decimalLimit = "0.0000000";
		else if(decimalPlaces == 8)
			 decimalLimit = "0.00000000";
		DecimalFormat decimalFormat = new DecimalFormat(decimalLimit);
		try {
			outputVal = decimalFormat.format(Double.parseDouble(inputValue));
		}catch (Exception e) {
			// TODO: handle exception
		}
		return outputVal;
	} 
	public ArrayList getDealRecord(String groupId) {
		ArrayList dealResult = new ArrayList();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer selQry = new StringBuffer();

		selQry.append(" SELECT				");	
		selQry.append("		COUNTRYCODE,	"); //0
		selQry.append("		CURRENCYCODE,	"); //1
		selQry.append("		sellingCurrencyCode, "); //2
		selQry.append("		DATEDIFF(DAY,GETDATE(), dealDateFrom) as datediff,	"); //3
		selQry.append("		agencyId,		"); //4
		selQry.append("		dealId,			"); //5
		selQry.append("		dealAmount,		"); //6
		selQry.append("		dealType,		"); //7
		selQry.append("		dealRate,		"); //8
		selQry.append("		dealDateFrom	"); //9
		selQry.append(" FROM GroupBankDealDetails WHERE dealType= 'DEAL'	AND amountUtilizationFlag = 'P'	 AND recordStatus = 'A'	"); 
		//selQry.append(" AND  DATEDIFF(DAY,GETDATE(), dealDateFrom) = 0		AND groupId = ?						"); 
		selQry.append(" AND groupId = ?	 ORDER BY dealId		"); 
	 
		params.add(groupId);
		paramTypes.add(0);
		
		try {
			dealResult = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getDealRecord", logName+".java", logName, t, Logger.CRITICAL, groupId);
		} finally {
			selQry = null;
			params = null;
			paramTypes = null;
		}

		return dealResult;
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
			Logger.log("Error in checkDaemonStatus", logName+".java", logName, t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}
	
		public void updateDealData(String groupId) {
			
		ArrayList daemonResult = new ArrayList();
		ArrayList dealResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try {
			daemonResult = checkDaemonStatus(groupId, "ALN_DEAL_BALANCE_VALUE_DATE");
		} catch (Exception e) {
			Logger.log("ALN_VALUE_DATE_DAEMON () >> Exception in checking Daemon Status groupId : " + groupId, logName+".java", logName, e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && daemonResult.size() > 0) {
			for (int i = 0; i < daemonResult.size(); i++) {
				String temp[] = (String[]) daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("ALN_VALUE_DATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, logName+".java", logName, null, Logger.INFO, groupId);

		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) {
		try
		{
			dealResult = getDealRecord(groupId);
			
			if (dealResult != null && dealResult.size() > 0) {
				for (int i = 0; i < dealResult.size(); i++) {
					String temp[] = (String[]) dealResult.get(i);
					
					String countryCode= "", currCode = "",userId="-7",LoginId="-7",sellCurrencyCode = "", dateDiff = "",agencyId="",dealId="",bankId = "",dealAmount="",dealType="",dealRate="", dealCallFrom = "Daemon";
					
					countryCode			= temp[0];
					currCode			= temp[1];
					sellCurrencyCode	= temp[2]==null?"":temp[2];
					dateDiff			= temp[3];
					agencyId			= temp[4];
					dealId				= temp[5];
					dealAmount			= temp[6];
					dealType			= temp[7];
					dealRate			= temp[8];

					int updateDealDataRecord = updateDealDataRecord( groupId,  agencyId,  userId, LoginId, dealId,  bankId,  dealAmount,  dealType,  dealRate, dealCallFrom,logName);
					Logger.log("updateDealDataRecord 2 : " + updateDealDataRecord, logName+".java", logName, null, Logger.INFO,groupId);
				}
			}
			
			
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in updateDealDataRecord()  ", logName+".java",logName, t, Logger.CRITICAL,groupId);
		}
		}
	}
		
	public synchronized int updateDealDataRecord(String groupId, String agencyId, String userId,String LoginId,String dealId, String bankId, String dealAmount, String dealType, String dealRate, String dealCallFrom, String logName2)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String> quereis		= new ArrayList<String>();
		ArrayList<String[]> result		= new ArrayList<String[]>();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry1            = new StringBuffer();
		StringBuffer updQry2            = new StringBuffer();
		StringBuffer updQry3            = new StringBuffer();
		StringBuffer updQry4            = new StringBuffer();
		StringBuffer insQry				= new StringBuffer();
		int updateResult 				= -1;
		int updateResult2 				= -1;
		StringBuffer selQry				= new StringBuffer();
		double recvBalance = 0.0;
		String countryCode= "", currCode = "", sellCurrencyCode = "", dateDiff = "";
		boolean updateBalance = true;

		try
		{
			/**** START: Code to get Deal country , currency codes ***/
			selQry.append(" SELECT COUNTRYCODE, CURRENCYCODE, sellingCurrencyCode, ");
			selQry.append(" DATEDIFF(DAY,GETDATE(), dealDateFrom) as datediff   ");
			selQry.append(" FROM GroupBankDealDetails WHERE DEALID= ?  "); 
		 
			params.add(dealId);
			paramTypes.add(0);

			try{
				result = repository.getRepositoryItems(selQry,params, paramTypes, groupId);			
				Logger.log("\n 219 getDetails selQry: " + selQry + "\n result : " + result.size()+"\nparams:"+params , logName2+".java", logName2, null, Logger.INFO);

				if(result != null	&& result.size()> 0 )
				{
					String [] temp = (String[])result.get(0);
					countryCode			= temp[0];
					currCode			= temp[1];
					sellCurrencyCode	= temp[2]==null?"":temp[2];
					dateDiff			= temp[3]; 
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Exception in  ", logName2+".java", logName2, t, Logger.CRITICAL);
			}
			finally
			{
				selQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
			}


			if ("DEAL".equals(dealType) && Integer.parseInt(""+dateDiff) > 0)
				updateBalance = false;

			Logger.log("\n 245 updateBalance: " + updateBalance  , logName2+".java", logName2, null, Logger.INFO);
			
			/**** END : Code to get Deal country , currency codes ***/

			selQry.append(" SELECT prefundBalance,	");
			selQry.append("  usdbalance,	");
			selQry.append("  recvBalance,	");
			selQry.append("  sellingCurrencyCode	");
			selQry.append("	FROM					");
			selQry.append(" GroupBankDealBalance WHERE  groupId  = ? AND  agencyId = ? AND countryCode = ? AND currencyCode = ? "); //AND  sellingCurrencyCode  = ?  "); //AND  bankId = ?   ");
			//selQry.append(" GroupBankDealBalance WHERE  groupId  = ? AND  agencyId = ? AND countryCode = ? AND currencyCode = ? and (sellingCurrencyCode='' or sellingCurrencyCode is null) "); //AND  sellingCurrencyCode  = ?  "); //AND  bankId = ?   ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(agencyId);
			paramTypes.add(0);
			//params.add(bankId);
			//paramTypes.add(0);

			params.add(countryCode);
			paramTypes.add(0);
			params.add(currCode);
			paramTypes.add(0);
			//params.add(sellCurrencyCode);
			//paramTypes.add(0);
			
			result		= new ArrayList<String[]>();

			try{
				result = repository.getRepositoryItems(selQry,params, paramTypes, groupId);			
				Logger.log("\n 275 getDetails selQry: " + selQry + "\n params : " +  params + "\n result : " + result.size() , logName2+".java", logName2, null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Exception in  ", logName2+".java", logName2, t, Logger.CRITICAL);
			}
			
			updQry1            = new StringBuffer();

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			updQry1.append(" UPDATE GroupBankDealDetails SET			");
			updQry1.append("		recordStatus = 'A' , 				");
			
			if(updateBalance)
				updQry1.append("		amountUtilizationFlag = 'C' , 	");

			updQry1.append("		updatedBy = '" + userId + "' ,		");
			updQry1.append("		updatedDate = GETDATE()  ,			");
			updQry1.append("		authorizedBy = '" + LoginId + "',	");
			updQry1.append("		authorizationDate = GETDATE() ,		");
			updQry1.append("		isActive = 'Y'  					");
			updQry1.append(" WHERE agencyId = ?							");
			//updQry1.append("	AND	recordStatus in ('U','A')  			"); // for daemon A and deal authorize U
			if(!"Daemon".equalsIgnoreCase(dealCallFrom)) {
				updQry1.append("	AND	recordStatus = 'U'  			"); // for daemon A and deal authorize U
			}
			updQry1.append("	AND	dealId =?							");

			params.add(agencyId);
			paramTypes.add(0);
			params.add(dealId);
			paramTypes.add(0);

			//quereis.add(updQry1.toString());
			//paramsList.add(params);
			//paramTypesList.add(paramTypes);
			
			try{
				updateResult2 = repository.executeQuery(updQry1, params, paramTypes, groupId);			
				Logger.log("\n 313 getDetails updQry1: " + updQry1 + "\n params : " +  params + "\n result : " + result.size() + " updateResult2: " + updateResult2 , logName2+".java", logName2, null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Exception in updateResult2  ", logName2+".java", logName2, t, Logger.CRITICAL);
			}
			
			String  currentRecordSellCurrencyCode="",commonPrefundBalance="";
			if(result != null	&& result.size()> 0 )
			{
						String [] tempC = (String[])result.get(0);
						
						currentRecordSellCurrencyCode	= tempC[3]==null?"":tempC[3];
						commonPrefundBalance	= tempC[0]==null?"":tempC[0];
						
			} 

			if(updateResult2 > 0) {	//AC-1944
				
			if(updateBalance)
			{
				if(result != null && result.size() > 0)
				{
					String  sellingCurrencyCodeOld="",prefundBalanceOld="",usdbalanceOld="",recvBalanceOld="";
					
					ArrayList resultDeal		= new ArrayList<String[]>();
					
					if ("DEAL".equals(dealType) && !"".equals(sellCurrencyCode)){
					
						selQry		= new StringBuffer();
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						selQry.append(" SELECT prefundBalance,	");
						selQry.append("  usdbalance,	");
						selQry.append("  recvBalance,	");
						selQry.append("  sellingCurrencyCode	");
						selQry.append("	FROM					");
						selQry.append(" GroupBankDealBalance WHERE  groupId  = ? AND  agencyId = ? AND countryCode = ? AND currencyCode = ?  and sellingCurrencyCode = ? "); //AND  sellingCurrencyCode  = ?  "); //AND  bankId = ?   ");
						
						params.add(groupId);
						paramTypes.add(0);
						params.add(agencyId);
						paramTypes.add(0);
						//params.add(bankId);
						//paramTypes.add(0);

						params.add(countryCode);
						paramTypes.add(0);
						params.add(currCode);
						paramTypes.add(0);
						params.add(sellCurrencyCode);
						paramTypes.add(0);

						try{
							resultDeal = repository.getRepositoryItems(selQry,params, paramTypes, groupId);			
							Logger.log("\n 258 getDetails  dealselQry: " + selQry + "\n params : " +  params + "\n resultDeal : " + resultDeal.size() , logName2+".java", logName2, null, Logger.INFO);
							
							if(resultDeal.size()>0)    /// deal Case  
							{
								String [] tempNew = (String[])resultDeal.get(0);
								
								 prefundBalanceOld 		= tempNew[0]==null?"":tempNew[0];
								 usdbalanceOld			= tempNew[1]==null?"":tempNew[1];
								 recvBalanceOld			= tempNew[2]==null?"":tempNew[2];
								 sellingCurrencyCodeOld	= tempNew[3]==null?"":tempNew[3];
							}
						}
						catch (Throwable t) 
						{
							Logger.log("Exception in checking deal curr : ", logName2+".java", logName2, t, Logger.CRITICAL);
						}
					}
					
					
					
					if("PRE_FUNDING".equals(dealType)){  /// prefunding case
					
						updQry1            = new StringBuffer();
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						
						updQry1.append(" UPDATE GroupBankDealBalance SET					");
						//updQry1.append("  sellingCurrencyCode = ? ,					");
						
						//params.add(sellCurrencyCode);
						//paramTypes.add(0);

						if("PRE_FUNDING".equals(dealType))
						{
							updQry1.append("		prefundBalance = prefundBalance +  ? 				");
							
							params.add(dealAmount);
							paramTypes.add(0);
						}
						else if ("DEAL".equals(dealType))
						{
							updQry1.append("		prefundBalance = prefundBalance -  ?, 				");
							updQry1.append("		USDBalance = USDBalance +  ? ,						");
							updQry1.append("		recvBalance = recvBalance +  (? * ?) ,						");
							//updQry1.append("		weightedAvgRate_RecvCur =  ((weightedAvgRate_RecvCur*USDBalance) +(? * ? )) / (USDBalance + ?)		");
							updQry1.append("		weightedAvgRate_RecvCur =  cast( ( cast(( cast(weightedAvgRate_RecvCur  as numeric(22,8)) * cast(USDBalance  as numeric(22,8)) ) as numeric(22,8)) 	");
							updQry1.append("										 	+ cast((cast( ? as numeric(22,8)) * cast( ? as numeric(22,8)) ) as numeric(22,8))                				");
							updQry1.append("										 )                                                                                                					");
							updQry1.append("										 / cast( (cast(USDBalance as numeric(22,8)) + cast( ? as numeric(22,8)))  as numeric(22,8))							");
							updQry1.append("									as numeric(22,8))																										");


							params.add(Double.parseDouble(""+dealAmount));
							paramTypes.add(4);
							params.add(Double.parseDouble(""+dealAmount));
							paramTypes.add(4);
							params.add(Double.parseDouble(""+dealAmount));
							paramTypes.add(4);
							params.add(Double.parseDouble(""+dealRate));
							paramTypes.add(4);

							params.add(Double.parseDouble(""+dealAmount));
							paramTypes.add(4);
							params.add(Double.parseDouble(""+dealRate));
							paramTypes.add(4);
							params.add(Double.parseDouble(""+dealAmount));
							paramTypes.add(4);
						}
						else
							updQry1.append("		prefundBalance = prefundBalance						");

						//updQry1.append("		updatedBy = '" + userId + "' ,		");
						//updQry1.append("		updatedDate = GETDATE()  ,			");
						//updQry1.append("		authorizedBy = '" + LoginId + "' ,		");
						//updQry1.append("		authorizationDate = GETDATE()  ,			");
						//updQry1.append("		isActive = 'Y'  				");
						updQry1.append(" WHERE groupId = ? 		");
						updQry1.append("	AND	agencyId = ?  				");
						//updQry1.append("	AND	bankId = ? 				");

						updQry1.append("	AND COUNTRYCODE = ?			");
						updQry1.append("	AND CURRENCYCODE = ?			");
						//updQry1.append("	AND  sellingCurrencyCode  = ?   ");
						 
						
						params.add(groupId);
						paramTypes.add(0);
						params.add(agencyId);
						paramTypes.add(0);
						//params.add(bankId);
						//paramTypes.add(0);

						params.add(countryCode);
						paramTypes.add(0);
						params.add(currCode);
						paramTypes.add(0);
						//params.add(sellCurrencyCode);
						//paramTypes.add(0);
				
						Logger.log("\n 452  updQry1: " + updQry1 + "\n params : " +  params  , logName2+".java", logName2, null, Logger.INFO);
						
						quereis.add(updQry1.toString());
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
					else /// deal Casesss
					{
							
							
							if(resultDeal.size()>0 && ( sellCurrencyCode.equalsIgnoreCase(sellingCurrencyCodeOld)) )    /// deal Case  check old and new new selling curency same updating
							{
								
								updQry1            = new StringBuffer();
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();
								
								
								updQry1.append(" UPDATE GroupBankDealBalance SET					");
								//updQry1.append("  sellingCurrencyCode = ? ,					");
								
								//params.add(sellCurrencyCode);
								//paramTypes.add(0);

								if("PRE_FUNDING".equals(dealType))
								{
									updQry1.append("		prefundBalance = prefundBalance +  ? 				");
									
									params.add(dealAmount);
									paramTypes.add(0);
								}
								else if ("DEAL".equals(dealType))
								{
									//updQry1.append("		prefundBalance = prefundBalance -  ?, 				");
									//updQry1.append("		USDBalance = USDBalance +  ? ,						");
									//updQry1.append("		recvBalance = recvBalance +  (? * ?) ,						");
									//updQry1.append("		weightedAvgRate_RecvCur =  ((weightedAvgRate_RecvCur*USDBalance) +(? * ? )) / (USDBalance + ?)		");
									updQry1.append("		USDBalance =  (cast( USDBalance + ? as numeric(22,8)) ) ,				");
									updQry1.append("		recvBalance = (cast( recvBalance  +  ( ?  *  ? ) as numeric(22,8)) ) ,	");
									//updQry1.append("		weightedAvgRate_RecvCur =  ( cast( ((weightedAvgRate_RecvCur * USDBalance )  + ( ? * ? ) ) / ( USDBalance  +  ? ) as numeric(22,8))  ) "); 
									
									//params.add(Double.parseDouble(""+dealAmount));
									//paramTypes.add(4);
									params.add(Double.parseDouble(""+dealAmount));
									paramTypes.add(4);
									params.add(Double.parseDouble(""+dealAmount));
									paramTypes.add(4);
									params.add(Double.parseDouble(""+dealRate));
									paramTypes.add(4);
									
									if(!"ALN".equalsIgnoreCase(groupId)) {
										
									updQry1.append("		weightedAvgRate_RecvCur =  cast( ( cast(( cast(weightedAvgRate_RecvCur  as numeric(22,8)) * cast(USDBalance  as numeric(22,8)) ) as numeric(22,8)) 	");
									updQry1.append("										 	+ cast((cast( ? as numeric(22,8)) * cast( ? as numeric(22,8)) ) as numeric(22,8))                				");
									updQry1.append("										 )                                                                                                					");
									updQry1.append("										 / cast( (cast(USDBalance as numeric(22,8)) + cast( ? as numeric(22,8)))  as numeric(22,8))							");
									updQry1.append("									as numeric(22,8))							");
									
									params.add(Double.parseDouble(""+dealAmount));
									paramTypes.add(4);
									params.add(Double.parseDouble(""+dealRate));
									paramTypes.add(4);
									params.add(Double.parseDouble(""+dealAmount));
									paramTypes.add(4);
									
									}else {
										//ZOHO-446 -AC-1315 :: formula change :: [weightedAvgRate = recvBalance /USDBalance ] 
										//as weightedAvgRate was not getting matched on postion dashboard. we only calculate Avg when new deal is added 
										//but  recvBalance & USDBalance gets updated many times.
										
										updQry1.append("		 weightedAvgRate_RecvCur =  cast(							");
										updQry1.append("						  ( cast(( cast( recvBalance as numeric(22,8))  +  ( cast( ? as numeric(22,8)) *  cast( ? as numeric(22,8)) ) ) as numeric(22,8))  ) 	");
										updQry1.append("						/ ( cast( ( cast( USDBalance as numeric(22,8)) + cast( ? as numeric(22,8)) ) as numeric(22,8)) )											");
										updQry1.append("						as numeric(22,8)) 							");
										
										params.add(Double.parseDouble(""+dealAmount));
										paramTypes.add(4);
										params.add(Double.parseDouble(""+dealRate));
										paramTypes.add(4);
										params.add(Double.parseDouble(""+dealAmount));
										paramTypes.add(4);
										
									}
								}
								else
									updQry1.append("		prefundBalance = prefundBalance						");

								//updQry1.append("		updatedBy = '" + userId + "' ,		");
								//updQry1.append("		updatedDate = GETDATE()  ,			");
								//updQry1.append("		authorizedBy = '" + LoginId + "' ,		");
								//updQry1.append("		authorizationDate = GETDATE()  ,			");
								//updQry1.append("		isActive = 'Y'  				");
								updQry1.append(" WHERE groupId = ? 		");
								updQry1.append("	AND	agencyId = ?  				");
								//updQry1.append("	AND	bankId = ? 				");

								updQry1.append("	AND COUNTRYCODE = ?			");
								updQry1.append("	AND CURRENCYCODE = ?			");
								updQry1.append("	AND  sellingCurrencyCode  = ?   ");
								 
								
								params.add(groupId);
								paramTypes.add(0);
								params.add(agencyId);
								paramTypes.add(0);
								//params.add(bankId);
								//paramTypes.add(0);

								params.add(countryCode);
								paramTypes.add(0);
								params.add(currCode);
								paramTypes.add(0);
								params.add(sellCurrencyCode);
								paramTypes.add(0);
						
								Logger.log("\n 537  updQry1: " + updQry1 + "\n params : " +  params  , logName2+".java", logName2, null, Logger.INFO);
								quereis.add(updQry1.toString());
								paramsList.add(params);
								paramTypesList.add(paramTypes);
													
					
								selQry		= new StringBuffer();
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();
								
								
								selQry.append(" update GroupBankDealBalance set  	");
								selQry.append("  prefundBalance= prefundBalance - ?   	");
								selQry.append("  WHERE  groupId  = ? AND  agencyId = ? AND countryCode = ? AND currencyCode = ? "); // updating prefundBalance for same agent for multiple currency
								
								params.add(Double.parseDouble(""+dealAmount));
								paramTypes.add(4);
							
								params.add(groupId);
								paramTypes.add(0);
								params.add(agencyId);
								paramTypes.add(0);
								
								params.add(countryCode);
								paramTypes.add(0);
								params.add(currCode);
								paramTypes.add(0);
								
								Logger.log("\n 565  updQry1: " + selQry + "\n params : " +  params  , logName2+".java", logName2, null, Logger.INFO);
								quereis.add(selQry.toString());
								paramsList.add(params);
								paramTypesList.add(paramTypes);
									
							}
							else{
								
								
								if("".equalsIgnoreCase(sellingCurrencyCodeOld) ) {  //selling 
								
									Logger.log("Insert into  else deal GroupBankDealBalance", logName2+".java", logName2, null, Logger.INFO, groupId);
					
									selQry		= new StringBuffer();
									params		= new ArrayList<Object>();
									paramTypes	= new ArrayList<Integer>();

									selQry.append(" SELECT top 1 weightedAvgRate1_RecvCur	");
									selQry.append("	FROM					");
									selQry.append(" GroupBankDealBalance WHERE  groupId  = ? AND  CURRENCYCODE = ? and sellingCurrencyCode = ? ORDER BY weightedAvgRate1_RecvCur DESC"); //AND  sellingCurrencyCode  = ?  "); //AND  bankId = ?   ");
									
									params.add(groupId);
									paramTypes.add(0);			
									//params.add(countryCode);
									//paramTypes.add(0);
									params.add(currCode);
									paramTypes.add(0);
									params.add(sellCurrencyCode);
									paramTypes.add(0);
									
									String weightedAvgRate1_RecvCur = "0";
									ArrayList<String[]> result1		= new ArrayList<String[]>();

									if ("DEAL".equals(dealType))
										weightedAvgRate1_RecvCur = dealRate;

									try{
										result1 = repository.getRepositoryItems(selQry,params, paramTypes, groupId);			
										Logger.log("getDetails selQry: " + selQry + "\n params : " +  params + "\n result1 : " + result1.size()  + " weightedAvgRate1_RecvCur : " + weightedAvgRate1_RecvCur, logName2+".java", logName2, null, Logger.INFO);

										if(result1 != null	&& result1.size()> 0 )
										{
											String [] temp = (String[])result1.get(0);
										
											weightedAvgRate1_RecvCur	= (""+Double.parseDouble("" + temp[0])).equals("0.0") ? weightedAvgRate1_RecvCur : temp[0];
										}
									}
									catch (Throwable t) 
									{
										Logger.log("Exception in  ", logName2+".java", logName2, t, Logger.CRITICAL);
									}


									Logger.log("\n 614 weightedAvgRate1_RecvCur :  " + weightedAvgRate1_RecvCur+"\n sellCurrencyCode:"+sellCurrencyCode , logName2+".java", logName2, null, Logger.INFO);


									insQry				= new StringBuffer();
									params		= new ArrayList<Object>();
									paramTypes	= new ArrayList<Integer>();

									insQry.append(" INSERT INTO GroupBankDealBalance(		");  
									insQry.append("	groupId            	,			");//0			
									insQry.append("	agencyId           	,			");//1			
									//insQry.append("	bankId             	,		");//2			
									insQry.append("	weightedAvgRate_RecvCur	,		");//3			
									insQry.append("	weightedAvgRate1_RecvCur	,	");//3			
									insQry.append("	USDBalance           	,		");//4			
									insQry.append("	prefundBalance,          		");//5
									insQry.append("	recvBalance,           			");//9	
									insQry.append("	countryCode,           			");//6
									insQry.append("	currencyCode,           		");//7
									insQry.append("	sellingCurrencyCode           	");//8
									
									insQry.append("		) VALUES (				");
									insQry.append("		? , 					");	//groupId		
									insQry.append("		? , 					");	//agencyId		
									//insQry.append("		? , 					");			
									insQry.append("		cast( ? as numeric(22,8)) , 					");	//weightedAvgRate_RecvCur		
									insQry.append("		? , 					");	//weightedAvgRate1_RecvCur		
									insQry.append("		? , 					");	//USDBalance		
									insQry.append("		?,	 					");	//prefundBalance		
									insQry.append("		?,	 					");	//countryCode		
									insQry.append("		?,	 					");	//currencyCode		
									insQry.append("		?,	 					");	//sellingCurrencyCode	
									insQry.append("		?	 					");	//recvBalance		
									insQry.append("		) 						"); 

									params.add(groupId);//
									paramTypes.add(0);
									params.add(agencyId);//
									paramTypes.add(0);
									//params.add(bankId);
									//paramTypes.add(0);			

									if("PRE_FUNDING".equals(dealType))
									{
										params.add("0");
										paramTypes.add(0);
										//params.add(weightedAvgRate1_RecvCur);
										params.add( setDynamicDecimalValue(weightedAvgRate1_RecvCur,8)	);
										paramTypes.add(0);
										params.add("0");
										paramTypes.add(0);
										params.add(dealAmount);
										paramTypes.add(0);
										params.add("0"); //recvBalance
										paramTypes.add(0);
									}
									else if ("DEAL".equals(dealType))
									{
										params.add(dealRate);
										paramTypes.add(0);
										params.add( setDynamicDecimalValue(weightedAvgRate1_RecvCur,8)	);  //calculate weighted average if any other agent is already added
										paramTypes.add(0);
										params.add(dealAmount);
										paramTypes.add(0);
										//params.add(""+( Double.parseDouble(commonPrefundBalance) - Double.parseDouble(""+dealAmount)));  //minus from previos or new GBP and new pak curecy insert
										
										double totalprefundBalance = ( Double.parseDouble(commonPrefundBalance) - Double.parseDouble(""+dealAmount));
										Logger.log("\n 680 totalprefundBalance :"+totalprefundBalance+":", "dealAuthorizeCheckerAction.jsp", "sdkDeal", null, Logger.INFO,"ALN");
										params.add(setDynamicDecimalValue(""+totalprefundBalance ,8));  //minus from previos or new GBP and new pak curecy insert
										paramTypes.add(0);
										
										params.add(setDynamicDecimalValue(""+(Double.parseDouble(""+dealRate) * Double.parseDouble(""+dealAmount)),8)); //recvBalance
										paramTypes.add(0);
									}
									else
									{
										params.add("0");
										paramTypes.add(0);
										params.add(setDynamicDecimalValue(weightedAvgRate1_RecvCur,8));
										paramTypes.add(0);		
										params.add("0");
										paramTypes.add(0);	
										params.add(dealAmount);
										paramTypes.add(0);
										params.add("0"); //recvBalance
										paramTypes.add(0);
									}	
									
									params.add(countryCode); //countryCode
									paramTypes.add(0);
									params.add(currCode); //currencyCode
									paramTypes.add(0);
									params.add(sellCurrencyCode); //sellingCurrencyCode
									paramTypes.add(0);
									
									Logger.log("\n 716  insQry: " + insQry + "\n params : " +  params  , logName2+".java", logName2, null, Logger.INFO);
									quereis.add(insQry.toString());
									paramsList.add(params);
									paramTypesList.add(paramTypes);
									
									if ("DEAL".equals(dealType)){
					
										selQry		= new StringBuffer();
										params		= new ArrayList<Object>();
										paramTypes	= new ArrayList<Integer>();
										
										
										selQry.append(" update GroupBankDealBalance set  	");
										selQry.append("  prefundBalance= ?   	");
										selQry.append("  WHERE  groupId  = ? AND  agencyId = ? AND countryCode = ? AND currencyCode = ? "); // updating prefundBalance for same agent for multiple currency
										
										params.add(setDynamicDecimalValue(""+( Double.parseDouble(commonPrefundBalance) - Double.parseDouble(""+dealAmount)),8));  //updating prefundBalance for same agent for multiple currency
										paramTypes.add(0);
										
										params.add(groupId);
										paramTypes.add(0);
										params.add(agencyId);
										paramTypes.add(0);
										
										params.add(countryCode);
										paramTypes.add(0);
										params.add(currCode);
										paramTypes.add(0);
										
										Logger.log("\n 740  selQry: " + selQry + "\n params : " +  params  , logName2+".java", logName2, null, Logger.INFO);
										quereis.add(selQry.toString());
										paramsList.add(params);
										paramTypesList.add(paramTypes);
									}
										


									updQry1            = new StringBuffer();
									params		= new ArrayList<Object>();
									paramTypes	= new ArrayList<Integer>();
									
									updQry1.append(" UPDATE GroupBankDealBalance SET					");	
									updQry1.append("		weightedAvgRate1_RecvCur = " );
									updQry1.append("		Case when weightedAvgRate1_RecvCur = '0' then ?  ");
									updQry1.append("		else  ((isnull(?,0) * sum_usdbalance ) +(? * ? )) / (sum_usdbalance + ?)	end	");
									updQry1.append("	From	(select a.groupid ,  (sum(a.usdbalance) - ? ) as sum_usdbalance,  count(*) as recordCount	");
									
									updQry1.append(" from GroupBankDealBalance a ,agencymaster b where a.groupId=b.groupId and a.agencyId=b.agencyId and b.isActive='Y' AND a.groupId  = ? AND a.currencyCode = ? and  a.sellingCurrencyCode = ?  group by a.groupid ) as A, GroupBankDealBalance gb  ");
									updQry1.append(" WHERE a.groupId = ? 		and a.groupId=gb.groupId ");
									
									updQry1.append("	AND gb.groupId  =  ?  and gb.currencyCode = ? and gb.sellingCurrencyCode = ?  "); // dout in can we update this according to sellingCurrencyCode
					
									params.add(Double.parseDouble(""+dealRate));
									paramTypes.add(4);
									params.add(setDynamicDecimalValue(weightedAvgRate1_RecvCur,8));
									paramTypes.add(0);	
									params.add(Double.parseDouble(""+dealAmount));
									paramTypes.add(4);
									params.add(Double.parseDouble(""+dealRate));
									paramTypes.add(4);
									params.add(Double.parseDouble(""+dealAmount));
									paramTypes.add(4);
									
									params.add(Double.parseDouble(""+dealAmount));
									paramTypes.add(4);

									params.add(groupId);
									paramTypes.add(0);

									//params.add(countryCode);
									//paramTypes.add(0);
									params.add(currCode);
									paramTypes.add(0);
									params.add(sellCurrencyCode);
									paramTypes.add(0);

									params.add(groupId);
									paramTypes.add(0);
									params.add(groupId);
									paramTypes.add(0);
									//params.add(countryCode);
									//paramTypes.add(0);
									params.add(currCode);
									paramTypes.add(0);
									params.add(sellCurrencyCode);
									paramTypes.add(0);
									
									Logger.log("\n 798 Update updQry1 : " + updQry1 + " params : " + params, logName2+".java", logName2, null, Logger.INFO, groupId);	

									quereis.add(updQry1.toString());
									paramsList.add(params);
									paramTypesList.add(paramTypes);
									
									
									if ("DEAL".equals(dealType)){
					
										selQry		= new StringBuffer();
										params		= new ArrayList<Object>();
										paramTypes	= new ArrayList<Integer>();
										
										
										selQry.append(" delete 	");
										selQry.append("	FROM					");
										selQry.append(" GroupBankDealBalance WHERE  groupId  = ? AND  agencyId = ? AND countryCode = ? AND currencyCode = ?  and (sellingCurrencyCode='' or sellingCurrencyCode is null) "); //AND  sellingCurrencyCode  = ?  "); //AND  bankId = ?   ");
										
										params.add(groupId);
										paramTypes.add(0);
										params.add(agencyId);
										paramTypes.add(0);
										
										params.add(countryCode);
										paramTypes.add(0);
										params.add(currCode);
										paramTypes.add(0);
										
										quereis.add(selQry.toString());
										paramsList.add(params);
										paramTypesList.add(paramTypes);
									}
													
								}
								
							}
					}
					

					if ("DEAL".equals(dealType))
					{
						//update weightedaverage rate accross agents
						updQry1            = new StringBuffer();
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						updQry1.append(" UPDATE GroupBankDealBalance SET					");	
						updQry1.append("		weightedAvgRate1_RecvCur = " );
						updQry1.append("		Case when weightedAvgRate1_RecvCur = '0' then ?  ");
						updQry1.append("		else  ((isnull(weightedAvgRate1_RecvCur,0) * sum_usdbalance ) +(? * ? )) / (sum_usdbalance + ?)	end	");
						updQry1.append("	From	(select a.groupid ,  (sum(a.usdbalance) - ? ) as sum_usdbalance,  count(*) as recordCount	");
						
						updQry1.append(" from GroupBankDealBalance a,agencymaster b where a.groupId=b.groupId and a.agencyId=b.agencyId and b.isActive='Y' AND a.groupId  = ? AND a.currencyCode = ? and a.sellingCurrencyCode = ? group by a.groupid) as A, ");
						updQry1.append("	GroupBankDealBalance gb  ");
						updQry1.append(" WHERE a.groupId = ? 		and a.groupId=gb.groupId ");
						
						updQry1.append("	AND gb.groupId  =  ?  and gb.currencyCode = ? and gb.sellingCurrencyCode = ? ");
			
						params.add(Double.parseDouble(""+dealRate));
						paramTypes.add(4);
						params.add(Double.parseDouble(""+dealAmount));
						paramTypes.add(4);
						params.add(Double.parseDouble(""+dealRate));
						paramTypes.add(4);
						params.add(Double.parseDouble(""+dealAmount));
						paramTypes.add(4);
						
						params.add(Double.parseDouble(""+dealAmount));
						paramTypes.add(4);

						params.add(groupId);
						paramTypes.add(0);
							
						//params.add(countryCode);
						//paramTypes.add(0);
						params.add(currCode);
						paramTypes.add(0);
						params.add(sellCurrencyCode);
						paramTypes.add(0);
						
						params.add(groupId);
						paramTypes.add(0);
						params.add(groupId);
						paramTypes.add(0);
						//params.add(countryCode);
						//paramTypes.add(0);
						params.add(currCode);
						paramTypes.add(0);
						params.add(sellCurrencyCode);
						paramTypes.add(0);
						
						Logger.log("\n 884 Update updQry1 : " + updQry1 + " params : " + params, logName2+".java", logName2, null, Logger.INFO, groupId);	

						quereis.add(updQry1.toString());
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
				}
				else //first time entry if prefund
				{
					Logger.log("\n 893 Insert into dd GroupBankDealBalance", logName2+".java", logName2, null, Logger.INFO, groupId);
					
					selQry		= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					selQry.append(" SELECT top 1 weightedAvgRate1_RecvCur	");
					selQry.append("	FROM					");
					selQry.append(" GroupBankDealBalance WHERE  groupId  = ? AND   COUNTRYCODE = ? AND CURRENCYCODE = ? ORDER BY weightedAvgRate1_RecvCur DESC"); //AND  sellingCurrencyCode  = ?  "); //AND  bankId = ?   ");
					
					params.add(groupId);
					paramTypes.add(0);			
					params.add(countryCode);
					paramTypes.add(0);
					params.add(currCode);
					paramTypes.add(0);
					
					String weightedAvgRate1_RecvCur = "0";
					ArrayList<String[]> result1		= new ArrayList<String[]>();

					if ("DEAL".equals(dealType))
						weightedAvgRate1_RecvCur = dealRate;

					try{
						result1 = repository.getRepositoryItems(selQry,params, paramTypes, groupId);			
						Logger.log("\n 918 getDetails selQry: " + selQry + "\n params : " +  params + "\n result1 : " + result1.size()  + " weightedAvgRate1_RecvCur : " + weightedAvgRate1_RecvCur, logName2+".java", logName2, null, Logger.INFO);

						if(result1 != null	&& result1.size()> 0 )
						{
							String [] temp = (String[])result1.get(0);
						
							weightedAvgRate1_RecvCur	= (""+Double.parseDouble("" + temp[0])).equals("0.0") ? weightedAvgRate1_RecvCur : temp[0];
						}
					}
					catch (Throwable t) 
					{
						Logger.log("Exception in  ", logName2+".java", logName2, t, Logger.CRITICAL);
					}


					Logger.log("\n 933 weightedAvgRate1_RecvCur :  " + weightedAvgRate1_RecvCur , logName2+".java", logName2, null, Logger.INFO);


					insQry				= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					insQry.append(" INSERT INTO GroupBankDealBalance(		");  
					insQry.append("	groupId            	,			");//0			
					insQry.append("	agencyId           	,			");//1			
					//insQry.append("	bankId             	,		");//2			
					insQry.append("	weightedAvgRate_RecvCur	,		");//3			
					insQry.append("	weightedAvgRate1_RecvCur	,	");//3			
					insQry.append("	USDBalance           	,		");//4			
					insQry.append("	prefundBalance,          		");//5
					insQry.append("	recvBalance,           			");//9	
					insQry.append("	countryCode,           			");//6
					insQry.append("	currencyCode,           		");//7
					insQry.append("	sellingCurrencyCode           	");//8
					
					insQry.append("		) VALUES (				");
					insQry.append("		? , 					");	//groupId		
					insQry.append("		? , 					");	//agencyId		
					//insQry.append("		? , 					");			
					insQry.append("		cast( ? as numeric(22,8)) , 					");	//weightedAvgRate_RecvCur		
					insQry.append("		? , 					");	//weightedAvgRate1_RecvCur		
					insQry.append("		? , 					");	//USDBalance		
					insQry.append("		?,	 					");	//prefundBalance		
					insQry.append("		?,	 					");	//countryCode		
					insQry.append("		?,	 					");	//currencyCode		
					insQry.append("		?,	 					");	//sellingCurrencyCode	
					insQry.append("		?	 					");	//recvBalance		
					insQry.append("		) 						"); 

					params.add(groupId);//
					paramTypes.add(0);
					params.add(agencyId);//
					paramTypes.add(0);
					//params.add(bankId);
					//paramTypes.add(0);			

					if("PRE_FUNDING".equals(dealType))
					{
						params.add("0");
						paramTypes.add(0);
						params.add(setDynamicDecimalValue(weightedAvgRate1_RecvCur,8));
						paramTypes.add(0);
						params.add("0");
						paramTypes.add(0);
						params.add(dealAmount);
						paramTypes.add(0);
						params.add("0"); //recvBalance
						paramTypes.add(0);
					}
					else if ("DEAL".equals(dealType))
					{
						params.add(dealRate);
						paramTypes.add(0);
						params.add(setDynamicDecimalValue(weightedAvgRate1_RecvCur,8));  //calculate weighted average if any other agent is already added
						paramTypes.add(0);
						params.add(dealAmount);
						paramTypes.add(0);
						params.add(setDynamicDecimalValue(""+(0 - Double.parseDouble(""+dealAmount)),8));
						paramTypes.add(0);
						params.add(setDynamicDecimalValue(""+(Double.parseDouble(""+dealRate) * Double.parseDouble(""+dealAmount)),8)); //recvBalance
						paramTypes.add(0);
					}
					else
					{
						params.add("0");
						paramTypes.add(0);
						params.add(setDynamicDecimalValue(weightedAvgRate1_RecvCur,8));
						paramTypes.add(0);		
						params.add("0");
						paramTypes.add(0);	
						params.add(dealAmount);
						paramTypes.add(0);
						params.add("0"); //recvBalance
						paramTypes.add(0);
					}	
					
					params.add(countryCode); //countryCode
					paramTypes.add(0);
					params.add(currCode); //currencyCode
					paramTypes.add(0);
					params.add(sellCurrencyCode); //sellingCurrencyCode
					paramTypes.add(0);
					
					Logger.log("\n 1031  insQry: " + insQry + "\n params : " +  params  , logName2+".java", logName2, null, Logger.INFO);
					quereis.add(insQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					updQry1            = new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					updQry1.append(" UPDATE GroupBankDealBalance SET					");	
					updQry1.append("		weightedAvgRate1_RecvCur = sum_usdbalance " );  // changes by sandeepk
					updQry1.append("	From	(select a.groupid ,  ( Sum(a.recvbalance) / Sum(a.usdbalance) ) as sum_usdbalance,  count(*) as recordCount	"); //changes by sandeepk
					//updQry1.append(" from GroupBankDealBalance a,agencymaster b where a.groupId=b.groupId and a.agencyId=b.agencyId and b.isActive='Y' and	a.groupId  = ? AND a.currencyCode = ? and a.sellingCurrencyCode = ? group by a.groupid having  Sum(a.recvbalance)>0 and Sum(a.usdbalance)>0) as A, "); //-- this line
					updQry1.append(" from GroupBankDealBalance a,agencymaster b where a.groupId=b.groupId and a.agencyId=b.agencyId and b.isActive='Y' and	a.groupId  = ? AND a.currencyCode = ? and a.sellingCurrencyCode = ? group by a.groupid having  (Sum(a.recvbalance) > 0 or Sum(a.recvbalance)< 0 ) and (Sum(a.usdbalance) > 0 or Sum(a.usdbalance)< 0)) as A, "); //-- this line
					updQry1.append("	GroupBankDealBalance gb  ");
					updQry1.append(" WHERE a.groupId = ? 		and a.groupId=gb.groupId ");
					
					updQry1.append("	AND gb.groupId  =  ?  and gb.currencyCode = ? and gb.sellingCurrencyCode = ? ");
		
					params.add(groupId);
					paramTypes.add(0);
						
					//params.add(countryCode);
					//paramTypes.add(0);
					params.add(currCode);
					paramTypes.add(0);
					params.add(sellCurrencyCode);
					paramTypes.add(0);
					
					params.add(groupId);
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);
					//params.add(countryCode);
					//paramTypes.add(0);
					params.add(currCode);
					paramTypes.add(0);
					params.add(sellCurrencyCode);
					paramTypes.add(0);
					
					Logger.log("\n 1065  updQry1: " + updQry1 + "\n params : " +  params  , logName2+".java", logName2, null, Logger.INFO);
					quereis.add(updQry1.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
				}

			if("DEAL".equals(dealType))
			{
				ArrayList alResult = new ArrayList();
				alResult = updateGroupRateAgentAndBranchRate(groupId, userId, sellCurrencyCode);
				
				for(int x=0;x<alResult.size();x++) {
					
					ArrayList queresNew = new ArrayList();
					queresNew = (ArrayList) alResult.get(x);
					
					quereis.add((String)queresNew.get(0));
					paramsList.add((ArrayList) queresNew.get(1));
					paramTypesList.add((ArrayList) queresNew.get(2));
				}
				
			}
				
		}
		else
			Logger.log("\n 1085 Future Value date for deal Id "+ dealId + " dateDiff : " + dateDiff, logName2+".java", logName2, null, Logger.INFO, groupId);
			


			updateResult = repository.executeBatch(quereis,  paramsList, paramTypesList, groupId);
			Logger.log("\n 1090 updateCheckerTable: \n"+quereis.toString()+"\n paramsList : " + paramsList + "\n updateResult:"+updateResult, logName2+".java", logName2, null, Logger.INFO, groupId);
			
			if(updateResult > 0 && "DEAL".equals(dealType) ){
							
				String  mailContent="", eventName=""; 
				eventName = "ALN_DEAL_AGENT_RATE_UPDATE";
				mailContent = "ALN_DEAL_AGENT_RATE_UPDATE";
			
				try{
					EventHandler eh = new EventHandler();
					eh.setGroupId(groupId);
					eh.setUserId(agencyId);
					eh.setEventName(eventName);
					eh.setSubject("Urgent Alert - Rate Change Notification for "+sellCurrencyCode);
					eh.setMailBody(mailContent.toString());
					eh.raiseEvent();
				}
				catch(Throwable t)
				{
					Logger.log("error in sent mail:"+t, logName2+".java", logName2, t, Logger.CRITICAL);
				}
			}
		 }
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateCheckerTable", logName2+".java", logName2, t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			params      = null;
			paramTypes  = null;	
			updQry1     = null;
			updQry2     = null;
			updQry3     = null;
			updQry4     = null;
		}
		return updateResult;
	}

	public ArrayList updateGroupRateAgentAndBranchRate(String groupId,String userId,String sellCurrencyCode)
	{
		//ArrayList<String> quereis		= new ArrayList<String>();
		ArrayList quereis		= new ArrayList();
		ArrayList result		= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		
		StringBuffer updQry1            = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();		

		String weightAvgSkipPart = EnvProperties.getValue("ALN_WEIGHTED_AVG_RATE_CALCULATION_SKIP_PARTNER", groupId) == null ? "" : EnvProperties.getValue("ALN_WEIGHTED_AVG_RATE_CALCULATION_SKIP_PARTNER", groupId);

		updQry1.append(" UPDATE GroupCurrencyRate SET					");	
		
		updQry1.append("		authorizedBy = '" + userId + "',		");
		updQry1.append("		authorizedDate = GETDATE() ,			");
		
		updQry1.append("		interimRecvconvRate = a1.sum_value,		");			
		
		updQry1.append("		conversionRate= case when flatPercFlag = 'F' then cast(( (a1.sum_value - totalspread) * isnull(interimSendconvRate, 0) )as numeric(22,8) )		");//added by sandeep
		updQry1.append("			else																													"); //added by sandeep
		updQry1.append("	 	cast((a1.sum_value - (a1.sum_value * totalspread) ) * isnull(interimSendconvRate, 0)as numeric(22,8) ) end									"); //added by sandeep 0.6=0.006
		//updQry1.append(" FROM   (SELECT cast( Sum(a.recvbalance) / Sum(a.usdbalance) as numeric(22,8) ) AS sum_value,  ");
		updQry1.append(" FROM   (SELECT cast((Cast(Sum(a.recvbalance)AS DECIMAL(22, 8)) / Cast(Sum(a.usdbalance)AS DECIMAL(22, 8)))AS DECIMAL(22, 8)) AS sum_value,  ");
		
		updQry1.append("		a.sellingCurrencyCode,	");
		updQry1.append("		 b.receivemodecode		");
		updQry1.append("	 FROM   groupbankdealbalance a,				");
		updQry1.append("			agentrecvmode b,AGENCYMASTER c		");
		updQry1.append(" WHERE  a.groupid = b.groupid	");
		updQry1.append("  AND a.agencyid = b.agencyid	");
		updQry1.append("  AND a.groupid = c.groupid		");
		updQry1.append("  AND a.agencyid = c.agencyid	");
		updQry1.append("    AND b.isactive = 'Y'		");
		updQry1.append("    AND b.recordStatus = 'A'	");
		updQry1.append("    AND c.isactive = 'Y'		");
		updQry1.append("    AND a.groupid = ?			");	
		updQry1.append("    AND a.sellingCurrencyCode = ?	");
		updQry1.append("    AND a.sellingCurrencyCode = b.currencyCode	");
		
		if(!"".equals(weightAvgSkipPart))
		{
			updQry1.append("	AND a.agencyId not in ("+weightAvgSkipPart+")						");
		}

		updQry1.append(" GROUP  BY a.weightedavgrate1_recvcur,	");
		updQry1.append("       a.sellingCurrencyCode,					");
		updQry1.append("       b.receivemodecode			");
		//updQry1.append("      having  Sum(a.recvbalance)>0 and Sum(a.usdbalance)>0 ) a1			");
		updQry1.append("      having  (Sum(a.recvbalance) > 0 or Sum(a.recvbalance)< 0 ) and (Sum(a.usdbalance) > 0 or Sum(a.usdbalance)< 0) ) a1			");
		updQry1.append(" WHERE  a1.sellingCurrencyCode = groupcurrencyrate.recvcurrencycode	");
		updQry1.append("  AND a1.receivemodecode = groupcurrencyrate.recvmode		");
		updQry1.append("  AND groupcurrencyrate.groupid = ?							");
		updQry1.append("  AND groupcurrencyrate.PROCESSINGPARTNER in (select agencyid from agencymaster where FUNDING_TYPE ='DEAL_AGENT')		");
		

		params.add(groupId);
		paramTypes.add(0);
		//params.add(countryCode);
		params.add(sellCurrencyCode);
		paramTypes.add(0);		
		
		/*if(!"".equals(weightAvgSkipPart))
		{		
			params.add(weightAvgSkipPart);
			paramTypes.add(0);
		}*/
		
		params.add(groupId);
		paramTypes.add(0);
		
		//Logger.log("Update updQry1 : " + updQry1 + " params : " + params, logName+".java", logName, null, Logger.INFO, groupId);	

		quereis.add(updQry1.toString());
		quereis.add(params);
		quereis.add(paramTypes);	
		
		result.add(quereis);
		
		updQry1     = new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();	
		
		updQry1.append("  UPDATE 														");
		updQry1.append("    AgentCurrencyRate                                           ");
		updQry1.append("  SET                                                           ");
		//updQry1.append("    conversionRate = a1.conversionRate                          ");
		//updQry1.append("    conversionRate = (a1.interimRecvconvRate - totalspread) * isnull(a1.interimSendconvRate,0)             ");
		
		updQry1.append("		authorizedBy = '" + userId + "',		");
		updQry1.append("		authorizedDate = GETDATE() ,			");
		
		updQry1.append("		conversionRate= ( case when flatPercFlag = 'F' then cast(( (a1.interimRecvconvRate - totalspread) * isnull(a1.interimSendconvRate, 0) )as numeric(22,8) )		");//added by sandeep
		updQry1.append("			else																																"); //added by sandeep
		updQry1.append("	 	cast((a1.interimRecvconvRate - (a1.interimRecvconvRate * totalspread) ) * isnull(a1.interimSendconvRate, 0)as numeric(22,8) ) end )							"); //added by sandeep
		
		updQry1.append("  FROM                                                          ");
		updQry1.append("    (                                                           ");
		updQry1.append("      SELECT                                                    ");
		updQry1.append("        c.conversionRate ,                                      ");
		updQry1.append("        a.countrycode,                                          ");
		updQry1.append("        a.sellingCurrencyCode,                                         ");
		updQry1.append("        b.receivemodecode ,                                     ");
		updQry1.append("  	  c.SLABID ,c.interimRecvconvRate,c.interimSendconvRate     ");
		updQry1.append("      FROM                                                      ");
		updQry1.append("        groupbankdealbalance a,                                 ");
		updQry1.append("        agentrecvmode b ,                                       ");
		updQry1.append("  	  GroupCurrencyRate c,AGENCYMASTER d                       ");
		updQry1.append("      WHERE                                                     ");
		updQry1.append("        a.groupid = b.groupid                                   ");
		updQry1.append("      AND a.agencyid = b.agencyid        	    				");
		updQry1.append("      AND a.agencyid = d.agencyid        	    				");
		updQry1.append("      AND a.groupid = d.groupid        	    				");
		updQry1.append("  	  AND cast(a.agencyid as varchar) = c.PROCESSINGPARTNER     ");
		updQry1.append("  	  AND b.countryCode = c.recvCountryCode                     ");
		updQry1.append("  	  AND b.currencyCode = c.recvCurrencyCode                   "); //currencyCode
		updQry1.append("  	  and b.receivemodecode = c.RECVMODE                        ");
		updQry1.append("        AND b.isactive = 'Y'                                    ");
		updQry1.append("    	AND b.recordStatus = 'A'								");
		updQry1.append("        AND d.isactive = 'Y'                                    ");
		updQry1.append("        AND a.groupid = ?                                  		 ");
		//updQry1.append("        AND a.countrycode = ?	                                ");
		updQry1.append("        AND a.sellingCurrencyCode = ?			                ");
		updQry1.append("        AND c.recvCurrencyCode = ?			                ");
		updQry1.append("    ) a1                                                        ");
		updQry1.append("  WHERE                                                         ");
		//updQry1.append("    a1.countrycode = ? 		                                      ");
		updQry1.append("    a1.sellingCurrencyCode = ?		                                ");
		updQry1.append("    and a1.SLABID = AgentCurrencyRate.SLABID                    ");
		updQry1.append("    AND a1.receivemodecode = AgentCurrencyRate.recvmode         ");
		updQry1.append("    AND AgentCurrencyRate.groupid = ?	                       ");
		updQry1.append("    AND AgentCurrencyRate.PROCESSINGPARTNER in (                ");
		updQry1.append("      select                                                    ");
		updQry1.append("        agencyid                                                ");
		updQry1.append("      from                                                      ");
		updQry1.append("        agencymaster                                            ");
		updQry1.append("      where                                                     ");
		updQry1.append("        FUNDING_TYPE = 'DEAL_AGENT'                             ");
		updQry1.append("    )                                                           ");
		
		params.add(groupId);
		paramTypes.add(0);
		//params.add(countryCode);
		params.add(sellCurrencyCode);
		paramTypes.add(0); 
		params.add(sellCurrencyCode);
		paramTypes.add(0); 
		params.add(sellCurrencyCode);
		paramTypes.add(0); 
		params.add(groupId);
		paramTypes.add(0);
		
		//Logger.log("Update updQry2 : " + updQry1 + " params : " + params, logName+".java", logName, null, Logger.INFO, groupId);	

		//quereis.add(updQry1.toString());
		//paramsList.add(params);
		//paramTypesList.add(paramTypes);	
		quereis		= new ArrayList();
		quereis.add(updQry1.toString());
		quereis.add(params);
		quereis.add(paramTypes);	
		
		result.add(quereis);

		updQry1     = new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();	
		
		
		updQry1.append(" UPDATE 															");
		updQry1.append("   BRANCHCURRENCYRATE                                               ");
		updQry1.append(" SET                                                                ");
		//updQry1.append("   conversionRate = a1.conversionRate                               ");
		//updQry1.append("    conversionRate = (a1.interimRecvconvRate - totalspread) * isnull(a1.interimSendconvRate,0)             ");
		
		updQry1.append("		authorizedBy = '" + userId + "',		");
		updQry1.append("		authorizedDate = GETDATE() ,			");
		
		updQry1.append("		conversionRate= case when flatPercFlag = 'F' then cast(( (a1.interimRecvconvRate - totalspread) * isnull(a1.interimSendconvRate, 0) )	as numeric(22,8) )	");//added by sandeep
		updQry1.append("			else																													"); //added by sandeep
		updQry1.append("	 	cast((a1.interimRecvconvRate - (a1.interimRecvconvRate * totalspread) ) * isnull(a1.interimSendconvRate, 0)as numeric(22,8) ) end								"); //added by sandeep
		
		updQry1.append(" FROM                                                               ");
		updQry1.append("   (                                                                ");
		updQry1.append("     SELECT                                                         ");
		updQry1.append("       d.conversionRate ,                                           ");
		updQry1.append("       a.countrycode,                                               ");
		updQry1.append("       a.sellingCurrencyCode,                                              ");
		updQry1.append("       b.receiveModeCode ,                			                          ");
		updQry1.append(" 	  d.SLABID ,c.interimRecvconvRate, c.interimSendconvRate	    ");
		updQry1.append("     FROM                                                           ");
		updQry1.append("       groupbankdealbalance a,                                      ");
		updQry1.append("       agentrecvmode b ,                                            ");
		updQry1.append(" 	  GroupCurrencyRate c,                                          ");
		updQry1.append(" 	  AgentCurrencyRate d,AGENCYMASTER e                                           ");
		updQry1.append("     WHERE                                                          ");
		updQry1.append("       a.groupid = b.groupid                                        ");
		updQry1.append("       AND a.agencyid  = b.agencyId                                 ");
		updQry1.append(" 	  AND cast(a.agencyid as varchar) = c.PROCESSINGPARTNER         ");
		updQry1.append("       AND a.agencyid  = e.agencyId                                 ");
		updQry1.append(" 	  AND  a.groupid  = e.groupid        							");
		updQry1.append(" 	  AND b.countryCode = c.recvCountryCode                         ");
		updQry1.append(" 	  AND b.currencyCode = c.recvCurrencyCode                       ");
		updQry1.append(" 	  AND c.RECVMODE = d.RECVMODE                                   ");
		updQry1.append(" 	  AND b.receiveModeCode = d.RECVMODE                            ");
		updQry1.append(" 	  and c.SLABID = d.SLABID                                       ");
		updQry1.append(" 	  and c.groupId = d.GROUPID                                     ");
		updQry1.append(" 	  and b.receiveModeCode = c.RECVMODE                            ");
		updQry1.append("       AND b.isactive = 'Y'                                         ");
		updQry1.append("    AND b.recordStatus = 'A'										");
		updQry1.append("       AND e.isactive = 'Y'                                         ");
		updQry1.append("       AND a.groupid = ?                                       		 ");
		//updQry1.append("       AND a.countrycode = ?	                                     ");
		updQry1.append("       AND a.sellingCurrencyCode = ?                                  ");
		updQry1.append("       AND c.recvCurrencyCode = ?                                  ");
		updQry1.append("   ) a1                                                             ");
		updQry1.append(" WHERE                                                              ");
		//updQry1.append("   a1.countrycode = ?	                                            ");
		updQry1.append("     a1.sellingCurrencyCode = ?                                     ");
		updQry1.append("   and a1.SLABID = BRANCHCURRENCYRATE.SLABID                        ");
		updQry1.append("   AND a1.receiveModeCode = BRANCHCURRENCYRATE.recvmode             ");
		updQry1.append("   AND BRANCHCURRENCYRATE.groupid = ?	                            ");
		updQry1.append("   AND BRANCHCURRENCYRATE.PROCESSINGPARTNER in (                    ");
		updQry1.append("     select                                                         ");
		updQry1.append("       agencyid                                                     ");
		updQry1.append("     from                                                           ");
		updQry1.append("       agencymaster                                                 ");
		updQry1.append("     where                                                          ");
		updQry1.append("       FUNDING_TYPE = 'DEAL_AGENT'                                  ");
		updQry1.append("   )                                                                ");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(sellCurrencyCode);
		paramTypes.add(0); 
		params.add(sellCurrencyCode);
		paramTypes.add(0); 
		params.add(sellCurrencyCode);
		paramTypes.add(0); 
		params.add(groupId);
		paramTypes.add(0);
		
		//Logger.log("Update updQry3 : " + updQry1 + " params : " + params, logName+".java", logName, null, Logger.INFO, groupId);	

		quereis		= new ArrayList();
		quereis.add(updQry1.toString());
		quereis.add(params);
		quereis.add(paramTypes);	
		
		result.add(quereis);
		return result ;
	}

	public static void main(String[] args) {
		AlfaNowDealValueDateDeamon daemon = new AlfaNowDealValueDateDeamon();
		daemon.updateDealData("ALN");
	}

	public void processDaemon() {
		String daemon = "0";

		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();

		String datetime = bartDateFormat.format(currdt);
	}

}
