package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import javax.validation.Valid;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.SQLRepositoryController;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.RemitUAMRequest;
import com.api.remitGuru.webapi.entity.RemitUAMResponse;
import com.api.remitGuru.webapi.entity.RemitUAMUser;
import com.api.remitGuru.webapi.entity.RemitUAMUserInfoView;
import com.api.remitGuru.webapi.entity.UserDetailsResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

public class RemitUAMUserService {

	private SQLRepositoryController repository = null;
	private RGUserController rgusrCntrl;
	private ResetPassordService resetPassword;

	public RemitUAMUserService() {
		repository = new SQLRepositoryController();
		rgusrCntrl = new RGUserController();
		resetPassword = new ResetPassordService();
	}

	public RemitAPIResponseDTO createUser(RemitUAMUser user) {
		
		rgusrCntrl = new RGUserController();

		rgusrCntrl.rgUserDataObj.setGroupId(user.getGroupId());
		rgusrCntrl.rgUserDataObj.setLoggedInEmailId(user.getEmailId());
		rgusrCntrl.rgUserDataObj.setHostAddress(user.getIpAddress());
		rgusrCntrl.rgUserDataObj.setRoleType(user.getRoleType());
		rgusrCntrl.rgUserDataObj.setRoleId(user.getRoleId());
		rgusrCntrl.rgUserDataObj.setLoginId(user.getLoginId());
		rgusrCntrl.rgUserDataObj.setPassword(user.getPassword());
		rgusrCntrl.rgUserDataObj.setEmailId(user.getEmailId());
		rgusrCntrl.rgUserDataObj.setUserRefNo(user.getUserRefNo());
		rgusrCntrl.rgUserDataObj.setAlternateEmailId(user.getAltEmailId());
		rgusrCntrl.rgUserDataObj.setFirstName(user.getFirstName());
		rgusrCntrl.rgUserDataObj.setMiddleName(user.getMiddleName());
		rgusrCntrl.rgUserDataObj.setLastName(user.getLastName());
		rgusrCntrl.rgUserDataObj.setGender(user.getGender());
		rgusrCntrl.rgUserDataObj.setDob(user.getDateOfBirth());
		rgusrCntrl.rgUserDataObj.setTelNo(user.getTelephoneNumber());
		rgusrCntrl.rgUserDataObj.setFax(user.getFax());
		rgusrCntrl.rgUserDataObj.setMobile(user.getMobileNumber());
		rgusrCntrl.rgUserDataObj.setUniqueIdentifierType(user.getuIDType());
		rgusrCntrl.rgUserDataObj.setUniqueIdentifierValue(user.getuIDNumber());
		rgusrCntrl.rgUserDataObj.setPageReferer("");
		rgusrCntrl.rgUserDataObj.setRecvCountryCode(user.getCountryCode());
		rgusrCntrl.rgUserDataObj.setBranchId(user.getBranchCode());
		rgusrCntrl.rgUserDataObj.setEntityId(user.getCorporateId());
		rgusrCntrl.rgUserDataObj.setEmployeeId(user.getCorporateId());
		rgusrCntrl.rgUserDataObj.setOperation(user.getOperation());
		rgusrCntrl.rgUserDataObj.setUAMRefId(user.getUserRefNo());

		int result = -1;

		RemitAPIResponseDTO response = new RemitAPIResponseDTO();
		String message = "";
		String status = "";
		
		try
		{
			ArrayList<?> u = checkIfUserDormantOrActiveExist(user);
			
			if(!u.isEmpty()) {
				result = activateDormantUser(user);
			}
			else
			{
				try {
					result = rgusrCntrl.createUser();
				} catch (Throwable t) {
					message = "Error: Record Not Added.";
					status = "F";
				}
			}
		}
		catch (Throwable t) {
			message = "Error: Record Not Added.";
			status = "F";
		}
		if (result == -9) {
			message = "Duplicate. Record already exists.";
			status = "F";
		} else {
			if (result == -1) {
				message = "Fail. User could not be added.";
				status = "F";
			} else {
				message = "Success. User created.";
				status = "S";
			}
		}

		response.setMessage(message);
		response.setStatus(status);
		return response;
	}

	public RemitAPIResponseDTO modifyUserDetails(RemitUAMUser user) {

		ArrayList<String> userData = new ArrayList<>();

		userData.add(user.getGroupId()); // 0
		userData.add(user.getLoginId()); // 1
		userData.add(user.getEmailId()); // 2
		userData.add(user.getAltEmailId()); // 3
		userData.add(user.getFirstName()); // 4
		userData.add(user.getMiddleName()); // 5
		userData.add(user.getLastName()); // 6
		userData.add(user.getGender()); // 7
		userData.add(user.getDateOfBirth()); // 8
		userData.add(user.getTelephoneNumber()); // 9
		userData.add(user.getFax()); // 10
		userData.add(user.getMobileNumber()); // 11
		userData.add(user.getLoginId()); // 12
		userData.add(user.getRoleId()); // 13
		userData.add(user.getRoleId()); // 14
		
		userData.add(user.getDepartment()); //15 - departmentName
		userData.add(""); //16 - isActive
		userData.add(""); //17 - isLocked
		userData.add(""); //18 - departmentCode
		userData.add(""); //19 - employeeCode
		userData.add(""); //20 - branchName
		userData.add(""); //21- branchCode

		int result = -1;

		RemitAPIResponseDTO response = new RemitAPIResponseDTO();
		String message = "";
		String status = "";
		try {
			rgusrCntrl = new RGUserController();
			result = rgusrCntrl.modifyUser(userData);
		} catch (Throwable t) {
			message = "Error: Record Not Modified.";
			status = "F";
		}

		if (result == -9) {
			message = "Duplicate. Record already exists.";
			status = "F";
		} else {
			if (result == -1) {
				message = "Fail. User could not be Modified.";
				status = "F";
			} else {
				message = "Success. User modified.";
				status = "S";

				EventHandler eh = new EventHandler();

				eh.setGroupId(user.getGroupId());
				eh.setSubject("Alert - Admin Module Change");
				eh.setMailBody("Admin user updated master database. \n\nLoginId: " + user.getLoginId() + "\nGroupId: "
						+ user.getGroupId() + "\nPage Name: user onboard API" + "\nIP Address: " + user.getIpAddress()
						+ "\n\n");
				eh.setEventName("ADMIN_AUDIT_ALERT");
				eh.raiseEvent();
			}
		}

		response.setMessage(message);
		response.setStatus(status);
		return response;
	}

	public int disableUser(RemitUAMUserInfoView user) {

		return enableDisableUser(user, "N");
	}

	public int enableUser(RemitUAMUserInfoView user) {

		int insertResult = enableDisableUser(user, "Y");

		return insertResult;
	}

	private int enableDisableUser(RemitUAMUserInfoView user, String flag) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		int insertResult = -1;
		StringBuffer updQry = new StringBuffer();

		try {

			updQry.append(" UPDATE  UserMaster SET					");
			updQry.append("		isActive='" + flag + "',						");
			updQry.append("		updatedDate	= " + SQLRepository.getCurrentDatetime(user.getGroupId()) + "			");
			updQry.append("	WHERE 									");
			updQry.append("		  loginId=?							");
			updQry.append("	AND	groupId=?							");

			params.add(user.getLoginId());
			paramTypes.add(0);
			params.add(user.getGroupId());
			paramTypes.add(0);

			try {
				insertResult = repository.executeQuery(updQry, params, paramTypes, user.getGroupId());
			} catch (Throwable t) {
				Logger.log("Error in contactUs", "disableUser.java", "disableUser", t, Logger.CRITICAL,
						user.getGroupId());
				insertResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in disable /enable", "enabledisableUserAPI.java", "enabledisableUserAPI", t,
					Logger.CRITICAL, user.getGroupId());
			insertResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	public UserDetailsResponse userInfo(@Valid RemitUAMUserInfoView user) {

		ArrayList<?> result = getUserDetails(user);
		UserDetailsResponse response = new UserDetailsResponse();

		if (result != null && !result.isEmpty()) {
			String[] temp = (String[]) result.get(0);

			String loginId = temp[0] == null ? "" : temp[0];
			String roleId = temp[1] == null ? "" : temp[1];
			String emailId = temp[2] == null ? "" : temp[2];
			String firstName = temp[3] == null ? "" : temp[3];
			String middleName = temp[4] == null ? "" : temp[4];
			String lastName = temp[5] == null ? "" : temp[5];
			String mobileNo = temp[6] == null ? "" : temp[6];
			String dob = temp[7] == null ? "" : temp[7];
			String tmpUserId = temp[8] == null ? "" : temp[8];
			String isActive = temp[9] == null ? "" : temp[9];
			String isLocked = temp[10] == null ? "" : temp[10];
			String roleType = temp[11] == null ? "" : temp[11];
			String isDormant = temp[12] == null ? "" : temp[12];

			Map<String, String> object = new HashMap<>();

			object.put("loginId", loginId);
			object.put("roleId", roleId);
			object.put("roleType", roleType);
			object.put("email_id", emailId);
			object.put("first_name", firstName);
			object.put("middle_name", middleName);
			object.put("last_name", lastName);
			object.put("mobile_No", mobileNo);
			object.put("dob", dob);
			object.put("UserId", tmpUserId);
			object.put("isActive", isActive);
			object.put("isLocked", isLocked);
			object.put("isDormant", isDormant);

			response.setUserDetails(object);
			response.setStatus("S");

			return response;

		} else {

			response.setStatus("F");
			response.setMessage("Error getting details");
			return response;
		}

	}

	private ArrayList<?> getUserDetails(RemitUAMUserInfoView user) {
		ArrayList<?> result = new ArrayList<>();
		String groupId = user.getGroupId();
		String loginId = user.getLoginId();

		try {
			ArrayList<Object> params = new ArrayList<>();
			ArrayList<Integer> paramTypes = new ArrayList<>();
			StringBuffer query = new StringBuffer();

			query.append(" SELECT 														");
			query.append("   	u.loginId, 						                        ");// 0
			query.append("   	u.roleId, 						                        ");// 1
			query.append("   	u.emailId, 						                        ");// 2
			query.append("   	u.firstName,					                        ");// 3
			query.append("   	u.middleName,					                        ");// 4
			query.append("   	u.lastName,						                        ");// 5
			query.append("   	u.mobile, 						                        ");// 6
			query.append("   	u.dob, 							                        ");// 7
			query.append("   	u.userId, 						                        ");// 8
			query.append("   	u.isActive,	 					                        ");// 9
			query.append("   	u.isLocked,						                        ");// 10
			query.append("   	b.roleType,					                        	");// 11
			query.append("   	u.isDormant					                        	");// 12
			query.append(" FROM 								                        ");
			query.append("   	UserMaster u,					                        ");
			query.append("   	Role_mst b					                     	    ");
			query.append(" WHERE								                        ");
			query.append(" u.loginId = ?			                       		 		");
			query.append(" AND u.roleID = b.roleId			                  	        ");

			params.add(loginId.toUpperCase());
			paramTypes.add(0);

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);

			Logger.log("userDtls : " + result.size(), "RemitUAMUserService.java", "RemitUAMUserService", null, Logger.INFO, groupId);
		} catch (Throwable e) {
			Logger.log("Error in userDtls", "RemiUAMUserService.java", "RemiUAMUserService", e, Logger.CRITICAL, groupId);
		}
		return result;
	}

	public RemitAPIResponseDTO resetPassword(@Valid RemitUAMUserInfoView user) {

		return resetPassword.reset(user);
	}

	public RemitUAMResponse lamUserOperations(RemitUAMRequest request, String groupId) {

		String activity = request.getQueryrequest().getActivity();
		// save request for audit
		String lamId = request.getQueryrequest().getAccessRequest().get("lam_id");
		String emailId = request.getQueryrequest().getAccessRequest().get("user_id");
		
		saveRequest(request,lamId,emailId,activity,groupId);
		
		if ("I".equals(activity)) {
			return addUser(request,groupId);
		} else if ("U".equals(activity)) {

			Map<String, String> roles = request.getQueryrequest().getRoles();
			String loginId = request.getQueryrequest().getAccessRequest().get("user_id");
			String solId = request.getQueryrequest().getAdditionalDetail().get("new_173572"); // SolId might be different in production
			
			//Update solId if provided
			ArrayList<String[]> agencyData = new ArrayList<>();
			
			if(null != solId && !"".equals(solId)) { // && !"NA".equalsIgnoreCase(solId)) {
				agencyData = getBranchData(solId, groupId);
				if(agencyData.isEmpty()) {
					return new RemitUAMResponse("1|Invalid Sol Id : "+solId);
				}
			}
			
			if(null != solId && !"".equals(solId)) { // && !"NA".equals(solId)) {
				String agencyId = agencyData.get(0)[0];
				updateAgencyId(agencyId,loginId, groupId);
			}
			
			if (roles.get("action").equals("Add")) {
				// just add new roles
				return addRoles(emailId,groupId,lamId,activity, roles);
			} else {
				// Delete old roles and new ones
				return replaceRoles(emailId,groupId,lamId,activity, roles);
			}
		} else if ("D".equals(activity)) {
			return deleteUser(request,groupId);
		} else if ("UN".equals(activity)) {

			String loginId = request.getQueryrequest().getAccessRequest().get("user_id");
			int lockUnlockUser = lockUnlockUser(loginId, groupId, "N");
			if(lockUnlockUser == 200)
				return new RemitUAMResponse("0|User is not locked");
			else if (lockUnlockUser > -1)
				return new RemitUAMResponse("0|User unlocked");
			else
				return new RemitUAMResponse("1|Unable to unlock user");

		}else if ("A".equals(activity)) {

			String loginId = request.getQueryrequest().getAccessRequest().get("user_id");
			int active = activateUser(loginId, groupId);
			if(active == 200)
				return new RemitUAMResponse("1|User is not inactive");
			else if (active > -1)
				return new RemitUAMResponse("0|User activated");
			else
				return new RemitUAMResponse("1|Unable to activate user");

		}else if("DR".equals(activity)) {
			String loginId = request.getQueryrequest().getAccessRequest().get("user_id");
			Map<String, String> roles = request.getQueryrequest().getRoles();
			if(deactivateRoles(loginId, groupId, roles)) {
				return new RemitUAMResponse("0|Role/s deleted");
			}else {
				return new RemitUAMResponse("1|Unable delete Role/s");
			}
		}
		else {
			return new RemitUAMResponse("1|Invalid Activity");
		}
	}

	private boolean deactivateRoles(String loginId, String groupId, Map<String, String> roles) {
		int count = Integer.parseInt(roles.get("roles_count"));
		
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();
		ArrayList<StringBuffer> batch = new ArrayList<>();
		
		try {
			
			ArrayList<Object> params = new ArrayList<>();
			ArrayList<Integer> paramTypes = new ArrayList<>();
			StringBuffer query = new StringBuffer();
			
			for (int i = 0; i < count; i++) {
				
				params = new ArrayList<>();
				paramTypes = new ArrayList<>();
				query = new StringBuffer();

				query.append(" DELETE from user_roles");
				query.append(" WHERE userId = (select userId from userMaster where loginId =?)		");
				query.append(" AND roleId = ?		");
				query.append(" AND groupId =? 		");
				
				params.add(loginId);
				paramTypes.add(0);
				
				params.add(getRoleId(roles.get("role_" + i),groupId)[0]);
				paramTypes.add(0);
				
				params.add(groupId);
				paramTypes.add(0);
				
				batch.add(query);
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}

			repository.executeBatch(batch, paramsList, paramTypesList, groupId);
			
			Logger.log("queries " + batch + "\n " + paramsList, "RemitUAMUserService.java", "RemitUAMUserService", null,
					Logger.INFO, groupId);
			
			
			return true;
			
		}catch (Throwable e) {
			return false;
		}
		
	}

	private int activateUser(String loginId, String groupId) {
		if(isUserActive(loginId , groupId)) {
			return 200;
		}
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		int updateResult = -1;
		StringBuffer updQry = new StringBuffer();

		try {

			updQry.append(" UPDATE  UserMaster SET					");
			updQry.append("		isActive='Y',						");
			updQry.append("		updatedDate	= " + SQLRepository.getCurrentDatetime(groupId) + "			");
			updQry.append("	WHERE 									");
			updQry.append("	loginId=?							");
			updQry.append("	AND	groupId=?							");

			params.add(loginId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			Logger.log("User Activate query : " + updQry +" "+ params, "RemitUAMUserService.java", "RemitUAMUserService", null, Logger.INFO, groupId);
		} catch (Throwable t) {
			Logger.log("Error in activate", "RemitUAMUserService.java", "RemitUAMUserService", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}
		return updateResult;
	}

	private boolean isUserActive(String loginId, String groupId) {
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		ArrayList<String[]> recordData 			= new ArrayList<>();
		boolean result 					= false;

		StringBuffer selectRecordQry = new StringBuffer("SELECT isActive FROM UserMaster WHERE groupId =  ?  and loginId =  ? ");    

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		

			if(recordData != null && !recordData.isEmpty())
			{	
				String [] temp	= recordData.get(0);

				if(temp[0].equalsIgnoreCase("Y"))
					result = true;
				else
					result = false;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isUserLocked", "RemitUAMUserService.java", "RemitUAMUserService", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	

		return result;


	}

	private RemitUAMResponse replaceRoles(String loginId, String groupId,String lamId,String activity, Map<String, String> roles) {
		
		HashMap<String,String> roleSet = new HashMap<>();
		int count = Integer.parseInt(roles.get("roles_count"));
		
		for(int i=0; i<count; i++) {
			try{
				
				String oldRoleId = getRoleId(roles.get("oldRole_"+i),groupId)[0];
				String newRoleId = getRoleId(roles.get("role_"+i),groupId)[0];
				roleSet.put(oldRoleId, newRoleId);

			}catch (Exception e) {
				Logger.log("Ivalid roles and role count. Count :"+count +"Roles : "+roles, "RemitUAMUserService.java", "RemitUAMUserService", e, Logger.INFO, groupId);
				return new RemitUAMResponse("1|Invalid role count");
			}
			
		}
		
		//Replace primary role
		
		RemitUAMUserInfoView userView = new RemitUAMUserInfoView();
		userView.setLoginId(loginId);
		userView.setGroupId(groupId);
		ArrayList<?> u = getUserDetails(userView);
		String primaryRoleId=null;
		String userId= null;
		if(!u.isEmpty()) {
			primaryRoleId = ((String[]) u.get(0))[1];
			userId = ((String[]) u.get(0))[8];
		}
		

		ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();
		ArrayList<StringBuffer> batch = new ArrayList<>();
		
		
		for(Entry<String, String> entry: roleSet.entrySet()) {
			String oldRoleId = entry.getKey();
			
			if(primaryRoleId != null && primaryRoleId.equals(oldRoleId)) {
				//Update userMaster with new RoleId 
				
				ArrayList<Object> params = new ArrayList<>();
				ArrayList<Integer> paramTypes = new ArrayList<>();
				StringBuffer updateQuery = new StringBuffer();
				try {
					String newRoleId = entry.getValue();

					updateQuery.append("UPDATE UserMaster  			");
					updateQuery.append(" SET roleId=? 				");
					updateQuery.append(" WHERE groupId=?			");
					updateQuery.append(" AND loginId = ?			");
					
					params.add(newRoleId);
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);
					params.add(loginId);
					paramTypes.add(0);
					
					repository.executeQuery(updateQuery, params, paramTypes, groupId);
					
				}catch(Throwable t) {
					Logger.log("updateQuery " + updateQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", null,
							Logger.INFO, groupId);
					return new RemitUAMResponse("1|Error replacing primary role");
				}finally {
					params = null;
					paramTypes = null;
					updateQuery = null;
				}
			}else {
				//Delete oldRole from userRoles 
				
				String newRoleId = entry.getValue();
				
				ArrayList<Object> params = new ArrayList<>();
				ArrayList<Integer> paramTypes = new ArrayList<>();
				StringBuffer query = new StringBuffer();
				
				query.append(" DELETE FROM User_Roles 	");
				query.append(" WHERE					");
				query.append(" roleId = ?				");
				query.append(" AND userId = (SELECT userId FROM UserMaster WHERE loginId = ? )	");
				query.append(" AND groupId=?			");
				
				params.add(oldRoleId);
				paramTypes.add(0);
				params.add(loginId);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);
				
				batch.add(query);
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				//Add new Role to user_roles, Effectively replacing it
				params = new ArrayList<>();
				paramTypes = new ArrayList<>();
				query = new StringBuffer();
				
				query.append("INSERT INTO User_Roles ( 	");
				query.append(" groupId,					");
				query.append(" userId,					");
				query.append(" roleId,					");
				query.append(" createdBy,				");
				query.append(" operation,				");
				query.append(" isActive					");
				query.append(" )							");
				query.append(" VALUES( ?,?,?,?,?,?)		");

				
				params.add(groupId);
				paramTypes.add(0);
				params.add(userId);
				paramTypes.add(0);
				params.add(newRoleId);
				paramTypes.add(0);
				params.add(lamId);
				paramTypes.add(0);
				params.add(activity);
				paramTypes.add(0);
				params.add("Y");
				paramTypes.add(0);
				
				batch.add(query);
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
			}
		}
		
		if(!batch.isEmpty()) {
			try {
				repository.executeBatch(batch, paramsList, paramTypesList, groupId);
				Logger.log("queries " + batch + "\n " + paramsList, "RemitUAMUserService.java", "RemitUAMUserService", null,
						Logger.INFO, groupId);
			} catch (Throwable e) {
				Logger.log("queries " + batch + "\n " + paramsList, "RemitUAMUserService.java", "RemitUAMUserService", null,
						Logger.INFO, groupId);
				return new RemitUAMResponse("1|Error replacing roles");
			}
			
		}

		return new RemitUAMResponse("0|Replaced roles");
		
	}
	private RemitUAMResponse addRoles(String loginId, String groupId,String lamId,String activity, Map<String, String> roles) {
		int count = Integer.parseInt(roles.get("roles_count"));
		String userId = getUserId(loginId,groupId);

		ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();
		ArrayList<StringBuffer> batch = new ArrayList<>();

		try {
			
			ArrayList<Object> params = new ArrayList<>();
			ArrayList<Integer> paramTypes = new ArrayList<>();
			StringBuffer insQuery = new StringBuffer();
			
			for (int i = 0; i < count; i++) {
				String roleId = getRoleId(roles.get("role_" + i),groupId)[0];
				
				if(null != roleId && !"".equals(roleId))
				{
					if(!checkRolePresent(groupId, roleId, loginId)) {
						
						params = new ArrayList<>();
						paramTypes = new ArrayList<>();
						insQuery = new StringBuffer();
						
						insQuery.append("INSERT INTO User_Roles ( 	");
						insQuery.append(" groupId,					");
						insQuery.append(" userId,					");
						insQuery.append(" roleId,					");
						insQuery.append(" createdBy,				");
						insQuery.append(" operation,				");
						insQuery.append(" isActive					");
						insQuery.append(" )							");
						insQuery.append(" VALUES( ?,?,?,?,?,?)		");
						
						params.add(groupId);
						paramTypes.add(0);
						params.add(userId);
						paramTypes.add(0);
						params.add(roleId);
						paramTypes.add(0);
						params.add(lamId);
						paramTypes.add(0);
						params.add(activity);
						paramTypes.add(0);
						params.add("Y");
						paramTypes.add(0);
						
						batch.add(insQuery);
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
				}
				else
				{
					Logger.log("roleid does not exist for " + roles.get("role_" + i), "RemitUAMUserService.java", "RemitUAMUserService", null,
							Logger.INFO, groupId);
					
					return new RemitUAMResponse("1|No Role Available in database :"+ roles.get("role_" + i));
				}
			}

			if(!batch.isEmpty()) {
				int res = repository.executeBatch(batch, paramsList, paramTypesList, groupId);
				Logger.log("queries 1" + batch + "\n paramsList :" + paramsList, "RemitUAMUserService.java", "RemitUAMUserService", null,
						Logger.INFO, groupId);
				if (res == -1) {
					return new RemitUAMResponse("1|Error modifying record");
				}				
				return new RemitUAMResponse("0|User modified");
			}
		} catch (Throwable t) {
			Logger.log("queries 2" + batch + "\n paramsList :" + paramsList, "RemitUAMUserService.java", "RemitUAMUserService", t,
					Logger.CRITICAL, groupId);
			return new RemitUAMResponse("2|Error modifying record");
		} finally {
			paramsList = null;
			paramTypesList = null;
			batch = null;
		}

		return new RemitUAMResponse("1|Error modifying record. No roles to add");
	}

	private boolean checkRolePresent(String groupId, String roleId, String loginId) {
		
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		ArrayList<String[]> recordData 	= new ArrayList<>();

		StringBuffer selectRecordQry = new StringBuffer();
		selectRecordQry.append(" SELECT * FROM User_Roles	");
		selectRecordQry.append(" WHERE groupId =  ?			");
		selectRecordQry.append(" AND roleId =  ?			");
		selectRecordQry.append(" AND userId = (SELECT userId FROM UserMaster WHERE loginId= ?) ");    

		params.add(groupId);
		paramTypes.add(0);
		params.add(roleId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
			
			Logger.log("selectRecordQry :"+selectRecordQry+": params :"+params+": recordData :"+recordData, "RemitUAMUserService.java", "RemitUAMUserService", null, Logger.INFO, groupId);

			return recordData != null && !recordData.isEmpty();
		}
		catch(Throwable t)
		{
			Logger.log("Error in isUserLocked", "RemitUAMUserService.java", "RemitUAMUserService", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	

		return false;

	}

	private int lockUnlockUser(String loginId, String groupId, String flag) {
		if(!isUserLockedOrDormant(loginId , groupId)) {
			return 200;
		}
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		int updateResult = -1;
		StringBuffer updQry = new StringBuffer();

		try {

			updQry.append(" UPDATE  UserMaster SET					");
			updQry.append("		isLocked='" + flag + "',			");
			updQry.append("		isDormant='" + flag + "',			");
			updQry.append("		isActive = 'Y',						");
			updQry.append("		updatedDate	= " + SQLRepository.getCurrentDatetime(groupId) + "			");
			updQry.append("	WHERE 									");
			updQry.append("	loginId=?							");
			updQry.append("	AND	groupId=?							");

			params.add(loginId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);

		} catch (Throwable t) {
			Logger.log("Error in lock /unlock", "lockUnloack.java", "lockUnloack", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}
		return updateResult;
	}

	private boolean isUserLockedOrDormant(String loginId, String groupId) {
		
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		ArrayList<String[]> recordData 			= new ArrayList<>();
		boolean result 					= false;

		StringBuffer selectRecordQry = new StringBuffer("SELECT isLocked,isDormant FROM UserMaster WHERE groupId =  ?  and loginId =  ? ");    

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		

			if(recordData != null && !recordData.isEmpty())
			{	
				String [] temp	= recordData.get(0);

				if(temp[0].equalsIgnoreCase("Y") || temp[1].equalsIgnoreCase("Y"))
					result = true;
				else
					result = false;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isUserLocked", "RemitUAMUserService.java", "RemitUAMUserService", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	

		return result;

	}

	private RemitUAMResponse deleteUser(RemitUAMRequest request,String groupId) {

		Map<String, String> accessRequest = request.getQueryrequest().getAccessRequest();
		String loginId = accessRequest.get("user_id");
		if(!isUserActive(loginId, groupId)) {
			return new RemitUAMResponse("0|User already deleted");
		}
		
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();
		ArrayList<StringBuffer> batch = new ArrayList<>();

		try {
			

			ArrayList<Object> params = new ArrayList<>();
			ArrayList<Integer> paramTypes = new ArrayList<>();
			StringBuffer query = new StringBuffer();
			
			params = new ArrayList<>();
			paramTypes = new ArrayList<>();
			query = new StringBuffer();

			query.append(" UPDATE usermaster		");
			query.append(" SET isActive = 'N'		");
			query.append(" WHERE					");
			query.append(" loginId=?				");
			query.append(" AND groupId=?			");

			params.add(loginId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			
			batch.add(query);
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			params = new ArrayList<>();
			paramTypes = new ArrayList<>();
			query = new StringBuffer();
			
			query.append(" DELETE FROM user_roles	");
			query.append(" WHERE					");
			query.append(" userId=(select userId from userMaster WHERE loginId= ? )				");
			query.append(" AND groupId=?			");

			params.add(loginId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			
			batch.add(query);
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			if (null != loginId) {

				int res = repository.executeBatch(batch, paramsList, paramTypesList, groupId);

				Logger.log("queries " + query + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", null,
						Logger.INFO, groupId);

				if (res > -1) {
					return new RemitUAMResponse("0|User deleted");
				} else
					return new RemitUAMResponse("1|Error deleting user");

			} else {
				return new RemitUAMResponse("1|User not found");
			}
		} catch (Throwable t) {
			Logger.log("queries " + batch + "\n " + paramsList, "RemitUAMUserService.java", "RemitUAMUserService", t,
					Logger.CRITICAL, groupId);
			return new RemitUAMResponse("2|Error deleting user");
		} finally {
			paramsList = null;
			paramTypesList = null;
			batch = null;
		}
	}

	private RemitUAMResponse addUser(RemitUAMRequest request,String groupId) {
		Map<String, String> accessRequest = request.getQueryrequest().getAccessRequest();
		Map<String, String> roles = request.getQueryrequest().getRoles();

		RemitUAMUser user = new RemitUAMUser();
		RGUserController rgUserCnt = new RGUserController();
		String activity = request.getQueryrequest().getActivity();
		// save request for audit
		String lamId = request.getQueryrequest().getAccessRequest().get("lam_id");
		String loginId = accessRequest.get("user_id");
		String solId = request.getQueryrequest().getAdditionalDetail().get("173572"); // SolId might be different in production
		String mobileCountryCode = request.getQueryrequest().getAdditionalDetail().get("173743");
		String mobileNo = request.getQueryrequest().getAdditionalDetail().get("173744");
		
		Logger.log("mobileCountryCode " + mobileCountryCode+":mobileNo:"+mobileNo, "RemitUAMUserService.java", "RemitUAMUserService", null,Logger.INFO, groupId);
		
		RemitUAMUserInfoView userView = new RemitUAMUserInfoView();
		
		userView.setLoginId(loginId);
		userView.setGroupId(groupId);
		ArrayList<?> u = getUserDetails(userView);

		ArrayList<String[]> listOfInvalidRoles = listOfInvalidRoles(roles,groupId);
		if(!listOfInvalidRoles.isEmpty()) {
			String invalidRoles = listOfInvalidRoles.stream().map(rec -> rec[0]).collect(Collectors.joining(","));
			return new RemitUAMResponse("1|Invalid role : "+invalidRoles);
		}
		
		ArrayList<String[]> agencyData = new ArrayList<>();
		
		if(null != solId && !"".equals(solId)) { // && !"NA".equals(solId)) {
			agencyData = getBranchData(solId, groupId);
			if(agencyData.isEmpty()) {
				return new RemitUAMResponse("1|Invalid Sol Id : "+solId);
			}
		}

		if(!u.isEmpty()) {
			String isActive = ((String[]) u.get(0))[9];
			String isDormant = ((String[]) u.get(0))[12];
			Logger.log("isActive " + isActive, "RemitUAMUserService.java", "RemitUAMUserService", null,Logger.INFO, groupId);
			if("N".equals(isActive) || "Y".equals(isDormant)) {
			
				
				ArrayList<Object> params = new ArrayList<>();
				ArrayList<Integer> paramTypes = new ArrayList<>();
				StringBuffer updateQuery = new StringBuffer();
				try {
					
					updateQuery.append("UPDATE UserMaster  			");
					updateQuery.append(" SET roleId=? ,				");
					updateQuery.append("	 isActive='Y',			");
					updateQuery.append("	 isDormant='N',			");
					updateQuery.append("	 updatedDate	= " + SQLRepository.getCurrentDatetime(groupId) + "			");
					updateQuery.append(" WHERE groupId=?			");
					updateQuery.append(" AND loginId = ?			");
					
					params.add(getRoleId(roles.get("role_0"),groupId)[0]);
					paramTypes.add(0);
					params.add(groupId);
					paramTypes.add(0);
					params.add(loginId);
					paramTypes.add(0);
					
					repository.executeQuery(updateQuery, params, paramTypes, groupId);
					Logger.log("updateQuery " + updateQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", null,
							Logger.INFO, groupId);
				}catch(Throwable t) {
					Logger.log("updateQuery " + updateQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", t,
							Logger.CRITICAL, groupId);
					return new RemitUAMResponse("1|Error replacing primary role");
				}finally {
					params = null;
					paramTypes = null;
					updateQuery = null;
				}
				String userId =  addRolesTo(loginId, groupId, lamId, activity, roles);
				if (null == userId)
					return new RemitUAMResponse("2|Error adding roles");
				
				//Update solId if provided
				if(null != solId && !"".equals(solId)) { // && !"NA".equals(solId)) {
					String agencyId = agencyData.get(0)[0];
					updateAgencyId(agencyId,loginId, groupId);
				}
				return new RemitUAMResponse("0|" + userId);
			}
		}
		try {

			String[] roleData = getRoleId(roles.get("role_0"),groupId);
			if (null == roleData || roleData.length == 0) {
				Logger.log("Role not found","RemitUAMUserService.java","RemitUAMUserService",null, Logger.CRITICAL, groupId);
				return new RemitUAMResponse("1|Invalid Role");
			}
			
			Logger.log("mobileNo:"+mobileCountryCode+"~"+mobileNo, "RemitUAMUserService.java", "RemitUAMUserService", null,Logger.INFO, groupId);
			String user_name = accessRequest.get("user_name").toString();
			user_name = user_name.replace("%20", " ").trim();
			
			String strName[] = user_name.split(" ");
			
			user.setGroupId(groupId);
			user.setRoleId(roleData[0]);
			user.setRoleType(roleData[1]);
			user.setLoginId(accessRequest.get("user_id"));
			user.setEmailId(accessRequest.get("email_id"));
			user.setUserRefNo(accessRequest.get("lam_id"));
			user.setPassword(rgUserCnt.randomString(12));
			user.setFirstName(strName[0]);
			user.setLastName(strName[1]);
			user.setGender("");
			user.setDateOfBirth("");
			user.setTelephoneNumber("");
			user.setFax("");
			user.setMobileNumber(mobileCountryCode +"-"+mobileNo);
			user.setuIDType("");
			user.setuIDNumber("");
			if(groupId.equalsIgnoreCase("IUK"))
			{
				user.setCountryCode("GB");
			}
			else if(groupId.equalsIgnoreCase("ICA"))
			{
				user.setCountryCode("CA");
			}
			
			user.setIpAddress("127.0.0.1");
			user.setOperation(activity);

			CurrentThreadRequest.set(r -> r.put(RequestAttributeTypes.ULID, "0"));

			RemitAPIResponseDTO createUser = createUser(user);
			if (createUser.getStatus().equals("S")) {
//					Assign remaining roles
				
				String userId = addRolesTo(user.getLoginId(),groupId,lamId,activity, roles);
				if (null == userId)
					return new RemitUAMResponse("2|Error adding roles");
				
				//Add solId if Provided
				if(null != solId && !"".equals(solId)) { // && !"NA".equals(solId)) {
					String agencyId = agencyData.get(0)[0];
					addAgencyId(agencyId, userId, loginId, groupId);
				}
				return new RemitUAMResponse("0|" + userId);

			} else {
				return new RemitUAMResponse("1|" + createUser.getMessage());
			}

		} catch (Exception e) {
			return new RemitUAMResponse("2|Error creating user");
		}
	}

	private int addAgencyId(String agencyId,String userId, String loginId, String groupId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQuery = new StringBuffer();
		int res = -1;
		try {
			
			insQuery.append("insert into agencyuser(  	");
			insQuery.append("groupid,					");
			insQuery.append("agencyid,					");
			insQuery.append("branchid,					");
			insQuery.append("userid,					");
			insQuery.append("loginid, 					");
			insQuery.append("regauthstatus,				");
			insQuery.append("regrecordstatus,			");
			insQuery.append("txnauthstatus,				");
			insQuery.append("txnrecordstatus,			");
			insQuery.append("reportsto,			");
			insQuery.append("expdate)					");
			insQuery.append(" values (?,?,?,?,?,'A','V','A','V','-99','2052-01-01')	");

			params.add(groupId);
			paramTypes.add(0);
			params.add(agencyId);
			paramTypes.add(0);
			params.add(agencyId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);

			res = repository.executeQuery(insQuery, params, paramTypes, groupId);

			Logger.log("queries " + insQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", null,
					Logger.INFO, groupId);
		} catch (Throwable t) {
			Logger.log("queries " + insQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", t,
					Logger.CRITICAL, groupId);

		} finally {
			params = null;
			paramTypes = null;
			insQuery = null;
		}
		return res;
	}

	private int updateAgencyId(String agencyId, String loginId, String groupId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQuery = new StringBuffer();
		int res = -1;
		try {
			
			insQuery.append("UPDATE agencyuser  	");
			insQuery.append(" SET agencyid=?,	 	");
			insQuery.append(" branchid=?		 	");
			insQuery.append(" WHERE 				");
			insQuery.append(" loginid=?				");
			insQuery.append(" AND groupid=?			");
			
			params.add(agencyId);
			paramTypes.add(0);
			params.add(agencyId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);

			params.add(groupId);
			paramTypes.add(0);

			res = repository.executeQuery(insQuery, params, paramTypes, groupId);

			Logger.log("queries " + insQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", null,
					Logger.INFO, groupId);
		} catch (Throwable t) {
			Logger.log("queries " + insQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", t,
					Logger.CRITICAL, groupId);

		} finally {
			params = null;
			paramTypes = null;
			insQuery = null;
		}
		return res;
	}

	private ArrayList<String[]> getBranchData(String solId, String groupId) {
		
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer selQuery = new StringBuffer();
		ArrayList<String[]>  res = new ArrayList<>();
		try {

			selQuery.append("SELECT 				");
			selQuery.append(" AGENCYID 				");
			selQuery.append(" FROM BRANCHMASTER 	");
			selQuery.append(" WHERE					");
			selQuery.append(" solId=?				");
			selQuery.append(" AND GROUPID=?			");

			params.add(solId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);

			res = repository.getRepositoryItems(selQuery, params, paramTypes, groupId);
			Logger.log("queries " + selQuery + "\n " + params + " res: "+res.size(), "RemitUAMUserService.java", "RemitUAMUserService", null,
					Logger.INFO, groupId);

			return res;

		} catch (Throwable t) {
			Logger.log("queries " + selQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", t,
					Logger.CRITICAL, groupId);

		} finally {
			params = null;
			paramTypes = null;
			selQuery = null;
		}
		return res;
	}

	private ArrayList<String[]> listOfInvalidRoles(Map<String, String> roles, String groupId) {

		int count = Integer.parseInt(roles.get("roles_count"));
		
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer selQuery = new StringBuffer();
		try {


			if(count > 0) {
				
				selQuery.append(" SELECT roleName 		");
				selQuery.append(" FROM					");
				selQuery.append("     ( VALUES 			");
				
				for (int i = 0; i < count; i++) {
					if(i == 0) {						
						selQuery.append("         ('" +roles.get("role_" + i) +"')	");
					}else {
						selQuery.append("         ,('" +roles.get("role_" + i) +"')	");
					}
				}
				
				selQuery.append("  ) AS Temp (roleName)	");
				selQuery.append(" WHERE roleName NOT IN ");
				selQuery.append("     ( SELECT roleName ");
				selQuery.append(" FROM role_mst	)		");
				
				
				
				ArrayList<String[]> res = repository.getRepositoryItems(selQuery, params, paramTypes, groupId);
				Logger.log("queries " + selQuery + "\n " + params + " res: "+res.size(), "RemitUAMUserService.java", "RemitUAMUserService", null,
						Logger.INFO, groupId);
				return res;
			}

		} catch (Throwable t) {
			Logger.log("queries " + selQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", t,
					Logger.CRITICAL, groupId);

		} finally {
			params = null;
			paramTypes = null;
			selQuery = null;
		}

		return new ArrayList<>();
	}

	private String[] getRoleId(String roleName,String groupId) {

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer selQuery = new StringBuffer();
		try {

			selQuery.append("SELECT roleId,roleType  	");
			selQuery.append(" FROM role_mst 			");
			selQuery.append(" WHERE						");
			selQuery.append(" roleName=?				");

			params.add(roleName);
			paramTypes.add(0);

			ArrayList<String[]> res = repository.getRepositoryItems(selQuery, params, paramTypes, groupId);
			Logger.log("queries " + selQuery + "\n " + params + " res: "+res.size(), "RemitUAMUserService.java", "RemitUAMUserService", null,
					Logger.INFO, groupId);

			if (!res.isEmpty()) {
				return new String[] { (res.get(0))[0], (res.get(0))[1] };
			}

		} catch (Throwable t) {
			Logger.log("queries " + selQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", t,
					Logger.CRITICAL, groupId);

		} finally {
			params = null;
			paramTypes = null;
			selQuery = null;
		}

		return null;
	}

	/**
	 * Update Request record with response sent from system
	 * @param response
	 * @param lamId
	 * @param groupId
	 * @return
	 */
	public int  saveResponse(RemitUAMResponse response,String lamId,String ulId,String activity, String groupId) {

		ObjectMapper mapper = new ObjectMapper();

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQuery = new StringBuffer();
		int res = -1;
		try {
			String responseStr = mapper.writeValueAsString(response);
			
			insQuery.append("UPDATE UAMAuditRequest  	");
			insQuery.append(" SET response = ?			");
			insQuery.append(" WHERE createdBy = ?		");
			insQuery.append(" AND ulId = ?				");
			insQuery.append(" AND activity = ?				");
			insQuery.append(" AND groupId = ?			");
			
			params.add(responseStr);
			paramTypes.add(0);
			params.add(lamId);
			paramTypes.add(0);
			params.add(ulId);
			paramTypes.add(0);
			params.add(activity);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);

			res = repository.executeQuery(insQuery, params, paramTypes, groupId);

			Logger.log("queries " + insQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", null,
					Logger.INFO, groupId);
		} catch (Throwable t) {
			Logger.log("queries " + insQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", t,
					Logger.CRITICAL, groupId);

		} finally {
			params = null;
			paramTypes = null;
			insQuery = null;
		}

		return res;
	}

	private int saveRequest(RemitUAMRequest request,String lamId,String ulId,String activity, String groupId) {

		ObjectMapper mapper = new ObjectMapper();

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQuery = new StringBuffer();
		int res = -1;
		try {
			String requestStr = mapper.writeValueAsString(request);
			
			insQuery.append("INSERT INTO UAMAuditRequest ( 	");
			insQuery.append(" groupId,						");
			insQuery.append(" request,						");
			insQuery.append(" activity,						");
			insQuery.append(" ulId	,						");
			insQuery.append(" createdAt,					");
			insQuery.append(" createdBy						");
			insQuery.append(" )								");
			insQuery.append(" VALUES( ?,?,?,?,GETDATE(),?)	");

			params.add(groupId);
			paramTypes.add(0);
			params.add(requestStr);
			paramTypes.add(0);
			params.add(activity);
			paramTypes.add(0);
			params.add(ulId);
			paramTypes.add(0);
			params.add(lamId);
			paramTypes.add(0);

			res = repository.executeQuery(insQuery, params, paramTypes, groupId);

			Logger.log("queries " + insQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", null,
					Logger.INFO, groupId);
		} catch (Throwable t) {
			Logger.log("queries " + insQuery + "\n " + params, "RemitUAMUserService.java", "RemitUAMUserService", t,
					Logger.CRITICAL, groupId);

		} finally {
			params = null;
			paramTypes = null;
			insQuery = null;
		}

		return res;
	}

	private String addRolesTo(String loginId,String groupId,String lamId,String activity, Map<String, String> roles) {
		String userId = getUserId(loginId,groupId);
		if (null != userId) {
			int count = Integer.parseInt(roles.get("roles_count"));

			ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
			ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();
			ArrayList<StringBuffer> batch = new ArrayList<>();

			try {

				// Ignore primary role
				for (int i = 1; i < count; i++) {

					ArrayList<Object> params = new ArrayList<>();
					ArrayList<Integer> paramTypes = new ArrayList<>();
					StringBuffer insQuery = new StringBuffer();

					insQuery.append("INSERT INTO User_Roles ( 	");
					insQuery.append(" groupId,					");
					insQuery.append(" userId,					");
					insQuery.append(" roleId,					");
					insQuery.append(" createdBy,				");
					insQuery.append(" operation,				");
					insQuery.append(" isActive					");
					insQuery.append(" )							");
					insQuery.append(" VALUES( ?,?,?,?,?,?)		");

					params.add(groupId);
					paramTypes.add(0);
					params.add(userId);
					paramTypes.add(0);
					params.add(getRoleId(roles.get("role_" + i),groupId)[0]);
					paramTypes.add(0);
					params.add(lamId);
					paramTypes.add(0);
					params.add(activity);
					paramTypes.add(0);
					params.add("Y");
					paramTypes.add(0);

					batch.add(insQuery);
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}

				if(!batch.isEmpty()) {					
					int res = repository.executeBatch(batch, paramsList, paramTypesList, groupId);
					Logger.log("queries " + batch + "\n " + paramsList, "RemitUAMUserService.java", "RemitUAMUserService",
							null, Logger.INFO, groupId);
					if (res == -1) {
						return null;
					}
				}
			} catch (Throwable t) {
				Logger.log("queries " + batch + "\n " + paramsList, "RemitUAMUserService.java", "RemitUAMUserService",
						t, Logger.CRITICAL, groupId);
				return null;
			} finally {
				paramsList = null;
				paramTypesList = null;
				batch = null;
			}
		}
		return userId;
	}

	private String getUserId(String emailId, String groupId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		try {
			query.append(" SELECT userId FROM userMaster ");
			query.append(" WHERE groupId=?			");
			query.append(" AND loginId=?		");

			params.add(groupId);
			paramTypes.add(0);
			params.add(emailId);
			paramTypes.add(0);

			ArrayList<String[]> result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			if (null != result && !result.isEmpty()) {
				return (result.get(0))[0];
			}
		} catch (Throwable e) {
			return null;
		} finally {
			params = null;
			paramTypes = null;
			query = null;
		}
		return null;

	}

	enum ACTION {
		IGNORE_EXISTING_ROLES, DELETE_EXISTING_ROLES
	}
	
	private int activateDormantUser(RemitUAMUser user) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		int insertResult = -1;
		StringBuffer updQry = new StringBuffer();

		try {

			updQry.append(" UPDATE  UserMaster SET					");
			updQry.append("		isActive='Y',						");
			updQry.append("		isDormant='N',						");
			updQry.append("		updatedDate	= " + SQLRepository.getCurrentDatetime(user.getGroupId()) + "			");
			updQry.append("	WHERE 									");
			updQry.append("		  loginId=?							");
			updQry.append("	AND	groupId=?							");

			params.add(user.getLoginId());
			paramTypes.add(0);
			params.add(user.getGroupId());
			paramTypes.add(0);

			try {
				insertResult = repository.executeQuery(updQry, params, paramTypes, user.getGroupId());
			} catch (Throwable t) {
				Logger.log("Error in activateDormantUser", "RemitUAMUserService.java", "RemitUAMUserService", t, Logger.CRITICAL,
						user.getGroupId());
				insertResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in activateDormantUser outer catch", "RemitUAMUserService.java", "RemitUAMUserService", t,
					Logger.CRITICAL, user.getGroupId());
			insertResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}
	
	private ArrayList<?> checkIfUserDormantOrActiveExist(RemitUAMUser user) {
		ArrayList<?> result = new ArrayList<>();
		String groupId = user.getGroupId();
		String loginId = user.getLoginId();

		try {
			ArrayList<Object> params = new ArrayList<>();
			ArrayList<Integer> paramTypes = new ArrayList<>();
			StringBuffer query = new StringBuffer();

			query.append(" SELECT 														");
			query.append("   	u.loginId						                        ");// 0
			query.append(" FROM 								                        ");
			query.append("   	UserMaster u,					                        ");
			query.append("   	Role_mst b					                     	    ");
			query.append(" WHERE								                        ");
			query.append(" u.loginId = ?			                       		 		");
			query.append(" AND u.roleID = b.roleId			                  	        ");
			query.append(" AND ( u.isDormant = 'Y'	OR	u.isActive = 'Y'	)		    ");
			
			params.add(loginId.toUpperCase());
			paramTypes.add(0);

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);

			Logger.log("userDtls : " + result.size(), "RemitUAMUserService.java", "RemitUAMUserService", null, Logger.INFO, groupId);
		} catch (Throwable e) {
			Logger.log("Error in userDtls", "RemiUAMUserService.java", "RemiUAMUserService", e, Logger.CRITICAL, groupId);
		}
		return result;
	}
}
