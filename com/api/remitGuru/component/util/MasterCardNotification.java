package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class MasterCardNotification {

	private SQLRepository repository;

	public MasterCardNotification() {
		repository = new SQLRepository();
	}

	public void processNotification(String groupId, String data) {

		try {

			JSONObject object = new JSONObject(data);

			String eventRef = object.has("eventRef") ? object.getString("eventRef") : "";
			String eventType = object.has("eventType") ? object.getString("eventType") : "";
			String partnerId = object.has("partnerId") ? object.getString("partnerId") : "";
			String transactionType = object.has("transactionType") ? object.getString("transactionType") : "";

			StringBuilder requestHistoryBuilder = new StringBuilder();

			JSONObject requestStatus = object.has("requestStatus") ? object.getJSONObject("requestStatus") : null;
			if (requestStatus != null) {
				// "requestHistory": eventType[eventActor|timestamp] -- muliple save comma separated
				JSONArray requestHistory = requestStatus.has("requestHistory") ? requestStatus.getJSONArray("requestHistory") : null;
				if (null != requestHistory && requestHistory.length() > 0) {
					for (int i = 0; i < requestHistory.length(); i++) {
						JSONObject historyObject = requestHistory.getJSONObject(i);
						requestHistoryBuilder.append(historyObject.getString("eventType")).append("(").append(historyObject.getString("eventActor")).append(historyObject.getString("timestamp")).append(")");
					}
				}
			}

			String assignee = "";
			String creator = "";
			String lastUpdatedDate = "";
			String requestCreateDate = "";
			String requestId = "";
			String requestInstruction = "";
			String notificationRequestStatus = "";
			String responseType = "";
			StringBuilder transactionsBuilder = new StringBuilder();
			StringBuilder senderBuilder = new StringBuilder();
			StringBuilder recipientBuilder = new StringBuilder();
			JSONArray comments = null;
			JSONObject requestDocumentsResponse = null;
			JSONObject responseDocumentsResponse = null;

			JSONObject notification = object.has("notification") ? object.getJSONObject("notification") : null;
			if (notification != null) {

				assignee = notification.has("assignee") ? notification.getString("assignee") : "";
				creator = notification.has("creator") ? notification.getString("creator") : "";
				lastUpdatedDate = notification.has("lastUpdatedDate") ? notification.getString("lastUpdatedDate") : "";
				requestCreateDate = notification.has("requestCreateDate") ? notification.getString("requestCreateDate") : "";
				requestId = notification.has("requestId") ? notification.getString("requestId") : "";
				requestInstruction = notification.has("requestInstruction") ? notification.getString("requestInstruction") : "";
				notificationRequestStatus = notification.has("requestStatus") ? notification.getString("requestStatus") : "";
				responseType = notification.has("responseType") ? notification.getString("responseType") : "";

				JSONArray transactions = notification.has("transactions") ? notification.getJSONArray("transactions") : null;
				if (null != transactions && transactions.length() > 0) {
					for (int i = 0; i < transactions.length(); i++) {
						JSONObject txnObject = transactions.getJSONObject(i);
						transactionsBuilder.append(txnObject.getString("transactionReference")).append("(").append(txnObject.getString("paymentDateTime")).append(")");
					}
				}

				JSONObject sender = notification.has("sender") ? notification.getJSONObject("sender") : null;
				if (null != sender) {
					JSONArray keys = sender.names();
					for (int i = 0; i < keys.length(); i++) {
						String key = keys.getString(i);
						// String value = object.getString(key);
						senderBuilder.append(key).append(",");
					}
				}

				JSONObject recipient = notification.has("recipient") ? notification.getJSONObject("recipient") : null;
				if (null != recipient) {
					JSONArray keys = recipient.names();
					for (int i = 0; i < keys.length(); i++) {
						String key = keys.getString(i);
						// String value = object.getString(key);
						recipientBuilder.append(key).append(",");
					}
				}

				JSONObject other = notification.has("other") ? notification.getJSONObject("other") : null;
				if (null != other) {
					comments = other.has("comments") ? other.getJSONArray("comments") : null; // store this directly in comments

					JSONObject requestDocuments = other.has("requestDocuments") ? other.getJSONObject("requestDocuments") : null;
					requestDocumentsResponse = requestDocuments != null && requestDocuments.has("response") ? requestDocuments.getJSONObject("response") : null; // store this directly in requestDocuments

					JSONObject responseDocuments = other.has("responseDocuments") ? other.getJSONObject("responseDocuments") : null;
					responseDocumentsResponse = responseDocuments != null && responseDocuments.has("response") ? responseDocuments.getJSONObject("response") : null; // store this directly in responseDocuments
				}

			}

			List<String> insData = new ArrayList<>();
			insData.add(groupId);// 0
			insData.add("000000");// 1
			insData.add(requestId);// 2
			insData.add(notificationRequestStatus);// 3
			insData.add(responseType);// 4
			insData.add(data);// 5
			insData.add(requestInstruction);// 6
			insData.add(senderBuilder.toString());// 7
			insData.add(recipientBuilder.toString());// 8
			insData.add(comments == null ? "" : comments.toString());// 9
			insData.add(requestDocumentsResponse == null ? "" : requestDocumentsResponse.toString());// 10
			insData.add(responseDocumentsResponse == null ? "" : responseDocumentsResponse.toString());// 11
			insData.add(transactionsBuilder.toString());// 12
			insData.add(eventRef);// 13
			insData.add(eventType);// 14
			insData.add(partnerId);// 15
			insData.add(transactionType);// 16
			insData.add(requestHistoryBuilder.toString());// 17
			insData.add(assignee);// 18
			insData.add(creator);// 19
			insData.add(lastUpdatedDate);// 20
			insData.add(requestCreateDate);// 21
			insData.add("SYSTEM");// 22
			insData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));// 23

			insertNotificationsDetails(insData);

		} catch (Throwable t) {
			Logger.log("Error while parsing response data : " + data, "MasterCardNotification.java", "MasterCardNotification", t, Logger.CRITICAL, groupId);
		}

	}

	public int insertNotificationsDetails(List<String> insData) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;

		String groupId = insData.get(0);

		try {
			insQry.append(" INSERT INTO MCNotifications (			");
			insQry.append("			groupId,						");// 0
			insQry.append("			userId,							");// 1
			insQry.append("			requestId,						");// 2
			insQry.append("			requestStatus,					");// 3
			insQry.append("			responseType,					");// 4
			insQry.append("			request,						");// 5
			insQry.append("			requestInstruction,				");// 6
			insQry.append("			sender,							");// 7
			insQry.append("			recipient,						");// 8
			insQry.append("			comments,						");// 9
			insQry.append("			requestDocuments,				");// 10
			insQry.append("			responseDocuments,				");// 11
			insQry.append("			transactionReference,			");// 12
			insQry.append("			eventRef,						");// 13
			insQry.append("			eventType,						");// 14
			insQry.append("			partnerId,						");// 15
			insQry.append("			transactionType,				");// 16
			insQry.append("			requestHistory,					");// 17
			insQry.append("			assignee,						");// 18
			insQry.append("			creator,						");// 19
			insQry.append("			lastUpdatedDate,				");// 20
			insQry.append("			requestCreateDate,				");// 21
			insQry.append("			createdBy,						");// 22
			insQry.append("			createdUlId,					");// 23
			insQry.append("			createdDate 					");
			insQry.append("	) VALUES (	");
			insQry.append("			?,								");// groupId, 0
			insQry.append("			?,								");// userId, 1
			insQry.append("			?,								");// requestId, 2
			insQry.append("			?,								");// requestStatus, 3
			insQry.append("			?,								");// responseType, 4
			insQry.append("			?,								");// request, 5
			insQry.append("			?,								");// requestInstruction, 6
			insQry.append("			?,								");// sender, 7
			insQry.append("			?,								");// recipient, 8
			insQry.append("			?,								");// comments, 9
			insQry.append("			?,								");// requestDocuments, 10
			insQry.append("			?,								");// responseDocuments, 11
			insQry.append("			?,								");// transactionReference, 12
			insQry.append("			?,								");// eventRef, 13
			insQry.append("			?,								");// eventType, 14
			insQry.append("			?,								");// partnerId, 15
			insQry.append("			?,								");// transactionType, 16
			insQry.append("			?,								");// requestHistory, 17
			insQry.append("			?,								");// assignee, 18
			insQry.append("			?,								");// creator, 19
			insQry.append("			?,								");// lastUpdatedDate, 20
			insQry.append("			?,								");// requestCreateDate, 21
			insQry.append("			?,								");// createdBy, 22
			insQry.append("			?,								");// createdUlId, 23
			insQry.append("		 	GETDATE() )						");// createdDate

			params.add(insData.get(0)); // groupId
			paramTypes.add(0);
			params.add(insData.get(1)); // userId
			paramTypes.add(0);
			params.add(insData.get(2)); // requestId
			paramTypes.add(0);
			params.add(insData.get(3)); // requestStatus
			paramTypes.add(0);
			params.add(insData.get(4)); // requestStatus
			paramTypes.add(0);
			params.add(insData.get(5)); // request
			paramTypes.add(0);
			params.add(insData.get(6)); // requestInstruction
			paramTypes.add(0);
			params.add(insData.get(7)); // sender
			paramTypes.add(0);
			params.add(insData.get(8)); // recipient
			paramTypes.add(0);
			params.add(insData.get(9)); // comments
			paramTypes.add(0);
			params.add(insData.get(10)); // requestDocuments
			paramTypes.add(0);
			params.add(insData.get(11)); // responseDocuments
			paramTypes.add(0);
			params.add(insData.get(12)); // transactionReference
			paramTypes.add(0);
			params.add(insData.get(13)); // eventRef
			paramTypes.add(0);
			params.add(insData.get(14)); // eventType
			paramTypes.add(0);
			params.add(insData.get(15)); // partnerId
			paramTypes.add(0);
			params.add(insData.get(16)); // transactionType
			paramTypes.add(0);
			params.add(insData.get(17)); // requestHistory
			paramTypes.add(0);
			params.add(insData.get(18)); // assignee
			paramTypes.add(0);
			params.add(insData.get(19)); // creator
			paramTypes.add(0);
			params.add(insData.get(20)); // lastUpdatedDate
			paramTypes.add(0);
			params.add(insData.get(21)); // requestCreateDate
			paramTypes.add(0);
			params.add(insData.get(22)); // createdBy
			paramTypes.add(0);
			params.add(insData.get(23)); // createdUlId
			paramTypes.add(0);

			try {
				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "ID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertNotificationsDetails inner catch", "MasterCardNotification.java", "MasterCardNotification", t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertNotificationsDetails", "MasterCardNotification.java", "MasterCardNotification", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		}
		return insertResult;
	}

}
