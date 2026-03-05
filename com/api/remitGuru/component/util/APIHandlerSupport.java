package com.api.remitGuru.component.util;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.URI;
import java.net.URL;
//import java.net.http.HttpClient;
//import java.net.http.HttpRequest;
//import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class APIHandlerSupport {

	public String excuteApiRequestHttpWithoutSSLWithSunHandler(APIHandler handler) {

		String groupId = handler.getGroupId();
		String apiName = handler.getApiName();
		String logName = apiName + "_APIHandler.java";
		String responseType = handler.getResponseType();
		String apiUrl = handler.getApiUrl();
		String reqMethod = handler.getReqMethod();
		boolean postQueryParamFlag = handler.isPostQueryParamFlag();
		String requestBody = handler.getRequestBody();
		int connectionTimeOut = handler.getConnectionTimeOut();
		int readTimeOut = handler.getReadTimeOut();
		HashMap<String, String> reqPropertyMap = handler.getReqPropertyMap();

		try {
			TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509ExtendedTrustManager() {
				@Override
				public java.security.cert.X509Certificate[] getAcceptedIssuers() {
					return null;
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
				}
			} };
			SSLContext sc = SSLContext.getInstance("SSL");

			sc.init(null, trustAllCerts, new java.security.SecureRandom());

			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

			// Create all-trusting host name verifier
			HostnameVerifier allHostsValid = new HostnameVerifier() {
				public boolean verify(String hostname, SSLSession session) {
					return true;
				}
			};

			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
		} catch (Exception ex) {
			Logger.log("ERROR while ssl certificate executing Api call: ", logName, "ApiHandler", ex, Logger.CRITICAL, groupId);
		}

		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttpWithoutSSLWithSunHandler() : Api call started for :" + apiName + ":", logName, "ApiHandler", null, Logger.INFO, groupId);
		responseType = "S";

		HttpURLConnection connection = null;
		URL url;
		try {
			// in this case we need to url encode requestBody
			if ("GET".equals(reqMethod)) {
				url = new URL(null, apiUrl + requestBody, new sun.net.www.protocol.https.Handler());
			} else {
				// in this case we need to url encode requestBody
				if (postQueryParamFlag) {
					url = new URL(null, apiUrl + requestBody, new sun.net.www.protocol.https.Handler());
				} else {
					url = new URL(null, apiUrl, new sun.net.www.protocol.https.Handler());
				}
			}

			connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod(reqMethod);

			if (null != reqPropertyMap && reqPropertyMap.size() > 0) {
				for (Map.Entry<String, String> m : reqPropertyMap.entrySet()) {
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}

			if (connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if (readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}

			if (("POST".equals(reqMethod) || "PUT".equals(reqMethod) || "PATCH".equals(reqMethod)) && !postQueryParamFlag) {
				connection.setDoOutput(true);
				connection.setRequestMethod(reqMethod);

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}

			// Get Response
			// need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpWithoutSSLWithSunHandler() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			if (connection.getResponseCode() >= 400) {
				is = connection.getErrorStream();
				responseType = "E";
				Logger.log("excuteApiRequestHttpWithoutSSLWithSunHandler() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			} else {
				is = connection.getInputStream();
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;

			Logger.log("Api Request response stream starts :" + apiName + ":", logName, "ApiHandler", null, Logger.INFO, groupId);
			while ((line = rd.readLine()) != null) {
				response.append(line);
				response.append('\n');
			}

			if ("DELETE".equals(reqMethod) || "PUT".equals(reqMethod)) {
				response.append("" + connection.getResponseCode());
			}

			Logger.log("excuteApiRequestHttpWithoutSSLWithSunHandler() Api :" + apiName + ": Response ::" + response + "::", logName, "ApiHandler", null, Logger.INFO, groupId);

			try {
				if (rd != null)
					rd.close();
			} catch (Throwable t) {
				Logger.log("ERROR while closing buffer Reader:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		} catch (NoClassDefFoundError e) {
			Logger.log("ERROR while executing Api call, sun.net.www.protocol.https.Handler not avilable :", logName, "ApiHandler", e, Logger.CRITICAL, groupId);
			responseType = "E";
		} catch (Throwable t) {
			Logger.log("ERROR while executing Api call:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			responseType = "E";
		} finally {
			if (connection != null)
				connection.disconnect();
		}

		return response.toString();
	}

	public String excuteApiRequestHttpsByPassWithSunHandler(APIHandler handler) {

		String groupId = handler.getGroupId();
		String apiName = handler.getApiName();
		String logName = apiName + "_APIHandler.java";
		String responseType = handler.getResponseType();
		String apiUrl = handler.getApiUrl();
		String reqMethod = handler.getReqMethod();
		boolean postQueryParamFlag = handler.isPostQueryParamFlag();
		String requestBody = handler.getRequestBody();
		int connectionTimeOut = handler.getConnectionTimeOut();
		int readTimeOut = handler.getReadTimeOut();
		HashMap<String, String> reqPropertyMap = handler.getReqPropertyMap();

		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttpsByPassWithSunHandler : Api call started", logName, "ApiHandler", null, Logger.INFO, groupId);
		responseType = "S";

		// HttpsURLConnection connection = null;
		HttpURLConnection connection = null;
		URL url;
		try {
			// in this case we need to url encode requestBody
			if ("GET".equals(reqMethod)) {
				url = new URL(null, apiUrl + requestBody, new sun.net.www.protocol.https.Handler());
			} else {
				// in this case we need to url encode requestBody
				if (postQueryParamFlag) {
					url = new URL(null, apiUrl + requestBody, new sun.net.www.protocol.https.Handler());
				} else {
					url = new URL(null, apiUrl, new sun.net.www.protocol.https.Handler());
				}
			}

			// connection = (HttpsURLConnection)url.openConnection();
			connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod(reqMethod);

			if (null != reqPropertyMap && reqPropertyMap.size() > 0) {
				for (Map.Entry<String, String> m : reqPropertyMap.entrySet()) {
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}

			if (connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if (readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}

			if (("POST".equals(reqMethod) || "PUT".equals(reqMethod) || "PATCH".equals(reqMethod)) && !postQueryParamFlag) {
				connection.setDoOutput(true);
				connection.setRequestMethod(reqMethod);

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}

			// Get Response
			// need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpsByPassWithSunHandler() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			if (connection.getResponseCode() >= 400) {
				is = connection.getErrorStream();
				responseType = "E";
				Logger.log("excuteApiRequestHttpsByPassWithSunHandler() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			} else {
				is = connection.getInputStream();
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;

			Logger.log("Api Request response stream starts ", logName, "ApiHandler", null, Logger.INFO, groupId);
			while ((line = rd.readLine()) != null) {
				response.append(line);
				response.append('\n');
			}

			if ("DELETE".equals(reqMethod) || "PUT".equals(reqMethod)) {
				response.append("" + connection.getResponseCode());
			}

			Logger.log("excuteApiRequestHttpsByPassWithSunHandler Api Response ::" + response + "::", logName, "ApiHandler", null, Logger.INFO, groupId);

			try {
				if (rd != null)
					rd.close();
			} catch (Throwable t) {
				Logger.log("ERROR while closing buffer Reader:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		} catch (NoClassDefFoundError e) {
			Logger.log("ERROR while executing Api call, sun.net.www.protocol.https.Handler not avilable :", logName, "ApiHandler", e, Logger.CRITICAL, groupId);
			responseType = "E";
		} catch (Throwable t) {
			Logger.log("ERROR while executing Api call:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			responseType = "E";
		} finally {
			if (connection != null)
				connection.disconnect();
		}

		return response.toString();
	}

	public String excuteApiRequestHttpWithoutSSLForPatch(APIHandler handler) {

		String groupId = handler.getGroupId();
		String apiName = handler.getApiName();
		String logName = apiName + "_APIHandler.java";
		String responseType = handler.getResponseType();
		String apiUrl = handler.getApiUrl();
		String reqMethod = handler.getReqMethod();
		boolean postQueryParamFlag = handler.isPostQueryParamFlag();
		String requestBody = handler.getRequestBody();
		int connectionTimeOut = handler.getConnectionTimeOut();
		int readTimeOut = handler.getReadTimeOut();
		HashMap<String, String> reqPropertyMap = handler.getReqPropertyMap();

		Logger.log("HTTP_BYPASS_SSL_PATCH 2", logName, "ApiHandler", null, Logger.INFO, groupId);

		try {
			TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509ExtendedTrustManager() {
				@Override
				public java.security.cert.X509Certificate[] getAcceptedIssuers() {
					return null;
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
				}
			} };
			SSLContext sc = SSLContext.getInstance("SSL");

			sc.init(null, trustAllCerts, new java.security.SecureRandom());

			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

			// Create all-trusting host name verifier
			HostnameVerifier allHostsValid = new HostnameVerifier() {
				public boolean verify(String hostname, SSLSession session) {
					return true;
				}
			};

			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
		} catch (Exception ex) {
			Logger.log("ERROR while ssl certificate executing Api call: ", logName, "ApiHandler", ex, Logger.CRITICAL, groupId);
		}

		Logger.log("HTTP_BYPASS_SSL_PATCH 3", logName, "ApiHandler", null, Logger.INFO, groupId);

		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttpWithoutSSL : Api call started for :" + apiName + ":", logName, "ApiHandler", null, Logger.INFO, groupId);
		responseType = "S";

		HttpURLConnection connection = null;
		URL url;
		try {
			// in this case we need to url encode requestBody
			if ("GET".equals(reqMethod)) {
				url = new URL(apiUrl + requestBody);
			} else {
				// in this case we need to url encode requestBody
				if (postQueryParamFlag) {
					url = new URL(apiUrl + requestBody);
				} else {
					url = new URL(apiUrl);
				}
			}

			Logger.log("HTTP_BYPASS_SSL_PATCH 4 :  reqMethod : " + reqMethod, logName, "ApiHandler", null, Logger.INFO, groupId);

			connection = (HttpURLConnection) url.openConnection();
			if ("PATCH".equals(reqMethod)) {
				allowMethod(connection, reqMethod);
			} else {
				connection.setRequestMethod(reqMethod);
			}

			if (null != reqPropertyMap && reqPropertyMap.size() > 0) {
				for (Map.Entry<String, String> m : reqPropertyMap.entrySet()) {
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}

			if (connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if (readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}

			if (("POST".equals(reqMethod) || "PUT".equals(reqMethod) || "PATCH".equals(reqMethod)) && !postQueryParamFlag) {
				connection.setDoOutput(true);
				// connection.setRequestMethod(reqMethod);

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}

			// Get Response
			// need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpWithoutSSLForPatch() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			if (connection.getResponseCode() >= 400) {
				is = connection.getErrorStream();
				responseType = "E";
				Logger.log("excuteApiRequestHttpWithoutSSLForPatch() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			} else {
				is = connection.getInputStream();
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;

			Logger.log("Api Request response stream starts :" + apiName + ":", logName, "ApiHandler", null, Logger.INFO, groupId);
			while ((line = rd.readLine()) != null) {
				response.append(line);
				response.append('\n');
			}

			if ("DELETE".equals(reqMethod) || "PUT".equals(reqMethod)) {
				response.append("" + connection.getResponseCode());
			}

			Logger.log("excuteApiRequestHttpWithoutSSL Api :" + apiName + ": Response ::" + response + "::", logName, "ApiHandler", null, Logger.INFO, groupId);

			try {
				if (rd != null)
					rd.close();
			} catch (Throwable t) {
				Logger.log("ERROR while closing buffer Reader:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("ERROR while executing Api call:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			responseType = "E";
		} finally {
			if (connection != null)
				connection.disconnect();
		}

		return response.toString();
	}

	public String excuteApiRequestHttpWithoutSSLForPatchNew(APIHandler handler) {

		String groupId = handler.getGroupId();
		String apiName = handler.getApiName();
		String logName = apiName + "_APIHandler.java";
		String responseType = handler.getResponseType();
		String apiUrl = handler.getApiUrl();
		String reqMethod = handler.getReqMethod();
		boolean postQueryParamFlag = handler.isPostQueryParamFlag();
		String requestBody = handler.getRequestBody();
		int connectionTimeOut = handler.getConnectionTimeOut();
		int readTimeOut = handler.getReadTimeOut();
		HashMap<String, String> reqPropertyMap = handler.getReqPropertyMap();

		Logger.log("excuteApiRequestHttpWithoutSSLForPatchNew", logName, "ApiHandler", null, Logger.INFO, groupId);

		try {
			TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509ExtendedTrustManager() {
				@Override
				public java.security.cert.X509Certificate[] getAcceptedIssuers() {
					return null;
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
				}
			} };
			SSLContext sc = SSLContext.getInstance("SSL");

			sc.init(null, trustAllCerts, new java.security.SecureRandom());

			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

			// Create all-trusting host name verifier
			HostnameVerifier allHostsValid = new HostnameVerifier() {
				public boolean verify(String hostname, SSLSession session) {
					return true;
				}
			};

			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
		} catch (Exception ex) {
			Logger.log("ERROR while ssl certificate executing Api call: ", logName, "ApiHandler", ex, Logger.CRITICAL, groupId);
		}

		Logger.log("HTTP_BYPASS_SSL_PATCH 3", logName, "ApiHandler", null, Logger.INFO, groupId);

		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttpWithoutSSL : Api call started for :" + apiName + ":", logName, "ApiHandler", null, Logger.INFO, groupId);
		responseType = "S";

		HttpURLConnection connection = null;
		URL url;
		try {
			// in this case we need to url encode requestBody
			Field methodsField = HttpURLConnection.class.getDeclaredField("methods");
			 methodsField.setAccessible(true);
			 // get the methods field modifiers
			 Field modifiersField = Field.class.getDeclaredField("modifiers");
			 // bypass the "private" modifier 
			 modifiersField.setAccessible(true);

			 // remove the "final" modifier
			 modifiersField.setInt(methodsField, methodsField.getModifiers() & ~Modifier.FINAL);

			 /* valid HTTP methods */
			 String[] methods = {
						"GET", "POST", "HEAD", "OPTIONS", "PUT", "DELETE", "TRACE", "PATCH"
			 };
			 // set the new methods - including patch
			 methodsField.set(null, methods); 
						 
			url = new URL(apiUrl);
			connection = (HttpURLConnection)url.openConnection();



			Logger.log("HTTP_BYPASS_SSL_PATCH 4 :  reqMethod : " + reqMethod, logName, "ApiHandler", null, Logger.INFO, groupId);


			if (null != reqPropertyMap && reqPropertyMap.size() > 0) {
				for (Map.Entry<String, String> m : reqPropertyMap.entrySet()) {
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}

			if (connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if (readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}

			
			connection.setDoOutput(true);
			connection.setDoInput(true);
			connection.setRequestMethod(reqMethod);

			String data = requestBody;

			byte[] out1 = data.getBytes(StandardCharsets.UTF_8);

			OutputStream stream = connection.getOutputStream();
			stream.write(out1);
			
			Logger.log("excuteApiRequestHttpWithoutSSLForPatchNew() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);
			
			BufferedReader in = null;

			if (connection.getResponseCode() >= 400)
			{
				in = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
				Logger.log("excuteApiRequestHttpWithoutSSLForPatchNew() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			}
			else
			{
				in = new BufferedReader(new InputStreamReader(connection.getInputStream()));				
			}
			String line = "";
			while ((line = in.readLine()) != null) 
			{
				response.append(line);
				response.append('\n');
			}

			if ("DELETE".equals(reqMethod) || "PUT".equals(reqMethod)) {
				response.append("" + connection.getResponseCode());
			}

			Logger.log("excuteApiRequestHttpWithoutSSL Api :" + apiName + ": Response ::" + response + "::", logName, "ApiHandler", null, Logger.INFO, groupId);

			try {
				if (in != null)
					in.close();
			} catch (Throwable t) {
				Logger.log("ERROR while closing buffer Reader:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("ERROR while executing Api call:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			responseType = "E";
		} finally {
			if (connection != null)
				connection.disconnect();
		}

		return response.toString();
	}

	// HTTP_BYPASS_SSL_PATCH_WITH_SUN_HANDLER
	public String excuteApiRequestHttpWithoutSSLForPatchWithSunHandler(APIHandler handler) {

		String groupId = handler.getGroupId();
		String apiName = handler.getApiName();
		String logName = apiName + "_APIHandler.java";
		String responseType = handler.getResponseType();
		String apiUrl = handler.getApiUrl();
		String reqMethod = handler.getReqMethod();
		boolean postQueryParamFlag = handler.isPostQueryParamFlag();
		String requestBody = handler.getRequestBody();
		int connectionTimeOut = handler.getConnectionTimeOut();
		int readTimeOut = handler.getReadTimeOut();
		HashMap<String, String> reqPropertyMap = handler.getReqPropertyMap();

		try {
			TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509ExtendedTrustManager() {
				@Override
				public java.security.cert.X509Certificate[] getAcceptedIssuers() {
					return null;
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
				}

				@Override
				public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
				}

				@Override
				public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
				}
			} };
			SSLContext sc = SSLContext.getInstance("SSL");

			sc.init(null, trustAllCerts, new java.security.SecureRandom());

			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

			// Create all-trusting host name verifier
			HostnameVerifier allHostsValid = new HostnameVerifier() {
				public boolean verify(String hostname, SSLSession session) {
					return true;
				}
			};

			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
		} catch (Exception ex) {
			Logger.log("ERROR while ssl certificate executing Api call: ", logName, "ApiHandler", ex, Logger.CRITICAL, groupId);
		}

		StringBuffer response = new StringBuffer();
		Logger.log("excuteApiRequestHttpWithoutSSLWithSunHandler() : Api call started for :" + apiName + ":", logName, "ApiHandler", null, Logger.INFO, groupId);
		responseType = "S";

		HttpURLConnection connection = null;
		URL url;
		try {
			// in this case we need to url encode requestBody
			if ("GET".equals(reqMethod)) {
				url = new URL(null, apiUrl + requestBody, new sun.net.www.protocol.https.Handler());
			} else {
				// in this case we need to url encode requestBody
				if (postQueryParamFlag) {
					url = new URL(null, apiUrl + requestBody, new sun.net.www.protocol.https.Handler());
				} else {
					url = new URL(null, apiUrl, new sun.net.www.protocol.https.Handler());
				}
			}

			connection = (HttpURLConnection) url.openConnection();
			if ("PATCH".equals(reqMethod)) {
				allowMethod(connection, reqMethod);
			} else {
				connection.setRequestMethod(reqMethod);
			}

			if (null != reqPropertyMap && reqPropertyMap.size() > 0) {
				for (Map.Entry<String, String> m : reqPropertyMap.entrySet()) {
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}

			if (connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if (readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}

			if (("POST".equals(reqMethod) || "PUT".equals(reqMethod) || "PATCH".equals(reqMethod)) && !postQueryParamFlag) {
				connection.setDoOutput(true);
				// connection.setRequestMethod(reqMethod);

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}

			// Get Response
			// need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpWithoutSSLForPatchWithSunHandler() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			if (connection.getResponseCode() >= 400) {
				is = connection.getErrorStream();
				responseType = "E";
				Logger.log("excuteApiRequestHttpWithoutSSLForPatchWithSunHandler() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			} else {
				is = connection.getInputStream();
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;

			Logger.log("Api Request response stream starts :" + apiName + ":", logName, "ApiHandler", null, Logger.INFO, groupId);
			while ((line = rd.readLine()) != null) {
				response.append(line);
				response.append('\n');
			}

			if ("DELETE".equals(reqMethod) || "PUT".equals(reqMethod)) {
				response.append("" + connection.getResponseCode());
			}

			Logger.log("excuteApiRequestHttpWithoutSSLWithSunHandler() Api :" + apiName + ": Response ::" + response + "::", logName, "ApiHandler", null, Logger.INFO, groupId);

			try {
				if (rd != null)
					rd.close();
			} catch (Throwable t) {
				Logger.log("ERROR while closing buffer Reader:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		} catch (NoClassDefFoundError e) {
			Logger.log("ERROR while executing Api call, sun.net.www.protocol.https.Handler not avilable :", logName, "ApiHandler", e, Logger.CRITICAL, groupId);
			responseType = "E";
		} catch (Throwable t) {
			Logger.log("ERROR while executing Api call:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			responseType = "E";
		} finally {
			if (connection != null)
				connection.disconnect();
		}

		return response.toString();
	}

	private void allowMethod(final HttpURLConnection c, final String value) {
		try {
			final Object target;
			if (c instanceof sun.net.www.protocol.https.HttpsURLConnectionImpl) {
				final Field delegate = sun.net.www.protocol.https.HttpsURLConnectionImpl.class.getDeclaredField("delegate");
				delegate.setAccessible(true);
				target = delegate.get(c);
			} else {
				target = c;
			}
			final Field f = HttpURLConnection.class.getDeclaredField("method");
			f.setAccessible(true);
			f.set(target, value);
		} catch (IllegalAccessException | NoSuchFieldException ex) {
			throw new AssertionError(ex);
		}
	}
	
	public String excuteApiRequestHttpsWithSunHandler(APIHandler handler) {
		
		

		String groupId = handler.getGroupId();
		String apiName = handler.getApiName();
		String logName = apiName + "_APIHandler.java";
		
		Logger.log("excuteApiRequestHttpsWithSunHandler() : START:", logName, "ApiHandler", null, Logger.INFO, groupId);
		
		String responseType = handler.getResponseType();
		String apiUrl = handler.getApiUrl();
		String reqMethod = handler.getReqMethod();
		boolean postQueryParamFlag = handler.isPostQueryParamFlag();
		String requestBody = handler.getRequestBody();
		int connectionTimeOut = handler.getConnectionTimeOut();
		int readTimeOut = handler.getReadTimeOut();
		StringBuffer response = new StringBuffer();
		responseType = "S";
		
		Logger.log("excuteApiRequestHttpsWithSunHandler() : apiUrl:"+apiUrl+" :: requestBody length :"+requestBody.length(), logName, "ApiHandler", null, Logger.INFO, groupId);
		
		HashMap<String, String> reqPropertyMap = handler.getReqPropertyMap();
		
		Logger.log("excuteApiRequestHttpsWithSunHandler() : reqPropertyMap:"+reqPropertyMap, logName, "ApiHandler", null, Logger.INFO, groupId);
		
		javax.net.ssl.HttpsURLConnection connection 	= null ;

		try {
			
			System.setProperty("sun.net.http.retryPost", "false");
			
			requestBody = requestBody.replace("\n", "");
			
			//URL url = new URL(null, apiUrl, new sun.net.www.protocol.https.Handler());
			
			URL url = new URL(null, apiUrl, new sun.net.www.protocol.https.Handler());
			
			if ("GET".equals(reqMethod)) {
				url = new URL(null, apiUrl + requestBody, new sun.net.www.protocol.https.Handler());
			} else {
				// in this case we need to url encode requestBody
				if (postQueryParamFlag) {
					url = new URL(null, apiUrl + requestBody, new sun.net.www.protocol.https.Handler());
				} else {
					url = new URL(null, apiUrl, new sun.net.www.protocol.https.Handler());
				}
			}
			
			Logger.log("excuteApiRequestHttpsWithSunHandler() : After url register :"+url, logName, "ApiHandler", null, Logger.INFO, groupId);
			
			if (apiUrl.trim().toLowerCase().startsWith("https:")) 
			{
				Logger.log("excuteApiRequestHttpsWithSunHandler() : inside if ", logName, "ApiHandler", null, Logger.INFO, groupId);
				try 
				{
					TrustManager[] trustAllCerts = new TrustManager[] { new X509TrustManager() {
						public java.security.cert.X509Certificate[] getAcceptedIssuers() {
							return null;
						}

						public void checkClientTrusted(X509Certificate[] certs, String authType) {
						}

						public void checkServerTrusted(X509Certificate[] certs, String authType) {
						}
					} };

					// Install the all-trusting trust manager
					SSLContext sc = SSLContext.getInstance("SSL");
					sc.init(null, trustAllCerts, new java.security.SecureRandom());
					HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

					// Create all-trusting host name verifier
					HostnameVerifier allHostsValid = new HostnameVerifier() {
						public boolean verify(String hostname, SSLSession session) {
							return true;
						}
					};

					// Install the all-trusting host verifier
					HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
				} 
				catch (Exception e) 
				{
					Logger.log("excuteApiRequestHttpsWithSunHandler() :Error in certificate trust :" + e, logName, "ApiHandler", null, Logger.INFO, groupId);
				}
				
				/*if ("GET".equals(reqMethod)) {
					url = new URL(null, apiUrl + requestBody, new sun.net.www.protocol.https.Handler());
				} else {
					// in this case we need to url encode requestBody
					if (postQueryParamFlag) {
						url = new URL(null, apiUrl + requestBody, new sun.net.www.protocol.https.Handler());
					} else {
						url = new URL(null, apiUrl, new sun.net.www.protocol.https.Handler());
					}
				}*/
				
				Logger.log("excuteApiRequestHttpsWithSunHandler() : after register of url with sun handler", logName, "ApiHandler", null, Logger.INFO, groupId);
				
				connection = (javax.net.ssl.HttpsURLConnection) url.openConnection();
				
				Logger.log("excuteApiRequestHttpsWithSunHandler() : after url openconnection :"+connection, logName, "ApiHandler", null, Logger.INFO, groupId);

			}
			
		/*} catch (Exception ex) {
			Logger.log("excuteApiRequestHttpsWithSunHandler() : ERROR while ssl certificate & sun.net.www.protocol.https.Handler not avialable executing Api call: ", logName, "ApiHandler", ex, Logger.CRITICAL, groupId);
		}

		
		Logger.log("excuteApiRequestHttpsWithSunHandler() : reqMethod :"+reqMethod+" Api call started for :" + apiName + ":", logName, "ApiHandler", null, Logger.INFO, groupId);
		
		
		try {*/
			// in this case we need to url encode requestBody
			
			
			connection.setUseCaches(false);
			connection.setDoInput(true);
			connection.setDoOutput(true);
			connection.setRequestMethod("POST");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setRequestProperty("Cache-Control", "no-cache");
			connection.setRequestProperty("username", "remitnow");
			connection.setRequestProperty("password", "25pN$#K");
			connection.setConnectTimeout(connectionTimeOut);
			connection.setReadTimeout(readTimeOut);
			
			Logger.log("excuteApiRequestHttpsWithSunHandler() Api :" + apiName + ": After setting the connection properties", logName, "ApiHandler", null, Logger.INFO, groupId);

			/*if (null != reqPropertyMap && reqPropertyMap.size() > 0) {
				for (Map.Entry<String, String> m : reqPropertyMap.entrySet()) {
					connection.setRequestProperty(m.getKey(), m.getValue());
					
					Logger.log("excuteApiRequestHttpsWithSunHandler() ::" + m.getKey() + "::"+m.getValue()+"::", logName, "ApiHandler", null, Logger.INFO, groupId);
				}
			}

			if (connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if (readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}

			if (("POST".equals(reqMethod) || "PUT".equals(reqMethod) || "PATCH".equals(reqMethod)) && !postQueryParamFlag) {
				connection.setDoOutput(true);
				connection.setRequestMethod(reqMethod);
				
				Logger.log("excuteApiRequestHttpsWithSunHandler() ::after request method set:", logName, "ApiHandler", null, Logger.INFO, groupId);

				DataOutputStream wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}*/

			// Get Response
			// need to check wheter we get error stream in case of connection timeout
			/*InputStream is = null;
			
			Logger.log("excuteApiRequestHttpsWithSunHandler() ::connection.getResponseCode():"+connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);
			
			if (connection.getResponseCode() >= 400) {
				is = connection.getErrorStream();
				responseType = "E";
				Logger.log("excuteApiRequestHttpsWithSunHandler() ::connection.getResponseCode():"+connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			} else {
				is = connection.getInputStream();
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;

			Logger.log("excuteApiRequestHttpsWithSunHandler() Api Request response stream starts :" + apiName + ":", logName, "ApiHandler", null, Logger.INFO, groupId);
			while ((line = rd.readLine()) != null) {
				response.append(line);
				response.append('\n');
			}

			if ("DELETE".equals(reqMethod) || "PUT".equals(reqMethod)) {
				response.append("" + connection.getResponseCode());
			}
			
			*/
			
			DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
			wr.writeBytes(requestBody);
			wr.flush();
			wr.close();
			
			Logger.log("excuteApiRequestHttpsWithSunHandler() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			int responseCode = connection.getResponseCode();
			
			//Get Response
			InputStream is = null;
			if(connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
				Logger.log("excuteApiRequestHttpsWithSunHandler() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
			}
			else
			{
				is = connection.getInputStream();
			}

			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			String line;

			while((line = rd.readLine()) != null)
			{
				response.append(line);
				response.append("\r");
			
				if(rd != null)
				{
					rd.close();
				}
			}

			Logger.log("excuteApiRequestHttpsWithSunHandler() Api :" + apiName + ": Response ::" + response + "::", logName, "ApiHandler", null, Logger.INFO, groupId);

			try {
				if (rd != null)
					rd.close();
			} catch (Throwable t) {
				Logger.log("excuteApiRequestHttpsWithSunHandler() ERROR while closing buffer Reader:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		} catch (NoClassDefFoundError e) {
			Logger.log("excuteApiRequestHttpsWithSunHandler() ERROR while executing Api call, urlconnection issue :", logName, "ApiHandler", e, Logger.CRITICAL, groupId);
			responseType = "E";
		} catch (Throwable t) {
			Logger.log("excuteApiRequestHttpsWithSunHandler() ERROR while executing Api call:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			responseType = "E";
		} finally {
			if (connection != null)
				connection.disconnect();
		}

		return response.toString();
	}

	public String excuteApiRequestHttpWithoutSSLProxy(APIHandler handler) throws Throwable
	{
		String groupId = handler.getGroupId();
		String apiName = handler.getApiName();
		String logName = apiName + "_APIHandler.java";
		
		Logger.log("excuteApiRequestHttpWithoutSSLProxy() : START:", logName, "ApiHandler", null, Logger.INFO, groupId);
		
		String responseType = handler.getResponseType();
		String apiUrl = handler.getApiUrl();
		String reqMethod = handler.getReqMethod();
		boolean postQueryParamFlag = handler.isPostQueryParamFlag();
		boolean outputStreamRequired = handler.isOutputStreamRequired();
		String requestBody = handler.getRequestBody();
		int connectionTimeOut = handler.getConnectionTimeOut();
		int readTimeOut = handler.getReadTimeOut();
		StringBuffer response = new StringBuffer();
		HashMap<String, String> reqPropertyMap = handler.getReqPropertyMap();
		List<String> cookie = handler.getCookie();
		
		try
	    {
            TrustManager[] trustAllCerts = new TrustManager[] { new javax.net.ssl.X509ExtendedTrustManager() {
            @Override
            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                return null;
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] certs, String authType) {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, Socket socket) throws CertificateException {
            }

            @Override
            public void checkClientTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }

            @Override
            public void checkServerTrusted(java.security.cert.X509Certificate[] xcs, String string, SSLEngine ssle) throws CertificateException {
            }
	        } };
	        SSLContext sc = SSLContext.getInstance("SSL");
	
	        sc.init(null, trustAllCerts, new java.security.SecureRandom());
	
			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
	
	        // Create all-trusting host name verifier
	        HostnameVerifier allHostsValid = new HostnameVerifier() {
	            public boolean verify(String hostname, SSLSession session) {
	                return true;
	            }
	        };
	
			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
	    }
		catch(Exception ex)
		{
			Logger.log("ERROR while ssl certificate executing Api call: ", logName, "ApiHandler", ex, Logger.CRITICAL, groupId);
		}	
		
		response = new StringBuffer();
		Logger.log("excuteApiRequestHttpWithoutSSLProxy : Api call started for :"+apiName+":", logName, "ApiHandler", null, Logger.INFO, groupId);
		responseType = "S";
		
		HttpURLConnection connection = null;
		DataOutputStream wr = null;
		BufferedReader rd = null;
		FileOutputStream fileOutputStream  = null;
		
		try
		{
			String proxyVal = EnvProperties.getValue("proxyHost",groupId) == null ? "" : EnvProperties.getValue("proxyHost",groupId);
			String port = EnvProperties.getValue("proxyPort",groupId) == null ? "443" : EnvProperties.getValue("proxyPort",groupId);
			
			Logger.log("proxyVal : " + proxyVal + " : port : " + port, logName, "ApiHandler", null, Logger.INFO, groupId);
			
			//proxy settings 
			java.net.InetSocketAddress proxyIntel = new java.net.InetSocketAddress(proxyVal.trim(),Integer.parseInt(port.trim()));
			java.net.Proxy proxy = new java.net.Proxy(java.net.Proxy.Type.HTTP,proxyIntel);
			
			Logger.log("after proxyIntel : " + proxyIntel + " : proxy : " + proxy, logName, "ApiHandler", null, Logger.INFO, groupId);
			
			URL url;
			
			//in this case we need to url encode requestBody
			if("GET".equals(reqMethod))
			{
				url = new URL(apiUrl+requestBody);
			}
			else
			{
				//in this case we need to url encode requestBody
				if(postQueryParamFlag)
				{
					url = new URL(apiUrl+requestBody);
				}
				else
				{
					url = new URL(apiUrl);
				}
			}

			Logger.log("before connection : ", logName, "ApiHandler", null, Logger.INFO, groupId);
			
			connection = (java.net.HttpURLConnection)url.openConnection(proxy);//step 1
			
			Logger.log("after connection : " + connection, logName, "ApiHandler", null, Logger.INFO, groupId);
			
			connection.setRequestMethod(reqMethod);
			
			if(null != reqPropertyMap && reqPropertyMap.size() > 0)
			{
				for(Map.Entry<String, String> m: reqPropertyMap.entrySet())
				{
					connection.setRequestProperty(m.getKey(), m.getValue());
				}
			}
						
			if(connectionTimeOut > 0) {
				connection.setConnectTimeout(connectionTimeOut);
			}
			if(readTimeOut > 0) {
				connection.setReadTimeout(readTimeOut);
			}
			
			if(("POST".equals(reqMethod) || "PUT".equals(reqMethod) || "DELETE".equals(reqMethod) || "PATCH".equals(reqMethod)) && (!postQueryParamFlag || outputStreamRequired))
			{
				connection.setDoOutput(true);

				if("PATCH".equals(reqMethod))
				{
					connection.setRequestMethod("POST");
					connection.setRequestProperty("X-HTTP-Method-Override", "PATCH");
				}
				else
				{
					connection.setRequestMethod(reqMethod);
				}

				wr = new DataOutputStream(connection.getOutputStream());

				wr.writeBytes(requestBody);
				wr.flush();
				wr.close();
			}
			
			//Get Response
			//need to check wheter we get error stream in case of connection timeout
			Logger.log("excuteApiRequestHttpWithoutSSLProxy() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.DEBUG, groupId);

			InputStream is = null;
			
			if(null != handler.getKeyStorePath() && !"".equals(handler.getKeyStorePath()) && (handler.getKeyStorePath().toUpperCase().trim()).indexOf(".PDF") > -1)
			{
				if (connection.getResponseCode() == 200)
				{
					is = connection.getInputStream();
					
					// Output stream to save the PDF to a file
					fileOutputStream = new FileOutputStream(handler.getKeyStorePath().trim());
		
					// Buffer for reading and writing data
					byte[] buffer = new byte[4096];
					int bytesRead;
		
					// Read the input stream and write to the output file
					while ((bytesRead = is.read(buffer)) != -1) 
					{
						fileOutputStream.write(buffer, 0, bytesRead);
					}
					
					response.append("Success".toString());
				}
				else
				{
					response.append("Failed".toString());
					throw new Throwable("Failed");
				}
			}
			else
			{
				if (connection.getResponseCode() >= 400)
				{
					is = connection.getErrorStream();
					responseType = "E";
					Logger.log("excuteApiRequestHttpWithoutSSLProxy() Api :" + apiName + ": responseCode ::" + connection.getResponseCode(), logName, "ApiHandler", null, Logger.CRITICAL, groupId);
					
					throw new Throwable(""+connection.getResponseCode());
				}
				else
				{
					is = connection.getInputStream();
				}
	
				rd = new BufferedReader(new InputStreamReader(is));
				String line;
				
				Logger.log("Api Request response stream starts :"+apiName+":", logName, "ApiHandler", null, Logger.INFO, groupId);
				while((line = rd.readLine()) != null)
				{
					response.append(line);
					response.append('\n');
				}
				
				if("DELETE".equals(reqMethod) || "PUT".equals(reqMethod))
				{
					response.append(""+connection.getResponseCode());
				}
			}
			
			Logger.log("excuteApiRequestHttpWithoutSSLProxy Api :"+apiName+": Response ::"+response+"::", logName, "ApiHandler", null, Logger.INFO, groupId);
			
			if(null != cookie && "true".equalsIgnoreCase(cookie.get(0) == null ? "" : cookie.get(0)))
			{
				handler.setCookie(null);
				
				List<String> cookiesHeader				= null;
				Map<String, List<String>> headerFields	= null;
				
				if(null != connection.getHeaderFields())
				{
					headerFields	= connection.getHeaderFields();
					cookiesHeader	= headerFields.get("set-cookie");
				}
				
				if(null != cookiesHeader)
					handler.setCookie(cookiesHeader); //set cookie header
			}
		}
		catch(Throwable t)
		{
			Logger.log("ERROR while executing Api call:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			responseType = "E";
			throw new Throwable(t);
		}
		finally
		{			
			try
			{
				if(rd != null)
					rd.close();
				
				if(wr != null) 
					wr.close();
				
				if(fileOutputStream != null) 
					fileOutputStream.close();
				
				if(connection != null)
					connection.disconnect();
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while closing buffer Reader:", logName, "ApiHandler", t, Logger.CRITICAL, groupId);
			}
		}

		return response.toString();
	}
	
	/*public String callWithHttpClient(APIHandler handler) throws Throwable
	{
		Map<String, String> result 	= new HashMap<>();
		int responseCode 			= 0;
		String response 			= "";
		String error				= "";
		
		String groupId = handler.getGroupId();
		String apiName = handler.getApiName();
		String logName = apiName + "_APIHandler.java";
		
		Logger.log("excuteApiRequestHttpWithoutSSLProxy() : START:", logName, "ApiHandler", null, Logger.INFO, groupId);
		
		String responseType = handler.getResponseType();
		String apiUrl = handler.getApiUrl();
		String reqMethod = handler.getReqMethod();
		boolean postQueryParamFlag = handler.isPostQueryParamFlag();
		boolean outputStreamRequired = handler.isOutputStreamRequired();
		String requestBody = handler.getRequestBody();
		int connectionTimeOut = handler.getConnectionTimeOut();
		int readTimeOut = handler.getReadTimeOut();
		HashMap<String, String> reqPropertyMap = handler.getReqPropertyMap();
		List<String> cookie = handler.getCookie();
		
		try 
		{
			HttpClient httpClient = HttpClient.newBuilder() 
					.sslContext(getSSLContect()) 
					.connectTimeout(Duration.ofSeconds(connectionTimeOut)) 
					.version(HttpClient.Version.HTTP_2) 
					.followRedirects(HttpClient.Redirect.NEVER) 
					.build(); 
			
			HttpRequest httpRequest = HttpRequest.newBuilder() 
					.uri(URI.create(apiUrl)) 
					.header("Content-Type", "application/json") 
					.header("Cache-Control", "no-cache") 
					.timeout(Duration.ofSeconds(connectionTimeOut)) 
					.POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8)) 
					.build(); 
			
			HttpResponse<String> apiresponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString()); 
			
			if(apiresponse != null)
			{
				responseCode 	= apiresponse.statusCode(); 
				response 		= apiresponse.body(); 
			}
			else
				Logger.log("HttpResponse : "+apiresponse, logName, "ApiHandler", null, Logger.INFO, groupId);
			
		} 
		catch (Exception e) 
		{ 
			Logger.log("Exception in callARCApi : ", logName, "ApiHandler", e, Logger.CRITICAL, groupId);
			
			error = e.getMessage(); 
			
			if(error != null && error.length() >= 500)
				error = error.substring(0, 499);
		}
		
		Logger.log("Api Result : " + result, logName, "ApiHandler", null, Logger.INFO, groupId);
		
		return response;
	}*/

	public SSLContext getSSLContect() 
	{

		SSLContext sslContext = null;

		try
		{
			TrustManager[] trustAllCerts = new TrustManager[] {new X509TrustManager() {
				public java.security.cert.X509Certificate[] getAcceptedIssuers() {
					return null;
				}
				public void checkClientTrusted(X509Certificate[] certs, String authType) {
				}
				public void checkServerTrusted(X509Certificate[] certs, String authType) {
				}
			}
			};

			sslContext = SSLContext.getInstance("SSL");
			sslContext.init(null, trustAllCerts, new java.security.SecureRandom());
		}
		catch(Exception e)
		{
			Logger.log("error in getSSLContect ", "ApiHandler.java", "ApiHandler", e, Logger.CRITICAL);
		}

		return sslContext;
	}
}
