package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.SQLRepositoryController;

public class FircosoftIndiaContinuityWrite {
	
	public static void main(String[] args) {

	}

	SQLRepositoryController repository = null;
	public FircosoftIndiaContinuityWrite () {
		repository = new SQLRepositoryController();
	}
	
	public HashMap<String, String> sendToFircosoftIndia_KYC(String groupId, String rgtnList, String sendType)
	{
		HashMap<String, String> rgtnKycStatusMap = new HashMap<String, String>();
		
		ArrayList rgtnKycList = new ArrayList();
		
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try
		{
			daemonResult = checkDaemonStatus(groupId, "FIRECOINDIA_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("executePostIftForNeftDaemon() >> Exception in checking Daemon Status groupId : "+groupId, "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", e, Logger.CRITICAL, groupId);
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

		Logger.log("Fierco India Daemon() >> Status " + daemonStatus + " Firco Daemon Active " + daemonIsActive, "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", null, Logger.INFO, groupId);

		if(daemonStatus.equals("1") && daemonIsActive.equals("Y"))
		{
			try
			{
				rgtnKycList = getRgtnListForKYC(groupId, rgtnList,sendType);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getTransactionDtl for groupId :"+groupId+":", "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", t, Logger.CRITICAL, groupId);
			}
			
			if(null != rgtnKycList && rgtnKycList.size() > 0)
			{
				Integrations intgCntrl = new Integrations();
				try
				{
					for(int i=0; i<rgtnKycList.size(); i++)
					{
						String temp[] = (String[])rgtnKycList.get(i);
						
						String rgtn = "", statusCode = "", userId = "";
						String apiResponse = "", apiStatus = "", toStatusCode = "";
						
						rgtn		 	= temp[1] == null ? "" : temp[1];
						statusCode 		= temp[2] == null ? "" : temp[2];
						userId	 		= temp[31] == null ? "" : temp[31];
						
						rgtnKycStatusMap.put(rgtn, statusCode);
						
						Logger.log("Started send to FircoSoftIndia_Continuity for grpId:"+groupId+": rgtn :"+rgtn+": statusCode :"+statusCode+":", "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", null, Logger.INFO, groupId);
					
						try
						{
							apiResponse = intgCntrl.FircosoftIndiaContinutyIntegration(temp, "R"); //intgCntrl.
							
							if(null != apiResponse && !"".equals(apiResponse)) {
								if("SUCCESS".equals(apiResponse)) {
									
									if("PRE".equals(sendType))
									{
										apiStatus = "S";
										toStatusCode = "140";
									}
									else
									{
										apiStatus = "S";
										toStatusCode = "160";
									}
								} else {
									apiStatus = "F";
								}
							} else {
								apiStatus = "F";
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error while fircosoftIndia continuity for groupId :"+groupId+": rgtn :"+rgtn+":", "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", t, Logger.CRITICAL, groupId);
						}

						rgtnKycStatusMap.put(rgtn, apiStatus + " ~  " + toStatusCode);
						
						int txnStatusUpdResult = -1;

						if(!"".equals(toStatusCode))
						{							
							try
							{
								ArrayList txnInfo = new ArrayList();
								txnInfo.add(groupId);
								txnInfo.add(rgtn);
								txnInfo.add(toStatusCode);
								txnInfo.add("-7");
								txnInfo.add("-33");
								txnInfo.add(statusCode);//from statusCode
								
								txnStatusUpdResult = updateTransactionStatus(txnInfo);
							}
							catch(Throwable t)
							{
								Logger.log("Error while updating deal utilization txn status for rgtn :"+rgtn+":" , "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", t, Logger.CRITICAL);
							}
							Logger.log("Transaction Status update result for rgtn :"+rgtn+": groupId :"+groupId+": txnStatusUpdResult :"+txnStatusUpdResult+":" , "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", null, Logger.INFO);
						}
						else
							Logger.logEvent(groupId,userId,"",rgtn,statusCode,"Processing","Next Step: Firco Continuty post failed");

						rgtnKycStatusMap.put(rgtn, apiStatus + " ~  " + toStatusCode + " ~ " + txnStatusUpdResult);
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error while sending data for risk clearance to Fircosoft for groupId :"+groupId+":", "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", t, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				Logger.log("No rgtn found for groupId :"+groupId+": for fircosoft send.", "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", null, Logger.INFO, groupId);
			}
		}
		else
		{
			Logger.log("Check Firco India Daemon Status ....................:: " + daemonStatus+" Payment Daemon Active ....................:: " + daemonIsActive, "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", null, Logger.INFO, groupId);
		}
		
		return rgtnKycStatusMap;
	}
	
	public ArrayList getRgtnListForKYC(String groupId, String rgtn,String sendType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		try
		{
			query.append(" SELECT								");
			query.append("		a.sendGroupId,					");//0
			query.append("		a.rgtn,							");//1
			query.append("		b.statusCode,					");//2
			query.append("		a.txnRefNo,						");//3
			query.append("		a.sendCountryCode,				");//4
			query.append("		a.sendCurrencyCode,				");//5
			query.append("		a.recvCountryCode,				");//6
			query.append("		a.recvCurrencyCode,				");//7
			query.append("		c.firstName,					");//8
			query.append("		c.middleName,					");//9
			query.append("		c.lastName,						");//10
			query.append("		c.address1,						");//11
			query.append("		c.address2,						");//12
			query.append("		c.address3,						");//13
			query.append("		g.country,						");//14

			query.append("		a.sendAmount,					");//15
			query.append("		a.recvAmount,					");//16
			query.append("		a.recvFirstName,				");//17
			query.append("		a.recvMiddleName,				");//18
			query.append("		a.recvLastName,					");//19
			query.append("		a.recvAccHolderName,			");//20
			query.append("		a.recvAccNumber,				");//21
			query.append("		a.recvDob,						");//22
			query.append("		a.recvAddress,					");//23
			query.append("		h.country,						");//24

			query.append("		CASE												");
			query.append("			WHEN a.sendModeCode = 'CIP' THEN f.bankName		");
			query.append("			WHEN a.sendModeCode = 'IBTR' THEN f.bankName	");
			query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankName		");
			query.append("			WHEN a.sendModeCode='ACH' THEN i.bankName		");
			query.append("			ELSE ''											");
			query.append("		END bankName,										");//25
			query.append("		CASE												");
			query.append("			WHEN a.sendModeCode='CIP' THEN f.accountNo		");
			query.append("			WHEN a.sendModeCode='IBTR' THEN f.accountNo		");
			query.append("			WHEN a.sendModeCode='ACH' THEN i.accountNo		");
			query.append("			ELSE ''											");
			query.append("		END accountNo,										");//26
			query.append("		CASE												");
			query.append("			WHEN a.sendModeCode='CIP' THEN f.bankBranch		");
			query.append("			WHEN a.sendModeCode='IBTR' THEN f.bankBranch	");
			query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankBranch	");
			query.append("			ELSE ''											");
			query.append("		END bankBranch,										");//27
			query.append("		CASE												");
			query.append("			WHEN a.sendModeCode='CIP' THEN f.traceNo		");
			query.append("			WHEN a.sendModeCode='IBTR' THEN f.traceNo		");
			query.append("			ELSE ''											");
			query.append("		END traceNo,										");//28
			query.append("		CASE												");
			query.append("			WHEN a.sendModeCode='CIP' THEN f.swiftCode		");
			query.append("			WHEN a.sendModeCode='IBTR' THEN f.swiftCode		");
			query.append("			ELSE ''											");
			query.append("		END swiftCode,										");//29
			query.append("		CASE												");
			query.append("			WHEN a.sendModeCode='CIP' THEN f.bsbCode		");
			query.append("			WHEN a.sendModeCode='IBTR' THEN f.bsbCode		");
			query.append("			ELSE ''											");
			query.append("		END bsbCode,										");//30
			query.append("		a.sendUserId,					");//31
			query.append("		a.recvIsSameBank,				");//32
			query.append("		a.recvBankName,					");//33
			query.append("		c.city,							");//34
			query.append("		c.state	,						");//35
			query.append("		c.zip							");//36

			query.append(" FROM									");
			query.append("		Transactions a 					");
			query.append("			LEFT JOIN TxnCipDtls f ON a.rgtn = f.rgtn					");
			query.append("			LEFT JOIN TxnAchDtls i ON a.rgtn = i.rgtn					");
			query.append("			LEFT JOIN Country g ON a.sendCountryCode = g.countryCode	");
			query.append("			LEFT JOIN Country h ON a.recvCountryCode = h.countryCode	");
			query.append("	,TransactionStatusDetails b, 		");
			query.append("	Sender c 							");
			query.append("	WHERE  								");
			query.append("	 	a.sendGroupId = ?				");
			query.append("	AND a.rgtn = b.rgtn					");
			
			query.append("	AND b.recordStatus = 'A'			");
			query.append("	AND a.sendGroupId = c.groupId		");
			query.append("	AND a.sendUserId = c.userId			");
			
			String status = "181";			
			//if("ICA".equals(groupId) || "IUS".equals(groupId)) //temp for IUS 
			//	status = "201,111,181,152,904";
			if("ICA".equals(groupId) || "IUK".equals(groupId))
				status = "152,904,202,211";
			
			if("IUS".equals(groupId))
			{
				GroupController grpCntrl 	= new GroupController();
				ArrayList groupServiceData = new ArrayList<>();
				try
				{
					groupServiceData = grpCntrl.getGroupServiceList(groupId);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getGroupServiceList()  ", "FircosoftIndiaContinuityWrite.java","FircosoftIndiaContinuityWrite", t, Logger.CRITICAL,groupId);
				}
				
				String dealBookingFlag = "N";
						
				if(groupServiceData != null && groupServiceData.size() > 0)
				{
					String[] temp = (String[])groupServiceData.get(0);
					
					
					dealBookingFlag		 = (temp[20] == null ? "N" : temp[20]);
					
					if("N".equals(dealBookingFlag))
					{
						status = "201";
					}
				}
				
				if("PRE".equals(sendType))
					status = "107";
			}
					
			if(!"".equals(rgtn))
			{
				query.append("	AND a.rgtn = ?					");
				query.append("	AND b.statusCode IN (" + status + ",163)	"); //150 removed due to double triggger of firco in ICICI
			}
			else
			{
				query.append("	AND b.statusCode IN (" + status + ", 163)		");
			    query.append("  AND	b.updatedDate < DateADD(mi, -30, CURRENT_TIMESTAMP) 	");
			}
			
			params.add(groupId);
			paramTypes.add(0);
			
			if(!"".equals(rgtn))
			{
				params.add(rgtn);
				paramTypes.add(0);
			}
			
			Logger.log("getTransactionDtl"+query + " \n  params : " + params, "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRgtnListForKYC", "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		RGUtil.decryptRowData(result, 8,9,10,11,12,13,17,18,19,20,21,22,23,26);
		
		return result;
	}
	
	public int updateTransactionStatus(ArrayList txnInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnInfo.get(0));
		
		try
		{
		
			updQry		= new StringBuffer();

			updQry.append(" DELETE FROM TransactionStatusDetails	"); 
			updQry.append(" WHERE							");
			updQry.append(" 	rgtn	IN	("+ ((String)txnInfo.get(1)) +")	");
			updQry.append(" AND	recordStatus  = 'U'				");

			quries.add(updQry.toString());

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updQry		= new StringBuffer();

			updQry.append(" UPDATE	 TransactionStatusDetails	SET	"); 
			updQry.append("		   statusCode = ?,			"); 
			updQry.append("		   updatedBy	= ? ,		"); 
			updQry.append("		   updatedDate	= " + currentdatetime + ",	");
			updQry.append("		   updatedUlId	= ? 		");
			updQry.append(" WHERE							");
			updQry.append(" rgtn IN	("+ (((String)txnInfo.get(1))) +")	");
			updQry.append(" AND statusCode = ?				");
			updQry.append(" AND recordStatus = 'A'			");


			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(2));//toStatusCode
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)txnInfo.get(4));//updatedUlId
			paramTypes.add(0);
			params.add((String)txnInfo.get(5));//fromStatusCode
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			Logger.log("updateTransactionStatus : "+ quries.toString() +  "  \n  params : "  + paramsList , "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", null, Logger.INFO, (String)txnInfo.get(0));
			
			insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnInfo.get(0));
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatus", "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", t, Logger.CRITICAL, (String)txnInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "FircosoftIndiaContinuityWrite.java", "FircosoftIndiaContinuityWrite", t, Logger.CRITICAL, groupId);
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
