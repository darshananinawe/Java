package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class AutoDisbFileDowloadDaemon {

	SQLRepository repository;
	 public static String gsBatchLimit = "";
	
	RGUtil rgUtil = new RGUtil();
	
	public AutoDisbFileDowloadDaemon() {
		repository = new SQLRepository();
		
		gsBatchLimit = EnvProperties.getPropertyValue("BATCH_LIMIT") == null ? "100" : EnvProperties.getPropertyValue("BATCH_LIMIT");
	}
	
	public ArrayList getDisbursementPayoutDetails3(String txnRefNo,String groupId,String roleId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT CASE							");
		query.append(" 	WHEN EXISTS (						");
		query.append(" 	 	SELECT 1																			");
		query.append(" 	 	FROM TxnReceiverChangeDetail trcd													");
		query.append(" 	 	LEFT JOIN Transactions t ON trcd.rgtn = t.rgtn 										");
		query.append(" 	 	WHERE trcd.prevStatusCode = '402' AND trcd.recordStatus = 'A' AND t.txnRefNo = ?	");
		query.append(" 	 )																						");
		query.append(" 	  AND EXISTS (																			");
		query.append(" 	  	SELECT 1																			");
		query.append(" 	  	FROM TxnReceiverChangeDetail trcd													");
		query.append(" 	  	LEFT JOIN Transactions t ON trcd.rgtn = t.rgtn 										");
		query.append(" 	  	WHERE trcd.prevStatusCode = '402' AND trcd.recordStatus = 'U' AND t.txnRefNo = ?	");
		query.append(" 	  )																						");
		query.append(" 	  THEN 1																				");
		query.append(" 	  ELSE 0																				");
		query.append("   END AS HasBothStatuses																	");
		 
		params.add(txnRefNo);
		paramTypes.add(0);
		params.add(txnRefNo);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
			Logger.log("\n 326 getDisbursementPayoutDetails2" + query+ "\n Params : "+params + "\n result : " + result.size(), "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbursementPayoutDetails2" + query+ "\n Params : "+params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public ArrayList getDisbursementPayoutDetails2(String txnRefNo,String groupId,String roleId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT 1 FROM TxnReceiverChangeDetail trcd							");
		query.append("  LEFT JOIN Transactions t ON trcd.rgtn = t.rgtn						");
		query.append("  WHERE trcd.prevStatusCode = '402'  AND trcd.recordStatus = 'U'		");
		query.append("  AND t.txnRefNo = ?													");
		 
		params.add(txnRefNo);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
			Logger.log("\n 278 getDisbursementPayoutDetails2" + query+ "\n Params : "+params + "\n result : " + result.size(), "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbursementPayoutDetails2" + query+ "\n Params : "+params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public boolean checkRecvAgentExistInDealBalance(String groupId, String agencyId)
	{
		ArrayList result   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();
		boolean rateAgentBalanceflag = false;

		query.append("  select 												");
		query.append("  	a.agencyId,                                     ");//0
		query.append("  	a.prefundBalance,                               ");//1
		query.append("  	a.USDBalance,                                   ");//2
		query.append("  	a.recvBalance,                                  ");//3
		query.append("  	b.FUNDING_TYPE                                  ");//4
		query.append("  from GroupBankDealBalance a,                        ");
		query.append("  	AGENCYMASTER b                                  ");
		query.append("  where                                               ");
		query.append("  	 a.groupId=b.GROUPID                            ");
		query.append("  	 and a.groupId= ?	                            ");
		query.append("  	 and a.agencyId= ?	                            ");
		query.append("  	 and a.agencyId=b.AGENCYID                      ");
		query.append("  	 and b.ISACTIVE='Y'                             ");
		query.append("  	 and b.remitType in('BOTH','RECV-RECEIVER')     ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);

		try
		{
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("exist result : "+result.size()+"\nparams :"+params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO, groupId);
			if(result != null && result.size() > 0)
			{
					rateAgentBalanceflag = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkRecvAgentExistInDealBalance", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return rateAgentBalanceflag;
	}
	
   public ArrayList getDisbFileMakerRecords(String groupId,String statusCode,String rgtn)
   {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		
		String autoTrnsmtPartList = "", autoCPPartner = "";
		
		try {
			
			autoCPPartner = EnvProperties.getValue("ALN_DISBURSEMENT_CP_AUTO_POST_PARTNER", groupId) == null ? "" : EnvProperties.getValue("ALN_DISBURSEMENT_CP_AUTO_POST_PARTNER", groupId);			
			
			if(autoCPPartner != null && !autoCPPartner.equals(""))
			{
				if(autoCPPartner.indexOf(",") > 0)
				{
					String tmpList[] = autoCPPartner.split(",");
					
					for(int j=0; j< tmpList.length; j++)
					{
						if(j == 0)
							autoTrnsmtPartList = "'" + tmpList[j] + "'";
						else
							autoTrnsmtPartList = autoTrnsmtPartList +",'"+ tmpList[j]+"'";
					}

					Logger.log("In reading ALN_DISBURSEMENT_CP_AUTO_POST_PARTNER 1111 : autoTrnsmtPartList - "+autoTrnsmtPartList, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO, groupId);
				}
				else
					autoTrnsmtPartList = autoCPPartner;

			}
		}
		catch(Exception t)
	   {
			autoTrnsmtPartList = "";

			Logger.log("Error in reading ALN_DISBURSEMENT_CP_AUTO_POST_PARTNER : autoCPPartner - "+autoCPPartner, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, groupId);
		
	   }

	   Logger.log("In reading ALN_DISBURSEMENT_CP_AUTO_POST_PARTNER 2222 : autoTrnsmtPartList - "+autoTrnsmtPartList, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO, groupId);
		
	   
		query.append(" SELECT									");
		
		if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId.toUpperCase())))
			query.append(" 	top "+gsBatchLimit+"								");
			
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append("		d.firstName,						");
		query.append("		d.middleName,						");//5
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");//10
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");
		query.append(" 		a.recvCountryCode,					");  //15
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		b.payAmount,						");//18
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		a.recvAccHolderName,				");//20
		query.append(" 		a.recvAccNumber,					");
		query.append(" 		a.recvAccType,						");
		query.append(" 		a.recvMicr,							");
		query.append(" 		a.recvBankName,						");
		query.append(" 		a.recvBankBranch,					");//25
		query.append(" 		a.recvBankCity,						");
		query.append(" 		a.recvBankState,					");
		query.append(" 		a.recvIsSameBank,					");
		query.append(" 		a.recvNearestLogisticCity,			");
		query.append(" 		b.statusCode, 						");//30
		query.append(" 		e.description,	 					");
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		
		query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //34
		query.append(" 		a.txnRefNo,							"); //35
		query.append(" 		a.programCode,						"); //36
		query.append(" 		a.purposeDesc,						"); //37
		query.append(" 		a.fircPurpose,						"); //38
		query.append(" 		payModeTypeAmount1+payModeTypeAmount2+payModeTypeAmount3+payModeTypeAmount4+payModeTypeAmount5+payModeTypeFee1+payModeTypeFee2+payModeTypeFee3+payModeTypeFee4+payModeTypeFee5 totalAmt	"); //39
		query.append(" 		, b.authorizedDate 	,				");//40
		query.append(" 		DATEDIFF(DAY,GETDATE(), a.expDeliveryDate) as datediff ,");//41
		query.append(" 		a.enteredAmount ,       ");//42
		query.append(" 		(select loginId from usermaster where a.agentId=userId),        ");//43
		query.append(" 		a.PROCESSINGPARTNER,			        ");//44
		query.append(" 		(select isAnywherePayout from agencymaster where groupid = '"+groupId+"' and cast(agencyid as varchar)=a.PROCESSINGPARTNER)			        ");//45
		
		query.append(" FROM 									");
		
		query.append(" 		Transactions a, 					");
		query.append(" 		TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
	
		query.append(" AND	a.sendUserId = d.userId				");
		query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	b.recordStatus  = 'A'				");
		query.append(" AND	a.sendGroupId	= ?					"); 
		query.append(" AND	a.rgtn not IN (select rgtn from RefundTransactionDetails)						");
		query.append(" AND a.PROCESSINGPARTNER is not null		");
		query.append(" AND	b.statusCode  =	?					");
		query.append(" AND	a.sendRoleId IN						");
		query.append("		(SELECT roleId FROM role_mst		");
		query.append("		WHERE roleType in ('SEND','CORP') )			");  
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(statusCode);
		paramTypes.add(0);
		
		if(!"".equals(rgtn))
		{
			query.append(" AND	a.rgtn  =	?					");
			query.append(" AND	a.receivemodecode  in('CP','DTD')	");
			params.add(rgtn);
			paramTypes.add(0);
		}
		else if(!"".equals(autoTrnsmtPartList))
		{
			query.append(" AND	( a.receivemodecode  in('DC','WL', 'CC') OR ");
			query.append(" concat(a.receiveModeCode,'-',a.PROCESSINGPARTNER) IN ("+autoTrnsmtPartList+") )");			
		}
		else{
			query.append(" AND	a.receivemodecode  in('DC','WL', 'CC') ");
		}
		
		query.append(" ORDER BY a.bookingDate asc, a.rgtn, b.recordStatus");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId.toUpperCase())))
			query.append(" 	FETCH FIRST "+gsBatchLimit+" rows only					");
		

		try
		{
			Logger.log("******* getDisbFileMakerRecords :"+query + " \n params : " +params , "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);

			Logger.log("In getDisbFileMakerRecords : result - "+result, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO, groupId);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbFileMakerRecords", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query 		= null;
		}
   	
		RGUtil.decryptRowData(result, 4,5,6, 12, 13, 14, 20, 21);
   
		return result;
   }
   
   public double getDealAmount(String groupId, String countryCode,String currencyCode,String bankName, String procPartner)
	{
		ArrayList result   = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		double dealAmnt = 0.0;
		String dealTotalAmount = "";
		
		query.append(" SELECT sum(recvbalance)	");
		query.append("	FROM					");
		query.append(" GroupBankDealBalance		");
		query.append("	WHERE  groupId  = ?		");
		query.append(" AND  agencyId = ?		");
		query.append(" AND  sellingCurrencyCode = ?		");
		query.append(" AND  currencyCode = 'USD' ");
		query.append(" group by groupId 		");
			
		params.add(groupId);
		paramTypes.add(0);
		params.add(procPartner);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
					
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getDealAmount"+query+"\n params::"+params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
			if(null != result && result.size() > 0)
				{
					String temp[] = (String [])result.get(0);
					dealTotalAmount = temp[0] == null ? "" : temp[0];

					dealAmnt = Double.parseDouble(dealTotalAmount);
				}
		}
		catch(Throwable t)
		{
			Logger.log("111 Error in getDealAmount", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params          = null;
			paramTypes      = null;
		}
		
		return dealAmnt;
	}
   
   public BigDecimal getDealAmountInDecimal(String groupId, String countryCode,String currencyCode,String bankName, String procPartner)
	{
		ArrayList result   = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		String dealTotalAmount = "";
		//start code
		int  destAmtDecimals = 0, sendAmtRoundingOption = 0, sendAmtDecimals = 0,roundingOption = 0; 

			try
		    {
		        if("".equals(currencyCode))
		        {
		        	destAmtDecimals = Integer.parseInt(EnvProperties.getPropertyValue("DEFAULT_DESTAMTDECIMALS") == null ? "4" : EnvProperties.getPropertyValue("DEFAULT_DESTAMTDECIMALS"));
		        	
		        }
		        else
		        {
		        	if(EnvProperties.getPropertyValue(currencyCode+"_DESTAMTDECIMALS") == null || "".equals(EnvProperties.getPropertyValue(currencyCode+"_DESTAMTDECIMALS")))
		        		destAmtDecimals = Integer.parseInt(EnvProperties.getPropertyValue("DEFAULT_DESTAMTDECIMALS") == null ? "4" : EnvProperties.getPropertyValue("DEFAULT_DESTAMTDECIMALS"));
		        	else	
		        		destAmtDecimals = Integer.parseInt(EnvProperties.getPropertyValue(currencyCode+"_DESTAMTDECIMALS") == null ? "4" : EnvProperties.getPropertyValue(currencyCode+"_DESTAMTDECIMALS"));
		        	
		        }
		       
		    }
		    catch (Exception e)
		    {
		    	destAmtDecimals = 0;
		    	sendAmtDecimals = 0;
		        Logger.log("decimalLimit exception :: " + e, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.CRITICAL);
		    } 
  			BigDecimal dealAmnt = BigDecimal.ZERO;


		//end code 
		
		query.append(" SELECT sum(recvbalance)	");
		query.append("	FROM					");
		query.append(" GroupBankDealBalance		");
		query.append("	WHERE  groupId  = ?		");
		query.append(" AND  agencyId = ?		");
		query.append(" AND  sellingCurrencyCode = ?		");
		query.append(" AND  currencyCode = 'USD' ");
		query.append(" group by groupId 		");
			
		params.add(groupId);
		paramTypes.add(0);
		params.add(procPartner);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);
					
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getDealAmount"+query+"\n params::"+params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
			if(null != result && result.size() > 0)
				{
					String temp[] = (String [])result.get(0);
					dealTotalAmount = temp[0] == null ? "" : temp[0];

					//dealAmnt = Double.parseDouble(dealTotalAmount);
					dealAmnt= new BigDecimal(dealTotalAmount).setScale(destAmtDecimals, 4);

				}
		}
		catch(Throwable t)
		{
			Logger.log("111 Error in getDealAmount", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params          = null;
			paramTypes      = null;
		}
		
		return dealAmnt;
	}
	
	public int updateTxnStatus(ArrayList txnData,String statusCode,String groupId)
	{  
			StringBuffer updQry		        			 = new StringBuffer();
			ArrayList<Object> params					 = null;
			ArrayList txnDataIn							 = new ArrayList();
			ArrayList<Integer> paramTypes				 = null;
			int insertResult		                     = -1;

			try
			{		for(int i=0; i < txnData.size();i++)
					{
						txnDataIn = (ArrayList)txnData.get(i);
					
						updQry		= new StringBuffer();			
						
						updQry.append(" UPDATE  TransactionStatusDetails SET	");
						updQry.append("		statusCode			= ? ,		");
						
						if("202".equals(statusCode))
							updQry.append("		substatusCode			= '' ,		");
						
						updQry.append("		updatedBy			= ? ,		");
						updQry.append("		updatedDate			= GETDATE(),payDate = getdate(),	");	
						updQry.append("		statusRemarks			= ''	");	
						updQry.append("	WHERE 								");
						updQry.append("		rgtn				= ?			");
						updQry.append("	AND rgtn not in (select rgtn from RefundTransactionDetails )		");
						updQry.append("	AND	recordStatus		= 'A'		");
			
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
				
						params.add(statusCode);
						paramTypes.add(0);
						//params.add((String)txnDataIn.get(0));
						params.add("-7");
						paramTypes.add(0);
						params.add((String)txnDataIn.get(8));
						paramTypes.add(0);
						
						insertResult = repository.executeQuery(updQry, params, paramTypes, groupId);
						Logger.log("insertResult2 "+insertResult ,"AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
					}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnStatus"+t, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, groupId);
				insertResult = -1;
			}
			
		return insertResult;	
	}
	
	public int updateTxnStatusNew(ArrayList txnData,String procPartner)
	{ 
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		        			 = new StringBuffer();
		StringBuffer delQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		                     = -1;
		ArrayList txnDataIn	                         = new ArrayList();

		try
		{
			for(int i=0; i < txnData.size();i++)
			{
				txnDataIn = (ArrayList)txnData.get(i);
				
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  TransactionStatusDetails SET	");
				//updQry.append("		statusCode			= ? ,		");
				
				updQry.append("		substatusCode			= '402001', ");
				updQry.append("		statusremarks			= 'Insufficient balance', ");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedDate			= GETDATE(),payDate = getdate()	");	
				updQry.append("	WHERE 								");
				updQry.append("		rgtn				= ?			");
				updQry.append("	AND	recordStatus		= 'A'		");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				//params.add((String)txnDataIn.get(10));
				//paramTypes.add(0);
				params.add((String)txnDataIn.get(0));
				//params.add("-7");
				paramTypes.add(0);
				params.add((String)txnDataIn.get(8));
				paramTypes.add(0);
				
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				txnDataIn	                         = new ArrayList();

			}
			
			try 
			{
				Logger.log("Disbursement Checker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList ,"AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, "ALN");
				Logger.log("insertResult444: "+insertResult ,"AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error inside", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnStatus", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		return insertResult;
	}
	
public int updateDisbFileDownloadChecker(ArrayList txnData,String procPartner)
{  
	ArrayList quries	                         = new ArrayList();
	ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
	ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
	StringBuffer updQry		        			 = new StringBuffer();
	StringBuffer delQry		        			 = new StringBuffer();
	ArrayList<Object> params					 = null;
	ArrayList<Integer> paramTypes				 = null;
	int insertResult		                     = -1;
	int srNo						             = -1;
	StringBuffer insQry 				= null;
	int result   						= -1;
	String status					             = "";
	ArrayList txnDataIn	                         = new ArrayList();

	try
	{
		for(int i=0; i < txnData.size();i++)
		{
			txnDataIn = (ArrayList)txnData.get(i);
			
			if("Y".equals((String)txnDataIn.get(16)))
			{
				status		= (String)txnDataIn.get(10);
	
				updQry		= new StringBuffer();			
				
				updQry.append(" UPDATE  TransactionStatusDetails SET	");
				updQry.append("		statusCode			= ? ,		");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedDate			= GETDATE(),	");	
				updQry.append("		statusRemarks			= ''	");	
				updQry.append("	WHERE 								");
				updQry.append("		rgtn				= ?			");
				updQry.append(" AND	rgtn not IN (select rgtn from RefundTransactionDetails)						");
				updQry.append("	AND	recordStatus		= 'A'		");
	
				quries.add(updQry.toString());
	
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add((String)txnDataIn.get(10));
				paramTypes.add(0);
				params.add((String)txnDataIn.get(0));
				//params.add("-7");
				paramTypes.add(0);
				params.add((String)txnDataIn.get(8));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
	
				Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
				
				Logger.log("inside Status Code " +  (String)txnDataIn.get(10) + "  for RGTN : " + (String)txnDataIn.get(8), "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);	
	
					Logger.log("Creating file number", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO, (String)txnDataIn.get(1));
					
					ArrayList dataAL = new ArrayList();
					//dataAL.add((String)txnDataIn.get(0));
					dataAL.add("-7");
					dataAL.add((String)txnDataIn.get(1));
					dataAL.add((String)txnDataIn.get(4));
					dataAL.add((String)txnDataIn.get(5));
					dataAL.add((String)txnDataIn.get(17)); //NEFT /ALL
				
					srNo = getDisbFileGenerationQuery(dataAL);
					dataAL = null;
	
					Logger.log("File number Generated srNo : " + srNo, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
				
				ArrayList txnFileGenerationDtlQuery = new ArrayList();
	
				txnFileGenerationDtlQuery = getTxnFileGenerationDetailQuery(srNo, (String)txnDataIn.get(8), (String)txnDataIn.get(11), (String)txnDataIn.get(1));
				Logger.log("txnFileGenerationDtlQuery : " + txnFileGenerationDtlQuery, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
				
				if(txnFileGenerationDtlQuery != null)
				{
				//Logger.log("Transaction File Generated insert Query : "+ (String)txnFileGenerationDtlQuery.get(0) +  "  \n  params : "  +(ArrayList)txnFileGenerationDtlQuery.get(1) , "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
	
					quries.add((String)txnFileGenerationDtlQuery.get(0));
					paramsList.add((ArrayList)txnFileGenerationDtlQuery.get(1));
					paramTypesList.add((ArrayList)txnFileGenerationDtlQuery.get(2));
				}
				//Logger.log("txnFileGenerationDtlQuery quries : " + quries+"\n paramsList : "+paramsList+"\n paramTypesList :"+paramTypesList, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
				
				txnFileGenerationDtlQuery = null;				
			}		
			txnDataIn = new ArrayList();
		}		

		try 
		{
			Logger.log("Disbursement Checker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList ,
			"AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);

			insertResult = repository.executeBatch(quries, paramsList, paramTypesList, "ALN");
			Logger.log("insertResult0 "+insertResult ,
			"AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateDisbFileDownloadChecker", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
	}
	catch(Throwable t)
	{
		Logger.log("Error in updateDisbFileDownloadChecker", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
		insertResult = -1;
	}
	finally
	{
		delQry            = null;
		updQry            = null;
		insQry            = null;
		quries	          = null;
		params            = null;
		paramTypes        = null;
		paramsList        = null;
		paramTypesList    = null;
	}

	return insertResult;
}

public ArrayList getTxnFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId)
{
	ArrayList queries 				= new ArrayList();
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer query 				= new StringBuffer();
	
	try
	{
		query.append(" INSERT INTO DisbursementFileGenerationDtls	");  
		query.append("		(srNo,		"); 
		query.append("		rgtn,		"); 
		query.append("		amount)		"); 
		query.append(" VALUES (			"); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		?)	 "); 

		queries.add(query.toString());

		params.add("" + srNo);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		params.add(amount);
		paramTypes.add(0);
		
		queries.add(params);
		queries.add(paramTypes);
		
		Logger.log("getTxnFileGenerationDetailQuery query : " + query +  "  \n params:  " + params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);

	}
	catch(Throwable t)
	{
		Logger.log("Error in getTxnFileGenerationDetailQuery", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, groupId);
	}
	finally
	{
		params     	= null;
		paramTypes 	= null;
		query 		= null;
	}	

	return queries;
}

public int getDisbFileGenerationQuery(ArrayList txnData)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer query 				= new StringBuffer();
	ArrayList result 				= new ArrayList();	
	int fileNumber 					= 1;

	query.append(" SELECT							");  
	query.append("		max(fileNumber)				"); 
	query.append(" FROM 							"); 
	query.append(" 		DisbursementFileGeneration	"); 
	query.append(" WHERE 							"); 
	query.append("		groupId				= ?		"); 
	query.append(" AND	countryCode			= ?		");
	query.append(" AND	currencyCode		= ?		");
	query.append(" AND	fileType			= ?		");
		
	params.add((String)txnData.get(1));
	paramTypes.add(0);
	params.add((String)txnData.get(2));
	paramTypes.add(0);
	params.add((String)txnData.get(3));
	paramTypes.add(0);
	params.add((String)txnData.get(4));
	paramTypes.add(0);

	try
	{			
		Logger.log("getDisbFileGenerationQuery query : " + query +  "  \n params:  " + params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
		result = repository.getRepositoryItems(query, params, paramTypes,(String)txnData.get(1));
	}
	catch(Throwable t)
	{
		Logger.log("Error in getDisbFileGenerationQuery ", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, (String)txnData.get(1));
	}
	finally
	{
		params     	= null;
		paramTypes 	= null;
		query 		= null;
	}

	if(result != null && result.size() > 0)
	{
		String [] temp	= (String [])result.get(0);

		if(temp[0] != null)
			fileNumber = Integer.parseInt("" + temp[0]) + 1;
		else
			fileNumber = 1;
	}

	params			= new ArrayList<Object>();
	paramTypes		= new ArrayList<Integer>();
	query 			= new StringBuffer();
	int intResult 	= -1;	

	query.append(" INSERT INTO DisbursementFileGeneration	");  
	query.append("		(groupId,					"); 
	query.append("		countryCode,				"); 
	query.append("		currencyCode,				"); 
	query.append("		fileNumber,					"); 
	query.append("		fileType,					");
	query.append("		createdBy,					");
	query.append("		createdUlId,				");	
	query.append("		createdDate)				"); 
	query.append(" VALUES (							"); 
	query.append(" 		? ,	 "); 
	query.append(" 		? ,	 "); 
	query.append(" 		? ,	 "); 
	query.append(" 		? ,	 "); 
	query.append(" 		? ,  "); 
	query.append(" 		? ,  "); 
	query.append(" 		? ,  "); 
	query.append(" 		" + com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)txnData.get(1)) + ")	 "); 

	params.add((String)txnData.get(1));
	paramTypes.add(0);
	params.add((String)txnData.get(2));
	paramTypes.add(0);
	params.add((String)txnData.get(3));
	paramTypes.add(0);
	params.add(""+fileNumber);
	paramTypes.add(0);
	params.add((String)txnData.get(4));
	paramTypes.add(0);
	params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
	paramTypes.add(0);
	params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
	paramTypes.add(0);
	
	try
	{
		Logger.log("getDisbFileGenerationQuery query : " + query +  "  \n params:  " + params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
		intResult = repository.retrieveIdentity(query, params, paramTypes,(String)txnData.get(1));
	}
	catch(Throwable t)
	{
		Logger.log("Error in getDisbFileGenerationQuery", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, (String)txnData.get(1));
	}
	finally
	{
		params     	= null;
		paramTypes 	= null;
		query 		= null;
	}	

	return intResult;
}	

public int getDisbProcessingQuery(String groupId,String sendUserId,String rgtn,String processingPtatus,String disbPartner,String createdBy)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer insQry 				= new StringBuffer();
	int result   				= -1;
	
	insQry.append(" INSERT INTO DISBPARTNERPROCESSINGQUEUE (			");
	insQry.append("	groupId,				");//0
	insQry.append("	sendUserId	,			");//1
	insQry.append("	rgtn,					");//2
	insQry.append("	processingPtatus ,		");//3
	insQry.append("	disbPartner ,			");//4
	insQry.append("	createdBy,				");//5
	insQry.append("	createdDate		 		");//6
	insQry.append(" )   VALUES (            ");                    
	insQry.append("		? ,	   			 	");	  
	insQry.append("		? ,	   			 	");				
	insQry.append("		? ,	   			 	");              
	insQry.append("		? ,	   			 	");              
	insQry.append("		? ,	   			 	");              
	insQry.append("		? ,	   			 	");              
	insQry.append("		GETDATE() )	   		"); 
					
	params.add(groupId);//groupId
	paramTypes.add(0);
	params.add(sendUserId); //sendUserId
	paramTypes.add(0);
	params.add(rgtn);//rgtn
	paramTypes.add(0);
	params.add(processingPtatus);//processingPtatus
	paramTypes.add(0);
	params.add(disbPartner);//disbPartner
	paramTypes.add(0);
	params.add(createdBy);//createdBy
	paramTypes.add(0);
	try 
	{
		result = repository.executeQuery(insQry, params, paramTypes, groupId);
		Logger.log("create getDisbProcessingQuery insQry "+insQry+"\n"+params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
	}
	catch (Throwable t) 
	{
		Logger.log("Error while creating getDisbProcessingQuery", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
			
	}
	finally
	{
		params     	= null;
		paramTypes 	= null;
		insQry 		= null;
	}	

	return result;
}


	public int getDelDisbFileGen(String groupId,String status)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer delQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		                     = -1;		
		int revertResult		                     = -1;	
	
			if(status.equals("202")) //Disbursement File Generated
			{						
				delQry		= new StringBuffer();

				delQry.append(" DELETE FROM DisbursementFileGeneration							");
				delQry.append(" WHERE srno IN (												    ");
				delQry.append(" 		SELECT a.srno										    ");
				delQry.append("			FROM DisbursementFileGeneration a						");		
				delQry.append(" 		LEFT OUTER JOIN DisbursementFileGenerationDtls b		");
				delQry.append(" 		ON a.srno = b.srno									    ");	
				delQry.append(" 		WHERE b.srno  IS null)								    ");

				quries.add(delQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				paramsList.add(params);
				paramTypesList.add(paramTypes);	
				
				Logger.log("Status Code 122 Exception Query : "+ delQry.toString() +  "  \n  params : "  + params , 
				"AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);

				try 
				{
					Logger.log("Disbursement Final Queries1 : "+ quries +  "  \n  paramsList : "  + paramsList , "AutoDisbFileDowloadDaemon.java",
					"AutoDisbFileDowloadDaemon", null, Logger.INFO);

					revertResult = repository.executeBatch(quries, paramsList, paramTypesList,"ALN");
					
					Logger.log("revertResult "+revertResult , "AutoDisbFileDowloadDaemon.java",
					"AutoDisbFileDowloadDaemon", null, Logger.INFO);
					insertResult = revertResult;  //byprajakta
					
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateDisbFileDownloadChecker", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
					revertResult = -1;
				}
				finally
				{
					delQry            = null;
					quries	          = null;
					params            = null;
					paramTypes        = null;
					paramsList        = null;
					paramTypesList    = null;
				}
			}
			return insertResult;

		}
		
	public int getUpdateCurrentBal(String groupId,String currentBalance,String updatedBy,String recCountry,String recCurrency,String dealId,String recordStatus, String procPartner, String rgtn,String agentFundType,String rateGivAgentRate)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 				= new StringBuffer();
		StringBuffer insQry 				= new StringBuffer();
		int result   				= -1;
		boolean rateAgentBalanceExistFlag =false;

		ArrayList<String> quereis		= new ArrayList<String>();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		
		ArrayList recvAmountInUsdData = new ArrayList();
		
		String USDBalance = "0", weightedAvgRate_RecvCur = "0";
		double dealCalAmountInUSD=0.0;
		try
		{
			if(agentFundType.equalsIgnoreCase("DEAL_AGENT")) {
			recvAmountInUsdData = getRecvUSDDealBalance(groupId,procPartner,recCurrency);
			
				if(recvAmountInUsdData.size() > 0)
				{
					for(int x = 0; x < recvAmountInUsdData.size(); x++)
					{
						String [] temp   = (String [])recvAmountInUsdData.get(x);
						USDBalance     = temp[0];
						weightedAvgRate_RecvCur     = temp[1];
					}
				}
			
				dealCalAmountInUSD= (Double.parseDouble(currentBalance) / Double.parseDouble(weightedAvgRate_RecvCur));
			}
			
			Logger.log("dealCalAmountInUSD : " + dealCalAmountInUSD+"currentBalance : " + currentBalance+"weightedAvgRate_RecvCur : " + weightedAvgRate_RecvCur, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{	
			Logger.log("Error in recvAmountInUsdData"+t, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, groupId);
		}

		try
		{
			if(agentFundType.equalsIgnoreCase("RATE_AGENT")){
				rateAgentBalanceExistFlag = checkRecvAgentExistInDealBalance(groupId,procPartner);
				Logger.log("rateAgentBalanceExistFlag : " + rateAgentBalanceExistFlag, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
			}
			else if(agentFundType.equalsIgnoreCase("DEAL_AGENT"))
				rateAgentBalanceExistFlag=true;  // check already at start bcz hard code true
		}
		catch(Throwable t)
		{
			Logger.log("Error in rateAgentBalanceExistFlag"+rateAgentBalanceExistFlag, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, groupId);
		}
		
		if(rateAgentBalanceExistFlag){
			
			updQry.append(" UPDATE  GroupBankDealBalance SET	");
			
			if(agentFundType.equalsIgnoreCase("DEAL_AGENT"))
			{ 
				updQry.append("		recvbalance 		= recvbalance - ?  ,		");
				updQry.append("		USDbalance 			= USDbalance - (? / weightedAvgRate_RecvCur)  	");
				
				params.add(currentBalance);
				paramTypes.add(0);
				params.add(currentBalance);
				paramTypes.add(0);
			}
			else if(agentFundType.equalsIgnoreCase("RATE_AGENT"))
			{
				updQry.append("		prefundBalance = prefundBalance -  ? 		");
				
				params.add(currentBalance);
				paramTypes.add(0);
			}
		
			updQry.append("	WHERE 								");
			updQry.append("		groupId				= ?			");
			updQry.append("	AND	agencyId			= ?			");
			//updQry.append("	AND	countryCode			= ?			");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(procPartner);
			paramTypes.add(0);
			//params.add(recCountry);
			
			if(agentFundType.equalsIgnoreCase("DEAL_AGENT"))
			{ 
				updQry.append("	AND	sellingCurrencyCode			= ?			");	
				updQry.append("	AND	currencyCode		= 'USD'				");
				
				params.add(recCurrency);
				paramTypes.add(0);
			}
			
			quereis.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
		}
		else{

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
				insQry.append("		? , 					");	//weightedAvgRate_RecvCur		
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
				params.add(procPartner);//
				paramTypes.add(0);
				//params.add(bankId);
				//paramTypes.add(0);			

				if(agentFundType.equalsIgnoreCase("RATE_AGENT"))
				{
					params.add("0");
					paramTypes.add(0);
					params.add(rateGivAgentRate);
					paramTypes.add(0);
					params.add("0");
					paramTypes.add(0);
					params.add("-"+currentBalance);
					paramTypes.add(0);
					params.add("0"); //recvBalance
					paramTypes.add(0);
				}
				
				params.add(recCountry); //countryCode
				paramTypes.add(0);
				params.add("USD"); //currencyCode
				paramTypes.add(0);
				params.add(recCurrency); //sellingCurrencyCode
				paramTypes.add(0);
				
				quereis.add(insQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
		}
		
		updQry      = new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		insQry 				= new StringBuffer();
		

		insQry.append(" INSERT INTO GroupBankDealDetails(	");  
		insQry.append("	groupId            	,		");//0			
		insQry.append("	agencyId           	,		");//1			
		insQry.append("	dealType           	,		");//2	//TXN		
		insQry.append("	countryCode        	,		");//3			
		insQry.append("	currencyCode       	,		");//4			
		insQry.append("	dealRefNo          	,		");//5		
		insQry.append("	dealAmount         	,		");//6		
		insQry.append("	dealRate           	,		");//7		
		insQry.append("	dealCalculatedAmnt 	,		");//8			
		insQry.append("	recordStatus       	,		");//9	//A	
		insQry.append("	ISACTIVE           	,		");//10		
		insQry.append("	CREATEDBY       	,		");//11		
		insQry.append("	amountUtilizationFlag,    	");//12	//C
		insQry.append("	bankId,			    		");//13	
		insQry.append("	dealMode,			    	");//14
		insQry.append("	dealValue,			    	");//15
		insQry.append("	dealDateFrom,			    	");
		insQry.append("	dealTimeFrom,			    	");
		insQry.append("	sellingCurrencyCode,			    ");
		insQry.append("	dealRule,			    			");//16
		insQry.append("	dealAllocatedType,			    	");//17
		insQry.append("	CREATEDDATE	,				    	");
		insQry.append("	weightedAvgRate_RecvCur				");//18
		
		insQry.append("		) VALUES (		");
		insQry.append("		? , 			");	//0		
		insQry.append("		? , 			");	//1		
		insQry.append("		'TXN' ,			");	//2		
		insQry.append("		? , 			");	//3		
		insQry.append("		'USD' , 		");	//4		
		insQry.append("		? , 			");	//5 //rgtn		
		insQry.append("		? , 			");	//6		
		insQry.append("		? , 			");	//7		
		insQry.append("		? , 			");	//8		
		insQry.append("		'A' , 			");	//9
		insQry.append("		'Y' , 			");	//10
		insQry.append("		? , 			");	//11
		insQry.append("		'C' ,			");	//12  
		insQry.append("		? ,				");	//13
		insQry.append("		? ,				");	//14
		insQry.append("		? ,				");	//15
		insQry.append("		GETDATE() ,			");	//
		insQry.append("		GETDATE(), 			");	//
		insQry.append("		? ,				");	
		insQry.append("		? ,					");	//16
		insQry.append("		? ,					");	//17
		insQry.append("		GETDATE() , 		");	//
		insQry.append("		? ) 				");	//18
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(procPartner);
		paramTypes.add(0);
		params.add(recCountry);
		paramTypes.add(0);

		params.add(rgtn);
		paramTypes.add(0);
		params.add("0"); //dealAmount);
		paramTypes.add(0);
		
		if(agentFundType.equalsIgnoreCase("DEAL_AGENT"))
		{ 
			//params.add(rateGivAgentRate); 
			params.add(""+weightedAvgRate_RecvCur); 
			paramTypes.add(0);
			params.add(""+dealCalAmountInUSD);
			paramTypes.add(0);
		}
		else if(agentFundType.equalsIgnoreCase("RATE_AGENT")){
			params.add(rateGivAgentRate); 
			paramTypes.add(0);
			params.add(currentBalance);
			paramTypes.add(0);
		}

		params.add(updatedBy);
		paramTypes.add(0);
		params.add(procPartner);
		paramTypes.add(0);
		params.add("TXN");
		paramTypes.add(0);
		params.add("0");
		paramTypes.add(0);
		
		params.add(recCurrency); //sellingCurrencyCode
		paramTypes.add(0);
		params.add("TXN");
		paramTypes.add(0);
		params.add(agentFundType);
		paramTypes.add(0);
		params.add(weightedAvgRate_RecvCur);
		paramTypes.add(0);
	

		quereis.add(insQry.toString());
		paramsList.add(params);
		paramTypesList.add(paramTypes);
		
		try 
		{
			result = repository.executeBatch(quereis,  paramsList, paramTypesList, groupId); 
			Logger.log("create getDisbProcessingQuery updQry "+quereis+"\n"+paramsList, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
		}
		catch (Throwable t) 
		{
			Logger.log("Error while creating getDisbProcessingQuery", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
				
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			updQry 		= null;
		}	
	
		return result;
	}
	
	public int getUpdateCurrentBalNew(ArrayList txnDataOut,String rateGivAgentRate,String agentFundType,String procPartner )
	{
			int updateDisbBal=-1;
			for(int z=0;z<txnDataOut.size();z++){
									
				String currentAmountDetails="",recvCurrency="",recvCountry="",recordStatus="",rgtn="",recvUsdAmount="";
				ArrayList singleRecPerTxn = new ArrayList();
				
				try{
					singleRecPerTxn = (ArrayList)txnDataOut.get(z); 
					
					rgtn = (String)singleRecPerTxn.get(8);
					recvUsdAmount = (String)singleRecPerTxn.get(18);
					rateGivAgentRate = (String)singleRecPerTxn.get(19);
					recvCountry = (String)singleRecPerTxn.get(4);
					recvCurrency = (String)singleRecPerTxn.get(5);
					recordStatus=(String)singleRecPerTxn.get(9);
				
					if(!"".equals(rateGivAgentRate)){
						updateDisbBal = getUpdateCurrentBal("ALN",recvUsdAmount,(String)singleRecPerTxn.get(0),recvCountry,recvCurrency,"",recordStatus, procPartner, rgtn,agentFundType,rateGivAgentRate);
					}
						
					Logger.log("recv updateDisbBal  : "+updateDisbBal+"\nrateGivAgentRate:"+rateGivAgentRate, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
				}
				catch(Throwable t){
						Logger.log( "4003 Error in getUpdateCurrentBalNew  ", "AutoDisbFileDowloadDaemon.java","AutoDisbFileDowloadDaemon", t, Logger.CRITICAL,"ALN");
				}
			}
			
			return updateDisbBal;
	}
	
	public ArrayList getDlAmount(String groupId, String countryCode,String currencyCode,String procPartner)
	{
		ArrayList result   = new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
			String dealCalculatedAmount="";
			double dealAmntNew1=0;
					
					
						query.append(" Select 									");
						query.append("		a.dealcalculatedAmnt,		 		");
						query.append("		a.dealid, 		 					");
						query.append("		a.weightedAvgRate_RecvCur 		 	");
						query.append("		from GroupBankDealDetails  a,GroupAgencyRecvCountryCurrency b	");
						query.append("	WHERE 									");
						query.append("		a.groupId			=	? 					");
						query.append("	AND a.groupid = b.groupid 						");
						query.append("	and a.sellingCurrencyCode = b.currencyCode 			");
						query.append("	and a.agencyId=b.agencyId 			");
					
						//query.append("	AND a.countrycode		=	?			");
						
						query.append("	AND	a.sellingCurrencyCode		=	?			");
						query.append("	AND	a.currencycode		=	?			");
						query.append("	AND	a.recordStatus		=	'A'			");
						query.append("	AND	a.isactive			=   'Y'			");
						query.append("	AND  a.dealtype			=	'DEAL'		");
						query.append("	AND  b.agencyId 		= 	?			");
						
						//query.append("	AND a.bankid = b.bankid				");
		
						params.add(groupId);
						paramTypes.add(0);
						params.add(currencyCode);
						paramTypes.add(0);
						//params.add(countryCode);
						//paramTypes.add(0);
						params.add("USD");
						paramTypes.add(0);
						params.add(procPartner);
						paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getDlAmount"+query+"\n params::"+params+"\n result::"+result.size(), "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
			
		}	
		catch(Throwable t)
		{
			Logger.log("222 Error in getDlAmount", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params          = null;
			paramTypes      = null;
		}
		
		return result;
	}
	
	
	public ArrayList getRecvProcPartnerAgentRate(String groupId,String agencyId,String recvCountryCode,String recvCurrencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append(" SELECT										");
		query.append("	 	a.currencyRate							");
		query.append(" FROM 									    ");
		query.append(" 		GroupInterimRate a 						");
		query.append(" WHERE  										");
		query.append(" 		a.groupId = ? 					 		");
		query.append(" 	AND	a.countryCode = ? 						");
		query.append(" 	AND	a.currencyCode = ? 						");
		query.append(" 	AND	a.recordStatus = 'A' 					");
		query.append(" 	AND	a.processingPartner = ? 				");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);
		

		try
		{
			Logger.log(" query : " + query + "\n params : " + params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("result Data : " + result.size(), "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvProcPartnerAgentRate", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	
	public String getAgentFundType(String groupId,String agencyId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		String agentFundType="";
		
		query.append(" SELECT										");//
		query.append(" 		a.FUNDING_TYPE							");//2
		query.append("   FROM 									    ");
		query.append(" 		 AgencyMaster a 						");
		query.append(" WHERE  										");
		query.append(" 		a.groupId = ? 					 		");
		query.append(" 	AND	a.recordStatus = 'A' 					");
		query.append(" 	AND	a.ISACTIVE = 'Y' 						");
		query.append(" 	AND	a.agencyId = ?		  					");
	//	query.append(" 	AND a.rateFetchingType in ('API','MANUAL')	");
	//	query.append(" 	and a.remitType in('BOTH','RECV-RECEIVER')	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);
		
		try
		{
			Logger.log("params : " + params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("result Data : " + result.size(), "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
			
			if(result != null && result.size() > 0)
			{
				for(int l=0;l<result.size();l++){
				
					String[] temp2 = (String[])result.get(l);
					
					agentFundType  		= (temp2[0] == null ? "" : temp2[0]);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAgentFundType"+agentFundType, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return agentFundType;
	}
	
	public boolean getDisbProcScheduleConfigFlag(String groupId,String agencyId,String recvCountryCode,String recvCurrencyCode,String receiveModeCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		boolean flag	=	false;
		
		query.append(" SELECT										");//
		query.append(" 		a.transmissionType						");//1
		query.append("   FROM 									    ");
		query.append(" 		 GrpBankDisbProcScheduleConfig a, 		");
		query.append(" 		 AGENCYMASTER b 						");
		query.append(" WHERE  										");
		query.append(" 		a.groupId = ? 					 			");
		query.append(" 	AND	a.bankCode=cast(b.AGENCYID as varchar)		");
		query.append(" 	and b.ISACTIVE='Y' 								");
		query.append(" 	and a.ISACTIVE='Y'		  						");
		query.append(" 	and a.bankCode= ?		  						");
		query.append(" 	and a.recvCountryCode= ?		  				");
		query.append(" 	and a.recvCurrencyCode = ?		  				");
		query.append(" 	AND a.receiveModeCode=?			  				");
		query.append(" 	AND a.transmissionType in ('IMMEDIATE_PROCESSING','SCHEDULED')	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(receiveModeCode);
		paramTypes.add(0);
		
		try
		{
			Logger.log("params : " + params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("result Data : " + result.size(), "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
			
			if(result != null && result.size() > 0)
			{
				/*for(int l=0;l<result.size();l++){
					String[] temp2 = (String[])result.get(l);
					flag  = (temp2[0] == null ? "" : temp2[0]);
				}*/
				flag = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbProcScheduleConfigFlag:"+flag, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return flag;
	}
	
	public boolean getProcessedAllowd(String agentFundType,double recvAmountTotal,double dealAmt)
	{
		boolean isProcessAllowed = true;
			if(agentFundType.equalsIgnoreCase("DEAL_AGENT"))
			{
				 if(recvAmountTotal <= dealAmt)
				 {
					 isProcessAllowed = true;
				 } 
				 else
				 {
					isProcessAllowed = false; //Commented the logic - yasshashsree
				 }
			}
			else if(agentFundType.equalsIgnoreCase("RATE_AGENT"))
			{
				isProcessAllowed = true;
			}
			else{
				isProcessAllowed = false;
			}
			
		return	isProcessAllowed;
	}

	public boolean getProcessedAllowedWithDecimal(String agentFundType, BigDecimal recvAmountTotal, BigDecimal dealAmt) {
	    boolean isProcessAllowed = true;

	    if (agentFundType.equalsIgnoreCase("DEAL_AGENT")) {
 	        if (recvAmountTotal.compareTo(dealAmt) <= 0) {
	            isProcessAllowed = true;  // Allowed to process
	        } else {
	            isProcessAllowed = false; // Not allowed to process
	        }
	    } else if (agentFundType.equalsIgnoreCase("RATE_AGENT")) {
	        isProcessAllowed = true; // Always allowed for RATE_AGENT
	    } else {
	        isProcessAllowed = false; // Not allowed for any other fund type
	    }

	    return isProcessAllowed;
	}


	public ArrayList getRecvUSDDealBalance(String groupId, String agencyId,String currencyCode)
	{
		ArrayList result   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		query.append("  select 												");
		query.append("  	USDBalance,                                     ");//0
		query.append("  	weightedAvgRate_RecvCur                              ");//1
		query.append("  from GroupBankDealBalance                       ");
		query.append("  where                                               ");
		query.append("  	groupId= ?	                            ");
		query.append("  	 and agencyId= ?	                            ");
		query.append("  	 and sellingCurrencyCode =?                     ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);

		try
		{
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getRecvUSDDealBalance result : "+result.size()+"\nparams :"+params, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO, groupId);
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkRecvUSDDealBalance", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}	
							

	public void autoDisbFileDaemon(String groupId,String procPartnerAnywherPayout,String daemonStatusNew,String daemonIsActiveNew,String anyWherePayrgtn,String updatedByNew)
	{
		Logger.log("autoDisbFileDaemon >> for RGTN : "+anyWherePayrgtn,  "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO, groupId);

		
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "AUTO_DISB_FILE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("autoDisbFileDaemon() >> Exception in checking Daemon Status groupId : "+groupId,  "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("autoDisbFileDaemon >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO, groupId);
		
		if(!"".equals(procPartnerAnywherPayout) && !"".equals(daemonStatusNew) && !"".equals(daemonIsActiveNew)) {			
			
			daemonStatus=daemonStatusNew;
			daemonIsActive =daemonIsActiveNew;
		}
		
		Logger.log("************** procPartnerAnywherPayout start txn process >> Status " + daemonStatusNew + " Disb Daemon Active " + daemonIsActiveNew+"\nprocPartnerAnywherPayout:"+procPartnerAnywherPayout+"\nupdatedByNew:"+updatedByNew,  "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
			String prevStatusCode = "402";
			try
			{
				txnData  = getDisbFileMakerRecords(groupId,prevStatusCode,anyWherePayrgtn);

				Logger.log("After getting data from getDisbFileMakerRecords()", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
			}
			
			Logger.log("before if check txnData size :"+txnData, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO,groupId);	
			
			if(txnData != null &&  txnData.size() > 0)
			{
				
				
				for(int x = 0; x < txnData.size(); x++) //FOR LOOP INTERATION STARTED
				{	
					String [] temp		= (String [])txnData.get(x);
					
					String dateDiff="",recCount = "",dateFrom = "", dateTo= "", bankName="", sendCountry = "", sendCurrency = "", recvCountry = "", recvCurrency = "",recvDelvMode="",procPartner="",processingPartner="", recvModeCode = "", rgtn = "", recordStatus = "", status = "", amount = "", sendUserId= "", sendLoginId = "", rec = "", formId = "", msg = "",rgtnAcceptList="",currentAmountDetails="",agentFundType="",recvamount="",isAnywherePayout="";
					boolean isTransactionAllowed=true;

					rgtn			= temp[0] == null ? "" : temp[0];
					sendUserId		= temp[2] == null ? "" : temp[2];
					sendLoginId		= temp[3] == null ? "" : temp[3];
					sendCountry		= temp[7] == null ? "" : temp[7];
					sendCurrency	= temp[8] == null ? "" : temp[8];
					recvCountry		= temp[15] == null ? "" : temp[15];
					recvCurrency	= temp[16] == null ? "" : temp[16];
					recvModeCode	= temp[19] == null ? "" : temp[19];
					prevStatusCode	= prevStatusCode;
					status			= "152";
					recordStatus	= temp[32] == null ? "" : temp[32];
					amount			= temp[18] == null ? "" : temp[18];
					recvamount		= temp[17] == null ? "" : temp[17];
					procPartner		= temp[44] == null ? "" : temp[44];
					isAnywherePayout= temp[45] == null ? "" : temp[45];

					Logger.log("in loop TXNREFNO - "+temp[35]+" :: rgtn :"+rgtn, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO,groupId);
					
					// check status is 402 and U start
					ArrayList txnRefInfo2 = new ArrayList();
					try 
					{
						txnRefInfo2 = getDisbursementPayoutDetails2((temp[35] == null ? "" : temp[35]), groupId,"");
					} 
					catch (Throwable t) {
						Logger.log("ERROR: Could Not Get Records By getDisbursementPayoutDetails2  : ", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
					}
					
					String exist = "";
					boolean byPassFlag=false;
					
					if (txnRefInfo2 != null && txnRefInfo2.size() > 0) {
						String[] temp2		= (String[]) txnRefInfo2.get(0);
						
						exist		= temp2[0] == null ? "" : temp2[0];	
					}
					
					Logger.log("exist:"+exist+"\n byPassFlag:"+byPassFlag, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
					
					if(!"".equals(exist)){
						byPassFlag=true;
						
						if(byPassFlag)
							continue;
					}
					
					ArrayList hasBothStatusesLst = new ArrayList();
					try 
					{
						// check if txn has 402-U and 402-A baoth entries , it means already gone through amendment once
						hasBothStatusesLst = getDisbursementPayoutDetails3((temp[35] == null ? "" : temp[35]), groupId,"");
						Logger.log("\n 808 getDisbursementPayoutDetails3  \n hasBothStatusesLst : " + hasBothStatusesLst.size(), "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
					} 
					catch (Throwable t) {
						Logger.log("ERROR: Could Not Get Records By getDisbursementPayoutDetails3  : ", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
					}
						int hasBothStatuses = 0;
						if (hasBothStatusesLst != null && hasBothStatusesLst.size() > 0) {
							String[] temp3			= (String[]) hasBothStatusesLst.get(0);		
							hasBothStatuses			= temp3[0] == null ? 0 : Integer.parseInt(temp3[0]);
						}
						
						Logger.log("exist:"+exist+"\nhasBothStatuses:"+hasBothStatuses+"\n byPassFlag:"+byPassFlag, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
						
						if(hasBothStatuses == 0)
						{}else {
							byPassFlag=true;
							
							if(byPassFlag)
								continue;
						}
					
					//////////////////////////////////////// end /////////////////////
						
					boolean scheduleFlag=false;

					String autoCPPartner = EnvProperties.getValue("ALN_DISBURSEMENT_CP_AUTO_POST_PARTNER", groupId) == null ? "" : EnvProperties.getValue("ALN_DISBURSEMENT_CP_AUTO_POST_PARTNER", groupId);

					Logger.log("autoCPPartner:"+autoCPPartner+"\n procPartner:"+procPartner+"\n index condition:"+(autoCPPartner.indexOf("CP-"+procPartner)), "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);

					if(autoCPPartner.indexOf("CP-"+procPartner) >= 0)
					{
						procPartnerAnywherPayout = procPartner;
					}

					//if("Y".equals(isAnywherePayout) && "CP".equals(recvModeCode) && !"".equals(procPartnerAnywherPayout))
					if( ("CP".equals(recvModeCode) || "DTD".equals(recvModeCode) ) && !"".equals(procPartnerAnywherPayout))
					{
						procPartner = procPartnerAnywherPayout;
						scheduleFlag = true;
					}
					else
					{
						try{
								if(	!"CP".equals(recvModeCode) && !"DTD".equals(recvModeCode) )
									scheduleFlag = getDisbProcScheduleConfigFlag( groupId, procPartner, recvCountry, recvCurrency, recvModeCode);	
						}catch(Throwable t){
							Logger.log(" getDisbProcScheduleConfigFlag  : "+t, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
						}
			
						Logger.log("scheduleFlag  else: " + scheduleFlag, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
					}
					
					Logger.log("procPartner : " + procPartner+"\nisAnywherePayout:"+isAnywherePayout+"\nprocPartnerAnywherPayout:"+procPartnerAnywherPayout+"\nupdatedByNew:"+updatedByNew, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
					
					
					boolean dealAgent_RateAgentBalanceExistFlag = false;
							
					try{
							agentFundType = getAgentFundType(groupId,procPartner);
							Logger.log("agFundType: " + agentFundType, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO,groupId);
							
							dealAgent_RateAgentBalanceExistFlag = checkRecvAgentExistInDealBalance(groupId,procPartner);
							
							if(agentFundType.equalsIgnoreCase("RATE_AGENT"))
								dealAgent_RateAgentBalanceExistFlag = true; 	// for rate agent balance check not mandatory
							else{
								dealAgent_RateAgentBalanceExistFlag = dealAgent_RateAgentBalanceExistFlag;
								Logger.log("deal agent Balance exist : " + dealAgent_RateAgentBalanceExistFlag, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
							}
					
					}
					catch(Throwable t)
					{
						Logger.log("Error in dealAgent_RateAgentBalanceExistFlag:"+dealAgent_RateAgentBalanceExistFlag, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL, groupId);
					}
			
					if(groupId.equals("ALN") && !"".equals(procPartner) && dealAgent_RateAgentBalanceExistFlag && !"".equals(agentFundType) && scheduleFlag)
					{
							
							String  rateGivAgentRate= "",recvUsdAmount=""; 
							ArrayList dealAmt1 = new ArrayList();
							double dealAmt = 0;
							BigDecimal dealAmtALN = BigDecimal.ZERO;
							//double dAmt = 0;
							BigDecimal dAmt = BigDecimal.ZERO;
							ArrayList dlAmt = new ArrayList();
							String calculatedDealAmt="", dealId="",weightedAvgRate_RecvCur="0";
							//double dlAmnt=0;
							BigDecimal dlAmnt = BigDecimal.ZERO;
							ArrayList  getRateForRateGivingAgent = new ArrayList();
							try
							{
								if(agentFundType.equalsIgnoreCase("RATE_AGENT")){
										
										getRateForRateGivingAgent = getRecvProcPartnerAgentRate(groupId, procPartner, recvCountry, recvCurrency);
										Logger.log("RATE_AGENT getRateForRateGivingAgent : " + getRateForRateGivingAgent.size(), "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO,groupId);

										if(getRateForRateGivingAgent != null && getRateForRateGivingAgent.size() > 0)
										{
											for(int y=0;y<getRateForRateGivingAgent.size();y++){
											
												String[] temp_new = (String[])getRateForRateGivingAgent.get(y);
												
												rateGivAgentRate  		= (temp_new[0] == null ? "" : temp_new[0]);
												if(!"".equals(rateGivAgentRate))
													recvUsdAmount = ""+(Double.parseDouble(recvamount)/Double.parseDouble(rateGivAgentRate));
											}
											Logger.log("recvamount 2 RATE_AGENT: " + recvamount+"\nrateGivAgentRate:"+rateGivAgentRate, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO,groupId);
										}
										else{
											Logger.log("Rate not defined in bulk update rate tool for recv agent:"+processingPartner, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO,groupId);
										}
									}
									else if(agentFundType.equalsIgnoreCase("DEAL_AGENT")){

										///dealAmt  = getDealAmount(groupId,recvCountry,recvCurrency,"CORP", procPartner); 
										dealAmtALN  = getDealAmountInDecimal(groupId,recvCountry,recvCurrency,"CORP", procPartner); 
										Logger.log(" DEAL_AGENT 000 dealAmt  : "+dealAmtALN, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO); 

										try
										{
											if(agentFundType.equalsIgnoreCase("DEAL_AGENT")){
											
												dlAmt  = getDlAmount(groupId,recvCountry,recvCurrency,procPartner); 
												Logger.log(" DEAL_AGENT dlAmt  : "+dlAmt, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);  
												
												if(null != dlAmt && dlAmt.size() > 0)
												{
													for(int k = 0; k < dlAmt.size(); k++)
													{
														String [] temp1				= (String [])dlAmt.get(k);
														calculatedDealAmt			= temp1[0] == null ? "" : temp1[0];
														dealId						= temp1[1] == null ? "" : temp1[1];
														weightedAvgRate_RecvCur		= temp1[2] == null ? "0" : temp1[2];
													
												
														//dlAmnt = Double.parseDouble(calculatedDealAmt);
														try {
															dlAmnt = new BigDecimal(calculatedDealAmt);  // Convert String to BigDecimal
														} catch (NumberFormatException e) {
							 								Logger.log( "1883 Err dlAmnt BigDecimal Invalid number format:", "AutoDisbFileDowloadDaemon.java","AutoDisbFileDowloadDaemon", e, Logger.CRITICAL,groupId);
							 
														}
														Logger.log(" DEAL_AGENT 111 calculatedDealAmt  : "+calculatedDealAmt+" \n dealId  : "+dealId+"\nweightedAvgRate_RecvCur:"+weightedAvgRate_RecvCur+" :: dlAmnt  : "+dlAmnt, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);  
													}
												}
											}
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR: Could Not Get Records By getDealAmount DEAL_AGENT: ", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
										}
									}
								
							}
							catch(Throwable t)
							{	
								Logger.log( "4003 Error in getRecvProcPartnerAgentRate  ", "AutoDisbFileDowloadDaemon.java","AutoDisbFileDowloadDaemon", t, Logger.CRITICAL,groupId);
							}
							
							
							//double recvAmountTotal = 0;
							BigDecimal recvAmountTotal = BigDecimal.ZERO;  // Initialize recvAmountTotal

							ArrayList txnDataIn = new ArrayList();
							ArrayList txnDataOut = new ArrayList();
							
							txnDataIn.add(updatedByNew);//0
							txnDataIn.add(groupId);//1
							txnDataIn.add(sendCountry);//2
							txnDataIn.add(sendCurrency);//3
							txnDataIn.add(recvCountry);//4
							txnDataIn.add(recvCurrency);//5
							txnDataIn.add(recvModeCode);//6
							txnDataIn.add(prevStatusCode);//7
							txnDataIn.add(rgtn);	//8	
							txnDataIn.add(recordStatus);//9		
							txnDataIn.add(status);//10	
							txnDataIn.add(recvamount);//11
							txnDataIn.add(sendUserId);//12	
							txnDataIn.add(sendLoginId);//13

							//dAmt = Double.parseDouble(recvamount);
							boolean isProcessAllowed = true;
							int result=-1;
							try {
							    dAmt = new BigDecimal(recvamount);  // Convert String to BigDecimal
							
							//double currentAmount =0;
							BigDecimal currentAmount = BigDecimal.ZERO;
							Logger.log("step1 : recvAmountTotal :"+recvAmountTotal+" :: amount :"+amount+" dAmt: " + dAmt+" dlAmnt :"+dlAmnt+"\n currentAmountDetails "+currentAmountDetails+"\ncurrentAmount :"+currentAmount, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
							
							//recvAmountTotal = recvAmountTotal + dAmt; 
							recvAmountTotal = recvAmountTotal.add(dAmt);   

							Logger.log("step2 : recvAmountTotal :"+recvAmountTotal+" :: amount :"+amount+" dAmt: " + dAmt+" dlAmnt :"+dlAmnt+"\n currentAmountDetails "+currentAmountDetails+"\ncurrentAmount :"+currentAmount, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);

							
							//currentAmount	=	recvAmountTotal - dlAmnt;
							//currentAmount	=	dlAmnt - recvAmountTotal;
							 currentAmount = dlAmnt.subtract(recvAmountTotal);   // Subtract recvAmountTotal from dlAmnt

							Logger.log("step3 : recvAmountTotal :"+recvAmountTotal+" :: amount :"+amount+" dAmt: " + dAmt+" dlAmnt :"+dlAmnt+"\n currentAmountDetails "+currentAmountDetails+"\ncurrentAmount :"+currentAmount, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);

							currentAmountDetails =""+currentAmount;
						  
							Logger.log("step4 : recvAmountTotal :"+recvAmountTotal+" :: amount :"+amount+" dAmt: " + dAmt+" dlAmnt :"+dlAmnt+"\n currentAmountDetails "+currentAmountDetails+"\ncurrentAmount :"+currentAmount, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
							
							txnDataIn.add(currentAmountDetails);//14
							txnDataIn.add(dealId);//15
							
							if(status.equals("202"))
								rgtnAcceptList += rgtn + ","; 		
							
								txnDataIn.add("Y"); //16
							
							txnDataIn.add("ALL");//17
							txnDataIn.add(recvUsdAmount);//18
							
							txnDataIn.add(rateGivAgentRate);//19
							
							Logger.log("222 currentAmountDetails : "+currentAmountDetails+" :: recvAmountTotal: " + recvAmountTotal+"\n dAmt: "+dAmt+"\nrecvUsdAmount:"+recvUsdAmount, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
						
							txnDataOut.add(txnDataIn);
							Logger.log("txnDataIn: " + txnDataIn.size(), "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
							
							int dateDiffValue = 0;
							//dateDiffValue = Integer.parseInt(dateDiff);	///need to check from yash			
							Logger.log("dateDiff :::"+dateDiff +"dateDiffValue :: "+dateDiffValue, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);  
							
							if(dateDiffValue == 0)
								isTransactionAllowed=true;
							else if (dateDiffValue < 0) 
								isTransactionAllowed=true;
							else
								isTransactionAllowed=false;
							
							Logger.log("In If isTransactionAllowed::::"+isTransactionAllowed, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);  
							
							
							//isProcessAllowed = getProcessedAllowd(agentFundType,recvAmountTotal,dealAmt);
							isProcessAllowed = getProcessedAllowedWithDecimal(agentFundType,recvAmountTotal,dealAmtALN); 
							Logger.log(" isProcessAllowed: " + isProcessAllowed , "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
							
							
							
							if( !isProcessAllowed && agentFundType.equalsIgnoreCase("DEAL_AGENT")  )
								result = updateTxnStatusNew(txnDataOut ,procPartner);
							
							Logger.log("bal result: " + result , "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
							
							if(dlAmt.size() < 1 && agentFundType.equalsIgnoreCase("DEAL_AGENT") )
								isProcessAllowed=false;
							
							if( getRateForRateGivingAgent.size() < 1 && agentFundType.equalsIgnoreCase("RATE_AGENT") ) 
								isProcessAllowed=false;
							
							Logger.log(" dlAmt.size() : " + isProcessAllowed , "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
							
							} catch (NumberFormatException e) {
 								Logger.log( "\n 2002 Err recvamount BigDecimal Invalid number format:", "AutoDisbFileDowloadDaemon.java","AutoDisbFileDowloadDaemon", e, Logger.CRITICAL,groupId);
 
							}
							 result=-1;
							try
							{
								if(txnDataOut.size() > 0 ) //UPDATE TXN STATUS TO 152
								{
									//Logger.log(" if getDisbProcessingQuery  txnDataOut"+txnDataOut, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);  
									if(isTransactionAllowed && isProcessAllowed)
									{
										result = updateDisbFileDownloadChecker(txnDataOut,procPartner); //trsxdisbursementCntrl//byprajakta
									}
									else{
										result = -1;
									}
								}
								else
									result = -1;
							}
							catch(Throwable t)
							{
								msg = "Error: Record Not Added. " + t;
							}
							
							int updateDisbBal=-1;
						
							if(result != -1 && isTransactionAllowed && agentFundType.equalsIgnoreCase("DEAL_AGENT") && isProcessAllowed )
							{
								Logger.log(" DEAL_AGENT getUpdateCurrentBal updateDisbBal dealId "+dealId+"recordStatus "+recordStatus, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
							
								//updateDisbBal = getUpdateCurrentBal("ALN",currentAmountDetails,"-99",recvCountry,recvCurrency,dealId,recordStatus, procPartner, rgtn,agentFundType,weightedAvgRate_RecvCur);
								updateDisbBal = getUpdateCurrentBal("ALN",""+dAmt,updatedByNew,recvCountry,recvCurrency,dealId,recordStatus, procPartner, rgtn,agentFundType,weightedAvgRate_RecvCur);
								Logger.log(" DEAL_AGENT updateDisbBal  : "+updateDisbBal, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
								 
							}

							if(result != -1 && isTransactionAllowed && agentFundType.equalsIgnoreCase("RATE_AGENT") && isProcessAllowed )
							{
									try{
											updateDisbBal=-1;
											if( !"".equals(rateGivAgentRate) )
												updateDisbBal = getUpdateCurrentBalNew(txnDataOut,rateGivAgentRate,agentFundType,procPartner);
									}
									catch(Throwable t){
											Logger.log( "4003 Err getUpdateCurrentBalNew RATE_AGENT ", "AutoDisbFileDowloadDaemon.java","AutoDisbFileDowloadDaemon", t, Logger.CRITICAL,groupId);
									}
							}

							
							/*
							if(result == 1 && isTransactionAllowed && isProcessAllowed && scheduleFlag && updateDisbBal != -1 )	
							{
								Logger.log(" getDisbProcessingQuery  ", "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
							
								int resultDisbProc = -1;
								
								try{
										resultDisbProc = getDisbProcessingQuery("ALN",sendUserId,rgtn,"P",procPartner,"-99"); 
										Logger.log(" resultDisbProc scheduleFlag : "+resultDisbProc, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
										
										if( resultDisbProc != -1 ) /// to update status 202
											resultDisbProc = updateTxnStatus(txnDataOut,"202",groupId); 
										Logger.log(" resultDisbProc  : "+resultDisbProc, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
										
										
										com.api.remitGuru.component.util.EventHandler eh = new com.api.remitGuru.component.util.EventHandler();

										eh.setGroupId("ALN");
										eh.setUserId((String)txnDataIn.get(12));
										eh.setLoginId((String)txnDataIn.get(13));
										eh.setRgtn(rgtn);	//RGTN
										eh.setEventName("ALN_TXN_203_SMS");
										eh.raiseEvent();
										
								}
								catch(Throwable t){
									Logger.log(" getDisbProcessingQuery err  : "+t, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", t, Logger.CRITICAL);
								}
							}
								*/
							
							if(result == -1 && isTransactionAllowed && isProcessAllowed)
							{
								int revertResult = -1;
								revertResult = getDelDisbFileGen("ALN",status); 
								Logger.log(" getDisbProcessingQuery revertResult  : "+revertResult, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
									
							}
							
							// to revert txn to 402 if fail
							//delete from  DisbursementFileGenerationDtls where rgtn=?
							//update TransactionStatusDetails set statuscode='402' where rgtn=?
							//delete from DISBPARTNERPROCESSINGQUEUE where groupId='ALN' and disbProcId='134';
					}
					else{
						Logger.log("  procPartner not valid  : "+procPartner, "AutoDisbFileDowloadDaemon.java", "AutoDisbFileDowloadDaemon", null, Logger.INFO);
					}
					
				}//FOR LOOP INTERATION ENDED
			}
		}
	}
	 


	public static void main(String[] args) {
		AutoDisbFileDowloadDaemon daemon = new AutoDisbFileDowloadDaemon();
		daemon.autoDisbFileDaemon("ALN","","","","","-7");
	}

	public void processDaemon() {
		String daemon = "0";

		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();

		String datetime = bartDateFormat.format(currdt);
	}

}
