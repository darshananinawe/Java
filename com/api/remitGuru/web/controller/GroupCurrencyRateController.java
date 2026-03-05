/*
 * @(#)GroupCurrencyRateController.java	 24-April-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.web.controller;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.text.DecimalFormat;
import java.util.ArrayList;

import javax.naming.Context;

import com.api.remitGuru.component.controller.GroupCurrencyRateHandler;
import com.api.remitGuru.component.util.EJBThreadUtil;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.TransactionDataObj;


/**
*  Class Name:			GroupCurrencyRateController

*  Class Description:	This class acts as a <b>Web Controller</b> for GroupCurrencyRate, forwards any request to SessionBean.

*  Methods List:         
 
    public int addGroupCurrencyRate(ArrayList groupCurrencyRateInfo);
	
	public ArrayList getCheckerGroupCurrencyRate(ArrayList currencyData);
	
	public int modifyCurrencyRateChecker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupCurrencyRate(ArrayList currencyData);
	
	public int modifyGroupCurrencyRateMaker(ArrayList grpCtryCurrencyInfo);
	
	public ArrayList getGroupConversionRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode,String sendAmount, String sendRoleId);

	public ArrayList getUserExchangeRateData(String groupId,String userId,String loginId,String roleId);

	public int addUserExchangeRate(ArrayList exchangeRateDetailsList);

	public int exchangeRateStatusUpdate(String groupId,String userId,String loginId,ArrayList ExchangeRateInfo);

	public ArrayList getExchangeRateDataForReport(ArrayList exchangeRateInfoList);

	public ArrayList<String []> getExchangeRate(ArrayList<String []> exchangeRateList,String groupId);
	
	public ArrayList getExchangeRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode, String minMax, String sendRoleId);
	
	public ArrayList getCurrencyRateSlabDetails(ArrayList inputData);
	
	public ArrayList getGroupActiveSlabDetails(String groupId);

	public int addExchangeRate(ArrayList exRateList);

	public ArrayList getLatestExRateList(ArrayList exRateList);
	
	public int insertExhRateDetails(ArrayList exchangeRateDetailsList);

*  Method Description:	

*  List of JSPs associated with this class:	secure/admin/addActivityAction.jsp

*  Version:				1.00, * 24-April-2012

*  Author:				Avenues  
*  
*/

public class GroupCurrencyRateController implements WebController {
	
	Context 		            ctx  	= null;
	GroupCurrencyRateHandler	gh 		= null;	

	public void doLookUp() {

		if (gh == null) {
			
			try {
				//ctx = getContextObject(this);
				//gh = (GroupCurrencyRateHandler) ctx.lookup(strContextUrl + getEJBUrl(this.getClass().getSimpleName()));
				gh = HandlerBeanConfig.get(GroupCurrencyRateHandler.class); // here class name should be handlername.class
			}
			catch(Throwable t) {
				
				Logger.log("Exception in doLookUp", "GroupCurrencyRateController.java", "Controller", t, Logger.ERROR);
			}
		}
	}	

	// Business Methods for Controller

    /**
	 * This method provides functionality to select all rows from the table activity_mst
	 * 
 	 */
	
	
	public int addGroupCurrencyRate(ArrayList groupCurrencyRateInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.addGroupCurrencyRate(groupCurrencyRateInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCheckerGroupCurrencyRate(ArrayList currencyData)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getCheckerGroupCurrencyRate(currencyData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyCurrencyRateChecker(ArrayList grpCtryCurrencyInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.modifyCurrencyRateChecker(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupCurrencyRate(ArrayList currencyData)throws Throwable{
		

		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupCurrencyRate(currencyData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int modifyGroupCurrencyRateMaker(ArrayList grpCtryCurrencyInfo)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.modifyGroupCurrencyRateMaker(grpCtryCurrencyInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupConversionRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode,String sendAmount, String sendRoleId)throws Throwable{
		
		if (gh == null) {
			doLookUp();
		}

		return gh.getGroupConversionRate(sendGroupId,sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode,sendModeCode,programCode,sendAmount,sendRoleId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUserExchangeRateDetails(ArrayList userExchangeRateInfo){
		if (gh == null) {
			doLookUp();
		}

		return gh.getUserExchangeRateDetails(userExchangeRateInfo, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}
	
	public ArrayList getBulkCurrencyRate(String groupId){
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getBulkCurrencyRate(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}
	
	public int groupCurrencyBulkModifyMaker(ArrayList bulkData){
		if (gh == null) {
			doLookUp();
		}
		
		return gh.groupCurrencyBulkModifyMaker(bulkData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}

	public ArrayList getUserExchangeRateData(String groupId,String userId,String loginId,String roleId){
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getUserExchangeRateData(groupId, userId, loginId, roleId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}

	public int addUserExchangeRate(ArrayList exchangeRateDetailsList){
		if (gh == null) {
			doLookUp();
		}
		
		return gh.addUserExchangeRate(exchangeRateDetailsList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}

	public int userExchangeRateisActiveStatusUpdate(String groupId,String userId,String userExRateId){
		if (gh == null) {
			doLookUp();
		}
		
		return gh.userExchangeRateisActiveStatusUpdate(groupId, userId, userExRateId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}

	public ArrayList getUserExchangeRateDataForReport(ArrayList exchangeRateInfoList){
		if (gh == null) {
			doLookUp();
		}
		
		return gh.getUserExchangeRateDataForReport(exchangeRateInfoList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
		
	}

	public ArrayList<String []> getExchangeRate(String groupId,String sendModeCode,String programCode){
		if (gh == null) {
			doLookUp();
		}
		return gh.getExchangeRate(groupId,sendModeCode,programCode, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getExchangeRate(String sendGroupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String sendModeCode, String programCode, String minMax, String sendRoleId)throws Throwable {
		if (gh == null) {
			doLookUp();
		}
		return gh.getExchangeRate(sendGroupId, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, sendModeCode, programCode, minMax, sendRoleId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getUSDSenderExchangeRate(ArrayList inputData)throws Throwable {
		if (gh == null) {
			doLookUp();
		}
		return gh.getUSDSenderExchangeRate(inputData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getCurrencyRateSlabDetails(ArrayList inputData)throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.getCurrencyRateSlabDetails(inputData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupActiveSlabDetails(String groupId)throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.getGroupActiveSlabDetails(groupId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int addExchangeRate(ArrayList exRateList) throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.addExchangeRate(exRateList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}	
	
	public ArrayList getLatestExRateList(ArrayList exRateList) throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.getLatestExRateList(exRateList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String reverseCalculationData(TransactionDataObj txnObj,String recvAmount) throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.reverseCalculationData(txnObj, recvAmount, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList calculateTaxCollectedAtSource(TransactionDataObj txnObj,String purposeId,String senderType,String isItrReturnFile,String panAadharStatus,String channelId,boolean isPromoApplicable,String getSendAmount,String calculationType) throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.calculateTaxCollectedAtSource(txnObj, purposeId, senderType,isItrReturnFile,panAadharStatus,channelId,isPromoApplicable,getSendAmount,calculationType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	public ArrayList calculateTaxCollectedAtSourceForOEQ(TransactionDataObj txnObj,String purposeId,String senderType,String isItrReturnFile,String panAadharStatus,String channelId,boolean isPromoApplicable,String getSendAmount,String calculationType) throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.calculateTaxCollectedAtSourceForOEQ(txnObj, purposeId, senderType,isItrReturnFile,panAadharStatus,channelId,isPromoApplicable,getSendAmount,calculationType, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public int insertExhRateDetails(ArrayList exchangeRateDetailsList){
		if (gh == null) {
			doLookUp();
		}
		
		return gh.insertExhRateDetails(exchangeRateDetailsList, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getRateAlertNotification(String groupId,String userId) throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.getRateAlertNotification(groupId, userId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String setMinConversionRateNotification(String temp[], int getDecimalValue) throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.setMinConversionRateNotification(temp, getDecimalValue,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getSetRateAlertData(String groupId,String userId) throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.getSetRateAlertData(groupId, userId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getExpiryRateAlertData(String groupId,String userId) throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.getExpiryRateAlertData(groupId, userId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getTransactionStatusLimitDaily(ArrayList txnLimit) {
		if (gh == null) {
			doLookUp();
		}
		return gh.getTransactionStatusLimitDaily(txnLimit,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public ArrayList getGroupRateAlertConfig(String groupId) throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.getGroupRateAlertConfig(groupId,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public String getCntCurrOutwardFlag(ArrayList outwardData) throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.getCntCurrOutwardFlag(outwardData,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int getUpdateRecvExchangeRateAtPayout(String sendGroupId, String txnRefNo) throws Throwable{
		if (gh == null) {
			doLookUp();
		}
		return gh.getUpdateRecvExchangeRateAtPayout(sendGroupId, txnRefNo,new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}
	
	public int writeRssFile(ArrayList<String []> exchangeRateList, String groupId) 
	{
		FileWriter fwr = null;
		BufferedWriter bwr = null;
		String path = EnvProperties.getValue("RSS_XML_PATH",groupId);

		ArrayList slabList = new ArrayList();

		try
		{
			slabList = getGroupActiveSlabDetails(groupId);
		}
		catch(Throwable t)
		{
			Logger.log("ERROR IN getGroupActiveSlabDetails", "GroupCurrencyRateController.java", "GroupCurrencyRateController", t, Logger.CRITICAL, groupId);
		}

		File file = new File(path+"rgExchangeRate.xml");
		
		try
		{
			DecimalFormat df = new DecimalFormat("0.00");
			
			if(file.exists())
				file.delete();
			else
				file.createNewFile();
			
			fwr = new FileWriter(file);
			bwr = new BufferedWriter(fwr);
			bwr.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");bwr.newLine();
			bwr.append("<rss version=\"2.0\">");bwr.newLine();
			bwr.append("<channel>");bwr.newLine();
			bwr.append("<title>RemitGuru Exchange Rate</title>");bwr.newLine();
			bwr.append("<ttl>61</ttl>");bwr.newLine();
			bwr.append("<docs>"+EnvProperties.getValue("jsp",groupId)+"rgExchangeRate.xml</docs>");bwr.newLine();  
			
			for(int i=0; i<exchangeRateList.size(); i++)
			{
				String temp[] = exchangeRateList.get(i);

				String country = "";

				if(temp[0].equals("GB"))
					country = "UK";
				else if(temp[0].equals("CA"))
					country = "Canada";
				else if(temp[0].equals("US"))
					country = "US";
				else if(temp[0].equals("DE"))
					country = "Germany";
				else if(temp[0].equals("SG"))
					country = "Singapore";
				else if(temp[0].equals("AU"))
					country = "Australia";
				else if(temp[0].equals("EU"))
					country = "Eurozone";
				else
					country = "Other";

				String link = EnvProperties.getValue("httproot",groupId)+"send-money-"+country+"-to-India";

				String conversionRate = temp[4];
				String totalSpread = temp[5];

				conversionRate = String.valueOf(Double.parseDouble(conversionRate) - (Double.parseDouble(conversionRate) * Double.parseDouble(totalSpread)));

				if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > 2)
				{
					conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+3);
				}	

				bwr.append("<item>");bwr.newLine();
				bwr.append("<title>");bwr.append(temp[1]+" - "+temp[3]+" - "+(country.equals("UK") ? "United Kingdom" : country) + " - (" + temp[7]+")");bwr.append("</title>");bwr.newLine();
				bwr.append("<link>");bwr.append(link);bwr.append("</link>");bwr.newLine();
				bwr.append("<pubDate>");bwr.append(temp[6]);bwr.append("</pubDate>");bwr.newLine();
				bwr.append("<description>");bwr.newLine();
				bwr.append("<![CDATA[");bwr.newLine();
				bwr.append("<html>");bwr.newLine();bwr.append("<table>");bwr.newLine();
				bwr.append("<tr>");bwr.newLine();bwr.append("<td>");bwr.newLine();

				bwr.append("<table rules=\"all\" border=\"1\" cellpadding=\"3\">");bwr.newLine();
				bwr.append("<tr>");bwr.newLine();bwr.append("<td align=\"center\" colspan=\"3\"><b>");
				bwr.append("1 "+temp[1]+" = "+df.format(Double.parseDouble(""+conversionRate))+"* "+temp[3]+"</b></td>");bwr.newLine();bwr.append("</tr>");bwr.newLine();
				bwr.append("<tr>");bwr.newLine();bwr.append("<td align=\"center\">Range From</td>");bwr.newLine();bwr.append("<td align=\"center\">Range To</td>");bwr.newLine();bwr.append("<td align=\"center\">Exchange Rate</td>");bwr.newLine();bwr.append("</tr>");bwr.newLine();

				for(int j=0; j<slabList.size(); j++)
				{
					String[] tempSlab = (String[]) slabList.get(j);

					if(temp[0].equals(tempSlab[2]) && temp[1].equals(tempSlab[3]) && temp[2].equals(tempSlab[4]) && temp[3].equals(tempSlab[5]) && (tempSlab[6].equalsIgnoreCase("CIP") || tempSlab[6].equalsIgnoreCase("PAD")) && (tempSlab[7].equalsIgnoreCase("NORMAL") || tempSlab[7].equalsIgnoreCase("FER")) && temp[7].equals(tempSlab[7]))
					{
						if(temp[1].equals("CAD") && tempSlab[6].equals("CIP"))
							continue;

						conversionRate = tempSlab[11];
						totalSpread = tempSlab[16];

						conversionRate = String.valueOf(Double.parseDouble(conversionRate) - (Double.parseDouble(conversionRate) * Double.parseDouble(totalSpread)));

						if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > 2)
						{
							conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+3);
						}

						bwr.append("<tr>");bwr.newLine();bwr.append("<td align=\"center\">"+tempSlab[9]+"</td>");bwr.newLine();bwr.append("<td align=\"center\">"+tempSlab[10]+"</td>");bwr.newLine();bwr.append("<td align=\"center\">"+df.format(Double.parseDouble(""+conversionRate))+"</td>");bwr.newLine();bwr.append("</tr>");bwr.newLine();
					}
				}

				bwr.append("</table>");bwr.newLine();

				bwr.append("</td>");bwr.newLine();bwr.append("</tr>");bwr.newLine();
				bwr.append("</table>");bwr.newLine();bwr.append("</html>");bwr.newLine();
				bwr.append("]]>");bwr.newLine();
				bwr.append("</description>");bwr.newLine();
				bwr.append("<author>");bwr.append("www.RemitGuru.com");bwr.append("</author>");bwr.newLine();
				bwr.append("<guid>");bwr.append(""+(i+1));bwr.append("</guid>");bwr.newLine();
				bwr.append("</item>");bwr.newLine();
			}
				
			bwr.append("</channel>");bwr.newLine();
			bwr.append("</rss>");bwr.newLine();
			bwr.flush();
			bwr.close();
			
			return 1;
		} 
		catch (Throwable t) 
		{
			Logger.log("ERROR IN getGroupActiveSlabDetails", "GroupCurrencyRateController.jsp", "GroupCurrencyRateController", t, Logger.CRITICAL, groupId);
			return -1;
		}
		finally
		{
			fwr = null;
			bwr = null;
			file = null;
		}
	}

	// Business Methods for Controller

	public int deleteExRateToken(String groupId, String txnToken)throws Throwable{

		if (gh == null) {
			doLookUp();
		}

		return gh.deleteExRateToken(groupId, txnToken, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getTxnIneterimParam(String groupId, String tokenId, String sendUserId)throws Throwable{

		if (gh == null) {
			doLookUp();
		}

		return gh.getTxnIneterimParam(groupId, tokenId, sendUserId, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public ArrayList getExchangeRateQuoteExpiryTime(String groupId, String tokenId, String operation)throws Throwable{

		if (gh == null) {
			doLookUp();
		}

		return gh.getExchangeRateQuoteExpiryTime(groupId, tokenId, operation, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getUSDCurrencyRate(ArrayList isAgencyBalData)throws Throwable{

		if (gh == null) {
			doLookUp();
		}

		return gh.getUSDCurrencyRate(isAgencyBalData, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	public String getRecvAmountInUSD(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String receiveModeCode, String sendRoleId, String processingPartner, String convSendAmount)throws Throwable{

		if (gh == null) {
			doLookUp();
		}

		return gh.getRecvAmountInUSD(groupId, sendCountryCode, sendCurrencyCode, recvCountryCode, recvCurrencyCode, receiveModeCode, sendRoleId, processingPartner, convSendAmount, new EJBThreadUtil().getThreadRequestAttributesAsMap());
	}

	/**
     * Used to print the String representation of this object.
     *
     */
	public String toString() {

		return "GroupCurrencyRateController -- WEB Contoller.";
	}



}
