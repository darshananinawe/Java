package com.api.oneRemit.webapi.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONException;
import org.json.JSONObject;

import com.api.remitGuru.component.domain.RGUser;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.RGUserDataObj;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.SQLRepositoryController;

public class ISACIntegrationService {

	private static final String GROUP_ID = "HDFC";
	private static final String callerFileName = "ISACService";
	private static final String logFileName = "ISACIntegrationService";

	private SQLRepositoryController repository;
	private StringBuffer errorDtls;

	public ISACIntegrationService() {
		this.repository = new SQLRepositoryController();
		this.errorDtls = new StringBuffer();
	}

	public Map<String, String> getJSONData(String request) {

		HashMap<String, String> userData = new HashMap<>();
		try {
			JSONObject jsonObject = new JSONObject(request);
			String userType = jsonObject.has("userType") ? jsonObject.getString("userType") : ""; // role type
			String userID = jsonObject.has("userID") ? jsonObject.getString("userID") : "";
			String role = jsonObject.has("role") ? jsonObject.getString("role") : "";
			String userName = jsonObject.has("userName") ? jsonObject.getString("userName") : "";
			String employeeNo = jsonObject.has("employeeNo") ? jsonObject.getString("employeeNo") : "";

			String initiatedBy = jsonObject.has("initiatedBy") ? jsonObject.getString("initiatedBy") : "";
			String approvedBy = jsonObject.has("approvedBy") ? jsonObject.getString("approvedBy") : "";
//			String bankCode = jsonObject.has("bankCode") ? jsonObject.getString("bankCode") : "";
			String iSACTicketNo = jsonObject.has("iSACTicketNo") ? jsonObject.getString("iSACTicketNo") : "";

			String department = jsonObject.has("department") ? jsonObject.getString("department") : "";
			String departmentCode = jsonObject.has("departmentCode") ? jsonObject.getString("departmentCode") : "";
			String branchName = jsonObject.has("branchName") ? jsonObject.getString("branchName") : "";
			String branchCode = jsonObject.has("branchCode") ? jsonObject.getString("branchCode") : "";
			String emailId = jsonObject.has("emailID") ? jsonObject.getString("emailID") : "";
			String isactive = jsonObject.has("isactive") ? jsonObject.getString("isactive") : "";

			userData.put("userType", userType);
			userData.put("loginId", userID);
			userData.put("role", role);
			userData.put("userName", userName);
			userData.put("employeeNo", employeeNo);
			userData.put("initiatedBy", initiatedBy);
			userData.put("approvedBy", approvedBy);

			userData.put("department", department);
			userData.put("departmentCode", departmentCode);
			userData.put("branchName", branchName);
			userData.put("branchCode", branchCode);

//			userData.put("bankCode", bankCode);
			userData.put("iSACTicketNo", iSACTicketNo);
			userData.put("branchCode", branchCode);
			userData.put("emailId", emailId);
			userData.put("isactive", isactive);

			String roleId = "";
			if (!role.equals(""))
				roleId = isValidRoleType(GROUP_ID, role, userType);

			if (!roleId.equals(""))
				roleId = roleId.split("-", -1)[0];

			userData.put("roleId", roleId);
			// userData.put("genratePassword", genratePassword());
			userData.put("genrateUserId", new RGSequence().getNextUserId(GROUP_ID));
			userData.put("mobileNumber", "");

		} catch (Exception e) {
			Logger.log("Error in getJSONData....|" + request, callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
		}

		return userData;
	}

	public String createUser(String request, String ipAddress) {
		Map<String, String> userData = new HashMap<>();
		String errorData = "";
		int insertResult = -1;
		JSONObject response = new JSONObject();

		try {

			if (isValidRequest(request)) {
				userData = getJSONData(request);
				userData.put("ipAddress", ipAddress);
			} else {
				errorDtls.append("501,");
			}

			Logger.log("isValidRequest...." + isValidRequest(request), callerFileName, logFileName, null, Logger.INFO, GROUP_ID);
		} catch (Exception e) {
			Logger.log("Error in IsacAvUtilityAction....", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
		}

		try {
			if (!userData.isEmpty()) {

				checkAllValidation(userData, "add");

				Logger.log("errorData.." + errorData + "\n errorData Size " + errorData.length(), callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

				String loginId = userData.get("loginId");
				String mobileNumber = userData.get("mobileNumber");
				String iSACTicketNo = userData.get("iSACTicketNo");

				if (errorDtls.length() == 0) {
					try {
						insertResult = inserUserData(userData);
					} catch (Exception e) {
						errorDtls.append("505,");
						Logger.log("Error in inserUserData....", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
					}
					if (insertResult > 0) {
						errorDtls.append("0,");

						RGUserController usrCntrl = new RGUserController();

						/**** Code to insert in UserMasterActivity **/

						try{
							int result1 = usrCntrl.addUserMasterActivity(userData.get("loginId"), userData.get("approvedBy"),"A","ISAC User Creation",GROUP_ID,userData.get("initiatedBy")); 
						}
						catch(Exception e)
						{
							Logger.log("Error occurred while calling addUserMasterActivity for userid :"+userData.get("userID")+":: loginid :"+userData.get("loginId"), callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
						}

						/*** Code to insert in UserMasterMaker **/

						ArrayList usrData = new ArrayList();


						usrData.add(GROUP_ID);
						usrData.add(userData.get("loginId"));

						Logger.log("before calling the method insertUserMasterMakerWithSelect() usrData :"+usrData, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);
						
						/*usrData.add(roleId.trim());
						usrData.add(userData.get("loginId"));
						usrData.add(password.trim());
						usrData.add(emailId.trim());	              
						usrData.add(alternateEmailId.trim());
						usrData.add(firstName.trim());              
						usrData.add(middleName.trim());            
						usrData.add(lastName.trim());	              
						usrData.add(gender.trim());	              
						usrData.add(dob.trim());	                      
						usrData.add(telNoCountryCode+"-"+telNoAreaCode+"-"+telNo.trim());	              
						usrData.add(fax.trim());	                      
						usrData.add(mobileCountryCode+"-"+mobile.trim());
						usrData.add(user_info.getHostAddress());	
						usrData.add(""); 
						usrData.add(user_info.getLoginId());
						usrData.add(user_info.getLoginulId()); 
						usrData.add(user_info.getLoginId());
						usrData.add(user_info.getLoginulId());   
						usrData.add("");    
						usrData.add(""); 
						usrData.add(department);
						usrData.add("IN");
						usrData.add(roleType.trim());
						usrData.add(comments);

						usrData.add(departmentCode);
						usrData.add(employeeCode);
						usrData.add(branchName);
						usrData.add(branchCode);*/
																							
						int result	= -1;
						RGUserController rgUsrCntr = new RGUserController();

						try
						{
							result = rgUsrCntr.insertUserMasterMakerWithSelect(usrData);  //rgusrCntrl	
						}
						catch(Throwable t)
						{
							Logger.log("Error occurred while calling insertUserMasterMakerWithSelect() for usrData :"+usrData, callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
						}

						try {
							EventHandler eh = new EventHandler();
							eh.setGroupId(GROUP_ID);
							if (!loginId.isEmpty()) {
								eh.setLoginId(loginId);
								eh.setEventName("ISAC_USER_CREATED_MAIL");
								eh.raiseEvent();
							}

							if (!mobileNumber.isEmpty()) {
								eh.setEventName("ISAC_USER_CREATED_SMS");
								eh.raiseEvent();
							}
						} catch (Exception e) {
							Logger.log("Error occurred while sending SMS/Mail", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
						}

					} else if (insertResult == -9) {
						errorDtls.append("1,");
					} else {
						errorDtls.append("505,");
					}
				}

				errorData = validateErrors(errorDtls.toString());
				response = mapErrorCodeToDesc(errorData, iSACTicketNo);
			}

		} catch (Exception e) {
			Logger.log("Error in AvUtilityAction....", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
		}
		return response.toString();
	}

	@SuppressWarnings("rawtypes")
	public boolean isUserExists(String groupId, String loginId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		ArrayList recordData = new ArrayList();
		boolean result = false;

		StringBuffer selectRecordQry = new StringBuffer("SELECT loginId FROM UserMaster WHERE groupId =  ?  and loginId =  ? ");

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);

		try {
			Logger.log("isUserExists : " + selectRecordQry.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId.toUpperCase());

			if (recordData != null && recordData.size() > 0) {
				result = true;
			}
		} catch (Throwable t) {
			Logger.log("Error in isUserExists", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			recordData = null;
		}

		return result;
	}

	@SuppressWarnings("rawtypes")
	public String getUserDetails(String groupId, String loginId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		ArrayList result = new ArrayList();

		String lsUserId = "";

		StringBuffer selectRecordQry = new StringBuffer("SELECT userID FROM UserMaster WHERE groupId =  ?  and loginId =  ? ");

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);

		try {
			Logger.log("getUserDetails : " + selectRecordQry.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId.toUpperCase());

			if (result != null && result.size() > 0) {
				String[] temp = (String[]) result.get(0);
				lsUserId = temp[0] == null ? "" : temp[0];
			}
		} catch (Throwable t) {
			Logger.log("Error in getUserDetails", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			result = null;
		}
		return lsUserId;
	}

	@SuppressWarnings("rawtypes")
	public String isValidRoleType(String groupId, String roleName, String roleType) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		ArrayList recordData = new ArrayList();
		String roleId = "", roleData = "";

		StringBuffer selQry = new StringBuffer();

		selQry.append(" SELECT								 ");
		selQry.append("		roleID,							 ");
		selQry.append("		roleName						 ");
		selQry.append(" FROM								 ");
		selQry.append("		ROLE_MST						 ");
		selQry.append(" WHERE								 ");
		// selQry.append(" upper(API_ROLE) = ? ");
		selQry.append(" 	upper(ROLENAME) =  ?  	 		 ");
		selQry.append(" AND isActive =  ? 	 				 ");
		if (!roleType.equals(""))
			selQry.append(" AND upper(roleType) =  ?   		 ");
		selQry.append(" ORDER BY 							 ");
		selQry.append("		roleName ASC					 ");

		params.add(roleName.trim().toUpperCase());
		paramTypes.add(0);

		params.add("Y");
		paramTypes.add(0);

		if (!roleType.equals("")) {
			params.add(roleType.trim().toUpperCase());
			paramTypes.add(0);
		}

		try {
			Logger.log("isValidRoleType : " + selQry.toString() + "\n params :: " + params, callerFileName, logFileName, null, Logger.INFO, groupId);
			recordData = repository.getRepositoryItems(selQry, params, paramTypes, groupId.toUpperCase());

			if (recordData != null && !recordData.isEmpty()) {
				String temp[] = (String[]) recordData.get(0);
				roleId = temp[0] == null ? "" : temp[0];
				roleName = temp[1] == null ? "" : temp[1];
				roleData = roleId + "-" + roleName;
			}
		} catch (Throwable t) {
			Logger.log("Error in isValidRoleType", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			recordData = null;
		}

		return roleData;
	}

	public boolean isValidBirthDate(String str) {

		boolean isDateValid = false;

		SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
		sdf.setLenient(false);
		try {
			Date d1 = sdf.parse(str);
			Date date = new Date();
			String todaysDate = sdf.format(date);

			Date d2 = sdf.parse(todaysDate);

			if (!d1.before(d2)) {
				isDateValid = false;
			}

			isDateValid = true;

		} catch (Exception e) {
			isDateValid = false;
		}
		return isDateValid;
	}

	@SuppressWarnings("rawtypes")
	public boolean isValidEntity(String groupId, String entityId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		ArrayList recordData = new ArrayList();
		boolean result = false;

		StringBuffer selectRecordQry = new StringBuffer(" SELECT entityId FROM EntityMaster WHERE entityId = ?  and groupId =  ?  ");

		params.add(entityId.toUpperCase());
		paramTypes.add(0);
		params.add(groupId.toUpperCase());
		paramTypes.add(0);

		try {
			Logger.log("isValidEntity : " + selectRecordQry.toString(), callerFileName, logFileName, null, Logger.INFO, groupId);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);

			if (recordData != null && recordData.size() > 0) {
				result = true;
			}
		} catch (Throwable t) {
			Logger.log("Error in isValidEntity", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			recordData = null;
		}

		return result;
	}
	
	@SuppressWarnings("rawtypes")
	public String checkGetDuplicateDetails(String request) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		ArrayList recordData = new ArrayList();

		try {
			JSONObject jsonObject = new JSONObject(request);
			String iSACTicketNo = jsonObject.has("iSACTicketNo") ? jsonObject.getString("iSACTicketNo") : "";

			StringBuffer selectRecordQry = new StringBuffer("Select iSACTicketNo, apiresponse from ISACREQRESDTLS where upper(iSACTicketNo)  = ? ");

			params.add(iSACTicketNo.toUpperCase());
			paramTypes.add(0);

			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, GROUP_ID.toUpperCase());

			if (recordData != null && !recordData.isEmpty()) {
				
				String [] temp	= (String [])recordData.get(0);
				
				return temp[1];
			}

			Logger.log("checkGetDuplicateDetails : " + selectRecordQry.toString() + "\result : " + recordData, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);
		} catch (Throwable t) {
			Logger.log("Error in checkDuplicate", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);

		}

		return null;
	}

	@SuppressWarnings("rawtypes")
	public JSONObject checkDuplicate(String request) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		ArrayList recordData = new ArrayList();

		try {
			JSONObject jsonObject = new JSONObject(request);
			String iSACTicketNo = jsonObject.has("iSACTicketNo") ? jsonObject.getString("iSACTicketNo") : "";

			StringBuffer selectRecordQry = new StringBuffer("Select iSACTicketNo from ISACREQRESDTLS where upper(iSACTicketNo)  = ? ");

			params.add(iSACTicketNo.toUpperCase());
			paramTypes.add(0);

			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, GROUP_ID.toUpperCase());

			if (recordData != null && !recordData.isEmpty()) {
				return mapErrorCodeToDesc(validateErrors("523,"), iSACTicketNo);
			}

			Logger.log("checkDuplicate : " + selectRecordQry.toString() + "\result : " + recordData, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);
		} catch (Throwable t) {
			Logger.log("Error in checkDuplicate", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);

		}

		return null;
	}

	public int inserUserData(Map<String, String> userData) {

		String userType = userData.get("userType");
		String iSACTicketNo = userData.get("iSACTicketNo");
		String loginId = userData.get("loginId");
		String emailId = userData.get("emailId");
		String userName = userData.get("userName");
		String employeeNo = userData.get("employeeNo");
		String employeeCode = employeeNo;

//		String bankCode = userData.get("bankCode");
//		String branchName = bankCode;
		String approvedBy = userData.get("approvedBy");
		String createdBy = userData.get("initiatedBy");
		String roleId = userData.get("roleId");

		String department = userData.get("department");
		String departmentCode = userData.get("departmentCode");
		String branchName = userData.get("branchName");
		String branchCode = userData.get("branchCode");

		String ipAddress = userData.get("ipAddress");
		String dob = "1901-01-01";
		String alternateEmailId = "";
		String gender = "NA";
		String mobile = "00-0000000000";
		String userRefNo = employeeNo;

		RGUserDataObj regDataObj = new RGUserDataObj();
		regDataObj.setGroupId(GROUP_ID);
		regDataObj.setRoleType(userType);
		regDataObj.setRoleId(roleId); // get the id from DB and set it here
		regDataObj.setLoginId(loginId.toUpperCase());
		regDataObj.setPassword(genratePassword());
		regDataObj.setEmailId(emailId);
		regDataObj.setAlternateEmailId(alternateEmailId);

		try {
			String tempNames[] = splitName(userName);
			regDataObj.setFirstName(tempNames[0] == null ? "" : tempNames[0]);
			regDataObj.setMiddleName(tempNames[1] == null ? "" : tempNames[1]);
			regDataObj.setLastName(tempNames[2] == null ? "" : tempNames[2]);
		} catch (Exception e) {
			Logger.log("Error in splitting Names....", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
		}

		regDataObj.setGender(gender);
		regDataObj.setDob(dob);
		regDataObj.setTelNo("");
		regDataObj.setFax("");
		regDataObj.setMobile(mobile);
		regDataObj.setHostAddress(ipAddress);
		regDataObj.setUserRefNo(userRefNo);
		regDataObj.setCreatedBy(createdBy);
		regDataObj.setUpdateBy(approvedBy);
		regDataObj.setOperation("");
		regDataObj.setUAMRefId(iSACTicketNo);

		regDataObj.setDepartment(department);
		regDataObj.setDepartmentCode(departmentCode);
		regDataObj.setEmployeeCode(employeeCode);
		regDataObj.setBranchName(branchName);
		regDataObj.setBranchCode(branchCode);

		if ("SQL".equals(SQLRepository.getDatabaseType(GROUP_ID))) {
			regDataObj.setTimeZone_tz("India Standard Time");
		}

		regDataObj.setIsIWorksCustomer("");
		regDataObj.setCifNo("");
		regDataObj.setTwoFactoForLogin("");

		Logger.log("TEMP placeholder value ..." + regDataObj.getLoginId() + "|" + regDataObj.getPassword(), callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

		return new RGUser().createUser(regDataObj);

	}

	public JSONObject showUserDetails(String request, String lsAction) throws JSONException {

		errorDtls = new StringBuffer();
		Map<String, String> userData = new HashMap<>();
		try {
			if (request != null && isValidRequest(request))
				userData = getJSONData(request);
			else {
				errorDtls.append("501,");
				userData = new HashMap<>();
			}
		} catch (Exception e) {
			Logger.log("Error in IsacAvUtilityAction....", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
			userData = new HashMap<>();
		}

		return showUserDetails(lsAction, userData);
	}

	@SuppressWarnings({ "rawtypes" })
	public JSONObject showUserDetails(String requestType, Map<String, String> userData) throws JSONException {
		JSONObject jsonObject = new JSONObject();
		ArrayList result = new ArrayList();
		errorDtls = new StringBuffer();

		String roleId = "", firstName = "", middleName = "", lastName = "", mobileNo = "", dob = "", emailId = "", tmpUserId = "", errorData = "", isActive = "", isLocked = "", isDeleted = "", userRoleType = "", isDormant = "", roleName = "";
		String department = "", departmentCode = "", employeeCode = "", branchName = "", branchCode = "";
		String iSACTicketNo = userData.get("iSACTicketNo");
		String loginId = userData.get("loginId");

		if (!notBlank(iSACTicketNo)) {
			errorDtls.append("517,");
		}

		if (!userData.isEmpty() && errorDtls.length() == 0) {
			try {
				result = userDtls(loginId, GROUP_ID);

				if (result != null && !result.isEmpty()) {
					String temp[] = (String[]) result.get(0);
					loginId = temp[0] == null ? "" : temp[0];
					roleId = temp[1] == null ? "" : temp[1];
					emailId = temp[2] == null ? "" : temp[2];
					firstName = temp[3] == null ? "" : temp[3];
					middleName = temp[4] == null ? "" : temp[4];
					lastName = temp[5] == null ? "" : temp[5];
					mobileNo = temp[6] == null ? "" : temp[6];
					dob = temp[7] == null ? "" : temp[7];
					tmpUserId = temp[8] == null ? "" : temp[8];
					isActive = temp[9] == null ? "" : temp[9];
					isLocked = temp[10] == null ? "" : temp[10];
					isDeleted = temp[11] == null ? "" : temp[11];
					userRoleType = temp[12] == null ? "" : temp[12];
					// String apiRoleType = getRoles(groupId, roleId);
					isDormant = temp[13] == null ? "" : temp[13];
					roleName = temp[14] == null ? "" : temp[14];

					department = temp[15] == null ? "" : temp[15];
					departmentCode = temp[16] == null ? "" : temp[16];
					employeeCode = temp[17] == null ? "" : temp[17];
					branchName = temp[18] == null ? "" : temp[18];
					branchCode = temp[19] == null ? "" : temp[19];

					jsonObject.put("iSACTicketNo", iSACTicketNo);
					jsonObject.put("requestType", requestType);
					jsonObject.put("loginId", loginId);
					jsonObject.put("bankRole", userRoleType);
					// jsonObject.put("ISACRole", apiRoleType);
					jsonObject.put("emailId", emailId);
					jsonObject.put("firstName", firstName);
					jsonObject.put("middleName", middleName);
					jsonObject.put("lastName", lastName);
					jsonObject.put("mobileNo", mobileNo);
					jsonObject.put("dob", dob);
					jsonObject.put("userId", tmpUserId);
					jsonObject.put("isActive", isActive);
					jsonObject.put("isLocked", isLocked);
					jsonObject.put("isDeleted", isDeleted);
					jsonObject.put("isDormant", isDormant);
					jsonObject.put("roleName", roleName);
					jsonObject.put("roleId", roleId);
					jsonObject.put("department", department);
					jsonObject.put("departmentCode", departmentCode);
					jsonObject.put("employeeCode", employeeCode);
					jsonObject.put("branchName", branchName);
					jsonObject.put("branchCode", branchCode);

				} else {
					errorDtls.append("502,");
					errorData = validateErrors(errorDtls.toString());
					jsonObject = mapErrorCodeToDesc(errorData, iSACTicketNo);
				}

				Logger.log("ShowUserDetails Data : " + jsonObject, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);
			} catch (Throwable t) {
				Logger.log("Error in showUserDetails", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
			}
		} else {
			errorData = validateErrors(errorDtls.toString());
			jsonObject = mapErrorCodeToDesc(errorData, iSACTicketNo);
		}

		return jsonObject;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public ArrayList userDtls(String loginId, String groupId) {
		ArrayList result = new ArrayList();
		try {
			ArrayList<Object> params = new ArrayList<>();
			ArrayList<Integer> paramTypes = new ArrayList<>();
			StringBuffer query = new StringBuffer();

			query.append(" SELECT 														");
			query.append("   	u.loginId, 						                        ");// 0
			query.append("   	u.roleId, 						                        ");
			query.append("   	u.emailId, 						                        ");
			query.append("   	u.firstName,					                        ");
			query.append("   	u.middleName,					                        ");
			query.append("   	u.lastName,						                        ");// 5
			query.append("   	u.mobile, 						                        ");
			query.append("   	u.dob, 							                        ");
			query.append("   	u.userID, 						                        ");
			query.append("   	u.isActive,	 					                        ");// 9
			query.append("   	u.isLocked,						                        ");// 10
			query.append("   	u.ISDELETED,					                        ");
			query.append("   	b.roleType,					                        	");
			query.append("   	u.ISDORMANT,					                        ");
			query.append("   	b.roleName,					                        	");// 14
			query.append("		u.department,											");// 15
			query.append("		u.departmentCode,										");// 16
			query.append("		u.employeeCode,											");// 17
			query.append("		u.branchName,											");// 18
			query.append("		u.branchCode											");// 19
			query.append(" FROM 								                        ");
			query.append("   	UserMaster u,					                        ");
			query.append("   	Role_mst b					                     	    ");
			query.append(" WHERE								                        ");
			query.append(" u.loginId = ?			                        			");
			query.append(" AND TO_CHAR(u.roleID) = TO_CHAR(b.roleId)		            ");

			params.add(loginId.toUpperCase());
			paramTypes.add(0);

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);

			Logger.log("userDtls : " + result.size(), callerFileName, logFileName, null, Logger.INFO, groupId);
		} catch (Throwable e) {
			Logger.log("Error in userDtls", callerFileName, logFileName, e, Logger.CRITICAL, groupId);
		}

		RGUtil.decryptRowData(result, 2, 3, 4, 5, 6);

		return result;
	}

	public String modifyUserDetails(String request, String ipAddress) {
		Map<String, String> userData = new HashMap<>();
		int updResult = -1;
		String errorData = "";
		JSONObject response = new JSONObject();
		errorDtls = new StringBuffer();
		boolean checkIsDuplicateData = false;

		try {
			if (isValidRequest(request)) {
				userData = getJSONData(request);
				userData.put("ipAddress", ipAddress);
			} else {
				errorDtls.append("501,");
			}
		} catch (Exception e) {
			Logger.log("modifyUserDetails -> Error in AvUtilityAction....", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
		}

		try {
			if (!userData.isEmpty()) {
				String loginId = userData.get("loginId");
				String mobileNumber = userData.get("mobileNumber");
				String iSACTicketNo = userData.get("iSACTicketNo");

				checkAllValidation(userData, "modify");

				Logger.log("modifyUserDetails -> errorData.." + errorDtls + "\n errorData Size " + errorDtls.length(), callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

				if (errorDtls.length() == 0) {
					try {
						JSONObject userDtls = showUserDetails("modify", userData);

						if (userDtls != null && userDtls.length() > 0) {

							String isActive = userDtls.getString("isActive");
							String isLocked = userDtls.getString("isLocked");
							String isDelete = userDtls.getString("isDeleted");
							String isDormant = userDtls.getString("isDormant");

							if (isDelete.equals("Y")) {
								errorDtls.append("13,");
							} else if (isActive.equals("N")) {
								errorDtls.append("527,");
							} else if (isLocked.equals("Y")) {
								errorDtls.append("528,");
							} else if (isDormant.equals("Y")) {
								errorDtls.append("530,");
							} else {
								response = checkIsDuplicateData(loginId, userData);

								if (response.length() == 0) {
									try {
										updResult = updateUserData(userData);
									} catch (Exception e) {
										errorDtls.append("505,");
										Logger.log("modifyUserDetails -> Error in updateUserData....", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
									}
									if (updResult > 0) {
										// errorDtls.append("516,");
										errorDtls.append("0,");

										try {
											EventHandler eh = new EventHandler();
											eh.setGroupId(GROUP_ID);

											if (!loginId.isEmpty()) {
												eh.setLoginId(loginId);
												eh.setEventName("ISAC_USER_MODIFIED_MAIL");
												eh.raiseEvent();
											}

											if (!mobileNumber.isEmpty()) {
												eh.setEventName("ISAC_USER_MODIFIED_SMS");
												eh.raiseEvent();
											}
										} catch (Exception e) {
											Logger.log("Error occurred while sending SMS/Mail", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
										}

									} else if (updResult == -9) {
										errorDtls.append("502,");
									} else {
										errorDtls.append("505,");
									}
								} else {
									checkIsDuplicateData = true;
								}
							}
						}
					} catch (Exception e) {
						Logger.log("Error in show User Details -> ", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
					}

					if (!checkIsDuplicateData) {
						errorData = validateErrors(errorDtls.toString());
						response = mapErrorCodeToDesc(errorData, iSACTicketNo);
					}
				} else {
					errorData = validateErrors(errorDtls.toString());
					response = mapErrorCodeToDesc(errorData, iSACTicketNo);
				}
			}

		} catch (Exception e) {
			Logger.log("modifyUserDetails -> Exception in AvUtilityAction....", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
		}

		return response.toString();
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private int updateUserData(Map<String, String> userData) {

		ArrayList queries = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();
		ArrayList<Object> params = null;
		ArrayList<Integer> paramTypes = null;
		StringBuffer updQry = new StringBuffer();

		int updtResult = -1;

		// String userType = userData.get("userType");
		String iSACTicketNo = userData.get("iSACTicketNo"); // UAMREFID
		String loginId = userData.get("loginId");
		String emailId = userData.get("emailId");
		String userName = userData.get("userName");
		String employeeNo = userData.get("employeeNo"); // employeeCode
//		String bankCode = userData.get("bankCode");
		String approvedBy = userData.get("approvedBy");
		String roleId = userData.get("roleId");

		String department = userData.get("department");
		String departmentCode = userData.get("departmentCode");
		String branchName = userData.get("branchName");
		String branchCode = userData.get("branchCode");
		String initiatedBy = userData.get("initiatedBy");

//		String branchName = bankCode;
		String employeeCode = employeeNo;

		String dob = "";
		String alternateEmailId = "";
		String gender = "";
		String mobile = "";
		String userRefNo = employeeNo;

		boolean isExists = isUserExists(GROUP_ID, loginId.toUpperCase());
		Logger.log("isUserExists..." + isExists, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

		String lsUserId = getUserDetails(GROUP_ID, loginId.toUpperCase());
		Logger.log("lsUserId..." + lsUserId, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

		if (isExists) {

			String firstName = "", middleName = "", lastName = "";
			try {
				if (userName != null && !"".equals(userName))
				{
					String tempNames[] = splitName(userName);
					firstName = (tempNames[0] == null ? "" : tempNames[0]);
					middleName = (tempNames[1] == null ? "" : tempNames[1]);
					lastName = (tempNames[2] == null ? "" : tempNames[2]);
				}				
			} catch (Exception e) {
				Logger.log("Error in splitting Names....", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
			}

			try {
				updQry = new StringBuffer();
				updQry.append(" UPDATE	UserMaster  SET						");
				updQry.append("			fax	= ?								");

				if (emailId != null && !emailId.isEmpty())
					updQry.append("		,emailId		= ?					");

				if (alternateEmailId != null && !alternateEmailId.isEmpty())
					updQry.append("		,alternateEmailId = ?				");

				if (firstName != null && !firstName.isEmpty())
					updQry.append("		,firstName	= ?						");

				if (middleName != null && !middleName.isEmpty())
					updQry.append("		,middleName	= ?							");

				if (lastName != null && !lastName.isEmpty())
					updQry.append("		,lastName	= ?							");

				if (gender != null && !gender.isEmpty())
					updQry.append("		, gender	= ?								");

				if (dob != null && !dob.equals(""))
					updQry.append("		,dob	= ?								");

				if (mobile != null && !mobile.equals(""))
					updQry.append("		,MOBILE	= ?								");

				if (roleId != null && !roleId.equals(""))
					updQry.append("		,roleId	= ?									");

				if (iSACTicketNo != null && !iSACTicketNo.equals(""))
					updQry.append("     ,UAMREFID= ?			              			");

				if (userRefNo != null && !userRefNo.equals(""))
					updQry.append("     ,USERREFNO= ?			              		");

				if (department != null && !department.isEmpty())
					updQry.append("     ,DEPARTMENT= ?			              	");

				if (departmentCode != null && !departmentCode.isEmpty())
					updQry.append("     ,departmentCode= ?			              	");

				if (employeeCode != null && !employeeCode.isEmpty())
					updQry.append("     ,employeeCode= ?			              	");

				if (branchName != null && !branchName.isEmpty())
					updQry.append("     ,branchName= ?			              	");

				if (branchCode != null && !branchCode.isEmpty())
					updQry.append("     ,branchCode= ?			              	");

				updQry.append("		,UPDATEDDATE = " + SQLRepository.getCurrentDatetime(GROUP_ID));
				updQry.append("     ,UPDATEDBY= ?			              		");
				updQry.append(" WHERE											");
				updQry.append(" 	groupId	= ?									");
				updQry.append(" 	AND	loginId	= ?				");

				queries.add(updQry.toString());

				params = new ArrayList<>();
				paramTypes = new ArrayList<>();

				params.add("");// fax
				paramTypes.add(0);

				if (emailId != null && !emailId.isEmpty()) {
					params.add(emailId);
					paramTypes.add(0);
				}

				if (alternateEmailId != null && !alternateEmailId.isEmpty()) {
					params.add(alternateEmailId);
					paramTypes.add(0);
				}

				if (firstName != null && !firstName.isEmpty()) {
					params.add(firstName);
					paramTypes.add(0);
				}

				if (middleName != null && !middleName.isEmpty()) {
					params.add(middleName);
					paramTypes.add(0);
				}

				if (lastName != null && !lastName.isEmpty()) {
					params.add(lastName);
					paramTypes.add(0);
				}

				if (gender != null && !gender.isEmpty()) {
					params.add(gender);
					paramTypes.add(0);
				}

				if (dob != null && !dob.isEmpty()) {
					params.add(dob);
					paramTypes.add(0);
				}

				if (mobile != null && !mobile.isEmpty()) {
					params.add(mobile);
					paramTypes.add(0);
				}

				if (roleId != null && !roleId.isEmpty()) {
					params.add(roleId);
					paramTypes.add(0);
				}

				if (iSACTicketNo != null && !iSACTicketNo.isEmpty()) {
					params.add(iSACTicketNo);
					paramTypes.add(0);
				}

				if (userRefNo != null && !userRefNo.isEmpty()) {
					params.add(userRefNo);
					paramTypes.add(0);
				}

//				if (bankCode != null && !bankCode.isEmpty()) {
//					params.add(bankCode);
//					paramTypes.add(0);
//				}

				if (department != null && !department.isEmpty()) {
					params.add(department);
					paramTypes.add(0);
				}

				if (departmentCode != null && !departmentCode.isEmpty()) {
					params.add(departmentCode);
					paramTypes.add(0);
				}

				if (employeeCode != null && !employeeCode.isEmpty()) {
					params.add(employeeCode);
					paramTypes.add(0);
				}

				if (branchName != null && !branchName.isEmpty()) {
					params.add(branchName);
					paramTypes.add(0);
				}

				if (branchCode != null && !branchCode.isEmpty()) {
					params.add(branchCode);
					paramTypes.add(0);
				}

				params.add(approvedBy);
				paramTypes.add(0);
				params.add(GROUP_ID);
				paramTypes.add(0);
				params.add(loginId.toUpperCase());
				paramTypes.add(0);

				Logger.log("update User Master..." + loginId.toUpperCase(), callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

				Logger.log(" updQry : " + updQry + "\n params : " + params, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

				paramsList.add(params);
				paramTypesList.add(paramTypes);

				try {
					updtResult = repository.executeBatch(queries, paramsList, paramTypesList, GROUP_ID);

					if(updtResult > 0)
					{
						RGUserController usrCntrl = new RGUserController();

						/**** Code to insert in UserMasterActivity **/

						try{
							int result1 = usrCntrl.addUserMasterActivity(loginId.toUpperCase(), approvedBy,"A","ISAC User Modification",GROUP_ID,initiatedBy); 
						}
						catch(Exception e)
						{
							Logger.log("Error occurred while calling addUserMasterActivity for loginId :"+loginId, callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
						}

						/*** Code to insert in UserMasterActivity **/
					}

				} catch (Throwable t) {
					updtResult = -1;
					Logger.log("Error in modifyEntityUser inner catch", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
				}
			} catch (Throwable t) {
				Logger.log("Exception in modifyEntityUser", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
				updtResult = -1;
			}
		} else {
			updtResult = -9;
		}

		return updtResult;
	}

	public String lockUnlockUser(String request, String lsAction) {
		Map<String, String> userData = new HashMap<>();
		JSONObject userDtls = new JSONObject();
		JSONObject response = new JSONObject();
		String errorData = "";
		errorDtls = new StringBuffer();
		try {
			if (isValidRequest(request))
				userData = getJSONData(request);
			else
				errorDtls.append("501,");

		} catch (Exception e) {
			Logger.log("Error in IsacAvUtilityAction....", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
		}

		String iSACTicketNo = userData.get("iSACTicketNo");
		String loginId = userData.get("loginId");
		String emailId = userData.get("emailId");
		String initiatedBy = userData.get("initiatedBy");
		String approvedBy = userData.get("approvedBy");

		if (!notBlank(iSACTicketNo)) {
			errorDtls.append("517,");
		}

		if (!loginId.equals("") && errorDtls.length() == 0) {
			try {
				boolean isUserExist = isUserExists(GROUP_ID, loginId);

				if (isUserExist) {
					userDtls = showUserDetails(lsAction, userData);

					if (userDtls != null && userDtls.length() > 0) {
						String tmpEmail = userDtls.getString("emailId");
						String tmpDob = userDtls.getString("dob");
						String isDelete = userDtls.getString("isDeleted");
						String isDormant = userDtls.getString("isDormant");
						String isActive = userDtls.getString("isActive");
						String isLocked = userDtls.getString("isLocked");

						Logger.log("tmpEmail = " + tmpEmail + "\n tmpDob = " + tmpDob, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

						Logger.log("Action = " + lsAction + "\n isActive = " + isActive + "\n isDormant : " + isDormant, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

						boolean lockProcess = true;

						if (lsAction.equals("lock") && isLocked.equals("Y")) {
							errorDtls.append("534,");
							lockProcess = false;
						} else if (lsAction.equals("unlock") && isLocked.equals("N")) {
							errorDtls.append("12,");
							lockProcess = false;

							if (isActive.equals("N")) {
								errorDtls.append("527,");
								lockProcess = false;
							}
						} else if (lsAction.equals("enable") && isActive.equals("Y") && isDormant.equals("N")) {
							errorDtls.append("8,");
							lockProcess = false;
						} else if ((lsAction.equals("disable") && isDelete.equals("Y")) || (lsAction.equals("enable") && isDelete.equals("Y"))) {
							errorDtls.append("13,");
							lockProcess = false;
						} else if (lsAction.equals("disable") && isActive.equals("N")) {
							errorDtls.append("9,");
							lockProcess = false;
						} else if (lsAction.equals("delete") && isDelete.equals("Y")) {
							errorDtls.append("10,");
							lockProcess = false;
						} else if (lsAction.equals("reopen") && isDelete.equals("N")) {
							errorDtls.append("11,");
							lockProcess = false;
						}

						if (!lsAction.equals("delete") && !lsAction.equals("reopen") && !lsAction.equals("enable") && !lsAction.equals("disable")) {
							if (!lsAction.equalsIgnoreCase("enable") && isActive.equals("N")) {
								errorDtls.append("527,");
								lockProcess = false;
							}
							if (isDelete.equals("Y")) {
								errorDtls.append("529,");
								lockProcess = false;
							}
							if (isDormant.equals("Y")) {
								errorDtls.append("530,");
								lockProcess = false;
							}

						} else {
//							if (!dob.equals("") && !tmpDob.equalsIgnoreCase(dob)) {
//								errorDtls.append("524,");
//								lockProcess = false;
//							}
							if (!emailId.equals("") && !tmpEmail.equalsIgnoreCase(emailId)) {
								errorDtls.append("524,");
								lockProcess = false;
							}
						}
						if (lockProcess) {
							int result = lockUnlockUserData(lsAction, loginId, initiatedBy, approvedBy);

							if (result > 0) {
								errorDtls.append("0,");
							} else {
								switch (lsAction) {
								case "delete":
									errorDtls.append("11,");
									break;
								case "lock":
									errorDtls.append("12,");
									break;
								case "unlock":
									errorDtls.append("15,");
									break;
								case "disable":
									errorDtls.append("16,");
									break;
								case "enable":
									errorDtls.append("17,");
									break;
								case "reopen":
									errorDtls.append("18,");
									break;
								default:
									errorDtls.append("19,");
									break;
								}
							}
						}

					} else {
						errorDtls.append("502,");
					}
				} else {
					errorDtls.append("502,");
				}
			} catch (Exception e) {
				Logger.log("Error in Authentication Data....", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
			}
		} else {
			errorDtls.append("501,");
		}

		errorData = validateErrors(errorDtls.toString());
		response = mapErrorCodeToDesc(errorData, iSACTicketNo);

		return response.toString();

	}

	@SuppressWarnings("unused")
	public String reset(String request, String action) {
		HashMap<String, String> userData = new HashMap<>();
		JSONObject userDtls = new JSONObject();
		JSONObject response = new JSONObject();
		errorDtls = new StringBuffer();
		String errorData = "";
//		try {
//			if (isValidRequest(request))
//				userData = getJSONData(request, userType);
//			else
//				errorDtls.append("501,");
//
//			Logger.log("isValidRequest...." + isValidRequest(request) + "\n request " + request, callerFileName, logFileName, null, Logger.INFO, groupId);
//
//		} catch (Exception e) {
//			Logger.log("Error in reset....", callerFileName, logFileName, e, Logger.CRITICAL, groupId);
//		}
//
//		if (!notBlank(ref_no)) {
//			errorDtls.append("517,");
//		}

//
//		if (!loginId.equals("") && errorDtls.length() == 0) {
//			try {
//				userDtls = showUserDetails(request, userType);
//
//				if (userDtls != null && userDtls.length() > 0) {
//					String tmpEmail = getObjectData(userDtls, "Description", "emailId");
//					String tmpDob = getObjectData(userDtls, "Description", "dob");
//					String tmpUserId = getObjectData(userDtls, "Description", "UserId");
//					String tmpMob = getObjectData(userDtls, "Description", "mobile_No");
//					String tmpRole = getObjectData(userDtls, "Description", "Bank_Role");
//					String isActive = getObjectData(userDtls, "Description", "isActive");
//					String isLocked = getObjectData(userDtls, "Description", "isLocked");
//					String isDelete = getObjectData(userDtls, "Description", "isDeleted");
//					String isDormant = getObjectData(userDtls, "Description", "isDormant");
//					String roleName = getObjectData(userDtls, "Description", "role_name");
//
//					if (tmpMob.contains("-"))
//						tmpMob = tmpMob.split("-", -1)[1];
//
//					Logger.log("tmpEmail = " + tmpEmail + "\n tmpDob = " + tmpDob, callerFileName, logFileName, null, Logger.INFO, groupId);
//
//					String param = "";
//
//					if (tmpRole.trim().equals("BNKADM"))
//						errorDtls.append("531,");
//					else if ("API USER".contains(roleName.trim().toUpperCase()))
//						errorDtls.append("544,");
//					else if (!tmpDob.equalsIgnoreCase(dob) || !tmpEmail.equalsIgnoreCase(emailId))
//						errorDtls.append("524,");
//					else if (!tmpMob.equalsIgnoreCase(mobileNumber))
//						errorDtls.append("513,");
//					else if (isActive.equals("N"))
//						errorDtls.append("527,");
//					else if (isLocked.equals("Y"))
//						errorDtls.append("528,");
//					else if (isDelete.equals("Y"))
//						errorDtls.append("529,");
//					else if (isDormant.equals("Y"))
//						errorDtls.append("530,");
//					else {
//						errorDtls.append("0,");
//
//						// sendPassResetEmail(loginId, tmpEmail, tmpUserId, "ISAC");
//
//						EventHandler eh = new EventHandler();
//						eh.setGroupId(groupId);
//						eh.setUserId(userID);
//						eh.setLoginId(loginId);
//						if (!emailId.isEmpty()) {
//							eh.setLoginId(loginId);
//							eh.setEventName("ISAC_USER_PWD_RESET_MAIL");
//							eh.raiseEvent();
//						}
//
//						if (!mobileNumber.isEmpty()) {
//							eh.setEventName("ISAC_USER_PWD_RESET_SMS");
//							eh.raiseEvent();
//						}
//					}
//
//				} else
//					errorDtls.append("502,");
//			} catch (Exception e) {
//				Logger.log("Error in Authentication Data....", callerFileName, logFileName, e, Logger.CRITICAL, groupId);
//			}
//		} else {
//			errorDtls.append("501,");
//		}
//
//		errorData = validateErrors(errorDtls.toString());
//		response = mapErrorCodeToDesc(errorData);
//
//		try {
//			int updateResult = updateResponse(response.toString(), loginId, userType);
//			Logger.log("updateResponse...Result : " + updateResult, callerFileName, logFileName, null, Logger.INFO, groupId);
//
//		} catch (Exception e) {
//			Logger.log("Error in updateResponse....", callerFileName, logFileName, e, Logger.CRITICAL, groupId);
//		}

		return response.toString();

	}

	private int lockUnlockUserData(String action, String loginId) {
		ArrayList<Object> updtParams = new ArrayList<>();
		ArrayList<Integer> updtParamTypes = new ArrayList<>();
		StringBuffer updtQry = new StringBuffer();
		int updtResult = -1;

		try {
			updtQry.append(" UPDATE userMaster		");
			updtQry.append(" SET  					");

			if (action.equalsIgnoreCase("lock"))
			{
				updtQry.append(" 	isLocked = 'Y' 		");
				updtQry.append(" 	isDeleted = 'N' 	");
				updtQry.append(" 	isActive = 'Y'	 	");
				updtQry.append(" 	isDormant = 'N'		");
			}
			else if (action.equalsIgnoreCase("unlock"))
			{
				updtQry.append(" 	isLocked = 'N' 		");
				updtQry.append(" 	isDeleted = 'N' 	");
				updtQry.append(" 	isActive = 'Y'	 	");
				updtQry.append(" 	isDormant = 'N'		");
			}
			else if (action.equalsIgnoreCase("disable")) {
				updtQry.append(" 	isActive = 'N'	 	");
				updtQry.append(" 	isDeleted = 'N' 	");
				updtQry.append(" 	isLocked = 'N'	 	");
				updtQry.append(" 	isDormant = 'N'		");
//				updtQry.append(" 	INACTIVE_DATE = LOCALTIMESTAMP  ");
			} else if (action.equalsIgnoreCase("enable")) {
				updtQry.append(" 	isActive = 'Y', 	");
				updtQry.append(" 	isDeleted = 'N' 	");
				updtQry.append(" 	isLocked = 'N'	 	");
				updtQry.append(" 	isDormant = 'N'		");
//				updtQry.append(" 	DORMANTUSERREOPENDATE = LOCALTIMESTAMP,		");
//				updtQry.append(" 	INACTIVE_DATE = NULL  						");
			} else if (action.equalsIgnoreCase("delete")) {
				updtQry.append(" 	isActive = 'N',	 	");
				updtQry.append(" 	isDeleted = 'Y'		");
				updtQry.append(" 	isLocked = 'N'	 	");
				updtQry.append(" 	isDormant = 'N'		");
//				updtQry.append(" 	DELETE_DATE = LOCALTIMESTAMP  ");
			} else if (action.equalsIgnoreCase("reopen")) {
				updtQry.append(" 	isActive = 'Y',	 	");
				updtQry.append(" 	isDeleted = 'N' 	");
				updtQry.append(" 	isLocked = 'N'	 	");
				updtQry.append(" 	isDormant = 'N'		");
//				updtQry.append(" 	DELETE_DATE = NULL  ");
			} else {
				updtQry.append(" 	isActive = 'Y' 		");
			}

//			updtQry.append("     ,MAKERDATE= LOCALTIMESTAMP	    ");
//			updtQry.append("     ,CHECKERDATE= LOCALTIMESTAMP   ");
//			updtQry.append("     ,MAKERID= 'ISAC'			    ");
//			updtQry.append("     ,CHECKERID= 'ISAC'			    ");

			updtQry.append("     ,UPDATEDULID=    				").append("'").append(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)).append("'");
			updtQry.append("     ,UPDATEDDATE= LOCALTIMESTAMP   		");
			updtQry.append("     ,UPDATEDBY= 'ISAC'			    ");
			updtQry.append(" WHERE 								");
			updtQry.append(" 	loginID = ? 		");

			updtParams.add(loginId.toUpperCase());
			updtParamTypes.add(0);

			updtResult = repository.executeQuery(updtQry, updtParams, updtParamTypes, GROUP_ID);
			Logger.log(" lockUnlockUserData : updtQuery :  " + updtQry.toString() + "\n params:  " + updtParams + "\n updtResult = " + updtResult, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

		} catch (Throwable t) {
			Logger.log("Error in lockUnlockUserData .. ", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
		} finally {
			updtQry = null;
			updtParams = null;
			updtParamTypes = null;
		}

		return updtResult;
	}
	
	private int lockUnlockUserData(String action, String loginId, String initiatedBy, String approvedBy) {
		ArrayList<Object> updtParams = new ArrayList<>();
		ArrayList<Integer> updtParamTypes = new ArrayList<>();
		StringBuffer updtQry = new StringBuffer();
		int updtResult = -1;

		try {
			updtQry.append(" UPDATE userMaster		");
			updtQry.append(" SET  					");

			if (action.equalsIgnoreCase("lock"))
			{
				updtQry.append(" 	isLocked = 'Y', 		");
				updtQry.append(" 	isDeleted = 'N', 	");
				updtQry.append(" 	isActive = 'Y', 	");
				updtQry.append(" 	isDormant = 'N'		");
			}
			else if (action.equalsIgnoreCase("unlock"))
			{
				updtQry.append(" 	isLocked = 'N', 		");
				updtQry.append(" 	isDeleted = 'N', 	");
				updtQry.append(" 	isActive = 'Y',	 	");
				updtQry.append(" 	isDormant = 'N'		");
			}
			else if (action.equalsIgnoreCase("disable")) {
				updtQry.append(" 	isActive = 'N',	 	");
				updtQry.append(" 	isDeleted = 'N', 	");
				updtQry.append(" 	isLocked = 'N',	 	");
				updtQry.append(" 	isDormant = 'N'		");
//				updtQry.append(" 	INACTIVE_DATE = LOCALTIMESTAMP  ");
			} else if (action.equalsIgnoreCase("enable")) {
				updtQry.append(" 	isActive = 'Y', 	");
				updtQry.append(" 	isDeleted = 'N', 	");
				updtQry.append(" 	isLocked = 'N',	 	");
				updtQry.append(" 	isDormant = 'N'		");
//				updtQry.append(" 	DORMANTUSERREOPENDATE = LOCALTIMESTAMP,		");
//				updtQry.append(" 	INACTIVE_DATE = NULL  						");
			} else if (action.equalsIgnoreCase("delete")) {
				updtQry.append(" 	isActive = 'N',	 	");
				updtQry.append(" 	isDeleted = 'Y',		");
				updtQry.append(" 	isLocked = 'N',	 	");
				updtQry.append(" 	isDormant = 'N'		");
//				updtQry.append(" 	DELETE_DATE = LOCALTIMESTAMP  ");
			} else if (action.equalsIgnoreCase("reopen")) {
				updtQry.append(" 	isActive = 'Y',	 	");
				updtQry.append(" 	isDeleted = 'N', 	");
				updtQry.append(" 	isLocked = 'N',	 	");
				updtQry.append(" 	isDormant = 'N'		");
//				updtQry.append(" 	DELETE_DATE = NULL  ");
			} else {
				updtQry.append(" 	isActive = 'Y' 		");
			}

			/*if (action.equalsIgnoreCase("lock"))
				updtQry.append(" 	isLocked = 'Y' 		");
			else if (action.equalsIgnoreCase("unlock"))
				updtQry.append(" 	isLocked = 'N' 		");
			else if (action.equalsIgnoreCase("disable")) {
				updtQry.append(" 	isActive = 'N'	 	");
//				updtQry.append(" 	INACTIVE_DATE = LOCALTIMESTAMP  ");
			} else if (action.equalsIgnoreCase("enable")) {
				updtQry.append(" 	isActive = 'Y', 	");
				updtQry.append(" 	isDormant = 'N'		");
//				updtQry.append(" 	DORMANTUSERREOPENDATE = LOCALTIMESTAMP,		");
//				updtQry.append(" 	INACTIVE_DATE = NULL  						");
			} else if (action.equalsIgnoreCase("delete")) {
				updtQry.append(" 	isActive = 'N',	 	");
				updtQry.append(" 	isDeleted = 'Y'		");
//				updtQry.append(" 	DELETE_DATE = LOCALTIMESTAMP  ");
			} else if (action.equalsIgnoreCase("reopen")) {
				updtQry.append(" 	isActive = 'Y',	 	");
				updtQry.append(" 	isDeleted = 'N' 	");
//				updtQry.append(" 	DELETE_DATE = NULL  ");
			} else {
				updtQry.append(" 	isActive = 'Y' 		");
			}*/

//			updtQry.append("     ,MAKERDATE= LOCALTIMESTAMP	    ");
//			updtQry.append("     ,CHECKERDATE= LOCALTIMESTAMP   ");
//			updtQry.append("     ,MAKERID= ?			    ");
//			updtQry.append("     ,CHECKERID= ?			    ");

			updtQry.append("     ,UPDATEDULID=    				").append("'").append(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)).append("'");
			updtQry.append("     ,UPDATEDDATE= LOCALTIMESTAMP  		");
			updtQry.append("     ,UPDATEDBY= ?			    ");
			updtQry.append(" WHERE 								");
			updtQry.append(" 	loginID = ? 		");
			
			
			//updtParams.add(initiatedBy.toUpperCase());
			//updtParamTypes.add(0);
			
			//updtParams.add(approvedBy.toUpperCase());
			//updtParamTypes.add(0);
			
			updtParams.add(approvedBy.toUpperCase());
			updtParamTypes.add(0);

			updtParams.add(loginId.toUpperCase());
			updtParamTypes.add(0);

			updtResult = repository.executeQuery(updtQry, updtParams, updtParamTypes, GROUP_ID);
			Logger.log(" lockUnlockUserData : updtQuery :  " + updtQry.toString() + "\n params:  " + updtParams + "\n updtResult = " + updtResult, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);
			
			if(updtResult > 0)
			{
				RGUserController usrCntrl = new RGUserController();

				/**** Code to insert in UserMasterActivity **/

				try{
					int result1 = usrCntrl.addUserMasterActivity(loginId, approvedBy,"A","ISAC User Updation-"+action,GROUP_ID,initiatedBy); 
				}
				catch(Exception e)
				{
					Logger.log("Error occurred while calling addUserMasterActivity for loginId :"+loginId, callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
				}

				/*** Code to insert in UserMasterActivity **/
			}
		
		} catch (Throwable t) {
			Logger.log("Error in lockUnlockUserData .. ", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
		} finally {
			updtQry = null;
			updtParams = null;
			updtParamTypes = null;
		}

		return updtResult;
	}

	private String checkAllValidation(Map<String, String> userData, String asRequestType) {
		try {

			String userType = userData.get("userType");
			// String iSACTicketNo = userData.get("iSACTicketNo");
			String loginId = userData.get("loginId");
			String emailId = userData.get("emailId");
			String userName = userData.get("userName");
			String employeeNo = userData.get("employeeNo");
//			String bankCode = userData.get("bankCode");
			String approvedBy = userData.get("approvedBy");
			// String roleId = userData.get("roleId");
			String branchCode = userData.get("branchCode"); // UserRefNo
			// String ipAddress = userData.get("ipAddress");
			String role = userData.get("role");
			String mobileNumber = "";
			String dob = "";

			String department = userData.get("department");
			String departmentCode = userData.get("departmentCode");
			String branchName = userData.get("branchName");

			String firstName = "", middleName = "", lastName = "";
			try {
				if (userName != null && !"".equals(userName))
				{
					String tempNames[] = splitName(userName);
					firstName = (tempNames[0] == null ? "" : tempNames[0]);
					middleName = (tempNames[1] == null ? "" : tempNames[1]);
					lastName = (tempNames[2] == null ? "" : tempNames[2]);
				}
			} catch (Exception e) {
				Logger.log("Error in splitting Names....", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
			}

			if (notBlank(loginId)) {
				if (!validateAlphaNumericWithSpace(loginId, 15)) {
					errorDtls.append("502,");
				}
			} else {
				errorDtls.append("502,");
			}

			if (notBlank(middleName)) {
				if (!validateCharacter(middleName, 1, 100)) {
					errorDtls.append("511,");
				}
			}

			if (asRequestType.equals("add")) {

				// above validations are for
				if (!notBlank(employeeNo)) {
					errorDtls.append("551,");
				} else if (!validateAlphaNumericWithoutSpace(employeeNo, 100)) {
					errorDtls.append("519,");
				}

				if (!notBlank(role)) {
					errorDtls.append("552,");
				} else if (!validateAlphaNumericWithSpace(role, 100)) {
					errorDtls.append("3,");
				}

				if (isValidRoleType(GROUP_ID, role, userType).equals("")) {
					errorDtls.append("3,");
				}

				if (!notBlank(emailId)) {
					errorDtls.append("553,");
				} else if (!isValidBankEmail(emailId)) {
					errorDtls.append("7,");
				}

				if (!notBlank(firstName)) {
					errorDtls.append("554,");
				} else if (!validateCharacter(firstName, 1, 100)) {
					errorDtls.append("510,");
				}

				if (!notBlank(lastName)) {
					errorDtls.append("555,");
				} else if (!validateCharacter(lastName, 1, 100)) {
					errorDtls.append("512,");
				}

//				// branchName = bankCode;
//				if (!notBlank(bankCode)) {
//					errorDtls.append("545,");
//				}

				if (!notBlank(department)) {
					errorDtls.append("556,");
				} else if (!validateAlphaNumericWithSpaceCharacter(department, 200)) {
					errorDtls.append("548,");
				}

				if (!notBlank(departmentCode)) {
					errorDtls.append("557,");
				} else if (!validateCharacter(departmentCode, 1, 100)) {
					errorDtls.append("549,");
				}

				if (!notBlank(branchName)) {
					errorDtls.append("558,");
				} else if (!validateAlphaNumericWithSpaceCharacter(branchName, 200)) {
					errorDtls.append("550,");
				}

				if (!notBlank(branchCode)) {
					errorDtls.append("559,");
				} else if (!validateAlphaNumericWithSpace(branchCode, 150)) {
					errorDtls.append("6,");
				}

			} else if (asRequestType.equals("modify")) {

				if (notBlank(employeeNo)) {
					if (!validateAlphaNumericWithoutSpace(employeeNo, 100)) {
						errorDtls.append("519,");
					}
				}

				if (notBlank(role)) {
					if (!validateAlphaNumericWithSpace(role, 100)) {
						errorDtls.append("3,");
					}
					if (isValidRoleType(GROUP_ID, role, userType).equals("")) {
						errorDtls.append("3,");
					}
				}

				if (notBlank(emailId)) {
					if (!isValidBankEmail(emailId)) {
						errorDtls.append("7,");
					}
				}

				if (notBlank(firstName)) {
					if (!validateCharacter(firstName, 1, 100)) {
						errorDtls.append("510,");
					}
				}

				if (notBlank(lastName)) {
					if (!validateCharacter(lastName, 1, 100)) {
						errorDtls.append("512,");
					}
				}

				if (notBlank(mobileNumber)) {
					if (mobileNumber.length() < 10) {
						errorDtls.append("513,");
					} else {
						if (!validatePhoneNumber(mobileNumber, 23)) {
							errorDtls.append("513,");
						}
					}
				}

				if (notBlank(dob)) {
					if (!isValidBirthDate(dob)) {
						errorDtls.append("521,");
					}
				}

				if (notBlank(branchCode)) {
					if (!notBlank(branchCode) || !validateAlphaNumericWithSpace(branchCode, 150)) {
						errorDtls.append("6,");
					}
				}

//				if (notBlank(bankCode)) {
//					if (!notBlank(bankCode)) {
//						errorDtls.append("545,");
//					}
//				}

				if (notBlank(department)) {
					if (!validateAlphaNumericWithSpaceCharacter(department, 200)) {
						errorDtls.append("548,");
					}
				}

				if (notBlank(departmentCode)) {
					if (!validateCharacter(departmentCode, 1, 100)) {
						errorDtls.append("549,");
					}
				}

				if (notBlank(branchName)) {
					if (!validateCharacter(branchName, 1, 200)) {
						errorDtls.append("550,");
					}
				}
			}

			if (!notBlank(approvedBy)) {
				errorDtls.append("546,");
			}

		} catch (Exception e) {
			Logger.log("Error in checkAllValidation....", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
		}

		return errorDtls.toString();
	}

	@SuppressWarnings("rawtypes")
	private JSONObject mapErrorCodeToDesc(String lsError, String iSACTicketNo) {

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer selQry = new StringBuffer();
		ArrayList result = new ArrayList();
		JSONObject errorList = new JSONObject();
		JSONObject response = new JSONObject();
		try {
			selQry.append(" select	distinct						");
			selQry.append("		ErrorCode,  						");// 0
			selQry.append("		ErrorDescription  					");// 1
			selQry.append("	from 									");
			selQry.append("		ISACERRORDETAILS					");
			selQry.append("		WHERE								");
			selQry.append("		ErrorCode IN (" + lsError + ")		");
			selQry.append("	AND upper(trnType) = 'USERAPI'			");

			try {
				response.put("iSACTicketNo", iSACTicketNo);
				result = repository.getRepositoryItems(selQry, params, paramTypes, GROUP_ID);

				String[] temp = null;
				boolean successFlag = false;
				if (result != null && !result.isEmpty()) {
					String errorMsg = "", responseMsg = "";
					for (int i = 0; i < result.size(); i++) {
						temp = (String[]) result.get(i);
						String code = temp[0] == null ? "" : temp[0];

						if (code.equalsIgnoreCase("0") || code.equalsIgnoreCase("00"))
							successFlag = true;

						errorMsg = temp[1];
						responseMsg = responseMsg + "," + code + "-" + errorMsg;

					}

					if (responseMsg.startsWith(","))
						responseMsg = responseMsg.substring(1, responseMsg.length());

					if (successFlag) {
						response.put("ErrorCode", "0");
						response.put("ErrorMessage", responseMsg);
						// response.put("Success", errorList);

					} else {
						response.put("ErrorCode", "99");
						response.put("ErrorMessage", responseMsg);
						// response.put("Failure", errorList);

					}
				}

				Logger.log("errorList : " + errorList, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

			} catch (Throwable t) {
				Logger.log("Error in mapErrorCodeToDesc inner ", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
			}
		} catch (Throwable t) {
			Logger.log("Error in mapErrorCodeToDesc outer ", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
		} finally {
			params = null;
			paramTypes = null;
			selQry = null;
			result = null;
		}
		return response;
	}

	private String randomString(int len) {
		// Capital O and small l and 0 and 1 removed to avoid confusion for user
		String ranAlphabets = "ABCDEFGHIJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz";
		// Capital O and small l and 0 and 1 removed to avoid confusion for user
		String ranAlphabetsNum = "ABCDEFGHIJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
		String ranSpecial = "([@#$%^&+=])";
		String ranNum = "23456789";

		java.security.SecureRandom random = new java.security.SecureRandom();
		StringBuilder finalRanString = new StringBuilder(len);

		for (int i = 0; i < len; i++) {
			switch (i) {
			case 0: // ranAlphabets
				finalRanString.append(ranAlphabets.charAt(random.nextInt(ranAlphabets.length())));
				break;
			case 1: // ranNum
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			case 2: // ranAlphabets
				finalRanString.append(ranAlphabets.charAt(random.nextInt(ranAlphabets.length())));
				break;
			case 3: // ranAlphabets
				finalRanString.append(ranAlphabets.charAt(random.nextInt(ranAlphabets.length())));
				break;
			case 4: // ranAlphabets
				finalRanString.append(ranAlphabets.charAt(random.nextInt(ranAlphabets.length())));
				break;
			case 5: // ranAlphabetsNum
				finalRanString.append(ranAlphabetsNum.charAt(random.nextInt(ranAlphabetsNum.length())));
				break;
			case 6: // ranSpecial
				finalRanString.append(ranSpecial.charAt(random.nextInt(ranSpecial.length())));
				break;
			case 7: // ranAlphabetsNum
				finalRanString.append(ranAlphabetsNum.charAt(random.nextInt(ranAlphabetsNum.length())));
				break;
			case 8: // ranAlphabets
				finalRanString.append(ranAlphabets.charAt(random.nextInt(ranAlphabets.length())));
				break;
			case 9: // ranAlphabetsNum
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			case 10: // ranAlphabets
				finalRanString.append(ranNum.charAt(random.nextInt(ranNum.length())));
				break;
			}
		}

		return finalRanString.toString();
	}

	private String genratePassword() {
		String password = "";
		try {
			password = randomString(8);
		} catch (Exception t) {
			Logger.log("Error in genratePassword ISACIntegrationService ..", callerFileName, logFileName, null, Logger.INFO, GROUP_ID);
		}

		return password;
	}

	public boolean isValidRequest(String request) {
		boolean isValid = false;
		try {
			new JSONObject(request);
			isValid = true;
		} catch (Exception e) {
			isValid = false;
		}
		return isValid;
	}

	private boolean notBlank(String value) {
		boolean isValid = true;
		if (value == null || value.trim().equals(""))
			isValid = false;

		return isValid;
	}

	private String validateErrors(String lsError) {
		String temp = lsError;

		if (lsError.contains(",")) {
			String[] templsError = lsError.split(",");
			lsError = "";

			for (int i = 0; i < templsError.length; i++) {
				if (!lsError.contains(templsError[i]))
					lsError = lsError + "'" + templsError[i] + "',";
			}

			if (lsError.endsWith(","))
				lsError = lsError.substring(0, lsError.length() - 1);
		}

		Logger.log("lsError Before ..." + temp + " & lsError After ..." + lsError, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

		return lsError;
	}

	@SuppressWarnings({ "unused", "rawtypes" })
	private String getRoles(String groupId, String arRoleID) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		ArrayList recordData = new ArrayList();
		arRoleID = getSQLFormattedTrnList(groupId, arRoleID);
		String roleType = "";

		StringBuffer selQry = new StringBuffer();

		selQry.append(" SELECT								 ");
		selQry.append("		API_Role						 ");
		selQry.append(" FROM								 ");
		selQry.append("		ROLE_MST						 ");
		selQry.append(" WHERE								 ");
		selQry.append(" 	TO_CHAR(RoleID) IN (" + arRoleID + ")");

		try {
			recordData = repository.getRepositoryItems(selQry, params, paramTypes, groupId.toUpperCase());

			if (recordData != null && !recordData.isEmpty()) {
				for (int i = 0; i < recordData.size(); i++) {
					String temp[] = (String[]) recordData.get(i);
					String tmproleType = temp[0] == null ? "" : temp[0];

					if (!roleType.equals(""))
						roleType += "," + tmproleType;
					else
						roleType = tmproleType;
				}
			}

			Logger.log("getRoles : " + roleType, callerFileName, logFileName, null, Logger.INFO, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getRoles", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
			recordData = null;
		} finally {
			params = null;
			paramTypes = null;
			recordData = null;
			selQry = null;
		}

		return roleType;
	}

	public static String getSQLFormattedTrnList(String groupId, String trn) {
		String trnList = trn;

		try {
			if (trn.trim().contains(",")) {
				trnList = "";
				String[] trnCSVList = trn.trim().split(",");

				for (int i = 0; i < trnCSVList.length; i++) {
					trnList += "'" + trnCSVList[i] + "',";
				}
			} else {
				trnList = "'" + trnList + "'";
			}

			if (trnList.trim().endsWith(","))
				trnList = trnList.trim().substring(0, trnList.trim().length() - 1);

			if (trnList.trim().startsWith(","))
				trnList = trnList.trim().substring(1, trnList.trim().length());

		} catch (Throwable t) {
			Logger.log("Error in getSQLFormattedTrnList", callerFileName, logFileName, t, Logger.CRITICAL, groupId);
		}

		return trnList;
	}

	private String[] splitName(String givenName) {
		givenName = givenName.trim();

		String name[] = new String[3];
		String tempNameSplit[] = givenName.split(" ");

		if (tempNameSplit.length == 1)
			name = new String[] { tempNameSplit[0], "", "." };
		else if (tempNameSplit.length == 2)
			name = new String[] { tempNameSplit[0], "", tempNameSplit[1] };
		else if (tempNameSplit.length > 2) {
			String temp = "";
			for (int i = 1; i < tempNameSplit.length - 1; i++)
				temp = temp + " " + tempNameSplit[i];

			temp = temp.trim();
			name = new String[] { tempNameSplit[0], temp, tempNameSplit[tempNameSplit.length - 1] };
		}

		return name;
	}

	@SuppressWarnings("rawtypes")
	private JSONObject checkIsDuplicateData(String loginId, Map<String, String> userData) {
		ArrayList result = new ArrayList();
		JSONObject response = new JSONObject();
		String errorDtls = "";

		try {
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer query = new StringBuffer();

			query.append(" SELECT 														");
			query.append("   	u.loginId, 						                        ");// 0
			query.append("   	u.mobile, 						                        ");// 1
			query.append("   	u.emailId, 						                        ");// 2
			query.append("   	u.dob, 							                        ");// 3
			query.append("   	u.roleId, 						                        ");// 4
			query.append("   	b.roleType,					                        	");// 5
			query.append("   	b.roleName					                        	");// 6
			query.append(" FROM 								                        ");
			query.append("   	UserMaster u,					                        ");
			query.append("   	Role_mst b					                     	    ");
			query.append(" WHERE								                        ");
			query.append(" u.loginId = ?			                        ");
			query.append(" AND TO_CHAR(u.roleID) = TO_CHAR(b.roleId)			        ");

			params.add(loginId.toUpperCase());
			paramTypes.add(0);

			result = repository.getRepositoryItems(query, params, paramTypes, GROUP_ID);

			if (result != null && result.size() > 0) {
				String mobileNumber = "";

				String roleId = userData.get("roleId");
				String iSACTicketNo = userData.get("iSACTicketNo");
				String emailId = userData.get("emailId");
				String dob = userData.get("dob");

				String temp[] = (String[]) result.get(0);
				String tempMob = temp[1] == null ? "" : temp[1].trim();
				String tempEmail = temp[2] == null ? "" : temp[2].trim();
				String tempDob = temp[3] == null ? "" : temp[3].trim();
				String tempRole = temp[4] == null ? "" : temp[4].trim();

				String newMob = mobileNumber;

				if (!"".equals(mobileNumber))
					newMob = "+91-" + mobileNumber;

				tempMob = tempMob.replace("IN", "+91");

				if (tempMob.equalsIgnoreCase(newMob) && !newMob.equals(""))
					errorDtls += "mobileNumber,";
				if (tempEmail.equalsIgnoreCase(emailId) && !emailId.equals(""))
					errorDtls += "emailId,";
				if (tempDob.equalsIgnoreCase(dob) && !dob.equals(""))
					errorDtls += "dob,";
				if (tempRole.equalsIgnoreCase(roleId) && !roleId.equals(""))
					errorDtls += "role,";

				if (errorDtls.endsWith(",") && errorDtls.length() > 1)
					errorDtls = errorDtls.substring(0, errorDtls.length() - 1);

				if (!errorDtls.equals("")) {
					response.put("iSACTicketNo", iSACTicketNo);
					response.put("ErrorCode", "99");
					response.put("ErrorMessage", errorDtls + " already assigned to this User.");
				}

				Logger.log("errorDtls : " + errorDtls + "\n old Role :" + tempRole + " New Role :" + roleId, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);
			}

		} catch (Throwable e) {
			Logger.log("Error in userDtls", callerFileName, logFileName, e, Logger.CRITICAL, GROUP_ID);
		}

		return response;
	}

	private boolean isValidBankEmail(String email) {

		if (email.trim().toLowerCase().endsWith("@hdfcbank.com") || email.trim().toLowerCase().endsWith("@in.hdfcbank.com")) {
			email = email.replaceAll("'", "");
			String regExpn = "^(([\\w-]+\\.)+[\\w-]+[\\w']+|([a-zA-Z]{1}|[\\w-]{2,}))@(hdfcbank\\.com|in.hdfcbank\\.com)$";

			Pattern pattern = Pattern.compile(regExpn, Pattern.CASE_INSENSITIVE);
			Matcher matcher = pattern.matcher(email);

			return matcher.matches();
		} else {
			return false;
		}

	}

	private boolean validateCharacter(String value, int minSize, int maxSize) {
		value = value.trim();
		if (value.length() < minSize) {
			return false;
		}
		if (value.length() > maxSize) {
			return false;
		}
		if (value.equals("")) {
			return false;
		}
		String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789.'&-@#";
		int strLen = value.length();
		char charArray[] = value.toCharArray();
		for (int i = 0; i < strLen; i++) {
			if ((validStr.indexOf(charArray[i])) == -1) {
				return false;
			}
		}
		validStr = null;
		return true;
	}

	private String checkInputValue(String value) {
		if (value == null || value.equals("null"))
			value = "";
		return value;
	}

	private boolean validateAlphaNumericWithoutSpace(String value, int maxSize) {
		value = checkInputValue(value);
		value = value.trim();
		if (value.length() > maxSize) {
			return false;
		}
		if (value.equals("")) {
			return false;
		}
		String validStr = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
		int strLen = value.length();
		char charArray[] = value.toCharArray();
		for (int i = 0; i < strLen; i++) {
			if ((validStr.indexOf(charArray[i])) == -1) {
				return false;
			}
		}
		validStr = null;
		return true;
	}

	private boolean validateAlphaNumericWithSpace(String value, int maxSize) {
		value = checkInputValue(value);
		value = value.trim();
		if (value.length() > maxSize) {
			return false;
		}
		if (value.equals("")) {
			return false;
		}
		String validStr = " 0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ_";
		int strLen = value.length();
		char charArray[] = value.toCharArray();
		for (int i = 0; i < strLen; i++) {
			if ((validStr.indexOf(charArray[i])) == -1) {
				return false;
			}
		}
		validStr = null;
		return true;
	}
	
	private boolean validateAlphaNumericWithSpaceCharacter(String value, int maxSize) {
		value = checkInputValue(value);
		value = value.trim();
		if (value.length() > maxSize) {
			return false;
		}
		if (value.equals("")) {
			return false;
		}
		String validStr = " 0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ-,_/.\\&;#";
		int strLen = value.length();
		char charArray[] = value.toCharArray();
		for (int i = 0; i < strLen; i++) {
			if ((validStr.indexOf(charArray[i])) == -1) {
				return false;
			}
		}
		validStr = null;
		return true;
	}

	private boolean validatePhoneNumber(String value, int maxSize) {
		value = checkInputValue(value);
		value = value.trim();
		if (value.length() > maxSize) {
			return false;
		}
		if (value.equals("")) {
			return false;
		}
		String validStr = "0123456789";
		int strLen = value.length();
		char charArray[] = value.toCharArray();
		for (int i = 0; i < strLen; i++) {
			if ((validStr.indexOf(charArray[i])) == -1) {
				return false;
			}
		}
		validStr = null;
		return true;
	}

	@SuppressWarnings("unused")
	private boolean validateName(String value, int maxSize) {
		value = checkInputValue(value);
		value = value.trim();
		if (value.length() > maxSize) {
			return false;
		}
		if (value.equals("")) {
			return false;
		}
		String validStr = " 0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ-,_/.\\&;";
		int strLen = value.length();
		char charArray[] = value.toCharArray();
		for (int i = 0; i < strLen; i++) {
			if ((validStr.indexOf(charArray[i])) == -1) {
				return false;
			}
		}
		validStr = null;
		return true;
	}

	public int updateEventType(String arLoginId) {
		ArrayList<Object> updtParams = new ArrayList<Object>();
		ArrayList<Integer> updtParamTypes = new ArrayList<Integer>();
		StringBuffer updtQry = new StringBuffer();
		int updtResult = -1;

		try {
			updtQry.append(" UPDATE USERMASTER						");
			updtQry.append(" SET  									");
			updtQry.append(" 	EVENTTYPE = 'NA',					");
			updtQry.append(" 	MAKERID = ?							");
			updtQry.append(" WHERE 									");
			updtQry.append(" 	loginID = ? 						");

			updtParams.add("ISACRESPONSE");
			updtParamTypes.add(0);
			updtParams.add(arLoginId.toUpperCase());
			updtParamTypes.add(0);

			updtResult = repository.executeQuery(updtQry, updtParams, updtParamTypes, GROUP_ID);

			Logger.log("updateEventType .. " + updtResult, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

		} catch (Throwable t) {
			Logger.log("Error in updateEventType .. ", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
		} finally {
			updtQry = null;
			updtParams = null;
			updtParamTypes = null;
		}

		return updtResult;
	}

	public int updateMakerCheckerDetails(String arLoginId, String arRequestedBy) {
		ArrayList<Object> updtParams = new ArrayList<Object>();
		ArrayList<Integer> updtParamTypes = new ArrayList<Integer>();
		StringBuffer updtQry = new StringBuffer();
		int updtResult = -1;

		/*
		 * if arRequestedBy is blank then requested by maker checker otherwise specific user like ISAC or from login Screen
		 */

		try {
			updtQry.append(" UPDATE USERMASTER						");
			updtQry.append(" SET  									");
			updtQry.append(" 	(MAKERID,							");
			updtQry.append(" 	CHECKERID, 							");
			updtQry.append(" 	MAKERDATE, 							");
			updtQry.append(" 	CHECKERDATE, 						");
			updtQry.append(" 	RESET_EMAIL_DATE,	 				");
			updtQry.append(" 	EVENTTYPE) =  						");

			if (!"".equals(arRequestedBy))
				updtQry.append("(select '" + arRequestedBy + "','" + arRequestedBy + "',LOCALTIMESTAMP,LOCALTIMESTAMP,LOCALTIMESTAMP,'RESET_EMAIL_TRIGGER' from DUAL) ");
			else
				updtQry.append("(select CREATEDBY,UPDATEDBY,CREATEDDATE,UPDATEDDATE,LOCALTIMESTAMP,'RESET_EMAIL_TRIGGER' from PWD_RESET_MAINT Where upper(loginID) = ? AND  STATUS = 'A' ORDER BY UPDATEDDATE  DESC FETCH FIRST ROW ONLY) ");

			updtQry.append(" WHERE 									");
			updtQry.append(" 	upper(loginID) = ? 					");

			if ("".equals(arRequestedBy)) {
				updtParams.add(arLoginId.toUpperCase());
				updtParamTypes.add(0);
			}
			updtParams.add(arLoginId.toUpperCase());
			updtParamTypes.add(0);

			updtResult = repository.executeQuery(updtQry, updtParams, updtParamTypes, GROUP_ID);

			if (updtResult > 0)
				updateEventType(arLoginId);

			Logger.log("updateMakerCheckerDetails .. " + updtResult, callerFileName, logFileName, null, Logger.INFO, GROUP_ID);

		} catch (Throwable t) {
			Logger.log("Error in updateMakerCheckerDetails .. ", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
		} finally {
			updtQry = null;
			updtParams = null;
			updtParamTypes = null;
		}

		return updtResult;
	}

	public int logUAMRequest(String operation, String request, String ipAddress) {
		int insertResult = -1;

		try {

			JSONObject jsonObject = new JSONObject(request);
			String userId = jsonObject.has("userID") ? jsonObject.getString("userID") : "";
			String iSACTicketNo = jsonObject.has("iSACTicketNo") ? jsonObject.getString("iSACTicketNo") : "";

			ArrayList<String> data = new ArrayList<>();
			data.add(GROUP_ID); // groupId
			data.add(userId); // userId
			data.add(ipAddress);
			data.add(request); // apiRequest
			data.add(iSACTicketNo); // iSACTicketNo
			data.add("P"); // status
			data.add(operation); // operation
			data.add(userId); // createdBy
			data.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // createdUlId

			ArrayList<Object> params = new ArrayList<>();
			ArrayList<Integer> paramTypes = new ArrayList<>();
			StringBuffer insQry = new StringBuffer();

			insQry.append(" INSERT INTO ISACReqResDtls (		");
			insQry.append("			groupId,						");// 0
			insQry.append("			userId,							");// 1
			insQry.append("			ipAddress,						");// 2
			insQry.append("			apiRequest,						");// 3
			insQry.append("			iSACTicketNo,					");// 4
			insQry.append("			status,							");// 5
			insQry.append("			operation,						");// 6
			insQry.append("			createdBy,						");// 7
			insQry.append("			createdUlId,					");// 8
			insQry.append("			createdDate  )	VALUES	(		");
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,			    			");// 1
			insQry.append("		      ?,			    			");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		      ?,							");// 6
			insQry.append("		      ?,							");// 7
			insQry.append("		      ?,							");// 8
			insQry.append("		" + Constants.currentdatetime + " )	");// createdDate

			params.add(data.get(0)); // groupId
			paramTypes.add(0);
			params.add(data.get(1)); // userId
			paramTypes.add(0);
			params.add(data.get(2)); // ipAddress
			paramTypes.add(0);
			params.add(data.get(3)); // apiRequest
			paramTypes.add(0);
			params.add(data.get(4)); // iSACTicketNo
			paramTypes.add(0);
			params.add(data.get(5)); // status
			paramTypes.add(0);
			params.add(data.get(6)); // operation
			paramTypes.add(0);
			params.add(data.get(7)); // createdBy
			paramTypes.add(0);
			params.add(data.get(8)); // createdUlId
			paramTypes.add(0);

			try {
				if ("ORACLE".equals(SQLRepository.getDatabaseType(data.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, data.get(0), new String[] { "ID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, data.get(0));
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in logUAMRequest inner catch", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
			}
		} catch (Throwable t) {
			Logger.log("Error in logUAMRequest outer catch", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
			insertResult = -1;
		}
		return insertResult;

	}

	public int logUAMResponse(int logInsertResult, String response) {

		int updateResult = -1;

		if (logInsertResult <= 0) {
			return updateResult;
		}

		try {
			ArrayList<String> data = new ArrayList<>();
			data.add(GROUP_ID); // groupId
			data.add("" + logInsertResult); // table id
			data.add(response); // response
			data.add("S");
			data.add("-7"); // updatedBy
			data.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // updatedUlId

			ArrayList<Object> params = new ArrayList<>();
			ArrayList<Integer> paramTypes = new ArrayList<>();
			StringBuffer updQry = new StringBuffer();

			updQry.append(" UPDATE	ISACReqResDtls SET			");
			updQry.append("			apiResponse			= ? ,		");// 2
			updQry.append("			status				= ? ,		");// 3
			updQry.append("			updatedBy			= ? ,		");// 4
			updQry.append("			updatedDate			=" + Constants.currentdatetime + ",");
			updQry.append("			updatedUlId			= ? 		");// 5
			updQry.append(" WHERE	groupId				= ? 		");// 0
			updQry.append(" 	AND	id					= ? 	    ");// 1

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(data.get(2));// apiResponse
			paramTypes.add(0);
			params.add(data.get(3));// status
			paramTypes.add(0);
			params.add(data.get(4));// updatedBy
			paramTypes.add(0);
			params.add(data.get(5));// updatedUlId
			paramTypes.add(0);

			params.add(data.get(0));// groupId
			paramTypes.add(0);
			params.add(data.get(1));// table id
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, GROUP_ID);
			} catch (Throwable t) {
				Logger.log("Error in logUAMResponse", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in logUAMResponse", callerFileName, logFileName, t, Logger.CRITICAL, GROUP_ID);
			updateResult = -1;
		}

		return updateResult;
	}

}
