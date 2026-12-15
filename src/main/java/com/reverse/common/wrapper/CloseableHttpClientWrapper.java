package com.reverse.common.wrapper;

import com.reverse.common.exception.BusException;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;

import java.io.IOException;
import java.io.InputStream;

/**
 * CloseableHttpClientWrapper
 * CloseableHttp封装
 */
public class CloseableHttpClientWrapper {
    public static final int MAX_TOTAL_CONNECTIONS = 50;
    public static final int DEFAULT_MAX_PRE_ROUTE = 20;
    public static final int CONNECTION_TIMEOUT = 5000;
    public static final int SOCKET_TIMEOUT = 5000;
    private static CloseableHttpClient closeableHttpClient;

    private static void createHttpClient() {
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(MAX_TOTAL_CONNECTIONS);
        connectionManager.setDefaultMaxPerRoute(DEFAULT_MAX_PRE_ROUTE);
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(CONNECTION_TIMEOUT)
                .setSocketTimeout(SOCKET_TIMEOUT)
                .build();
        closeableHttpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(requestConfig)
                .build();
    }

    public static CloseableHttpClient getInstance() {
        if (closeableHttpClient == null) {
            synchronized (CloseableHttpClientWrapper.class) {
                if (closeableHttpClient == null) {
                    createHttpClient();
                }
            }
        }
        return closeableHttpClient;
    }

    public static InputStream doFile(HttpPost httpPost) throws IOException {
        InputStream inputStream = null;
        CloseableHttpResponse response = getInstance().execute(httpPost);
        HttpEntity entity = response.getEntity();
        int statusCode = response.getStatusLine().getStatusCode();
        if (200 == statusCode) {
            inputStream = entity.getContent();
        } else {
            throw new BusException("请求失败，HTTP CODE:" + statusCode);
        }
        return inputStream;
    }


}
