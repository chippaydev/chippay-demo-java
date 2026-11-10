package com.chippay.demo.common.constant;

public interface Consts {

    interface AppConfig{
        //测试链接
        static final String  URL = "https://open-v2.chippaytest.com/";
        //测试KEY
        static final String  APP_KEY = "12511234561";
        //测试密钥
        static final String  APP_SECRET = "b7ef76e3b52a9d793d98fd6a3d92d6cf";

        static final String  APP_PRIVATE_KEY = "MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAIn9F7FILRwSaEhPtI4JzW3Irpi3PPPbgJ/fAa/HMDG/B1E3PL1izd3Ody7foqpqTSr9X2kBOcCSOcxU3JQlkruakE7wRKNHpTlnrBMD9HLgEEItTvyyzGSPHPJ82Ox+DC7h82wS4T5yZJ6ieUxQ7GXlyzI9yQgU2e0aShTPg20JAgMBAAECgYB9ltz5fbeQ1TAUoHa00DcotH40gJH5YM6ws0fVtHUo0bTXNm8R79tvBXt0LhbfA+E4P2OXLoZhvrTcRGB+dbQVtDcJYwl2bHK3ayMF93OzJz75WlXKm0PhF2rIzUW+jHcoQ95YQTXluFI2oJ47DQ28/2sYi9z1eSmXKl2Ug/g0AQJBAMy37/NAIzAEJ/8F/+WOA26FXMeDiKDw3N2GRj/WbsWJd9osZQwpR+MGfXrWzWXl689S7i6f23sAFawzD9R7J9cCQQCsjfGN93sw/2dBQZs+1t7Y4Y3w/dXrVyadfHCq0YwzVf2k3W4rdvjVcfrBo8AbDmZBJcJzME9j4XZiDWkYF/YfAkAec/pA0DiryuJ8QFM5va9rAHG1yC5J6qqgVXobwvVFc1ad4N7DOVzVO8DsxglV8Cbs92QxEVyf5npS3GGtdQiPAkEAldRirIz50R/UPpuC+9uDgPrJTzp5p3HzO8gz5H8zp9fA+Ii1AtS5WE0yGTXgtx2XuHXbFD4ckXPSYW2Xla4orQJBALhuu6sV7TFFFO6hwER0EdCjbTM0FjtIVbZTXPAL+daDsq3FgDLtVQJytv2TEyJiQT6Wj46i+AWAbp47JRXynKw=";

        //对账查询私钥（PKCS8 base64），对应公钥需在商户后台以「对账查询」类型上传并启用，与下单私钥分开
        static final String  APP_RECONCILIATION_PRIVATE_KEY = "YOUR_RECONCILIATION_PRIVATE_KEY";

    }
}
