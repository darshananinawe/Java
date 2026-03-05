package com.api.remitGuru.component.util;

import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class AutoPromoDeactivationDaemon {
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	
	public ArrayList getPromoMasterList(String groupId)
	{
		ArrayList result				= new ArrayList();
		StringBuffer query				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT 						");
        query.append(" 		promoId, 				");
        query.append("	 	promoCode, 				");
        query.append(" 		endDate 				");
        query.append(" FROM PromoMaster 			");
        query.append(" WHERE 						");
        query.append(" 		isActive = 'Y' 			");
        query.append(" AND  endDate < GETDATE() - 1	");
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("getPromoMasterList query : " + query + "\n Result : "+result.size(), "AutoPromoDeactivationDaemon.java", "AutoPromoDeactivationDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in select getPromoMasterList", "AutoPromoDeactivationDaemon.java", "AutoPromoDeactivationDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query		= null;
			params		= null;
			paramTypes	= null;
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
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "AutoPromoDeactivationDaemon.java", "AutoPromoDeactivationDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	private int updatePromoData(String groupId, String promoId) 
	{
		ArrayList promoResult   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();
		int updResult = -1;

		query.append(" UPDATE						");
		query.append("		PromoMaster				");
		query.append("		SET isActive = 'N'		");
		query.append(" WHERE						");
		query.append(" 		promoId = ?				");
		
		params.add(promoId);
		paramTypes.add(0);

		try
		{
			updResult = repository.executeQuery(query, params, paramTypes, groupId);
			
			Logger.log("updatePromoData query : " + query + "\n Params : "+params+ "\n updResult : "+updResult, "AutoPromoDeactivationDaemon.java", "AutoPromoDeactivationDaemon", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updatePromoData", "AutoPromoDeactivationDaemon.java", "AutoPromoDeactivationDaemon", t, Logger.CRITICAL, groupId);
		}
		return updResult;
	}

	
	public void callForAutoPromoDeactivationDaemons(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "PROMO_DEACTIVATION_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("PROMO_DEACTIVATION >> Exception in checking Daemon Status groupId : "+groupId, "AutoPromoDeactivationDaemon.java", "AutoPromoDeactivationDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("PROMO_DEACTIVATION_DAEMON " + daemonStatus + " daemonIsActive " + daemonIsActive, "AutoPromoDeactivationDaemon.java", "AutoPromoDeactivationDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
            ArrayList promoList =  new ArrayList();
            
            promoList = getPromoMasterList(groupId);
            
            Logger.log("promoList size is :" + promoList.size(),"AutoPromoDeactivationDaemon.java", "AutoPromoDeactivationDaemon", null, Logger.INFO, groupId);
            
            if (promoList != null && !promoList.isEmpty()) 
            {
                for (int j = 0; j < promoList.size(); j++) 
                {
                    String[] temp = (String[]) promoList.get(j);
                    
                    String promoId 	 = temp[0] == null ? "" : temp[0];
                    String promoCode = temp[1] == null ? "" : temp[1];
                    String endDate 	 = temp[2] == null ? "" : temp[2];
                    
					Logger.log("promoId is :" + promoId+ " promoCode is :"+promoCode + " enDate is :"+endDate,"AutoPromoDeactivationDaemon.java", "AutoPromoDeactivationDaemon", null, Logger.INFO, groupId);
                    
                    int updateResult = -1;
					
					try
                     {					
						updateResult = updatePromoData(groupId,promoId);
                     } 
                     catch (Throwable t) 
                     {
                    	  Logger.log("ERROR: Could Not Update for promoId = " + promoId,"AutoPromoDeactivationDaemon.java", "AutoPromoDeactivationDaemon",t, Logger.CRITICAL, groupId);
                     }
                      								                   						
                     Logger.log("updateResult :"+updateResult, "AutoPromoDeactivationDaemon.java","AutoPromoDeactivationDaemon", null, Logger.INFO, groupId);
                  }
               }
           }
	}
}
