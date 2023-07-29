一、创建密钥库：
keytool -genkeypair -keysize 1024 -validity 3650 -alias "privateKey" -keystore "privateKeys.keystore"

您的名字与姓氏是什么?
  [Unknown]:  树悉猿
您的组织单位名称是什么?
  [Unknown]:  山东元悉智能科技有限公司
您的组织名称是什么?
  [Unknown]:  山东元悉智能科技有限公司
您所在的城市或区域名称是什么?
  [Unknown]:  济南
您所在的省/市/自治区名称是什么?
  [Unknown]:  山东
该单位的双字母国家/地区代码是什么?
  [Unknown]:  中国
CN=树悉猿, OU=山东元悉智能科技有限公司, O=山东元悉智能科技有限公司, L=济南, ST=山东, C=中国是否正确?

分别设置密钥库口令、<privateKey> 的密钥口令，<privateKey> 的密钥口令应该和后续公钥库的口令一致，方便在客户端部署！
注意：Java密钥体系包含两部分，私钥库和公钥库，私钥库部署在厂商端用于生产用户license，公钥库部署在产品客户端用于验证用户license，
私钥库包含私钥密钥库密码和私钥密码，公钥库包含密钥证书和公钥密钥库密码。

二、查看密钥库信息：
keytool -list -v -keystore privateKeys.keystore
输入密钥库口令:
密钥库类型: jks
密钥库提供方: SUN

您的密钥库包含 1 个条目

别名: privatekey
创建日期: 2022-1-28
条目类型: PrivateKeyEntry
证书链长度: 1
证书[1]:
所有者: CN=树悉猿, OU=山东元悉智能科技有限公司, O=山东元悉智能科技有限公司, L=济南, ST=山东, C=中国
发布者: CN=树悉猿, OU=山东元悉智能科技有限公司, O=山东元悉智能科技有限公司, L=济南, ST=山东, C=中国
序列号: 2c0bafd3
有效期为 Fri Jan 28 23:18:44 CST 2022 至 Mon Jan 26 23:18:44 CST 2032
证书指纹:
         MD5:  E5:AD:70:4A:87:32:48:8C:F4:4F:68:CC:F3:79:F7:B8
         SHA1: 28:F4:BD:E0:32:2A:37:F6:9B:22:68:26:CE:AF:6E:FB:44:DF:29:B4
         SHA256: 86:4C:DB:07:A1:BC:7A:3E:B1:9E:D8:64:59:E9:F1:11:ED:7F:FB:2A:9B:9B:EB:50:EB:ED:72:CA:8E:AD:6E:13
签名算法名称: SHA256withDSA
主体公共密钥算法: 1024 位 DSA 密钥
版本: 3

扩展:

#1: ObjectId: 2.5.29.14 Criticality=false
SubjectKeyIdentifier [
KeyIdentifier [
0000: 00 E7 C8 CC DD 92 B9 62   1F 25 1C 9A FA 3B 5F 71  .......b.%...;_q
0010: DB 17 23 EF                                        ..#.
]
]

三、生成证书文件：
keytool -exportcert -alias "privateKey" -keystore "privateKeys.keystore" -file "certfile.cer"

四、生成公钥库：
keytool -import -alias "publicCert" -file "certfile.cer" -keystore "publicCerts.keystore"
# 公钥库密码同私钥库，防止证书安装不通过
输入密钥库口令:
再次输入新口令:
所有者: CN=树悉猿, OU=山东元悉智能科技有限公司, O=山东元悉智能科技有限公司, L=济南, ST=山东, C=中国
发布者: CN=树悉猿, OU=山东元悉智能科技有限公司, O=山东元悉智能科技有限公司, L=济南, ST=山东, C=中国
序列号: 2c0bafd3
有效期为 Fri Jan 28 23:18:44 CST 2022 至 Mon Jan 26 23:18:44 CST 2032
证书指纹:
         MD5:  E5:AD:70:4A:87:32:48:8C:F4:4F:68:CC:F3:79:F7:B8
         SHA1: 28:F4:BD:E0:32:2A:37:F6:9B:22:68:26:CE:AF:6E:FB:44:DF:29:B4
         SHA256: 86:4C:DB:07:A1:BC:7A:3E:B1:9E:D8:64:59:E9:F1:11:ED:7F:FB:2A:9B:9B:EB:50:EB:ED:72:CA:8E:AD:6E:13
签名算法名称: SHA256withDSA
主体公共密钥算法: 1024 位 DSA 密钥
版本: 3

扩展:

#1: ObjectId: 2.5.29.14 Criticality=false
SubjectKeyIdentifier [
KeyIdentifier [
0000: 00 E7 C8 CC DD 92 B9 62   1F 25 1C 9A FA 3B 5F 71  .......b.%...;_q
0010: DB 17 23 EF                                        ..#.
]
]

是否信任此证书? [否]:  是
证书已添加到密钥库中

五、复制文件到项目
在keytool命令执行目录下:
privateKeys.keystore（私钥库）提供给生成证书模块使用（公司绝密）
publicCerts.keystore（公钥库）提供给证书认证模块使用（用户绝密）
certfile.cer 可以删除。