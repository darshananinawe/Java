package com.api.remitGuru.web.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;

public class FrontController implements Filter {
	
	HashMap<String,HashMap<String, String>>groupPageMap = new HashMap<String, HashMap<String, String>>();	
	private static final String errorPage = "/errorSecure.html";
	public static FilterConfig filterConfig;
	private static String disableOptionMethod = "NO";
	
	@Override
	public void destroy() {
		// TODO Auto-generated method stub
		groupPageMap = null;
		
	}
	
	/**
	 *Below are the conditions the do filter checks in the order of if else conditions
	 *	1. if request method is not POST or GET then show error page
	 *	2. if request URI does not contain '/secure/' and if not a secure request then show error page
	 *	3. if hashmap formed by reading mapping.xml contains the request URI && contains '/secure/' && is not secure request then show error page
	 *	4. if parameter pageId != null && parameter pageId not equal to ""  && parameter pageId &&  hashmap formed by reading mapping.xml contains data for parameter pageId then show URL of page ID
	 *	5. if hashmap formed by reading mapping.xml contains requested URI then redirect to requested URI
	 *	6. default show requested URI
	 * 
	 ***/
	@Override
	public void doFilter(ServletRequest request, ServletResponse response,
			FilterChain filterchain) throws IOException, ServletException {
		
		HttpServletRequest httpRequest = (HttpServletRequest) request;

		if (httpRequest.getMethod().equals("OPTIONS")) {

			if (disableOptionMethod.equals("YES")) {
				HttpServletResponse http = (HttpServletResponse) response;
				http.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "NOT_ALLOWED");
			}
			
			filterchain.doFilter(request, response);

			return;
		}
		RequestDispatcher rd;
		
		//--------------------------------------------------------------------------
		String groupId = null;
		String ipAddress = httpRequest.getHeader("True-Client-IP") == null ? ((request.getRemoteAddr() == null || (request.getRemoteAddr()).length() == 0) ? getIpAddr(httpRequest) : request.getRemoteAddr()) : httpRequest.getHeader("True-Client-IP");
		
		try 
		{
			// Create a session object if it is already not  created.
			HttpSession session = httpRequest.getSession(true);

			com.api.remitGuru.component.util.UserInfo user_info =  new com.api.remitGuru.component.util.UserInfo();
			
			/*if(session.getAttribute("user_info") != null)
				user_info = (com.api.remitGuru.component.util.UserInfo) session.getAttribute("user_info");*/
			
			if(!(httpRequest.getRequestURI().endsWith(".css") || httpRequest.getRequestURI().endsWith(".gif") || httpRequest.getRequestURI().endsWith(".ico") || httpRequest.getRequestURI().endsWith(".js") || httpRequest.getRequestURI().endsWith(".png") || httpRequest.getRequestURI().endsWith(".ttf") || httpRequest.getRequestURI().endsWith(".woff") || httpRequest.getRequestURI().endsWith(".woff2")))
				RGUtil.getGroupIdFromCookies(httpRequest, user_info);

			//Group Whitelable
			/*String serverNameGroupId =  "";
			if(request.getServerPort() > 1000)
				serverNameGroupId = EnvProperties.getPropertyValue(request.getServerName().toLowerCase()+ "" +request.getServerPort()) == null ? "" : EnvProperties.getPropertyValue(request.getServerName().toLowerCase() + "" +request.getServerPort());
			else
				serverNameGroupId = EnvProperties.getPropertyValue(request.getServerName().toLowerCase()) == null ? "" : EnvProperties.getPropertyValue(request.getServerName().toLowerCase());
			*/
			/*if(!serverNameGroupId.equals(""))
			{
				user_info.setGroupId(serverNameGroupId);
				Logger.setLogGroupId(user_info.getGroupId());
				
				if(session.getAttribute("user_info") == null)
					session.setAttribute("user_info", user_info);
			}*/
			//Group Whitelable

			groupId = user_info.getGroupId() == null ? (request.getParameter("groupId") == null ? "" : request.getParameter("groupId")) : user_info.getGroupId();			
			
			String serverNameGroupId =  "";
			
			if(groupId.trim().equals("") || groupId.trim().equals("null"))
			{
				//groupId = "RG";				
				if(request.getServerPort() > 1000)
					serverNameGroupId = EnvProperties.getPropertyValue(request.getServerName().toLowerCase()+ "" +request.getServerPort()) == null ? "" : EnvProperties.getPropertyValue(request.getServerName().toLowerCase() + "" +request.getServerPort());
				else
					serverNameGroupId = EnvProperties.getPropertyValue(request.getServerName().toLowerCase()) == null ? "" : EnvProperties.getPropertyValue(request.getServerName().toLowerCase());
				
				groupId = serverNameGroupId;
			}
			
			//Logger.log("groupId : " + groupId + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()) + " : " + httpRequest.getRequestURL() + " : " + user_info.getGroupId() + " : " + serverNameGroupId + " : " + request.getParameter("groupId") + " : " + ("://" + request.getServerName() + ":" + request.getServerPort()), "FC.java", "FrontControllerSession", null, Logger.INFO);
			
			user_info.setGroupId(groupId);
			
			//Thread Local
			String gId = groupId;
			String wName = EnvProperties.getValue("WEB_NAME");
			CurrentThreadRequest.set(attributes -> {
				attributes.put(RequestAttributeTypes.GROUPID, gId)
				.put(RequestAttributeTypes.WEBNAME,wName);
			});
			
			boolean isGroupIdProper = false;
			ArrayList groupIds = new ArrayList();
			try
			{
				groupIds = (ArrayList)filterConfig.getServletContext().getAttribute("groupIds") ;
				isGroupIdProper = (groupIds != null && groupIds.size()>0 && groupIds.contains(groupId));
			}
			catch(Throwable t)
			{							
				Logger.log("Error in isGroupExists() for groupId : " + groupId + "  isGroupIdProper : " + isGroupIdProper + " : " + ipAddress + " : " + httpRequest.getRequestedSessionId(), "FC.java", "FrontController", null, Logger.CRITICAL, groupId);
				rd = request.getRequestDispatcher(errorPage);
				rd.forward(request,response);
				return;
			}
			
			if (!isGroupIdProper)
			{	
				Logger.log("Site Validation error in FrontController for groupId : " + groupId + " isGroupIdProper : " + isGroupIdProper + " : " + request.getServerName().toLowerCase()  +  " : " + ipAddress + " : " + httpRequest.getRequestedSessionId() + " : " + groupIds, "FC.java", "FrontController", null, Logger.ERROR, groupId);				
				rd = request.getRequestDispatcher(errorPage);
				rd.forward(request,response);
				return;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in printing Session Param : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()) , "FC.java", "FrontControllerSession", t, Logger.CRITICAL, groupId);
		}

		HashMap<String,String>pageMap = new HashMap<String, String>();
		
		//Logger.log("groupId : " + groupId, "FC.java", "FrontControllerSession", null, Logger.INFO);
		
		pageMap = (HashMap) groupPageMap.get(groupId);		

		//-------------------------------------------------------------------------------
		
		HttpServletResponse httpResponse = (HttpServletResponse) response;
			
		if("IFR".equals(groupId))
		{
			httpResponse.setHeader("Cache-Control", "public, max-age=31536000"); // 1 year
	        httpResponse.setHeader("Pragma", "cache");
	        httpResponse.setHeader("Expires", "Thu, 31 Dec 2099 23:59:59 GMT");
		}
		else
		{
			httpResponse.setHeader("Cache-Control", "max-age=0, must-revalidate, no-cache, no-store, no-transform, private, post-check=0, pre-check=0");
			httpResponse.setHeader("Pragma", "no-cache");
			httpResponse.setHeader("Expires", "0"); // prevents caching
		}
		
		httpResponse.setHeader("X-Frame-Options", "SAMEORIGIN");
		httpResponse.setHeader("X-XSS-Protection", "1; mode=block");
		httpResponse.setHeader("X-Content-Type-Options", "nosniff");
		httpResponse.setHeader("X-Content-Security-Policy", "script-src 'self'");
		
		httpResponse.setHeader("X-Permitted-Cross-Domain-Policies", "none");
		
		if("ALN".equals(groupId))
			httpResponse.setHeader("Content-Security-Policy", "frame-ancestors 'self'");
	//	else
		//	httpResponse.setHeader("Content-Security-Policy", "frame-ancestors 'self', default-src 'SAMEORIGIN'");
		
		/*else if("HDFC".equals(groupId))
		{
			httpResponse.setHeader("X-Permitted-Cross-Domain-Policies", "none");
			//httpResponse.setHeader("Content-Security-Policy", "default-src 'self'; style-src 'self' 'unsafe-inline'; script-src 'self' 'unsafe-inline' 'unsafe-eval' https://cdp-sbx.luluone.com https://cdn.jsdelivr.net; frame-ancestors 'self'; form-action 'self'; img-src 'self' data:; 'style-src-elem'; 'script-src-elem'");
			httpResponse.setHeader("Content-Security-Policy", "default-src 'self'*; style-src 'self'*; 'unsafe-inline'; script-src 'self' *;'unsafe-inline' 'unsafe-eval' https://cdp-sbx.luluone.com https://cdn.jsdelivr.net; frame-ancestors 'self'; form-action 'self'; img-src 'self' data:; 'style-src-elem'; 'script-src-elem'; worker-src'self'*;connect-src 'self'* ");
		}*/

		//script-src 'self' 'unsafe-inline' 'unsafe-eval' https://cdp-sbx.luluone.com https://cdn.jsdelivr.net;
		
		//httpResponse.setHeader("Content-Security-Policy", "default-src 'SAMEORIGIN'");
		httpResponse.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
		httpResponse.setHeader("Referrer-Policy", "same-origin");
		httpResponse.setHeader("Access-Control-Max-Age", "1");
		httpResponse.setHeader("Allow", "GET, POST");
		
		
		if(!(httpRequest.getRequestURI().endsWith(".css") || httpRequest.getRequestURI().endsWith(".jpg") || httpRequest.getRequestURI().endsWith(".gif") || httpRequest.getRequestURI().endsWith(".ico") || httpRequest.getRequestURI().endsWith(".svg") || httpRequest.getRequestURI().endsWith(".map") || httpRequest.getRequestURI().endsWith(".js") || httpRequest.getRequestURI().endsWith(".png") || httpRequest.getRequestURI().endsWith(".ttf") || httpRequest.getRequestURI().endsWith(".woff") || httpRequest.getRequestURI().endsWith(".woff2") || httpRequest.getRequestURI().endsWith("readiness") || httpRequest.getRequestURI().endsWith("liveliness")))
			System.out.println(request.getServerName().toLowerCase() + " : " +  request.isSecure() + ":" + httpRequest.getMethod() + ":" + request.getParameter("pageId") + " : " + httpRequest.getRequestURI() + " : " + ((request.getParameter("pageId") != null) ? (String)pageMap.get(request.getParameter("pageId")) : (String)pageMap.get(httpRequest.getRequestURI()))+" : "+ ipAddress);// + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()));
		
		if(!httpRequest.getMethod().equals("POST") && !httpRequest.getMethod().equals("GET"))
		{
			Logger.log("Error Method : " + request.isSecure() + " : " + httpRequest.getMethod() + " : " + request.getParameter("pageId") + " URI : " + httpRequest.getRequestURI() + " URL : " + ((request.getParameter("pageId") != null) ? (String)pageMap.get(request.getParameter("pageId")) : (String)pageMap.get(httpRequest.getRequestURI())) +" : "+ ipAddress + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()), "FC.java", "FrontController", null, Logger.CRITICAL, groupId);
			rd = request.getRequestDispatcher(errorPage);
			rd.forward(request,response);
		}
		else if(httpRequest.getQueryString() != null && httpRequest.getQueryString().equalsIgnoreCase("wsdl"))
        {
           	rd = request.getRequestDispatcher(errorPage);
   			rd.forward(request,response);
        }
		else if(httpRequest.getRequestURI().indexOf("/secure/") > -1 && false)	//!request.isSecure()) // false)	//!request.isSecure())
		{
			Logger.log("Error Secure request : " + request.isSecure() + " : " + httpRequest.getMethod() + " : " + request.getParameter("pageId") + " URI : " + httpRequest.getRequestURI() + " URL : " + ((request.getParameter("pageId") != null) ? (String)pageMap.get(request.getParameter("pageId")) : (String)pageMap.get(httpRequest.getRequestURI())) +" : "+ ipAddress + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()), "FC.java", "FrontController", null, Logger.CRITICAL, groupId);
			rd = request.getRequestDispatcher(errorPage);
			rd.forward(request,response);
		}
		else if (pageMap.get(httpRequest.getRequestURI()) != null  && ((String)pageMap.get(httpRequest.getRequestURI())).indexOf("/secure/") > -1 && false)	// !request.isSecure()) //false) //!request.isSecure())
		{
			StringBuilder newUrl = new StringBuilder("https://");
			
			if(request.getServerPort() > 1000)
				newUrl.append(httpRequest.getServerName() + "" + request.getServerPort());
			else
				newUrl.append(httpRequest.getServerName());
				
            newUrl.append(httpRequest.getRequestURI());
            
            if (httpRequest.getQueryString() != null)
                newUrl.append("?").append(httpRequest.getQueryString());
            
            Logger.log("Secure rewrite : " + request.isSecure() + " : " + httpRequest.getMethod() + " : " + request.getParameter("pageId") + " URI : " + httpRequest.getRequestURI() + " URL : " + ((request.getParameter("pageId") != null) ? (String)pageMap.get(request.getParameter("pageId")) : (String)pageMap.get(httpRequest.getRequestURI())) +" : "+ ipAddress + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()) + " : " + newUrl, "FC.java", "FrontController", null, Logger.CRITICAL, groupId);
            
            // HttpServletResponse httpResponse = (HttpServletResponse)response;
            httpResponse.sendRedirect(newUrl.toString());
			/*else
			{
				Logger.log("Error Secure redirect : " + request.isSecure() + " : " + httpRequest.getMethod() + " : " + request.getParameter("pageId") + " URI : " + httpRequest.getRequestURI() + " URL : " + ((request.getParameter("pageId") != null) ? (String)pageMap.get(request.getParameter("pageId")) : (String)pageMap.get(httpRequest.getRequestURI())) +" : "+ ipAddress + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()), "FC.java", "FrontController", null, Logger.CRITICAL);
				rd = request.getRequestDispatcher(errorPage);
				rd.forward(request,response);
			}*/
		}
		else if("RG".equals(groupId) && httpRequest.getRequestURI().indexOf("/blog/page/") > -1)
		{
			String BASE_PATH ="/blog/page/";
			Path destPath=Paths.get(BASE_PATH);
			Path path=destPath.resolve(pageMap.get("/blog/page/"));
			
			if(!path.normalize().startsWith(destPath)) {
		        Logger.log("Access Error:inside /blog/page/ URI : " + httpRequest.getRequestURI() + " : "+ ipAddress + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()), "FC.java", "FrontController", null, Logger.INFO, groupId);
			}
			else {
				Logger.log("inside /blog/page/ URI : " + httpRequest.getRequestURI() + " : "+ ipAddress + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()), "FC.java", "FrontController", null, Logger.INFO, groupId);
				request.setAttribute("pageId", httpRequest.getRequestURI().substring( httpRequest.getRequestURI().indexOf("/blog/page/") + 11 , httpRequest.getRequestURI().length()));
				
				rd = request.getRequestDispatcher(path.toString());
				rd.forward(request,response);
			}
		}
		else if("RG".equals(groupId) && ((httpRequest.getRequestURI().indexOf("/blog/") + 5 == (httpRequest.getRequestURI().lastIndexOf("/"))) && (httpRequest.getRequestURI().substring(httpRequest.getRequestURI().length()-4).indexOf(".") < 0)))
		{			
			String BASE_PATH ="/blog/";
			Path destPath=Paths.get(BASE_PATH);
			Path path=destPath.resolve(pageMap.get("/blog/"));
			
			if(!path.normalize().startsWith(destPath)) {
		        Logger.log("Access Error:inside /blog/ URI : " + httpRequest.getRequestURI() + " : "+ ipAddress + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()), "FC.java", "FrontController", null, Logger.INFO, groupId);
			}
			else {
				Logger.log("inside /blog/ URI : " + httpRequest.getRequestURI() + " : "+ ipAddress + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()), "FC.java", "FrontController", null, Logger.INFO, groupId);
				request.setAttribute("blogName", httpRequest.getRequestURI().substring( httpRequest.getRequestURI().indexOf("/blog/") + 6 , httpRequest.getRequestURI().length()));
				rd = request.getRequestDispatcher(path.toString());
				rd.forward(request,response);
			}
		}
		else if(request.getParameter("pageId") != null && !request.getParameter("pageId").equals("") && pageMap.get(request.getParameter("pageId")) != null)
		{
			String BASE_PATH ="/";
			Path destPath=Paths.get(BASE_PATH);
			Path path=destPath.resolve(pageMap.get(request.getParameter("pageId")));
			
			if(!path.normalize().startsWith(destPath)) {
		        Logger.log("Access Error:inside "+(String)pageMap.get(request.getParameter("pageId"))+" URI : " + httpRequest.getRequestURI() + " : "+ ipAddress + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()), "FC.java", "FrontController", null, Logger.INFO, groupId);
			}
			else {
				rd = request.getRequestDispatcher(path.toString());
				rd.forward(request,response);
			}
		}
		else if(pageMap.get(httpRequest.getRequestURI()) != null)
		{
			String BASE_PATH ="/";
			Path destPath=Paths.get(BASE_PATH);
			Path path=destPath.resolve(pageMap.get(httpRequest.getRequestURI()));
			
			if(!path.normalize().startsWith(destPath)) {
		        Logger.log("Access Error:inside "+(String)pageMap.get(httpRequest.getRequestURI())+" URI : " + httpRequest.getRequestURI() + " : "+ ipAddress + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()), "FC.java", "FrontController", null, Logger.INFO, groupId);
			}
			else {
				rd = request.getRequestDispatcher(path.toString());
				rd.forward(request,response);
			}
		}
		else
		{
			if("HDFC".equals(groupId) || "AU".equals(groupId) || "IAU".equals(groupId) || "OEQ".equals(groupId)) //updated for weblogic
			{
				//Logger.log("::Inside else : " + httpRequest.getRequestURI()+" pageMap : "+(String)pageMap.get(httpRequest.getRequestURI())+":", "FC.java", "FrontController", null, Logger.INFO);
				filterchain.doFilter(request, response);
				
				// setting Cookies with SameSite=Strict & Domain value 
				// addSameSiteAttribute(httpRequest, httpResponse);
			} 
			else if("SCB".equals(groupId))
			{
				if(httpRequest.getRequestURI().contains("/secure/itt"))
				{
					String p = httpRequest.getRequestURI();
					p = p.replaceAll("/secure/itt","");
					
					Logger.log("inside SC : " + httpRequest.getRequestURI() + " : "+ p, "FC.java", "FrontController", null, Logger.INFO);

					rd = request.getRequestDispatcher((String)pageMap.get(p) ==null ? p : (String)pageMap.get(p));
					rd.forward(request,response);	
				}
				else
				{
					String BASE_PATH ="/";
					Path destPath=Paths.get(BASE_PATH);
					Path path=destPath.resolve(httpRequest.getRequestURI());
					
					if(!path.normalize().startsWith(destPath)) {
				        Logger.log("Access Error:inside "+httpRequest.getRequestURI()+" URI : " + httpRequest.getRequestURI() + " : "+ ipAddress + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()), "FC.java", "FrontController", null, Logger.INFO, groupId);
					}
					else {
						rd = request.getRequestDispatcher(path.toString());
						rd.forward(request,response);
					}
				}
			}
			else {
				if(httpRequest.getRequestURI().indexOf("/mailer/images/") > -1)
					Logger.log("URI : " + httpRequest.getRequestURI() + " : " + ipAddress + " : " + (httpRequest.getQueryString() == null ? "" : httpRequest.getQueryString()) + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()), "FC.java", "MailerCount", null, Logger.INFO);
				
				String BASE_PATH ="/";
				Path destPath=Paths.get(BASE_PATH);
				Path path=destPath.resolve(httpRequest.getRequestURI());
				
				if(!path.normalize().startsWith(destPath)) {
			        Logger.log("Access Error:inside "+httpRequest.getRequestURI()+" URI : " + httpRequest.getRequestURI() + " : "+ ipAddress + " : " + (httpRequest.getRequestedSessionId() == null ? "" : httpRequest.getRequestedSessionId()), "FC.java", "FrontController", null, Logger.INFO, groupId);
				}
				else {
					rd = request.getRequestDispatcher(path.toString());
					rd.forward(request,response);
				}
			}		
		}
	}
	
	public String getIpAddr(HttpServletRequest request) {  
		
	   String ip = request.getHeader("x-forwarded-for");      
	   if(ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {      
	       ip = request.getHeader("Proxy-Client-IP");      
	   }      
	   if(ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {      
	       ip = request.getHeader("WL-Proxy-Client-IP");      
	   }      
	   if(ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {      
	       ip = request.getRemoteAddr();      
	   }   
	   
	   ip = (ip == null ? "" : ip); 
		   
	   return ip;      
	} 

	@Override
	public void init(FilterConfig arg0) throws ServletException {
		
		System.out.println("Front Controller init");        
        
		//For Loading GroupID's
		filterConfig = arg0;
        System.out.println("Before loadGroupIds() in init method");
        loadGroupIds();		

		//Load mapping.xml
		ArrayList groupIds = (ArrayList)filterConfig.getServletContext().getAttribute("groupIds");

		if(groupIds != null && groupIds.size() > 0)
		{
			for(int iLoop =0; iLoop < groupIds.size(); iLoop++)
			{	
				HashMap<String,String>pageMap = new HashMap<String, String>();
				
				File file=new File(Constants.configFilePath + groupIds.get(iLoop) + "_mapping.xml");

				if(file.exists())
				{
					DocumentBuilderFactory factory = RGUtil.getDocumentBuilderFactory();

					try
					{
						DocumentBuilder builder = factory.newDocumentBuilder();
						Document document=builder.parse(file);
						Element documentElement=document.getDocumentElement();
						NodeList sList=documentElement.getElementsByTagName("rule");
						if (sList != null && sList.getLength() > 0)
						{
							for (int i = 0; i < sList.getLength(); i++)
							{
								Node node = sList.item(i);
								if(node.getNodeType()==Node.ELEMENT_NODE)
								{
									Element e = (Element) node;

									NodeList nodeList = e.getElementsByTagName("from");

									String from = nodeList.item(0).getChildNodes().item(0)
													.getNodeValue();


									nodeList = e.getElementsByTagName("to");
									String to = nodeList.item(0).getChildNodes().item(0)
													.getNodeValue();


									//nodeList = e.getElementsByTagName("secure");
									//to = to+","+ nodeList.item(0).getChildNodes().item(0)
									//                .getNodeValue();
									pageMap.put(from, to);
								}
							}
						}
						
						System.out.println("\npageMap for groupId : " + groupIds.get(iLoop)); // + "\n" + pageMap);
					} catch(Exception e){
						System.out.println("Error occured in Front Controller init for groupId : " + groupIds.get(iLoop));
					}
				}
				else
				{
					System.out.println("Error occured in Front Controller init. File not exists for groupId : " + groupIds.get(iLoop));
				}

				groupPageMap.put((String) groupIds.get(iLoop),pageMap);
			}
		}

		
		System.out.println("\n\n************ SERVER STARTED SUCCESSFULL ************\n\n");
		//Load mapping.xml
	}
	
	
	public static void loadGroupIds()
	{
		ArrayList groupIds = new ArrayList();
		
		try
		{
			
			disableOptionMethod =  EnvProperties.getPropertyValue("DISABLE_OPTION_METHOD");
			//GroupController gc = new GroupController();
			//groupIds = gc.LoadGroupIdOnStartUp("RG");
			String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
			
			if(!activeGroupIds.equals(""))
			{
				String [] activeGroupIdsArr = activeGroupIds.split(",");
				for(int i=1 ; i < activeGroupIdsArr.length; i++)
				{
					groupIds.add((String)activeGroupIdsArr[i]);
				}
				
				System.out.println("loadGroupIds() ************ SUCCESSFULL ************ groupIds :"+groupIds);
			}
			else
				System.out.println("loadGroupIds() ************ FAIL	FAIL	FAIL	FAIL	FAIL ************ activeGroupIds :"+activeGroupIds);
			
		} catch (Throwable t) {
			System.out.println("Error occured in Front Controller loadGroupIds() ************ Server Start : FAIL	FAIL	FAIL	FAIL	FAIL	FAIL	FAIL	FAIL	FAIL	FAIL ************");
			Logger.log("Error loadGroupIds : "  , "FC.java", "FrontController", t, Logger.CRITICAL);
		}
		
		filterConfig.getServletContext().setAttribute("groupIds",groupIds);
	}
	
	private void addSameSiteAttribute(HttpServletRequest request, HttpServletResponse response) {
		try {
			String domain = "";
			String domainName = request.getServerName().replaceAll(".*\\.(?=.*\\.)", "");
			if (domainName != null && !domainName.isEmpty() && !"localhost".equals(domainName)) {
				domain = "; Domain=" + domainName;
			}

			Collection<String> headers = (Collection<String>) ((HttpServletRequest) response).getHeaders("Set-Cookie");
			boolean firstHeader = true;
			for (String header : headers) {
				if (firstHeader) {
					response.setHeader("Set-Cookie", String.format("%s; %s", header, "SameSite=Strict" + domain));
					firstHeader = false;
					continue;
				}
				response.addHeader("Set-Cookie", String.format("%s; %s", header, "SameSite=Strict" + domain));
			}
		} catch (Exception e) {
			Logger.log("Error addSameSiteAttribute : ", "FC.java", "FrontController", e, Logger.CRITICAL);
		}
	}
	
}
	