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

public class DownloadTransferFile extends HttpServlet {

	PrintWriter out = null;

	public DownloadTransferFile() {
	}
	
	public void doPost (HttpServletRequest request, HttpServletResponse response)
	throws ServletException {
		
	
		if(request.getHeader("referer") != null)
		{
			String transferFile		= "";
			String groupId			= request.getParameter("groupId") == null ? "" : request.getParameter("groupId");
			String countryCode		= request.getParameter("countryCode") == null ? "" : request.getParameter("countryCode");
			String currencyCode		= request.getParameter("currencyCode") == null ? "" : request.getParameter("currencyCode");
			String srNo				= request.getParameter("srNo") == null ? "" : request.getParameter("srNo");		
			String fileType			= request.getParameter("fileType") == null ? "" : request.getParameter("fileType");
			String transferType		= request.getParameter("transferType") == null ? "" : request.getParameter("transferType");
			String bankId			= request.getParameter("bankId") == null ? "" : request.getParameter("bankId");
			String rgtn				= request.getParameter("rgtn") == null ? "" : request.getParameter("rgtn");
			String fileName			= request.getParameter("fileName") == null ? "" : request.getParameter("fileName");
			String saveDownload		= request.getParameter("saveDownload") == null ? "" : request.getParameter("saveDownload");
			
	
			//site validations starts here
	
			SiteValidations siteValidation = new SiteValidations();
			boolean serverSideValidation = true;
			Vector vecSiteValidation = null;
			siteValidation.initializeValidation();
			
			siteValidation.checkMandatoryTxtbox("groupId", "groupId", groupId);
			siteValidation.checkStringValue("groupId", "label.common.groupId", groupId);
	
			siteValidation.checkMandatoryTxtbox("countryCode", "countryCode", countryCode);
			siteValidation.checkStringValue("countryCode", "label.common.countryCode", countryCode);
	
			siteValidation.checkMandatoryTxtbox("currencyCode", "currencyCode", currencyCode);
			siteValidation.checkStringValue("currencyCode", "label.common.currencyCode", currencyCode);
	
			siteValidation.checkMandatoryTxtbox("srNo", "srNo", srNo);
			siteValidation.checkNumericValueUserMsg("srNo", "srNo", srNo);
	
			siteValidation.checkMandatoryTxtbox("fileType", "fileType", fileType);
			siteValidation.checkStringValue("fileType", "fileType", fileType);
	
			siteValidation.checkMandatoryTxtbox("transferType", "transferType", transferType);
			siteValidation.checkStringValue("transferType", "transferType", transferType);
	
			siteValidation.checkMandatoryTxtbox("bankId", "bankId", bankId);
			siteValidation.checkStringValue("bankId", "label.common.bankId", bankId);
	
			//siteValidation.checkMandatoryTxtbox("rgtn", "rgtn",rgtn);
			//siteValidation.checkNumericValueUserMsg("rgtn", "rgtn", rgtn);
			//siteValidation.validateLength("rgtn", "rgtn", rgtn,14,15);
	
			//siteValidation.checkMandatoryTxtbox("fileName", "fileName",fileName);
			siteValidation.validateNickName("fileName", "fileName",fileName);
	
			vecSiteValidation = siteValidation.returnErrorMessages();
			String validationErrors = ""; 
			if(vecSiteValidation!= null && vecSiteValidation.size() > 0)
			{
				for(int vecSiteValCnt=0;vecSiteValCnt < vecSiteValidation.size();vecSiteValCnt++)
				 {
						validationErrors =  validationErrors + vecSiteValidation.get(vecSiteValCnt) + "\n";
				 }
				 Logger.log("Site Validation error for \n Error : " + validationErrors, "DownloadTransferFile.jsp", "SiteValidation", null, Logger.WARNING, groupId);
				 serverSideValidation = false;
			}
			//End validate all fields
			if(serverSideValidation)
			{
				TransferFileGenerateController transferFileGenerateController = new TransferFileGenerateController();
				ArrayList fileGenerateInfo = new ArrayList();
			
			
				try 
				{
					fileGenerateInfo.add(groupId);
					fileGenerateInfo.add(countryCode);
					fileGenerateInfo.add(currencyCode);
					fileGenerateInfo.add(srNo);
					fileGenerateInfo.add(fileType);
					fileGenerateInfo.add(transferType);
					fileGenerateInfo.add(bankId);
					fileGenerateInfo.add(rgtn);

				
					transferFile = transferFileGenerateController.downloadFile(fileGenerateInfo);
				
		
					if(fileName.equals(""))
					{	
						response.setContentType("application/x-filler");
						response.setContentLength(transferFile.length());
						out = response.getWriter();
						out.println(transferFile);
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
								prout.print(transferFile); 
							}
							catch(Exception e)
							{
								Logger.log("Error in DownloadTransferFile : fileName : "+fileName, "DownloadTransferFile.java", "DownloadTransferFile", e, Logger.CRITICAL, groupId);
							}
							finally
							{
								prout.close();
								prout = null;
							}

							response.setContentType("application/x-filler");
							response.setContentLength(transferFile.length());
							response.setHeader("Content-disposition", "attachment; filename=" + fileName);
							out = response.getWriter();
							out.println(transferFile);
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
									prout.print(transferFile); 
								}
								catch(Exception e)
								{
									Logger.log("Error in DownloadTransferFile : fileName : "+fileName, "DownloadTransferFile.java", "DownloadTransferFile", e, Logger.CRITICAL, groupId);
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
								response.setContentLength(transferFile.length());
								response.setHeader("Content-disposition", "attachment; filename=" + fileName);
								out = response.getWriter();
								out.println(transferFile);
								out.flush();
								out.close();
							}
						}
					}
				}
				catch(Throwable t) {
					transferFile = null;
					Logger.log("Error in DownloadTransferFile ", "DownloadTransferFile.java", "DownloadTransferFile", t, Logger.CRITICAL, groupId);
				}
				finally
				{
					fileName = null;
					rgtn = null;
					transferFile = null;
					transferFileGenerateController = null;		
					fileGenerateInfo = null;
				}
			}
		}	
		else
		{
			Logger.log("Servlet invoke  with Referer IS NULL : URL : " + request.getRequestURL(), "DownloadTransferFile.java", "unauthorizeduser", null, Logger.INFO);
		}
	}
	
	public void doGet (HttpServletRequest request, HttpServletResponse response)
		throws IOException, ServletException {
		
		doPost(request, response);
		
	}

}
