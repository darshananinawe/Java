package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class ComplianceWhitelistDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");

	public ArrayList getActiveComplianceWhitelistRuleDtls(String groupId, String whiteListType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									    ");
		query.append(" 		 businessRule,							");
		query.append("       whitelistAfterTxn,						");
		query.append(" 		 considerPrevDays,						");
		query.append("       whitelistForDays						");
		query.append(" FROM 									    ");
		query.append(" 		ComplianceWhitelistRuleMaster			");
		query.append(" WHERE 									    ");
		query.append(" 		groupId			=	?	 				");
		query.append(" AND isActive			= 'Y'			  		");
		query.append(" AND whiteListType	= ?				  		");

		params.add(groupId);
		paramTypes.add(0);
		params.add(whiteListType);
		paramTypes.add(0);

		try
		{
			Logger.log("getActiveComplianceWhitelistRuleDtls"+query + " \n params : " +params , "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveComplianceWhitelistRuleDtls", "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		return result;
	}
	
	public ArrayList getComplianceWhitelistCombinationsList (ArrayList blacklistedData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		
		query.append(" SELECT							");
		query.append("		c.loginid,					");
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");
		query.append("		COUNT(*) as txnCount,		");
		
		if (((String)blacklistedData.get(1)).equals("DC")) 
		{
			query.append("	a.recvBankName,				");
			query.append("	a.recvAccNumber				");
		}
		else if (((String)blacklistedData.get(1)).equals("MW")) 
		{
			query.append("	a.recvMobileNo, 			");
			query.append("	a.recvUniqueIdentifierValue	");
		}
		else if (((String)blacklistedData.get(1)).equals("CP")) 
		{
			query.append("	a.recvMobileNo 				");
		}
		query.append(" FROM								");
		query.append(" 		transactions a,  			");
		query.append(" 		TransactionStatusDetails b, ");
		query.append(" 		usermaster c   				");
		query.append(" WHERE							");
		query.append(" 		a.rgtn=b.rgtn				");
		query.append(" 	and a.senduserid=c.userId		");
		query.append(" 	and a.sendGroupId=c.groupId		");
		query.append(" 	and b.statusCode in ('203')		");
		query.append("  and a.sendGroupId IN ('BT','BPI','SDD','MBME') ");
		query.append("  and a.complianceRuleApplied like ?	"); // 2
		query.append(" 	and a.receiveModeCode= ?		"); //1
		query.append(" 	and a.bookingDate BETWEEN CONVERT(datetime, ? + ' 00:00',104) and CONVERT(datetime, ? + ' 23:59',104) "); //3,4
		query.append("  GROUP BY c.loginid,a.recvCountryCode,a.recvCurrencyCode,");
		if (((String)blacklistedData.get(1)).equals("DC")) 
		{
			query.append("	a.recvBankName, 			");
			query.append("	a.recvAccNumber				");
		}
		else if (((String)blacklistedData.get(1)).equals("MW")) 
		{
			query.append("	a.recvMobileNo ,			");
			query.append("	a.recvUniqueIdentifierValue	");
		}
		else if (((String)blacklistedData.get(1)).equals("CP")) 
		{
			query.append("	a.recvMobileNo 				");
		}
		query.append(" 	HAVING count(*)>= ?				"); //5
		
		params.add("%" + (String)blacklistedData.get(2) + "%"); 
		paramTypes.add(0);
		params.add((String)blacklistedData.get(1)); 
		paramTypes.add(0);
		params.add((String)blacklistedData.get(3)); 
		paramTypes.add(0);
		params.add((String)blacklistedData.get(4)); 
		paramTypes.add(0);
		params.add((String)blacklistedData.get(5)); 
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)blacklistedData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getComplianceWhitelistCombinationsList", "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", t, Logger.CRITICAL, (String)blacklistedData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int insertWhitelistCombinationDetails(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		ArrayList tfpinExists 			= new ArrayList();
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO ComplianceWhitelistMaster(  ");
			insQry.append(" groupId  ,   							");//0
			insQry.append(" loginId 			,  	 				");//1
			insQry.append(" recvCountryCode  ,   					");//2
			insQry.append(" recvCurrencyCode	  ,   				");//3
			insQry.append(" recvModeCode	 ,  					");//4
			insQry.append(" recvBankName	 ,   					");//5
			insQry.append(" recvAccountNo  ,   						");//6
			insQry.append(" recvMobileNo	 ,   					");//7
			insQry.append(" recvWalletName  ,   					");//8
			insQry.append(" businessRule  ,  						");//9
			insQry.append(" startDate  ,   							");//10
			insQry.append(" endDate 	 ,   						");//11
			insQry.append(" isActive	  ,   						");
			insQry.append("	createdBy,								");//01
			insQry.append("	createdDate,							");
			insQry.append("	createdUlId  )	VALUES	(				");//12
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,			    			");//8
			insQry.append("		      ?,							");//9
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,							");//10
			insQry.append("		      'Y',							");
			insQry.append("		      ?,			    			");//01
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");//11

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);	
			params.add((String)exRateData.get(7));
			paramTypes.add(0);
			params.add((String)exRateData.get(8));
			paramTypes.add(0);
			params.add((String)exRateData.get(9));
			paramTypes.add(0);
			params.add((String)exRateData.get(10));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(11));
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertWhitelistCombinationDetails inner catch", "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertWhitelistCombinationDetails", "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", t, Logger.CRITICAL, (String)exRateData.get(0));
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}	
	
		return insertResult;
	}
	
	public ArrayList checkWhiteListCombinationExists(ArrayList exRateData) {
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		com.api.remitGuru.component.util.dao.SQLRepository repository	= new com.api.remitGuru.component.util.dao.SQLRepository()	;

		try
		{
			selectQry.append(" SELECT							");
			selectQry.append("		loginid						");
			selectQry.append(" FROM								");
			selectQry.append(" 		ComplianceWhitelistMaster   ");
			selectQry.append(" WHERE							");
			selectQry.append("		groupId 	= ? 			");
			selectQry.append("	AND	loginid 	= ? 			");
			selectQry.append("	AND	recvCountryCode = ?			");
			selectQry.append("	AND	recvCurrencyCode = ? 		");
			selectQry.append("	AND	recvModeCode 	= ? 		");
			selectQry.append("	AND	businessRule 	= ? 		");
			
			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(9));
			paramTypes.add(0);
			
			if (((String)exRateData.get(4)).equals("DC")) 
			{
				selectQry.append("	AND recvBankName = ?			");
				selectQry.append("	AND recvAccountNo = ?			");
				
				params.add((String)exRateData.get(5));
				paramTypes.add(0);
				params.add((String)exRateData.get(6));
				paramTypes.add(0);
			}
			else if (((String)exRateData.get(4)).equals("MW")) 
			{
				selectQry.append("	AND recvMobileNo= ?				");
				selectQry.append("	AND recvWalletName= ?			");
				
				params.add((String)exRateData.get(7));
				paramTypes.add(0);
				params.add((String)exRateData.get(8));
				paramTypes.add(0);
			}
			else if (((String)exRateData.get(4)).equals("CP")) 
			{
				selectQry.append("	AND recvMobileNo =?				");
				
				params.add((String)exRateData.get(7));
				paramTypes.add(0);
			}
			selectQry.append("		AND isActive 	= 'Y' 			");

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)exRateData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in checkWhiteListCombinationExists execute query", "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkWhiteListCombinationExists ", "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", t, Logger.CRITICAL,(String)exRateData.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}	

	public void callComplianceWhitelistDaemon(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "COMP_WHITELIST_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("COMP_WHITELIST_DAEMON() >> Exception in checking Daemon Status groupId : "+groupId, "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("COMP_WHITELIST_DAEMON() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList bussinessRuleRes =new ArrayList();
			String whiteListType="WHITELIST_1";
			try
			{
				bussinessRuleRes  = getActiveComplianceWhitelistRuleDtls(groupId,whiteListType);
			}
			catch(Throwable t)
			{	
				Logger.log( "Error in getActiveComplianceWhitelistRuleDtls ()  ", "complianceWhiteListDaemon.java","complianceWhiteListDaemon", t, Logger.CRITICAL,groupId);
			}
			Logger.log("INFO: active Compliance Whitelist Rules for GROUPID : "+groupId+"-"+bussinessRuleRes.size(), "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", null, Logger.INFO,groupId);
			
			if(null!=bussinessRuleRes && bussinessRuleRes.size()>0)
			{
				for(int j = 0; j < bussinessRuleRes.size(); j++)
				{
					String businessRule="",checkPrevDays="",whitelistForDays="",WhiteTxnCheck="";
					
					String [] temp		= (String [])bussinessRuleRes.get(j);
					
					businessRule		= temp[0] == null ? "" : temp[0];
					WhiteTxnCheck		= temp[1] == null ? "" : temp[1];
					checkPrevDays		= temp[2] == null ? "" : temp[2];
					whitelistForDays	= temp[3] == null ? "" : temp[3];
					
					Logger.log("INFO: Active Whitelist Rule: "+j+")"+businessRule+",LastTxnCheck-"+WhiteTxnCheck+",LastDays-"+checkPrevDays+",WhitelistForDays-"+whitelistForDays, "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", null, Logger.INFO,groupId);

					//Find From and To Date
					
					int lastDays = Integer.parseInt(checkPrevDays);
					int nextDays = Integer.parseInt(whitelistForDays);
					
					Logger.log("INFO: Last and Next Days: "+j+")"+lastDays+",nextDays-"+nextDays, "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", null, Logger.INFO,groupId);

					SimpleDateFormat format1 = new SimpleDateFormat("dd-MM-yyyy");
					
					//fromDate
					Date date = new Date();
					Calendar c = Calendar.getInstance(); 
			    	c.setTime(date); 
			    	c.add(Calendar.DATE, -(lastDays));
			    	date = c.getTime();
			    	String fromDate = format1.format(date);
			    	
			    	//today
			    	Date date_today = new Date();
			    	Calendar d = Calendar.getInstance(); 
			    	d.setTime(date_today);
			    	d.add(Calendar.DATE, 0);
			    	date = d.getTime();
			    	String today = format1.format(date);
			    	
			    	//whitelistTillDay
			    	SimpleDateFormat format2 = new SimpleDateFormat("yyyy-MM-dd");
			    	Date date_Next = new Date();
			    	Calendar e = Calendar.getInstance(); 
			    	e.setTime(date_Next);
			    	e.add(Calendar.DATE, nextDays-1);
			    	date = e.getTime();
			    	String whiteTillDate = format2.format(date);
			    	
					Logger.log("INFO: Final Date Details "+j+")fromDate-"+fromDate+",toDate-"+today+",whiteTillDate-"+whiteTillDate, "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", null, Logger.INFO,groupId);

					String activeModeList = "DC,MW,CP";
					
					String [] modeList =  activeModeList.split(",");
					
					for(int x = 0; x < modeList.length; x++)
					{
						String recvModeCode = modeList[x];
						
						ArrayList whitelistReqData = new ArrayList();
						
						whitelistReqData.add(groupId);
						whitelistReqData.add(recvModeCode);
						whitelistReqData.add(businessRule);
						whitelistReqData.add(fromDate);
						whitelistReqData.add(today);
						whitelistReqData.add(WhiteTxnCheck);
						
						ArrayList whitelistCombRes= new ArrayList();
						
						try
						{
							whitelistCombRes  = getComplianceWhitelistCombinationsList(whitelistReqData);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getActiveComplianceWhitelistRuleDtls ()  ", "complianceWhiteListDaemon.java","complianceWhiteListDaemon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("INFO: Whitelist Combination Found for GROUPID : "+groupId+",recvModeCode:"+recvModeCode+",businessRule:"+businessRule+",Size:"+whitelistCombRes.size(), "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", null, Logger.INFO,groupId);
						
						if(null!=whitelistCombRes && whitelistCombRes.size()>0)
						{
							for(int y = 0; y < whitelistCombRes.size(); y++)
							{
								String loginId="",recvCountryCode="",recvCurrencyCode="",recvAccNo="",recvBankName="",recvMobile="",recvWalletName="",txnCount="";
								
								String [] temp2		= (String [])whitelistCombRes.get(y);
								
								loginId				= temp2[0] == null ? "" : temp2[0];
								recvCountryCode		= temp2[1] == null ? "" : temp2[1];
								recvCurrencyCode	= temp2[2] == null ? "" : temp2[2];
								txnCount			= temp2[3] == null ? "" : temp2[3];
								
								if ("DC".equalsIgnoreCase(recvModeCode))
								{
									recvBankName		= temp2[4] == null ? "" : temp2[4];
									recvAccNo			= temp2[5] == null ? "" : temp2[5];
								}
								else if ("MW".equalsIgnoreCase(recvModeCode))
								{
									recvMobile			= temp2[4] == null ? "" : temp2[4];
									recvWalletName		= temp2[5] == null ? "" : temp2[5];
								}
								else if ("CP".equalsIgnoreCase(recvModeCode))
								{
									recvMobile			= temp2[4] == null ? "" : temp2[4];
								}
								
								//insert 								
								ArrayList addWhiteListComb = new ArrayList();
								int insertResult = -1;
																
								addWhiteListComb.add(groupId);
								addWhiteListComb.add(loginId);
								addWhiteListComb.add(recvCountryCode);
								addWhiteListComb.add(recvCurrencyCode);
								addWhiteListComb.add(recvModeCode);
								addWhiteListComb.add(recvBankName);
								addWhiteListComb.add(recvAccNo);
								addWhiteListComb.add(recvMobile);
								addWhiteListComb.add(recvWalletName);
								addWhiteListComb.add(businessRule);
								addWhiteListComb.add(whiteTillDate+" "+"23:59:59.000"); //endDate
								addWhiteListComb.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //011
								
								//check already combination exits
								ArrayList whiteListCombExist = new ArrayList();
								try
								{
									whiteListCombExist  = checkWhiteListCombinationExists(addWhiteListComb);
								}
								catch(Throwable t)
								{	
									Logger.log( "4003 Error in checkWhiteListCombinationExists ()  ", "complianceWhiteListDaemon.java","complianceWhiteListDaemon", t, Logger.CRITICAL,groupId);
								}
								
								if (whiteListCombExist!=null && whiteListCombExist.size()>0)
								{
									Logger.log("INFO: Combination Already Exists in Table : "+businessRule+"-"+recvModeCode+",loginId-"+loginId+",recvCountryCode-"+recvCountryCode+",recvCurrencyCode-"+recvCurrencyCode+",txnCount-"+txnCount+",insert:"+insertResult, "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", null, Logger.INFO,groupId);
								}
								else 
								{
									try
									{
										insertResult  = insertWhitelistCombinationDetails(addWhiteListComb);
									}
									catch(Throwable t)
									{	
										Logger.log( "4003 Error in insertUpdateWhitelistDetails ()  ", "complianceWhiteListDaemon.java","complianceWhiteListDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("INFO: insertWhitelistCombinationDetails : "+businessRule+"-"+recvModeCode+",loginId-"+loginId+",recvCountryCode-"+recvCountryCode+",recvCurrencyCode-"+recvCurrencyCode+",txnCount-"+txnCount+",insert:"+insertResult, "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", null, Logger.INFO,groupId);
							
								}
							}
						}
					}
				}
			}
			else 
			{
				Logger.log("INFO: getActiveComplianceWhitelistRuleDtls is blank for GROUPID : "+groupId+"-"+bussinessRuleRes, "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", null, Logger.INFO,groupId);
			}
		}
		else
		{
			Logger.log("helloPaisaRateDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", null, Logger.INFO, groupId);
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "FircosoftContinuityWrite.java", "FircosoftContinuityWrite", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "complianceWhiteListDaemon.java", "complianceWhiteListDaemon", t, Logger.CRITICAL, groupId);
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
		ComplianceWhitelistDaemon daemon = new ComplianceWhitelistDaemon();
		daemon.processDaemon();
	}
	
	public void processDaemon()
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
					if("BT".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "complianceWhiteListDaemon.java","complianceWhiteListDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						ComplianceWhitelistDaemon compDaemon = new ComplianceWhitelistDaemon();
					
						compDaemon.callComplianceWhitelistDaemon((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "complianceWhiteListDaemon.java","complianceWhiteListDaemon", t, Logger.CRITICAL);
		}
	}
}

