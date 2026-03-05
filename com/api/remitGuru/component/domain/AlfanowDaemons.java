package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.Calendar;

import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;

public class AlfanowDaemons {
	
	String callerFileName = "AlfanowDaemons.java";
	String logFileName = "AlfanowDaemons";
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	
	public String callGetTxnHistoryCount(String groupId, int durationInMins) {
	    
		ArrayList<Object> params = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	    StringBuffer query = new StringBuffer();
	    ArrayList result = new ArrayList();
	    EventHandler eh		=	new EventHandler();

/*	    query.append("  SELECT TOP 5                                            ");
	    query.append("    t.recvCountryCode,                                    ");
	    query.append("    COUNT(*) AS transaction_count,                        ");
	    query.append("    c.country AS Country                                  ");
	    query.append("  FROM transactions t                                     ");
	    query.append("  JOIN country c ON t.recvCountryCode = c.countryCode     ");
	    query.append("  WHERE t.bookingDate >= DATEADD(MINUTE, ?, GETDATE())  	");
	    query.append("    AND t.bookingDate <= GETDATE()                        ");
	    query.append("    AND t.sendGroupId = ?                            		");
	    query.append("  GROUP BY t.recvCountryCode, c.country                   ");
	    query.append("  ORDER BY transaction_count DESC;                        ");    */
	    
	    query.append(" WITH Top5 AS (                                                                          ");
	    query.append("    SELECT TOP 5 t.recvCountryCode, COUNT(*) AS transaction_count, c.country AS Country  ");
	    query.append("    FROM transactions t                                                                  ");
	    query.append("    JOIN country c ON t.recvCountryCode = c.countryCode                                  ");
	    query.append("    JOIN TransactionStatusDetails tsd ON tsd.rgtn = t.rgtn                               ");
	    query.append("    WHERE tsd.statusCode NOT IN ('101')                                                  ");
	    query.append("      AND t.bookingDate BETWEEN DATEADD(MINUTE, ?, GETDATE()) AND GETDATE()              ");
	    query.append("      AND t.sendGroupId = ?                                                              ");
	    query.append("    GROUP BY t.recvCountryCode, c.country                                                ");
	    query.append("    ORDER BY transaction_count DESC                                                      ");
	    query.append(" )                                                                                       ");
	    query.append(" SELECT recvCountryCode, transaction_count, Country, 0 AS SortOrder FROM Top5            ");
	    query.append(" UNION ALL                                                                               ");
	    query.append(" SELECT 'OTHERS', COUNT(*), 'Others', 1                                                  ");
	    query.append(" FROM transactions t                                                                     ");
	    query.append(" JOIN TransactionStatusDetails tsd ON tsd.rgtn = t.rgtn                                  ");
	    query.append(" WHERE tsd.statusCode NOT IN ('101')                                                     ");
	    query.append("   AND t.bookingDate BETWEEN DATEADD(MINUTE, ?, GETDATE()) AND GETDATE()                 ");
	    query.append("   AND t.sendGroupId = ?                                                                 ");
	    query.append("   AND t.recvCountryCode NOT IN (SELECT recvCountryCode FROM Top5)                       ");
	    query.append(" ORDER BY SortOrder, transaction_count DESC;                                             ");


	    params.add(-durationInMins);
	    paramTypes.add(1);
	    params.add(groupId);
	    paramTypes.add(0);
	    
	    params.add(-durationInMins);
	    paramTypes.add(1);
	    params.add(groupId);
	    paramTypes.add(0);

	    try {
	        result = repository.getRepositoryItems(query, params, paramTypes, groupId);

	        int totalTxns = 0;
	        StringBuilder formatted = new StringBuilder();

	        for (Object obj : result) {
	            String[] row = (String[]) obj;
	            String countryName = row[2];
	            int txnCount = Integer.parseInt(row[1]);
	            totalTxns += txnCount;

	            if (formatted.length() > 0) {
	                formatted.append(" | ");
	            }

	            formatted.append(countryName).append(": ").append(txnCount);
	        }

	   //     java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("h:mm a");
	        
	        Calendar now = Calendar.getInstance();
	        Calendar before = (Calendar) now.clone();
	        before.add(Calendar.MINUTE, -durationInMins);

	   //     String start = sdf.format(before.getTime());
	   //     String end = sdf.format(now.getTime());

	   //   String timeRange = start + "-" + end;

	        String timeRange = formatted.toString();
	        
	        if(result != null && result.size() > 0)
			{
				
	        	eh = new EventHandler();			
				eh.setGroupId(groupId);
				eh.setMailBody(timeRange);
				eh.setEventName("ALN_TXN_CNT_SMS");
				eh.raiseEvent();				
								
			}	
	       
	        return timeRange; 

	    } catch (Throwable t) {
	        Logger.log("Error in callGetTxnHistoryCount", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
	        return "ERROR";
	    } finally {
	        params = null;
	        paramTypes = null;
	        query = null;
	    }
	}
	
	public String compalianceTxnAlertSms(String groupId, int durationInMins) {
	    
	    ArrayList<Object> params = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	    StringBuffer query = new StringBuffer();
	    ArrayList result = new ArrayList();
	    EventHandler eh = new EventHandler();

	    query.append(" SELECT COUNT(*) AS txnCount                                      ");
	    query.append(" FROM transactions t                                              ");
	    query.append(" JOIN TransactionStatusDetails tsd ON tsd.rgtn = t.rgtn           ");
	    query.append(" WHERE                                      						");
	//  query.append("  tsd.statusCode = '501' AND t.bookingDate BETWEEN DATEADD(MINUTE, ?, GETDATE())    ");
	//  query.append("  AND GETDATE()  AND                     							");
	    query.append("  tsd.recordStatus  = 'A'											");
		query.append("	AND	tsd.statusCode in ('501','151') 						    ");
	    query.append("  AND t.sendGroupId = ?                                          	");
	    
	//  params.add(-durationInMins);
	//  paramTypes.add(1);

	    params.add(groupId);
	    paramTypes.add(0);

	    try {
	        result = repository.getRepositoryItems(query, params, paramTypes, groupId);

	        int txnCount = 0;

	        if (result != null && result.size() > 0) {
	            String[] row = (String[]) result.get(0);  
	            txnCount = Integer.parseInt(row[0]);      
	        }
        
	        eh.setGroupId(groupId);
	        eh.setMailBody(String.valueOf(txnCount));   
	        eh.setEventName("ALN_COMPLIANCE_TXN_ALERT");
	        eh.raiseEvent();	       

	        return String.valueOf(txnCount);  

	    } catch (Throwable t) {
	        Logger.log("Error in compalianceTxnAlertSms", callerFileName, logFileName,
	                t, Logger.CRITICAL, groupId);
	        return "ERROR";
	    } finally {
	        params = null;
	        paramTypes = null;
	        query = null;
	    }
	}

	
	
}
