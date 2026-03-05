package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.AlfaNowIntegrationsController;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;

public class AlfaNowPayoutAgentDeamon {

	SQLRepository repository = new SQLRepository();

	RGUtil rgUtil = new RGUtil();
	private static final String logFileName = "AlfaNowPayoutAgentDeamon";
	private static final String callingFileName = "AlfaNowPayoutAgentSync";

	public void syncPayoutAgents(String groupId) {

		List<String[]> daemonResult = new ArrayList<>();
		String daemonStatus = "0";
		String daemonIsActive = "N";

		try {
			daemonResult = checkDaemonStatus(groupId, "ALN_PAYOUTAGENT_SYNC_DEAMON");
		} catch (Exception e) {
			Logger.log("ALN_PAYOUTAGENT_SYNC_DEAMON () >> Exception in checking Daemon Status groupId : " + groupId, callingFileName, logFileName, e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && !daemonResult.isEmpty()) {
			for (int i = 0; i < daemonResult.size(); i++) {
				String[] temp = daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("ALN_PAYOUTAGENT_SYNC_DEAMON >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, callingFileName, logFileName, null, Logger.INFO, groupId);

		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) {
			
			try {
			
			ArrayList countryCurrencyData = new ArrayList();
			String countryCode = "", CourrencyCode = "";
			
			try {
				GroupCountryCurrencyController grpCntCurCntrl =  new GroupCountryCurrencyController();
				countryCurrencyData  = grpCntCurCntrl.getGroupCountryCurrency((groupId));
			} catch (Throwable e) {
				// TODO Auto-generated catch block
				Logger.log("Error in getGroupRecvCountryCurrency", "AlfaNowService.java", logFileName, null, Logger.CRITICAL, groupId);
			}
			
			Logger.log("\n 59 ALN_PAYOUTAGENT  groupId : " + groupId + "\n countryCurrencyData :" +  countryCurrencyData.size(), callingFileName, logFileName, null, Logger.CRITICAL, groupId);
			
				if(null != countryCurrencyData && countryCurrencyData.size() > 0)
				{
					/*ArrayList<String> quries = new ArrayList<>();
					ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
					ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();*/
					
					ArrayList<Object> params		= new ArrayList<Object>();
					ArrayList<Integer> paramTypess	= new ArrayList<Integer>();
					StringBuffer query              = new StringBuffer();
					int result                = -1;
					
					query.append("DELETE FROM PayoutAgents DELETE FROM PayoutAgentBranches ");
					/*params.add(params);
					paramTypess.add(0);
					
					quries.add(query.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypess);
					
					params		= new ArrayList<Object>();
					paramTypess	= new ArrayList<Integer>();
					query       = new StringBuffer();
					
					query.append("DELETE FROM PayoutAgentBranches");
					params.add(params);
					paramTypess.add(0);
					
					quries.add(query.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypess);*/
					
					try {
						//result = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
						result = repository.executeQuery(query, params, paramTypess,groupId);
						Logger.log("\n 94 after executing query result: " + result, "AlfaNowService.java", logFileName, null, Logger.INFO,groupId);
					}
					catch(Throwable t){
						Logger.log("Error in deleting", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, groupId);
					}
					
					
					for(int x = 0; x < countryCurrencyData.size(); x++)
					{
						String [] temp	= (String [])countryCurrencyData.get(x);
						countryCode = temp[2] == null ? "" : temp[2];
						CourrencyCode = temp[4] == null ? "" : temp[4];			

						// call for get payout agents
						String payoutAgentsData="";
						
						try{
							
							Logger.log("\n 112 countryCode: " + countryCode + "\n CourrencyCode: " + CourrencyCode , "AlfaNowService.java", logFileName, null, Logger.INFO, groupId);
							
							payoutAgentsData = getPayoutAgents(groupId, countryCode, CourrencyCode);
							// Process the data
							if (payoutAgentsData == null || payoutAgentsData.isEmpty()) {
								Logger.log("\n 117 Error in getPayoutAgents \n groupId: " + groupId + "\n countryCode: " + countryCode + "\n CourrencyCode: " + CourrencyCode , "AlfaNowService.java", logFileName, null, Logger.CRITICAL, groupId);
								//return;
							}
						}
						catch (Throwable e) {
								Logger.log("Error in getPayAg", "AlfaNowService.java", logFileName, e, Logger.CRITICAL, groupId);
						}

						try{
							Logger.log("\n 126 payoutAgentsData " + payoutAgentsData +" \n groupId: " + groupId + "\n countryCode: " + countryCode + "\n CourrencyCode: " + CourrencyCode , "AlfaNowService.java", logFileName, null, Logger.CRITICAL, groupId);
							getPayoutAgentBranches(groupId, payoutAgentsData);			
						}
						catch (Throwable e) {
							Logger.log("Error in getPayoutAgentBranches", "AlfaNowService.java", logFileName, e, Logger.CRITICAL, groupId);
						}	
			
					}
				}
				Logger.log("\n 135 END LOOP " , callingFileName, logFileName, null, Logger.CRITICAL, groupId);
				
			} catch (Exception e) {
			Logger.log("\n 81 ALN_PAYOUTAGENT  groupId : " + groupId, callingFileName, logFileName, e, Logger.CRITICAL, groupId);
		}
			Logger.log("\n 140 ALN_PAYOUTAGENT_SYNC_DEAMON >> AT END " , callingFileName, logFileName, null, Logger.INFO, groupId);

		}
	}

	private List<String[]> checkDaemonStatus(String groupId, String daemonName) {
		ArrayList<String[]> daemonResult = new ArrayList<>();
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");

		if (!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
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
			Logger.log("Error in checkDaemonStatus", callingFileName, logFileName, t, Logger.CRITICAL, groupId);
		}

		return daemonResult;
	}

	private String getPayoutAgents(String groupId, String countryCode, String CourrencyCode) {

		try {
			AlfaNowIntegrationsController controller = new AlfaNowIntegrationsController();

			ArrayList<String> userData = new ArrayList<>();
			userData.add(groupId);
			userData.add("1234567890");
			userData.add("B");
			//userData.add("IN");
			//userData.add("INR");
			userData.add(countryCode);
			userData.add(CourrencyCode);
			userData.add("BT");
			userData.add("R");
			userData.add("100000"); // limit
			userData.add("0"); // offset
			
			Logger.log("\n 195 in getPayoutAgents at userData : " + userData, "AlfaNowService.java", logFileName, null, Logger.DEBUG, groupId);
			Map<String, Object> resultData = controller.getPayoutAgents(userData);
			Logger.log("\n 197 after controller.getPayoutAgents at resultData : " + resultData, "AlfaNowService.java", logFileName, null, Logger.DEBUG, groupId);

			if (resultData.isEmpty() || !resultData.containsKey("apiResp") || resultData.get("apiResp") == null || ((String) resultData.get("apiResp")).isEmpty()) {
				return null;
			} else {
				return (String) resultData.get("apiResp");
			}
		} catch (Throwable t) {
			Logger.log("Error in getPayoutAgents", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, groupId);
			return null;
		}
	}

	private void getPayoutAgentBranches(String groupId, String payoutAgentsData) {
		try {
			if (null != payoutAgentsData && !payoutAgentsData.isEmpty()) {
				try {
					JSONObject parsedResponse = new JSONObject(payoutAgentsData);
					if (!parsedResponse.has("items")) {
						Logger.log("No items to process in getPayoutAgents" + parsedResponse, "AlfaNowService.java", logFileName, null, Logger.CRITICAL, groupId);
						return;
					}

					AlfaNowIntegrationsController controller = new AlfaNowIntegrationsController();
					Logger.log("\n 223 parsedResponse: " + parsedResponse, "AlfaNowService.java", logFileName, null, Logger.DEBUG, groupId);
					JSONArray dataArray = parsedResponse.getJSONArray("items");
					for (int i = 0; i < dataArray.length(); i++) {
						JSONObject object = dataArray.getJSONObject(i);
						long payoutAgentId = object.getLong("payout_agent_id");

						ArrayList<String> userData = new ArrayList<>();
						userData.add(groupId);
						userData.add("1234567890");
						userData.add("BT");
						userData.add(payoutAgentId + "");
						userData.add("10000");
						userData.add("0");
						Logger.log("\n 236 InBracnhpayoutAgentId" + payoutAgentId, "AlfaNowService.java", logFileName, null, Logger.DEBUG, groupId);
						controller.getPayoutAgentBranches(userData);
					}
					Logger.log("\n 239 after for", "AlfaNowService.java", logFileName, null, Logger.DEBUG, groupId);
				} catch (Throwable t) {
					Logger.log("Error while parsing response", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, groupId);
				}
			}
		} catch (Throwable t) {
			Logger.log("Error in getPayoutAgentBranches", "AlfaNowService.java", logFileName, t, Logger.CRITICAL, groupId);
		}
	}

}
