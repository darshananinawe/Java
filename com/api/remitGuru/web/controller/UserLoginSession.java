package com.api.remitGuru.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionBindingEvent;
import javax.servlet.http.HttpSessionBindingListener;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;



public class UserLoginSession implements HttpSessionBindingListener
{
	static HashMap<UserLoginSession, HttpSession> userSessionMap = new HashMap<UserLoginSession, HttpSession>();
	private String accountId = "";	
	private String ulsGroupId = "";
	private String ulsLoginId = "";

	private String ulsWebName = "";
	private String ulsIPAddress = "";
	private String ulsSessionId = "";
	private String ulsRoleId = "";
	private String ulsDeviceDtls = "";
	private String ulsLastLoginIPAddress = "";
	private String ulsLastLoginDeviceDtls = "";

	private boolean alreadyLoggedIn;
	HashMap<String, ArrayList> userDtlsMap = new HashMap<String, ArrayList>();
	SQLRepositoryController repository;

	public UserLoginSession(){

		repository = new SQLRepositoryController();
	}

	public HashMap<String, ArrayList> getUserDtlsMap() {
		return userDtlsMap;
	}

	public void setUserDtlsMap(HashMap<String, ArrayList> userDtlsMap) {
		this.userDtlsMap = userDtlsMap;
	}

	public String getAccountId() {
		return accountId;
	}

	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}
	
	public String getUlsGroupId() {
		return ulsGroupId;
	}

	public void setUlsGroupId(String ulsGroupId) {
		this.ulsGroupId = ulsGroupId;
	}

	public String getUlsLoginId() {
		return ulsLoginId;
	}

	public void setUlsLoginId(String ulsLoginId) {
		this.ulsLoginId = ulsLoginId;
	}
	
	public String getUlsWebName() {
		return ulsWebName;
	}

	public void setUlsWebName(String ulsWebName) {
		this.ulsWebName = ulsWebName;
	}

	public String getUlsIPAddress() {
		return ulsIPAddress;
	}

	public void setUlsIPAddress(String ulsIPAddress) {
		this.ulsIPAddress = ulsIPAddress;
	}

	public String getUlsSessionId() {
		return ulsSessionId;
	}

	public void setUlsSessionId(String ulsSessionId) {
		this.ulsSessionId = ulsSessionId;
	}

	public String getUlsRoleId() {
		return ulsRoleId;
	}

	public void setUlsRoleId(String ulsRoleId) {
		this.ulsRoleId = ulsRoleId;
	}

	public String getUlsDeviceDtls() {
		return ulsDeviceDtls;
	}

	public void setUlsDeviceDtls(String ulsDeviceDtls) {
		this.ulsDeviceDtls = ulsDeviceDtls;
	}

	public String getUlsLastLoginIPAddress() {
		return ulsLastLoginIPAddress;
	}

	public void setUlsLastLoginIPAddress(String ulsLastLoginIPAddress) {
		this.ulsLastLoginIPAddress = ulsLastLoginIPAddress;
	}

	public String getUlsLastLoginDeviceDtls() {
		return ulsLastLoginDeviceDtls;
	}

	public void setUlsLastLoginDeviceDtls(String ulsLastLoginDeviceDtls) {
		this.ulsLastLoginDeviceDtls = ulsLastLoginDeviceDtls;
	}

	public boolean isAlreadyLoggedIn() {
		return alreadyLoggedIn;
	}

	public boolean checkUserIdSessionExists(String userID)
	{
		boolean flag = false;
		
		try
		{
			Logger.log("userSessionMap size Start : "+userSessionMap.size(), "UserLoginSession.java", "UserLoginSession", null, Logger.INFO);
			if(userSessionMap.size() > 0)
			{
				for(Map.Entry<UserLoginSession, HttpSession> s: userSessionMap.entrySet())
				{
					UserLoginSession ul = s.getKey();
					if(ul.getAccountId().equals(userID))
					{
						Logger.log("INSIDE IF userId : "+userID+" and ul.getAccountId() : "+ul.getAccountId()+" loginStatus : "+s.getValue(), "UserLoginSession.java", "UserLoginSession", null, Logger.INFO);
						flag = s.getValue() == null ? false : true;
					}
				}
			}
			else
			{
				flag = false;
				Logger.log("::::::::: Inside Else ::::::::: Setting flag value to false :: "+flag, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO);
			}
		    Logger.log("userSessionMap size END : "+userSessionMap.size()+" ::::: flag Value :::: "+flag, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Some Exception occured while checkUserIdSessionExists : "+t, "UserLoginSession.java", "UserLoginSession", t, Logger.CRITICAL);
		}
		
		Logger.log("::::::::::::: OUTSIDE TRY and Carch::::::::: "+flag, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO);
		return flag;
	}

	@Override
	public void valueBound(HttpSessionBindingEvent event)
	{
		Logger.log("inside valueBound................. MapSize : "+userSessionMap.size(), "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, this.getUlsGroupId());
		HttpSession oldSession = userSessionMap.get(this);

		String userFlag = getUserLoginFlag(this.getAccountId(), this.getUlsGroupId(), this.getUlsLoginId(), this.getUlsWebName(), this.getUlsIPAddress(), this.getUlsSessionId(), this.getUlsRoleId(), this.getUlsDeviceDtls());
        Logger.log("oldSession  : " + oldSession + "\n userFlag  : " + userFlag, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, this.getUlsGroupId());

		/*for(Map.Entry<UserLoginSession, HttpSession> s: userSessionMap.entrySet())
		{
			Logger.log("key : "+s.getKey()+" val : "+s.getValue(), "UserLoginSession.java", "UserLoginSession", null, Logger.INFO);
		}*/
		if(oldSession == null && (userFlag != null && userFlag.equals("false")))
		{
			boolean loginStatus = userLoginStateChange(this.getAccountId(), "true", this.getUlsGroupId());

			Logger.log("User " + this.getAccountId() + "  login Status :: " + loginStatus, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, this.getUlsGroupId());

			if(loginStatus)
			{
				userSessionMap.put(this, event.getSession());
				Logger.log(":::: new session craeted for user ::::: "+this.getAccountId(), "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, this.getUlsGroupId());
			}
		}
		else
		{
			Logger.log(":::::::::::::::::::oldSession exists for following AccountId : "+this.getAccountId()+" and its status : "+this.isAlreadyLoggedIn(), "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, this.getUlsGroupId());
			alreadyLoggedIn = true;
		}

		//Note: you can comment above code and remove comments from below code. removing comments from
		//below code will remove old session of user and let the user log-in from new session.

		//HttpSession session = logins.remove(this);
		//if (session != null) {
		//  session.invalidate();
		//}
		//logins.put(this, event.getSession());
	}

	//to check user exist in session
	public boolean checkUserIdExistInSession(UserLoginSession usObj)
	{
		Logger.log("In checkUserIdExistInSession", "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, usObj.getUlsGroupId());
		boolean res = userSessionMap.containsKey(usObj);
		Logger.log(":::::::::: In checkUserIdExistInSession :::::: "+res, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, usObj.getUlsGroupId());
		return userSessionMap.containsKey(usObj);
	}
	
	public boolean checkUserIdExistInSessionDB(UserLoginSession usObj)
	{
		Logger.log("In checkUserIdExistInSessionDB", "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, usObj.getUlsGroupId());
		
		Logger.log(":::::::::: In checkUserIdExistInSessionDB Credentials :::::: "+usObj.getUlsGroupId() + " - " + usObj.getAccountId() + " - " + usObj.getUlsLoginId(), "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, usObj.getUlsGroupId());
		
		StringBuffer selQry 			= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		boolean finalResult				= false;
		
		try
		{
			selQry.append(" SELECT					");
			selQry.append("		flag,				");
			selQry.append("		ipAddress,			");
			selQry.append("		deviceDtls			");
			selQry.append(" FROM					");
			selQry.append(" 	SessionLogDetails 	");
			selQry.append(" WHERE 					");
			selQry.append("		groupId		= ?		");
			selQry.append("	AND	userId		= ?		");

			params.add(usObj.getUlsGroupId().toUpperCase());
			paramTypes.add(0);	//grpId
			params.add(usObj.getAccountId());
			paramTypes.add(0);	//userId

			Logger.log("selQry in checkUserIdExistInSessionDB ::  params : "+params, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO);

			result = repository.getRepositoryItems(selQry, params, paramTypes, usObj.getUlsGroupId());

			if(result != null  && result.size() > 0)
			{
				String[] temp = (String[]) result.get(0);				
				
				if(temp[0] == null)
					finalResult = false;
				else
				{
					if(temp[0].trim().equals("true"))
						finalResult = true;
					else
						finalResult = false;	
				}

				this.ulsLastLoginIPAddress = (temp[1]==null ? "" : temp[1].trim());
				this.ulsLastLoginDeviceDtls = (temp[2]==null ? "" : temp[2].trim());
			}
			else
			{
				finalResult = false;
			}

			Logger.log("result in checkUserIdExistInSessionDB getUserLoginFlag :: "+result, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, usObj.getUlsGroupId());

		}
		catch(Throwable t)
		{
			Logger.log("Error in checkUserIdExistInSessionDB getUserLoginFlag SELECT query : ", "UserLoginSession.jsp", "UserLoginSession", t, Logger.CRITICAL, usObj.getUlsGroupId());
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selQry		= null;
		}
		
		boolean res = userSessionMap.containsKey(usObj);
		Logger.log(":::::::::: In checkUserIdExistInSessionDB :::::: " +usObj.getUlsGroupId() + " - " + usObj.getAccountId() + " - " + usObj.getUlsLoginId() + " Session : " + res + " finalResult : " + finalResult, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO,usObj.getUlsGroupId().toUpperCase());
		
		return finalResult;
	}
	
	//to remove user from session
	public boolean unlockUserSession(UserLoginSession usObj)
	{
		Logger.log("In unlockUserSession", "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, usObj.getUlsGroupId());
		if(userSessionMap.containsKey(usObj))
		{
			boolean logoutStatus = userLoginStateChange(this.getAccountId(), "false", this.getUlsGroupId());
			Logger.log("unlockUserSession User " + this.getAccountId() + "  logout status :: " + logoutStatus, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, usObj.getUlsGroupId());

			userSessionMap.remove(usObj);

			return true;
		}
		return false;
	}

	//to check active user session  -- pending check with DB -- 2 server scenario with admin unlock
	public boolean checkActiveUserSession(UserLoginSession usObj, HttpSession session)
	{
		Logger.log("In checkActiveUserSession : " + usObj.toString() + " : " + userSessionMap.toString(), "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, this.getUlsGroupId());
		if(userSessionMap.containsKey(usObj))
		{
			HttpSession storedSession = userSessionMap.get(usObj);
			Logger.log("storedSession : "+storedSession+" and session : "+session, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, this.getUlsGroupId());

			if(storedSession == session)
			{
				Logger.log("true == storedSession : "+storedSession+" and session : "+session, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, this.getUlsGroupId());
				return true;
			}

			if(storedSession.equals(session))
			{
				Logger.log("true equals storedSession : "+storedSession+" and session : "+session, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, this.getUlsGroupId());
				return true;
			}
		}
		return false;
	}

	//to return list of user
	public HashMap getAllUserList()
	{
		Logger.log("In getAllUserList", "UserLoginSession.java", "UserLoginSession", null, Logger.INFO);
		return userSessionMap;
	}

	@Override
	public void valueUnbound(HttpSessionBindingEvent event)
	{
		Logger.log("inside valueUnbound for accountId : "+this.getAccountId()+" and its status : "+this.isAlreadyLoggedIn()+" \n this.session : "+userSessionMap.get(this)+" and event.Session : "+event.getSession(), "UserLoginSession.java", "UserLoginSession", null, Logger.INFO,this.getUlsGroupId().toUpperCase());

		String userFlag = getUserLoginFlag(this.getAccountId(), this.getUlsGroupId(), this.getUlsLoginId(), this.getUlsWebName(), this.getUlsIPAddress(), this.getUlsSessionId(), this.getUlsRoleId(), this.getUlsDeviceDtls());
		
		Logger.log("inside valueUnbound for accountId : "+this.getAccountId()+" and its userFlag : "+userFlag+" \n this.session : "+userSessionMap.get(this)+" and event.Session : "+event.getSession(), "UserLoginSession.java", "UserLoginSession", null, Logger.INFO,this.getUlsGroupId().toUpperCase());
	
		if(userSessionMap.containsValue(event.getSession()) || userFlag.equals("true") )
		{
			Logger.log("session matched for : "+this.getAccountId()+" and removing user from list.", "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, this.getUlsGroupId());
			userSessionMap.remove(this);

			boolean logoutStatus = userLoginStateChange(this.getAccountId(), "false", this.getUlsGroupId());
			Logger.log("User " + this.getAccountId() + "  logout status :: " + logoutStatus, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, this.getUlsGroupId());
		}
	}

	@Override
	public boolean equals(Object other)
	{
		return (other instanceof UserLoginSession) && (getAccountId() != null) ? getAccountId().equals(((UserLoginSession) other).getAccountId()) : (other == this);
	}

	@Override
	public int hashCode()
	{
		return (getAccountId() != null) ? (this.getClass().hashCode() + getAccountId().hashCode()) : super.hashCode();
	}

	public String getUserLoginFlag(String userId, String groupId, String loginId, String webName, String ipAddress, String sessionId, String roleId, String deviceDtls)
	{
		StringBuffer insQry	= new StringBuffer();
		StringBuffer selQry 			= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		String finalResult				= "";
		int insertResult				= -1;

		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		Logger.log("inside getUserLoginFlag :: "+groupId +"\n userId : "+userId , "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, groupId);

		try
		{
			selQry.append(" SELECT					");
			selQry.append("		flag,				");
			selQry.append("		ipAddress,			");
			selQry.append("		deviceDtls			");
			selQry.append(" FROM					");
			selQry.append(" 	SessionLogDetails 	");
			selQry.append(" WHERE 					");
			selQry.append("		groupId		= ?		");
			selQry.append("	AND	userId		= ?		");

			params.add(groupId.toUpperCase());
			paramTypes.add(0);	//grpId
			params.add(userId);
			paramTypes.add(0);	//userId

			Logger.log("selQry in getUserLoginFlag :: "+selQry + "\n params1 : "+params + "\nparamTypes1 :"+paramTypes, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, groupId);

			result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);

			if(result != null  && result.size() > 0)
			{
				String[] temp = (String[]) result.get(0);
				finalResult = (temp[0]==null ? "" : temp[0].trim());

				this.ulsLastLoginIPAddress = (temp[1]==null ? "" : temp[1].trim());
				this.ulsLastLoginDeviceDtls = (temp[2]==null ? "" : temp[2].trim());
			}
			else
			{
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append(" INSERT INTO sessionLogDetails(	");
				insQry.append("		groupId,					");
				insQry.append("		userId,						");
				insQry.append("		loginId,					");
				insQry.append("		flag,						");
				insQry.append("		webName,					");
				insQry.append("		ipAddress,					");
				insQry.append("		sessionId,					");
				insQry.append("		roleId,						");
				insQry.append("		deviceDtls,					");
				insQry.append("		updatedBy,					");
				insQry.append("		updatedDate) VALUES (		");
				insQry.append("		?, ?, ?, 'true', ?, ?, ?, ?, ?, ?, " + currentdatetime + " )	");

				params.add(groupId.toUpperCase()); //0 - groupId
				paramTypes.add(0);
				params.add(userId); //1 - userId
				paramTypes.add(0);
				params.add(loginId); //1 - loginId
				paramTypes.add(0);				
				params.add(webName); //1 - webName
				paramTypes.add(0);
				params.add(ipAddress); //1 - ipAddress
				paramTypes.add(0);
				params.add(sessionId); //1 - sessionId
				paramTypes.add(0);
				params.add(roleId); //1 - roleId
				paramTypes.add(0);
				params.add(deviceDtls); //1 - deviceDtls
				paramTypes.add(0);
				params.add(userId); //3 - userId
				paramTypes.add(0);

				Logger.log("insQry :: " + insQry + " :: param :: " + params, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, groupId);

				insertResult = repository.executeQuery(insQry, params, paramTypes, groupId);
				Logger.log("insertResult in addLoginDTLS :: " + insertResult, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, groupId);

				if(insertResult >  0)
				{
					finalResult = "false";
				}
			}

			Logger.log("result in getUserLoginFlag :: "+result, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, groupId);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserLoginFlag SELECT query : ", "UserLoginSession.jsp", "UserLoginSession", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selQry		= null;
			insQry		= null;
		}
		Logger.log("result in getUserLoginFlag :: "+result.size(), "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, groupId);

		return finalResult;
	}

	public boolean userLoginStateChange(String userId, String flag, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer();
		int updateResult				= -1;
		boolean flaggers = false;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			if(flag.equals("false"))
			{
				updQry.append(" DELETE FROM SessionLogDetails 	");			
				updQry.append(" WHERE	 		 				");
				updQry.append(" 	groupId	= ? 		 		"); // 2 - groupId
				updQry.append(" AND userId	= ? 		 		"); // 3 - userId	
				
				params.add(groupId); // 2 - groupId
				paramTypes.add(0);
				params.add(userId); // 3 - userId
				paramTypes.add(0);				
			}
			else
			{
				updQry.append(" UPDATE SessionLogDetails SET 	");
				updQry.append("		flag		= ?,	 		"); // 0 - flag
				updQry.append("		updatedBy	= ?,			"); // 1 - userId
				updQry.append("		updatedDate	=  " + currentdatetime + " 	");
				updQry.append(" WHERE	 		 				");
				updQry.append(" 	groupId	= ? 		 		"); // 2 - groupId
				updQry.append(" AND userId	= ? 		 		"); // 3 - userId
	
				params.add(flag); // 0 - flag
				paramTypes.add(0);
				params.add(userId); // 1 - userId
				paramTypes.add(0);
				params.add(groupId); // 2 - groupId
				paramTypes.add(0);
				params.add(userId); // 3 - userId
				paramTypes.add(0);
			}

			Logger.log("updateResult in updQry :: "+updQry+"\n params:: "+params+"\n paramTypes:: "+paramTypes, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, groupId);
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);

				Logger.log("updateResult in addLoginDTLS :: "+updateResult, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, groupId);

				if(updateResult != -1)
				{
					flaggers = true; // changed as true
				}
				else
				{
					flaggers = false;
				}

			}
			catch (Throwable t)
			{
				Logger.log("Error in addLoginDTLS updateResult", "UserLoginSession.java", "UserLoginSession", t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in logoutStateChange", "UserLoginSession.java", "UserLoginSession", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}
		Logger.log("::::: final flaggers in logoutStateChange :::::: "+flaggers, "UserLoginSession.java", "UserLoginSession", null, Logger.INFO, groupId);
		return flaggers;
	}
}
