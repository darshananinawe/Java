package com.api.remitGuru.component.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
 
public class ApiRateFetchForDisbPartners { 
SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	public ApiRateFetchForDisbPartners() {
		repository = new SQLRepository();
	}

	
	public void callApiRateFetchForDisbPartners(String groupId,String userId,String recvCuntCode,String recvCurrCode) {
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		String rateFetchType = "", rateDtls = "",dest_country="",currTo="",processingPartner=""; 


		try {
			daemonResult = checkDaemonStatus(groupId, "RECV_AGENT_API_RATE_FETCH_DAEMON"); 
		} catch (Exception e) {
			Logger.log("daemonResult () >> Exception in checking Daemon Status groupId : " + groupId, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && daemonResult.size() > 0) {
			for (int i = 0; i < daemonResult.size(); i++) {
				String temp[] = (String[]) daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("RECV_AGENT_API_RATE_FETCH_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null, Logger.INFO, groupId);

		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) {

			try {
						ArrayList recvCurrList = new ArrayList();
						ArrayList bulkData = new ArrayList();
						int result	= -1;
						
						try
						{
							recvCurrList = getRecvCurrencyForRate(groupId);
							Logger.log("recvCurrList 2 : " + recvCurrList.size(), "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null, Logger.INFO,groupId);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in recvCurrList()  ", "apiRateFetchForDisbPartners.java","apiRateFetchForDisbPartners", t, Logger.CRITICAL,groupId);
						}

						String recvCurrencyCode = "",interimRecvconvRate="", recvCountryCode = "",cntName=""; 

						if(recvCurrList != null && recvCurrList.size() > 0)
						{
							for(int x=0;x<recvCurrList.size();x++){
							
								String[] temp = (String[])recvCurrList.get(x);
								bulkData = new ArrayList();	 

								recvCountryCode  		= (temp[1] == null ? "" : temp[1]);
								recvCurrencyCode 		= (temp[2] == null ? "" : temp[2]);
 								processingPartner		= (temp[0] == null ? "" : temp[0]);
								
								rateDtls = getProcessingPartnerRateFetchDtls(groupId,processingPartner,recvCurrencyCode,recvCountryCode);

								bulkData.add(rateDtls);					 //0
								bulkData.add("");  					     //1
								bulkData.add("ALN");  					 //2
								bulkData.add(temp[3]);		        	 //3
								bulkData.add(temp[4]);           	 	 //4 sndCrncyCode
								bulkData.add(recvCountryCode);		     //5 recCntryCode
								bulkData.add(recvCurrencyCode);          //6 recCrncyCode
								bulkData.add(processingPartner);         //7
								bulkData.add("API");        	         //8
								
								Logger.log("rateDtls : " + rateDtls, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null, Logger.INFO,groupId);
								try
								{ 
									result = groupCurrencyBulkModifyMaker(bulkData,groupId);
									Logger.log("In groupCurrencyBulkModifyMaker result  :"+result+":  dest_country : "+dest_country, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null, Logger.INFO);
								}
								catch(Throwable t)
								{	
									Logger.log( "4003 Error in groupCurrencyBulkModifyMaker", "apiRateFetchForDisbPartners.java","apiRateFetchForDisbPartners", t, Logger.CRITICAL,groupId);
								}
								try
								{ 
								 
									CalculateAvgRecvCurrRateForProcPartnerDaemon calculateAvgRecvCurrRateForProcPartner = new CalculateAvgRecvCurrRateForProcPartnerDaemon();
									calculateAvgRecvCurrRateForProcPartner.callRateAgentAvgRateDaemon("ALN","-7",recvCountryCode,recvCurrencyCode); 
								
								}
								catch(Throwable t)
								{
									Logger.log("Error in 472 calculateAvgRecvCurrRateForProcPartner", "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", t, Logger.CRITICAL);
								
								}  
							}		
						}
				} catch (Throwable t) {
				Logger.log("4003 Error in calling RECV_AGENT_RATE_FETCH_DAEMON()  ", "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", t, Logger.CRITICAL, groupId);
			}

		} else {
			Logger.log("RECV_AGENT_RATE_FETCH_DAEMON Daemon Status :" + daemonStatus + ": Payment Daemon Active :" + daemonIsActive, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}

public ArrayList getRecvCurrencyForRate(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT    distinct    b.agencyid,             	");//0
		query.append("         a.recvCountryCode,a.recvCurrencyCode ,a.sendCountryCode,a.sendCurrencyCode	");//1,2
		query.append("   FROM                                        	");
		query.append("         GroupCurrencyRate a, AgencyMaster b ,GroupDisbPartIntegrationDtls c     ");
		query.append(" WHERE                                            ");
		query.append("         a.groupId = ? 							");
		query.append("     AND    a.recordStatus = 'A' 					");
		query.append("and a.PROCESSINGPARTNER=c.payoutProcessingPartner ");
		query.append("  and c.apiType='RATE_FETCH_QUERY' ");
		query.append("     AND    a.PROCESSINGPARTNER = b.agencyId  and b.remitType in('BOTH','RECV-RECEIVER') ");
		query.append("     AND b.rateFetchingType in ('API') ");

		params.add(groupId);
		paramTypes.add(0); 

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			 Logger.log("getRecvCurrencyForRate query : " + query + "\n params : " + params + "\n result Data : " + result.size(), "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvCurrencyForRate", "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

public String getProcessingPartnerRateFetchDtls(String groupId, String processingPartner,String currTo,String dest_country)
	{
		
		//processingPartner = strBankId;
		
		Logger.log("getProcessingPartnerRateFetchDtls currTo: " + currTo + "\n processingPartner : " + processingPartner+"GROUPID:-"+groupId, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null, Logger.INFO);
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
			Logger.log(" ******************** getProcessingPartnerList selQry: " + query + "\n params : " + params + "\n result : " + result.size(), "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in 00 getProcessingPartnerList", "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", t, Logger.CRITICAL,groupId);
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

						Logger.log("hashash ..... temp :" + temp, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null,
									Logger.INFO,groupId);
						
						utilityClass 	= temp[0] == null ? "" : temp[0];
						utilityMethod 	= temp[1] == null ? "" : temp[1];
						 

						Logger.log("1111111 utilityClass :" + utilityClass+ " :: utilityMethod :"+utilityMethod, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null,
									Logger.INFO,groupId);
									
						txnDataRequestList.add(groupId); // 0. Groupid
						txnDataRequestList.add(currTo);	 // 1. dest_currency  
						txnDataRequestList.add("USD"); 	// 2. send_currency
						txnDataRequestList.add(dest_country); 	// 3 dest_country
						txnDataRequestList.add(""); 	// 4 
						Logger.log("1111111 utilityClass :" + utilityClass+ " :: utilityMethod :"+utilityMethod, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null,
								Logger.INFO,groupId);
						
						Logger.log("22222 txnDataRequestList :" + txnDataRequestList, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null,
									Logger.INFO,groupId);

						try {
	
							Object callClsObj = Class.forName(utilityClass).newInstance();
	
							Logger.log("callClsObj :" + callClsObj, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null,
									Logger.INFO,groupId);
	
							Method methodObj = callClsObj.getClass().getDeclaredMethod(utilityMethod, ArrayList.class);
	
							Logger.log("methodObj :" + methodObj, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null,
									Logger.INFO,groupId);
	
							alMthdResp = (ArrayList<String>) methodObj.invoke(callClsObj, txnDataRequestList);
	
							Logger.log("alMthdResp :" + alMthdResp, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null,
									Logger.INFO,groupId);
							
							//alMthdResp = getRatesKori(txnDataRequestList);
									
						}
						catch (ClassNotFoundException e1) {
							Logger.log("In ClassNotFoundException Exception :" + e1, "apiRateFetchForDisbPartners.java",
									"apiRateFetchForDisbPartners", e1, Logger.CRITICAL,groupId);
						} catch (NoSuchMethodException e1) {
							Logger.log("In NoSuchMethodException Exception :" + e1, "apiRateFetchForDisbPartners.java",
									"apiRateFetchForDisbPartners", e1, Logger.CRITICAL,groupId);
						} catch (SecurityException e1) {
							Logger.log("In SecurityException Exception :" + e1, "apiRateFetchForDisbPartners.java",
									"apiRateFetchForDisbPartners", e1, Logger.CRITICAL,groupId);
						} catch (IllegalAccessException e1) {
							Logger.log("In IllegalAccessException Exception :" + e1, "apiRateFetchForDisbPartners.java",
									"apiRateFetchForDisbPartners", e1, Logger.CRITICAL,groupId);
						} catch (IllegalArgumentException e1) {
							Logger.log("In IllegalArgumentException Exception :" + e1, "apiRateFetchForDisbPartners.java",
									"apiRateFetchForDisbPartners", e1, Logger.CRITICAL,groupId);
						} catch (InvocationTargetException e1) {
							Logger.log("In InvocationTargetException Exception :" + e1, "apiRateFetchForDisbPartners.java",
									"apiRateFetchForDisbPartners", e1, Logger.CRITICAL,groupId);
						} catch (InstantiationException e1) {
							Logger.log("In InstantiationException Exception :" + e1, "apiRateFetchForDisbPartners.java",
									"apiRateFetchForDisbPartners", e1, Logger.CRITICAL,groupId);
						}
						catch(Exception t)
						{
							Logger.log("Error in 11 ", "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", t, Logger.CRITICAL,groupId);
						}
					} 
					catch(Throwable t)
					{
						Logger.log("Error in 11 getProcessingPartnerList", "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", t, Logger.CRITICAL,groupId);
					}

				if(alMthdResp != null && alMthdResp.size() > 0)
				{
					rate = alMthdResp.get(2) == null ? "" : alMthdResp.get(2).toString() ;
				}
		}
		return rate;
	}	

public int checkRateExist(ArrayList bulkData)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer query              = new StringBuffer();
	ArrayList result                = new ArrayList();	
	int resResult = -1;
	
	try
	{
		query.append(" SELECT * FROM GroupInterimRate WHERE groupId = ? and processingPartner = ? and countryCode = ? and currencyCode = ? and	recordStatus='A' ");
		
		params.add((String)bulkData.get(2));//grpId
		paramTypes.add(0);
		params.add((String)bulkData.get(7));//processingPartner
		paramTypes.add(0);
		params.add((String)bulkData.get(5));//recCountryCode
		paramTypes.add(0);
		params.add((String)bulkData.get(6));//recCurrCode
		paramTypes.add(0);
	
		result = repository.getRepositoryItems(query, params, paramTypes,(String)bulkData.get(2));
		  Logger.log("checkRateExist query : " + query + "\n params : " + params + "\n result Data : " + result.size(), "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null, Logger.INFO);

		if(null != result && result.size() >0)
		{
			resResult = -9;
		}
		 Logger.log("checkRateExist query : " + query + "\n params : " + params + "\n result Data : " + resResult, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null, Logger.INFO);
	}
	catch(Throwable t)
	{			 
		Logger.log("Error in getRangeStatus", "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", t, Logger.CRITICAL,(String)bulkData.get(2));
	}
	finally
	{
		params     = null;
		paramTypes = null;
		query = null;
	}

	return resResult;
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

		try
		{
			 
				updQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();				 
				int rateExistResult = checkRateExist(bulkData);
				String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)bulkData.get(2));
				
				if(rateExistResult == -9){

				updQry.append(" UPDATE GroupInterimRate			");
				updQry.append("	SET	currencyRate	= ?,		");
				updQry.append("		rateSource		= ?,		");
 				updQry.append("		 updatedBy		 = ?,			");
				updQry.append("		updatedDate = " + currentdatetime + "		");
				updQry.append("		,	recordStatus = 'A'		");
				updQry.append(" WHERE							");
				updQry.append("		groupId = ?					");
				updQry.append("		and processingPartner = ?	");
				updQry.append("		and countryCode = ?			");
				updQry.append("		and currencyCode = ?		");
 				
				params.add((String)bulkData.get(0));//newConvRate
				paramTypes.add(0);
				
				params.add((String)bulkData.get(8));//rateSource
				paramTypes.add(0);	
				//params.add((String)bulkData.get(1));//userId
				//paramTypes.add(0);
				params.add((String)bulkData.get(1));//userId
				paramTypes.add(0);
				params.add((String)bulkData.get(2));//grpId
				paramTypes.add(0);
				params.add((String)bulkData.get(7));//processingPartner
				paramTypes.add(0);
				params.add((String)bulkData.get(5));//recCountryCode
				paramTypes.add(0);
				params.add((String)bulkData.get(6));//recCurrCode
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
					insQry.append("		      recordStatus					");//10
					insQry.append("			  )	values						");
					insQry.append("		    (								");
					insQry.append("		      ?,					");//0 
					insQry.append("		      ?,					");//1 
					insQry.append("		      ?,					");//2 
					insQry.append("		      ?,					");//3 
					insQry.append("		      ?,					");//4 
					insQry.append("		      ?,					");//5 
 					
					insQry.append("		     (case when (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and	recordStatus='A') is not null then (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and	recordStatus='A') else '"+((String)bulkData.get(1))+"' end ),					");//6
					
					insQry.append("		     (case when (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and	recordStatus='A') is not null then (SELECT createdDate FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and	recordStatus='A') else "+currentdatetime+" end ),					");//7
					
 					
					insQry.append("		     (case when (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and	recordStatus='A') is not null then (?) else '' end ),					");//8
 					
					insQry.append("		     (case when (SELECT createdBy FROM GroupInterimRate WHERE groupId = '" + ((String)bulkData.get(2)) + "' and processingPartner = '" + (String)bulkData.get(7) + "' and countryCode = '" + (String)bulkData.get(5) + "' and currencyCode = '" + (String)bulkData.get(6) + "' and	recordStatus='A') is not null then (" + currentdatetime + ") else '' end ),					");//9
 					insQry.append("		      'A'					");//10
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
					params.add((String)bulkData.get(1));//userId
					paramTypes.add(0);
					 
					
					quries.add(insQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
			 
			
			try 
			{
				Logger.log("groupCurrencyBulkModifyMaker : " + quries + " Params : " + paramsList, "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", null, Logger.INFO,groupId);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in groupCurrencyBulkModifyMaker", "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", t, Logger.CRITICAL,groupId);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in groupCurrencyBulkModifyMaker", "apiRateFetchForDisbPartners.java", "apiRateFetchForDisbPartners", t, Logger.CRITICAL,groupId);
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

	
		
		public static void main(String[] args) {
			ApiRateFetchForDisbPartners daemon = new ApiRateFetchForDisbPartners();
			daemon.callApiRateFetchForDisbPartners("ALN","SYSTEM","","");
		}

		public void processDaemon() {
			String daemon = "0";

			SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
			java.util.Date currdt = new java.util.Date();

			String datetime = bartDateFormat.format(currdt);
		}
 

}
