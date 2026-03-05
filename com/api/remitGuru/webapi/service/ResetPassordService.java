package com.api.remitGuru.webapi.service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.SQLRepositoryController;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.api.remitGuru.webapi.entity.RemitUAMUserInfoView;

public class ResetPassordService {

	private SQLRepositoryController repository = null;

	private RGUserController rgusrCntrl;

	public ResetPassordService() {
		repository = new SQLRepositoryController();
		rgusrCntrl = new RGUserController();
	}

	public RemitAPIResponseDTO reset(RemitUAMUserInfoView user) {

		boolean emailVerifyFlag = false;
		String groupId = user.getGroupId();
		String loginId = user.getLoginId();
		String httpsecure = EnvProperties.getValue("secureadmin", groupId) == null
				? EnvProperties.getValue("httpsecure", groupId)
				: EnvProperties.getValue("secureadmin", groupId);

		if (groupId.equals("YR") || groupId.equals("RXM") || groupId.equals("DBR") || groupId.equals("RGNA")
				|| groupId.equals("NE") || groupId.equals("SBM")) {
			emailVerifyFlag = true;
		} else {
			emailVerifyFlag = false;
		}

		ArrayList<?> dobData = new ArrayList<>();

		ArrayList<String> userData = new ArrayList<>();

		userData.add(loginId); // 0
		userData.add(user.getDateOfBirth());// 1
		userData.add("SEND");// 2
		userData.add(groupId);// 3

		String encUserId = "";
		int result = -1;
		String message = "", status = "";
		try {
			if (emailVerifyFlag) {
				dobData = matchEmailAndDob(loginId, user.getDateOfBirth(), groupId);

				if (dobData != null && dobData.size() > 0) {
					Logger.log(" inside result " + dobData.size(), "resetPasswordAPI.jsp", "resetPasswordAPI", null, Logger.INFO);
					String[] temp = (String[]) dobData.get(0);
					String userIdDB = temp[2] == null ? "" : temp[2];
					String firstName = temp[3] == null ? "" : temp[3];
					String lastName = temp[4] == null ? "" : temp[4];
					String emailId = temp[1] == null ? "" : temp[1];

					userData.add(temp[2] == null ? "" : temp[2]);// 4

					int expireResult = -2;

					try {
						expireResult = expirePreviousFPLink(groupId, userIdDB);
						Logger.log("expireResult : " + expireResult, "resetPasswordAPI.jsp", "resetPasswordAPI", null,
								Logger.INFO);
					} catch (Throwable t) {
						Logger.log(
								"Error while calling expirePreviousFPLink, GroupId : " + groupId + "\n loginId : "
										+ loginId + "\n" + t,
								"resetPasswordAPI.jsp", "resetPasswordAPI", t, Logger.CRITICAL);
					}


					if (expireResult > -1) {
						DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
						Calendar calendar = Calendar.getInstance();
						calendar.add(Calendar.DATE, Integer.parseInt(EnvProperties.getValue("EMAIL_LINK_EXPIRY_DAYS", groupId) == null ? "1" : EnvProperties.getValue("EMAIL_LINK_EXPIRY_DAYS", groupId)));;
						Date nextDate = calendar.getTime();
						String expDate = formatter.format(nextDate);
						ArrayList<String> otpInfo = new ArrayList<>();

						otpInfo.add(groupId);
						otpInfo.add(userIdDB);
						otpInfo.add("FP");
						otpInfo.add(httpsecure + "account-activation?uid=" + encUserId);
						otpInfo.add(expDate);
						otpInfo.add("A");
						otpInfo.add(loginId);
						otpInfo.add(loginId);

						try {
							result = addUserOTPDetails(otpInfo);
							Logger.log("result : " + result, "resetPasswordAPI.jsp", "resetPasswordAPI", null,
									Logger.INFO);
						} catch (Throwable t) {
							Logger.log("Error in insert result from table", "resetPasswordAPI.jsp", "resetPasswordAPI",
									t, Logger.CRITICAL);
						}
					}

					if (result > 0) {
						String mailStatus = "email fail";
						int updateUser = -1;
						try {
							EncryptionDecryption2 ed = EncryptionDecryption2.getEncryptionDecryption();
							encUserId = ed.encryptString(userIdDB + result);
							if (encUserId != null && !encUserId.equals("")) {
								updateUser = updateUserOTPDetails(httpsecure + "account-activation?uid=" + encUserId,
										groupId, userIdDB, result);
								if (groupId.equals("YR")) {
									mailStatus = emailSentMethodYR(groupId, emailId, firstName, lastName, encUserId,
											httpsecure + "account-activation?uid=" + encUserId);
								} else if (groupId.equals("RXM")) {
									mailStatus = emailSentMethodRXM(groupId, emailId, firstName, lastName, encUserId,
											httpsecure + "account-activation?uid=" + encUserId);
								} else if (groupId.equals("RGNA")) {
									mailStatus = emailSentMethodFGM(groupId, emailId, firstName, lastName, encUserId,
											httpsecure + "account-activation?uid=" + encUserId);
								} else if (groupId.equals("DBR")) {
									mailStatus = emailSentMethodDCB(groupId, emailId, firstName, lastName, encUserId,
											httpsecure + "account-activation?uid=" + encUserId);
								} else if (groupId.equals("NE")) {
									mailStatus = emailSentMethodNE(groupId, emailId, firstName, lastName, encUserId,
											httpsecure + "account-activation?uid=" + encUserId);
								} else if (groupId.equals("SBM")) {
									mailStatus = emailSentMethodSBM(user.getGroupId(), emailId, firstName, lastName,
											encUserId, httpsecure + "account-activation?uid=" + encUserId);
								}
							}
							Logger.log(
									" otp email link " + httpsecure + "account-activation?uid=" + encUserId
											+ " mailStatus :" + mailStatus + " userId :" + userIdDB,
									"resetPasswordAPI.jsp", "otpLink", null, Logger.INFO);
						} catch (Throwable t) {
							Logger.log("Error in updating userOtpDetails " + updateUser, "resetPasswordAPI.jsp",
									"resetPasswordAPI", t, Logger.CRITICAL);
						}
					}
				}

			} else {
				result = rgusrCntrl.forgotPassword(userData); // rgusrCntrl
			}
		} catch (Throwable t) {
			message = "Error: Record Not Added. ";
			status = "F";
		}

		if (result == -9) {
			message = "Duplicate";
			status = "F";
		} else {
			if (result == -1) {
				message = "Fail";
				status = "F";
			} else {
				message = "Success";
				status = "S";
			}
		}

		RemitAPIResponseDTO response = new RemitAPIResponseDTO();
		response.setStatus(status);
		response.setMessage(message);
		return response;

	}

	private int updateUserOTPDetails(String url, String groupId, String userId, int ulId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try {
			updQry.append(" UPDATE UserOTPDetails SET	");
			updQry.append("		URL				= ?		");
			updQry.append("	WHERE 						");
			updQry.append("		groupId			= ?		");
			updQry.append("	AND	userId			= ?		");
			updQry.append("	AND	ulId			= ?		");

			params.add(url);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(ulId);
			paramTypes.add(1);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in updateUserOTPDetails update", "resetPasswordAPI.jsp", "resetPasswordAPI", t,
					Logger.CRITICAL);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}
		return updateResult;
	}

	private int addUserOTPDetails(ArrayList<String> otpInfo) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;

		try {
			insQry.append(" INSERT INTO UserOTPDetails (");
			insQry.append("		groupId,				");
			insQry.append("		userId,					");
			insQry.append("		txnType,				");
			insQry.append("		URL,					");
			insQry.append("		expiryDate,				");
			insQry.append("		statusFlag,				");
			insQry.append("		createdBy,				");
			insQry.append("		createdDate,			");
			insQry.append("		updatedBy,				");
			insQry.append("		updatedDate) VALUES (	");
			insQry.append("		?, ?, ? , ?, 		    ");
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)otpInfo.get(0)))) {
				insQry.append("	TO_DATE(?, 'YYYY-MM-DD'),  " );		
			} else {
				insQry.append("			?, 				" );		
			}	
			insQry.append("	?, ?, GETDATE() , ?, GETDATE() ) ");

			params.add((String) otpInfo.get(0));
			paramTypes.add(0);
			params.add((String) otpInfo.get(1));
			paramTypes.add(0);
			params.add((String) otpInfo.get(2));
			paramTypes.add(0);
			params.add((String) otpInfo.get(3));
			paramTypes.add(0);
			params.add((String) otpInfo.get(4));
			paramTypes.add(0);
			params.add((String) otpInfo.get(5));
			paramTypes.add(0);
			params.add((String) otpInfo.get(6));
			paramTypes.add(0);
			params.add((String) otpInfo.get(7));
			paramTypes.add(0);

			try {
				 if("ORACLE".equals(repository.getDatabaseType((String)otpInfo.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)otpInfo.get(0), new String [] { "ULID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) otpInfo.get(0));
			} catch (Throwable t) {
				Logger.log("Error in addUserOTPDetails", "resetPasswordAPI.jsp", "resetPasswordAPI", t,
						Logger.CRITICAL);
				insertResult = -1;
			} finally {
				insQry = null;
				params = null;
				paramTypes = null;
			}
		} catch (Throwable t) {
			Logger.log("Error in addUserOTPDetails", "resetPasswordAPI.jsp", "resetPasswordAPI", t, Logger.CRITICAL);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}

		return insertResult;

	}

	private int expirePreviousFPLink(String groupId, String userId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		boolean isFPLinkExist = isFPLinkExist(groupId, userId);
		if (isFPLinkExist) {
			try {
				updQry.append(" UPDATE UserOTPDetails SET	");
				updQry.append("		statusFlag		= 'E'	");
				updQry.append("	WHERE 						");
				updQry.append("		groupId			= ?		");
				updQry.append("	AND	userId			= ?		");
				updQry.append("	AND	txnType			= 'FP'  ");

				params.add(groupId);
				paramTypes.add(0);
				params.add(userId);
				paramTypes.add(0);

				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			} catch (Throwable t) {
				Logger.log("Error in expirePreviousFPLink update", "resetPasswordAPI.jsp", "resetPasswordAPI", t,
						Logger.CRITICAL);
				updateResult = -1;
			} finally {
				updQry = null;
				params = null;
				paramTypes = null;
			}
		} else {
			updateResult = 0;
		}

		return updateResult;

	}

	private boolean isFPLinkExist(String groupId, String userId) {

		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		ArrayList<?> result = new ArrayList<>();
		StringBuffer selectRecordQry = new StringBuffer();

		try {
			selectRecordQry.append(" SELECT statusFlag		   ");
			selectRecordQry.append(" FROM UserOTPDetails	   ");
			selectRecordQry.append(" WHERE					   ");
			selectRecordQry.append(" groupId			= ?	   ");
			selectRecordQry.append(" AND	userId		= ?	   ");
			selectRecordQry.append(" AND	txnType		= 'FP' ");

			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);

			result = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log(
					"Error in matchEmailAndDob selectRecordQry : " + selectRecordQry + " params : " + params
							+ " paramTypes : " + paramTypes,
					"resetPasswordAPI.jsp", "resetPasswordAPI", t, Logger.CRITICAL);
			result = null;
		} finally {
			selectRecordQry = null;
			params = null;
			paramTypes = null;
		}

		boolean booleanResult = (result != null && result.size() > 0);

		return booleanResult;

	}

	ArrayList<?> matchEmailAndDob(String loginId, String dateOfBirth, String groupId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		ArrayList<?> result = new ArrayList<>();
		StringBuffer selectRecordQry = new StringBuffer();

		try {
			selectRecordQry.append(" SELECT 						");
			selectRecordQry.append("		dob,					");
			selectRecordQry.append("		emailId,				");
			selectRecordQry.append("		userId,					");
			selectRecordQry.append("		firstName,				");
			selectRecordQry.append("		lastName				");
			selectRecordQry.append(" FROM 							");
			selectRecordQry.append("		UserMaster				");
			selectRecordQry.append(" WHERE							");
			selectRecordQry.append(" 		loginId = ?				");
			selectRecordQry.append(" AND	dob     = ?				");
			selectRecordQry.append(" AND	groupId = ?				");

			params.add(loginId.toUpperCase());
			paramTypes.add(0);
			params.add(dateOfBirth);
			paramTypes.add(2);
			params.add(groupId.toUpperCase());
			paramTypes.add(0);

			result = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log(
					"Error in matchEmailAndDob selectRecordQry : " + selectRecordQry + " params : " + params
							+ " paramTypes : " + paramTypes,
					"resetPasswordAPI.jsp", "resetPasswordAPI", t, Logger.CRITICAL);
			result = null;
		} finally {
			selectRecordQry = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}

	public String emailSentMethodYR(String strGroupId, String emailId, String firstName, String lastName,
			String encUserId, String path) {
		String result1 = "false";
		String from = "yesremit@yesbank.in";
		String to = emailId;
		String subject = "Password Reset Link";
		String mailContent = new String();
		mailContent = new String();
		mailContent = mailContent + "Dear " + firstName + " " + lastName + ",\n\n";
		mailContent = mailContent + "Thank you for choosing YES Remit as your preferred way to send money home. ";
		mailContent = mailContent
				+ "We note that you have initiated a new password request for your YES Remit account.";
		mailContent = mailContent + "\n\nPlease find below the link to reset your password:";
		mailContent = mailContent + "\n" + path;
		mailContent = mailContent
				+ "\n\nKindly ensure that your new password is not shared with anyone else and is kept in a safe and secure place where its confidentiality is maintained.";
		mailContent = mailContent + "\n\nThank you for your continued patronage.";
		mailContent = mailContent + "\n\nWarm Regards,";
		mailContent = mailContent + "\nThe YES Remit team";
		com.api.remitGuru.component.util.MailPool mp = new com.api.remitGuru.component.util.MailPool();
		try {
			result1 = mp.simpleMailSend(to, from, "", "", subject, mailContent, "", strGroupId);
		} catch (Throwable t) {
			Logger.log("Error in OTP Mail sent for Group Id : " + strGroupId + " Login ID : " + to,
					"resetPasswordAPI.jsp", "resetPasswordAPI", t, Logger.CRITICAL);
		}
		return result1;
	}

	public String emailSentMethodRXM(String strGroupId, String emailId, String firstName, String lastName,
			String encUserId, String path) {
		String result1 = "false";
		String from = "remitmoney@remit.in";
		String to = emailId;
		String subject = "Password Reset Link";
		String mailContent = new String();
		mailContent = new String();
		mailContent = mailContent + "Dear " + firstName + " " + lastName + ",\n\n";
		mailContent = mailContent + "Thank you for choosing RemitMoney as your preferred way to send money home. ";
		mailContent = mailContent
				+ "We note that you have initiated a new password request for your RemitMoney account.";
		mailContent = mailContent + "\n\nPlease find below the link to reset your password:";
		mailContent = mailContent + "\n" + path;
		mailContent = mailContent
				+ "\n\nKindly ensure that your new password is not shared with anyone else and is kept in a safe and secure place where its confidentiality is maintained.";
		mailContent = mailContent + "\n\nThank you for your continued patronage.";
		mailContent = mailContent + "\n\nWarm Regards,";
		mailContent = mailContent + "\nThe RemitMoney team";
		com.api.remitGuru.component.util.MailPool mp = new com.api.remitGuru.component.util.MailPool();
		try {
			result1 = mp.simpleMailSend(to, from, "", "", subject, mailContent, "", strGroupId);
		} catch (Throwable t) {
			Logger.log("Error in OTP Mail sent for Group Id : " + strGroupId + " Login ID : " + to,
					"resetPasswordAPI.jsp", "resetPasswordAPI", t, Logger.CRITICAL);
		}
		return result1;
	}

	public String emailSentMethodDCB(String strGroupId, String emailId, String firstName, String lastName,
			String encUserId, String path) {
		String result1 = "false";
		String from = "DCB Remit <customercare@dcbbank.com>";
		String to = emailId;
		String subject = "Password Reset Link";
		String mailContent = new String();
		mailContent = new String();
		mailContent = mailContent + "Dear " + firstName + " " + lastName + ",\n\n";
		mailContent = mailContent + "Thank you for choosing DCB Remit as your preferred way to send money home. ";
		mailContent = mailContent
				+ "We note that you have initiated a new password request for your DCB Remit account.";
		mailContent = mailContent + "\n\nPlease find below the link to reset your password:";
		mailContent = mailContent + "\n" + path;
		mailContent = mailContent
				+ "\n\nKindly ensure that your new password is not shared with anyone else and is kept in a safe and secure place where its confidentiality is maintained.";
		mailContent = mailContent + "\n\nThank you for your continued patronage.";
		mailContent = mailContent + "\n\nWarm Regards,";
		mailContent = mailContent + "\nThe DCB Remit team";
		com.api.remitGuru.component.util.MailPool mp = new com.api.remitGuru.component.util.MailPool();
		try {
			result1 = mp.simpleMailSend(to, from, "", "", subject, mailContent, "", strGroupId);
		} catch (Throwable t) {
			Logger.log("Error in OTP Mail sent for Group Id : " + strGroupId + " Login ID : " + to,
					"resetPasswordAPI.jsp", "resetPasswordAPI", t, Logger.CRITICAL);
		}
		return result1;
	}

	public String emailSentMethodSBM(String strGroupId, String emailId, String firstName, String lastName,
			String encUserId, String path) {
		String result1 = "false";
		String from = "retail.sbmremit@remit.in";
		String to = emailId;
		String subject = "Password Reset Link";
		String mailContent = new String();

		mailContent = new String();
		mailContent = mailContent + "Dear " + firstName + " " + lastName + ",\n\n";
		mailContent = mailContent + "Thank you for choosing SBM Remit as your preferred way to send money home. ";
		mailContent = mailContent
				+ "We note that you have initiated a new password request for your SBM Remit account.";
		mailContent = mailContent + "\n\nPlease find below the link to reset your password:";
		mailContent = mailContent + "\n" + path;
		mailContent = mailContent
				+ "\n\nKindly ensure that your new password is not shared with anyone else and is kept in a safe and secure place where its confidentiality is maintained.";
		mailContent = mailContent + "\n\nThank you for your continued patronage.";
		mailContent = mailContent + "\n\nWarm Regards,";
		mailContent = mailContent + "\nThe SBM Remit team";
		com.api.remitGuru.component.util.MailPool mp = new com.api.remitGuru.component.util.MailPool();
		try {
			result1 = mp.simpleMailSend(to, from, "", "", subject, mailContent, "", strGroupId);
			Logger.log(
					" to : " + to + "\n from : " + from + "\n mailContent : " + mailContent + "\n result1 : " + result1,
					"resetPasswordAPI.jsp", "resetPasswordAPI", null, Logger.INFO);
		} catch (Throwable t) {
			Logger.log("Error in OTP Mail sent for Group Id : " + strGroupId + " Login ID : " + to,
					"resetPasswordAPI.jsp", "resetPasswordAPI", t, Logger.CRITICAL);
		}
		return result1;
	}

	public String emailSentMethodNE(String strGroupId, String emailId, String firstName, String lastName,
			String encUserId, String path) {
		String result1 = "false";
		String from = "NE Remit <suppport@remit.in>";
		String to = emailId;
		String subject = "Password Reset Link";
		String mailContent = new String();
		mailContent = new String();
		mailContent = mailContent + "Dear " + firstName + " " + lastName + ",\n\n";
		mailContent = mailContent + "Thank you for choosing NE Remit as your preferred way to send money home. ";
		mailContent = mailContent + "We note that you have initiated a new password request for your NE Remit account.";
		mailContent = mailContent + "\n\nPlease find below the link to reset your password:";
		mailContent = mailContent + "\n" + path;
		mailContent = mailContent
				+ "\n\nKindly ensure that your new password is not shared with anyone else and is kept in a safe and secure place where its confidentiality is maintained.";
		mailContent = mailContent + "\n\nThank you for your continued patronage.";
		mailContent = mailContent + "\n\nWarm Regards,";
		mailContent = mailContent + "\nThe NE Remit team";
		com.api.remitGuru.component.util.MailPool mp = new com.api.remitGuru.component.util.MailPool();
		try {
			Logger.log("to : " + to + " from : " + from, "resetPasswordAPI.jsp", "resetPasswordAPI", null, Logger.INFO);
			result1 = mp.simpleMailSend(to, from, "", "", subject, mailContent, "", strGroupId);

		} catch (Throwable t) {
			Logger.log("Error in OTP Mail sent for Group Id : " + strGroupId + " Login ID : " + to,
					"resetPasswordAPI.jsp", "resetPasswordAPI", t, Logger.CRITICAL);
		}
		return result1;
	}

	public String emailSentMethodFGM(String strGroupId, String emailId, String firstName, String lastName,
			String encUserId, String path) {
		String result1 = "false";
		String from = "RemitGuru <support@remitguru.us>";
		String to = emailId;
		String subject = "Password Reset Link";
		String mailContent = new String();
		mailContent = new String();
		mailContent = mailContent + "Dear " + firstName + " " + lastName + ",\n\n";
		mailContent = mailContent + "Thank you for choosing RemitGuru as your preferred way to send money home. ";
		mailContent = mailContent + "We see that you have initiated new password request for your RemitGuru account.";
		mailContent = mailContent + "\n\nPlease find below the link to reset your password:";
		mailContent = mailContent + "\n" + path;
		mailContent = mailContent
				+ "\n\nKindly ensure that your new password is not shared with anyone else and is kept in a safe and secure place where its confidentiality is maintained.";
		mailContent = mailContent
				+ "\n\nThank you for your continued patronage and support. Please also provide us your feedback and help us serve you better.";
		mailContent = mailContent
				+ "\n\nShould you need any clarifications, you can log on to www.remitruru.us or e-mail us at support@remitguru.us";
		mailContent = mailContent + "\n\nWarm Regards,";
		mailContent = mailContent + "\nRemitGuru, a DBA of First Global Money Inc.";
		com.api.remitGuru.component.util.MailPool mp = new com.api.remitGuru.component.util.MailPool();
		try {
			result1 = mp.simpleMailSend(to, from, "", "", subject, mailContent, "", strGroupId);
		} catch (Throwable t) {
			Logger.log("Error in OTP Mail sent for Group Id : " + strGroupId + " Login ID : " + to,
					"resetPasswordAPI.jsp", "resetPasswordAPI", t, Logger.CRITICAL);
		}
		return result1;
	}

}
