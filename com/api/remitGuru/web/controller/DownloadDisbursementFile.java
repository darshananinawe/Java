package com.api.remitGuru.web.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Vector;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;

public class DownloadDisbursementFile extends HttpServlet {

	PrintWriter out = null;

	public DownloadDisbursementFile() {
	}
	
	public void doPost (HttpServletRequest request, HttpServletResponse response)
	throws ServletException {
		
		String groupId			=  "";
		
		if(request.getHeader("referer") != null)
		{
			String disbursementFile	= "";
				   groupId			= request.getParameter("groupId") == null ? "" : request.getParameter("groupId");
			String sendCountry		= request.getParameter("sendCountry") == null ? "" : request.getParameter("sendCountry");
			String sendCurrency		= request.getParameter("sendCurrency") == null ? "" : request.getParameter("sendCurrency");
			String countryCode		= request.getParameter("countryCode") == null ? "" : request.getParameter("countryCode");
			String currencyCode		= request.getParameter("currencyCode") == null ? "" : request.getParameter("currencyCode");
			String srNo				= request.getParameter("srNo") == null ? "" : request.getParameter("srNo");		
			String fileType			= request.getParameter("fileType") == null ? "" : request.getParameter("fileType");
			String bankId			= request.getParameter("bankId") == null ? "" : request.getParameter("bankId");
			String rgtn				= request.getParameter("rgtn") == null ? "" : request.getParameter("rgtn");
			String fileName			= request.getParameter("fileName") == null ? "" : request.getParameter("fileName");
			String saveDownload		= request.getParameter("saveDownload") == null ? "" : request.getParameter("saveDownload");
			
			
			DisbursementFileGenerateController disbursementFileGenerateController = new DisbursementFileGenerateController();
			ArrayList fileGenerateInfo = new ArrayList();
			SiteValidations siteValidation = new SiteValidations();
	
			//site validations starts here
	
			boolean serverSideValidation = true;
			Vector vecSiteValidation = null;
			siteValidation.initializeValidation();
			
			siteValidation.checkMandatoryTxtbox("groupId", "groupId", groupId);
			siteValidation.checkStringValue("groupId", "label.common.groupId", groupId);
	
			siteValidation.checkMandatoryTxtbox("sendCountry", "sendCountry", sendCountry);
			siteValidation.checkStringValue("sendCountry", "sendCountry", sendCountry);
	
			siteValidation.checkMandatoryTxtbox("sendCurrency", "sendCurrency", sendCurrency);
			siteValidation.checkStringValue("sendCurrency", "sendCurrency", sendCurrency);
			
			siteValidation.checkMandatoryTxtbox("countryCode", "countryCode", countryCode);
			siteValidation.checkStringValue("countryCode", "label.common.countryCode", countryCode);
	
			siteValidation.checkMandatoryTxtbox("currencyCode", "currencyCode", currencyCode);
			siteValidation.checkStringValue("currencyCode", "label.common.currencyCode", currencyCode);
	
			siteValidation.checkMandatoryTxtbox("srNo", "srNo", srNo);
			siteValidation.checkNumericValueUserMsg("srNo", "srNo", srNo);
	
			siteValidation.checkMandatoryTxtbox("fileType", "fileType", fileType);
			siteValidation.validateNickName("fileType", "fileType", fileType);			
	
			siteValidation.checkMandatoryTxtbox("bankId", "bankId", bankId);
			siteValidation.checkStringValue("bankId", "label.common.bankId", bankId);
	
			//siteValidation.checkMandatoryTxtbox("rgtn", "rgtn",rgtn);
			//siteValidation.checkNumericValueUserMsg("rgtn", "rgtn", rgtn);
			//siteValidation.validateLength("rgtn", "rgtn", rgtn,14,15);
	
			//siteValidation.checkMandatoryTxtbox("fileName", "fileName",fileName);
			siteValidation.validateNickName("fileName", "fileName", fileName);
	
			vecSiteValidation = siteValidation.returnErrorMessages();
			String validationErrors = ""; 
			if(vecSiteValidation!= null && vecSiteValidation.size() > 0)
			{ 
				 for(int vecSiteValCnt=0;vecSiteValCnt < vecSiteValidation.size();vecSiteValCnt++)
				 {
						validationErrors =  validationErrors + vecSiteValidation.get(vecSiteValCnt) + "\n";
				 }
				 Logger.log("Site Validation error for \n Error : " + validationErrors, "DownloadDisbursementFile.java", "SiteValidation", null, Logger.WARNING, groupId);
				 serverSideValidation = false;
			}
			//End validate all fields
			if(serverSideValidation)		
			{
			
				try 
				{
					fileGenerateInfo.add(groupId);
					fileGenerateInfo.add(countryCode);
					fileGenerateInfo.add(currencyCode);
					fileGenerateInfo.add(srNo);
					fileGenerateInfo.add(fileType);
					fileGenerateInfo.add(bankId);
					fileGenerateInfo.add(rgtn);
					fileGenerateInfo.add(sendCountry);
					fileGenerateInfo.add(sendCurrency);
				
				
					disbursementFile = disbursementFileGenerateController.downloadFile(fileGenerateInfo);
				
		
					if(fileName.equals(""))
					{
						response.setContentType("application/x-filler");
						response.setContentLength(disbursementFile.length());
						out = response.getWriter();
						out.println(disbursementFile);
						out.flush();
						out.close();
					}
					else
					{
						
						// saveDownload values => S~D / S~ND / NS~D / NS~ND (never used)	[ S = Save, NS = NoSave, D = Download, ND = NoDownload ]
						
						if(saveDownload.equals(""))
						{
							java.io.PrintWriter prout = null;
							try
							{
								prout= new java.io.PrintWriter(new java.io.FileWriter(EnvProperties.getValue("ADMIN_DOWNLOAD_PATH") + fileName, false));
								prout.print(disbursementFile); 
							}
							catch(Exception e)
							{
								Logger.log("Error in DownloadDisbursementFile : fileName : "+fileName, "DownloadDisbursementFile.java", "DownloadDisbursementFile", e, Logger.CRITICAL, groupId);
							}
							finally
							{
								prout.close();
								prout = null;
							}
							
							response.setContentType("application/x-filler");
							response.setContentLength(disbursementFile.length());
							response.setHeader("Content-disposition", "attachment; filename=" + fileName);
							out = response.getWriter();
							out.println(disbursementFile);
							out.flush();
							out.close();
						}
						else
						{						
							if(!saveDownload.equals("") && (saveDownload.split("~")[0]).equalsIgnoreCase("S"))
							{
								java.io.PrintWriter prout = null;
								try
								{
									prout= new java.io.PrintWriter(new java.io.FileWriter(EnvProperties.getValue("ADMIN_DOWNLOAD_PATH") + fileName, false));
									prout.print(disbursementFile); 
								}
								catch(Exception e)
								{
									Logger.log("Error in DownloadDisbursementFile : fileName : "+fileName, "DownloadDisbursementFile.java", "DownloadDisbursementFile", e, Logger.CRITICAL, groupId);
								}
								finally
								{
									prout.close();
									prout = null;
								}
								
								if(!(saveDownload.split("~")[1]).equalsIgnoreCase("D"))
								{
									response.setContentType("application/x-filler");
									response.setContentLength(("File Created").length());
									response.setHeader("Content-disposition", "attachment; filename=" + fileName);
									out = response.getWriter();
									out.println("File Created");
									out.flush();
									out.close();
								}
							}
	
							if(!saveDownload.equals("") && (saveDownload.split("~")[1]).equalsIgnoreCase("D"))
							{
								response.setContentType("application/x-filler");
								response.setContentLength(disbursementFile.length());
								response.setHeader("Content-disposition", "attachment; filename=" + fileName);
								out = response.getWriter();
								out.println(disbursementFile);
								out.flush();
								out.close();
							}
						}
					}
				}
				catch(Throwable t) {
					disbursementFile = null;
					Logger.log("Error in DownloadDisbursementFile ", "DownloaddisbursementFile.java", "DownloadDisbursementFile", t, Logger.CRITICAL, groupId);
				}
				finally
				{
					fileName = null;
					rgtn = null;
					disbursementFile = null;
					disbursementFileGenerateController = null;		
					fileGenerateInfo = null;
				}
			}		
		}
		else
		{
			Logger.log("Servlet invoke  with Referer IS NULL : URL : " + request.getRequestURL(), "DownloadDisbursementFile.java", "unauthorizeduser", null, Logger.INFO, groupId);
		}
	}	
	
	public void doGet (HttpServletRequest request, HttpServletResponse response)
		throws IOException, ServletException {
		
		doPost(request, response);
		
	}
}
