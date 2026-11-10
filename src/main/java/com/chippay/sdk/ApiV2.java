package com.chippay.sdk;
import com.chippay.sdk.util.Utils;

import java.util.HashMap;
import java.util.Map;

public class ApiV2 {
    private String privateKey;
    public ApiV2(String privateKey){
        this.privateKey = privateKey;
    }
    public String call(String url, Map<String,Object> params) throws Exception{

        Map<String,Object> origParams = new HashMap<>();
        origParams.putAll(params);

        String baseString = Utils.createBaseString(params);
        String sign = Utils.signRSA(baseString,privateKey);
        origParams.put("sign",sign);
        return Utils.httpPost(url,origParams);

    }

    /**
     * for CSV export (e.g. queryOrderRecord outputType=CSV): signs and posts like call,
     * streams the CSV into filePath + ".part" without holding it in memory, then checks "#END,n" against the data rows;
     * renamed to filePath only when complete. A JSON error is returned in jsonBody and no file is created.
     * A broken transfer does not throw, it returns complete=false
     *
     * @param filePath full path of the CSV file, including the file name
     */
    public CsvFileResult callCsvToFile(String url, Map<String,Object> params, String filePath) throws Exception{

        Map<String,Object> origParams = new HashMap<>();
        origParams.putAll(params);

        String baseString = Utils.createBaseString(params);
        String sign = Utils.signRSA(baseString,privateKey);
        origParams.put("sign",sign);
        return Utils.httpPostCsvToFile(url,origParams,filePath);

    }
}
