/*
 * @(#)Constants.java	01-Jan-2012
 *
 * Copyright 2012. All Rights Reserved.
 *
 * This software is the proprietary information of Avenue.
 * Use is subject to license terms.
 *
 */

package com.api.remitGuru.component.environment;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import com.api.remitGuru.component.util.EnvProperties;

public final class Constants {
	
	  public static String configFilePath = ""; // "/home/bfc/jboss/jboss-eap-6.4/app-config/remittance/";
	  public static String configFileRootPath = ""; //"/home/bfc/jboss/jboss-eap-6.4/app-config/";
	  public static String warPath = ""; //"/home/bfc/jboss/jboss-eap-6.4/Qaone/deployments/Qaone.war/";
	  
	  public static String databaseType 	= "SQL"; 			// SQL   		//  ORACLE	 			// POSTGRE
	  public static String currentdatetime 	= "GETDATE()";  	// GETDATE() 	//  LOCALTIMESTAMP		// NOW()
	  public static String nullCheck 		= "ISNULL";  		// ISNULL 		//  NVL					//
	  public static String concateOperand 	= "+"; 				// "+"  		//  "||";				//
	  
	  public static String language 		= "en";
	  public static String dateFormat		= "120";
			  
	  private Constants() {
	  }
	  
	  static {
		  Properties prop = new Properties();
	        try {
	        	System.out.println("Loading Constants File");	
	            File jarPath=new File(Constants.class.getProtectionDomain().getCodeSource().getLocation().getPath());
	            String propertiesPath=jarPath.getParent().replace("file:", "");
	            System.out.println("JAR Path : "+propertiesPath);
	            prop.load(new FileInputStream(propertiesPath+"/application_constants.properties"));
	            
	            configFilePath = prop.getProperty("configFilePath");
	            configFileRootPath =  prop.getProperty("configFileRootPath");
	            warPath = prop.getProperty("warPath");
	            
	            System.out.println("configFilePath : "+configFilePath);
	            System.out.println("configFileRootPath : "+configFileRootPath);
	            System.out.println("warPath : "+warPath);
	            
	        } catch (IOException e1) {
	            e1.printStackTrace();
	            System.out.println("Error in Loading Constants File : " + e1);
	        }
	  }
	
	//public static String configFilePath = "E:\\Jayanta\\remitAvenue\\remittance\\jboss-eap-5.1\\jboss-as\\app-config\\remittance\\";
    //public static String configFilePath = "D:\\work\\env\\jboss-eap-5.1.0\\jboss-eap-5.1\\jboss-as\\app-config\\remittance\\";
    
    //public static String configFilePath = "/app/jboss-eap-6.4/app-config/remittance/";
    //public static String configFileRootPath = "/app/jboss-eap-6.4/app-config/";
       
    
    // Get the level of logs enabled from xml, its comma separated values or ALL
    public static String enabledLogs = EnvProperties.getPropertyValue("loglevel"); //"ALL";
    
    
    //********** Event Constants *************
    public static final String REGISTRATION_MAIL					= "REGISTRATION_MAIL";
    public static final String ACCADD_MAIL							= "ACCADD";
    public static final String ACCDEL_MAIL							= "ACCDEL";
    public static final String ACHACCADD_MAIL						= "ACHACCADD";
    public static final String YODLEE_ACC_ADD_MAIL					= "YODLEEACCADD";
    public static final String ACHACCDEL_MAIL						= "ACHACCDEL_MAIL";
    public static final String ACHACCVERIFY_MAIL					= "ACHACCVERIFY";
    public static final String ACHACCVALID_MAIL						= "ACHACCVALID_MAIL";
    public static final String ACHACCINVALID_MAIL					= "ACHACCINVALID_MAIL";
    public static final String RECEIVERADD_MAIL						= "RECEIVERADD_MAIL";
    public static final String RECEIVERREJ_MAIL						= "RECEIVERREJ_MAIL";
    public static final String PROFILECHANGE_MAIL					= "PROFILECHANGE_MAIL";
    public static final String RECEIVERMODIFY_MAIL					= "RECEIVERMODIFY";
    public static final String MERCHANTMODIFY_MAIL					= "MERCHANTMODIFY";
    public static final String RECEIVERDELETE_MAIL					= "RECEIVERDELETE";
    public static final String PASSWORDCHANGE_MAIL					= "PASSWORDCHANGE";
    public static final String FORGOTPASSWORD_MAIL					= "FORGOTPASSWORD";
	public static final String REFERRAL_MAIL						= "REFERRAL_MAIL";
	public static final String SCH_TXN_MAIL							= "SCH_TXN_MAIL";
	public static final String RP_TXN_BOOKED_MAIL					= "RP_TXN_BOOKED_MAIL";
	public static final String RATEBLOCK_TXN_BOOKED_MAIL			= "RATEBLOCK_TXN_BOOKED_MAIL";
	public static final String RATEBLOCK_TXN_CANCEL_MAIL			= "RATEBLOCK_TXN_CANCEL_MAIL";
	public static final String GROUP_EXPIRY_REMINDER_MAIL 			= "GROUP_EXPIRY_REMINDER_MAIL";
	public static final String SCH_REMINDER_MAIL 					= "SCH_REMINDER_MAIL";   
	public static final String MAIL_TXN_STATUS_101 					= "MAIL_TXN_STATUS_101";   
	public static final String UPLOAD_DOCUMENT_MAIL					= "UPLOAD_DOCUMENT_MAIL"; 
	public static final String RF_REFERRER_REMINDER_MAIL			= "RF_REFERRER_REMINDER_MAIL";
	public static final String REFERRAL_REMINDER_MAIL				= "REFERRAL_REMINDER_MAIL";
	public static final String FIRST_MAIL_TXN_STATUS_101 			= "FIRST_MAIL_TXN_STATUS_101";
	public static final String SENDER_KYCDOC_UPLOAD_MAIL			= "SENDER_KYCDOC_UPLOAD_MAIL";
	public static final String ADMIN_KYCDOC_UPLOAD_MAIL				= "ADMIN_KYCDOC_UPLOAD_MAIL";
	public static final String SMSREMITREG_MAIL						= "SMSREMITTANCE_REGISTRATION_MAIL";
	public static final String SMSREMITVERIF_MAIL					= "SMSREMITTANCE_VERIFICATION_MAIL";
	public static final String SMSREMITDEACTIVATE_MAIL				= "SMSREMITTANCE_DEACTIVATION_MAIL";
	public static final String AGENCY_VALIDITY_REMINDER_MAIL 		= "AGENCY_VALIDITY_REMINDER_MAIL";   

	public static final String REGISTRATION_SMS  					= "REGISTRATION_SMS";
	public static final String ACCADD_SMS							= "ACCADD_SMS";
	public static final String YODLEE_ACC_ADD_SMS					= "YODLEEACCADD_SMS";
	public static final String ACCDEL_SMS							= "ACCDEL_SMS";
	public static final String ACHACCADD_SMS						= "ACHACCADD_SMS";
	public static final String ACHACCDEL_SMS						= "ACHACCDEL_SMS";
	public static final String ACHACCVERIFY_SMS						= "ACHACCVERIFY_SMS";
    public static final String ACHACCVALID_SMS						= "ACHACCVALID_SMS";
    public static final String ACHACCINVALID_SMS					= "ACHACCINVALID_SMS";	
	public static final String RECEIVERADD_SMS						= "RECEIVERADD_SMS";
	public static final String RECEIVERREJ_SMS						= "RECEIVERREJ_SMS";
	public static final String PROFILECHANGE_SMS					= "PROFILECHANGE_SMS";
	public static final String RECEIVERMODIFY_SMS					= "RECEIVERMODIFY_SMS";
    public static final String MERCHANTMODIFY_SMS					= "MERCHANTMODIFY_SMS";
    public static final String RECEIVERDELETE_SMS					= "RECEIVERDELETE_SMS";
	public static final String PASSWORDCHANGE_SMS					= "PASSWORDCHANGE_SMS";
	public static final String FORGOTPASSWORD_SMS					= "FORGOTPASSWORD_SMS";
	public static final String RP_TXN_BOOKED_SMS					= "RPTXNBOOKED_SMS";
	public static final String RATEBLOCK_TXN_BOOKED_SMS				= "RATEBLOCK_TXN_BOOKED_SMS";
	public static final String RATEBLOCK_TXN_CANCEL_SMS				= "RATEBLOCK_TXN_CANCEL_SMS";
	public static final String REFERRAL_SMS							= "REFERRAL_SMS";
	public static final String RPREMINDER_SMS						= "RPREMINDER_SMS";
	public static final String GROUP_EXPIRY_REMINDER_SMS 			= "GROUP_EXPIRY_REMINDER_SMS";
	public static final String SCH_TXN_REMINDER_SMS 				= "SCH_TXN_REMINDER_SMS";
	public static final String SMS_TXN_STATUS_101 					= "SMS_TXN_STATUS_101";
	public static final String SMS_TXN_TRACENO_UPDATE				= "SMS_TXN_TRACENO_UPDATE";
	public static final String UPLOAD_DOCUMENT_SMS					= "UPLOAD_DOCUMENT_SMS";
	public static final String FIRST_SMS_TXN_STATUS_101 			= "FIRST_SMS_TXN_STATUS_101";
	public static final String ROR_DAYS_MAIL_REMINDER 				= "ROR_DAYS_MAIL_REMINDER";
	public static final String DUPLICATE_TXN_REF_NO_MAIL 			= "DUPLICATE_TXN_REF_NO_MAIL";
	public static final String USER_ACCOUNT_LOCKED_MAIL			 	= "USER_ACCOUNT_LOCKED_MAIL";
	public static final String USER_ACCOUNT_LOCKED_SMS			 	= "USER_ACCOUNT_LOCKED_SMS";
	public static final String FER_DAEMON_CLOSED_MAIL			 	= "FER_TXN_Daemon_Closed";
	
	public static final String FORGOTPASSWORD_LINK_MAIL			 	= "FORGOTPASSWORD_LINK_MAIL";
	public static final String UNLOCKUSER_LINK_MAIL			 		= "UNLOCKUSER_LINK_MAIL";
	public static final String EMAILVERIFICATION_LINK_MAIL			= "EMAILVERIFICATION_LINK_MAIL";
	public static final String SEND_OTP_MAIL					 	= "SEND_OTP_MAIL";
	public static final String INSTANT_OTP_SMS					 	= "INSTANT_OTP_SMS";
	public static final String PRE_INSTANT_OTP_SMS					= "PRE_INSTANT_OTP_SMS";
	public static final String PRE_INSTANT_OTP_MAIL					= "PRE_INSTANT_OTP_MAIL";
	public static final String EOTP_MOBILE_IVR						= "EOTP_MOBILE_IVR";
	public static final String EOTP_PHONE_IVR						= "EOTP_PHONE_IVR";
	
	public static final String PRE_EOTP_MOBILE_IVR					= "PRE_EOTP_MOBILE_IVR";
	public static final String PRE_EOTP_PHONE_IVR					= "PRE_EOTP_PHONE_IVR";

	public static final String PRE_EOTP_IVR							= "PRE_EOTP_IVR";
	public static final String FORGET_LOGIN_MAIL					= "FORGET_LOGIN_MAIL";
	public static final String FORGET_LOGIN_SMS						= "FORGET_LOGIN_SMS";
	public static final String RATEALERT_SET_MAIL					= "RATEALERT_SET_MAIL";
	public static final String RATEALERT_SET_SMS					= "RATEALERT_SET_SMS";
	public static final String RECEIVERNAMEMISMATCH_MAIL			= "RECEIVERNAMEMISMATCH_MAIL";
	public static final String RECEIVERNAMEMISMATCH_SMS				= "RECEIVERNAMEMISMATCH_SMS";
	public static final String RECEIVERHOLD_MAIL					= "RECV_HOLD_MAIL";
	public static final String RECEIVERHOLD_SMS						= "RECV_HOLD_SMS";


	//********** Event Constants *************
	
	//********** BigDecimal Constants *************
	public static final int	ROUND_CEILING 	=  2;
	public static final int	ROUND_DOWN		=  1;
	public static final int	ROUND_FLOOR		=  3;
	public static final int	ROUND_HALF_DOWN	=  5;
	public static final int	ROUND_HALF_EVEN	=  6;
	public static final int	ROUND_HALF_UP	=  4;
	public static final int	ROUND_UNNECESSARY =	7;
	public static final int	ROUND_UP		=  0;
	//********** BigDecimal Constants *************
	
	
	public static String getDatabaseType() {
		return databaseType;
	}
	public static String getCurrentdatetime() {
		return currentdatetime;
	}
}
