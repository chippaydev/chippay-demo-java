package com.chippay.demo.controller;

import com.chippay.demo.common.constant.Consts;
import com.chippay.demo.domain.vo.GetOrderInfoVO;
import com.chippay.demo.domain.vo.GetUserOrderInfoVO;
import com.chippay.sdk.ApiV1;
import com.chippay.sdk.ApiV2;
import com.chippay.sdk.CsvFileResult;
import com.chippay.sdk.util.Utils;
import com.sun.org.apache.xpath.internal.operations.Bool;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * v2 版本使用的是非对称签名，商户端自己持有私钥，平台持有对应的公钥 签名方法为 SHA256withRSA
 * v2 版本的回调签名验证，需要用平台给的公钥验证签名
 */
@RestController
@RequestMapping("/v2")
@Slf4j
public class DemoV2Controller {

    private  static Logger logger = LoggerFactory.getLogger(DemoV2Controller.class);

    @GetMapping("/getPrice")
    public String queryPrice(@RequestParam String coinType) throws Exception{
        return Utils.httpGet(Consts.AppConfig.URL+"/cola/quotePriceBusiness/priceConfig/getPrice?coinType="+coinType);
    }

    @PostMapping("/getUserOrderInfo")
    public String getUserOrderInfo(@RequestBody @Validated(value = GetUserOrderInfoVO.GetUserOrderInfo.class) GetUserOrderInfoVO getUserOrderInfoVO) throws Exception{

        Map<String, Object> params = new HashMap<>();
        params.put("companyId", Consts.AppConfig.APP_KEY);
        params.put("areaCode", getUserOrderInfoVO.getAreaCode());
        params.put("phone", getUserOrderInfoVO.getPhone());


        ApiV2 apiV2 = new ApiV2(Consts.AppConfig.APP_PRIVATE_KEY);

        return apiV2.call(Consts.AppConfig.URL+"/cola/apiOpen/common/getUserOrderInfo",params);

    }

    @PostMapping("/getOrderInfo")
    public String getOrderInfo(@RequestBody @Validated(value = GetOrderInfoVO.GetOrderInfo.class) GetOrderInfoVO getOrderInfoVO) throws Exception{

        Map<String, Object> params = new HashMap<>();
        params.put("companyId", Consts.AppConfig.APP_KEY);
        params.put("companyOrderNum", getOrderInfoVO.getCompanyOrderNum());
        ApiV2 apiV2 = new ApiV2(Consts.AppConfig.APP_PRIVATE_KEY);
        return apiV2.call(Consts.AppConfig.URL+"/cola/apiOpen/common/getOrderInfo",params);



    }

    /**
     * 订单记录查询，body 例：{"recordType":1,"orderType":1,"startTime":"2026-10-01 00:00:00","endTime":"2026-10-31 00:00:00","outputType":"CSV"}
     * 同一商户 60 秒内只能查询一次；JSON 分页（page、pageSize）原样回传；
     * CSV 由 SDK callCsvToFile 串流写入暂存档并核对 #END 笔数：完整才以 text/csv 串流回传，不完整回 JSON 说明原因，暂存档用完即删
     */
    @PostMapping("/queryOrderRecord")
    public void queryOrderRecord(@RequestBody HashMap<String,Object> body, HttpServletResponse response) throws Exception{

        Map<String, Object> params = new HashMap<>(body);
        // sign is computed by the SDK, a sign in the body would be signed again
        params.remove("sign");
        params.put("companyId", Consts.AppConfig.APP_KEY);
        ApiV2 apiV2 = new ApiV2(Consts.AppConfig.APP_RECONCILIATION_PRIVATE_KEY);
        String url = Consts.AppConfig.URL+"/cola/apiOpen/merchant/queryOrderRecord";

        if (!"CSV".equals(params.get("outputType"))) {
            writeJson(response, 200, apiV2.call(url,params));
            return;
        }

        Path file = Files.createTempFile("order_record_", ".csv");
        try {
            CsvFileResult result = apiV2.callCsvToFile(url,params,file.toString());
            if (!result.isCsv()) {
                // 开始传输前出错（参数、验签、8053、6060…），原样回传 JSON
                writeJson(response, result.getStatus(), result.getJsonBody());
                return;
            }
            if (!result.isComplete()) {
                // #ERROR、没有 #END 或笔数不符：数据不完整，不回传 CSV
                Map<String,Object> resp = new LinkedHashMap<>();
                resp.put("complete", false);
                resp.put("message", result.getMessage());
                resp.put("rowCount", result.getRowCount());
                resp.put("endCount", result.getEndCount());
                writeJson(response, 200, Utils.mapper.writeValueAsString(resp));
                return;
            }
            // 完整：边读边写给调用方
            response.setStatus(200);
            response.setContentType("text/csv;charset=UTF-8");
            Files.copy(file, response.getOutputStream());
            response.flushBuffer();
        } finally {
            deleteCsvFiles(file);
        }
    }

    // writes a JSON string as the response body
    private static void writeJson(HttpServletResponse response, int status, String json) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getOutputStream().write(json.getBytes(StandardCharsets.UTF_8));
    }

    // deletes the temp CSV file and its .part file
    private static void deleteCsvFiles(Path file) {
        try {
            Files.deleteIfExists(file);
            Files.deleteIfExists(Paths.get(file + ".part"));
        } catch (Exception e) {
            logger.warn("delete temp csv failed {}", file, e);
        }
    }

    @GetMapping("/addBuyOrder")
    public String addBuyOrder() throws Exception{

        Map<String,Object> params = new HashMap<>();

        params.put("username","haha");
        params.put("areaCode","86");
        params.put("phone","18900000007");
        params.put("idCardType","1");
        params.put("idCardNum","430524143201097878");
        params.put("kyc",2);
        params.put("companyOrderNum","NB"+System.currentTimeMillis());
        params.put("coinSign","USDT");
        params.put("coinAmount",20);
        params.put("total",200);
        params.put("orderPayChannel",3);
        params.put("payCoinSign","cny");
        params.put("companyId","12511234561");
        params.put("orderTime",System.currentTimeMillis());
        params.put("orderType",1); //buy order
        params.put("syncUrl","http://127.0.0.1:8088");
        params.put("asyncUrl","http://127.0.0.1:8088/v2/callback");

        ApiV2 apiV2 = new ApiV2(Consts.AppConfig.APP_PRIVATE_KEY);

        return apiV2.call(Consts.AppConfig.URL+"/cola/apiOpen/addOrder",params);

    }

    @GetMapping("/addSellOrder")
    public String addSellOrder() throws Exception{
        Map<String, Object> params = new HashMap<>();
        params.put("areaCode", "86");
        params.put("asyncUrl", "http://127.0.0.1:8088/v2/callback");
        params.put("total", "200");
        params.put("coinSign", "USDT");
        params.put("coinAmount", "20");
        params.put("companyId", Consts.AppConfig.APP_KEY);
        params.put("companyOrderNum", UUID.randomUUID().toString());//商户自定义订单号
        params.put("idCardNum", "430524143201097878");
        params.put("idCardType", "1");
        params.put("kyc", "2");
        params.put("orderPayChannel", "3");
        params.put("orderTime",System.currentTimeMillis());
        params.put("orderType", "2"); //sell order
        params.put("payCoinSign", "cny");
        params.put("phone", "18900000007");
        params.put("syncUrl", "http://127.0.0.1:8088");
        params.put("username", "范思哲");
        params.put("payCardNo", "99999999999999999999999");

        ApiV2 apiV2 = new ApiV2(Consts.AppConfig.APP_PRIVATE_KEY);

        return apiV2.call(Consts.AppConfig.URL+"/cola/apiOpen/addOrder",params);

    }

    @GetMapping("/addIntentOrder")
    public String addIntentOrder() throws Exception{
        Map<String, Object> params = new HashMap<>();
        params.put("areaCode", "86");
        params.put("asyncUrl", "http://127.0.0.1:8088/v2/callback");
        params.put("coinQuantity", "20");
        params.put("companyId", Consts.AppConfig.APP_KEY);
        params.put("companyOrderNum", UUID.randomUUID().toString());//商户自定义订单号
        params.put("phone", "18900000007");
        params.put("syncUrl", "http://127.0.0.1:8088");

        ApiV2 apiV2 = new ApiV2(Consts.AppConfig.APP_PRIVATE_KEY);

        return apiV2.call(Consts.AppConfig.URL+"/cola/apiOpen/addIntentOrder",params);

    }


    @PostMapping("/getSign")
    public String getSign(@RequestBody HashMap<String,String> body,@RequestParam  String privateKey) throws Exception{

        body.remove("sign");
        String baseString = Utils.createBaseString1(body);

        Map<String,Object> resp = new HashMap<>();
        resp.put("code",200);
        resp.put("success",true);

        log.info("base={}",baseString);
        resp.put("baseString",baseString);

        String sign = Utils.signRSA(baseString,privateKey);
        resp.put("sign",sign);

        return Utils.mapper.writeValueAsString(resp);
    }

    @PostMapping("/verifySign")
    public String verifySign(@RequestBody HashMap<String,String> body,@RequestParam  String publicKey) throws Exception{

        String sign = body.get("sign");
        body.remove("sign");
        String baseString = Utils.createBaseString1(body);

        Map<String,Object> resp = new HashMap<>();
        resp.put("code",200);
        resp.put("success",true);

        boolean flag = Utils.verifyRSA(baseString,sign,publicKey);
        log.info("base={},sign={},flag={}",baseString,sign,flag);

        if(!flag){
            resp.put("code",500);
            resp.put("success", flag);
        }
        return Utils.mapper.writeValueAsString(resp);
    }

    @PostMapping("/callback")
    public String callback(@RequestBody HashMap<String,String> body) throws Exception{
        //通过HashMap<String,String> 接受回调参数，不会造成浮点数据精度问题，从而导致签名计算不正确问题
        //或者通过Pojo 来接收回调参数，对应的浮点字段用 BigDecimal
        String sign = body.get("sign");
        body.remove("sign");
        String baseString = Utils.createBaseString1(body);

        Map<String,Object> resp = new HashMap<>();
        resp.put("code",200);
        resp.put("success",true);

        log.info("base={},sign={}",baseString,sign);

        boolean flag = Utils.verifyRSA(baseString,sign,"MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCBjEj/DylMlxONCDkkZQxh+woiD4goiG5WM+Ju3V2hmJpjpGCqXDClf4TLTymZMyM4GF0JL1euwgaacZ/pcxVHXpyGg8UstFUPrw7SStYURk4CLIWjuCrzZwALLGFQFNxQGFsXCR1WwpE08byw0asTWTL4VB9YlYRiV8huB/gcqwIDAQAB");
        if(!flag){
            resp.put("code",500);
            resp.put("success",false);
        }
        return Utils.mapper.writeValueAsString(resp);
    }

    @GetMapping("/genKey")
    public String genKey() throws Exception{
        return Utils.mapper.writeValueAsString(Utils.initKey());
    }
}
