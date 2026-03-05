package com.api.remitGuru.component.util;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;

public class IBLAPIRequest 
{
	private String data;
	private String key;
	private int bit;
	
	public String getData() {
		return data;
	}
	public void setData(String data) {
		this.data = data;
	}
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}
	public int getBit() {
		return bit;
	}
	public void setBit(int bit) {
		this.bit = bit;
	}
	
	public void printIPs() 
	{
		Enumeration e = null;
		
		try 
		{
			e = NetworkInterface.getNetworkInterfaces();
		} 
		catch (SocketException e1) 
		{
			Logger.log("Error while getNetworkInterfaces", "IBLAPIRequest.java", "IBLAPIRequest", e1, Logger.CRITICAL);
		}
		while(e.hasMoreElements())
		{
		    NetworkInterface n = (NetworkInterface) e.nextElement();
		    Enumeration ee = n.getInetAddresses();
		  
		    while (ee.hasMoreElements())
		    {
		        InetAddress i = (InetAddress) ee.nextElement();
		        System.out.println(i.getHostAddress());
		        Logger.log("getHostAddress : " + i.getHostAddress(), "IBLAPIRequest.java", "IBLAPIRequest", null, Logger.INFO);
		    }
		}
	}
}
