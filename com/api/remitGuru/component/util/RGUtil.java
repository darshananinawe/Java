package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.RSAPublicKeySpec;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Formatter;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;
import java.util.zip.Adler32;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import javax.servlet.http.HttpServletRequest;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.json.JSONArray;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.SiteValidations;
import com.api.remitGuru.web.controller.CountryController;

public class RGUtil {
	
	SQLRepository repository;
	static final long ONE_MINUTE_IN_MILLIS = 60000;
	
	public RGUtil(){

		repository = new SQLRepository();
	}
	
	/**********************************************************************************
	*  Method Description:	This method is used to check the IP Details.
	*  Method List:
	*  List of JSPs associated with this class:	
	*  Updated Date:	18-May-2012
	*  Version:	1.00
	*  Author	:	
	***********************************************************************************/	
	public ArrayList getIPCountryStateCityZipData(ArrayList ipData) {

		ArrayList result 			 = new ArrayList();	
		RGUserController rgUserCntrl = new RGUserController();	
		try
		{			
			result = rgUserCntrl.getIPCountryStateCityZipData(ipData);					
		}
		catch(Throwable t)
		{
			Logger.log("Error in getIPCountryStateCityZipData for ipData : " + ipData, "RGUtil.java", "RGUtil", t, Logger.CRITICAL, (String)ipData.get(1));
		}
		finally
		{
			rgUserCntrl = null;
		}
		
		return result;
	}
	
	
	public static String getIPAddressFromHTTPRequest(HttpServletRequest request)
	{
		String ip = request.getHeader("x-forwarded-for") == null ? "" : request.getHeader("x-forwarded-for");  
	
		if(ip != null && !"".equals(ip))
		{
			ip = ip.split(",")[0];
		}
		else
		{
			ip = request.getRemoteAddr() == null ? "" : request.getRemoteAddr();
		}
		
		if(ip == null || "".equals(ip))
			ip = "127.0.0.1";
		
		return ip;
	}
	
	public static String getGeneratedLoginId(String firstName,String dob,String groupId)
	{
		dob = (dob.replaceAll("-", "")).substring(4);
		String generatedLoginId = firstName + "_"+dob;
		
		RGUserController rgUserCntrl = new RGUserController();
		ArrayList resultData =new ArrayList<>();
		try
		{
			resultData  = rgUserCntrl.getLoginDetails(groupId, generatedLoginId);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getLoginDetails()  ", "RGUtil.java","RGUtil", t, Logger.CRITICAL, groupId);
		}

		if (resultData != null && resultData.size() > 0)
		{
			generatedLoginId = generatedLoginId +"_"+(new RGUtil().generateOtp(3));
		}

		return generatedLoginId;
	}
	
	public ArrayList checkForIPMismatch(ArrayList ipData)
	{
		ArrayList ipResult = new ArrayList();
		RGUserController rgUserCntrl = new RGUserController();
		
		try
		{
			ipResult = rgUserCntrl.checkForIPMismatch(ipData);		
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkForIPMismatch for ipData : " +ipData, "RGUtil.java", "RGUtil", t, Logger.CRITICAL, (String)ipData.get(0));
		}
		finally
		{
			rgUserCntrl = null;
		}
		
		return ipResult;
	}
	
	public boolean isGroupExists(String groupId)
	{
		RGUserController rgUserCntrl = new RGUserController();
		boolean isGroupIdProper = false;
		
		try
		{
			isGroupIdProper = rgUserCntrl.isGroupExists(groupId);
		}
		catch(Throwable t)
		{
			isGroupIdProper	= false;
		}
		
		return isGroupIdProper;
	}
	
	public int  checkValidDomain(String userEmailId,String groupId)
	{
		String hostName="",Ip="",hostname="";
		try
		{
			String[] emailId= userEmailId.split("@");
			hostName= emailId[1];
			InetAddress addr = InetAddress.getByName(hostName);// Gets the fully qualified domain name for this IP address.
			Ip = addr.getHostAddress();
			hostname = addr.getHostName();
		}
		catch (Exception e)
		{
			try
			{
				InetAddress addr1 = InetAddress.getByName("www."+hostName);
				Ip = addr1.getHostAddress();
				hostname = addr1.getHostName();
			}
			catch(Exception ie)
			{
				try 
				{				
					Hashtable env = new Hashtable();
					env.put("java.naming.factory.initial","com.sun.jndi.dns.DnsContextFactory");
				    DirContext ictx = new InitialDirContext( env );
				    Attributes attrs = ictx.getAttributes( hostName, new String[] { "MX" });
				    Attribute attr = attrs.get( "MX" );
				    if( attr == null ) return( 0 );
				    return( attr.size() );
				}
				catch(Exception m)
				{
					Logger.log("invalid Domain : " + userEmailId, "RGUtil.java", "RGUtil", m, Logger.CRITICAL, groupId);
					return -1;
				}
			}		
		}	
		finally
		{
			hostName = null;
			Ip = null;
			hostname = null;
		}
		return 1;
	}
	
	public String calculateTimeZone(String sourceDate, String dateFormat, String fromTimeZone, String timeZone,String groupId)
	{
		DateFormat formatter = new SimpleDateFormat(dateFormat);
		Calendar cal = Calendar.getInstance();
		Date date;

		try 
		{
			date = formatter.parse(sourceDate);
			cal.setTime(date);	
			
			fromTimeZone = fromTimeZone.replaceAll("\\+","");
			
			if(fromTimeZone.indexOf("-") > -1)
			{
				fromTimeZone = fromTimeZone.replaceAll("\\-","");
				cal.add(Calendar.HOUR,Integer.parseInt(""+fromTimeZone.split(":")[0]));
				cal.add(Calendar.MINUTE,Integer.parseInt(""+fromTimeZone.split(":")[1]));
				cal.add(Calendar.SECOND, 00);
				cal.add(Calendar.MILLISECOND, 000);
			}
			else
			{
				cal.add(Calendar.HOUR,Integer.parseInt("-"+fromTimeZone.split(":")[0]));
				cal.add(Calendar.MINUTE,Integer.parseInt("-"+fromTimeZone.split(":")[1]));
				cal.add(Calendar.SECOND, 00);
				cal.add(Calendar.MILLISECOND, 000);
			}
			
			//GMT for India is +05:30
			//cal.add(Calendar.HOUR,Integer.parseInt(("-5")));
			//cal.add(Calendar.MINUTE,Integer.parseInt(("-30")));

			if(null != timeZone && !"".equals(timeZone))
			{	
				timeZone = timeZone.replaceAll("\\+","");
		
				if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
					cal.add(Calendar.HOUR,Integer.parseInt(""+timeZone.split(":")[0]));
					cal.add(Calendar.MINUTE,Integer.parseInt(""+timeZone.split(":")[1]));
				}
			}
			else
			{
				if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
					cal.add(Calendar.HOUR,Integer.parseInt("-"+fromTimeZone.split(":")[0]));
					cal.add(Calendar.MINUTE,Integer.parseInt("-"+fromTimeZone.split(":")[1]));
				}
			}
			cal.add(Calendar.SECOND, 59);
			cal.add(Calendar.MILLISECOND, 999);
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in calculateTimeZone  for : sourceDate : " + sourceDate + " dateFormat : " + dateFormat  + " fromTimeZone : " + fromTimeZone + "  timeZone : " + timeZone + " DATE : " +cal.getTime(), "RGUtil.java", "RGUtil", t, Logger.CRITICAL,groupId);
		}

		return formatter.format(cal.getTime());	
	}
	
	public boolean isDateAfter(String issueDateStr, String expiryDateStr, String format, String groupId) {
	    try {
	        SimpleDateFormat sdf = new SimpleDateFormat(format);
	        Date issueDate = sdf.parse(issueDateStr);
	        Date expiryDate = sdf.parse(expiryDateStr);

	        return expiryDate.after(issueDate); // will check strictly greater
	    } catch (ParseException e) {
	        Logger.log("Error in isDateAfter: issueDate=" + issueDateStr + ", expiryDate=" + expiryDateStr,
	                   "RGUtil.java", "RGUtil", e, Logger.CRITICAL, groupId);
	    }
	    return false;
	}

	
	public boolean compareBetweenDate(String startDate, String endDate, String compareDate, String format,String groupId)
	{		
    	try
    	{
    		SimpleDateFormat sdf = new SimpleDateFormat( format);
        	Date date1 = sdf.parse(startDate);
        	Date date2 = sdf.parse(endDate);
        	Date date3 = sdf.parse(compareDate);
 
        	if((date3.after(date1)|| date3.equals(date1)) && (date3.before(date2)|| date3.equals(date2))){
        		return true;	
        	}
    	}
    	catch(ParseException ex)
    	{
    		Logger.log("Error in compareBetweenDate  for : startDate : " + startDate + " endDate : " + endDate  + " compareDate : " + compareDate + "  format : " + format, "RGUtil.java", "RGUtil", ex, Logger.CRITICAL, groupId);
    	}
		
		return false;
	}
	
	public int calculateDaysDifference(String startDate, String endDate, String format,String groupId)
	{
		int result = -1;
		
		if(!"".equals(startDate) && !"".equals(endDate))
		{
	    	try
	    	{
	    		SimpleDateFormat sdf = new SimpleDateFormat( format);
	        	Date date1 = sdf.parse(startDate);
	        	Date date2 = sdf.parse(endDate);
				
				String diff =""+((date2.getTime() - date1.getTime())/(1000*60*60*24));
				result = Integer.parseInt(diff);
	
	    	}
	    	catch(Exception ex)
	    	{
	    		Logger.log("Error in calculateDaysDifference1  for : startDate : " + startDate + " endDate : " + endDate  + "  format : " + format, "RGUtil.java", "RGUtil", ex, Logger.CRITICAL, groupId);
	    	}
		}
		else
		{
			Logger.log("start or endDate is blank in calculateDaysDifference", "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
		}
		
		return result;
	}
	
	public int calculateTimeDifference(String startDate, String endDate, String format,String groupId)
	{
		
		Logger.log("In calculateTimeDifference  for : startDate : " + startDate + " endDate : " + endDate  + "  format : " + format, "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);

		int result = -1;
		
		if(!"".equals(startDate) && !"".equals(endDate))
		{
	    	try
	    	{
	    		SimpleDateFormat sdf = new SimpleDateFormat( format);
	        	Date date1 = sdf.parse(startDate);
	        	Date date2 = sdf.parse(endDate);
				
				String diff =""+((date2.getTime() - date1.getTime())/(1000));
				result = Integer.parseInt(diff);
	
	    	}
	    	catch(Exception ex)
	    	{
	    		Logger.log("Error in calculateTimeDifference  for : startDate : " + startDate + " endDate : " + endDate  + "  format : " + format, "RGUtil.java", "RGUtil", ex, Logger.CRITICAL, groupId);
	    	}
		}
		else
		{
			Logger.log("start or endDate is blank", "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
		}
		
		return result;
	}
	
	public String getUKTimeZone(String startDate, String endDate, String format,String groupId)
	{
		Logger.log("In getUKTimeZone  for : startDate : " + startDate + " endDate : " + endDate  + "  format : " + format, "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);

		String timeZone = "GMT";
		int result = -1;
		
		if(!"".equals(startDate) && !"".equals(endDate))
		{
	    	try
	    	{
	    		RGUtil rgUtil = new RGUtil();
	    		
	    		result = rgUtil.calculateTimeDifference(startDate, endDate, format, groupId);
	    	}
	    	catch(Exception ex)
	    	{
	    		Logger.log("Error in getUKTimeZone  for : startDate : " + startDate + " endDate : " + endDate  + "  format : " + format, "RGUtil.java", "RGUtil", ex, Logger.CRITICAL, groupId);
	    	}
	    	
	    	int minutes= result/60;
	    	
	    	String minString = ""+minutes;
	    	if(minString.indexOf("-") > -1)
	    	{
	    		minString = minString.substring(1,minString.length());
	    		
	    		minutes = Integer.parseInt(minString);
	    	}
	    	
	    	
	    	if(265 <= minutes &&  275 >= minutes)
	    	{
	    		timeZone = "BST";
	    	}
	    	else
	    	{
	    		timeZone = "GMT";
	    	}
		}
		else
		{
			Logger.log("start or endDate is blank", "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
		}
	
		return timeZone;
	}
	
	public String[] splitInParts(String s, int partLength)
	{
	    int len = s.length();

	    // Number of parts
	    int nparts = (len + partLength - 1) / partLength;
	    String parts[] = new String[nparts];

	    // Break into parts
	    int offset= 0;
	    int i = 0;
	    while (i < nparts)
	    {
	        parts[i] = s.substring(offset, Math.min(offset + partLength, len));
	        offset += partLength;
	        i++;
	    }   
	    
	    return parts;
	}

	public static String checkMaxLength(String data, int len)
	{
		return data.length() > len ? data.substring(0,len) : data;
	}
	
	public String[] postURL(String postURL, String URLString,String groupId)
	{	
		String responseStrArray[] = new String[3];
		int responseCode  = 0;
		String responseMsg = "";
		String responseStr = "";

		try
		{
			Logger.log("postURL : " + postURL + " URLString : " + URLString, "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
			
//			System.setProperty("java.protocol.handler.pkgs", "com.sun.net.ssl.internal.www.protocol");
//			Security.addProvider(new com.sun.net.ssl.internal.ssl.Provider());

			DataOutputStream printout = null;
			BufferedReader	input = null;
			URL url = new URL(postURL);		
			
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			//conn.setRequestMethod("GET"); //GET is set by default, but using this method we can change it to POST.

			//Sets the value of the doInput field for this URLConnection to the specified value. 
			conn.setDoInput(true);
			
			// Sets the value of the doOutput field for this URLConnection to the specified value. Invoking the method setDoOutput(true) on the URLConnection, will always use the POST method.
			conn.setDoOutput(true);
			
			// No caching. Sets the value of the useCaches field of this URLConnection to the specified value.
			conn.setUseCaches(false);
			// Specify the content type. Sets the general request property
			conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
			
			// Send POST output.
			printout = new DataOutputStream(conn.getOutputStream());
			String content = URLString;
			printout.writeBytes(content);
			printout.flush();
			printout.close();

			//Get response data.
			input = new BufferedReader(new InputStreamReader(conn.getInputStream()));
			responseStr = input.readLine();

			Logger.log("postURL responseStr : " + responseStr, "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
			
			conn.connect();
			responseCode = conn.getResponseCode();
			responseMsg = conn.getResponseMessage();

			responseStrArray[0] = responseCode + "";
			responseStrArray[1] = responseMsg;
			responseStrArray[2] = responseStr;

			Logger.log("postURL " + responseStrArray[0]+"\t"+responseStrArray[1]+"\t"+responseStrArray[2], "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in postURL." , "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);			
		}
		return responseStrArray;
	}
	
	public int pageFlowTracker(String url,String uri,String sessionId,String previousPgUrl,String QString,String ipAddress, String groupId)
	{
		RGUserController rgUserCntrl = new RGUserController();
		int result = -1;
		
		try
		{
			result = rgUserCntrl.pageFlowTracker(url,uri,sessionId,previousPgUrl,QString,ipAddress, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in pageFlowTracker. url :" + url + " uri :" + uri + " sessionId :"  + sessionId +  " previousPgUrl :" + previousPgUrl + " QString :" + QString + " ipAddress :"  + ipAddress, "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);	
		}
		finally
		{
			rgUserCntrl = null;
		}
		
		return result;
	}
	
	public int pageFlowTracker(ArrayList pageInfo)
	{
		RGUserController rgUserCntrl = new RGUserController();
		int result = -1;
		
		try
		{
			result = rgUserCntrl.pageFlowTracker(pageInfo);
		}
		catch(Throwable t)
		{
			Logger.log("Error in pageFlowTracker :", "RGUtil.java", "RGUtil", t, Logger.CRITICAL, (String)pageInfo.get(28));	
		}
		finally
		{
			rgUserCntrl = null;
		}
		
		return result;		
	}

	public int pageFlowTrackerSecure(ArrayList pageInfo)
	{
		RGUserController rgUserCntrl = new RGUserController();
		int result = -1;
		
		try
		{
			result = rgUserCntrl.pageFlowTrackerSecure(pageInfo);
		}
		catch(Throwable t)
		{
			Logger.log("Error in pageFlowTrackerSecure :", "RGUtil.java", "RGUtil", t, Logger.CRITICAL, (String)pageInfo.get(9));	
		}
		finally
		{
			rgUserCntrl = null;
		}
		
		return result;		
	}
	
	public ArrayList getPageFlowData(String sessionId, String isSecure, String groupId)
	{
		RGUserController rgUserCntrl = new RGUserController();
		ArrayList pfResult = new ArrayList();
		
		try
		{
			pfResult = rgUserCntrl.getPageFlowData(sessionId, isSecure, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPageFlowData :", "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);	
		}
		finally
		{
			rgUserCntrl = null;
		}
		
		return pfResult;		
	}

	public int pageFlowTrackerUpdate(String sessionId,String bannerId,String pageId, String groupId)
	{
		RGUserController rgUserCntrl = new RGUserController();
		int result = -1;
		
		try
		{
			result = rgUserCntrl.updatePageFlowTracker( sessionId, bannerId, pageId, groupId) ;
		}
		catch(Throwable t)
		{
			Logger.log("Error in pageFlowTrackerUpdate. sessionId :"  + sessionId , "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);	
		}
		finally
		{
			rgUserCntrl = null;
		}
		
		return result;
	}

	public String calcChecksum(String checksumString) throws Exception 	
	{	
		Adler32 adl = new Adler32();                 
		adl.update(checksumString.getBytes());		

		String newChecksum = String.valueOf(adl.getValue());

		return newChecksum;
	}

//	public String encryptRes(String checksumString, String WorkingKey, String decRequest,String groupId)
//	{
//		String checkSum = "";
//		try
//		{
//			checkSum = calcChecksum(checksumString + "|" + WorkingKey);
//		}
//		catch(Exception e)
//		{
//			Logger.log("error in calling calcChecksum ", "RGUtil.java", "RGUtil", e, Logger.CRITICAL, groupId);
//		}
//
//		decRequest += checkSum;
//		
//		Logger.log("URL to be Encrypted: "+decRequest, "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
//
//		AesCryptUtil aesUtil=new AesCryptUtil(WorkingKey);
//		String enRequest=aesUtil.encrypt(decRequest);
//
//		Logger.log("Encrypted URL: "+enRequest, "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
//
//		return enRequest;
//	}
	
	public boolean weekEndCheck(String countryCode, boolean includeSunday, boolean includeSaturday, String groupId)
	{
		boolean weekEnd = false;
		
		try 
		{
			if(!"IN".equals(countryCode))
			{
				ArrayList<Object> params = new ArrayList<Object>();
				ArrayList<Integer> paramTypes = new ArrayList<Integer>();
				StringBuffer query = new StringBuffer();
				ArrayList result = new ArrayList();
	
				query.append(" SELECT					");
				
				if("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
					query.append("		DATENAME(weekday, GETDATE()  AT TIME ZONE 'India Standard Time'  AT TIME ZONE b.timeZone_tz)	");
				} else {
					//query.append("		DATENAME(weekday, "+ SQLRepository.getCurrentDatetime(groupId) +" b.timeZone_tz)	");
					query.append("		to_char(localtimestamp AT TIME ZONE b.timeZone_tz, 'Day') 	");	
				}

				query.append(" FROM						");
				query.append(" 		Country b 			");
				query.append(" WHERE					");
				query.append("		b.countryCode	= ?	");
				
				params.add(countryCode);//countryCode
				paramTypes.add(0);
				
				try 
				{
					result = repository.getRepositoryItems(query, params, paramTypes, groupId);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in weekEndCheck", "RGUtil.java","RGUtil", t, Logger.CRITICAL);
				}
				
				if(result != null && result.size() > 0)
				{
					String [] temp	= (String [])result.get(0);
					
					if("Saturday".equals(temp[0]) && includeSaturday)
						weekEnd = true;	
					
					if("Sunday".equals(temp[0]) && includeSunday)
						weekEnd = true;	
				}
			}
			else
			{
				try 
				{
					int today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
			
					if (Calendar.SATURDAY == today && includeSaturday)
						weekEnd = true;	
						
					if (Calendar.SUNDAY == today && includeSunday)
						weekEnd = true;	
				}
				catch (Exception e) 
				{
					Logger.log("Error in Calendar.weekEndCheck.RGUtil", "RGUtil.java","RGUtil", e, Logger.CRITICAL);
				}
			}
		}
		catch (Exception e) 
		{
			Logger.log("Error in weekEndCheck.RGUtil", "RGUtil.java","RGUtil", e, Logger.CRITICAL);
		}
	
		return weekEnd;
	}
	
	public boolean holidayCheck(String countryCode, boolean includeSunday, boolean includeSaturday, String groupId)
	{
		SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
		String todaysDate = "";
		boolean holiday = false;
		
		try 
		{
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer query = new StringBuffer();
			ArrayList result = new ArrayList();
			int today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
			
			Date d = sdf2.parse(sdf2.format(new Date()));
			todaysDate = sdf2.format(d);

			query.append(" SELECT					");
			query.append("		a.holidayDate,		");
			
			
			if("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
				query.append("		DATENAME(weekday, GETDATE()  AT TIME ZONE 'India Standard Time'  AT TIME ZONE b.timeZone_tz)	");
			} else {
				//query.append("		DATENAME(weekday, "+ SQLRepository.getCurrentDatetime(groupId) +" b.timeZone_tz)	");	
				query.append("		to_char(localtimestamp AT TIME ZONE b.timeZone_tz, 'Day') 	");	
			}
			
			query.append(" FROM						");
			query.append(" 		Country b	 LEFT JOIN (select countrycode, holidayDate from Holiday   ) a ");
			query.append(" 		ON a.countryCode = b.countryCode	");
			
			if("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
				query.append("		AND 	a.holidayDate	= CONVERT(varchar, GETDATE()  AT TIME ZONE 'India Standard Time'  AT TIME ZONE b.timeZone_tz, 23) ");
			} else {
				//query.append("		AND 	a.holidayDate	= CONVERT(varchar, "+ SQLRepository.getCurrentDatetime(groupId) +" b.timeZone_tz, 23) ");	
				query.append("	AND   to_char(a.holidayDate, 'YYYY-MM-DD') = to_char(localtimestamp AT TIME ZONE b.timeZone_tz, 'YYYY-MM-DD') ");
			}
			
			
			query.append(" WHERE					");
			query.append("		b.countryCode	= ?	");
			
			params.add(countryCode);//countryCode
			paramTypes.add(0);
			//params.add(todaysDate);//groupId
			//paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in holidayCheck", "RGUtil.java","RGUtil", t, Logger.CRITICAL);
			}
			
			if(result != null && result.size() > 0)
			{
				String [] temp	= (String [])result.get(0);
				
				if(temp[0] != null && !"".equals(temp[0]))
					holiday = true;
				
				if("Saturday".equals(temp[1]) && includeSaturday)
					holiday = true;	
				
				if("Sunday".equals(temp[1]) && includeSunday)
					holiday = true;	
			}
		} 
		catch (Exception e) 
		{
			Logger.log("Error in holidayCheck.RGUtil", "RGUtil.java","RGUtil", e, Logger.CRITICAL);
		}
		
		return holiday;
	}

	public String calculateProcessingDate(String date, int n, boolean includeSunday, boolean includeSaturday, ArrayList holidays,String groupId)
	{
		DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
		Calendar cal=Calendar.getInstance();
		try
		{
			cal.setTime(df.parse(date));

			if(n > 0)
			{
				l1: while(n > 0)
				{
					cal.add(Calendar.DATE, 1);
		
					String actualDate = df.format(cal.getTime());
					if(holidays != null && holidays.size() > 0)
					{
						for(int k=0; k<holidays.size(); k++)
						{
							if(!(n > 1 && ((String[])holidays.get(k))[1].equals("IN"))) //only 4th day holiday in INDIA will be considered in processing.
							{
								if(actualDate.equals(((String[])holidays.get(k))[0]))
								{
									continue l1;
								}
							}
						}
					}
		
					if(includeSunday && !includeSaturday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY)
						n--;
					}
					else if(includeSaturday && !includeSunday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n--;
					}
					else if(includeSaturday && includeSunday)
					{
						n--;
					}
					else
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY && cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n--;
					}
				}
			}
			else if(n < 0)
			{			
				l1: while(n < 0)
				{
					cal.add(Calendar.DATE, -1);
		
					String actualDate = df.format(cal.getTime());
					if(holidays != null && holidays.size() > 0)
					{
						for(int k=0; k<holidays.size(); k++)
						{
							//if(!(n < 1 && ((String[])holidays.get(k))[1].equals("IN"))) //only 4th day holiday in INDIA will be considered in processing.
							//{
								if(actualDate.equals(((String[])holidays.get(k))[0]))
								{
									continue l1;
								}
							//}
						}
					}
		
					if(includeSunday && !includeSaturday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY)
						n++;
					}
					else if(includeSaturday && !includeSunday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n++;
					}
					else if(includeSaturday && includeSunday)
					{
						n++;
					}
					else
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY && cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n++;
					}
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calculateProcessingDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);
		}

		return df.format(cal.getTime());
	}
	
	public String calculateProcessingDate(String date, int n, int h, boolean includeSunday, boolean includeSaturday, ArrayList holidays,String groupId)
	{
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm a");
		String actualDate ="";

		Calendar cal=Calendar.getInstance();
		try
		{
			cal.setTime(sdf.parse(date));
			if(n > 0)
			{
				l1: while(n > 0)
				{
					cal.add(Calendar.DATE, 1);
		
					actualDate = sdf.format(cal.getTime());
					actualDate = actualDate.split(" ")[0];
					Logger.log(" actualDate : "+actualDate, "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
					if(holidays != null && holidays.size() > 0)
					{
						for(int k=0; k<holidays.size(); k++)
						{
							if(!(n > 1 && ((String[])holidays.get(k))[1].equals("IN"))) //only 4th day holiday in INDIA will be considered in processing.
							{
								if(actualDate.equals(((String[])holidays.get(k))[0]))
								{
									continue l1;
								}
							}
						}
					}
		
					if(includeSunday && !includeSaturday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY)
						n--;
					}
					else if(includeSaturday && !includeSunday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n--;
					}
					else if(includeSaturday && includeSunday)
					{
						n--;
					}
					else
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY && cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n--;
					}
				}
			}
			else if(n < 0)
			{			
				l1: while(n < 0)
				{
					cal.add(Calendar.DATE, -1);
		
					actualDate = sdf.format(cal.getTime());
					actualDate = actualDate.split(" ")[0];
					Logger.log(" actualDate : "+actualDate, "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
					if(holidays != null && holidays.size() > 0)
					{
						for(int k=0; k<holidays.size(); k++)
						{
							//if(!(n < 1 && ((String[])holidays.get(k))[1].equals("IN"))) //only 4th day holiday in INDIA will be considered in processing.
							//{
								if(actualDate.equals(((String[])holidays.get(k))[0]))
								{
									continue l1;
								}
							//}
						}
					}
		
					if(includeSunday && !includeSaturday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY)
						n++;
					}
					else if(includeSaturday && !includeSunday)
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n++;
					}
					else if(includeSaturday && includeSunday)
					{
						n++;
					}
					else
					{
						if(cal.get(Calendar.DAY_OF_WEEK) != Calendar.SATURDAY && cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)
						n++;
					}
				}
			}
			
			cal.add(Calendar.HOUR,h);
		}
		catch(Throwable t)
		{
			Logger.log("Error in calculateProcessingDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);
		}
		return sdf.format(cal.getTime());
	}
	
	public String getUserIdFromRGTN(String rgtn, String countryCode)
	{
		return rgtn.substring(0, 10);
	}
	
	public String getSrNoFromRGTN(String rgtn, String countryCode)
	{
		return rgtn.substring(10, 14);
	}
	
	public boolean validateUserId(String userId,String groupId)
	{
		if(userId.length() == 10)
		{
			try
			{
				long u = Long.parseLong(userId);
			}
			catch(Throwable t)
			{
				Logger.log("UserId is not numeric", "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);
				return false;
			}
			
			// select query Sender
			return true;
		}
		else
		{
			return false;
		}
	}
	
	public String convertRupeesToWordsConst(int n, String ch)
	{
		String str = "";
		try
		{
			String one[] = {" "," One"," Two"," Three"," Four"," Five"," Six"," Seven"," Eight"," Nine"," Ten"," Eleven"," Twelve"," Thirteen"," Fourteen","Fifteen"," Sixteen"," Seventeen"," Eighteen"," Nineteen"};
			String ten[] = {" "," "," Twenty"," Thirty"," Forty"," Fifty"," Sixty"," Seventy"," Eighty"," Ninety"};
			
	
			if(n>19)
				str += ten[n/10]+one[n%10];
			else
				str += one[n];

		}
		catch(Throwable e)
		{			
			Logger.log("Error : convertRupeesToWordsConst int n : " + n + " ch : " + ch, "RGUtil.java", "RGUtil", e, Logger.CRITICAL);
		}
		
		if(n>0)
			return str + ch + (ch.equals(" Hundred") ? " and" : "");
		else
			return "";
	}

	public String convertRupeesToWordsConst(long n, String ch)
	{
		String str = "";
		try
		{
			String one[] = {" "," One"," Two"," Three"," Four"," Five"," Six"," Seven"," Eight"," Nine"," Ten"," Eleven"," Twelve"," Thirteen"," Fourteen","Fifteen"," Sixteen"," Seventeen"," Eighteen"," Nineteen"};
			String ten[] = {" "," "," Twenty"," Thirty"," Forty"," Fifty"," Sixty"," Seventy"," Eighty"," Ninety"};
			
	
			if(n>19)
				str += ten[(int) (n/10)]+one[(int)n%10];
			else
				str += one[(int)n];

		}
		catch(Throwable e)
		{			
			Logger.log("Error : convertRupeesToWordsConst long n : " + n + " ch : " + ch, "RGUtil.java", "RGUtil", e, Logger.CRITICAL);
		}
		
		if(n>0)
			return str + ch + (ch.equals(" Hundred") ? " and" : "");
		else
			return "";
	}
	
	public String convertRupeesToWords(int n)
	{
		return (convertRupeesToWordsConst((n/1000000000)," Hundred")+" "+convertRupeesToWordsConst((n/10000000)%100," Crore")+" "+convertRupeesToWordsConst(((n/100000)%100)," Lakh")+" "+convertRupeesToWordsConst(((n/1000)%100)," Thousand")+" "+convertRupeesToWordsConst(((n/100)%10)," Hundred")+" "+convertRupeesToWordsConst((n%100)," ").trim());
	}
	
	public String convertRupeesToWords(String value)
	{
		Long n = Long.parseLong(value);
		
		return (convertRupeesToWordsConst((n/1000000000)," Hundred")+" "+convertRupeesToWordsConst((n/10000000)%100," Crore")+" "+convertRupeesToWordsConst(((n/100000)%100)," Lakh")+" "+convertRupeesToWordsConst(((n/1000)%100)," Thousand")+" "+convertRupeesToWordsConst(((n/100)%10)," Hundred")+" "+convertRupeesToWordsConst((n%100)," ").trim());
	}
	
	public SQLRepository getRepositoryObject()
	{
		 SQLRepository repository = null;
		
		 try
		 {
			repository = (SQLRepository)getClassInstance("com.api.remitGuru.web.controller.SQLRepositoryController");
			
			Logger.log("WEB SQLRepositoryController Call", "RGUtil.java", "RGUtil", null, Logger.INFO);
		 }
		 catch(Throwable ex)
		 {	
			Logger.log("Error : Failed WEB SQLRepositoryController Call", "RGUtil.java", "RGUtil", ex, Logger.INFO);
			
			try
			{
				repository = (SQLRepository)getClassInstance("com.api.remitGuru.component.util.dao.SQLRepository");
				
				Logger.log("APP SQLRepository Call", "RGUtil.java", "RGUtil", null, Logger.INFO);
			}
			catch(Throwable e)
			{			
				Logger.log("Error : Failed WEB/APP SQLRepository Call ", "RGUtil.java", "RGUtil", e, Logger.CRITICAL);
			}
		 }
		 
		 return repository;
	}
	
	public Object getClassInstance(String strClassPath) throws Throwable
	{
		Object obj = null;
			  
		Class c = Class.forName(strClassPath);			
				
		obj = c.newInstance();
		 
		return obj;
	}
	
	public SQLRepository getLogErrorInDBObject()
	{
		 SQLRepository repository = null;
		
		 try
		 {
			repository = (SQLRepository)getClassInstance("com.api.remitGuru.web.controller.SQLRepositoryController");
			
		 }
		 catch(Throwable ex)
		 {
			 repository = null;
		 }
		 
		 return repository;
	}
	
	public static String getFinancialYear()
	{
		String dateRange = "";

		Calendar todaysDate = Calendar.getInstance();
		int intTxnYear = todaysDate.get(Calendar.YEAR);	
		int month = todaysDate.get(Calendar.MONTH) + 1;

		if((month) > 3)
			dateRange = ("01-04-"+intTxnYear+ "~"+ "31-03-"+(intTxnYear+1));
		else
			dateRange = ("01-04-"+(intTxnYear - 1)+ "~"+ "31-03-"+intTxnYear);

		return dateRange;
	}
	
	public String convertDateFormat(String dateFormat, String groupId)
	{
		String convertedDateFormat = "";
		
		try 
		{			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			{
				String convertedDateFormat1= "", convertedDateFormat2 = "", convertedDateFormat3 = "";
	
				if(dateFormat.split(",")[0].toLowerCase().contains("varchar") == true)
					convertedDateFormat1 = "TO_CHAR";
				else
					convertedDateFormat1 = "TO_DATE";
				
				convertedDateFormat2 = (dateFormat.split(",")[1]).trim().replaceAll("\\+", "||").toLowerCase().replaceAll("getdate\\(\\)","LOCALTIMESTAMP");
	
				if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("105"))
					convertedDateFormat3 = "'DD-MM-YYYY'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("120"))
					convertedDateFormat3 = "'YYYY-MM-DD HH24:MI:SS'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("121"))
					convertedDateFormat3 = "'YYYY-MM-DD HH24:MI:SS:FF'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("5"))
					convertedDateFormat3 = "'DD-MM-YY'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("106"))
					convertedDateFormat3 = "'DD Mon YYYY'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("101"))
					convertedDateFormat3 = "'MM/DD/YYYY'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("100"))
					convertedDateFormat3 = "'Mon DD YYYY HH12:MIAM'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("111"))
					convertedDateFormat3 = "'YYYY/MM/DD'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("104"))
					convertedDateFormat3 = "'YYYY-MM-DD HH24:MI'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("114"))
					convertedDateFormat3 = "'HH24:MI'";
				else
					convertedDateFormat3 = "'DD-MM-YYYY'";	// default
				
				convertedDateFormat = convertedDateFormat1 + "(" + convertedDateFormat2 + ", " + convertedDateFormat3 + ")"; 
						
			}
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			{
				String convertedDateFormat1= "", convertedDateFormat2 = "", convertedDateFormat3 = "";
	
				if(dateFormat.split(",")[0].toLowerCase().contains("varchar") == true)
					convertedDateFormat1 = "TO_CHAR";
				else
					convertedDateFormat1 = "TO_DATE";
				
				convertedDateFormat2 = (dateFormat.split(",")[1]).trim().replaceAll("\\+", "||").toLowerCase().replaceAll("getdate\\(\\)","LOCALTIMESTAMP");
	
				if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("105"))
					convertedDateFormat3 = "'DD-MM-YYYY'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("120"))
					convertedDateFormat3 = "'YYYY-MM-DD HH24:MI:SS'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("121"))
					convertedDateFormat3 = "'YYYY-MM-DD HH24:MI:SS:FF'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("5"))
					convertedDateFormat3 = "'DD-MM-YY'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("106"))
					convertedDateFormat3 = "'DD Mon YYYY'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("101"))
					convertedDateFormat3 = "'MM/DD/YYYY'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("100"))
					convertedDateFormat3 = "'Mon DD YYYY HH12:MIAM'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("111"))
					convertedDateFormat3 = "'YYYY/MM/DD'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("104"))
					convertedDateFormat3 = "'YYYY-MM-DD HH24:MI'";
				else if((dateFormat.split(",")[2].replaceAll("\\)","").trim()).equals("114"))
					convertedDateFormat3 = "'HH24:MI'";
				else
					convertedDateFormat3 = "'DD-MM-YYYY'";	// default
				
				convertedDateFormat = convertedDateFormat1 + "(" + convertedDateFormat2 + ", " + convertedDateFormat3 + ")"; 
						
			}
			else //MSSSQL
				convertedDateFormat = dateFormat;
		}
		catch(Throwable e)
		{
			Logger.log("Error in convertDateFormat dateFormat : " + dateFormat, "RGUtil.java", "ORADate", e, Logger.CRITICAL);
			convertedDateFormat = dateFormat;
		}
		
		Logger.log("convertDateFormat : " + dateFormat + "  to  : " + convertedDateFormat, "RGUtil.java", "ORADate", null, Logger.DEBUG);
		
		return convertedDateFormat;
	}
	
	public static ArrayList<String[]> decryptRowData(ArrayList<String[]> result, int ... index)
	{
		try
		{
			if(null != result && result.size() > 0)
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				for(int i=0; i<result.size(); i++)
				{
					String[] row = result.get(i); 
					for(Integer in : index)
					{
						String encValue = row[in] == null ? "" : row[in];
						String decValue = "";
						try
						{
							//EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
							decValue = encDec.decryptString(encValue.trim());
							//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "RGUtil.java", "RGUtil", null, Logger.INFO);
						}
						catch(Throwable t)
						{
							decValue = encValue;
							Logger.log("Error while decrypting data :"+encValue, "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
						}
						//row[in] = decValue.replaceAll("\\w(?=\\w{4})","*");
						row[in] = decValue;
					}
					result.set(i, row);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in decryptRowData", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		
		return result;
	}
	
	public static ArrayList<String[]> decryptRowData(ArrayList<String[]> result, boolean skipTopRec, boolean skipBottomRec, int ... index)
	{
		try
		{
			if(null != result && result.size() > 0)
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				for(int i=0; i<result.size(); i++)
				{
					if(skipTopRec)
					{
						if(i == 0)
							continue;
					}
					if(skipBottomRec)
					{
						if((i+1) == result.size())
							continue;
					}
					
					String[] row = result.get(i); 
					for(Integer in : index)
					{
						String encValue = row[in] == null ? "" : row[in];
						String decValue = "";
						try
						{
							//EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
							decValue = encDec.decryptString(encValue.trim());
							//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "RGUtil.java", "RGUtil", null, Logger.INFO);
						}
						catch(Throwable t)
						{
							decValue = encValue;
							Logger.log("Error while decrypting data (skip) :"+encValue, "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
						}
						//row[in] = decValue.replaceAll("\\w(?=\\w{4})","*");
						row[in] = decValue;
					}
					result.set(i, row);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in decryptRowData with skip", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		
		return result;
	}
	
	
	public static String decryptRowData(String encryptedString)
	{
		String decryptString = "";
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			decryptString = encDec.decryptString(encryptedString.trim());
		}
		catch(Throwable t)
		{
			decryptString = encryptedString;
			Logger.log("Error while decrypting data :"+encryptedString+":", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		
		return decryptString;
	}
	
	public int getAge(String dob, String dateFormat) throws Throwable
	{
		int age = -1;
		try
		{
			SimpleDateFormat formatter = new SimpleDateFormat(dateFormat);
		    Date date = formatter.parse(dob);
			Instant instant = date.toInstant();
		    ZonedDateTime zone = instant.atZone(ZoneId.systemDefault());
		    LocalDate givenDate = zone.toLocalDate();
			
			//Calculating the difference between given date to current date.
		    Period period = Period.between(givenDate, LocalDate.now());
		    
		    //To get age
		    age = period.getYears();
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAge", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		
		return age;
	}
	
	public int generateOtp(int otpSize)
	{
		int otp = 0;
		
		String number = "1";
		java.security.SecureRandom r = new java.security.SecureRandom();
		
		number = org.apache.commons.lang3.StringUtils.rightPad(number, otpSize, ""+ r.nextInt(9));

		try
		{
			otp = Math.abs(Integer.parseInt(number) + (int) (r.nextInt(999) * Integer.parseInt(number))); 
			
			String strOtp = ""+otp;
			
			if(strOtp.length() > otpSize)
			{
				otp = Integer.parseInt(strOtp.substring(0, otpSize));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in generateOtp", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		
		return otp;
	}
	
	public UserInfo authenticateUser(UserInfo user_info, String groupId, String appId, String ipAddress)
	{
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			appId = encDec.decryptString(appId);
		}
		catch(Throwable t)
		{
			user_info.setIsLoggedIn(false);
			Logger.log("Error in authenticateUser while decrypting appId : "+appId, "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		
		if(null != appId && !"".equals(appId) && appId.contains("~"))
		{
			try
			{
				user_info.setGroupId(appId.split("~",-1)[1]);
				
				user_info.setUserId(appId.split("~",-1)[2]);
				user_info.setLoginId(appId.split("~",-1)[2]);
				
				user_info.setForceChangePassword(Boolean.parseBoolean(appId.split("~",-1)[3]));
				user_info.setLoginulId(appId.split("~",-1)[4]);
				
				user_info.setRoleId(appId.split("~",-1)[5]);
				user_info.setRoleType(appId.split("~",-1)[6]);
				//user_info.setRoleName(appId.split("~",-1)[7]);																

				//user_info.setFirstName(appId.split("~",-1)[8]);
				//user_info.setLastName(appId.split("~",-1)[9]);
				//user_info.setLoginId(appId.split("~",-1)[10]);
				
				//agentModule starts
				user_info.setEntityId(appId.split("~",-1)[7]);
				user_info.setEntityName(appId.split("~",-1)[8]);
				user_info.setBranchId(appId.split("~",-1)[9]);
				user_info.setBranchName(appId.split("~",-1)[10]);
				user_info.setEntityCountryCode(appId.split("~",-1)[11]);
				user_info.setIsEntitySameBank(appId.split("~",-1)[12]);
				
				//agentModule ends
				
				user_info.setAlreadyLoggedIn(appId.split("~",-1)[13]);
				user_info.setTwoFactoForLogin(appId.split("~",-1)[14]);
				
				if(null == user_info.getUserId() || "".equals(user_info.getUserId()) || "null".equalsIgnoreCase(user_info.getUserId()))
					user_info.setIsLoggedIn(false);
				else
					user_info.setIsLoggedIn(true);
				
				user_info.setLanguage("en");
				user_info.setHostAddress(ipAddress == null ? "" : ipAddress);
				
				String ulId = user_info.getLoginulId();
				String grpId = user_info.getGroupId();
				String usrId = user_info.getUserId();
				CurrentThreadRequest.set(attributes -> {
						attributes.put(RequestAttributeTypes.ULID, ulId)
						.put(RequestAttributeTypes.GROUPID,grpId)
						.put(RequestAttributeTypes.USERID,usrId );					
					});
			}
			catch(Throwable t)
			{
				user_info.setIsLoggedIn(false);
				Logger.log("Error while setting data in UserInfo from appId :"+appId+":", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
			}
		}
		else
		{
			user_info.setIsLoggedIn(false);
			Logger.log("Blank or Null appId received :"+appId+":", "RGUtil.java", "RGUtil", null, Logger.INFO);
		}
		return user_info;
	}
	
	public int getAuthentication(UserInfo user_info, String oldAppId)
	{
		int authRes = -1;
		
		try
		{
			String appId = "";
			java.security.SecureRandom r = new java.security.SecureRandom();
			/*appId =""+ r.nextInt()+"raT9"+r.nextInt() +"~" + user_info.getGroupId() + "~" +  user_info.getUserId()  + "~" +  user_info.getForceChangePassword() + "~"
			+ user_info.getLoginulId()   + "~"  + user_info.getRoleId() + "~"  + user_info.getRoleType()  + "~"  + user_info.getRoleName() + "~"  
					+  user_info.getFirstName() + "~"  + user_info.getLastName() + "~"  + user_info.getLoginId()
			+ "~" + user_info.getEntityId() + "~" + user_info.getEntityName() + "~" + user_info.getBranchId() + "~" + user_info.getBranchName() 
			+ "~" + user_info.getEntityCountryCode() + "~" + user_info.getIsEntitySameBank();*/
			
			appId =""+ r.nextInt()+"raT9"+r.nextInt() +"~" + user_info.getGroupId() + "~" +  user_info.getUserId()  
					+ "~" + user_info.getForceChangePassword()
					+ "~" + user_info.getLoginulId()   + "~"  + (user_info.getRoleId() == null ? "" : user_info.getRoleId()) 
					+ "~" + (user_info.getRoleType() == null ? "" : user_info.getRoleType())
					+ "~" + (user_info.getEntityId() == null ? "" : user_info.getEntityId()) + "~" + (user_info.getEntityName() == null ? "" : user_info.getEntityName())
					+ "~" + (user_info.getBranchId() == null ? "" : user_info.getBranchId()) + "~" + (user_info.getBranchName() == null ? "" : user_info.getBranchName()) 
					+ "~" + (user_info.getEntityCountryCode() == null ? "" : user_info.getEntityCountryCode()) 
					+ "~" + (user_info.getIsEntitySameBank() == null ? "" : user_info.getIsEntitySameBank())  
					+ "~" + user_info.getAlreadyloggedInFlag()
					+ "~" + (user_info.getTwoFactoForLogin() == null ? "" : user_info.getTwoFactoForLogin())
					+ "~1";
			
			
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			appId = encDec.encryptString(appId);
			
			String SessionExp = EnvProperties.getPropertyValue("SessionExp") == null ? "10" : EnvProperties.getPropertyValue("SessionExp");
			int maxage = Integer.parseInt("" + SessionExp) * 60;
			Date expDate= new Date();
			expDate.setTime(expDate.getTime() + (maxage * 1000));  //3600   120 - 2 min
			DateFormat df = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", java.util.Locale.US);
			df.setTimeZone(TimeZone.getTimeZone("GMT"));
			
			//appId = "APPLICATIONID=" + appId + ";Path=/secure/; Secure; HttpOnly; Expires=" + df.format(expDate);
			
			if(appId.contains("="))
			{
				appId = appId.replace("=","");
			}
			
			user_info.setAppId(appId);
			user_info.setExpDate(df.format(expDate));
			
			ArrayList<String> loginUserData = new ArrayList<String>();
			loginUserData.add(user_info.getGroupId());
			loginUserData.add(user_info.getLoginulId());
			loginUserData.add(user_info.getUserId());
			loginUserData.add(""); //oldAppId); // tokenid or appId
			loginUserData.add(""); //sessionId
			loginUserData.add(appId); //oldAppId
			
			try
			{
				if(null != user_info.getLoginulId() && null != user_info.getUserId())
				{				
					RGUserController rgUser = new RGUserController();
					authRes = rgUser.updateLastAccessTime(loginUserData);
				}
			}
			catch(Throwable t)
			{
				Logger.log("ERROR in updateLastAccessTime", "RGUtil", "RGUtil", t, Logger.CRITICAL);					
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAuthentication while setting and encrypting data :"+user_info+":", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		
		return authRes;
	}
	
	public void getGroupIdFromAppId(String appId, UserInfo user_info)
	{
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			appId = encDec.decryptString(appId);
		}
		catch(Throwable t)
		{
			user_info.setIsLoggedIn(false);
			Logger.log("Error in getGroupIdFromAppId while decrypting appId : "+appId, "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		
		if(null != appId && !"".equals(appId))
		{
			try
			{
				if(appId.contains("~"))
				{
					user_info.setGroupId(appId.split("~",-1)[1]);
					user_info.setUserId(appId.split("~",-1)[2]);
					user_info.setLoginulId(appId.split("~",-1)[4]);
					user_info.setLoginId(appId.split("~",-1)[2]);
					user_info.setRoleId(appId.split("~",-1)[5]);
					user_info.setRoleType(appId.split("~",-1)[6]);
					//user_info.setRoleName(appId.split("~",-1)[7]);
					//need to test this sceanrio by loggin in and accessing login page in a new tab
					//to check if user is logout and hits on login
					//to check if user is timeout and tries to access login page with cookie active
					if(null == user_info.getUserId() || "".equals(user_info.getUserId()) || "null".equalsIgnoreCase(user_info.getUserId()))
						user_info.setIsLoggedIn(false);
					else
						user_info.setIsLoggedIn(true);
				}
				else
				{
					user_info.setIsLoggedIn(false);
				}
				
				//if needed other properties refer authenticateUser
			}
			catch(Throwable t)
			{
				user_info.setIsLoggedIn(false);
				Logger.log("Error in getGroupIdFromAppId while setting data in UserInfo from appId :"+appId+":", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
			}
		}
		else
		{
			user_info.setIsLoggedIn(false);
		}
	}
	
	public String convertObjToString(Object obj, String groupId)
	{
		String serializedObject = "";

		 try 
		 {
		     ByteArrayOutputStream bo = new ByteArrayOutputStream();
		     ObjectOutputStream so = new ObjectOutputStream(bo);
		     so.writeObject(obj);
		     so.flush();
		     //serializedObject = bo.toString();
		     serializedObject = new String(Base64.getEncoder().encode(bo.toByteArray())); 
		 }
		 catch (Throwable t) 
		 {
		     Logger.log("Error in convertObjToString for object :"+obj+":", "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);
		 }
		 
		 return serializedObject;
	}
	
	public Object convertStrToObj(String serializedObject, String groupId)
	{
		try 
		{
		     //byte b[] = serializedObject.getBytes();
			 byte b[] = Base64.getDecoder().decode(serializedObject.getBytes());
		     ByteArrayInputStream bi = new ByteArrayInputStream(b);
		     ObjectInputStream si = new ObjectInputStream(bi);
		     Object obj = (Object) si.readObject();
		     Logger.log("converted Object :"+obj+": and its type :"+obj.getClass()+":", "RGUtil.java", "RGUtil", null, Logger.DEBUG, groupId);
		     
		     return obj;
		 } 
		 catch (Throwable t) 
		 {
			 Logger.log("Error in convertStrToObj for string :"+serializedObject+":", "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);
		 }
		
		return null;
	}
	
	public static String getFomattedDate(String format,Date date)
	{
		SimpleDateFormat f = new SimpleDateFormat(format);
		
		String formattedDate = "";
		if(null == date)
			formattedDate =  f.format(new Date());
		else
			formattedDate = f.format(date);
		
		return formattedDate;
	}
	
	public static Date addMinutesToDate(int minutes, Date beforeTime) {

        long curTimeInMs = beforeTime.getTime();
        
        Date afterAddingMins = new Date(curTimeInMs  + (minutes * ONE_MINUTE_IN_MILLIS));
        
        return afterAddingMins;
    }
	
	public static Object getOBjectFromXmlString(String xmlString,Class<?> className) throws javax.xml.bind.JAXBException 
    {
    	 StringReader sr = new StringReader(xmlString);
    	 javax.xml.bind.JAXBContext jaxbContext = javax.xml.bind.JAXBContext.newInstance(className);
    	 javax.xml.bind.Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();  
   
       return unmarshaller.unmarshal(sr);
    }
	
	public static Document convertStringToDocument(String xmlStr,String groupId) 
	{
		DocumentBuilderFactory factory = getDocumentBuilderFactory();

        DocumentBuilder builder;
        try 
        {
        	// & is not allowed in XML data so replace it with equivalent escape format
			if (xmlStr != null && !xmlStr.isEmpty()) {
				xmlStr = xmlStr.replaceAll("&", "&amp;");
			}
			
            builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new InputSource(new StringReader(xmlStr)));
            return doc;
        }  catch (Throwable t) 
		{
			 Logger.log("Error in convertStringToDocument", "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);
		}
        return null;
    }
	
	public static String padSpaceZero(String data, int len, String str)
	{
		String temp = "";
		for(int i=0; i<len-data.length(); i++)
			temp += str;
		if(str.equals("0"))
			return temp+data;
		else
			return data+temp;
	}
	
	public static String getSubString(String dataStr, int sIndex, int eIndex,String groupId)
	{
		String res = "";
		
		try
		{
			if(dataStr.length() >= sIndex && dataStr.length() >= eIndex)
			{
				res = dataStr.substring(sIndex, eIndex);
			}
			else
			{
				Logger.log("invalid Index : " + dataStr + " - " + sIndex + " - " + eIndex, "RGUtil.java", "RGUtil", null, Logger.INFO,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSubString", "RGUtil.java", "RGUtil", null, Logger.CRITICAL,groupId);
		}
			
		return res;
	}
	
	public static void getGroupIdFromCookies(HttpServletRequest request, UserInfo user_info)
	{
		try
		{
			boolean sessionFlag = false;
			javax.servlet.http.Cookie cookie1 = null;
			javax.servlet.http.Cookie[] cookies = null;
			
			cookies = request.getCookies();
			
			if(cookies != null)
			{
				for (int i = 0; i < cookies.length; i++)
				{
					cookie1 = cookies[i];
					//Post login block
					if((cookie1.getName().equals("APPLICATIONID")))
					{
						sessionFlag = true;
						String appId = cookie1.getValue();
						RGUtil rgutil = new RGUtil();
						rgutil.getGroupIdFromAppId(appId, user_info);
					}
				}
			}
			
			if(!sessionFlag)
			{
				CurrentThreadRequest.set(attributes -> {
					attributes.put(RequestAttributeTypes.ULID, "0")
					.put(RequestAttributeTypes.GROUPID, "")
					.put(RequestAttributeTypes.USERID, "");					
				});
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getGroupIdFromCookies :", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
	}
	
	public static String getCookieExpiryTime(int expTime)
	{
		String expiryTime = "";
		try
		{
			int maxage = expTime * 60;
			Date expDate= new Date();
			expDate.setTime(expDate.getTime() + (maxage * 1000));  //3600   120 - 2 min
			DateFormat df = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", java.util.Locale.US);
			df.setTimeZone(TimeZone.getTimeZone("GMT"));
			expiryTime = df.format(expDate);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getCookieExpiryTime", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		return expiryTime;
	}
	
	public static String getCookieValueByName(HttpServletRequest request, String cookieName, boolean secureFlag)
	{
		String cookieVal = "";
		try
		{
			javax.servlet.http.Cookie cookie1 = null;
			javax.servlet.http.Cookie[] cookies = null;
			
			cookies = request.getCookies();
			
			if(null != cookies)
			{
				for (int i = 0; i < cookies.length; i++)
				{
					cookie1 = cookies[i];
					//Post login block
					if((cookie1.getName().equals(cookieName)))
					{
						cookieVal = cookie1.getValue();
					}
				}
			}
			
			//if((null != cookieVal && !"".equals(cookieVal) && "null".equals(cookieVal)) && secureFlag)
			if(!"".equals(cookieVal) && secureFlag)
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				cookieVal = encDec.decryptD(cookieVal);
			}
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getCookieValueByName :", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		return cookieVal;
	}
	
	public static String retunMaskedValue(String plainValue, String seFlag, String noOfIndex,String groupId)
	{
		String maskVal = "";
		try
		{
			int len = 0;
			if(null != plainValue && !"".equals(plainValue))
			{
				if(plainValue.length() > 6)
					len = 4;
				else if(plainValue.length() > 5)
					len = 3;
				else if(plainValue.length() >= 4)
					len = 2;
				else if(plainValue.length() < 4 && plainValue.length() != 0)
					len = 1;
			}
			final String overlay = StringUtils.repeat("*", len - 0);
			maskVal = StringUtils.overlay(plainValue, overlay, 0, len);
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in retunMaskedValue", "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);
		}
		return maskVal;
	}

	public static boolean getDateDiffenceInYears(String givenDate, String format, int noOfYears) {
		
		boolean diffFlag = false;
	 
		if(!"".equals(givenDate))
		{
	    	SimpleDateFormat sdf = new SimpleDateFormat(format);
	
	    	Calendar cal = Calendar.getInstance();
	    	
	    	try 
	    	{
				cal.setTime(sdf.parse(givenDate));
			} 
	    	catch (Throwable t) 
			{
				Logger.log("Error in getDateDiffenceInYears", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
			}
	    	
	    	int year = cal.get(Calendar.YEAR);
	    	int month = cal.get(Calendar.MONTH) + 1;
	    	int day = cal.get(Calendar.DAY_OF_MONTH);
	    	
	    	LocalDate date = LocalDate.of(year, month, day); // Assign date to check
	    	LocalDate today = LocalDate.now();
	
	    	if (date.isBefore(today.minusYears(3))) {
	    		diffFlag = true;
	    	}
		}
    	
    	return diffFlag;
	}
	
	public static String addExtraDays(String givenDate,String format,int noOFdays) {

		String finalDate = "";
		SimpleDateFormat sdf = new SimpleDateFormat(format);

    	Calendar cal = Calendar.getInstance();
    	
    	try 
    	{
			cal.setTime(sdf.parse(givenDate));
		} 
    	catch (Throwable t) 
		{
			Logger.log("Error in addExtraDays", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
    	
    	cal.add(Calendar.DATE, noOFdays); 
    	
    	finalDate = sdf.format(cal.getTime());
    	
    	return finalDate;
	}	
	
	public static String getCurrentMonthFirstDate(String format) {

		String finalDate = "";
		SimpleDateFormat sdf = new SimpleDateFormat(format);

    	Calendar cal = Calendar.getInstance();
    	
    	cal.set(Calendar.DAY_OF_MONTH,
    			cal.getActualMinimum(Calendar.DAY_OF_MONTH));
    	
    	cal.set(Calendar.HOUR_OF_DAY, 0);
    	cal.set(Calendar.MINUTE, 0);
    	cal.set(Calendar.SECOND, 0);
    	cal.set(Calendar.MILLISECOND, 0);
         
    	finalDate = sdf.format(cal.getTime());
    	
    	return finalDate;
	}	
	
	public static String getCurrentMonthLastDate(String format) {

		String finalDate = "";
		SimpleDateFormat sdf = new SimpleDateFormat(format);

    	Calendar cal = Calendar.getInstance();
    	
    	cal.set(Calendar.DAY_OF_MONTH,
    			cal.getActualMaximum(Calendar.DAY_OF_MONTH));
    	
    	cal.set(Calendar.HOUR_OF_DAY, 23);
    	cal.set(Calendar.MINUTE, 59);
    	cal.set(Calendar.SECOND, 59);
    	cal.set(Calendar.MILLISECOND, 999);
         
    	finalDate = sdf.format(cal.getTime());
    	
    	return finalDate;
	}
	
	public static boolean isTodayDate(String givenDate,String format) {

		boolean isTodayDate = false;
		
		DateFormat dfa = new SimpleDateFormat(format);
    	Calendar cal1 = Calendar.getInstance();
    	
    	try
		{
    		cal1.setTime(dfa.parse(givenDate));
		}
    	catch(Throwable t)
		{
			Logger.log("Error in isTodayDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
    	
    	int year1 = cal1.get(Calendar.YEAR);
    	int day1 = cal1.get(Calendar.DAY_OF_YEAR);

    	Calendar cal2 = Calendar.getInstance();
    	
    	cal2.setFirstDayOfWeek(Calendar.MONDAY);
    	
    	try
		{
    		cal2.setTime(new Date());
		}
    	catch(Throwable t)
		{
			Logger.log("Error in isTodayDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
			
    	int year2 = cal2.get(Calendar.YEAR);
    	int day2 = cal2.get(Calendar.DAY_OF_YEAR);
    	
    	if(year1 == year2 && day1 == day2){
    		isTodayDate =  true;
    	}
    		
		return  isTodayDate;
	}
	
	public static boolean isTodayDateSQL(String givenDate, String format, Date currentDate) {
	    boolean isTodayDate = false;

	    DateFormat dfa = new SimpleDateFormat(format);
	    Calendar cal1 = Calendar.getInstance();
	    Calendar cal2 = Calendar.getInstance();

	    try {
	        cal1.setTime(dfa.parse(givenDate));
	        cal2.setTime(currentDate);
	    } catch(Throwable t) {
	        Logger.log("Error parsing givenDate in isTodayDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
	    }	    

	    int year1 = cal1.get(Calendar.YEAR);
	    int day1 = cal1.get(Calendar.DAY_OF_YEAR);

	    int year2 = cal2.get(Calendar.YEAR);
	    int day2 = cal2.get(Calendar.DAY_OF_YEAR);

	    if(year1 == year2 && day1 == day2){
	        isTodayDate = true;
	    }

	    return isTodayDate;
	}

	
	public static boolean isSameWeekDate(String givenDate,String format) {

		boolean isSameWeekDate = false;
		
		boolean isTodayDate = false;
		
		isTodayDate = RGUtil.isTodayDate(givenDate, format);
		
		if(isTodayDate)
		{
			isSameWeekDate = true;
			return  isSameWeekDate;
		}
		
		DateFormat dfa = new SimpleDateFormat(format);
    	Calendar cal1 = Calendar.getInstance();
    	
    	cal1.setFirstDayOfWeek(Calendar.MONDAY);
    	
    	try
		{
    		cal1.setTime(dfa.parse(givenDate));
		}
    	catch(Throwable t)
		{
			Logger.log("Error in isSameWeekDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
    	
    	int year1 = cal1.get(Calendar.YEAR);
    	int week1 = cal1.get(Calendar.WEEK_OF_YEAR);

    	Calendar cal2 = Calendar.getInstance();
    	
    	cal2.setFirstDayOfWeek(Calendar.MONDAY);
    	
    	try
		{
    		cal2.setTime(new Date());
		}
    	catch(Throwable t)
		{
			Logger.log("Error in isSameWeekDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
			
    	int year2 = cal2.get(Calendar.YEAR);
    	int week2 = cal2.get(Calendar.WEEK_OF_YEAR);
    	
    	int diffYear = year2 - year1;
    	
    	if((year1 == year2 ||  (diffYear>= -1 && diffYear<=1)) && week1 == week2){
    		isSameWeekDate = true;
    	}
		
		return  isSameWeekDate;
	}
	
	public static boolean isSameWeekDateSQL(String givenDate, String format, Date currentDate) {

	    boolean isSameWeekDate = false;

	    if (givenDate == null || format == null || currentDate == null) {
	        Logger.log("Invalid arguments in isSameWeekDateSQL", "RGUtil.java", "RGUtil", null, Logger.CRITICAL);
	        return false;
	    }

	    // Check if same day first for efficiency
	    boolean isTodayDate = RGUtil.isTodayDateSQL(givenDate, format, currentDate);
	    if (isTodayDate) {
	        return true;
	    }

	    DateFormat dfa = new SimpleDateFormat(format);
	    Calendar cal1 = Calendar.getInstance();
	    cal1.setFirstDayOfWeek(Calendar.MONDAY);

	    try {
	        cal1.setTime(dfa.parse(givenDate));
	    } catch (Throwable t) {
	        Logger.log("Error parsing givenDate in isSameWeekDateSQL", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
	    }

	    int year1 = cal1.get(Calendar.YEAR);
	    int week1 = cal1.get(Calendar.WEEK_OF_YEAR);

	    Calendar cal2 = Calendar.getInstance();
	    cal2.setFirstDayOfWeek(Calendar.MONDAY);
	    cal2.setTime(currentDate);

	    int year2 = cal2.get(Calendar.YEAR);
	    int week2 = cal2.get(Calendar.WEEK_OF_YEAR);

	    int diffYear = year2 - year1;

	    if ((year1 == year2 || (diffYear >= -1 && diffYear <= 1)) && week1 == week2) {
	        isSameWeekDate = true;
	    }

	    return isSameWeekDate;
	}

	
	public static boolean isSameMonthDate(String givenDate,String format) {

		boolean isSameMonthDate = false;
		
		boolean isTodayDate = false;
		
		isTodayDate = RGUtil.isTodayDate(givenDate, format);
		
		if(isTodayDate)
		{
			isSameMonthDate = true;
			return  isSameMonthDate;
		}
		
		DateFormat dfa = new SimpleDateFormat(format);
    	Calendar cal1 = Calendar.getInstance();
    	
    	cal1.setFirstDayOfWeek(Calendar.MONDAY);
    	
    	try
		{
    		cal1.setTime(dfa.parse(givenDate));
		}
    	catch(Throwable t)
		{
			Logger.log("Error in isSameMonthDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
    	
    	int year1 = cal1.get(Calendar.YEAR);
    	int month1 = cal1.get(Calendar.MONTH);

    	Calendar cal2 = Calendar.getInstance();
    	
    	cal2.setFirstDayOfWeek(Calendar.MONDAY);
    	
    	try
		{
    		cal2.setTime(new Date());
		}
    	catch(Throwable t)
		{
			Logger.log("Error in isSameMonthDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
			
    	int year2 = cal2.get(Calendar.YEAR);
    	int month2= cal2.get(Calendar.MONTH);
    	
    	if(year1 == year2 && month1 == month2){
    		isSameMonthDate = true;
    	}
		
		return  isSameMonthDate;
	}
	
	public static boolean isSameMonthDateSQL(String givenDate, String format, Date currentDate) {

	    boolean isSameMonthDate = false;

	    if (givenDate == null || format == null || currentDate == null) {
	        Logger.log("Invalid arguments in isSameMonthDateSQL", "RGUtil.java", "RGUtil", null, Logger.CRITICAL);
	        return false;
	    }

	    // Check if same day first for efficiency
	    boolean isTodayDate = RGUtil.isTodayDateSQL(givenDate, format, currentDate);
	    if (isTodayDate) {
	        return true;
	    }

	    DateFormat dfa = new SimpleDateFormat(format);
	    Calendar cal1 = Calendar.getInstance();
	    cal1.setFirstDayOfWeek(Calendar.MONDAY);

	    try {
	        cal1.setTime(dfa.parse(givenDate));
	    } catch (Throwable t) {
	        Logger.log("Error parsing givenDate in isSameMonthDateSQL", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
	    }

	    int year1 = cal1.get(Calendar.YEAR);
	    int month1 = cal1.get(Calendar.MONTH);

	    Calendar cal2 = Calendar.getInstance();
	    cal2.setFirstDayOfWeek(Calendar.MONDAY);
	    cal2.setTime(currentDate); // Using MSSQL current date instead of new Date()

	    int year2 = cal2.get(Calendar.YEAR);
	    int month2 = cal2.get(Calendar.MONTH);

	    if (year1 == year2 && month1 == month2) {
	        isSameMonthDate = true;
	    }

	    return isSameMonthDate;
	}

	
	public static boolean isSameQuarterDate(String givenDate,String format) {

		boolean isSameQuarterDate = false;
		
		boolean isTodayDate = false;
		
		boolean isSameMonthDate = false;
		
		isTodayDate = RGUtil.isTodayDate(givenDate, format);
		
		if(isTodayDate)
		{
			isSameQuarterDate = true;
			return  isSameQuarterDate;
		}
		
		isSameMonthDate = RGUtil.isSameMonthDate(givenDate, format);
		
		if(isSameMonthDate)
		{
			isSameQuarterDate = true;
			return  isSameQuarterDate;
		}
		
		DateFormat dfa = new SimpleDateFormat(format);
    	Calendar cal1 = Calendar.getInstance();
    	
    	cal1.setFirstDayOfWeek(Calendar.MONDAY);
    	
    	try
		{
    		cal1.setTime(dfa.parse(givenDate));
		}
    	catch(Throwable t)
		{
			Logger.log("Error in isSameQuarterDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
    	
    	int year1 = cal1.get(Calendar.YEAR);
    	int month1 = cal1.get(Calendar.MONTH);

    	Calendar cal2 = Calendar.getInstance();
    	
    	cal2.setFirstDayOfWeek(Calendar.MONDAY);
    	
    	try
		{
    		cal2.setTime(new Date());
		}
    	catch(Throwable t)
		{
			Logger.log("Error in isSameQuarterDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
			
    	int year2 = cal2.get(Calendar.YEAR);
    	int month2= cal2.get(Calendar.MONTH);
    	
    	if(year1 == year2)
    	{
	    	if(( month1 == 0 ||  month1 == 1 || month1 == 2 ) && ( month2 == 0 ||  month2 == 1 || month2 == 2 )) 
	    	{
	    		isSameQuarterDate = true;
	    	}
	    	else if(( month1 == 3 ||  month1 == 4 || month1 == 5 ) && ( month2 == 3 ||  month2 == 4 || month2 == 5 )) 
	    	{
	    		isSameQuarterDate = true;
	    	}
	    	else if(( month1 == 6 ||  month1 == 7 || month1 == 8 ) && ( month2 == 6 ||  month2 == 7 || month2 == 8 )) 
	    	{
	    		isSameQuarterDate = true;
	    	}
	    	else if(( month1 == 9 ||  month1 == 10 || month1 == 11 ) && ( month2 == 9 ||  month2 == 10 || month2 == 11 )) 
	    	{
	    		isSameQuarterDate = true;
	    	}
    	}
		return  isSameQuarterDate;
	}
	
	public static boolean isSameQuarterDateSQL(String givenDate, String format, Date currentDate) {

	    boolean isSameQuarterDate = false;

	    if (givenDate == null || format == null || currentDate == null) {
	        Logger.log("Invalid arguments in isSameQuarterDateSQL", "RGUtil.java", "RGUtil", null, Logger.CRITICAL);
	        return false;
	    }

	    // Check if same day first using MSSQL date
	    boolean isTodayDate = RGUtil.isTodayDateSQL(givenDate, format, currentDate);
	    if (isTodayDate) {
	        return true;
	    }

	    // Check if same month using MSSQL date
	    boolean isSameMonthDate = RGUtil.isSameMonthDateSQL(givenDate, format, currentDate);
	    if (isSameMonthDate) {
	        return true;
	    }

	    DateFormat dfa = new SimpleDateFormat(format);
	    Calendar cal1 = Calendar.getInstance();
	    cal1.setFirstDayOfWeek(Calendar.MONDAY);

	    try {
	        cal1.setTime(dfa.parse(givenDate));
	    } catch (Throwable t) {
	        Logger.log("Error parsing givenDate in isSameQuarterDateSQL", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
	    }

	    int year1 = cal1.get(Calendar.YEAR);
	    int month1 = cal1.get(Calendar.MONTH);

	    Calendar cal2 = Calendar.getInstance();
	    cal2.setFirstDayOfWeek(Calendar.MONDAY);
	    cal2.setTime(currentDate); // Using MSSQL current date

	    int year2 = cal2.get(Calendar.YEAR);
	    int month2 = cal2.get(Calendar.MONTH);

	    if (year1 == year2) {
	        if ((month1 >= 0 && month1 <= 2) && (month2 >= 0 && month2 <= 2)) { // Q1: Jan-Mar
	            isSameQuarterDate = true;
	        } else if ((month1 >= 3 && month1 <= 5) && (month2 >= 3 && month2 <= 5)) { // Q2: Apr-Jun
	            isSameQuarterDate = true;
	        } else if ((month1 >= 6 && month1 <= 8) && (month2 >= 6 && month2 <= 8)) { // Q3: Jul-Sep
	            isSameQuarterDate = true;
	        } else if ((month1 >= 9 && month1 <= 11) && (month2 >= 9 && month2 <= 11)) { // Q4: Oct-Dec
	            isSameQuarterDate = true;
	        }
	    }

	    return isSameQuarterDate;
	}


	public static boolean isSameHalfQuarterDate(String givenDate,String format,String limitFlagFY) {

		boolean isSameHalfQuarterDate = false;
		
		boolean isSameQuarterDate = false;
		
		boolean isTodayDate = false;
		
		boolean isSameMonthDate = false;
		
		isTodayDate = RGUtil.isTodayDate(givenDate, format);
		
		if(isTodayDate)
		{
			isSameHalfQuarterDate = true;
			return  isSameHalfQuarterDate;
		}
		
		isSameMonthDate = RGUtil.isSameMonthDate(givenDate, format);
		
		if(isSameMonthDate)
		{
			isSameHalfQuarterDate = true;
			return  isSameHalfQuarterDate;
		}
		
		isSameQuarterDate = RGUtil.isSameQuarterDate(givenDate, format);
		
		if(isSameQuarterDate)
		{
			isSameHalfQuarterDate = true;
			return  isSameHalfQuarterDate;
		}
		
		DateFormat dfa = new SimpleDateFormat(format);
    	Calendar cal1 = Calendar.getInstance();
    	
    	cal1.setFirstDayOfWeek(Calendar.MONDAY);
    	
    	try
		{
    		cal1.setTime(dfa.parse(givenDate));
		}
    	catch(Throwable t)
		{
			Logger.log("Error in isSameHalfQuarterDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
    	
    	int year1 = cal1.get(Calendar.YEAR);
    	int month1 = cal1.get(Calendar.MONTH);

    	Calendar cal2 = Calendar.getInstance();
    	
    	cal2.setFirstDayOfWeek(Calendar.MONDAY);
    	
    	try
		{
    		cal2.setTime(new Date());
		}
    	catch(Throwable t)
		{
			Logger.log("Error in isSameHalfQuarterDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
			
    	int year2 = cal2.get(Calendar.YEAR);
    	int month2= cal2.get(Calendar.MONTH);
    	
    	int diffYear = year2 - year1;
    	
    	if(limitFlagFY.equals("Y"))
    	{	
    		if(year1 == year2 ||  (diffYear>= -1 && diffYear<=1))
	    	{
    			if(( month1 == 3 ||  month1 == 4 || month1 == 5 || month1 == 6 ||  month1 == 7 || month1 == 8 ) && ( month2 == 3 ||  month2 == 4 || month2 == 5 || month2 == 6 ||  month2 == 7 || month2 == 8 )) 
		    	{
    				isSameHalfQuarterDate = true;
		    	}
		    
		    	else if(( month1 == 0 ||  month1 == 1 || month1 == 2  ||  month1 == 9 ||  month1 == 10 || month1 == 11 ) && (month2 == 0 ||  month2 == 1 || month2 == 2 || month2 == 9 ||  month2 == 10 || month2 == 11 )) 
		    	{
		    		isSameHalfQuarterDate = true;
		    	}
	    	}
    	}
    	else
    	{	
	    	if(year1 == year2 )
	    	{
		    	if(( month1 == 0 ||  month1 == 1 || month1 == 2 || month1 == 3 ||  month1 == 4 || month1 == 5 ) && ( month2 == 0 ||  month2 == 1 || month2 == 2 || month2 == 3 ||  month2 == 4 || month2 == 5 )) 
		    	{
		    		isSameHalfQuarterDate = true;
		    	}
		    	else if(( month1 == 6 ||  month1 == 7 || month1 == 8  ||  month1 == 9 ||  month1 == 10 || month1 == 11) && ( month2 == 6 ||  month2 == 7 || month2 == 8 ||  month2 == 9 ||  month2 == 10 || month2 == 11)) 
		    	{
		    		isSameHalfQuarterDate = true;
		    	}
	    	}
    	}
		return  isSameHalfQuarterDate;
	}
	
	public static boolean isSameHalfQuarterDateSQL(String givenDate, String format, Date currentDate, String limitFlagFY) {

	    boolean isSameHalfQuarterDate = false;

	    if (givenDate == null || format == null || currentDate == null || limitFlagFY == null) {
	        Logger.log("Invalid arguments in isSameHalfQuarterDateSQL", "RGUtil.java", "RGUtil", null, Logger.CRITICAL);
	        return false;
	    }

	    // Check if same day using SQL date
	    boolean isTodayDate = RGUtil.isTodayDateSQL(givenDate, format, currentDate);
	    if (isTodayDate) {
	        return true;
	    }

	    // Check if same month using SQL date
	    boolean isSameMonthDate = RGUtil.isSameMonthDateSQL(givenDate, format, currentDate);
	    if (isSameMonthDate) {
	        return true;
	    }

	    // Check if same quarter using SQL date
	    boolean isSameQuarterDate = RGUtil.isSameQuarterDateSQL(givenDate, format, currentDate);
	    if (isSameQuarterDate) {
	        return true;
	    }

	    DateFormat dfa = new SimpleDateFormat(format);
	    Calendar cal1 = Calendar.getInstance();
	    cal1.setFirstDayOfWeek(Calendar.MONDAY);

	    try {
	        cal1.setTime(dfa.parse(givenDate));
	    } catch (Throwable t) {
	        Logger.log("Error parsing givenDate in isSameHalfQuarterDateSQL", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
	    }

	    int year1 = cal1.get(Calendar.YEAR);
	    int month1 = cal1.get(Calendar.MONTH);

	    Calendar cal2 = Calendar.getInstance();
	    cal2.setFirstDayOfWeek(Calendar.MONDAY);
	    cal2.setTime(currentDate); // Using SQL date instead of new Date()

	    int year2 = cal2.get(Calendar.YEAR);
	    int month2 = cal2.get(Calendar.MONTH);

	    int diffYear = year2 - year1;

	    if (limitFlagFY.equals("Y")) {
	        if (year1 == year2 || (diffYear >= -1 && diffYear <= 1)) {
	            if (isInMonths(month1, 3, 4, 5, 6, 7, 8) && isInMonths(month2, 3, 4, 5, 6, 7, 8)) {
	                isSameHalfQuarterDate = true;
	            } else if (isInMonths(month1, 0, 1, 2, 9, 10, 11) && isInMonths(month2, 0, 1, 2, 9, 10, 11)) {
	                isSameHalfQuarterDate = true;
	            }
	        }
	    } else { // limitFlagFY != "Y"
	        if (year1 == year2) {
	            if (isInMonths(month1, 0, 1, 2, 3, 4, 5) && isInMonths(month2, 0, 1, 2, 3, 4, 5)) {
	                isSameHalfQuarterDate = true;
	            } else if (isInMonths(month1, 6, 7, 8, 9, 10, 11) && isInMonths(month2, 6, 7, 8, 9, 10, 11)) {
	                isSameHalfQuarterDate = true;
	            }
	        }
	    }

	    return isSameHalfQuarterDate;
	}

	/**
	 * Utility to check if a month integer is in a list of months.
	 */
	private static boolean isInMonths(int month, int... months) {
	    for (int m : months) {
	        if (month == m) return true;
	    }
	    return false;
	}

	
	public static boolean isSameAnnualYearDate(String givenDate,String format,String limitFlagFY) {

		boolean isSameAnnualYearDate = false;
		
		boolean isSameQuarterDate = false;
		
		boolean isTodayDate = false;
		
		boolean isSameMonthDate = false;
		
		isTodayDate = RGUtil.isTodayDate(givenDate, format);
		
		if(isTodayDate)
		{
			isSameAnnualYearDate = true;
			return  isSameAnnualYearDate;
		}
		
		isSameMonthDate = RGUtil.isSameMonthDate(givenDate, format);
		
		if(isSameMonthDate)
		{
			isSameAnnualYearDate = true;
			return  isSameAnnualYearDate;
		}
		
		isSameQuarterDate = RGUtil.isSameQuarterDate(givenDate, format);
		
		if(isSameQuarterDate)
		{
			isSameAnnualYearDate = true;
			return  isSameAnnualYearDate;
		}
		
		DateFormat dfa = new SimpleDateFormat(format);
    	Calendar cal1 = Calendar.getInstance();
    	
    	cal1.setFirstDayOfWeek(Calendar.MONDAY);
    	
    	try
		{
    		cal1.setTime(dfa.parse(givenDate));
		}
    	catch(Throwable t)
		{
			Logger.log("Error in isSameAnnualYearDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
    	
    	int year1 = cal1.get(Calendar.YEAR);

    	Calendar cal2 = Calendar.getInstance();
    	
    	cal2.setFirstDayOfWeek(Calendar.MONDAY);
    	
    	try
		{
    		cal2.setTime(new Date());
		}
    	catch(Throwable t)
		{
			Logger.log("Error in isSameAnnualYearDate", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
			
    	int year2 = cal2.get(Calendar.YEAR);
    	
    	int diffYear = year2 - year1;
    	
    	if(limitFlagFY.equals("Y"))
    	{	
    		if(year1 == year2 ||  (diffYear>= -1 && diffYear<=1))
	    	{
    			isSameAnnualYearDate = true;
	    	}
    	}
    	else
    	{	
	    	if(year1 == year2 )
	    	{
	    		isSameAnnualYearDate = true;
	    	}
    	}
		return  isSameAnnualYearDate;
	}
	
	public static boolean isSameAnnualYearDateSQL(String givenDate, String format, Date currentDate, String limitFlagFY) {

	    boolean isSameAnnualYearDate = false;

	    if (givenDate == null || format == null || currentDate == null || limitFlagFY == null) {
	        Logger.log("Invalid arguments in isSameAnnualYearDateSQL", "RGUtil.java", "RGUtil", null, Logger.CRITICAL);
	        return false;
	    }

	    // Step 1: Check if same day
	    boolean isTodayDate = RGUtil.isTodayDateSQL(givenDate, format, currentDate);
	    if (isTodayDate) {
	        return true;
	    }

	    // Step 2: Check if same month
	    boolean isSameMonthDate = RGUtil.isSameMonthDateSQL(givenDate, format, currentDate);
	    if (isSameMonthDate) {
	        return true;
	    }

	    // Step 3: Check if same quarter
	    boolean isSameQuarterDate = RGUtil.isSameQuarterDateSQL(givenDate, format, currentDate);
	    if (isSameQuarterDate) {
	        return true;
	    }

	    // Step 4: Year comparison
	    DateFormat dfa = new SimpleDateFormat(format);
	    Calendar cal1 = Calendar.getInstance();
	    cal1.setFirstDayOfWeek(Calendar.MONDAY);

	    try {
	        cal1.setTime(dfa.parse(givenDate));
	    } catch (Throwable t) {
	        Logger.log("Error parsing givenDate in isSameAnnualYearDateSQL", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
	    }

	    int year1 = cal1.get(Calendar.YEAR);

	    Calendar cal2 = Calendar.getInstance();
	    cal2.setFirstDayOfWeek(Calendar.MONDAY);
	    cal2.setTime(currentDate); // using MSSQL date instead of new Date()

	    int year2 = cal2.get(Calendar.YEAR);
	    int diffYear = year2 - year1;

	    if (limitFlagFY.equals("Y")) {
	        if (year1 == year2 || (diffYear >= -1 && diffYear <= 1)) {
	            isSameAnnualYearDate = true;
	        }
	    } else {
	        if (year1 == year2) {
	            isSameAnnualYearDate = true;
	        }
	    }

	    return isSameAnnualYearDate;
	}

	
	public static String generateSHA1HashValue(String inputValue)
	{
		String sha1 = "";
		
		// With the java libraries
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-1");
	        digest.reset();
	        digest.update(inputValue.getBytes("utf8"));
	        sha1 = String.format("%040x", new BigInteger(1, digest.digest()));
		} catch (Exception e){
			Logger.log("Error : generateSHA1HashValue ", "RGUtil.java", "RGUtil", e, Logger.CRITICAL);
		}

		// With Apache commons
		sha1 = org.apache.commons.codec.digest.DigestUtils.sha1Hex( inputValue );
		
		//return sha1.toUpperCase();
		return sha1;
	}
	
	public static String generateSHA512HashValueGpay(String inputValue)
    {
     System.out.println("Inside generateSHA512HashValue Method");
        String sha1 = "";

        // With the java libraries
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-512");
            digest.reset();
            digest.update(inputValue.getBytes("utf8"));
            sha1 = String.format("%040x", new BigInteger(1, digest.digest()));
        } catch (Exception e){
           
        }

        // With Apache commons
        sha1 = org.apache.commons.codec.digest.DigestUtils.sha512Hex( inputValue );

        //return sha1.toUpperCase();
        return sha1;
    }
	
	public static String generateSHA512HashValue(String inputValue)
	{
		String sha1 = "";
		
		// With the java libraries
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-512");
	        digest.reset();
	        digest.update(inputValue.getBytes("utf8"));
	        sha1 = String.format("%040x", new BigInteger(1, digest.digest()));
		} catch (Exception e){
			Logger.log("Error : generateSHA1HashValue ", "RGUtil.java", "RGUtil", e, Logger.CRITICAL);
		}

		// With Apache commons
		sha1 = org.apache.commons.codec.digest.DigestUtils.sha1Hex( inputValue );
		
		//return sha1.toUpperCase();
		return sha1;
	}
	
	public static String generateSHA512HashValueFDB(String inputValue)
	{
		String sha1 = "";
		
		// With the java libraries
		try {
			/*SecureRandom random = new SecureRandom();
			byte[] salt = new byte[16];
			random.nextBytes(salt);
			MessageDigest md = MessageDigest.getInstance("SHA-512");
			md.update(salt);*/
			MessageDigest md = MessageDigest.getInstance("SHA-512");
			byte[] hashedPassword = md.digest(inputValue.getBytes(StandardCharsets.UTF_8));
			
			StringBuilder sb = new StringBuilder();
			for(int i=0; i< hashedPassword.length ;i++)
			{
			 sb.append(Integer.toString((hashedPassword[i] & 0xff) + 0x100, 16).substring(1));
			}
			sha1 = sb.toString().toUpperCase();
		} catch (Exception e){
			Logger.log("Error : generateSHA512HashValueFDB ", "RGUtil.java", "RGUtil", e, Logger.CRITICAL);
		}
		
		return sha1;
	}

	public String getCurrentDayType(String sendCntCode, String recvCntCode, String groupId)
	{
		String noopDay = "WD";
		try
		{
			boolean includeSunday = true, includeSaturday = true;
			boolean holidayFlag = holidayCheck(sendCntCode, includeSunday, includeSaturday, groupId);
			boolean weekendFlag = weekEndCheck(recvCntCode, includeSunday, includeSaturday, groupId);
			
			if(!holidayFlag && !weekendFlag) {
				noopDay = "WD";
			} else if(weekendFlag) {
				noopDay = "WE";
			} else if(holidayFlag) {
				noopDay = "HD";
			} else {
				noopDay = "WD";
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCurrentDayType", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		
		return noopDay;
	}
	
	
	private static String addDaytoCurrentDate() {
		SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");
		Calendar cal = Calendar.getInstance();
		// Adding 1 Day to the current date
		cal.add(Calendar.DAY_OF_MONTH, 1);
		// Date after adding one day to the current date
		String newDate = sdf.format(cal.getTime());
		// Displaying the new Date after addition of 1 Day
		return newDate;
	}

	public static boolean compareBetweenDate(String startDate, String endDate, String compareDate, String format) {
		try {
			SimpleDateFormat sdf = new SimpleDateFormat(format);
			Date date1 = sdf.parse(startDate);
			Date date2 = sdf.parse(endDate);
			Date date3 = sdf.parse(compareDate);

			if ((date3.after(date1) || date3.equals(date1)) && (date3.before(date2) || date3.equals(date2))) {
				return true;
			}
		} catch (ParseException ex) {
			// Logger.log("Error in compareBetweenDate for : startDate : " + startDate + "
			// endDate : " + endDate + " compareDate : " + compareDate + " format : " +
			// format, "RGUtil.java", "RGUtil", ex, Logger.CRITICAL, groupId);
		}

		return false;
	}

	public static ArrayList<String> getDatesBetweenDates(String d1, String d2, int day, boolean endOfMonth) {
		ArrayList<String> dates = new ArrayList<String>();
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			boolean error = false;
			String sdate1 = "";

			if (d1.equals("2019-02") && endOfMonth && (day == 31 || day == 30 || day == 29))
				sdate1 = d1 + "-" + "28";
			else
				sdate1 = d1 + "-" + day;

			String sdate2 = d2 + "-" + day;
			Calendar date1 = Calendar.getInstance();
			Calendar date2 = Calendar.getInstance();
			date1.setTime(sdf.parse(sdate1));
			date2.setTime(sdf.parse(sdate2));

			// For first date
			try {
				new DateTime(date1.get(Calendar.YEAR), date1.get(Calendar.MONTH), day, 0, 0);
			} catch (Exception e) {
				if (endOfMonth) {
					int tempDay = day - 1;
					while (tempDay > 0) {
						try {
							DateTime datetime = new DateTime(date1.get(Calendar.YEAR), date1.get(Calendar.MONTH),
									tempDay, 0, 0);
							Date date = datetime.toDate();
							date1.setTime(date);
							date1.add(Calendar.MONTH, 1);
							break;
						} catch (Exception ex) {
							tempDay--;
						}
					}
				} else
					return null;
			}

			int i = 0;
			while (!date1.after(date2) && error == false) {
				String str = "";
				try {
					DateTime datetime = new DateTime(date1.get(Calendar.YEAR), date1.get(Calendar.MONTH) + 1, day, 0,
							0);
					Date d = datetime.toDate();
					dates.add(sdf.format(d));
					date1.add(Calendar.MONTH, 1);
				} catch (Exception e) {
					if (endOfMonth) {
						int tempDay = day - 1;
						while (tempDay > 0) {
							try {
								DateTime datetime = new DateTime(date1.get(Calendar.YEAR),
										date1.get(Calendar.MONTH) + 1, tempDay, 0, 0);
								Date d = datetime.toDate();
								dates.add(sdf.format(d));
								date1.add(Calendar.MONTH, 1);
								break;
							} catch (Exception ex) {
								tempDay--;
							}
						}
					} else {
						dates = null;
						error = true;
					}
				}
			}
		} catch (Exception e) {

		}
		return dates;
	}

	public static ArrayList<String> getScheduleDates(String fromMonth, String toMonth, String fromYear, String toYear,
			String dateOneTimePayment, String dayOncePerWeek, String dateOncePerMonth, String dateTwiceAMonthDay1,
			String dateTwiceAMonthDay2, String frequency, String regularOrOnce, String requiredTransactions, String userId, String groupId) {

		ArrayList<String> finalDates = new ArrayList<>();
		final String ONCE_PER_MONTH = "30";
		final String TWICE_PER_MONTH = "15";
		final String ONCE_PER_WEEK = "7";
		try {

			String startDate1 = "", startDate2 = "", noOfTransaction = "", daySelected = "";

			// String durationFrom = fromMonth.split("-")[1] + "-" + fromYear;
			// String durationTo = toMonth.split("-")[1] + "-" + toYear;

			String durationFrom1 = fromYear + "-" + fromMonth.split("-")[0];
			String durationTo1 = toYear + "-" + toMonth.split("-")[0];

			String durationFrom2 = fromYear + "-" + fromMonth.split("-")[0];
			String durationTo2 = toYear + "-" + toMonth.split("-")[0];

			SimpleDateFormat dateFormatYYYYMMDD = new SimpleDateFormat("yyyy-MM-dd");
			SimpleDateFormat dateFormatDDMMMYYYY = new SimpleDateFormat("dd MMM yyyy");
			SimpleDateFormat dateFormatDDMMYYYY = new SimpleDateFormat("dd MM yyyy");
			SimpleDateFormat dateFormatYYYYMM = new SimpleDateFormat("yyyy-MM");

			int day = 0, day1 = 0;

			if (!dayOncePerWeek.equals("")) {
				daySelected = dayOncePerWeek.split("-")[0];
			}

			if (regularOrOnce.equals("regular")) {

				if (frequency.equals(ONCE_PER_MONTH)) {
					// Once per month
					startDate1 = fromYear + "-" + fromMonth.split("-")[0] + "-" + dateOncePerMonth;
					day = Integer.parseInt(dateOncePerMonth);
				} else if (frequency.equals(TWICE_PER_MONTH)) {
					// Twice per month
					startDate1 = fromYear + "-" + fromMonth.split("-")[0] + "-" + dateTwiceAMonthDay1;
					startDate2 = fromYear + "-" + fromMonth.split("-")[0] + "-" + dateTwiceAMonthDay2;
					day = Integer.parseInt(dateTwiceAMonthDay1);
					day1 = Integer.parseInt(dateTwiceAMonthDay2);

				} else if (frequency.equals(ONCE_PER_WEEK)) {
					// Once per week

					Calendar calendar = Calendar.getInstance();

					if (Integer.parseInt("" + (calendar.get(Calendar.MONTH) + 1)) != Integer
							.parseInt("" + fromMonth.split("-")[0])) {
						// set the month
						calendar.set(Calendar.MONTH, (Integer.parseInt("" + fromMonth.split("-")[0]) - 1));
						calendar.set(Calendar.DAY_OF_MONTH, 01); // set the day
					} else {
						calendar.set(Calendar.DAY_OF_MONTH, calendar.get(Calendar.DAY_OF_MONTH) + 1);
					}

					int diff = Integer.parseInt(daySelected) - calendar.get(Calendar.DAY_OF_WEEK);
					if (diff < 0) {
						diff += 7;
					}

					calendar.add(Calendar.DAY_OF_MONTH, diff);

					Formatter formatter = new Formatter();
					formatter.format("%te", calendar);
					int dat = Integer.parseInt(formatter.toString());
					formatter.close();

					formatter = new Formatter();
					formatter.format("%tm", calendar);
					int mon = Integer.parseInt(formatter.toString());
					formatter.close();

					formatter = new Formatter();
					formatter.format("%tY", calendar);
					int yr = Integer.parseInt(formatter.toString());
					formatter.close();

					startDate1 = yr + "-" + mon + "-" + dat;

					Calendar cal2 = Calendar.getInstance();
					cal2.set(Calendar.YEAR, Integer.parseInt(toYear));
					cal2.set(Calendar.MONTH, (Integer.parseInt(toMonth.split("-")[0]) - 1));
					int numDays = cal2.getActualMaximum(Calendar.DATE);

					String dateString1 = dat + " " + mon + " " + yr;
					String dateString2 = numDays + " " + toMonth.split("-")[0] + " " + toYear;

					long dateDiff = dateFormatDDMMYYYY.parse(dateString2).getTime()
							- dateFormatDDMMYYYY.parse(dateString1).getTime();

					int dateDiffInDays = (int) TimeUnit.DAYS.convert(dateDiff, TimeUnit.MILLISECONDS);
					int transactionCount = -1;

					if (dateDiffInDays >= 0) {
						transactionCount = dateDiffInDays / 7;
					}

					noOfTransaction = Integer.toString(transactionCount);

				} else {
					Logger.log("Schedule Txn Invalid frequency", "RGUtil.java","RGUtil", null, Logger.DEBUG, groupId);
				}

				if (requiredTransactions != null && !"".equals(requiredTransactions)) {
					// for number of transactions request
					Integer transactionsCount = Integer.parseInt(requiredTransactions);
					DateTime dateTime = new DateTime(dateFormatYYYYMMDD.parse(startDate1));
					for (int i = 0; i < transactionsCount; i++) {
						if (frequency.equals(ONCE_PER_MONTH)) {
							// Once per month
							dateTime = dateTime.plusDays(30);
						} else if (frequency.equals(TWICE_PER_MONTH)) {
							// Twice per month
							dateTime = dateTime.plusDays(15);
						} else if (frequency.equals(ONCE_PER_WEEK)) {
							// Once per week
							dateTime = dateTime.plusDays(7);
						}

						finalDates.add(dateFormatYYYYMMDD.format(dateTime.getMillis()));
					}

					return finalDates;
				}

				String startDate1DDMMMYYYY = dateFormatDDMMMYYYY.format(dateFormatYYYYMMDD.parse(startDate1));

				@SuppressWarnings("deprecation")
				boolean isDateWithinLimits = compareBetweenDate(
						dateFormatDDMMMYYYY.format(new java.util.Date(addDaytoCurrentDate())),
						dateFormatDDMMMYYYY.format(new java.util.Date("30 Dec 2050")), startDate1DDMMMYYYY,
						"dd MMM yyyy");

				if (!isDateWithinLimits) {

					if (frequency.equals(TWICE_PER_MONTH) || frequency.equals(ONCE_PER_MONTH)) {

						Calendar calendar = Calendar.getInstance();
						calendar.set(Calendar.YEAR, Integer.parseInt(fromYear));
						calendar.set(Calendar.MONTH, (Integer.parseInt(fromMonth.split("-")[0]) - 1));
						calendar.add(Calendar.MONTH, 1);

						durationFrom1 = dateFormatYYYYMM.format(calendar.getTime());

						if (frequency.equals(TWICE_PER_MONTH)) {

							startDate1DDMMMYYYY = dateFormatDDMMMYYYY.format(dateFormatYYYYMMDD.parse(startDate2));

							@SuppressWarnings("deprecation")
							boolean isValidDate = compareBetweenDate(
									dateFormatDDMMMYYYY.format(new java.util.Date(addDaytoCurrentDate())),
									dateFormatDDMMMYYYY.format(new java.util.Date("30 Dec 2050")), startDate1DDMMMYYYY,
									"dd MMM yyyy");

							if (!isValidDate) {
								durationFrom2 = durationFrom1;
							}
						}
					}
				}

				if (frequency.equals("1") || frequency.equals(ONCE_PER_WEEK)) {

					Calendar calendar = Calendar.getInstance();

					String strtDate = startDate1;

					for (int i = 0; i <= (Integer.parseInt(noOfTransaction)); i++) {

						try {
							calendar.setTime(dateFormatYYYYMMDD.parse(strtDate));

							if (i != 0) {
								if (frequency.equals(ONCE_PER_MONTH)) {
									calendar.add(Calendar.MONTH, 1);
								} else if (frequency.equals(TWICE_PER_MONTH)) {
									calendar.add(Calendar.MONTH, 1);
								} else if (frequency.equals(ONCE_PER_WEEK)) {
									calendar.add(Calendar.DATE, 7);
								}
							}

							strtDate = dateFormatYYYYMMDD.format(calendar.getTime());

						} catch (Throwable t) {

							Logger.log("Error Schedule Txn " + t.getLocalizedMessage(), "RGUtil.java","RGUtil", null, Logger.DEBUG, groupId);
						}

						finalDates.add(strtDate);
					}
				} else if (frequency.equals(TWICE_PER_MONTH) || frequency.equals(ONCE_PER_MONTH)) {

					ArrayList<String> dates = getDatesBetweenDates(durationFrom1, durationTo1, day, true);
					ArrayList<String> datesForTwicePerMonth = new ArrayList<String>();

					int size = dates.size();
					if (frequency.equals(TWICE_PER_MONTH)) {

						datesForTwicePerMonth = getDatesBetweenDates(durationFrom2, durationTo2, day1, true);

						size = datesForTwicePerMonth.size() > dates.size() ? datesForTwicePerMonth.size()
								: dates.size();
					}

					for (int i = 0; i < size; i++) {

						if (datesForTwicePerMonth.size() > dates.size()) {
							if (frequency.equals(TWICE_PER_MONTH) && datesForTwicePerMonth.size() > i) {
								String strtDate1 = (String) datesForTwicePerMonth.get(i);
								finalDates.add(strtDate1);
							}
							if (dates.size() > i) {
								String strtDate = (String) dates.get(i);
								finalDates.add(strtDate);
							}
						} else {
							if (dates.size() > i) {
								String strtDate = (String) dates.get(i);
								finalDates.add(strtDate);
							}
							if (frequency.equals(TWICE_PER_MONTH) && datesForTwicePerMonth.size() > i) {
								String strtDate1 = (String) datesForTwicePerMonth.get(i);
								finalDates.add(strtDate1);
							}
						}
					}
				}

				if (finalDates != null && finalDates.size() > 0) {
					Collections.sort(finalDates);
				} else {
					Logger.log("Error Schedule Txn No dates available between selected months", "RGUtil.java","RGUtil", null, Logger.DEBUG, groupId);
				}
			} else {
				// single date selection
				finalDates.add(dateOneTimePayment);
			}

		} catch (Exception e) {
			Logger.log("Error Schedule Txn final catch " + e.getMessage(), "RGUtil.java","RGUtil", null, Logger.DEBUG, groupId);
		}

		return finalDates;

	}
	
	public static String getStringFomattedDate(String format,String date)
	{
		SimpleDateFormat f = new SimpleDateFormat(format);
		
		Date date1=null;
		
		try 
		{
			 date1= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(date);
		} 
		catch (ParseException e)
		{
			// TODO Auto-generated catch block
			Logger.log("Error parsing date  " , "RGUtil.java","RGUtil", null, Logger.DEBUG);
		}
		
		String formattedDate = "";
		if(null == date1)
			formattedDate =  f.format(new Date());
		else
			formattedDate = f.format(date1);
		
		return formattedDate;
	}
	
	public static String getStringDateFormatterFromTo(String dateString,String fromFormat,String toFormat)
	{
		
		SimpleDateFormat dt = new SimpleDateFormat(fromFormat); 
		
		String formattedDate = "";
		
		Date date = null ;
		try 
		{
			date = dt.parse(dateString);
		} 
		catch (ParseException e)
		{
			// TODO Auto-generated catch block
			Logger.log("Error parsing date  " , "RGUtil.java","RGUtil", null, Logger.DEBUG);
		}
		
		SimpleDateFormat dt1 = new SimpleDateFormat(toFormat);
		
		if(null == date)
			formattedDate =  dateString;
		else
			formattedDate = dt1.format(date);
		
		return formattedDate;
	}
	
	public String getTimeZoneWiseTime(String timeZoneFrom, String timeZoneTo, String timeToConvert, String groupId)
	{
		String convertedTime = "";
		
		try 
		{
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer query = new StringBuffer();
			ArrayList result = new ArrayList();
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			{
				if("India Standard Time".equals(timeZoneFrom))
					timeZoneFrom = "Asia/Kolkata";
				
				if("India Standard Time".equals(timeZoneTo))
					timeZoneTo = "Asia/Kolkata";	
				
				//TEMP Fix, check all the calling places of this method and update the format there
				if(timeToConvert.contains(" AM")) {
					timeToConvert = timeToConvert.replace(" AM", "");
				}
				
				if(timeToConvert.contains(" PM")) {
					timeToConvert = timeToConvert.replace(" PM", "");
				}
				
				//query.append(" Select \"India_tz\" AT TIME ZONE ? as \"C_TimeZone\" from ( select TO_TIMESTAMP((select TO_CHAR(TO_DATE( '" + timeToConvert +"' ,'YYYY-MM-DD HH:MI AM'),'YYYY-MM-DD HH24:MI') from dual),'YYYY-MM-DD hh24:mi:ss') AT TIME ZONE ?  as \"India_tz\" from dual ) A  "); 

				//query.append("  Select India_tz AT TIME ZONE ?  from (select TIMESTAMP  ?  AT TIME ZONE ? as India_tz from dual ) A ");

				if("AU".equals(groupId) || "IAU".equals(groupId))
				{
					query.append(" SELECT CAST(FROM_TZ(TO_TIMESTAMP('" + timeToConvert + "', 'YYYY-MM-DD HH24:MI:SS'), 'UTC')  AT TIME ZONE '" + timeZoneFrom + "' AS TIMESTAMP) AS ist_time FROM dual ");
					
					Logger.log("holidayCheck query for AU : " + query + "\n timeToConvert : " + timeToConvert + "\n timeZoneFrom : " + timeZoneFrom, "RGUtil.java","RGUtil", null, Logger.INFO, groupId);
				}
				else
				{
					query.append("WITH a AS (			");
					query.append(" SELECT				");
					query.append("  to_timestamp((		");
					query.append("     SELECT			");
					query.append("          TO_CHAR(TO_DATE('" + timeToConvert + "', 'YYYY-MM-DD HH24:MI:SS'), 'YYYY-MM-DD HH24:MI')  ");
					query.append("      FROM			");
					query.append("             dual		");
					query.append("      ), 'YYYY-MM-DD hh24:mi:ss') AT TIME ZONE '"  + timeZoneFrom + "' AS \"India_tz\"  ");
					query.append("   FROM				");
					query.append("       dual			");
					query.append(")						");
					query.append(" SELECT				");
					query.append("    \"India_tz\" AT TIME ZONE '"  + timeZoneTo + "'  AS \"C_TimeZone\"   ");
					query.append(" FROM					");
					query.append("  a					");
				}	
				//params.add(timeToConvert);
				//paramTypes.add(0);	
				//params.add(timeZoneFrom);
				//paramTypes.add(0);
				//params.add(timeZoneTo);
				//paramTypes.add(0);
			}
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			{ // Normalize India timezone
			    if ("India Standard Time".equals(timeZoneFrom))
			        timeZoneFrom = "Asia/Kolkata";

			    if ("India Standard Time".equals(timeZoneTo))
			        timeZoneTo = "Asia/Kolkata";

			    // Remove AM/PM if present
			    if (timeToConvert.contains(" AM"))
			        timeToConvert = timeToConvert.replace(" AM", "");

			    if (timeToConvert.contains(" PM"))
			        timeToConvert = timeToConvert.replace(" PM", "");

			    /*
			     * PostgreSQL expects:
			     * to_timestamp('YYYY-MM-DD HH24:MI:SS', format)
			     * and uses IANA timezones
			     */

			    if ("AU".equals(groupId) || "IAU".equals(groupId))
			    {
			        
			        query.append(
			            " SELECT (to_timestamp('" + timeToConvert + "', 'YYYY-MM-DD HH24:MI:SS') " +
			            " AT TIME ZONE 'UTC' AT TIME ZONE '" + timeZoneFrom + "') AS ist_time "
			        );

			        Logger.log(
			            "holidayCheck query for AU (PostgreSQL): " + query +
			            "\n timeToConvert : " + timeToConvert +
			            "\n timeZoneFrom : " + timeZoneFrom,
			            "RGUtil.java", "RGUtil", null, Logger.INFO, groupId
			        );
			    }
			    else
			    {
			       
			        query.append(
			            " SELECT (to_timestamp('" + timeToConvert + "', 'YYYY-MM-DD HH24:MI:SS') " +
			            " AT TIME ZONE '" + timeZoneFrom + "' AT TIME ZONE '" + timeZoneTo + "') AS \"C_TimeZone\" "
			        );
			    }
			}
			else
			{
				if("ALN".equals(groupId))
				{
					query.append(" SELECT					");
					query.append("		GETDATE() AT TIME ZONE 'UTC' AT TIME ZONE ? 	");					
					
					params.add(timeZoneTo);
					paramTypes.add(0);	
					
				}else
				{
					query.append(" SELECT					");
					query.append("		CONVERT(DATETIME2(0), ?, 126) AT TIME ZONE ? AT TIME ZONE  ?	");
				
				params.add(timeToConvert);
				paramTypes.add(0);
				params.add(timeZoneFrom);
				paramTypes.add(0);
				params.add(timeZoneTo);
				paramTypes.add(0);	
				
				}
			}
			
			try 
			{
				result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in holidayCheck", "RGUtil.java","RGUtil", t, Logger.CRITICAL, groupId);
			}
			
			if(result != null && result.size() > 0)
			{
				String [] temp	= (String [])result.get(0);
				
				convertedTime = temp[0] == null ? "" : temp[0];
			}
		} 
		catch (Exception e) 
		{
			Logger.log("Error in getTimeZoneWiseTime.RGUtil", "RGUtil.java","RGUtil", e, Logger.CRITICAL, groupId);
		}
		
		return convertedTime;
	}
	
	public static int getDateDiffInDays(String lastdate,java.util.Date nowDate,String groupId)
	{
		java.text.SimpleDateFormat format = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		java.util.Date d1 = null;
		long diffDays =-1;
		
		if(!"".equals(lastdate))
		{
			try 
			{
				d1 = format.parse(lastdate);
			   
			} catch (Throwable t) 
			{
				Logger.log("Error in getDateDiffInDays: " , "RGUser.java", "RGUser", t, Logger.CRITICAL, groupId);
			}
			
			long diff = nowDate.getTime() - d1.getTime();
			diffDays = (diff / (1000*60*60*24)) % 365;   
	
		}
		else
		{
			Logger.log("getDateDiffInDays :lastdate cannot be blank: " , "RGUser.java", "RGUser", null, Logger.INFO, groupId);
		}
		
		return  (int)diffDays;
	}
	
//	public String encryptAES(String value)
//    {
//		
//		String key = EnvProperties.getPropertyValue("RGUTIL_KEY");
//	    String initVector = EnvProperties.getPropertyValue("RGUTIL_INIT_VECTOR");
//	    
//        try
//        {
//            IvParameterSpec iv = new IvParameterSpec(initVector.getBytes("UTF-8"));
//            SecretKeySpec skeySpec = new SecretKeySpec(key.getBytes("UTF-8"), "AES");
//
//            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5PADDING");
//            cipher.init(Cipher.ENCRYPT_MODE, skeySpec);
//            //cipher.init(Cipher.DECRYPT_MODE,)
//
//            byte[] encrypted = cipher.doFinal(value.getBytes());
//            //return Base64.encodeBase64String(encrypted);
//            //return Base64.encodeBase64(encrypted);
//            return  new String(Base64.getEncoder().encodeToString(encrypted));
//        }
//        catch (Exception ex)
//        {
//			Logger.log("Error in encryptAES() : ", "RGUtil.java","RGUtil", ex, Logger.CRITICAL);
//        }
//        return null;
//    }
//
//    public static String decryptAES(String encrypted)
//    {
//        String key = EnvProperties.getPropertyValue("RGUTIL_KEY");
//	    String initVector = EnvProperties.getPropertyValue("RGUTIL_INIT_VECTOR");
//        String decryptedString = "";
//        
//        try
//        {
//            IvParameterSpec iv = new IvParameterSpec(initVector.getBytes("UTF-8"));
//            SecretKeySpec skeySpec = new SecretKeySpec(key.getBytes("UTF-8"), "AES");
//
//            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5PADDING");
//            //cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);
//            cipher.init(Cipher.DECRYPT_MODE, skeySpec);
//            //byte[] original = cipher.doFinal(Base64.decodeBase64(encrypted));
//            byte[] original = cipher.doFinal(Base64.getDecoder().decode(encrypted));
//
//            decryptedString = new String(original);
//        }
//        catch (Exception ex)
//        {
//        	Logger.log("Error while executing decryptAES:", "RGUtil.java","RGUtil", ex, Logger.CRITICAL);
//        }
//
//        return decryptedString;
//    }
    
    public static String rsaEncryption(String modulusString,String publicExponentString,String data)
	{
		byte[] modulusBytes = org.apache.commons.codec.binary.Base64.decodeBase64(modulusString);
		byte[] exponentBytes = org.apache.commons.codec.binary.Base64.decodeBase64(publicExponentString);
		BigInteger modulus = new BigInteger(1, modulusBytes);
		BigInteger publicExponent = new BigInteger(1, exponentBytes);

		RSAPublicKeySpec rsaPubKey = new RSAPublicKeySpec(modulus, publicExponent);
		KeyFactory fact = null;
		PublicKey pubKey = null;
		Cipher cipher = null;
		byte[] plainBytes = null;
		byte[] cipherData = null;
		String encryptedStringBase64="";
		try 
		{
			fact = KeyFactory.getInstance("RSA");
			pubKey = fact.generatePublic(rsaPubKey);
			cipher = Cipher.getInstance("RSA/ECB/PKCS1PADDING");
			cipher.init(Cipher.ENCRYPT_MODE, pubKey);
			//plainBytes = data.getBytes("UTF-16LE");
			plainBytes = data.getBytes("UTF-8");
			cipherData = cipher.doFinal(plainBytes);
			encryptedStringBase64 = org.apache.commons.codec.binary.Base64.encodeBase64String(cipherData);
		} 
		catch (NoSuchAlgorithmException t) {
			Logger.log("Error while executing rsa encryption NoSuchAlgorithmException:", "RGUtil.java","RGUtil", t, Logger.CRITICAL);
		}
		catch (InvalidKeySpecException t) {
			Logger.log("Error while executing rsa encryption InvalidKeySpecException:", "RGUtil.java","RGUtil", t, Logger.CRITICAL);
		}
		catch (NoSuchPaddingException t) {
			Logger.log("Error while executing rsa encryption NoSuchPaddingException:", "RGUtil.java","RGUtil", t, Logger.CRITICAL);
		}
		catch (InvalidKeyException t) {
			Logger.log("Error while executing rsa encryption UnsupportedEncodingException:", "RGUtil.java","RGUtil", t, Logger.CRITICAL);
		}
		catch (UnsupportedEncodingException t) {
			Logger.log("Error while executing rsa encryption UnsupportedEncodingException:", "RGUtil.java","RGUtil", t, Logger.CRITICAL);
		}
		catch (IllegalBlockSizeException t) {
			Logger.log("Error while executing rsa encryption IllegalBlockSizeException:","RGUtil.java","RGUtil", t, Logger.CRITICAL);
		} 
		catch (BadPaddingException t) {
			Logger.log("Error while executing rsa encryption BadPaddingException:", "RGUtil.java","RGUtil", t, Logger.CRITICAL);
		}
		catch(Exception t)
		{
			Logger.log("Error while executing rsa encryption:", "RGUtil.java","RGUtil", t, Logger.CRITICAL);
		}
		
		return encryptedStringBase64;
	}
    
    public static String decryptRIBInterdata(String encData) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException 
    {
      String secretKey = EnvProperties.getPropertyValue("RIB_Secret_Key");
    	
      SecretKeySpec skeySpec = new SecretKeySpec(secretKey.getBytes(), "AES");
      Cipher cipher = Cipher.getInstance("AES");

      cipher.init(Cipher.DECRYPT_MODE, skeySpec);
      
      return new String(cipher.doFinal(Base64.getDecoder().decode(encData)));
   }
    
    public static String removeSpecialCharacters(String input) {
		input = input.trim();
		String resultString = input;

		if(!input.equals(""))
		{
			String validStr = " 0123456789abcdefghijklmnopqrstuvwxyz.ABCDEFGHIJKLMNOPQRSTUVWXYZ,-_/()";
			int strLen = input.length();		
			char charArray[] = input.toCharArray();
			
			for(int i=0;i<strLen;i++) 
			{				
				if((validStr.indexOf(charArray[i]))== -1)
				{
					input = input.replace(charArray[i],' ');
				}
			}
		}
		
		try {
			input = input.trim();
			input = input.replaceAll("[\n\r\t()/.]", " ");
			input = input.replaceAll("[$&+;:=?@#|-]", " ");
			input = input.replaceAll(",", " ");
			resultString = input.replaceAll("   ", " ").replaceAll("  ", " ").trim();
		} catch (Throwable t) {
			resultString = input;
			Logger.log("Some error occured while removing special character : ", "RGUtil.java","RGUtil", t, Logger.CRITICAL);
		}
		return resultString;
	}
  
//    public static String encryptBenefitAES(String key, String encryptString) throws Exception 
//    {
//		String AES_IV = "PGKEYENCDECIVSPC";
//
//		byte[] encryptedText = null;
//
//		IvParameterSpec ivspec = null;
//
//		SecretKeySpec skeySpec = null;
//
//		Cipher cipher = null;
//
//		byte[] text = null;
//
//		String s = null;
//
//		try 
//		{
//			ivspec = new IvParameterSpec(AES_IV.getBytes("UTF-8"));
//
//			skeySpec = new SecretKeySpec(key.getBytes("UTF-8"), "AES");
//
//			cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
//
//			cipher.init(Cipher.ENCRYPT_MODE, skeySpec, ivspec);
//
//			text = encryptString.getBytes("UTF-8");
//
//			encryptedText = cipher.doFinal(text);
//
//			s = ByteArrayToHexString(encryptedText);
//		} 
//		catch (Exception e) 
//		{
//			Logger.log("Error in encryptBenefitAES() : ", "RGUtil.java","RGUtil", e, Logger.CRITICAL);
//		}
//		finally
//		{
//			encryptedText = null;
//			ivspec = null;
//			skeySpec = null;
//			cipher = null;
//			text = null;
//		}
//
//		return s.toUpperCase();
//
//	}
//
//	public static String decryptBenefitAES(String key, String encryptedString) throws Exception {
//
//		String AES_IV = "PGKEYENCDECIVSPC";
//
//		SecretKeySpec skeySpec = null;
//
//		IvParameterSpec ivspec = null;
//
//		Cipher cipher = null;
//
//		byte[] textDecrypted = null;
//
//		try 
//		{
//			byte[] b = hexStringToByteArray(encryptedString);
//
//			skeySpec = new SecretKeySpec(key.getBytes("UTF-8"), "AES");
//
//			ivspec = new IvParameterSpec(AES_IV.getBytes("UTF-8"));
//
//			cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
//
//			cipher.init(Cipher.DECRYPT_MODE, skeySpec, ivspec);
//
//			textDecrypted = cipher.doFinal(b);
//
//		} 
//		catch (Exception e)
//		{
//
//			Logger.log("Error in decryptBenefitAES() : ", "RGUtil.java","RGUtil", e, Logger.CRITICAL);
//
//		}
//		finally
//		{
//			skeySpec = null;
//			ivspec = null;
//			cipher = null;
//
//		}
//		
//		return new String(textDecrypted);
//
//	}

//	public static String ByteArrayToHexString(byte[] bytes) {
//		final char[] hexArray = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };
//		char[] hexChars = new char[bytes.length * 2]; // Each byte has two hex characters (nibbles)
//		int v;
//		for (int j = 0; j < bytes.length; j++) {
//			v = bytes[j] & 0xFF; // Cast bytes[j] to int, treating as unsigned value
//			hexChars[j * 2] = hexArray[v >>> 4]; // Select hex character from upper nibble
//			hexChars[j * 2 + 1] = hexArray[v & 0x0F]; // Select hex character from lower nibble
//		}
//		return new String(hexChars);
//	}
//
//	public static byte[] hexStringToByteArray(String s) {
//		int len = s.length();
//		byte[] data = new byte[len / 2];
//		for (int i = 0; i < len; i += 2) {
//			data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4) + Character.digit(s.charAt(i + 1), 16));
//		}
//		return data;
//	}
	
	public static String addExtraHours(String givenDate,String format,int hours) {

		String finalDate = "";
		SimpleDateFormat sdf = new SimpleDateFormat(format);

    	Calendar cal = Calendar.getInstance();
    	
    	try 
    	{
			cal.setTime(sdf.parse(givenDate));
		} 
    	catch (Throwable t) 
		{
			Logger.log("Error in addExtraHours", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
    	
    	cal.add(Calendar.HOUR_OF_DAY, hours); 
    	
    	finalDate = sdf.format(cal.getTime());
    	
    	return finalDate;
	}
	
	public static String getStringFomattedDate(String toFormat,String date,String fromFormat)
	{
		SimpleDateFormat f = new SimpleDateFormat(toFormat);
		
		Date date1=null;
		
		try 
		{
			 date1= new SimpleDateFormat(fromFormat).parse(date);
		} 
		catch (ParseException e)
		{
			// TODO Auto-generated catch block
			Logger.log("Error parsing date  " , "RGUtil.java","RGUtil", e, Logger.DEBUG);
		}
		
		String formattedDate = "";
		if(null == date1)
			formattedDate =  f.format(new Date());
		else
			formattedDate = f.format(date1);
		
		return formattedDate;
	}
	
	public static int convertNumber(String num)
	{
		  int digit=0;
		  String actualNumber="";
		  for (int i = 0; i < num.length(); i++) {
			  
			  digit=Integer.parseInt(""+num.charAt(i));
			  
			  if (digit == 0)
                digit = 8;
			  else if (digit == 1)
                digit = 6;
			  else if (digit == 2)
                digit = 1;
			  else if (digit == 3)
                digit = 0;
			  else if (digit == 4)
                digit = 5;
			  else if (digit == 5)
                digit = 9;
			  else if (digit == 6)
                digit = 2;
			  else if (digit == 7)
                digit = 4;
			  else if (digit == 8)
                digit = 3;
			  else if (digit == 9)
                digit = 7;
			  
			  actualNumber=actualNumber+""+digit;
            
		    }
		    
		  return Integer.parseInt(actualNumber);
	}
	
	public static ArrayList validateKeywordMatch(String firstName, String lastName, String groupId) 
	{

		ArrayList keywordsResult  = new ArrayList();	
		ArrayList keywordsMatchedData  = new ArrayList();	
		SiteValidations siteValidation = new SiteValidations();
		
		//Logic 1 start
		if(firstName.indexOf(" ") > -1)
		{
			String firstNameArr[] = firstName.split(" ");
			
			for (int j = 0; j < firstNameArr.length; j++)
			{
				try
				{
					keywordsResult = siteValidation.validateCorpKeyWordMatch1(firstNameArr[j],"");
				}
				catch(Throwable t)
				{
					Logger.log("API_Receiver : \n result "+keywordsResult.size(), "RGUtil.java", "RGUtil", t, Logger.CRITICAL,groupId);
				}
				
				if((null != keywordsResult && keywordsResult.size() > 0))
				{	
					for (int i = 0; i < keywordsResult.size(); i++) 
					{
						keywordsMatchedData.add(keywordsResult.get(i));
					}
				}
			}
		}
		
		if(lastName.contains(" "))
		{
			String lastNameArr[] = lastName.split(" ");
			
			for (int j = 0; j < lastNameArr.length; j++)
			{
				try
				{
					keywordsResult = siteValidation.validateCorpKeyWordMatch1(lastNameArr[j],"");
				}
				catch(Throwable t)
				{
					Logger.log("API_Receiver : \n result "+keywordsResult.size(), "RGUtil.java", "RGUtil", t, Logger.CRITICAL,groupId);
				}
				
				if((null != keywordsResult && keywordsResult.size() > 0))
				{	
					for (int i = 0; i < keywordsResult.size(); i++) 
					{
						keywordsMatchedData.add(keywordsResult.get(i));
					}
				}
			}
		}
		//Logic 1 end
		
		//Logic 3 start
		try
		{
			keywordsResult = siteValidation.validateCorpKeyWordMatch1(firstName+" "+lastName,"");
		}
		catch(Throwable t)
		{
			Logger.log("API_Receiver : \n result "+keywordsResult.size(), "RGUtil.java", "RGUtil", t, Logger.CRITICAL,groupId);
		}
		
		if((null != keywordsResult && keywordsResult.size() > 0))
		{	
			for (int i = 0; i < keywordsResult.size(); i++) 
			{
				keywordsMatchedData.add(keywordsResult.get(i));
			}
		}
		
		try
		{
			keywordsResult = siteValidation.validateCorpKeyWordMatch1(lastName+" "+firstName,"");
		}
		catch(Throwable t)
		{
			Logger.log("API_Receiver : \n result "+keywordsResult.size(), "RGUtil.java", "RGUtil", t, Logger.CRITICAL,groupId);
		}
		
		if((null != keywordsResult && keywordsResult.size() > 0))
		{	
			for (int i = 0; i < keywordsResult.size(); i++) 
			{
				keywordsMatchedData.add(keywordsResult.get(i));
			}
		}
		//Logic 3 end
		
		//Logic 2 start
		try
		{
			keywordsResult = siteValidation.validateCorpKeyWordMatch1(firstName,lastName);
		}
		catch(Throwable t)
		{
			Logger.log("API_Receiver : \n result "+keywordsResult.size(), "RGUtil.java", "RGUtil", t, Logger.CRITICAL,groupId);
		}
		
		if((null != keywordsResult && keywordsResult.size() > 0))
		{	
			for (int i = 0; i < keywordsResult.size(); i++) 
			{
				keywordsMatchedData.add(keywordsResult.get(i));
			}
		}
		//Logic 2 end
		
		Logger.log("API_Receiver : \n result "+keywordsResult.size()+":"+keywordsResult, "RGUtil.java", "RGUtil", null, Logger.INFO,groupId);
		
		return keywordsMatchedData;
	}
	
	public boolean checkCrossBorderNationalityTrasaction(ArrayList userData)
	{
		boolean checkNationality = false;
		
		String nationalityCode = userData.get(2) == null ? "" : (String)userData.get(2);
		String recvCountryCode = userData.get(3) == null ? "" : (String)userData.get(3);
		String sendCountryCode = userData.get(4) == null ? "" : (String)userData.get(4);
		
		String SEND_COUNTRY_NATIONALITY_CHECK = EnvProperties.getPropertyValue("SEND_COUNTRY_NATIONALITY_CHECK") == null ? "TRUE" : EnvProperties.getPropertyValue("SEND_COUNTRY_NATIONALITY_CHECK");
		
		if(("BH".equals(nationalityCode) && "BH".equalsIgnoreCase(sendCountryCode) && "TRUE".equals(SEND_COUNTRY_NATIONALITY_CHECK))|| ("AE".equals(nationalityCode) && "AE".equalsIgnoreCase(sendCountryCode) && "TRUE".equals(SEND_COUNTRY_NATIONALITY_CHECK)))
		{
			checkNationality = false;
		}
		else if(nationalityCode.equals(recvCountryCode))
		{
			checkNationality = false;
		}
		else
		{
			checkNationality = true;	
		}
		
		Logger.log("recvCountryCode :  "+recvCountryCode + " nationalityCode :"+nationalityCode + " checkNationality :"+checkNationality, "RGUtil.java", "RGUtil", null, Logger.INFO,(String)userData.get(0));

		return checkNationality;
	}
	
	public String getPropertyValueFromDBIfAvailable(String groupId, String proeprtyName, String existingValue) {
		// This will override the value with DB Values, if they are available with same name
		Logger.log("getPropertyValueIfAvailable : groupId = " + groupId + "| proeprtyName = " + proeprtyName + " |existingValue = " + existingValue, "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
		if ("HDFC".equals(groupId)) {
			String propertyValue = new PropertyManager().getPropertyValue(proeprtyName, groupId);
			if (propertyValue != null && !propertyValue.isEmpty()) {
				Logger.log("getPropertyValueIfAvailable value found = " + propertyValue, "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
				return propertyValue;
			}
		}
		// send null always if value not found to avoid multiple checks 
		return null;
	}
	
	public static String delSpaces(String str){
        int space=0;
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<str.length();i++)
        {
            if(str.charAt(i)!=' ')
            {
                sb.append(str.charAt(i));  // add character
                space=0;
            }
            else
            {
                space++;
                if(space==1){       // add 1st space
                    sb.append(" ");
                }
            }
        }
        return new String(sb.toString());
	}
    
	public static String getFullWord(String reqData,String blackListWord)
	{
		String firstword = reqData.substring(0,reqData.indexOf(blackListWord));
		String secondWord = reqData.substring(reqData.indexOf(blackListWord),reqData.length());
		String finalWord ="";
		
		//if(firstword.indexOf(" ") > -1)
		if(firstword.indexOf(" ") > -1 && firstword.indexOf(" ") > firstword.indexOf("\""))
		{
			finalWord = firstword.substring(firstword.lastIndexOf(" ")+1,firstword.length());
		}
		//else if(firstword.indexOf("\"") > -1)
		else if(firstword.indexOf("\"") > -1 && firstword.indexOf("\"") > firstword.indexOf(" "))
		{
			finalWord = firstword.substring(firstword.lastIndexOf("\"")+1,firstword.length());
		}
		else
		{
			finalWord = firstword.substring(0,firstword.length());
		}
		
		//if(secondWord.indexOf(" ") > -1)
		if(secondWord.indexOf(" ") > -1 && secondWord.indexOf(" ") < secondWord.indexOf("\""))
		{
			finalWord =finalWord + secondWord.substring(0,secondWord.indexOf(" "));
		}
		//else if(secondWord.indexOf("\"") > -1)
		else if(secondWord.indexOf("\"") > -1 && secondWord.indexOf("\"") < secondWord.indexOf(" "))
		{
			finalWord = finalWord + secondWord.substring(0,secondWord.indexOf("\""));
		}
		else
		{
			finalWord = finalWord + secondWord.substring(0,secondWord.length());
		}
		
		try
		{
			if(finalWord.indexOf(":") > -1)
			{
				finalWord = finalWord.split(":")[1];
			}
		}
		catch(Throwable t)
		{
			Logger.log("finalWord : "+finalWord, "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}	
		
		finalWord = finalWord.replaceAll("\\<.*?\\>","").replaceAll("%3c.*?%3e","").replaceAll("\\<.*?%3e","").replaceAll("%3c.*?\\>","").replaceAll("alert[ ]*\\(.*?\\)", "").replaceAll("\"","").replaceAll(",", "");
		
		return finalWord;
	}
	
	public static String replaceUniCode(String value) {
		try
		{
			value = value.replaceAll("amp;", "&").replaceAll("&excl;", "!").replaceAll("&num;", "#").replaceAll("&dollar;", "$").replaceAll("&commat; ", "@").
				replaceAll("&percnt;", "%").replaceAll("&ast;", "*").replaceAll("&ast;", "*").replaceAll("&lpar;", "(").replaceAll("&rpar;", ")").replaceAll
				("&minus;", "-").replaceAll("&plus;", "+").replaceAll("&nbsp", " ").replaceAll("&colon;", ":").replaceAll("&semi;", ";").replaceAll("&sol;", "/")
				.replaceAll("&sol;", "'\'");
		}
		catch(Throwable t)
		{
			Logger.log("exception during  replaceUniCode: "+value, "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}	
		return value;
	}
	
	public static String replaceSalutation(String value) {
		try
		{
			value = value.replaceAll("Ms.", "").replaceAll("Mr.", "").replaceAll("Mrs.", "").replaceAll("Miss", "").replaceAll("Dr.", "").replaceAll("Prof.", "").
			replaceAll("Lady", "").replaceAll("Sir", "").replaceAll("Capt.", "").replaceAll("Major", "").replaceAll("Col.", "").replaceAll("The Hon.", "").
			replaceAll("Cmdr.", "").replaceAll("Brgdr.", "").replaceAll("Judge", "").replaceAll("Lord", "").replaceAll("Sir", "").replaceAll("Ma'am", "").
			replaceAll("Madam", "");
			
			value = value.trim();
		}
		catch(Throwable t)
		{
			Logger.log("exception during replaceSalutation: "+value, "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}	
		return value;
	}
	
	public static DocumentBuilderFactory getDocumentBuilderFactory() {
		
		DocumentBuilderFactory factory;
		String version = System.getProperty("java.version");
		if (version.startsWith("1.")) { // Java 8 or lower starts with 1.
			factory = DocumentBuilderFactory.newInstance();
			factory.setAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_DTD, "");
			factory.setAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
		} else {
			// this can be used for Java 9 and above version
			//factory = DocumentBuilderFactory.newDefaultInstance();
			
			// till java 8 we can use this 
			

			// new change suggested for JDK 17 update 
			factory = DocumentBuilderFactory.newInstance();
			try {
				factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
				factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
				factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
			} catch (ParserConfigurationException e) {
				Logger.log("exception occurred in getDocumentBuilderFactory", "RGUtil.java", "RGUtil", e, Logger.CRITICAL);
			}
			factory.setExpandEntityReferences(false);
		}
		return factory;
	}
	
	//AmountToWord convert ALN start 
	private static final String[] units = { "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
			"Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen",
			"Nineteen" };

	private static final String[] tens = { "", "", "Twenty-", "Thirty-", "Forty-", "Fifty-", "Sixty-", "Seventy-",
			"Eighty-", "Ninety-" };

	private static final String[] thousands = { "", "Thousand", "Million", "Billion ", "Trillion", "Quadrillion", "Quintillion", "Sextillion" };
	
	public static String convertToWords(double number) {
		if (number == 0) {
			return "Zero";
		}

		String[] parts = String.valueOf(number).split("\\.");
		int integerPart = Integer.parseInt(parts[0]);
		int decimalPart = Integer.parseInt(parts[1]);
 		String integerWords = convertIntegerPart(integerPart);
 		String decimalWords = convertDecimalPart(decimalPart);
		if (integerWords.isEmpty() && decimalWords.isEmpty()) {
			return "Zero";
		}

		StringBuilder words = new StringBuilder(integerWords);
		if (!integerWords.isEmpty() && !decimalWords.isEmpty()) {
			words.append(" and ");
		}
		words.append(decimalWords);

		return words.toString();
	}
	
	public static String convertToWordsWithCurrency(String number, String currency) {
		if (Double.valueOf(number) == 0.00) {
			return "Zero";
		} 
		
		JSONArray fractionJsonArray = new JSONArray();
		String currency_name = "", fractional_unit = "";
		
		try 
		{
			fractionJsonArray.put(new JSONObject().put("currency_code", ",USD,CAD,AUD,HKD,SGD,NZD,").put("currency_name","Dollars").put("fractional_unit","Cents"))
				.put(new JSONObject().put("currency_code", ",EUR,").put("currency_name", "Euros").put("fractional_unit", "Cents"))
				.put(new JSONObject().put("currency_code", ",CHF,").put("currency_name", "Swiss francs").put("fractional_unit", "Centimes"))
				.put(new JSONObject().put("currency_code", ",AED,").put("currency_name", "Dirhams").put("fractional_unit", "Fils"))
				.put(new JSONObject().put("currency_code", ",GBP,").put("currency_name", "Pounds").put("fractional_unit", "Fils"))
				.put(new JSONObject().put("currency_code", ",INR,").put("currency_name", "Rupees").put("fractional_unit", "Paise"))
				.put(new JSONObject().put("currency_code", ",JPY,").put("currency_name", "Yen").put("fractional_unit", "Sen"))
				.put(new JSONObject().put("currency_code", ",SAR,").put("currency_name", "Riyals").put("fractional_unit", "Halala"))
				.put(new JSONObject().put("currency_code", ",THB,").put("currency_name", "Bahts").put("fractional_unit", "Satang"))
				.put(new JSONObject().put("currency_code", ",GHS,").put("currency_name", "Cedi").put("fractional_unit", "Pesewa"))
				.put(new JSONObject().put("currency_code", ",SGD,").put("currency_name", "Singapore Dollar").put("fractional_unit", "Cents"))
				.put(new JSONObject().put("currency_code", ",MYR,").put("currency_name", "Ringgit").put("fractional_unit", "Sen"))
				.put(new JSONObject().put("currency_code", ",DKK,").put("currency_name", "Krones").put("fractional_unit", "Øre"));
			
			for(int i=0; i<fractionJsonArray.length(); i++)
			{
				JSONObject obj = fractionJsonArray.getJSONObject(i);
			
				String currency_code = obj.getString("currency_code");
				
				if(currency_code.indexOf(","+currency.toUpperCase().toString()+",") > -1)
				{
					currency_name = obj.getString("currency_name");
					fractional_unit = obj.getString("fractional_unit");
				}
			} 
		} 
		catch (Throwable t) 
		{
			Logger.log("exception occurred in fractionJsonArray", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		
		String[] parts = String.valueOf(number).split("\\.");
		
		String integerPart = parts[0] == null ? "0" : parts[0];
		
		//int integerPart = Integer.parseInt(parts[0]);
		
		int decimalPart = 0;

		try {
		    if(parts.length > 1) {
		        decimalPart = Integer.parseInt(parts[1]);
		    }
		} catch(NumberFormatException e) {
		    Logger.log("Decimal part is not a valid integer", "RGUtil.java", "RGUtil", e, Logger.CRITICAL);
		    decimalPart = 0; // or any default value
		}
		
		String integerWords = "";
		
		if("INR".equalsIgnoreCase(currency))
		{
			RGUtil rgutil = new RGUtil();
			integerWords = rgutil.convertRupeesToWords(integerPart);
		}
		else
			integerWords = convertIntegerPart(integerPart);
 		
 		String decimalWords = convertDecimalPartCurrencyWise(decimalPart,currency);
 		
		if (integerWords.isEmpty() && decimalWords.isEmpty()) {
			return "Zero";
		}

		if(decimalPart == 1)
			fractional_unit = fractional_unit.replace("Paise", "Paisa").replace("Cents", "Cent").replace("Centimes", "Centime");
			
		if(null != decimalWords && !"".equals(decimalWords))
			integerWords = integerWords.replace(" and ", " ");
		
		StringBuilder words = new StringBuilder(integerWords + " " + currency_name);
		if (!integerWords.isEmpty() && !decimalWords.isEmpty()) {
			words.append(" and ");		
			words.append(decimalWords + " " + fractional_unit);
		}
		
		return words.toString().replaceAll("\\s+", " ").trim();
	}

	private static String convertIntegerPart(int number) {
		if (number == 0) {
			return "";
		}

		String words = "";
		for (int i = 0; number > 0; i++) {
			if (number % 1000 != 0) {
				words = convertLessThanThousand(number % 1000) + thousands[i] + " " + words;
			}
			number /= 1000;
		}

		return words.trim();
	}
	
	private static String convertIntegerPart(String numberVal) {
		
		Long number = Long.parseLong(numberVal);
		if (number == 0) {
			return "";
		}

		String words = "";
		for (int i = 0; number > 0; i++) {
			if (number % 1000 != 0) {
				words = convertLessThanThousand(number % 1000) + thousands[i] + " " + words;
			}
			number /= 1000;
		}

		return words.trim();
	}

	private static String convertLessThanThousand(long number) {
		if (number == 0) {
			return "";
		} else if (number < 20) {
			return units[(int) number] + " ";
		} else if (number < 100) {
			return tens[(int) (number / 10)] + "" + convertLessThanThousand(number % 10);
		} else {
			return units[(int) (number / 100)] + " Hundred " + convertLessThanThousand(number % 100);
		}
	}
	
	private static String convertLessThanThousand(int number) {
		if (number == 0) {
			return "";
		} else if (number < 20) {
			return units[number] + " ";
		} else if (number < 100) {
			return tens[number / 10] + "" + convertLessThanThousand(number % 10);
		} else {
			return units[number / 100] + " Hundred " + convertLessThanThousand(number % 100);
		}
	}
// for decimal value convert to word
	private static String convertLessThanThousandD(int number) {
		if (number == 0) {
			return "";
		} else if (number < 20) {
			return units[number] + " ";
		} else if (number < 100) {
			return tens[number / 10] + " " + convertLessThanThousandD(number % 10);
		} else {
			return units[number / 100] + " Hundred " + convertLessThanThousandD(number % 100);
		}

	}

	private static String convertDecimalPart(int number) {
		if (number == 0) {
			return "";
		}
 
		// Extract the first three digits as an integer
		int firstThreeDigits = extractFirstThreeDigits(number);

 
		int decimalPlaces = firstThreeDigits;
		String numberString = Integer.toString(decimalPlaces);
		int length = numberString.length();

 
		String words = "";
		for (int i = 0; number > 0; i++) {
			if (number % 1000 != 0) {
				words = convertLessThanThousandD(number % 1000) + thousands[i] + " " + words;
			}
			number /= 1000;
		}

		if (length == 1) {
			words += "Tenths ";
		}
		if (length == 2) {
			words += "Hundredths ";
		}
		if (length == 3) {
			words += "Thousandths ";
		}
		if (length == 4) {
			words += "Ten-Thousandths ";
		}

		return words.trim(); 
	}

	public static String convertDecimalPartCurrencyWise(int number, String currency) {
		if (number == 0) {
			return "";
		}
		
		// Extract the first three digits as an integer
		int firstThreeDigits = extractFirstThreeDigits(number);
 
		int decimalPlaces = firstThreeDigits;
		String numberString = Integer.toString(decimalPlaces);
		int length = numberString.length();
 
		String words = "";
		for (int i = 0; number > 0; i++) {
			if (number % 1000 != 0) {
				words = convertLessThanThousandD(number % 1000) + thousands[i] + " " + words;
			}
			number /= 1000;
		}
		 
		return words.trim(); 
	}

	public static int extractFirstThreeDigits(int num) {
		int absNum = Math.abs(num); // Make sure it's positive
		String numStr = Integer.toString(absNum);

		if (numStr.length() >= 4) {
			String firstThreeDigitsStr = numStr.substring(0, 4);
			return Integer.parseInt(firstThreeDigitsStr);
		} else {
			// Handle the case when the number has less than 3 digits
			// You can return the whole number in this case or handle it differently based
			// on your needs.
			return absNum;
		}
	} 
	
	public static double setDynamicDecimalValueInDouble(double inputValue,String currencyCode)
	{
		String decimalLimit = "";
		
		try
		{
			if("".equals(currencyCode))
			{
				decimalLimit = EnvProperties.getPropertyValue("DEFAULT_DECIMALPLACES") == null ? "0" : EnvProperties.getPropertyValue("DEFAULT_DECIMALPLACES");
			}
			else
			{
				decimalLimit = EnvProperties.getPropertyValue(currencyCode+"_DECIMALPLACES") == null ? "0" : EnvProperties.getPropertyValue(currencyCode+"_DECIMALPLACES");
			}
		}
		catch (Exception e)
		{
			decimalLimit = "0.0000";
			Logger.log("decimalLimit exception in setDynamicDecimalValueInDouble :: " + e, "RGUtil.java", "RGUtil", null, Logger.CRITICAL);
		} 

		double outputVal = 0.00;

		DecimalFormat decimalFormat = new DecimalFormat(decimalLimit);
		
		try
		{
			outputVal = Double.parseDouble(decimalFormat.format(inputValue));
		}
		catch (Exception e)
		{
			Logger.log("exception occurred in setDynamicDecimalValueInDouble", "RGUtil.java", "RGUtil", e, Logger.CRITICAL);
		}
		
		return outputVal;
	}

	public static String setDynamicDecimalValueInString(String inputValue,String currencyCode)
	{
		String decimalLimit = "";
		
		try
		{
			if("".equals(currencyCode))
			{
				decimalLimit = EnvProperties.getPropertyValue("DEFAULT_DECIMALPLACES") == null ? "0" : EnvProperties.getPropertyValue("DEFAULT_DECIMALPLACES");
			}
			else
			{
				decimalLimit = EnvProperties.getPropertyValue(currencyCode+"_DECIMALPLACES") == null ? "0" : EnvProperties.getPropertyValue(currencyCode+"_DECIMALPLACES");
			}
		}
		catch (Exception e)
		{
			decimalLimit = "0.0000";
			Logger.log("decimalLimit exception in setDynamicDecimalValueInString :: " + e, "RGUtil.java", "RGUtil", null, Logger.CRITICAL);
		} 

		String outputVal = "";

		DecimalFormat decimalFormat = new DecimalFormat(decimalLimit);
		
		if(null != inputValue && !"".equals(inputValue))
		{
			try
			{
				outputVal = decimalFormat.format(Double.parseDouble(inputValue));
			}
			catch (Exception e)
			{
				Logger.log("exception occurred in setDynamicDecimalValueInString", "RGUtil.java", "RGUtil", e, Logger.CRITICAL);
			}
		}

		return outputVal;
	}
	//AmountToWord convert ALN end 
	
	public static LinkedHashMap<String,String> getPBCAlfaAccountingParseResponse(String gotResponse,String operation) 
	{
		LinkedHashMap<String,String> resp = new LinkedHashMap<String,String>();
		
		String Status= "",StatusCode="",Balance="",Currency="",CompanyName="",AgentName="",Message="";
		
		try {
			JSONObject getJsonRequest=new JSONObject(gotResponse);
			
			Status = ""+getJsonRequest.get("Status");
			StatusCode =""+getJsonRequest.get("StatusCode");
			Logger.log("StatusCode:"+StatusCode+"\nStatus:"+Status +" operation " + operation, "RGUtil.java", "RGUtil", null, Logger.INFO);
			Message = ""+getJsonRequest.get("Message");
			Message = Message.replaceAll("\"", "");
			Logger.log("Message:"+Message+"\ngotResponse:"+gotResponse +" operation " + operation, "RGUtil.java", "RGUtil", null, Logger.INFO);
			//JSONObject getBal=(JSONObject) getJsonRequest.get("Transactions");
			//JSONArray jsonarrRes =  new JSONArray(""+getBal.get("Result"));
		}			
		 catch (Throwable t) {
			 Logger.log("exception occurred in getPBCAlfaAccountingParseResponse", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		
		resp.put("Status", Status);
		resp.put("StatusCode", StatusCode);
		resp.put("Message", Message);
		
		return resp;	
	}
	
	public static BigDecimal parseBalAmt(String accBalApi)
	{
		BigDecimal accBal = new BigDecimal("0");
		BigDecimal dividend = new BigDecimal("100");
		
		try
		{
			if(null != accBalApi && !"".equals(accBalApi))
			{
				accBal = new BigDecimal(accBalApi);
				
				accBal = accBal.divide(dividend,2,0);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while parsing amount :"+accBalApi+":", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
		}
		return accBal;
	}
	
	//ALN Number to word convert
	 static String numberToWordsALN(long n) {
	        if (n == 0)
	            return ("Zero");

	        String multiplier[] = { "", "Thousand", "Million", "Billion", "Trillion" };

	        String first_twenty[] = { "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
	                "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen",
	                "Nineteen" };

	        String tens[] = { "", "Ten", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety" };

	        String answer = "";
	        int t = 0;
	        while (n > 0) {
	            if (n % 1000 != 0) {
	                answer = helperForConvertNumberALN(n % 1000, first_twenty, tens) + multiplier[t] + " " + answer;
	            }
	            n /= 1000;
	            t++;
	        }
	        return answer.trim();
	    }
	 
	 static String helperForConvertNumberALN(long n, String[] first_twenty, String[] tens) {
	        String result = "";
	        if (n >= 100) {
	            result += first_twenty[(int) n / 100] + " Hundred ";
	            n %= 100;
	        }
	        if (n >= 20) {
	            result += tens[(int) n / 10] + " ";
	            n %= 10;
	        }
	        if (n > 0) {
	            result += first_twenty[(int) n] + " ";
	        }
	        return result;
	    }

	    static String decimalToWordsALN(double decimalPart) {
	        String[] digits = { "Zero", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine" };
	        StringBuilder sb = new StringBuilder("and ");
	        DecimalFormat df = new DecimalFormat("#.########");
	        String decimalString = df.format(decimalPart).substring(2); // Removing "0." from the decimal string
	        for (char digit : decimalString.toCharArray()) {
	            sb.append(digits[Character.getNumericValue(digit)]).append(" ");
	        }
	        return sb.toString().trim();
	    }
	    
	    public static String getTzFormatedDatetime(String coungtryCode ,String dateTime,String groupId)
	    {
	    	ArrayList countryInfoTimeZone = new ArrayList();
			CountryController countryCntrlTimeZone = new CountryController();
			com.api.remitGuru.component.util.RGUtil rgutil1 = new com.api.remitGuru.component.util.RGUtil();

			String timeZoneFrom = "India Standard Time";
			String timeZone_tz = "India Standard Time";
			
			try
			{
				countryInfoTimeZone = countryCntrlTimeZone.getCountryDetails(coungtryCode,groupId);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: getFormatedDatetimeTz()  ", "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);
			}
			
			if(countryInfoTimeZone != null && countryInfoTimeZone.size() > 0)
			{
				String [] temp	= (String [])countryInfoTimeZone.get(0);			 
				timeZone_tz		= (temp[9] == null) ? "India Standard Time" : temp[9];
				String timeZone_tz_temp = timeZone_tz;
				
				CurrentThreadRequest.set(attributes -> { 
					attributes.put(RequestAttributeTypes.TIMEZONE_TZ,timeZone_tz_temp);
				});
				
				}
			
			if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
				timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
			 
				String zoneDateTime=rgutil1.getTimeZoneWiseTime(timeZoneFrom, timeZone_tz, RGUtil.getFomattedDate(dateTime, new Date()), groupId);
				SimpleDateFormat DateTzInputFormat= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS"); 
				SimpleDateFormat DateTzOutPutFormat= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss a");
				
				try {
					String finalDateTimeTz=DateTzOutPutFormat.format(DateTzInputFormat.parse(zoneDateTime));
					 return finalDateTimeTz;
				} catch (ParseException t) {
					Logger.log("Error in formatting timezone getFormatedDatetimeTz", "RGUtil.java", "RGUtil", t, Logger.CRITICAL, groupId);
					 return null;	
				}
 				  
	    }
	    
	    public static String urlEncoder(String data)
		{
	    	String urlencodedVAlue = data;
	    	
	    	try
			{
	    		urlencodedVAlue = URLEncoder.encode(data,"UTF-8");
			}
	    	catch(Throwable t)
			{
				Logger.log("Error while urlEncoder :"+urlencodedVAlue+":", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
				urlencodedVAlue = data;
			}
			
			return urlencodedVAlue;
		}
	    
	    public static String checkBlankorNull(String data,String defaultValue)
		{
	    	if(null == defaultValue || "".equals(defaultValue))
	    	{
	    		defaultValue = "";
	    	}
	    	
	    	if(null == data || "".equals(data))
	    	{
	    		data = defaultValue;
	    	}
	    	
			return data;
		}
	
	    public static String maskPattern(String email) {
		    final int at = email.indexOf("@");

		    if (at <= 4) {
		        // If the prefix is too short (â‰¤ 4), just mask everything except the first char
		        return email.charAt(0) + "***" + email.substring(at);
		    }

		    String prefix = email.substring(0, at);
		    String suffix = email.substring(at);

		    String firstTwo = prefix.substring(0, 2);
		    String lastTwo = prefix.substring(prefix.length() - 2);

		    String masked = new String(new char[prefix.length() - 4]).replace("\0", "*");

		    return firstTwo + masked + lastTwo + suffix;
		}
	    
	    public static Map<String, String> getCountryTimeZoneMap() 
	    {
	    	Map<String, String> countryTimeZones = new HashMap<>();

	    	countryTimeZones.put("US", "America/New_York");     // United States
	    	countryTimeZones.put("GB", "Europe/London");        // United Kingdom
	    	countryTimeZones.put("SG", "Asia/Singapore");       // Singapore
	    	countryTimeZones.put("IN", "Asia/Kolkata");         // India
	    	countryTimeZones.put("AU", "Australia/Sydney");     // Australia
	    	countryTimeZones.put("CA", "America/Toronto");      // Canada
	    	countryTimeZones.put("CN", "Asia/Shanghai");        // China
	    	countryTimeZones.put("JP", "Asia/Tokyo");           // Japan
	    	countryTimeZones.put("DE", "Europe/Berlin");        // Germany
	    	countryTimeZones.put("FR", "Europe/Paris");         // France
	    	countryTimeZones.put("RU", "Europe/Moscow");        // Russia (western)
	    	countryTimeZones.put("BR", "America/Sao_Paulo");    // Brazil
	    	countryTimeZones.put("ZA", "Africa/Johannesburg");  // South Africa
	    	countryTimeZones.put("AE", "Asia/Dubai");           // UAE
	    	countryTimeZones.put("MX", "America/Mexico_City");  // Mexico
	    	countryTimeZones.put("KR", "Asia/Seoul");           // South Korea
	    	countryTimeZones.put("IT", "Europe/Rome");          // Italy
	    	countryTimeZones.put("ES", "Europe/Madrid");        // Spain
	    	countryTimeZones.put("NG", "Africa/Lagos");         // Nigeria
	    	countryTimeZones.put("AR", "America/Argentina/Buenos_Aires"); // Argentina

	    	return countryTimeZones;
	    }
	    
	    public static String convertDateCountryWise(String countryCode, String dateToConevrt) 
	    {
	    	String convertedDate = "";
	    	
	    	try
	    	{
			    Map<String, String> map = getCountryTimeZoneMap();
			    String timeZoneCountry = map.get(countryCode);
		
			    /*
				String utcString = dateToConevrt;  // ISO 8601 format
		        Instant instant = Instant.parse(utcString);
		
		        // Convert to US time zone (Eastern Time)
		        ZonedDateTime usTime = instant.atZone(ZoneId.of(timeZoneCountry));
		
		        // Format and print
		        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
		        convertedDate = usTime.format(formatter);
		        */
		        	
		        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ");

		        ZonedDateTime utcDateTime = ZonedDateTime.parse(dateToConevrt, inputFormatter);

		        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

		        ZonedDateTime localTime = utcDateTime.withZoneSameInstant(ZoneId.of(timeZoneCountry));
		        convertedDate = localTime.format(outputFormatter);		        
	    	}
	    	catch(Throwable t)
			{
				Logger.log("Error while convertDateCountryWise :", "RGUtil.java", "RGUtil", t, Logger.CRITICAL);
			}
	    	
	    	return convertedDate.trim();
	    }
	    
	    public static String getMaskedEmail(String email, String userId, String groupId) {
	        if (email == null || email.isEmpty()) {
	            return "Invalid Email";
	        }

	        int atIndex = email.indexOf("@");
	        if (atIndex > 1) {
	            String prefix = email.substring(0, atIndex);
	            String domain = email.substring(atIndex);
	            String maskedEmail;

	            if (prefix.length() <= 2) {
	                maskedEmail = prefix.charAt(0) + "*" + domain;
	            } else {
	                maskedEmail = prefix.charAt(0) + "****" + prefix.charAt(prefix.length() - 1) + domain;
	            }
	            Logger.log("maskedEmail: " + maskedEmail + " Login ID : " + userId + " email : " + email,
	                "User.java", "User", null, Logger.INFO, groupId);
	            return maskedEmail;
	        }
	        return "Invalid Email";
	    }
	    
	    public static byte[] hexStringToByteArray(String hex) {
	        int len = hex.length();
	        if (len % 2 != 0) {
	            throw new java.lang.IllegalArgumentException("Hex string must have even length.");
	        }

	        byte[] data = new byte[len / 2];
	        for (int i = 0; i < len; i += 2) {
	            int byteValue = Integer.parseInt(hex.substring(i, i + 2), 16);
	            data[i / 2] = (byte) byteValue;
	        }
	        return data;
	    }
	    
	    public static String generateSHA1HashValueGP(String inputValue)
		{
			String sha1 = "";
			
			// With the java libraries
			try {
				MessageDigest digest = MessageDigest.getInstance("SHA-1");
		        digest.reset();
		        digest.update(inputValue.getBytes("utf8"));
		        sha1 = String.format("%040x", new BigInteger(1, digest.digest()));
			} catch (Exception e){
				e.printStackTrace();
			}

			// With Apache commons
			sha1 = org.apache.commons.codec.digest.DigestUtils.sha1Hex( inputValue );
			
			//return sha1.toUpperCase();
			return sha1;
		}
	    
	    // -------- Server detection --------
	    
	    public static String detectApplicationServer() {

	        // JBoss / WildFly
	        if (System.getProperty("jboss.home.dir") != null
	                || System.getProperty("wildfly.home.dir") != null) {
	            return "JBoss / WildFly";
	        }

	        // WebLogic
	        if (System.getProperty("weblogic.home") != null
	                || System.getProperty("weblogic.Name") != null
	                || isClassPresent("weblogic.version")) {
	            return "WebLogic";
	        }

	        // WebSphere
	        if (System.getProperty("was.install.root") != null
	                || isClassPresent("com.ibm.websphere.product.VersionInfo")) {
	            return "WebSphere";
	        }

	        // Tomcat
	        if (System.getProperty("catalina.home") != null
	                || System.getProperty("catalina.base") != null) {
	            return "Tomcat";
	        }

	        // GlassFish / Payara
	        if (System.getProperty("com.sun.aas.instanceRoot") != null
	                || isClassPresent("org.glassfish.embeddable.GlassFish")) {
	            return "GlassFish / Payara";
	        }

	        // Jetty
	        if (System.getProperty("jetty.home") != null
	                || isClassPresent("org.eclipse.jetty.server.Server")) {
	            return "Jetty";
	        }

	        return "Unknown";
	    }
	    
	    private static boolean isClassPresent(String className) {
	        try {
	            Class.forName(className, false, Thread.currentThread().getContextClassLoader());
	            return true;
	        } catch (ClassNotFoundException e) {
	            return false;
	        }
	    }
}
