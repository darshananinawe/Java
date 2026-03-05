package com.api.remitGuru.component.domain;


import java.io.Serializable;
import java.util.ArrayList;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;


public class ProcessingPartner implements Serializable{

	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	/**
	 *	Default no parameter constructor
	 */

	public ProcessingPartner(){

		repository = new SQLRepository();
	}
	
	public ArrayList getCntCurProcessingPartnerDtls(ArrayList cntCurDtls)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT									");
		query.append(" 		groupId,							");//0
		query.append(" 		countryCode,						");//1		
		query.append(" 		currencyCode,						");//2
		query.append(" 		recvMode,							");//3
		query.append(" 		procPartner, 						");//4
		query.append("		isActive							");//5
		query.append(" FROM 									");
		query.append(" 		GrpCntCurProcPartner  				");
		query.append(" WHERE 									");
		query.append("  	 groupId = ?						");
		query.append(" AND	countryCode	= ?						");
		
		if(null != (String)cntCurDtls.get(2) && !"".equals((String)cntCurDtls.get(2)))
		{
			query.append(" AND	currencyCode= ?						");
		}
		query.append(" AND	recvMode	= ?						");
		
		if(cntCurDtls.size() > 4)
			query.append(" AND	isActive	= ?						");
		
		if(cntCurDtls.size() > 5 && !((String)cntCurDtls.get(5)).equals(""))
			query.append(" AND	procPartner	= ?						");
		
		params.add((String)cntCurDtls.get(0)); //groupid
		paramTypes.add(0);
		params.add((String)cntCurDtls.get(1)); //countrycode
		paramTypes.add(0);
		if(null != (String)cntCurDtls.get(2) && !"".equals((String)cntCurDtls.get(2)))
		{
			params.add((String)cntCurDtls.get(2)); //currencycode
			paramTypes.add(0);
		}
		params.add((String)cntCurDtls.get(3)); //recvmode
		paramTypes.add(0);
		
		if(cntCurDtls.size() > 4)
		{
			params.add((String)cntCurDtls.get(4)); //isActive
			paramTypes.add(0);
		}
		
		if(cntCurDtls.size() > 5 && !((String)cntCurDtls.get(5)).equals(""))
		{
			params.add((String)cntCurDtls.get(5)); //procPartner
			paramTypes.add(0);
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)cntCurDtls.get(0));
			
			Logger.log(" getCntCurProcessingPartnerDtls query :"+query + "\n params :" +params+ "\n result :" +result.size(), "ProcessingPartner.java", "ProcessingPartner", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getCntCurProcessingPartnerDtls", "ProcessingPartner.jsp", "ProcessingPartner", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public String getProcPartnerFromRGTN(String groupId, String rgtn)
	{
		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String procPartner 					= "";
		
		query.append(" SELECT				  		");
		query.append("		PROCESSINGPARTNER		");
		query.append("	FROM				 		");	
		query.append("		Transactions	 	 	");
		query.append("	WHERE				  		");
		query.append("		sendGroupId = ?		  	");
		query.append("	AND	rgtn = 	?		  		");
		

		params.add(groupId.toUpperCase());//0 groupId
		paramTypes.add(0);
		params.add(rgtn); //1 RTGN
		paramTypes.add(0);
						
		try
		{
			//Logger.log("getUserId"+query, "RGUser.java", "User", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			if(result != null && result.size()>0)
			{
				String[] userIdData = (String[]) result.get(0);
				procPartner = userIdData[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in ProcessingPartner", "ProcessingPartner.java", "ProcessingPartner", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return procPartner;
	}
	
	public ArrayList getMapErrorCodeFromProcPartnerError(ArrayList cntCurDtls)
	{
		
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		try
		{	
			if (null != cntCurDtls.get(2) && !"".equalsIgnoreCase((String)cntCurDtls.get(2)))
		    {
		        query.append(" SELECT 						");
		        query.append(" DRErrorCode, 				");
		        query.append(" DRErrorDesc 					");
		        query.append(" FROM 						");
		        query.append(" procPartnerErrorCodeMap 		");
		        query.append(" WHERE 						");
		        query.append(" groupId = ? 					");
		        query.append(" AND ProcessingPartner = ? 	");
		        query.append(" AND ProcPartnerErrorCode = ? ");
		        query.append(" AND isActive = 'Y' 			"); 
	
		        params.add((String)cntCurDtls.get(0)); // Add groupId
		        paramTypes.add(0); 
		        params.add((String)cntCurDtls.get(1)); // Add ProcessingPartner
		        paramTypes.add(0);
		        params.add((String)cntCurDtls.get(2)); // Add ProcPartnerErrorCode
		        paramTypes.add(0);
	
		        result = repository.getRepositoryItems(query, params, paramTypes, (String)cntCurDtls.get(0));
		       
		        if (result == null || result.isEmpty()) 
		        {
		            query.setLength(0); // Clear the StringBuffer for the next query
		            
		            query.append(" SELECT 				   ");
		            query.append(" DRErrorCode,			   ");
		            query.append(" DRErrorDesc 			   ");
		            query.append(" FROM 				   ");
		            query.append(" procPartnerErrorCodeMap ");
		            query.append(" WHERE 				   ");
		            query.append(" groupId = ? 			   ");
		            query.append(" AND ProcessingPartner = ? 	");
		            query.append(" AND isDefault = 'Y'     "); 

		            params.clear(); // Clear the previous parameters
		            paramTypes.clear(); 

		            params.add((String)cntCurDtls.get(0)); 
		            paramTypes.add(0); 
		            params.add((String)cntCurDtls.get(1)); // Add ProcessingPartner
			        paramTypes.add(0);

		            result = repository.getRepositoryItems(query, params, paramTypes, (String)cntCurDtls.get(0));
		        }
		    } 
		    else
		    {
		    	query.append(" SELECT 					");
		        query.append(" DRErrorCode, 			");
		        query.append(" DRErrorDesc 				");
		        query.append(" FROM 					");
		        query.append(" procPartnerErrorCodeMap 	");
		        query.append(" WHERE 					");
		        query.append(" groupId = ? 				");
		        query.append(" AND ProcessingPartner = ?");
		        query.append(" AND isDefault = 'Y' 		"); 
	
		        params.add((String)cntCurDtls.get(0)); // Add groupId
		        paramTypes.add(0); 
		        params.add((String)cntCurDtls.get(1)); // Add ProcessingPartner
		        paramTypes.add(0);
	
		        result = repository.getRepositoryItems(query, params, paramTypes, (String)cntCurDtls.get(0));
		    }
		} 
		catch (Throwable t) 
		{
		    Logger.log("Error in getMapErrorCodeFromProcPartnerError", "ProcPartnerErrorMap.java", "ProcPartnerErrorMap", t, Logger.CRITICAL, (String)cntCurDtls.get(0));
		} 
		finally
		{
		    query = null;
		    params = null; 
		    paramTypes = null; 
		}
		return result;
	}
	
	public ArrayList getErrorCodeMapDetailsData(String groupId, String procPartner, String errorCode,String errorDesc)
	{
		
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		 try
		   {		
			        query.append(" SELECT 						");
			        query.append(" DRErrorCode, 				");//0
			        query.append(" DRErrorDesc, 				");//1
			        query.append(" ProcPartnerErrorCode, 		");//2
			        query.append(" ProcPartnerErrorDesc, 		");//3
			        query.append(" ProcessingPartner, 			");//4
			        query.append(" isactive 					");//5
			        query.append(" FROM 						");
			        query.append(" procPartnerErrorCodeMap 		");
			        query.append(" WHERE 						");
			        query.append(" groupId = ? 					");
					
			        params.add(groupId); // Add groupId
			        paramTypes.add(0); 
			        
					if(null != procPartner && !"".equals(procPartner))
					{
						 query.append(" AND ProcessingPartner = ? 	");
						 params.add(procPartner); // Add ProcessingPartner
					     paramTypes.add(0);
					}
					if (null != errorCode && !"".equals(errorCode))
					{
						 query.append(" AND ProcPartnerErrorCode = ? ");
						 params.add(errorCode); // Add ProcPartnerErrorCode
					     paramTypes.add(0);
						
					}
					if (null != errorDesc &&!"".equals(errorDesc))
					{
						 query.append(" AND ProcPartnerErrorDesc = ? ");					
						 params.add(errorDesc); // Add ProcPartnerErrorDesc
					     paramTypes.add(0);
					}
				  
					result = repository.getRepositoryItems(query, params, paramTypes,groupId );  			        
		   	}
		 	catch (Throwable t) 
		   	{
			
		 		Logger.log("Error in getErrorCodeMapDetails", "ProcPartnerErrorMap.java", "ErrorCodeMap", t, Logger.CRITICAL, groupId);
		   	} 
			finally
			{
				query = null;
				params = null; 
				paramTypes = null; 
			}
		return result;
	}
	
	public ArrayList getAllProcessingPartnerRate(ArrayList cntCurDtls)
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		try
		{	
		    {
				query.append(" SELECT									");
				query.append(" 		procPartner							");
				query.append(" FROM 									");
				query.append(" 		GrpCntCurModeProcPartnerMap  		");
				query.append(" WHERE 									");
				query.append("  	 groupId = ?			AND			");
				query.append("  	 countryCode = ?	    AND			");
				query.append("  	 currencyCode = ?	    AND			");
				query.append("  	 recvMode = ?		    AND			");
				query.append("  	 isActive = 'Y'						");
				
				params.add((String)cntCurDtls.get(0));//groupId
				paramTypes.add(0);
				params.add((String)cntCurDtls.get(1));//countryCode
				paramTypes.add(0);
				params.add((String)cntCurDtls.get(2));//currencyCode
				paramTypes.add(0);
				params.add((String)cntCurDtls.get(3));//recvMode
				paramTypes.add(0);
			  
		        result = repository.getRepositoryItems(query, params, paramTypes, (String)cntCurDtls.get(0));
		    
		    } 
		} 
		catch (Throwable t) 
		{
		    Logger.log("Error in getAllProcessingPartnerRate", "ProcessingPartner.java", "ProcessingPartner", t, Logger.CRITICAL, (String)cntCurDtls.get(0));
		} 
		finally
		{
		    query = null;
		    params = null; 
		    paramTypes = null; 
		}
		return result;
	}
}
