package com.api.remitGuru.webapi.entity;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Feature;

public class QueryRequest {

	@JsonFormat(with = Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
	String AccessRequest;
	@JsonFormat(with = Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
	String AdditionalDetail;
	@JsonFormat(with = Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
	String Activity;
	@JsonFormat(with = Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
	String Roles;

	public QueryRequest() {
	}

	public Map<String, String> getAccessRequest() {
		return getAccessRequestFields();
	}

	public void setAccessRequest(String accessRequest) {
		AccessRequest = accessRequest;
	}

	public Map<String, String> getAdditionalDetail() {

		return getAdditionalFieldsMap();
	}

	public String getActivity() {
		return Activity;
	}

	public Map<String, String> getRoles() {
		return getRolesList();
	}

	public void setAdditionalDetail(String additionalDetail) {
		AdditionalDetail = additionalDetail;
	}

	public void setActivity(String activity) {
		Activity = activity;
	}

	public void setRoles(String roles) {
		Roles = roles;
	}

	private Map<String, String> getAccessRequestFields() {
		Map<String, String> accRequest = new HashMap<>();
		if (null != AccessRequest && AccessRequest.contains("|")) {
			String[] fields = AccessRequest.split("\\|");

			// "I" : LACR00001|787878|155453|AAA|Mumbai|0001|a@a.com
			// "U" : LAMO0001|797979|155453|AAA|Mumbai|0001|Delhi|0002|155453
			// "D" : LADE00001|787878|155453|AAA|Mumbai|0001|a@a.com|155453
			if (!"U".equals(Activity) && fields.length >= 7) {
				accRequest.put("lam_id", fields[0]);
				accRequest.put("ar_id", fields[1]);
				accRequest.put("user_id", fields[2]);
				accRequest.put("user_name", fields[3]);
				accRequest.put("branch", fields[4]);
				accRequest.put("sol_id", fields[5]);
				accRequest.put("email_id", fields[6]);
				if (fields.length > 7) {
					accRequest.put("appln_userid", fields[7]);
				}
			} else if ("U".equals(Activity) && fields.length > 7) {
				accRequest.put("lam_id", fields[0]);
				accRequest.put("ar_id", fields[1]);
				accRequest.put("user_id", fields[2]);
				accRequest.put("user_name", fields[3]);
				accRequest.put("old_branch", fields[4]);
				accRequest.put("old_sol_id", fields[5]);
				accRequest.put("new_branch", fields[6]);
				accRequest.put("new_sol_id", fields[7]);
				accRequest.put("appln_userid", fields[8]);
			}

		}
		return accRequest;
	}

	private Map<String, String> getRolesList() {
		Map<String, String> roles = new HashMap<>();

		if (null != Roles && Roles.contains("|")) {
			if(Roles.contains("%20")) {
				Roles = Roles.replace("%20", " ");
			}
			String[] fields = Roles.split("\\|");
			try {
				int roleCount = Integer.parseInt(fields[0]);

				roles.put("roles_count", fields[0]);

				if (!"U".equals(Activity)) {

					for (int i = 1; i <= roleCount; i++) {
						int j = i;
						roles.put("role_" + --j, fields[i]);
					}
				} else if ("U".equals(Activity)) {
					
					// "count|.." Modifying existing roles
					if (roleCount > 0) {
						roles.put("action","Modify");
						for (int i = 1; i <= roleCount * 2; i++) {
							int j = i;
							if (i < roleCount + 1) {
								roles.put("oldRole_" + --j, fields[i]);
							} else {
								j = i - roleCount;
								roles.put("role_" + --j, fields[i]);
							}
						}
					} else if (roleCount == 0) { // "0|..." just adding new roles
						roles.put("action","Add");
						roleCount = Integer.parseInt(fields[1]);
						
						roles.put("roles_count",""+roleCount);
						
						for (int i = 2; i < roleCount+2; i++) {
							int j = i-2;
							roles.put("role_"+ j, fields[i]);
						}
					}
				}
			} catch (Exception e) {
				throw new RuntimeException("Invalid role count");
			}
		}

		return roles;
	}

	private Map<String, String> getAdditionalFieldsMap() {
		Map<String, String> addDetails = new HashMap<String, String>();

		// "I": additional count|field id 1|field val 1|field id 2|field val 2|....
		// "U" : additional count|field id 1|field old val 1||field new val 1|field id
		// 2|field old val 2|field new val 2....

		if (null != AdditionalDetail && AdditionalDetail.contains("|")) {

			String[] fields = AdditionalDetail.split("\\|");

			try {
				int fieldsCount = Integer.parseInt(fields[0]);
				addDetails.put("count", fields[0]);

				if (!"U".equals(Activity)) {

					for (int i = 1; i < fieldsCount * 2; i += 2) {
						addDetails.put(fields[i], fields[i + 1]);
					}
				} else {

					for (int i = 1; i < fieldsCount * 3; i += 3) {
						addDetails.put("old_" + fields[i], fields[i + 1]);
						addDetails.put("new_" + fields[i], fields[i + 2]);
					}
				}
			} catch (Exception e) {
				throw new RuntimeException("Invalid fields count");
			}
		}
		return addDetails;
	}

	@Override
	public String toString() {
		return "QueryRequest [AccessRequest=" + AccessRequest + ", AdditionalDetail=" + AdditionalDetail + ", Activity="
				+ Activity + ", Roles=" + Roles + "]";
	}
	
	
}