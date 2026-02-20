/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package com.winsan.util;

import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.util.EntityUtils;


public class HikvisionTest {

    public static void main(String[] args) throws Exception {

        String ip = "192.168.1.15";
        String user = "admin";
        String pass = "winsan2025";

        CredentialsProvider creds = new BasicCredentialsProvider();
        creds.setCredentials(
            new AuthScope(ip, 80),
            new UsernamePasswordCredentials(user, pass)
        );

        CloseableHttpClient client = HttpClients.custom()
            .setDefaultCredentialsProvider(creds)
            .build();

        HttpGet request = new HttpGet(
            "http://" + ip + "/ISAPI/System/deviceInfo"
        );

        CloseableHttpResponse response = client.execute(request);
        String xml = EntityUtils.toString(response.getEntity());

        System.out.println(xml);

        response.close();
        client.close();
    }
}
