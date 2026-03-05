package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;


public class Agency implements Serializable {

	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public Agency(){

		repository = new SQLRepository();
	}
	
	public int checkAgencyExists(String groupId,String agencyName)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result                      = 1;
		StringBuffer selectRecordQry = new StringBuffer();

		ArrayList recordData  = new ArrayList();
		try
		{
			selectRecordQry = new StringBuffer("SELECT agencyName FROM AgencyMaster WHERE groupId = ? AND agencyName = ? ");

			params.add(groupId);
			paramTypes.add(0);
			params.add(agencyName);
			paramTypes.add(0);
			
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);	
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			result = -9;
			Logger.log("Error in checkAgencyExists", "Agency.java", "Agency", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}
		return result;
	}
	
	public int createAgency(ArrayList formData)
	{
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;
		StringBuffer insQry		        = new StringBuffer();
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		int insertResult		            = -1;
		int insertResult2		            = -1;
		RGUtil rgUtil = new RGUtil();

		try
		{
			int result = checkAgencyExists((String)formData.get(0),(String)formData.get(3));
			Logger.log("checkAgencyExists result :"+result+":", "Agency,java", "Agency", null, Logger.INFO);
			String groupId = (String)formData.get(0);
			String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
			
			if (result != -9)
			{
				//for agency creation 
				insQry.append(" INSERT INTO AgencyMaster (			");
				insQry.append("	groupId,				");//0
				insQry.append("	parentAgencyId	,		");//1
				insQry.append("	agencyTypeId,			");//2
				insQry.append("	agencyName 	,			");//3
				insQry.append("	agencyDesc 	,			");//4
				
				insQry.append("	reportsTo 	,			");//5
				insQry.append("	isSelfAgent ,			");//6
				
				insQry.append("	registrationDate, 		");//
				insQry.append("	validFrom ,				");//7
				insQry.append("	validTo ,				");//8
				insQry.append("	emailid ,				");//9
				insQry.append("	mobile 	,				");//10
				insQry.append("	address1 ,				");//11
				insQry.append("	address2 ,				");//12
				insQry.append("	address3 ,				");//13
				insQry.append("	address4 ,				");//14
				insQry.append("	address5 ,				");//15
				insQry.append("	city 	,				");//16
				insQry.append("	zip 	,				");//17
				
				insQry.append("	isActive ,				");//18
				insQry.append("	createdBy,	 			");//19
				insQry.append("	createdDate, 			");//20
				insQry.append("	countryCode, 			");//21
				insQry.append("	ipAddress, 				");//22
				insQry.append("	restrictedIP, 			");//23
				insQry.append("	isLocked, 				");//24
				insQry.append("	remark,	 				");//25
				
				insQry.append("	allowIPList,	 		");//26
				insQry.append("	recvAddFlag	, 			");//27
				insQry.append("	txnBlockFlag,	 		");//28
				insQry.append("	regAuthStatus,	 		");//29
				insQry.append("	regRecordStatus,	 	");//30
				insQry.append("	regMakerRemarks,	 	");//31
				insQry.append("	regCheckerRemarks,	 	");//32
				insQry.append("	txnAuthStatus,	 		");//33
				insQry.append("	txnRecordStatus,	 	");//34
				insQry.append("	txnMakerRemarks,	 	");//35
				insQry.append("	txnCheckerRemarks,	 	");//36
				insQry.append("	uniqueIdentifierType,	");//37
				insQry.append("	uniqueIdentifierValue,	");//38
				insQry.append("	agencyDisplayName,		");//39
				insQry.append("	FLATPERCFLAG,			");//40
				insQry.append("	TXNFEE		,			");//40
				insQry.append("	isSameBank,				");//41
				insQry.append("	overDraftLimit			");//42
				
		
				insQry.append(" )   VALUES (            ");                    
				insQry.append("		? ,	   			 	");	// groupId   
				insQry.append("		? ,	   			 	");				
				//insQry.append("		? ,	   			 	");              
				insQry.append("		? ,	   			 	");              
				insQry.append("		? ,	   			 	");              
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		"+currentdatetime+" ,	");              
				
				//insQry.append("		TO_DATE(?,'YYYY-MM-DD') ,	   	");              
				//insQry.append("		TO_DATE(?,'YYYY-MM-DD') ,	   	");           
				insQry.append("		"+ rgUtil.convertDateFormat("CONVERT(VARCHAR(20),'"+(String)formData.get(7)+"', 120)",groupId) +" ,	   	");
				insQry.append("		"+ rgUtil.convertDateFormat("CONVERT(VARCHAR(20),'"+(String)formData.get(8)+"', 120)",groupId) +" ,	   	");
				
				insQry.append("		? ,	   			 	");              
				insQry.append("		? ,	   			 	");              
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");              
				insQry.append("		? ,	   			 	");              
				insQry.append("		? ,	   			 	");              
				insQry.append("		? ,	   			 	");             
				insQry.append("		? ,	   			 	");	// zip       
				insQry.append("		? ,	   			 	");              
				insQry.append("		? ,	   			 	");              
				insQry.append("		? ,	   			 	");              
				insQry.append("		"+currentdatetime+",	");                    
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? ,	   			 	");
				insQry.append("		? )	   			 	");
				
				//quries.add(insQry.toString());
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)formData.get(0));               
				paramTypes.add(0);
				params.add((String)formData.get(1));
				paramTypes.add(0);
				params.add((String)formData.get(2));
				paramTypes.add(0);
				params.add((String)formData.get(3));
				paramTypes.add(0);
				params.add((String)formData.get(4));
				paramTypes.add(0);
				params.add((String)formData.get(5));
				paramTypes.add(0);
				params.add((String)formData.get(6));
				paramTypes.add(0);
				/*params.add((String)formData.get(7));
				paramTypes.add(0);
				params.add((String)formData.get(8));
				paramTypes.add(0);*/
				params.add((String)formData.get(9));
				paramTypes.add(0);
				params.add((String)formData.get(10));
				paramTypes.add(0);
				params.add((String)formData.get(11));
				paramTypes.add(0);
				params.add((String)formData.get(12));
				paramTypes.add(0);
				params.add((String)formData.get(13));
				paramTypes.add(0);
				params.add((String)formData.get(14));
				paramTypes.add(0);
				params.add((String)formData.get(15));
				paramTypes.add(0);
				params.add((String)formData.get(16));
				paramTypes.add(0);
				params.add((String)formData.get(17));
				paramTypes.add(0);
				params.add((String)formData.get(18));
				paramTypes.add(0);
				params.add((String)formData.get(19));
				paramTypes.add(0);
				params.add((String)formData.get(20));
				paramTypes.add(0);
				params.add((String)formData.get(21));
				paramTypes.add(0);
				params.add((String)formData.get(22));
				paramTypes.add(0);
				params.add((String)formData.get(23));
				paramTypes.add(0);
				params.add((String)formData.get(24));
				paramTypes.add(0);

				params.add((String)formData.get(25));
				paramTypes.add(0);
				params.add((String)formData.get(26));
				paramTypes.add(0);
				params.add((String)formData.get(27));
				paramTypes.add(0);
				params.add((String)formData.get(28));
				paramTypes.add(0);
				params.add((String)formData.get(29));
				paramTypes.add(0);
				params.add((String)formData.get(30));
				paramTypes.add(0);
				params.add((String)formData.get(31));
				paramTypes.add(0);
				params.add((String)formData.get(32));
				paramTypes.add(0);
				params.add((String)formData.get(33));
				paramTypes.add(0);
				params.add((String)formData.get(34));
				paramTypes.add(0);
				params.add((String)formData.get(35));
				paramTypes.add(0);
				params.add((String)formData.get(36));
				paramTypes.add(0);
				params.add((String)formData.get(37));
				paramTypes.add(0);
				params.add((String)formData.get(38));
				paramTypes.add(0);
				params.add((String)formData.get(39));
				paramTypes.add(0);
				params.add((String)formData.get(40));
				paramTypes.add(0);
				params.add((String)formData.get(41));
				paramTypes.add(0);
				params.add((String)formData.get(42));
				paramTypes.add(0);
				
				//paramsList.add(params);
				//paramTypesList.add(paramTypes);
				
				try 
				{
					Logger.log("createAgency insQry "+insQry+"\n"+params, "Agency.java", "Agency", null, Logger.INFO);
					//insertResult = repository.executeBatch(quries, paramsList, paramTypesList, ((String)formData.get(0)));
					//insertResult = repository.executeQuery(insQry, params, paramTypes, ((String)formData.get(0)));
					//insertResult = repository.retrieveIdentity(insQry, params, paramTypes, ((String)formData.get(0)));
					
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)formData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes,(String)formData.get(0),new String [] { "AGENCYID" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)formData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes,(String)formData.get(0),new String [] { "agencyid" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, ((String)formData.get(0)));
					
					Logger.log(" checkAgencyExists insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult, "Agency.java", "Agency", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error while creating agency", "Agency.java", "Agency", t, Logger.CRITICAL);
					insertResult = -1;
				}
				
				//for branch creation
				Logger.log("reportsTo flag ::"+formData.get(6)+":: and insertResult(agencyId) ::"+insertResult+"::", "Agency.java", "Agency", null, Logger.INFO);
				if(insertResult != -1)
				{
					if("Y".equals((String)formData.get(6)))
					{
						insQry	= new StringBuffer();
						
						insQry.append(" INSERT INTO BranchMaster (			");
						insQry.append("	groupId,				");//0
						insQry.append("	agencyId	,			");//1
						insQry.append("	parentBranchId,			");//2
						insQry.append("	branchName 	,			");//3
						insQry.append("	branchDesc 	,			");//4
						
						insQry.append("	reportsTo 	,			");//5
						
						insQry.append("	registrationDate, 		");//
						insQry.append("	validFrom ,				");//6
						insQry.append("	validTo ,				");//7
						insQry.append("	emailid ,				");//8
						insQry.append("	mobile 	,				");//9
						insQry.append("	address1 ,				");//10
						insQry.append("	address2 ,				");//11
						insQry.append("	address3 ,				");//12
						insQry.append("	address4 ,				");//13
						insQry.append("	address5 ,				");//14
						insQry.append("	city ,					");//15
						insQry.append("	zip,					");//16
						insQry.append("	countryCode ,			");//17
						
						insQry.append("	isActive ,				");//18
						insQry.append("	createdBy,	 			");//19
						insQry.append("	createdDate, 			");
						
						insQry.append("	ipAddress, 				");//20
						insQry.append("	restrictedIP, 			");//21
						insQry.append("	isLocked, 				");//22
						insQry.append("	remark,	 				");//23
						
						insQry.append("	allowIPList, 			");//24
						insQry.append("	recvAddFlag, 			");//25
						insQry.append("	txnBlockFlag, 			");//26
						insQry.append("	regAuthStatus, 			");//27
						insQry.append("	regRecordStatus, 		");//28
						insQry.append("	regMakerRemarks,	 	");//29
						insQry.append("	regCheckerRemarks,	 	");//30
						insQry.append("	txnAuthStatus,	 		");//31
						insQry.append("	txnRecordStatus,	 	");//32
						insQry.append("	txnMakerRemarks,	 	");//33
						insQry.append("	txnCheckerRemarks,	 	");//34
						insQry.append("	uniqueIdentifierType,	");//35
						insQry.append("	uniqueIdentifierValue,	");//36
						insQry.append("	branchDisplayName,		");//37
						insQry.append("	ISDEFAULT				");//38
						
						
						insQry.append(" )   VALUES (            ");                    
						insQry.append("		? ,	   			 	");	  
						insQry.append("		? ,	   			 	");				
						insQry.append("		? ,	   			 	");              
						insQry.append("		? ,	   			 	");              
						insQry.append("		? ,	   			 	");              
						insQry.append("		? ,	   			 	");
						insQry.append("		"+currentdatetime+" ,	");              
						
						//insQry.append("		TO_DATE(?,'YYYY-MM-DD') ,	   	");
						//insQry.append("		TO_DATE(?,'YYYY-MM-DD') ,	   	");
						insQry.append("		"+ rgUtil.convertDateFormat("CONVERT(VARCHAR(20),'"+(String)formData.get(7)+"', 120)",groupId) +" ,	   	");
						insQry.append("		"+ rgUtil.convertDateFormat("CONVERT(VARCHAR(20),'"+(String)formData.get(8)+"', 120)",groupId) +" ,	   	");
				
						insQry.append("		? ,	   			 	");              
						insQry.append("		? ,	   			 	");              
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");              
						insQry.append("		? ,	   			 	");              
						insQry.append("		? ,	   			 	");              
						insQry.append("		? ,	   			 	");             
						insQry.append("		? ,	   			 	");    
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");              
						insQry.append("		? ,	   			 	");              
						insQry.append("		? ,	   			 	");
						insQry.append("		"+currentdatetime+",  "); 
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");              
						insQry.append("		? ,	   			 	");
						
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						insQry.append("		? ,	   			 	");
						
						insQry.append("		? )	   			 	");
						
						//quries.add(insQry.toString());
						
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)formData.get(0));
						paramTypes.add(0);
						params.add(""+insertResult); //agencyId
						paramTypes.add(0);
						params.add("-99");
						paramTypes.add(0);
						params.add((String)formData.get(3));
						paramTypes.add(0);
						params.add((String)formData.get(4));
						paramTypes.add(0);
						params.add((String)formData.get(5));
						paramTypes.add(0);
						/*params.add((String)formData.get(7));
						paramTypes.add(0);
						params.add((String)formData.get(8));
						paramTypes.add(0);*/
						params.add((String)formData.get(9));
						paramTypes.add(0);
						params.add((String)formData.get(10));
						paramTypes.add(0);
						params.add((String)formData.get(11));
						paramTypes.add(0);
						params.add((String)formData.get(12));
						paramTypes.add(0);
						params.add((String)formData.get(13));
						paramTypes.add(0);
						params.add((String)formData.get(14));
						paramTypes.add(0);
						params.add((String)formData.get(15));
						paramTypes.add(0);
						params.add((String)formData.get(16));
						paramTypes.add(0);
						params.add((String)formData.get(17));
						paramTypes.add(0);
						params.add((String)formData.get(20));
						paramTypes.add(0);
						params.add((String)formData.get(18));
						paramTypes.add(0);
						params.add((String)formData.get(19));
						paramTypes.add(0);
						params.add((String)formData.get(21));
						paramTypes.add(0);
						params.add((String)formData.get(22));
						paramTypes.add(0);
						params.add((String)formData.get(23));
						paramTypes.add(0);
						params.add((String)formData.get(24));
						paramTypes.add(0);

						params.add((String)formData.get(25));
						paramTypes.add(0);
						params.add((String)formData.get(26));
						paramTypes.add(0);
						params.add((String)formData.get(27));
						paramTypes.add(0);
						params.add((String)formData.get(28));
						paramTypes.add(0);
						params.add((String)formData.get(29));
						paramTypes.add(0);
						params.add((String)formData.get(30));
						paramTypes.add(0);
						params.add((String)formData.get(31));
						paramTypes.add(0);
						params.add((String)formData.get(32));
						paramTypes.add(0);
						params.add((String)formData.get(33));
						paramTypes.add(0);
						params.add((String)formData.get(34));
						paramTypes.add(0);
						params.add((String)formData.get(35));
						paramTypes.add(0);
						params.add((String)formData.get(36));
						paramTypes.add(0);
						params.add((String)formData.get(37));
						paramTypes.add(0);
						params.add((String)formData.get(38));
						paramTypes.add(0);
						params.add("Y");
						paramTypes.add(0);
						
						//paramsList.add(params);
						//paramTypesList.add(paramTypes);
						
						try 
						{
							Logger.log("createBranch insQry "+insQry+"\n"+params, "Agency.java", "Agency", null, Logger.INFO);
							insertResult2 = repository.executeQuery(insQry, params, paramTypes, ((String)formData.get(0)));
						}
						catch (Throwable t) 
						{
							Logger.log("Error while creating dummy branch for selfAgent", "Agency.java", "Agency", t, Logger.CRITICAL);
							insertResult = -1;
						}
					}
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in createAgency", "Agency.java", "Agency", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
			paramTypesList = null;
			paramsList = null;
		}
		return insertResult;
	}
	
	public ArrayList getAgencyList(String groupId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT					");
		query.append("		agencyId,			");
		query.append("		agencyName			");
		query.append(" FROM						");
		query.append("		agencyMaster		");
		query.append(" WHERE			 		");
		query.append("		groupId = ? 		");
		query.append(" AND	isActive = 'Y' 		");
		
		params.add(groupId);
		paramTypes.add(0);	

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			//Logger.log("query :"+query + "\n params :" +params+ "\n result :" +result.size(), "Agency.java", "Agency", null, Logger.DEBUG, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAgencyList", "Agency.java", "Agency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getBranchList(String groupId, String agencyId, String isActive)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT						");
		query.append("		a.branchName,		    "); 
		query.append("		a.branchDesc			"); 	
		query.append(" FROM							");
		query.append("		BranchMaster a 			");
		query.append(" WHERE					    ");
		query.append("		a.groupId = ?			");
		query.append(" AND	a.agencyId  = ? 		");
		
		if(!"".equals(isActive))
		{
			query.append(" AND	a.isActive = ?		");	
		}		 
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(agencyId.toUpperCase());
		paramTypes.add(0);
		
		if(!"".equals(isActive))
		{
			params.add(isActive.toUpperCase());
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getUserDetails"+query, "RGUser.java", "User", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAdminUserDetails", "Agency.java", "Agency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	
	public ArrayList getAgencyDts(String groupId,String agencyId, String recordStatus,String isActive)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>(); 

		
		query.append(" SELECT distinct						 ");
		query.append(" 	a.agencyId,						  "); //0
		query.append(" 	a.recordStatus,					  "); //1
		query.append(" 	a.groupId,                        "); //2
		query.append(" 	a.parentAgencyId,                 "); //3
		query.append(" 	a.agencyTypeId,                   "); //4
		query.append(" 	a.agencyName,                     "); //5
		query.append(" 	a.reportsTo,                      "); //6
		query.append(" 	a.isSelfAgent,                    "); //7
		query.append(" 	a.validFrom,                      "); //8
		query.append(" 	a.emailid,                            "); //10
		query.append(" 	a.mobile,                             "); //11
		query.append(" 	a.address1,                           "); //12
		query.append(" 	a.continent,                          "); //13
 		query.append(" 	a.zip,	                           	  "); //14
		query.append(" 	a.zoneid,                             "); //15
		query.append(" 	a.isActive,                           "); //16
 		query.append(" 	a.countryCode,                     	  "); //17
		query.append(" 	a.ipAddress,                          "); //18
		query.append(" 	a.restrictedIP,                       "); //19
		query.append(" 	a.isLocked,                           "); //20
		query.append(" 	a.remark,                             "); //21
		query.append(" 	a.recvAddFlag,                        "); //22
		query.append(" 	a.txnBlockFlag,                       "); //23
		query.append(" 	a.regAuthStatus,                      "); //24
		query.append(" 	a.regRecordStatus,                    "); //25
		query.append(" 	a.txnAuthStatus,                      "); //26
		query.append(" 	a.txnRecordStatus,                    "); //27
		query.append(" 	a.uniqueIdentifierType,               "); //28
		query.append(" 	a.uniqueIdentifierValue,              "); //29
		query.append(" 	a.isSameBank,                         "); //30
		query.append(" 	a.overDraftLimit,					  "); //31
		query.append(" 	a.isProcessingPartner	,			  "); //32
		query.append(" 	a.isDenominationRequired	,		  "); //33
		query.append(" 	a.settlementCurrency,				  "); //34
 		query.append(" 	a.createdDate 						  "); //35
 		query.append(" FROM						");
		query.append("		agencyMaster a		");
		query.append(" WHERE			 		");
		query.append("		a.groupId = ? 		");
		query.append(" AND	a.agencyId = ? 		");
		query.append(" AND	a.recordStatus = ? 	");
		query.append(" AND	a.isActive = ? 		");
		
		
		params.add(groupId);
		paramTypes.add(0);	
		params.add(agencyId);
		paramTypes.add(0);	
		params.add(recordStatus);
		paramTypes.add(0);
		params.add(isActive);
		paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			//Logger.log("query :"+query + "\n params :" +params+ "\n result :" +result.size(), "Agency.java", "Agency", null, Logger.DEBUG, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAgencyList", "Agency.java", "Agency", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}

		return result;
	}
}
