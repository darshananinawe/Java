package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class WizzFinancialIntegration implements Serializable{

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	public WizzFinancialIntegration(){
	
		repository = new SQLRepository();
	}	
	
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName)
	{
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		HashMap<String,String> propMap = new HashMap<String,String>();
		
		try
		{
			query.append(" SELECT                        			");
			query.append("		b.propName,			 				");//0
			query.append("		b.propVal,			 				");//1
			query.append("		b.isConnProperty,		         	");//2
			query.append("		b.isConstant	         			");//3
			query.append(" FROM							 			");
			query.append("		Integrations a, IntegrationPropDtls b	");
			query.append(" WHERE					     			");
			query.append("		a.groupId = ?	         			");
			query.append("	AND	a.apiName = ?	         			");
			query.append("	AND	a.intgId = b.intgId		         	");
			query.append("	AND	a.isActive = 'Y'	         		");
			query.append("	AND	b.isActive = 'Y'	         		");

			params.add(groupId);
			paramTypes.add(0);
			params.add(apiName.toUpperCase());
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getApiPropDetails", "WizzFinancialIntegration.java", "WizzFinancialIntegration", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		RGUtil.decryptRowData(result ,1);
		
		if(null != result && result.size() > 0)
		{
			for(int i=0; i<result.size(); i++)
			{
				String temp[] = (String[]) result.get(i);
				String propName = "", propValue = "";
				propName 	= (temp[0] == null ? "" : temp[0]);
				propValue 	= (temp[1] == null ? "" : temp[1]);
				
				propMap.put(propName, propValue);
			}
		}
		
		return propMap;
	}
	
	public int insertWizzApiDetails(ArrayList<String> exRateData) {
		Logger.log("1st come to the insertWizzApiDetails ; cannot fetch currentdatetime1",
                "WizzFinancialIntegration.java", "insertWizzApiDetails", null,
                Logger.CRITICAL, "NULL_GROUPID1");
	    ArrayList<Object> params = new ArrayList<>();
	    ArrayList<Integer> paramTypes = new ArrayList<>();
	    StringBuffer insQry = new StringBuffer();
	    int insertResult = -1;		
	    Logger.log("inside insertWizzApiDetails before currentdatetime fetch  ",  "WizzFinancialIntegration.java", 
                "insertWizzApiDetails", null,  Logger.CRITICAL,   (exRateData == null ? "exRateData=null" : exRateData.toString()));
	    
	    String currentdatetime = null;
	    try {
	        if (exRateData == null || exRateData.isEmpty() || exRateData.get(0) == null) {
	            Logger.log("groupId is null or missing; cannot fetch currentdatetime",
	                "WizzFinancialIntegration.java", "insertWizzApiDetails", null,
	                Logger.CRITICAL, "NULL_GROUPID");
	        } else {
	        	 currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
	        }
	    } catch (Throwable tt) {
	        Logger.log("Exception while fetching currentdatetime",
	            "WizzFinancialIntegration.java",
	            "insertWizzApiDetails",
	            tt,
	            Logger.CRITICAL,
	            (exRateData == null ? "null" : exRateData.get(0))
	        );
	    }
	    try {		
	    	Logger.log(" INSERT INTO wizzFinancialAPIReqRes started",  "WizzFinancialIntegration.java", 
	                   "insertWizzApiDetails", null,  Logger.CRITICAL,  exRateData.get(0));
	    	
	        insQry.append(" INSERT INTO wizzFinancialAPIReqRes (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			createdBy,						");//4
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//5	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//createdBy	 4
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 5
			
            String userId1 = exRateData.get(1) == null ? "" : (String)exRateData.get(1);
			
			params.add((String)exRateData.get(0));  //groupId
			paramTypes.add(0);
			params.add(userId1);                    //(String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)exRateData.get(2));  //requestType
			paramTypes.add(0);
			params.add((String)exRateData.get(3));  //apiRequest
			paramTypes.add(0);
			params.add((String)exRateData.get(1));  //userId
			paramTypes.add(0);
			params.add((String)exRateData.get(4));  //createdUlId
			paramTypes.add(0);

	        Logger.log("params filling done ",  "WizzFinancialIntegration.java", 
	                   "insertWizzApiDetails", null,  Logger.CRITICAL,  params.toString());

	        if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType(exRateData.get(0)))) {
	            insertResult = repository.retrieveIdentityOracle(
	                insQry, params, paramTypes, exRateData.get(0), new String[] { "EXRATEID" }
	            );
	        } else if ("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType(exRateData.get(0)))) {
	            insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, exRateData.get(0), new String[] { "wizzId" });
	        } else {
	        	 Logger.log("before insert in db",  "WizzFinancialIntegration.java", 
		                   "insertWizzApiDetails", null,  Logger.CRITICAL,  insQry.toString());
	            insertResult = repository.retrieveIdentity(insQry, params, paramTypes, exRateData.get(0));
	        }

	    } catch (Throwable t) {
	        insertResult = -1;
	        Logger.log("Error in insertWizzApiDetails2", "WizzFinancialIntegration.java", "insertWizzApiDetails", t, Logger.CRITICAL, exRateData.get(0));
	    } finally {
	        insQry = null;
	        params = null;
	        paramTypes = null;
	    }
	    return insertResult;
	}
	
	public int updateWizzApiDetails(ArrayList<String> exRateData) {
	    ArrayList<Object> params = new ArrayList<>();
	    ArrayList<Integer> paramTypes = new ArrayList<>();
	    StringBuffer updQry = new StringBuffer();
	    int updateResult = -1;
	    String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime(exRateData.get(0));

	    try {
	    	
	    	Logger.log("updateWizzApiDetails() started", 
	                   "WizzFinancialIntegration.java", 
	                   "updateWizzApiDetails", 
	                   null, Logger.CRITICAL, exRateData.get(0));
	    	
	    	updQry.append("UPDATE wizzFinancialAPIReqRes SET ");
	        updQry.append("apiResponse = ?, ");
	        updQry.append("status = ?, ");
	        updQry.append("updatedDate = ").append(currentdatetime).append(", ");
	        updQry.append("updatedUlId = ? ");
	        updQry.append("WHERE wizzId = ? AND groupId = ?");

	        params.add(exRateData.get(2)); // apiResponse
	        paramTypes.add(0);
	        params.add(exRateData.get(3)); // status
	        paramTypes.add(0);
	        params.add(exRateData.get(4)); // updatedUlId
	        paramTypes.add(0);
	        params.add(exRateData.get(1)); // wizzId
	        paramTypes.add(0);
	        params.add(exRateData.get(0)); // groupId
	        paramTypes.add(0);

	        Logger.log("Update query prepared: " + updQry.toString(), 
	                   "WizzFinancialIntegration.java",  "updateWizzApiDetails",  null, Logger.CRITICAL, exRateData.get(0));
	        Logger.log("Params: " + params.toString(), 
	                   "WizzFinancialIntegration.java",  "updateWizzApiDetails",  null, Logger.CRITICAL, exRateData.get(0));
	        
	        updateResult = repository.executeQuery(updQry, params, paramTypes, exRateData.get(0));
	        
	        Logger.log("Update executed successfully. Rows affected: " + updateResult, 
	                   "WizzFinancialIntegration.java",  "updateWizzApiDetails",  null, Logger.CRITICAL, exRateData.get(0));

	    } catch (Throwable t) {
	        Logger.log("Error in updateWizzApiDetails", 
	            "WizzFinancialIntegration.java", 
	            "updateWizzApiDetails", 
	            t, Logger.CRITICAL, exRateData.get(0));
	        updateResult = -1;
	    } finally {
	        updQry = null;
	        params = null;
	        paramTypes = null;
	    }
	    Logger.log("updateWizzApiDetails() ended with result: " + updateResult, 
	               "WizzFinancialIntegration.java",  "updateWizzApiDetails",  null, Logger.CRITICAL, exRateData.get(0));
	    return updateResult;
	}


	
}
