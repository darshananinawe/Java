package com.api.remitGuru.component.util;

import java.util.HashMap;
import java.util.Map;

public class EJBThreadUtil {

	public EJBThreadUtil() {
	}

	public Map<String, String> getThreadRequestAttributesAsMap() {

		RequestThreadAttributes threadAttributes = CurrentThreadRequest.get();

		Map<String, String> attributes = new HashMap<>();
		attributes.put("ulId", threadAttributes.get(RequestAttributeTypes.ULID));
		attributes.put("sessionId", threadAttributes.get(RequestAttributeTypes.SESSIONID));
		attributes.put("groupId", threadAttributes.get(RequestAttributeTypes.GROUPID));
		attributes.put("loginId", threadAttributes.get(RequestAttributeTypes.LOGINID));
		attributes.put("logInfo", threadAttributes.get(RequestAttributeTypes.LOGINFO));
		attributes.put("logRequestId", threadAttributes.get(RequestAttributeTypes.LOGREQUESTID));
		attributes.put("csrf_sessionId", threadAttributes.get(RequestAttributeTypes.CSRF_SESSIONID));
		attributes.put("csrf_tracking_number", threadAttributes.get(RequestAttributeTypes.CSRF_TRACKING_NUMBER));
		attributes.put("csrf_lead_id", threadAttributes.get(RequestAttributeTypes.CSRF_LEAD_ID));
		attributes.put("csrf_mobile_number", threadAttributes.get(RequestAttributeTypes.CSRF_MOBILE_NUMBER));
		attributes.put("csrf_email_id", threadAttributes.get(RequestAttributeTypes.CSRF_EMAIL_ID));
		attributes.put("client_key", threadAttributes.get(RequestAttributeTypes.CLIENT_KEY));
		attributes.put("audittrail_id", threadAttributes.get(RequestAttributeTypes.AUDITTRAIL_ID));
		attributes.put("webName", threadAttributes.get(RequestAttributeTypes.WEBNAME));
		attributes.put("userId", threadAttributes.get(RequestAttributeTypes.USERID));
		;

		return attributes;
	}

	public void setThreadRequestAttributesFromMap(Map<String, String> threadAttributes) {
		CurrentThreadRequest.set(attributes -> {
			attributes.put(RequestAttributeTypes.ULID, threadAttributes.get("ulId"))
					.put(RequestAttributeTypes.SESSIONID, threadAttributes.get("sessionId"))
					.put(RequestAttributeTypes.GROUPID, threadAttributes.get("groupId"))
					.put(RequestAttributeTypes.LOGINID, threadAttributes.get("loginId"))
					.put(RequestAttributeTypes.LOGINFO, threadAttributes.get("logInfo"))
					.put(RequestAttributeTypes.LOGREQUESTID, threadAttributes.get("logRequestId"))
					.put(RequestAttributeTypes.CSRF_SESSIONID, threadAttributes.get("csrf_sessionId"))
					.put(RequestAttributeTypes.CSRF_TRACKING_NUMBER, threadAttributes.get("csrf_tracking_number"))
					.put(RequestAttributeTypes.CSRF_LEAD_ID, threadAttributes.get("csrf_lead_id"))
					.put(RequestAttributeTypes.CSRF_MOBILE_NUMBER, threadAttributes.get("csrf_mobile_number"))
					.put(RequestAttributeTypes.CSRF_EMAIL_ID, threadAttributes.get("csrf_email_id"))
					.put(RequestAttributeTypes.CLIENT_KEY, threadAttributes.get("client_key"))
					.put(RequestAttributeTypes.AUDITTRAIL_ID, threadAttributes.get("audittrail_id"))
					.put(RequestAttributeTypes.WEBNAME, threadAttributes.get("webName"))
					.put(RequestAttributeTypes.USERID, threadAttributes.get("userId"));
		});

	}
}
