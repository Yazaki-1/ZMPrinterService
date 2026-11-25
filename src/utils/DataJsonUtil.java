package utils;

import com.alibaba.fastjson2.JSONObject;
import common.CommonClass;
import common.LogType;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.ResourceBundle;

public class DataJsonUtil {
    protected static String dataPath =
            (System.getProperty("os.name").toLowerCase().contains("windows") ?
                    System.getProperty("user.dir") + FileSystems.getDefault().getSeparator() :
                    System.getProperty("user.home") + "/zmsoft/ZMPrinterService/") + "bin/data.json";

    protected static String jsonContent = "";
    protected static JSONObject object = null;

    public static void read() {

        try {
            jsonContent = new String(Files.readAllBytes(Paths.get(dataPath)));
            object = JSONObject.parseObject(jsonContent);

            Integer port = object.getInteger("port");
            if (port != null)
                CommonClass.localPort = port;
            else
                CommonClass.localPort = 1808;

            CommonClass.lockPort = parseLockPort(object);

            String sn = object.getString("sn");
            if (sn != null)
                CommonClass.localSN = sn;
            else
                CommonClass.localSN = "";

            Integer hide = object.getInteger("hide");
            if (hide != null)
                CommonClass.hideVisible = hide != 0;
            else
                CommonClass.hideVisible = false;

            Integer tray = object.getInteger("tray");
            if (tray != null)
                CommonClass.tray = tray != 0;
            else
                CommonClass.tray = false;

            Integer auto_start = object.getInteger("auto_start");
            if (auto_start != null)
                CommonClass.auto_start = auto_start != 0;
            else
                CommonClass.auto_start = false;

            Integer tcp = object.getInteger("tcp");
            if (tcp != null)
                CommonClass.tcp_receive = tcp != 0;
            else
                CommonClass.tcp_receive = false;

            String language = object.getString("language");
            if (language != null) {
                String[] arr = language.split("_");
                String lang = arr[0];
                String country = arr[1];
                CommonClass.language = language;
                Locale locale = new Locale(lang, country);
                CommonClass.i18nMessage = ResourceBundle.getBundle("i18n/messages", locale);
            } else {
                Locale locale = new Locale("zh", "CN");
                CommonClass.i18nMessage = ResourceBundle.getBundle("i18n/messages", locale);
            }

            Boolean ssl = object.getBoolean("ssl");
            if (ssl != null) {
                CommonClass.ssl = ssl;
            }else {
                CommonClass.ssl = false;
            }

            String certPath = object.getString("cert_path");
            if (certPath != null)
                CommonClass.certPath = certPath;
            else
                CommonClass.certPath = "";

            String certPassword = object.getString("cert_password");
            if (certPassword != null)
                CommonClass.password = certPassword;
            else
                CommonClass.password = "";

            CommonClass.receiveServerIp = "127.0.0.1";

            Integer receive_port = object.getInteger("receive_port");
            if (receive_port != null)
                CommonClass.receiveServerPort = receive_port;
            else
                CommonClass.receiveServerPort = 12301;

            Integer usbTimeout = object.getInteger("timeout");
            if (usbTimeout != null)
                CommonClass.usbTimeout = usbTimeout;
            else
                CommonClass.usbTimeout = 5000;

            Boolean takeEPC = object.getBoolean("takeEPC");
            if (takeEPC != null) {
                CommonClass.takeEPC = takeEPC;
            }else {
                CommonClass.takeEPC = false;
            }

        } catch (IOException e) {
            CommonClass.localPort = 1808;
            CommonClass.lockPort = CommonClass.DEFAULT_LOCK_PORT;
            CommonClass.localSN = "";
            CommonClass.hideVisible = false;
            CommonClass.tray = false;
            CommonClass.auto_start = false;
            CommonClass.tcp_receive = false;
            Locale locale = new Locale("zh", "CN");
            CommonClass.i18nMessage = ResourceBundle.getBundle("i18n/messages", locale);
            CommonClass.ssl = false;
            CommonClass.receiveServerIp = "127.0.0.1";
            CommonClass.receiveServerPort = 12301;
            CommonClass.usbTimeout = 5000;
            CommonClass.takeEPC = false;
            if (Files.notExists(Paths.get(dataPath))) {
                createDefaultConfigFile();
            }
        }
    }

    private static void createDefaultConfigFile() {
        try {
            Path parent = Paths.get(dataPath).getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            object = new JSONObject();
            write();
        }catch (IOException e) {
            CommonClass.saveLog("生成默认配置失败: " + e.getMessage(), LogType.ErrorData);
        }
    }

    private static int parseLockPort(JSONObject object) {
        try {
            Integer lockPort = object.getInteger("lock_port");
            if (lockPort != null && lockPort >=1 && lockPort <= 65535) {
                return lockPort;
            }
        }catch (Exception e) {
            // no doing something
        }
        return CommonClass.DEFAULT_LOCK_PORT;
    }

    public static void write() {
        try {
            if (object == null) {
                object = new JSONObject();
            }
            object.put("port", CommonClass.localPort);
            object.put("lock_port", CommonClass.lockPort);
            object.put("sn", CommonClass.localSN);
            object.put("hide", CommonClass.hideVisible ? 1 : 0);
            object.put("tray", CommonClass.tray ? 1 : 0);
            object.put("auto_start", CommonClass.auto_start ? 1 : 0);
            object.put("tcp", CommonClass.tcp_receive ? 1 : 0);
            object.put("language", CommonClass.language);
            object.put("receive_ip", CommonClass.receiveServerIp);
            object.put("receive_port", CommonClass.receiveServerPort);
            object.put("ssl", CommonClass.ssl);
            object.put("cert_path", CommonClass.certPath);
            object.put("cert_password", CommonClass.password);
            object.put("timeout", CommonClass.usbTimeout);
            object.put("takeEPC", CommonClass.takeEPC);

            Files.write(Paths.get(dataPath), object.toJSONString().getBytes());
        } catch (IOException e) {
            System.out.println(e.getMessage());
            CommonClass.saveLog(e.getMessage(), LogType.ErrorData);
        }
    }
}
