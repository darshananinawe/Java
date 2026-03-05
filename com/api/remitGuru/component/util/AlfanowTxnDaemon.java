package com.api.remitGuru.component.util;

import java.util.ArrayList;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.AlfanowDaemonsController;


public class AlfanowTxnDaemon {
	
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
			Logger.log("Error in checkDaemonStatus", "AlfanowTxnDaemon.java", "AlfanowTxnDaemon", t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}

    AlfanowDaemonsController alfanowDaemon;
    SQLRepository repository;
    
    public void AlfanowTxnDaemon(String groupId) {
        alfanowDaemon = new AlfanowDaemonsController();
    	repository = new SQLRepository();
        
        ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try {
			daemonResult = checkDaemonStatus(groupId, "TXN_COUNT_DAEMON");
		} catch (Exception e) {
			Logger.log("TXN_COUNT_DAEMON () >> Exception in checking Daemon Status groupId : " + groupId, "AlfanowTxnDaemon.java", "AlfanowTxnDaemon", e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && daemonResult.size() > 0) {
			for (int i = 0; i < daemonResult.size(); i++) {
				String temp[] = (String[]) daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}
		
		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) {
	        try {	        	
				alfanowDaemon.callGetTxnHistoryCount(groupId, 120);	
				
				alfanowDaemon.compalianceTxnAlertSms(groupId, 120);	
				
	        } catch (Throwable e) {
				// TODO Auto-generated catch block
				Logger.log("Error in checkDaemonStatus", "AlfanowTxnDaemon.java", "AlfanowTxnDaemon", e, Logger.CRITICAL, groupId);
			}
		}
    
    }

}
