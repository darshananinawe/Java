package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class TreasuryRateFetchDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");

	RGUtil rgUtil = new RGUtil();

	public void callFetchRateDaemon(String groupId) {
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		try {
			daemonResult = checkDaemonStatus(groupId, "TREASURY_RATE_FETCH_DAEMON");
		} catch (Exception e) {
			Logger.log("RATE_FETCH_DAEMON () >> Exception in checking Daemon Status groupId : " + groupId, "TreasuryRateFetchDaemon.java", "TreasuryRateFetchDaemon", e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && daemonResult.size() > 0) {
			for (int i = 0; i < daemonResult.size(); i++) {
				String temp[] = (String[]) daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("TREASURY_RATE_FETCH_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "TreasuryRateFetchDaemon.java", "TreasuryRateFetchDaemon", null, Logger.INFO, groupId);

		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) {

			try {
				TreasuryRateIntegrations integrations = new TreasuryRateIntegrations();
				ArrayList<String> requestData = new ArrayList<>();
				requestData.add(groupId);
				requestData.add("-9");
				integrations.getRateDetails(requestData);
			} catch (Throwable t) {
				Logger.log("4003 Error in calling rateFetchIntegration()  ", "TreasuryRateFetchDaemon.java", "TreasuryRateFetchDaemon", t, Logger.CRITICAL, groupId);
			}

		} else {
			Logger.log("rateFetchIntegration Daemon Status :" + daemonStatus + ": Payment Daemon Active :" + daemonIsActive, "TreasuryRateFetchDaemon.java", "TreasuryRateFetchDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "TreasuryRateFetchDaemon.java", "TreasuryRateFetchDaemon", t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}

	public static void main(String[] args) {
		TreasuryRateFetchDaemon daemon = new TreasuryRateFetchDaemon();
		daemon.processDaemon();
	}

	public void processDaemon() {
		String daemon = "0";

		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();

		String datetime = bartDateFormat.format(currdt);

		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");

		try {
			if (!activeGroupIds.equals("")) {
				String[] grpArr = activeGroupIds.split(",");
				for (int i = 1; i < grpArr.length; i++) {
					if ("BT".equals((String) grpArr[i]) || "BPI".equals((String) grpArr[i]) || "SDD".equals((String) grpArr[i]) || "MBME".equals(((String)grpArr[i]))) {
						Logger.log("Daemon started at : " + datetime + " for groupId : " + ((String) grpArr[i]), "TreasuryRateFetchDaemon.java", "TreasuryRateFetchDaemon", null, Logger.INFO, ((String) grpArr[i]));
						TreasuryRateFetchDaemon rateFetchDaemon = new TreasuryRateFetchDaemon();
						rateFetchDaemon.callFetchRateDaemon((String) grpArr[i]);
					}
				}
			}
		} catch (Throwable t) {
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "TreasuryRateFetchDaemon.java", "TreasuryRateFetchDaemon", t, Logger.CRITICAL);
		}
	}

}
